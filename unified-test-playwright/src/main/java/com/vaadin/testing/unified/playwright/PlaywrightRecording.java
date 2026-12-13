package com.vaadin.testing.unified.playwright;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The recording of this Playwright window, when {@code vaadin.testing.video} is on (ADR 0036): when it began, and
 * where the adapter keeps it. Reached through the Escape Hatch, {@code page.tryUnwrap(PlaywrightRecording.class)},
 * which is empty when the window isn't recorded. A Product Video uses it to time its captions (#1102).
 */
public final class PlaywrightRecording {

    private final long startNanos;
    private final Supplier<Path> file;

    /** A recording that began at {@code startNanos} and is kept as what {@code file} gives: for tests. */
    public PlaywrightRecording(long startNanos, Supplier<Path> file) {
        this.startNanos = startNanos;
        this.file = file;
    }

    /** When the video's first frame was, on {@link System#nanoTime()}'s clock. */
    public long startNanos() {
        return startNanos;
    }

    /** Milliseconds into the video at this instant. */
    public long nowMillis() {
        return Math.max(0, (System.nanoTime() - startNanos) / 1_000_000);
    }

    /**
     * Where the adapter keeps the video, the test's {@code video.webm} in its evidence directory. Known once the test
     * has ended, before its page closes; empty until then.
     */
    public Optional<Path> file() {
        return Optional.ofNullable(file.get());
    }
}
