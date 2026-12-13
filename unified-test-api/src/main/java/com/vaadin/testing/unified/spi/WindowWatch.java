package com.vaadin.testing.unified.spi;

/**
 * A watch for the window a page opens, from {@link AdapterSession#watchWindows()} (#1129): the core starts it, runs the
 * test's action, then asks {@link #opened()} until a window is there, and closes it.
 */
public interface WindowWatch extends AutoCloseable {

    /**
     * The window the page opened since the watch started, once it has loaded and its application is idle; null while
     * there is none yet. It may wait a moment for one to open, never as long as the test's timeout: the core asks again.
     * Once one opened, it may wait for its page to load as a navigation does.
     */
    AdapterSession opened();

    /** Stops watching. Never throwing. */
    @Override
    void close();
}
