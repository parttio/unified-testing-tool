package com.vaadin.testing.unified.playwright;

import java.time.Duration;
import java.util.Objects;

/**
 * How fast this Playwright window acts, for a Product Video (ADR 0042, #1101): a pause before each action, and
 * typing one key at a time. Reached through the Escape Hatch, {@code page.unwrap(PlaywrightPace.class)}; the
 * Unified API knows nothing of it. Both are zero, the test's own speed, until something sets them.
 *
 * <p>It slows the clicks, the values set, the focus and the keys pressed through the Unified API on this window:
 * Auto-Wait, the checks and the reads keep their speed. A value is typed key by key only into a plain text input or
 * text area; any other field is set as usual.
 */
public final class PlaywrightPace {

    private volatile Duration beforeAction = Duration.ZERO;
    private volatile Duration perKey = Duration.ZERO;

    /**
     * A pace of its own, at the test's speed: for tests. A window's own is
     * {@code page.unwrap(PlaywrightPace.class)}.
     */
    public PlaywrightPace() {
    }

    /** The pause before each action. */
    public Duration beforeAction() {
        return beforeAction;
    }

    /** The time between two keys typed into a text field; zero sets the whole value at once. */
    public Duration perKey() {
        return perKey;
    }

    /** Sets both; {@link Duration#ZERO} for each returns to the test's own speed. */
    public void set(Duration beforeAction, Duration perKey) {
        this.beforeAction = nonNegative(beforeAction, "beforeAction");
        this.perKey = nonNegative(perKey, "perKey");
    }

    /** Whether values are typed key by key. */
    boolean types() {
        return !perKey.isZero();
    }

    /** Waits the pause before an action, if any. */
    void pause() {
        Duration pause = beforeAction;
        if (pause.isZero()) {
            return;
        }
        try {
            Thread.sleep(pause.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static Duration nonNegative(Duration value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isNegative()) {
            throw new IllegalArgumentException(name + " can't be negative: " + value);
        }
        return value;
    }
}
