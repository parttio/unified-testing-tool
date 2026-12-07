package com.vaadin.testing.unified.spi;

/**
 * Counts a person's hand actions in the replayed page once a Replay is taken over (ADR 0026, #937), so that the
 * Replay knows when the person is there and when the page settled after what they did. Shipped by the core and run
 * unchanged by every browser adapter in {@link AdapterSession#handActions}.
 * <p>
 * {@link #COUNT} puts listeners on the window, in the capture phase and passive, the first time it runs in a page:
 * they only count, and the application sees every event as it would. A reload or a navigation to another document
 * loses them, and the next {@link #COUNT} puts them back; what the person did in between is not counted. Moving the
 * pointer is not counted: only a press, a key, typing, a change and scrolling are.
 */
public final class HandActions {
    private HandActions() {
    }

    /** The window's counter, which nothing of the application's uses. */
    private static final String COUNTER = "__unifiedHandActions";

    /**
     * A function expression, taking nothing, that answers how many hand actions there were in the page since it last
     * ran, and starts counting from zero again; 0 the first time it runs in a page.
     */
    public static final String COUNT = """
            () => {
              let counter = window['%1$s'];
              if (!counter) {
                counter = window['%1$s'] = { count: 0 };
                const count = () => { counter.count++; };
                for (const type of ['pointerdown', 'keydown', 'input', 'change', 'wheel']) {
                  window.addEventListener(type, count, { capture: true, passive: true });
                }
              }
              const seen = counter.count;
              counter.count = 0;
              return seen;
            }
            """.formatted(COUNTER);
}
