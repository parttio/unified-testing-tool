package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.select.Select;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.internal.selection.SelectionSupport;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.LabelFilter;
import com.vaadin.testing.unified.query.PlaceholderFilter;
import java.time.Duration;
import java.util.List;

/**
 * A {@link Select}. Items are identified by the label the user sees. The empty selection item
 * ({@code setEmptySelectionAllowed(true)}) is not one of them, whatever its caption: picking it is {@link #clear()}.
 */
@UnifiedComponent(Select.class)
public interface UnifiedSelect extends UnifiedField,
        CommonFilters<UnifiedSelect>, LabelFilter<UnifiedSelect>, PlaceholderFilter<UnifiedSelect> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedSelect withTimeout(Duration timeout);

    // actions (Auto-Wait); fail when the item doesn't exist, is disabled or isn't selected afterwards
    default void selectItem(String label) { SelectionSupport.select(this, label); }

    /** Picks the empty selection item; fails when the select has none, as a user can't empty it then. */
    default void clear() { SelectionSupport.clear(this); }

    // getters (immediate)
    /** Label of the selected item, or null. */
    default String getSelectedItem() { return SelectionSupport.selected(this); }

    /** Labels of the items to pick from. */
    default List<String> getItems() { return SelectionSupport.access(this).items(); }

    default String getPlaceholder() { return element().getProperty("placeholder"); }
}
