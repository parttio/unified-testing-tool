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
 * The Unified Report in live mode (#1036), the Unified Console's page for a person (#778): the same commands and
 * answers as {@code UnifiedConsole.java}, rendered in the report's layout. Its regions are small Lit components, plain
 * ES modules served from this jar under {@value #PATH} with the token (#933); the Vaadin components, Lit, the theme
 * and the report's style are the report's own files, served under {@value #REPORT_PATH}. Nothing comes from the
 * network. The page reads its token from its own URL.
 */
final class ConsolePage {
    private ConsolePage() {
    }

    /** Where the endpoint serves the page's own files. */
    static final String PATH = "/console/";

    /** Where the endpoint serves the report's files the page uses. */
    static final String REPORT_PATH = "/report/";

    /** The report's files the page uses, beside {@code report.html} in the jar: the only ones under {@value #REPORT_PATH}. */
    static final List<String> REPORT_FILES = List.of("aura.css", "report.css", "live-components.js", "lit.js");

    /** The page's own files, in {@code page/} beside the shell: the only ones served under {@value #PATH}. */
    static final List<String> FILES = List.of("live.css", "main.js", "store.js", "commands.js",
            "clipboard.js", "held-code.js", "held-result.js", "held-step.js", "answers.js", "top-bar.js", "unsaved.js",
            "scenario.js", "tabs.js", "page.js", "page-now.js", "pick.js", "history.js");

    private static final String TEMPLATE = load("live.html");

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

    /** One of the report's files the page uses, or null when it is not one. */
    static byte[] reportFile(String name) {
        return REPORT_FILES.contains(name) ? load("/com/vaadin/testing/unified/internal/report/" + name).getBytes(StandardCharsets.UTF_8) : null;
    }

    /**
     * The import map's entries for the page's own modules: each one's URL, with the token. A module imports another
     * by its plain relative URL, which resolves to the entry's key.
     */
    private static String pageModules(String token) {
        return FILES.stream().filter(f -> f.endsWith(".js"))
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
