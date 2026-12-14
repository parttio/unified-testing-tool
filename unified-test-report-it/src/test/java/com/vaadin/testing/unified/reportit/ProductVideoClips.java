package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.productvideo.ProductVideo;

/**
 * What the Unified Report's Product Videos (#1110) share: a click the viewer can follow. The narration and the
 * callout are drawn only when the test is recorded; otherwise this is the click alone.
 */
final class ProductVideoClips {

    private ProductVideoClips() {
    }

    /**
     * Points at {@code control} with {@code callout} while {@code line} is read, ends the line, then runs
     * {@code click} at {@link ProductVideo.Pace#SLOW}, so the viewer sees what is clicked. An empty {@code line} only
     * outlines it; an empty {@code callout} draws the outline without words.
     */
    static void click(ProductVideo video, UnifiedWrapper control, Runnable click, String callout, String line) {
        try (var pointer = video.annotate(control, callout)) {
            if (!line.isEmpty()) {
                video.narrate(line);
            }
        }
        // a line left up would hang over the next callout (#1112)
        video.endNarration();
        video.scene(ProductVideo.Pace.SLOW, click);
    }
}
