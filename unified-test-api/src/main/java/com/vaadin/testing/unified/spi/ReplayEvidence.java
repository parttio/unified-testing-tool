package com.vaadin.testing.unified.spi;

import java.util.Locale;

/**
 * The kinds of evidence a Replay asks of the Testing Tool for its scenario (ADR 0026), apart from those the core
 * records on every Testing Tool: the snapshot and the Findable View after every User Step, and the application's
 * log lines. A Testing Tool that can't record one says so in {@link AdapterSession#leftOutOfReplay()}, and the
 * Replay's report shows it.
 */
public enum ReplayEvidence {
    /** Playwright's trace, grouped by User Step: {@code trace.zip}. */
    TRACE,
    /** The browser's network requests, one line each: {@code network.txt}. */
    NETWORK,
    /** Every message of the browser's console, not only its errors, under the User Step it came during. */
    CONSOLE;

    /** Its name in {@code user-steps.json}: {@code trace}, {@code network}, {@code console}. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
