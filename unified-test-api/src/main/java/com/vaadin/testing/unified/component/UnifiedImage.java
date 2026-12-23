package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;

/**
 * An {@code <img>}: Flow's {@code Image}, or any other, found by its accessible name, which is its {@code alt} unless
 * an {@code aria-label} names it (#1200).
 *
 * <pre>{@code
 * assertThat(page.find(UnifiedImage.class).withAccessibleName("Liukuri")).isVisible();
 * }</pre>
 */
@UnifiedComponent(value = Component.class, tag = "img", kind = "image")
public interface UnifiedImage extends UnifiedWrapper, CommonFilters<UnifiedImage> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedImage withTimeout(Duration timeout);

    /** The address it shows, as the page gave it: its {@code src} attribute; null when it has none. */
    default String getSource() { return element().getAttribute("src"); }
}
