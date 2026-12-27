package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.internal.selection.SelectionSupport;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.LabelFilter;
import com.vaadin.testing.unified.query.PlaceholderFilter;
import java.time.Duration;
import java.util.List;

/** A {@link ComboBox}. Items are identified by the label the user sees. */
@UnifiedComponent(ComboBox.class)
public interface UnifiedComboBox extends UnifiedField,
        CommonFilters<UnifiedComboBox>, LabelFilter<UnifiedComboBox>, PlaceholderFilter<UnifiedComboBox> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedComboBox withTimeout(Duration timeout);

    // actions (Auto-Wait); fail when the item doesn't exist or isn't selected afterwards
    default void selectItem(String label) { SelectionSupport.select(this, label); }
    default void clear() { SelectionSupport.clear(this); }

    /**
     * Types this text and leaves the field, as Tab does: for a value the combo box doesn't list, a custom value. The
     * application's {@code CustomValueSetEvent} listener runs. Text that names an item, in any case, picks the item,
     * and an empty text empties the combo box, as when a user types them. Fails when the combo box has no such item
     * and doesn't allow custom values: a user's text would be dropped. To pick an item, prefer
     * {@link #selectItem(String)}.
     */
    default void typeText(String text) { SelectionSupport.typeText(this, text); }

    /**
     * Types this text without leaving the field: its drop-down stays open with the items the text finds, which
     * {@link #getItems()} and {@code hasItems(..)} then read, and nothing is chosen. {@link #selectItem(String)}
     * picks one of them. Acting on another component, a hover included, leaves the field, which takes the text as
     * {@link #typeText(String)} does, or drops it when the combo box doesn't allow custom values.
     */
    default void typeFilter(String text) { SelectionSupport.typeFilter(this, text); }

    // getters (immediate)
    /** Label of the selected item, or null. */
    default String getSelectedItem() { return SelectionSupport.selected(this); }

    /**
     * Labels of the items to pick from. In a browser: the items the drop-down loads at once (its first
     * page, 50 by default). After {@link #typeFilter(String)}, those the filter finds.
     */
    default List<String> getItems() { return SelectionSupport.access(this).items(); }

    default String getPlaceholder() { return element().getProperty("placeholder"); }
}
