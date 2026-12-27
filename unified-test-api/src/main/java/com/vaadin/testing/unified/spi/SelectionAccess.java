package com.vaadin.testing.unified.spi;

import java.util.List;

/**
 * Adapter access to a selection field (ComboBox, MultiSelectComboBox, Select, RadioButtonGroup), reached by the core
 * with {@code element.unwrap(SelectionAccess.class)}. Items are identified by the label the user sees (the
 * item label generator's result).
 */
public interface SelectionAccess {

    /**
     * Labels of the selected items: none or one for single selection; for multi, in the order the chips show
     * them, the order a user picked them in (#839), not the items' order.
     */
    List<String> selectedItems();

    /** Labels of the items the user can pick from. */
    List<String> items();

    /** Selects the item as a user would; for multi selection, adds it. */
    void select(String label);

    /**
     * Selects the item when a quick check finds it, for example a combo box filtered by the label, which the
     * server answers with a few items: true when it selected it. False when it can't tell cheaply or didn't
     * find it, with the field left as it was; the core then reads {@link #items()} to select the item or to
     * fail with the Near Misses (#403). The default: false.
     */
    default boolean trySelect(String label) {
        return false;
    }

    /**
     * Combo box only: types the text and commits it as leaving the field does. An item with that label, in any case,
     * is picked; an empty text empties the field; any other text is a custom value. False, with the field left as it
     * was, when the field takes no custom value and the text finds no item. The default: not supported.
     */
    default boolean typeText(String text) {
        throw new UnsupportedOperationException("This Testing Tool can't type text into a selection field");
    }

    /**
     * Combo box only: types the text without committing it, and leaves the drop-down open: {@link #items()} then
     * reads the items the text finds. The default: not supported.
     */
    default void typeFilter(String text) {
        throw new UnsupportedOperationException("This Testing Tool can't type a filter into a selection field");
    }

    /** Multi selection only: removes the item from the selection. */
    void deselect(String label);

    /** Empties the selection as a user would. */
    void clear();
}
