package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;
import java.util.List;

/**
 * A plain {@code <table>}, such as the report's Compare page. A stopgap: the Unified API has no Wrapper for a native
 * table yet (#1115). Replace it with the library's once that lands.
 */
@UnifiedComponent(value = Component.class, tag = "table", kind = "table")
public interface NativeTable extends UnifiedWrapper, Scope, CommonFilters<NativeTable> {

    @Override
    NativeTable withTimeout(Duration timeout);

    /** The text of each column's header, in order, its lines as the page shows them. */
    default List<String> getColumnHeaders() {
        return element().findDescendants("thead").get(0).findDescendants("th").stream()
                .map(UnifiedElement::getVisibleText).map(String::strip).toList();
    }

    /** Its body's rows, in order. */
    default List<NativeTableRow> rows() {
        return find(NativeTableRow.class).where(r -> r.findChildren("td").size() > 0).all();
    }
}
