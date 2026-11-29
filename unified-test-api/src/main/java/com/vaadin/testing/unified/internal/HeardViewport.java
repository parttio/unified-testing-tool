package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.ViewportSize;
import java.util.Optional;

/**
 * The window size the server last heard for a page's UI (#760): what {@code UnifiedPage.setViewport} waits for.
 * The test-only endpoint {@link #PATH} of {@code @UnifiedSpringBootTest} answers {@code 768x1024} from Flow's
 * {@code Page.windowSizeSignal()}, which every UI keeps from its start and updates with each window resize Flow
 * sends. Browser adapters ask it with {@link CurrentView#SCRIPT}, as for {@code isAt}.
 */
public final class HeardViewport {
    private HeardViewport() {}

    /** Served by unified-test-spring, before the app's security. */
    public static final String PATH = "/__unified/window-size";

    /** The endpoint's answer as a size, or empty when there is none: the app doesn't serve the endpoint. */
    public static Optional<ViewportSize> parse(String answer) {
        if (answer == null) {
            return Optional.empty();
        }
        String[] parts = answer.trim().split("x");
        try {
            return Optional.of(ViewportSize.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    /** The endpoint's answer for a size: {@code 768x1024}. */
    public static String answer(int width, int height) {
        return width + "x" + height;
    }
}
