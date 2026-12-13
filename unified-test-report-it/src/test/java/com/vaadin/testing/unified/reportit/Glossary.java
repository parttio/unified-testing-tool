package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The glossary the report ships, {@code glossary.js}, read as the page reads it: each word and its definition, in
 * order. Its value is JSON, so a test can read it (#1084).
 */
final class Glossary {

    private static final String FILE = "/com/vaadin/testing/unified/internal/report/glossary.js";

    private Glossary() {
    }

    /** Each word, to its definition. */
    @SuppressWarnings("unchecked")
    static Map<String, String> read() {
        try (InputStream in = Glossary.class.getResourceAsStream(FILE)) {
            String js = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String json = js.substring(js.indexOf('[', js.indexOf("window.unifiedGlossary")), js.lastIndexOf(']') + 1);
            Map<String, String> words = new LinkedHashMap<>();
            for (Object entry : (List<Object>) JsonReader.parse(json)) {
                Map<String, Object> e = (Map<String, Object>) entry;
                words.put((String) e.get("term"), (String) e.get("def"));
            }
            return words;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
