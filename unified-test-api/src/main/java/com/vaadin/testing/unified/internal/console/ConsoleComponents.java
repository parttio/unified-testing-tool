package com.vaadin.testing.unified.internal.console;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The Vaadin web components and the Aura theme the console page uses (ADR 0029): one script and one stylesheet,
 * bundled from {@code src/main/frontend} while the Unified API is built and put in the jar beside the page. Read
 * from the jar the first time the page asks for them.
 */
final class ConsoleComponents {
    private ConsoleComponents() {
    }

    /** A bundled file: its content type and its bytes. */
    record File(String contentType, byte[] bytes) {
    }

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "/console-components.js", "text/javascript; charset=utf-8",
            "/console-components.css", "text/css; charset=utf-8");

    /** Read once; an absent file is not kept, so the jar is asked again. */
    private static final Map<String, File> FILES = new ConcurrentHashMap<>();

    /** Whether {@code path} names one of the bundled files. */
    static boolean serves(String path) {
        return CONTENT_TYPES.containsKey(path);
    }

    /** The bundled file at {@code path}, or null when the jar has none (built without its frontend). */
    static File file(String path) {
        String type = CONTENT_TYPES.get(path);
        if (type == null) {
            return null;
        }
        return FILES.computeIfAbsent(path, p -> {
            try (InputStream in = ConsoleComponents.class.getResourceAsStream(p.substring(1))) {
                return in == null ? null : new File(type, in.readAllBytes());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
