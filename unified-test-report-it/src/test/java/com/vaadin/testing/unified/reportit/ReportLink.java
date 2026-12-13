package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;

/**
 * A link of the report made of parts, to look in: a main menu item and its count, a To-do on the map with its
 * number. A stopgap: the Unified API's {@link com.vaadin.testing.unified.component.UnifiedLink} is not a
 * {@link Scope} (#1134). Replace it with the library's once a link can be looked in.
 */
@UnifiedComponent(value = Component.class, tag = "a", kind = "link")
public interface ReportLink extends UnifiedWrapper, Scope, CommonFilters<ReportLink>, TextFilter<ReportLink> {

    @Override
    ReportLink withTimeout(Duration timeout);

    /** The one marked as the page shown, {@code aria-current="page"}. */
    default ReportLink current() {
        return withAttribute("aria-current", "page");
    }

    default void click() {
        element().click();
    }
}
