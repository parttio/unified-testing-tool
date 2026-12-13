package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;
import java.util.List;

/**
 * A button of the Unified Report, with what it does: served, a button runs a job on the Review Server (Recheck now,
 * Record a video, Replay); from disk, it shows the line to run instead. Report-specific (ADR 0043): the report marks
 * what each button does with {@code data-} attributes.
 */
@UnifiedComponent(value = NativeButton.class, tag = "button", kind = "button")
public interface ReportButton extends UnifiedWrapper, CommonFilters<ReportButton>, TextFilter<ReportButton> {

    /** What a button of the report can do besides running a job: its {@code data-} attribute. */
    List<String> DOES = List.of("data-line", "data-stage", "data-tab", "data-option", "data-next");

    @Override
    ReportButton withTimeout(Duration timeout);

    /** A button that runs a job on the Review Server. */
    default ReportButton runningAJob() {
        return where(e -> e.getAttribute("data-act") != null);
    }

    /** A button that shows the line to run, to copy. */
    default ReportButton showingItsLine() {
        return where(e -> e.getAttribute("data-line") != null);
    }

    /** Whether it does something: goes to a stage, a tab or the next To-do, picks an option, shows a line, or is Done. */
    default boolean doesSomething() {
        return DOES.stream().anyMatch(a -> element().getAttribute(a) != null) || "done".equals(element().getAttribute("id"));
    }

    default void click() {
        element().click();
    }
}
