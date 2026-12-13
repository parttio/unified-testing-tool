package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;
import java.util.List;

/**
 * A plain {@code <select>}, such as Test details' Run again with. A stopgap: the Unified API has no Wrapper for a
 * native select yet (#1128, #1115). Replace it with the library's once that lands.
 */
@UnifiedComponent(value = Component.class, tag = "select", kind = "select")
public interface NativeSelect extends UnifiedWrapper, CommonFilters<NativeSelect> {

    @Override
    NativeSelect withTimeout(Duration timeout);

    /** The text of each option, in order. */
    default List<String> getOptions() {
        return element().findChildren("option").stream().map(UnifiedElement::getText).map(String::strip).toList();
    }

    /** Picks the option with this text, as a user does: the page hears {@code change}. */
    default void selectOption(String text) {
        int index = getOptions().indexOf(text);
        if (index < 0) {
            throw new IllegalArgumentException("no option “" + text + "” in " + getOptions());
        }
        element().setProperty("selectedIndex", index);
        element().dispatchEvent("change");
    }
}
