package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxTester;
import com.vaadin.flow.component.combobox.PartialMatchMode;
import java.util.List;
import java.util.Optional;

/**
 * The text a user types into a combo box (#1225), which the web component handles in a browser: it filters the items,
 * and when the user leaves the field, it is taken as the item it names, as a custom value, or dropped.
 */
final class BrowserlessTypedText<T> {

    private final BrowserlessSession session;
    private final ComboBox<T> combo;
    private final String text;
    /** Whether the drop-down is open: only then does the combo box pick an item by a part of its label. */
    private final boolean opened;
    /** Whether Escape took the highlight off the item the text picks: the item is then only picked by its name. */
    private boolean highlightOff;

    private BrowserlessTypedText(BrowserlessSession session, ComboBox<T> combo, String text, boolean opened) {
        this.session = session;
        this.combo = combo;
        this.text = text;
        this.opened = opened;
    }

    /**
     * Fails when a user can't type the text: the combo box isn't usable, or its allowed characters block it. Called
     * outside {@link BrowserlessSession#act}, which may hand what is thrown to the application's error handler.
     */
    static void ensureCanBeTyped(ComboBox<?> combo, String text, BrowserlessSession session) {
        session.window().test(combo).ensureComponentIsUsable();
        BrowserlessClientValues.ensureCanBeTyped(combo, text);
    }

    /** Types the text, which filters the items, and stays in the field, its drop-down open or not. */
    static <T> BrowserlessTypedText<T> type(ComboBox<T> combo, String text, boolean opened,
            BrowserlessSession session) {
        BrowserlessTypedText<T> typed = new BrowserlessTypedText<>(session, combo, text, opened);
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
        return text.isEmpty() || combo.isAllowCustomValue() || namesSelected() || match().isPresent();
    }

    /** Leaves the field, which does with the text what the web component does. */
    void leave() {
        if (!combo.isAttached()) {
            return; // the application removed it meanwhile
        }
        commit();
        if (combo.isAttached()) {
            tester().blur();
        }
    }

    /** What the web component does with its text when it is left, or on an Enter it takes. */
    void commit() {
        Optional<T> item = text.isEmpty() ? Optional.empty() : match();
        if (text.isEmpty() || item.isPresent() && !(highlightOff && combo.isAllowCustomValue())) {
            tester().pick(item.orElse(null));
            BrowserlessCustomFields.changed(combo);
        } else if (combo.isAllowCustomValue() && item.isEmpty() && !namesSelected()) {
            BrowserlessInternals.fireCustomValueSet(combo, text);
        }
        forget();
    }

    /** Whether Enter commits the text; the web component ignores Enter on a text it doesn't take. */
    boolean isTakenByEnter() {
        return isTaken() && (!highlightOff || text.isEmpty() || combo.isAllowCustomValue() || namesSelected());
    }

    /**
     * Escape: the first one only takes the highlight off the item the text picks, when the drop-down opens by itself;
     * otherwise it drops the text.
     *
     * @return whether the text is dropped
     */
    boolean escape() {
        if (combo.isAutoOpen() && !highlightOff && !text.isEmpty() && match().isPresent()) {
            highlightOff = true;
            return false;
        }
        forget();
        return true;
    }

    /** Drops the text: the combo box offers every item again. */
    void forget() {
        // a listener may have hidden or disabled it, or opened a dialog over it: the server then hears no filter
        if (combo.isAttached() && tester().isUsable()) {
            tester().setFilter("");
        }
    }

    /** Whether the text is the label of the item selected, in any case, which the combo box may not offer. */
    private boolean namesSelected() {
        return combo.getValue() != null && text.equalsIgnoreCase(label(combo.getValue()));
    }

    /**
     * The item the text picks: the one it names, else the one the combo box's partial match mode picks among those
     * the text finds.
     */
    private Optional<T> match() {
        Optional<T> named = named();
        if (named.isPresent() || !opened || highlightOff) {
            return named;
        }
        List<T> offered = tester().getSuggestionItems();
        PartialMatchMode mode = combo.getPartialMatchMode();
        return mode == PartialMatchMode.FIRST_MATCH || mode == PartialMatchMode.ONLY_MATCH && offered.size() == 1
                ? offered.stream().findFirst() : Optional.empty();
    }

    /** The item the text names, in any case, in the first page: what the web component has loaded by then. */
    private Optional<T> named() {
        return tester().getSuggestionItems().stream().limit(combo.getPageSize())
                .filter(item -> text.equalsIgnoreCase(label(item))).findFirst();
    }

    private String label(T item) {
        return combo.getItemLabelGenerator().apply(item);
    }

    private PickingTester<T> tester() {
        return new PickingTester<>(combo);
    }

    /** Picks an item itself: the tester's own {@code selectItem} takes a label, and fails when two items share it. */
    private static final class PickingTester<T> extends ComboBoxTester<ComboBox<T>, T> {

        PickingTester(ComboBox<T> component) {
            super(component);
        }

        void pick(T item) {
            ensureComponentIsUsable();
            setValueAsUser(item);
        }
    }
}
