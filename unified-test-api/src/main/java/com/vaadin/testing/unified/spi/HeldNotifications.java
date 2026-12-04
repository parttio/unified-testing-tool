package com.vaadin.testing.unified.spi;

/**
 * Keeps a Replay's open notifications open while it is held (#890), shipped by the core and run unchanged by every
 * browser adapter in {@link AdapterSession#keepNotificationsOpen} and {@link AdapterSession#letNotificationsClose}.
 * A {@code <vaadin-notification>} closes itself {@code duration} ms after it opens, on a timer in the page, which
 * keeps running while the Replay holds the test thread: held longer than that, the held step would find it closed.
 * <p>
 * {@link #KEEP_OPEN} sets {@code duration} to 0 on every open notification that closes itself, which stops its timer,
 * and keeps the duration it had; {@link #LET_CLOSE} gives it back, which starts a timer of that whole duration again.
 * The time a notification had left is not kept: held a while, it stays open up to one duration longer than it would
 * have. A notification with no auto-close is left as it is, and one closed while held stays closed. Other timers of
 * the page keep running.
 */
public final class HeldNotifications {
    private HeldNotifications() {
    }

    /**
     * The window's list of the notifications {@link #KEEP_OPEN} kept open, each with its own duration, which nothing
     * of the application's uses. A list rather than a mark on each: one taken out of the page while held still gets
     * its duration back, in case the application opens it again.
     */
    private static final String KEPT = "__unifiedHeldNotifications";

    /** A function expression, taking nothing, that keeps every open notification open. */
    public static final String KEEP_OPEN = """
            () => {
              const kept = window['%1$s'] || (window['%1$s'] = []);
              for (const n of document.querySelectorAll('vaadin-notification')) {
                if (n.opened && n.duration > 0) {
                  kept.push({ notification: n, duration: n.duration });
                  n.duration = 0;
                }
              }
              return true;
            }
            """.formatted(KEPT);

    /**
     * A function expression, taking nothing, that gives every notification {@link #KEEP_OPEN} kept open its duration
     * back, so that it closes that long after; nothing when there is none. A duration the application changed in
     * between is left as it is.
     */
    public static final String LET_CLOSE = """
            () => {
              const kept = window['%1$s'] || [];
              delete window['%1$s'];
              for (const k of kept) {
                if (k.notification.duration === 0) {
                  k.notification.duration = k.duration;
                }
              }
              return true;
            }
            """.formatted(KEPT);
}
