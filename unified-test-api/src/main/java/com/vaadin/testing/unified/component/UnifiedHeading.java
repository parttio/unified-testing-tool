package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;

/**
 * A heading, {@code <h1>} to {@code <h6>}: Flow's {@code H1} to {@code H6}, or any other heading, found by its text
 * and, with {@link #withLevel(int)}, by its level:
 *
 * <pre>{@code
 * assertThat(page.find(UnifiedHeading.class).withLevel(1)).hasText("Orders");
 * }</pre>
 */
@UnifiedComponent(value = Component.class, tag = "h1, h2, h3, h4, h5, h6", kind = "heading")
public interface UnifiedHeading extends UnifiedWrapper, CommonFilters<UnifiedHeading>, TextFilter<UnifiedHeading> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedHeading withTimeout(Duration timeout);

    /** Headings of this level: 1 for {@code <h1>}, up to 6. */
    default UnifiedHeading withLevel(int level) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("a heading's level is 1 to 6, not " + level);
        }
        String tag = "h" + level;
        return where(e -> tag.equalsIgnoreCase(e.getTag()));
    }

    /** Clicks it as a user does, for a click listener ({@code addClickListener}); Auto-Wait. */
    default void click() { element().click(); }

    // getters (immediate)
    /** Its level, 1 for {@code <h1>} up to 6. */
    default int getLevel() { return Integer.parseInt(element().getTag().substring(1)); }

    /** {@link com.vaadin.testing.unified.UnifiedElement#getText()}: the DOM text, the same on every tool. */
    default String getText() { return element().getText(); }
}
