package com.vaadin.testing.unified.internal.console;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The Unified Console's page for a person (#778): the same commands and answers as {@code UnifiedConsole.java},
 * rendered. A shell whose regions are small Lit components, plain ES modules served from this jar under
 * {@value #PATH} with the token (#933); Lit and the Vaadin components come from the CDN (ADR 0030). The page reads its
 * token from its own URL.
 */
final class ConsolePage {
    private ConsolePage() {
    }

    /** Where the endpoint serves the page's own files. */
    static final String PATH = "/console/";

    /** The page's own files, in {@code page/} beside the shell: the only ones served under {@value #PATH}. */
    static final List<String> FILES = List.of("boot.js", "console-page.css", "main.js", "store.js", "commands.js",
            "clipboard.js", "held-code.js", "held-result.js", "held-step.js", "answers.js", "top-bar.js", "unsaved.js",
            "scenario.js", "tabs.js", "page.js", "page-now.js", "pick.js", "history.js");

    private static final String TEMPLATE = load("console-page.html");

    private static final String IMPORT_MAP_START = "<script type=\"importmap\">";

    /**
     * The page for a Replay of {@code scenario}, and the hash of its import map, which the page's
     * Content-Security-Policy allows instead of any inline script.
     */
    record Page(String html, String importMapHash) {
    }

    /** The page for a Replay of {@code scenario}, whose files are asked for with {@code token}. */
    static Page page(String scenario, String token) {
        String html = TEMPLATE.replace("{{pageModules}}", pageModules(token))
                .replace("{{token}}", token)
                .replace("{{scenario}}", escape(scenario));
        int start = html.indexOf(IMPORT_MAP_START) + IMPORT_MAP_START.length();
        String importMap = html.substring(start, html.indexOf("</script>", start));
        return new Page(html, "'sha256-" + Base64.getEncoder().encodeToString(sha256(importMap)) + "'");
    }

    /** A file of the page, or null when it is not one. */
    static byte[] file(String name) {
        return FILES.contains(name) ? load("page/" + name).getBytes(StandardCharsets.UTF_8) : null;
    }

    /**
     * The import map's entries for the page's own modules: each one's URL, with the token. A module imports another
     * by its plain relative URL, which resolves to the entry's key. {@code boot.js} is a classic script, not a module.
     */
    private static String pageModules(String token) {
        return FILES.stream().filter(f -> f.endsWith(".js") && !f.equals("boot.js"))
                .map(f -> "  \"" + PATH + f + "\": \"" + PATH + f + "?token=" + token + "\"")
                .collect(Collectors.joining(",\n"));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static byte[] sha256(String text) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String load(String name) {
        try (InputStream in = ConsolePage.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException(name + " is missing from the Unified API's jar");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
