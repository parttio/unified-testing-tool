package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;

/**
 * A plain {@code <video>}, such as the player of the report's Video tab. A stopgap: the Unified API has no Wrapper for
 * a native video yet (#1128). Replace it with the library's once that lands.
 */
@UnifiedComponent(value = Component.class, tag = "video", kind = "video")
public interface NativeVideo extends UnifiedWrapper, CommonFilters<NativeVideo> {

    @Override
    NativeVideo withTimeout(Duration timeout);

    /** The address it plays, as the page gave it: its {@code src} attribute. */
    default String getSource() {
        return element().getAttribute("src");
    }

    /** Whether the browser has read its length, so it can play: {@code readyState} 1 or more. */
    default boolean isLoaded() {
        Integer state = element().getPropertyInteger("readyState");
        return state != null && state >= 1;
    }

    /** Its length in seconds, once loaded. */
    default double getDuration() {
        String duration = element().getProperty("duration");
        return duration == null || duration.equals("NaN") ? 0 : Double.parseDouble(duration);
    }

    /** Where it is, in seconds. */
    default double getCurrentTime() {
        String time = element().getProperty("currentTime");
        return time == null ? 0 : Double.parseDouble(time);
    }

    /** Whether it is paused. */
    default boolean isPaused() {
        return Boolean.TRUE.equals(element().getPropertyBoolean("paused"));
    }

    /** Whether it is moving to another position. */
    default boolean isSeeking() {
        return Boolean.TRUE.equals(element().getPropertyBoolean("seeking"));
    }

    /** Moves it to {@code seconds}, as dragging its position does. */
    default void seek(double seconds) {
        element().setProperty("currentTime", seconds);
    }
}
