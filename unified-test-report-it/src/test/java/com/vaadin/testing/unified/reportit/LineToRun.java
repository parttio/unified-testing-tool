package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;

/**
 * A line the report gives to run in the project, or to paste to an AI Agent: a {@code <code>} under the button that
 * showed it, such as {@code mvn test -Dtest='CheckoutTest#pays'}. Report-specific (ADR 0043); looked up, it is in the
 * Findable View, so a View Diff shows it.
 */
@UnifiedComponent(value = Component.class, tag = "code", kind = "line to run")
public interface LineToRun extends UnifiedWrapper, CommonFilters<LineToRun>, TextFilter<LineToRun> {

    @Override
    LineToRun withTimeout(Duration timeout);

    /** The line. */
    default String getText() {
        return element().getText();
    }
}
