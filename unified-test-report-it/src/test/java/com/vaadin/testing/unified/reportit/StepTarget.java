package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;
import java.util.List;

/**
 * The Step Target's box over a screenshot or the video, where the report placed it: its left, top, width and height
 * as percents of the picture. Report-specific (ADR 0043). Where it lands on the screen is not read: the Unified API
 * has no element geometry (#1136).
 */
@UnifiedComponent(value = Component.class, tag = "span", kind = "Step Target")
public interface StepTarget extends UnifiedWrapper, CommonFilters<StepTarget> {

    @Override
    StepTarget withTimeout(Duration timeout);

    /** Its box: left, top, width and height, as the page styles them, such as {@code [10%, 25%, 30%, 5%]}. */
    default List<String> getBox() {
        return List.of("left", "top", "width", "height").stream().map(p -> element().getInlineStyle(p)).toList();
    }
}
