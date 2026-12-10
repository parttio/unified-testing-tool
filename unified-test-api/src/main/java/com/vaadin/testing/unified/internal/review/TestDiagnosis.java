package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A Test Diagnosis (ADR 0040): an AI Agent's account of why one scenario fails or proves nothing, ending in a decision
 * for the person. It is the file {@code target/unified-review/diagnoses/<scenario>.json} the AI Agent writes when it
 * answers a request; never the run's own text. Schema version 1:
 *
 * <pre>
 * {
 *   "schemaVersion": 1,
 *   "request": 3,                                  the request it answers
 *   "scenario": "CheckoutTest/pays/",              the scenario's evidence directory, as the request names it
 *   "finding": "The receipt is shown in a dialog …", the cause, in a few sentences
 *   "filesRead": ["src/test/java/demo/CheckoutTest.java", …],
 *   "question": "Should the test wait for the dialog, or the view show the receipt inline?",
 *   "options": [
 *     {"label": "Wait for the dialog in the test", "patch": "diff --git a/… b/…\n…", "note": "…"},
 *     {"label": "Change the view back", "patch": null, "note": "…"}
 *   ],
 *   "otherDecisions": ["The test checks no total: add one?"]   optional
 * }
 * </pre>
 *
 * {@link #read} checks it; a file that isn't in the format is shown as its text, with no options.
 */
public record TestDiagnosis(int request, String scenario, String finding, List<String> filesRead, String question,
        List<Option> options, List<String> otherDecisions) {

    /** The most options one decision offers. */
    static final int MAX_OPTIONS = 6;

    /** One way to decide: a label, a patch that makes it (or null), and a note. */
    public record Option(String label, String patch, String note) {
    }

    /** What reading a file gave: the Test Diagnosis, or why it isn't one. */
    public record Read(TestDiagnosis diagnosis, List<String> errors) {

        public boolean valid() {
            return diagnosis != null;
        }
    }

    /**
     * Reads and checks an answer.
     *
     * @param scenario the scenario the request was for: the answer must name it
     * @param request the request's number: the answer must name it
     */
    public static Read read(String json, String scenario, int request) {
        Object parsed;
        try {
            parsed = JsonReader.parse(json);
        } catch (RuntimeException e) {
            return new Read(null, List.of("not JSON: " + e.getMessage()));
        }
        if (!(parsed instanceof Map<?, ?> m)) {
            return new Read(null, List.of("not a JSON object"));
        }
        List<String> errors = new ArrayList<>();
        if (!(m.get("schemaVersion") instanceof Number v) || v.doubleValue() != 1) {
            errors.add("schemaVersion is not 1");
        }
        if (!(m.get("request") instanceof Number n) || n.doubleValue() != request) {
            errors.add("request is not " + request + ", the request it answers");
        }
        if (!scenario.equals(m.get("scenario"))) {
            errors.add("scenario is not \"" + scenario + "\", the scenario of the request");
        }
        String finding = text(m, "finding", errors);
        String question = text(m, "question", errors);
        List<String> filesRead = strings(m.get("filesRead"), "filesRead", errors, true);
        List<String> other = m.containsKey("otherDecisions") && m.get("otherDecisions") != null
                ? strings(m.get("otherDecisions"), "otherDecisions", errors, false) : List.of();
        List<Option> options = new ArrayList<>();
        if (!(m.get("options") instanceof List<?> list) || list.isEmpty()) {
            errors.add("options is not a list of at least one option");
        } else if (list.size() > MAX_OPTIONS) {
            errors.add("options has " + list.size() + " options; at most " + MAX_OPTIONS);
        } else {
            for (int i = 0; i < list.size(); i++) {
                String at = "options[" + i + "]";
                if (!(list.get(i) instanceof Map<?, ?> o)) {
                    errors.add(at + " is not an object");
                    continue;
                }
                String label = text(o, "label", errors, at + ".");
                String note = o.get("note") instanceof String s ? s.strip() : null;
                if (note == null) {
                    errors.add(at + ".note is not a string");
                }
                String patch = null;
                if (!o.containsKey("patch")) {
                    errors.add(at + ".patch is missing: a unified diff, or null for an option with no change to apply");
                } else if (o.get("patch") instanceof String p && !p.isBlank()) {
                    try {
                        if (ReviewCommands.patchedFiles(p).isEmpty()) {
                            errors.add(at + ".patch names no file: it is not a unified diff");
                        }
                    } catch (IllegalArgumentException e) {
                        errors.add(at + ".patch: " + e.getMessage());
                    }
                    patch = p.endsWith("\n") ? p : p + "\n";
                } else if (o.get("patch") != null) {
                    errors.add(at + ".patch is not a unified diff or null");
                }
                options.add(new Option(label, patch, note));
            }
        }
        if (!errors.isEmpty()) {
            return new Read(null, List.copyOf(errors));
        }
        return new Read(new TestDiagnosis(request, scenario, finding, filesRead, question, List.copyOf(options), other),
                List.of());
    }

    private static String text(Map<?, ?> m, String key, List<String> errors) {
        return text(m, key, errors, "");
    }

    private static String text(Map<?, ?> m, String key, List<String> errors, String at) {
        if (m.get(key) instanceof String s && !s.isBlank()) {
            return s.strip();
        }
        errors.add(at + key + " is not a text");
        return null;
    }

    private static List<String> strings(Object value, String key, List<String> errors, boolean oneAtLeast) {
        if (!(value instanceof List<?> list) || (oneAtLeast && list.isEmpty())
                || list.stream().anyMatch(o -> !(o instanceof String s) || s.isBlank())) {
            errors.add(key + " is not a list of " + (oneAtLeast ? "at least one " : "") + "text");
            return List.of();
        }
        return list.stream().map(o -> ((String) o).strip()).toList();
    }

    /** As the API sends it. */
    Map<String, Object> json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("request", request);
        m.put("scenario", scenario);
        m.put("finding", finding);
        m.put("filesRead", filesRead);
        m.put("question", question);
        List<Object> list = new ArrayList<>();
        for (Option o : options) {
            Map<String, Object> om = new LinkedHashMap<>();
            om.put("label", o.label());
            om.put("patch", o.patch());
            om.put("note", o.note());
            list.add(om);
        }
        m.put("options", list);
        m.put("otherDecisions", otherDecisions);
        return m;
    }
}
