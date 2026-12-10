package com.vaadin.testing.unified.internal.steps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The summary a comparison of runs opens in the Unified Report with (#1035): each Testing Tool's {@code summary.json}
 * made into one. Its {@code runs} say what each Testing Tool ran; each scenario carries its {@code tool}, each
 * comparison the Testing Tool it is {@code of}; the counts are all of them together; its {@code problems} are the
 * runs' differences and the failures they share (#1057). {@code CompareRuns} writes it as the comparison's
 * {@code summary.json}, and into its {@code data.js}.
 */
public final class RunsComparedJson {
    private RunsComparedJson() {}

    /**
     * @param byTool each Testing Tool's {@code summary.json}, by the Testing Tool as {@code vaadin.testing.tool} names
     *        it
     * @param reference the Testing Tool the others are compared with
     */
    public static String json(Map<String, String> byTool, String reference) {
        return json(byTool, reference, null, List.of());
    }

    /**
     * With the runs' problems (#1057), as a run's {@code summary.json} has its own: what the report opens on.
     *
     * @param headline the runs in one sentence; null without problems
     * @param problems each as {@code summary.json} has it, the scenarios by their directory from the report
     */
    public static String json(Map<String, String> byTool, String reference, String headline,
            List<Map<String, Object>> problems) {
        Map<String, Object> out = new LinkedHashMap<>();
        List<Object> runs = new ArrayList<>();
        List<Object> compared = new ArrayList<>();
        List<Object> scenarios = new ArrayList<>();
        long passed = 0;
        long failed = 0;
        long skipped = 0;
        for (Map.Entry<String, String> e : byTool.entrySet()) {
            @SuppressWarnings("unchecked")
            Map<String, Object> summary = (Map<String, Object>) JsonReader.parse(e.getValue());
            Map<String, Object> run = new LinkedHashMap<>();
            for (String key : List.of("tool", "browser", "status", "startedAt", "durationMs", "commit",
                    "uncommittedChanges", "passed", "failed", "skipped")) {
                if (summary.containsKey(key)) {
                    run.put(key, summary.get(key));
                }
            }
            runs.add(run);
            passed += ((Number) summary.get("passed")).longValue();
            failed += ((Number) summary.get("failed")).longValue();
            skipped += ((Number) summary.get("skipped")).longValue();
            for (Object c : list(summary.get("comparedWith"))) {
                Map<String, Object> of = new LinkedHashMap<>();
                of.put("of", summary.get("tool"));
                of.putAll(map(c));
                compared.add(of);
            }
            for (Object s : list(summary.get("scenarios"))) {
                Map<String, Object> scenario = new LinkedHashMap<>();
                scenario.put("tool", summary.get("tool"));
                scenario.putAll(map(s));
                scenarios.add(scenario);
            }
        }
        out.put("schemaVersion", (long) RunSummaryJson.SCHEMA_VERSION);
        out.put("tool", reference);
        out.put("reference", reference);
        out.put("runs", runs);
        out.put("status", failed > 0 ? "failed" : "passed");
        out.put("passed", passed);
        out.put("failed", failed);
        out.put("skipped", skipped);
        if (headline != null) {
            out.put("headline", headline);
            if (!problems.isEmpty()) {
                out.put("problems", problems);
            }
        }
        if (!compared.isEmpty()) {
            out.put("comparedWith", compared);
        }
        out.put("scenarios", scenarios);
        UserStepsReport.Json json = new UserStepsReport.Json();
        json.any(out);
        return json + "\n";
    }

    private static List<?> list(Object value) {
        return value instanceof List<?> l ? l : List.of();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return (Map<String, Object>) value;
    }
}
