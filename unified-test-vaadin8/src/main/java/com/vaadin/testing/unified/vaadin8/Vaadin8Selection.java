package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.spi.SelectionAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

/**
 * A Vaadin 8 {@code ComboBox} or {@code RadioButtonGroup} as a selection field: items by the labels a user sees.
 * A combo box lists its items in a suggestion popup, a page at a time, which this opens, reads and closes again; a
 * radio button group shows them all.
 */
final class Vaadin8Selection implements SelectionAccess {

    private final Vaadin8Element field;
    private final boolean combo;

    Vaadin8Selection(Vaadin8Element field) {
        this.field = field;
        this.combo = field.kind() == Kind.COMBO_BOX;
    }

    /** A radio button group's options, each {@code {input, label, checked}}. */
    private static final String OPTIONS = """
            const clean = s => s == null ? '' : s.replace(/\\s+/g, ' ').trim();
            return [...arguments[0].querySelectorAll('.v-select-option')].map(o => {
              const input = o.querySelector('input'), label = o.querySelector('label');
              return {option: o, input: input, label: label, name: clean(label ? label.textContent : o.textContent),
                checked: !!(input && input.checked)};
            });""";

    private List<Map<?, ?>> options() {
        List<Map<?, ?>> options = new ArrayList<>();
        for (Object o : (List<?>) field.script(OPTIONS)) {
            options.add((Map<?, ?>) o);
        }
        return options;
    }

    private WebElement input() {
        return field.element().findElement(By.tagName("input"));
    }

    @Override
    public List<String> selectedItems() {
        if (combo) {
            String value = input().getAttribute("value");
            return value == null || value.isBlank() ? List.of() : List.of(value.strip());
        }
        return options().stream().filter(o -> Boolean.TRUE.equals(o.get("checked")))
                .map(o -> (String) o.get("name")).toList();
    }

    @Override
    public List<String> items() {
        if (!combo) {
            return options().stream().map(o -> (String) o.get("name")).toList();
        }
        List<String> items = new ArrayList<>();
        field.acting(this::openPopup);
        try {
            for (int page = 0; page < 1000; page++) {
                Map<?, ?> popup = popup();
                if (popup == null) {
                    break;
                }
                for (Object i : (List<?>) popup.get("items")) {
                    items.add((String) ((Map<?, ?>) i).get("name"));
                }
                if (!(popup.get("next") instanceof WebElement next)) {
                    break;
                }
                field.acting(next::click);
            }
        } finally {
            closePopup();
        }
        return items;
    }

    @Override
    public void select(String label) {
        if (!combo) {
            Map<?, ?> option = options().stream().filter(o -> label.equals(o.get("name"))).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No item \"" + label + "\""));
            WebElement target = option.get("label") instanceof WebElement l ? l : (WebElement) option.get("input");
            field.acting(target::click);
            return;
        }
        if (!trySelect(label)) {
            throw new IllegalArgumentException("No item \"" + label + "\"");
        }
    }

    /**
     * Types the label into the combo box, as a user filtering it, and clicks the item that reads it in the popup:
     * true when it did, with the popup closed; false, with the popup closed and the field as it was, when the popup
     * doesn't list it. A combo box without text input is picked from its list instead ({@link #pickFromList}).
     */
    @Override
    public boolean trySelect(String label) {
        if (!combo) {
            if (!items().contains(label)) {
                return false;
            }
            select(label);
            return true;
        }
        if (withoutTextInput()) {
            return pickFromList(label);
        }
        WebElement input = input();
        field.acting(() -> {
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            input.sendKeys(label);
        });
        long deadline = System.nanoTime() + field.session().timeout().toNanos() / 4;
        while (true) {
            Map<?, ?> popup = popup();
            if (popup != null) {
                for (Object o : (List<?>) popup.get("items")) {
                    Map<?, ?> item = (Map<?, ?>) o;
                    if (label.equals(item.get("name"))) {
                        field.acting(((WebElement) item.get("item"))::click);
                        awaitClosed();
                        return true;
                    }
                }
            }
            if (System.nanoTime() > deadline) {
                break;
            }
            pause();
            field.session().waitForVaadin();
        }
        // not listed: leave the field as it was, the filter text gone
        field.acting(() -> input.sendKeys(Keys.ESCAPE));
        closePopup();
        return false;
    }

    /** Whether the combo box takes no typed text ({@code setTextInputAllowed(false)}): its input is read-only. */
    private boolean withoutTextInput() {
        String classes = field.element().getAttribute("class");
        return classes != null && List.of(classes.split("\\s+")).contains("v-filterselect-no-input");
    }

    /**
     * Picks the item from a combo box without text input, as a user does (#969): opens the popup with its button,
     * goes to its first page, pages forward to the item without typing, and clicks it; the popup is then closed.
     * Typing into its read-only input reaches the popup's keyboard navigation instead of a filter. False, with the
     * popup closed and the field as it was, when no page lists the item.
     */
    private boolean pickFromList(String label) {
        field.acting(this::openPopup);
        for (int page = 0; page < 1000; page++) {
            Map<?, ?> popup = popup();
            if (popup == null || !(popup.get("previous") instanceof WebElement previous)) {
                break;
            }
            field.acting(previous::click);
        }
        for (int page = 0; page < 1000; page++) {
            Map<?, ?> popup = popup();
            if (popup == null) {
                break;
            }
            for (Object o : (List<?>) popup.get("items")) {
                Map<?, ?> item = (Map<?, ?>) o;
                if (label.equals(item.get("name"))) {
                    field.acting(((WebElement) item.get("item"))::click);
                    awaitClosed();
                    return true;
                }
            }
            if (!(popup.get("next") instanceof WebElement next)) {
                break;
            }
            field.acting(next::click);
        }
        closePopup();
        return false;
    }

    /**
     * After an item is clicked: waits a moment for the popup to close, as it does after a user's click, and closes
     * it when it stays open, so that it covers nothing below the field.
     */
    private void awaitClosed() {
        long deadline = System.nanoTime() + field.session().timeout().toNanos() / 10;
        while (popup() != null && System.nanoTime() < deadline) {
            pause();
            field.session().waitForVaadin();
        }
        closePopup();
    }

    @Override
    public boolean typeText(String text) {
        throw new NotSupportedOnVaadin8("Typing a custom value into " + field.describe(),
                "a Vaadin 8 combo box takes new items in another way (setNewItemProvider)");
    }

    @Override
    public void typeFilter(String text) {
        throw new NotSupportedOnVaadin8("Typing a filter into " + field.describe(),
                "its suggestion popup doesn't stay open between two steps");
    }

    @Override
    public void deselect(String label) {
        throw new NotSupportedOnVaadin8("Deselecting an item of " + field.describe(),
                "only a multi-selection field deselects one item");
    }

    /** Empties a combo box as a user does: deletes its text, confirms it and leaves the field. */
    @Override
    public void clear() {
        if (!combo) {
            throw new NotSupportedOnVaadin8("Clearing " + field.describe(), "a user can't deselect a radio button");
        }
        WebElement input = input();
        field.acting(() -> {
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            input.sendKeys(Keys.ENTER);
            input.sendKeys(Keys.TAB);
        });
        closePopup();
    }

    private void openPopup() {
        if (popup() == null) {
            List<WebElement> button = field.element().findElements(By.className("v-filterselect-button"));
            (button.isEmpty() ? input() : button.get(0)).click();
        }
    }

    /** The open popup's items and next page link, or null when no popup is open. */
    private Map<?, ?> popup() {
        Object popup = field.session().js(Scripts.COMBO_POPUP);
        return popup instanceof Map<?, ?> map ? map : null;
    }

    private void closePopup() {
        for (int i = 0; i < 3 && popup() != null; i++) {
            field.acting(() -> input().sendKeys(Keys.ESCAPE));
        }
    }

    private static void pause() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for a combo box's items", e);
        }
    }
}
