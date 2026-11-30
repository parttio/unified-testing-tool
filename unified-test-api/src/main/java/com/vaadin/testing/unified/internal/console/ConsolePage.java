package com.vaadin.testing.unified.internal.console;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * The Unified Console's page for a person (#778): the same commands and answers as {@code UnifiedConsole.java},
 * rendered. One self-contained page, no script or style from elsewhere; it reads its token from its own URL.
 */
final class ConsolePage {
    private ConsolePage() {
    }

    private static final String TEMPLATE = load();

    /** The page for a Replay of {@code scenario}. */
    static String html(String scenario) {
        return TEMPLATE.replace("{{scenario}}", escape(scenario));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String load() {
        try (InputStream in = ConsolePage.class.getResourceAsStream("console-page.html")) {
            if (in == null) {
                throw new IllegalStateException("console-page.html is missing from the Unified API's jar");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
