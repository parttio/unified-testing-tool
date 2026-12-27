package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxTester;
import com.vaadin.flow.component.combobox.PartialMatchMode;
import java.util.List;

/**
 * The text a user types into a combo box (#1225), which the web component handles in a browser: it filters the items,
 * and when the user leaves the field, it is taken as the item it names, as a custom value, or dropped.
 */
final class BrowserlessTypedText {

    private final BrowserlessSession session;
    private final ComboBox<?> combo;
    private final String text;

    private BrowserlessTypedText(BrowserlessSession session, ComboBox<?> combo, String text) {
        this.session = session;
        this.combo = combo;
        this.text = text;
    }

    /** Types the text, which filters the items, and stays in the field. */
    static BrowserlessTypedText type(ComboBox<?> combo, String text, BrowserlessSession session) {
        BrowserlessTypedText typed = new BrowserlessTypedText(session, combo, text);
        typed.tester().ensureComponentIsUsable();
        BrowserlessClientValues.ensureCanBeTyped(combo, text);
        UI ui = BrowserlessKeys.moveFocusTo(combo);
        typed.tester().setFilter(text);
        BrowserlessKeys.flushFocus(ui);
        return typed;
    }

    boolean isIn(Object component) {
        return combo == component;
    }

    /** Whether the combo box takes the text when its user leaves it. */
    boolean isTaken() {
        return text.isEmpty() || combo.isAllowCustomValue() || match() != null;
    }

    /** Leaves the field, which does with the text what the web component does. */
    void leave() {
        if (!combo.isAttached()) {
            return; // the application removed it meanwhile
        }
        String item = text.isEmpty() ? null : match();
        if (text.isEmpty() || item != null) {
            tester().selectItem(item);
            BrowserlessCustomFields.changed(combo);
        } else if (combo.isAllowCustomValue()) {
            BrowserlessInternals.fireCustomValueSet(combo, text);
        }
        forget();
        if (combo.isAttached()) {
            tester().blur();
        }
    }

    /** Drops the text: the combo box offers every item again. */
    void forget() {
        // a listener may have hidden or disabled it, or opened a dialog over it: the server then hears no filter
        if (combo.isAttached() && tester().isUsable()) {
            tester().setFilter("");
        }
    }

    /**
     * The label of the item the text picks: the one it names, in any case, else the one the combo box's partial match
     * mode picks among those the text finds. Null when there is none.
     */
    private String match() {
        List<String> offered = tester().getSuggestions();
        PartialMatchMode mode = combo.getPartialMatchMode();
        return offered.stream().filter(text::equalsIgnoreCase).findFirst().orElse(
                mode == PartialMatchMode.FIRST_MATCH && !offered.isEmpty()
                        || mode == PartialMatchMode.ONLY_MATCH && offered.size() == 1 ? offered.get(0) : null);
    }

    private ComboBoxTester<?, ?> tester() {
        return (ComboBoxTester<?, ?>) (Object) session.window().test(combo);
    }
}
