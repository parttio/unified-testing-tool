package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;
import java.util.List;

/**
 * A row of a plain {@code <table>}: its header cell and its cells. A stopgap with {@link NativeTable} (#1115).
 */
@UnifiedComponent(value = Component.class, tag = "tr", kind = "table row")
public interface NativeTableRow extends UnifiedWrapper, Scope, CommonFilters<NativeTableRow>, TextFilter<NativeTableRow> {

    @Override
    NativeTableRow withTimeout(Duration timeout);

    /** Its header cell's text, its lines as the page shows them. */
    default String getHeader() {
        List<UnifiedElement> th = element().findChildren("th");
        return th.isEmpty() ? "" : th.get(0).getVisibleText().strip();
    }

    /** Each of its cells' text, in order. */
    default List<String> getCells() {
        return element().findChildren("td").stream().map(UnifiedElement::getVisibleText).map(String::strip).toList();
    }
}
