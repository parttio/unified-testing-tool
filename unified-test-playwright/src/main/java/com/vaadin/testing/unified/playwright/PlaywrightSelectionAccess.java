package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Locator;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.util.List;
import org.vaadin.addons.dramafinder.AutoWait;
import org.vaadin.addons.dramafinder.element.ComboBoxElement;
import org.vaadin.addons.dramafinder.element.MultiSelectComboBoxElement;
import org.vaadin.addons.dramafinder.element.RadioButtonGroupElement;

/** Selection on Playwright through Dramafinder's elements: labels are the ones the user sees. */
final class PlaywrightSelectionAccess implements SelectionAccess {

    enum Kind { COMBO_BOX, MULTI_SELECT_COMBO_BOX, RADIO_BUTTON_GROUP }

    private final PlaywrightSession session;
    private final Locator locator;
    private final Kind kind;

    PlaywrightSelectionAccess(PlaywrightSession session, Locator locator, Kind kind) {
        this.session = session;
        this.locator = locator;
        this.kind = kind;
    }

    /**
     * Read in one call that doesn't wait for the field (Dramafinder's waits Playwright's timeout, 10 s): a field
     * the app replaced as it took a value is stale at once (#377). Radio button groups count first, so don't wait.
     */
    @Override
    public List<String> selectedItems() {
        return switch (kind) {
            case COMBO_BOX -> optional((String) readNow(SELECTED_LABEL));
            case MULTI_SELECT_COMBO_BOX -> ((List<?>) readNow(SELECTED_LABELS)).stream().map(String::valueOf).toList();
            case RADIO_BUTTON_GROUP -> optional(new RadioButtonGroupElement(locator).getSelectedLabel());
        };
    }

    /** Dramafinder's {@code ComboBoxElement.getSelectedItemLabel()} script. */
    private static final String SELECTED_LABEL = """
            el => { const i = el.selectedItem;
              if (i === undefined || i === null) return null;
              return typeof i === 'string' ? i : String(i[el.itemLabelPath || 'label'] ?? ''); }""";

    /** Dramafinder's {@code MultiSelectComboBoxElement.getSelectedItems()} script. */
    private static final String SELECTED_LABELS = """
            el => (el.selectedItems || []).map(i => typeof i === 'string' ? i : i[el.itemLabelPath || 'label'] || String(i))""";

    private Object readNow(String script) {
        List<?> result = (List<?>) locator.evaluateAll(
                "els => { const read = " + script + "; return els.length === 0 ? [] : [read(els[0])]; }");
        if (result.isEmpty()) {
            throw new StaleElementException("The field is gone (replaced by the app?)", null);
        }
        return result.get(0);
    }

    private static List<String> optional(String label) {
        return label == null ? List.of() : List.of(label);
    }

    /**
     * A combo box: filters it by the label, so the server sends only the items that match, and picks the item
     * among them; else clears the filter and closes it, and the core reads every item (#403).
     * <p>
     * Each filter costs a request to the server, and Flow's delay before it where {@link #sendFilter} can't skip it, so
     * the filter is set once (#445): the label is filled in one input event, not typed key by key, and the item is
     * clicked in the drop-down that filter left open, where {@link ComboBoxElement#filterAndSelectItem} would type it
     * again.
     */
    @Override
    public boolean trySelect(String label) {
        if (kind != Kind.COMBO_BOX) {
            return false;
        }
        ComboBoxElement combo = new ComboBoxElement(locator);
        if (session.takeTypedFilter() && combo.isOpened() && combo.getItemLabels().contains(label)) {
            selectInComboBox(combo, label); // one of the items the test's own filter offers (#1225)
            waitUnlessDramafinderDid();
            return true;
        }
        combo.open();
        combo.getInputLocator().fill(label);
        sendFilter();
        combo.waitAfterAction();
        if (combo.getItemLabels().contains(label)) {
            selectInComboBox(combo, label);
            waitUnlessDramafinderDid();
            return true;
        }
        combo.setFilter("");
        combo.close();
        AutoWait.waitForVaadinIdle(session.page());
        return false;
    }

    /** Types the text, then leaves the field with Tab once the items it finds are there. */
    @Override
    public boolean typeText(String text) {
        ComboBoxElement combo = new ComboBoxElement(locator);
        session.takeTypedFilter();
        type(combo, text);
        if (!Boolean.TRUE.equals(locator.evaluate(BrowserQueries.TAKES_TYPED_TEXT))) {
            drop();
            return false;
        }
        combo.getInputLocator().press("Tab");
        AutoWait.waitForVaadinIdle(session.page());
        return true;
    }

    @Override
    public void typeFilter(String text) {
        ComboBoxElement combo = new ComboBoxElement(locator);
        combo.open();
        type(combo, text);
        session.typedFilter(this);
    }

    /**
     * Leaves the combo box a filter was typed into, before an action on another element: closes its drop-down, as a
     * click elsewhere does, which commits or drops the text. An open drop-down keeps the page from hearing the click.
     *
     * @return whether it is left: false when the action is on this combo box
     */
    boolean leaveFor(Locator actedOn) {
        Object left = locator.evaluateAll(BrowserQueries.LEAVE_COMBO_BOX, actedOn.elementHandle());
        AutoWait.waitForVaadinIdle(session.page());
        return Boolean.TRUE.equals(left);
    }

    /** In one input event, as in {@link #trySelect}; then waits for the items the text finds. */
    private void type(ComboBoxElement combo, String text) {
        combo.getInputLocator().fill(text);
        String typed = combo.getInputLocator().inputValue();
        if (!text.equals(typed)) {
            drop();
        }
        BrowserQueries.requireTyped(text, typed);
        sendFilter();
        combo.waitAfterAction();
        awaitItems();
    }

    /**
     * Has Flow ask the server for the filter's items now, not once the input has been still for 500 ms (#1244): the
     * text came in one input event, so no more is coming. Reads a field internal to Flow's comboBoxConnector.ts: where
     * a Flow version lacks it, this does nothing and the items come after that delay.
     */
    private void sendFilter() {
        locator.evaluate("""
                async el => { await el.updateComplete;
                  if (el._filterDebouncer?.isActive?.()) el._filterDebouncer.flush?.(); }""");
    }

    /** As Escape does: the text is dropped, the value stays. */
    private void drop() {
        locator.evaluate("el => el.cancel()");
        AutoWait.waitForVaadinIdle(session.page());
    }

    /** Until the server has sent the items of the text typed. */
    private void awaitItems() {
        locator.page().waitForCondition(() -> Boolean.FALSE.equals(locator.evaluate("el => !!el.loading")));
    }

    /**
     * Dramafinder's {@code selectItem}, whose own check of the selection is left to the core's: the core reads the
     * selection back and reports a value the server rejected in the Unified API's words, as on the other Testing
     * Tools. Dramafinder reads it once the server has answered, so a rejected value costs no wait.
     */
    private static void selectInComboBox(ComboBoxElement combo, String label) {
        try {
            combo.selectItem(label);
        } catch (AssertionError rejected) {
            // the core's check reports it
        }
    }

    /** Dramafinder's actions wait for Flow themselves, unless its Auto-Wait is turned off. */
    private void waitUnlessDramafinderDid() {
        if (!AutoWait.isEnabled()) {
            AutoWait.waitForVaadinIdle(session.page());
        }
    }

    /** Every item, a combo box's lazily loaded pages included. */
    @Override
    public List<String> items() {
        return switch (kind) {
            case COMBO_BOX -> new ComboBoxElement(locator).getItemLabels();
            case MULTI_SELECT_COMBO_BOX -> new MultiSelectComboBoxElement(locator).getItemLabels();
            case RADIO_BUTTON_GROUP -> new RadioButtonGroupElement(locator).getItemLabels();
        };
    }

    @Override
    public void select(String label) {
        switch (kind) {
            case COMBO_BOX -> selectInComboBox(new ComboBoxElement(locator), label);
            case MULTI_SELECT_COMBO_BOX -> {
                MultiSelectComboBoxElement multi = new MultiSelectComboBoxElement(locator);
                multi.selectItem(label);
                closeIfStillThere();
            }
            case RADIO_BUTTON_GROUP -> new RadioButtonGroupElement(locator).selectByLabel(label);
        }
        AutoWait.waitForVaadinIdle(session.page());
    }

    @Override
    public void deselect(String label) {
        MultiSelectComboBoxElement multi = new MultiSelectComboBoxElement(locator);
        multi.deselectItem(label);
        closeIfStillThere();
    }

    /**
     * Closes the drop-down as Dramafinder's {@code close()} does, in one call that doesn't wait for the field: the
     * app may have replaced it as it took the value (#377), leaving nothing to close.
     */
    private void closeIfStillThere() {
        AutoWait.waitForVaadinIdle(session.page());
        locator.evaluateAll("els => els.slice(0, 1).forEach(el => el.opened = false)");
        AutoWait.waitForVaadinIdle(session.page());
    }

    /** What a user does: the clear button when shown, otherwise empty the input or deselect every item. */
    @Override
    public void clear() {
        switch (kind) {
            case COMBO_BOX -> new ComboBoxElement(locator).clear();
            case MULTI_SELECT_COMBO_BOX -> new MultiSelectComboBoxElement(locator).clear();
            case RADIO_BUTTON_GROUP -> throw new UnsupportedOperationException("A user can't clear a radio button group");
        }
    }
}
