package com.vaadin.testing.unified.selenium;

import com.vaadin.flow.component.combobox.testbench.ComboBoxElement;
import com.vaadin.flow.component.combobox.testbench.MultiSelectComboBoxElement;
import com.vaadin.flow.component.radiobutton.testbench.RadioButtonGroupElement;
import com.vaadin.testbench.HasClearButton;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeMap;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

/**
 * Selection on Selenium: actions through TestBench's element classes, labels read from the web component
 * (the label Flow sends with each item).
 */
final class SeleniumSelectionAccess implements SelectionAccess {

    enum Kind { COMBO_BOX, MULTI_SELECT_COMBO_BOX, RADIO_BUTTON_GROUP }

    private final SeleniumSession session;
    private final WebElement element;
    private final Kind kind;

    SeleniumSelectionAccess(SeleniumSession session, WebElement element, Kind kind) {
        this.session = session;
        this.element = element;
        this.kind = kind;
    }

    @SuppressWarnings("unchecked")
    private List<String> strings(String script) {
        return (List<String>) session.js(script, element);
    }

    @Override
    public List<String> selectedItems() {
        return SeleniumSession.stale(this::readSelected);
    }

    private List<String> readSelected() {
        return switch (kind) {
            case COMBO_BOX -> {
                String text = session.testBench(element).wrap(ComboBoxElement.class).getSelectedText();
                yield text == null || text.isEmpty() ? List.of() : List.of(text); // "" when nothing is selected
            }
            case MULTI_SELECT_COMBO_BOX ->
                    session.testBench(element).wrap(MultiSelectComboBoxElement.class).getSelectedTexts();
            case RADIO_BUTTON_GROUP -> {
                String text = session.testBench(element).wrap(RadioButtonGroupElement.class).getSelectedText();
                yield text == null ? List.of() : List.of(text.strip());
            }
        };
    }

    /**
     * The drop-down's item count and its loaded items as {@code [index, label]} pairs; a label is null for
     * an item without one. A lazy data provider's items not loaded yet are placeholders: empty objects.
     */
    private static final String LOADED_ITEMS = "const c = arguments[0]; const items = c.filteredItems || [];"
            + " const out = []; items.forEach((i, n) => {"
            + " if (i === undefined || i === null || (typeof i === 'object' && Object.keys(i).length === 0)) return;"
            + " const l = typeof i === 'object' ? i[c.itemLabelPath] : i;"
            + " out.push([n, l === undefined || l === null ? null : String(l)]); });"
            + " return [items.length, out];";

    /**
     * Combo boxes: opens the drop-down, reads its items page by page as a lazy data provider loads them (as
     * Dramafinder does), closes it.
     */
    @Override
    public List<String> items() {
        if (kind == Kind.RADIO_BUTTON_GROUP) {
            return session.testBench(element).wrap(RadioButtonGroupElement.class).getOptions().stream()
                    .map(String::strip).toList();
        }
        // ComboBoxElement.getOptions() doesn't wait for loading, skip placeholders or restore the popup: #163
        boolean wasOpen = Boolean.TRUE.equals(session.js("return !!arguments[0].opened;", element));
        if (!wasOpen) {
            session.js("arguments[0].opened = true;", element);
        }
        try {
            waitUntil("const c = arguments[0]; return c.opened && !c.loading;");
            return readEveryPage();
        } finally {
            if (!wasOpen) {
                session.js("arguments[0].opened = false;", element);
                awaitDropDownClosed();
            }
        }
    }

    /**
     * A lazy combo box loads a page at a time as its drop-down scrolls, and drops pages far from the view:
     * scroll to the first item not read yet, collect what is loaded, until every item has been read.
     */
    @SuppressWarnings("unchecked")
    private List<String> readEveryPage() {
        Map<Integer, String> labels = new TreeMap<>();
        Set<Integer> read = new HashSet<>();
        long deadline = System.nanoTime() + session.timeout().toNanos();
        int next = 0;
        while (true) {
            List<Object> state = (List<Object>) session.js(LOADED_ITEMS, element);
            int size = ((Number) state.get(0)).intValue();
            for (Object entry : (List<Object>) state.get(1)) {
                List<Object> pair = (List<Object>) entry;
                int index = ((Number) pair.get(0)).intValue();
                read.add(index);
                if (pair.get(1) != null) {
                    labels.put(index, (String) pair.get(1));
                }
            }
            while (next < size && read.contains(next)) {
                next++;
            }
            if (next >= size) {
                return List.copyOf(labels.values());
            }
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("Timed out waiting for the drop-down's items");
            }
            session.js("arguments[0]._scroller.scrollIntoView(arguments[1]);", element, next);
            session.waitForVaadin();
            waitUntil("return !arguments[0].loading;");
        }
    }

    private void waitUntil(String script) {
        long deadline = System.nanoTime() + session.timeout().toNanos();
        while (!Boolean.TRUE.equals(session.js(script, element))) {
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("Timed out waiting for the drop-down's items");
            }
            session.waitForVaadin();
        }
    }

    /**
     * A combo box: filters it by the label, so the server sends only the items that match, and picks the item
     * among them; else clears the filter and closes it, and the core reads every item (#403).
     */
    @Override
    public boolean trySelect(String label) {
        if (kind != Kind.COMBO_BOX) {
            return false;
        }
        ComboBoxElement combo = session.testBench(element).wrap(ComboBoxElement.class);
        if (session.takeTypedFilter() && combo.isPopupOpen() && items().contains(label)) {
            pickOffered(label); // one of the items the test's own filter offers (#1225)
            return true;
        }
        combo.setFilter(label);
        session.waitForVaadin();
        if (items().contains(label)) {
            replaceable(() -> combo.selectByText(label));
            session.waitForVaadin();
            awaitDropDownClosed();
            return true;
        }
        combo.setFilter("");
        combo.closePopup();
        session.waitForVaadin();
        awaitDropDownClosed();
        return false;
    }

    /** Picks an item of the open drop-down as a click on it does, whatever its filter: TestBench's would filter again. */
    private void pickOffered(String label) {
        replaceable(() -> session.js("const c = arguments[0];"
                + " c.selectedItem = c.filteredItems.find(i => i && String(typeof i === 'object' ? i[c.itemLabelPath] : i)"
                + " === arguments[1]); c.close();", element, label));
        session.waitForVaadin();
        awaitDropDownClosed();
    }

    /** Typed key by key, then left with Tab once the items it finds are there. */
    @Override
    public boolean typeText(String text) {
        session.takeTypedFilter();
        WebElement input = type(text);
        if (!Boolean.TRUE.equals(session.js("return (" + BrowserQueries.TAKES_TYPED_TEXT + ")(arguments[0]);",
                element))) {
            drop();
            return false;
        }
        replaceable(() -> input.sendKeys(Keys.TAB));
        session.waitForVaadin();
        awaitDropDownClosed();
        return true;
    }

    @Override
    public void typeFilter(String text) {
        session.js("arguments[0].opened = true;", element);
        type(text);
        session.typedFilter(this);
    }

    /**
     * Leaves the combo box a filter was typed into, before an action on another element: closes its drop-down, as a
     * click elsewhere does, which commits or drops the text. An open drop-down covers what the action is on.
     *
     * @return whether it is left: false when the action is on this combo box
     */
    boolean leaveFor(WebElement actedOn) {
        Object left;
        try {
            left = session.js("return (" + BrowserQueries.LEAVE_COMBO_BOX + ")([arguments[0]], arguments[1]);", element,
                    actedOn);
        } catch (StaleElementReferenceException | StaleElementException e) {
            return true; // the combo box is gone, or the element is, which the action itself then says
        }
        session.waitForVaadin();
        if (Boolean.TRUE.equals(left)) {
            awaitDropDownClosed();
            return true;
        }
        return false;
    }

    /** As Escape does: the text is dropped, the value stays. */
    private void drop() {
        session.js("arguments[0].cancel();", element);
        session.waitForVaadin();
        awaitDropDownClosed();
    }

    /** Replaces the input's text with the keys typed, and waits for the items it finds. */
    private WebElement type(String text) {
        WebElement input = element.findElement(By.tagName("input"));
        SeleniumSession.stale(() -> {
            session.js("arguments[0].focus(); arguments[0].select();", input);
            input.sendKeys(text.isEmpty() ? Keys.BACK_SPACE : text);
        });
        Object typed = session.js("return arguments[0].value;", input);
        if (!text.equals(typed)) {
            drop();
        }
        BrowserQueries.requireTyped(text, typed);
        session.waitForVaadin();
        waitUntil("return !arguments[0].loading;");
        return input;
    }

    @Override
    public void select(String label) {
        replaceable(() -> {
            switch (kind) {
                case COMBO_BOX -> session.testBench(element).wrap(ComboBoxElement.class).selectByText(label);
                case MULTI_SELECT_COMBO_BOX -> {
                    MultiSelectComboBoxElement multi = session.testBench(element).wrap(MultiSelectComboBoxElement.class);
                    multi.selectByText(label);
                    multi.closePopup();
                }
                case RADIO_BUTTON_GROUP -> {
                    // a user picks a radio button with a click (#1178), which the group's and its ancestors' click
                    // listeners hear and which ends with change, which an enclosing CustomField takes its value
                    // from (#693). Not TestBench's selectByText, which sets the radio button's checked property
                    // only. The radio button is found as selectByText finds it: by its label's text.
                    Object clicked = session.js("const radio = Array.from(arguments[0]"
                            + ".querySelectorAll('vaadin-radio-button')).find(r => { const l = r.querySelector('label');"
                            + " return l && l.textContent === arguments[1]; });"
                            + " return radio ? " + SeleniumComponents.CLICK_INPUT + "(radio) : 'missing';",
                            element, label);
                    if ("missing".equals(clicked)) {
                        throw new NoSuchElementException("No radio button found with text '" + label + "'");
                    }
                    if ("disabled".equals(clicked)) {
                        throw new IllegalStateException("The radio button '" + label + "' is disabled");
                    }
                }
            }
        });
        session.waitForVaadin();
        if (kind != Kind.RADIO_BUTTON_GROUP) {
            awaitDropDownClosed();
        }
    }

    @Override
    public void deselect(String label) {
        replaceable(() -> {
            MultiSelectComboBoxElement multi = session.testBench(element).wrap(MultiSelectComboBoxElement.class);
            multi.deselectByText(label);
            multi.closePopup();
        });
        session.waitForVaadin();
        awaitDropDownClosed();
    }

    /**
     * True once the combo box is closed and its drop-down is hidden: neither open nor still running its closing
     * animation. A theme such as Lumo animates the closing; the combo box's {@code opened} is false at once, but its
     * overlay keeps the {@code closing} attribute and covers what is below it until the animation ends (#983).
     */
    static final String DROP_DOWN_CLOSED = """
            const c = arguments[0];
            if (c.opened) return false;
            const showing = (n) => n.localName.endsWith('-overlay') && (n.opened || n.hasAttribute('closing'));
            const any = (root) => [...root.querySelectorAll('*')].some(n => showing(n) || (n.shadowRoot && any(n.shadowRoot)));
            return !any(c) && !(c.shadowRoot && any(c.shadowRoot));""";

    /**
     * Waits, briefly, until the drop-down is closed, its closing animation included, so that the next action's
     * target isn't covered by it: TestBench closes the combo box and returns at once, and a Selenium click fails on a
     * covered component rather than waiting (#494). It waits a tenth of the timeout at most, as the Vaadin 8 adapter
     * does (#969); after that, or on a field the app replaced meanwhile, it returns and the next action runs as before.
     */
    private void awaitDropDownClosed() {
        awaitDropDownClosed(session, element);
    }

    /** {@link #awaitDropDownClosed()}, for a select too (#1224). */
    static void awaitDropDownClosed(SeleniumSession session, WebElement element) {
        long deadline = System.nanoTime() + session.timeout().toNanos() / 10;
        try {
            while (!Boolean.TRUE.equals(session.js(DROP_DOWN_CLOSED, element))) {
                if (System.nanoTime() > deadline) {
                    return;
                }
                java.util.concurrent.locks.LockSupport.parkNanos(10_000_000L);
            }
        } catch (StaleElementReferenceException | StaleElementException e) {
            // the app replaced the field as it took the value (#377): nothing of the old one is left to close
        }
    }

    /**
     * A change after which the element may be stale: the app may replace the field as it takes the value (#377),
     * and TestBench closes the drop-down after it. The core's check after the change reads the field again and
     * tells a replaced field (nothing to check) from a re-rendered one (the change is retried).
     */
    private static void replaceable(Runnable change) {
        try {
            change.run();
        } catch (StaleElementReferenceException | StaleElementException e) {
            // left to the core's check
        }
    }

    /** The clear button when shown, as a user would; otherwise TestBench's clear. */
    @Override
    public void clear() {
        if (kind == Kind.RADIO_BUTTON_GROUP) {
            throw new UnsupportedOperationException("A user can't clear a radio button group");
        }
        HasClearButton field = kind == Kind.COMBO_BOX
                ? session.testBench(element).wrap(ComboBoxElement.class)
                : session.testBench(element).wrap(MultiSelectComboBoxElement.class);
        if (field.isClearButtonVisible()) {
            field.clickClearButton();
        } else if (field instanceof ComboBoxElement comboBox) {
            comboBox.clear();
        } else {
            ((MultiSelectComboBoxElement) field).deselectAll();
        }
        session.waitForVaadin();
    }
}
