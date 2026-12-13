package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;

/**
 * A plain {@code <details>}, such as the report's Later. A stopgap: the Unified API's
 * {@link com.vaadin.testing.unified.component.UnifiedDetails} is Vaadin's {@code <vaadin-details>}, and it has no
 * Wrapper for the native one yet (#1128, #1115). Replace it with the library's once that lands.
 */
@UnifiedComponent(value = Component.class, tag = "details", kind = "details")
public interface NativeDetails extends UnifiedWrapper, Scope, CommonFilters<NativeDetails> {

    @Override
    NativeDetails withTimeout(Duration timeout);

    /** One that is open. */
    default NativeDetails opened() {
        return where(e -> Boolean.TRUE.equals(e.getPropertyBoolean("open")));
    }

    /** Whether it shows what it folds. */
    default boolean isOpen() {
        return Boolean.TRUE.equals(element().getPropertyBoolean("open"));
    }

    /** The text of its {@code <summary>}. */
    default String getSummaryText() {
        return element().findChildren("summary").get(0).getText().strip();
    }

    /** Opens or folds it, as a click on its summary does. */
    default void toggle() {
        element().findChildren("summary").get(0).click();
    }
}
