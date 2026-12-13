package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.UserStepVerb;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;
import java.util.List;

/**
 * A plain {@code <video>}, found by its accessible name, id or test id: what it plays, whether the browser has
 * loaded it, its length and where it is (ADR 0050).
 *
 * <pre>{@code
 * UnifiedVideo video = page.find(UnifiedVideo.class);
 * assertThat(video).isLoaded();                      // see video loaded
 * video.seek(1.2);                                   // seek to “1.2” s in video
 * }</pre>
 *
 * Only its source is read on Browserless, which plays no media: whether it has loaded, its length, where it is and
 * {@link #seek(double)} need a real browser ({@link com.vaadin.testing.unified.RequiresBrowser}).
 */
@UnifiedComponent(value = Component.class, tag = "video", kind = "video")
public interface UnifiedVideo extends UnifiedWrapper, CommonFilters<UnifiedVideo> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedVideo withTimeout(Duration timeout);

    // actions (Auto-Wait)
    /**
     * Moves it to {@code seconds} from its start, as dragging its position does; it keeps playing or paused. Needs a
     * real browser.
     */
    @UserStepVerb("seek to {value} s in")
    default void seek(double seconds) {
        Wrappers.lazyElementOf(this).run().requireBrowser("UnifiedVideo.seek");
        element().setProperty("currentTime", seconds);
    }

    // getters (immediate)
    /**
     * The address it plays, as the page gave it: its {@code src} attribute, else that of its first {@code <source>};
     * null when it has neither.
     */
    default String getSource() {
        String src = element().getAttribute("src");
        if (src != null) {
            return src;
        }
        List<UnifiedElement> sources = element().findChildren("source");
        return sources.isEmpty() ? null : sources.get(0).getAttribute("src");
    }

    /**
     * Whether the browser has loaded enough of it to know its length and size, so that it can play: its
     * {@code readyState} is 1 ({@code HAVE_METADATA}) or more. Needs a real browser.
     */
    default boolean isLoaded() {
        Integer state = media(this, "isLoaded").getPropertyInteger("readyState");
        return state != null && state >= 1;
    }

    /** Its length in seconds; 0 until it {@link #isLoaded()}. Needs a real browser. */
    default double getDuration() { return seconds(media(this, "getDuration").getProperty("duration")); }

    /** Where it is, in seconds from its start. Needs a real browser. */
    default double getCurrentTime() { return seconds(media(this, "getCurrentTime").getProperty("currentTime")); }

    /** Whether it is paused, as before it first plays. Needs a real browser. */
    default boolean isPaused() { return Boolean.TRUE.equals(media(this, "isPaused").getPropertyBoolean("paused")); }

    /** Whether it is moving to another position, after a {@link #seek(double)}. Needs a real browser. */
    default boolean isSeeking() { return Boolean.TRUE.equals(media(this, "isSeeking").getPropertyBoolean("seeking")); }

    /** Its element, once the Testing Tool has checked it plays media. */
    private static UnifiedElement media(UnifiedVideo video, String read) {
        Wrappers.lazyElementOf(video).run().requireBrowser("UnifiedVideo." + read);
        return video.element();
    }

    private static double seconds(String value) {
        if (value == null || value.equals("NaN")) {
            return 0;
        }
        return Double.parseDouble(value);
    }
}
