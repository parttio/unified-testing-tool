package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The summary of runs compared: each Testing Tool's {@code summary.json} made into one, with the runs' To-dos. */
class RunsComparedJsonTest {

    private static String run(String tool, int passed, int failed) {
        return """
                {"schemaVersion": 1, "tool": "%s", "status": "%s", "passed": %d, "failed": %d, "skipped": 0,
                 "scenarios": [{"evidenceDir": "EditPersonTest/edits/", "status": "%s"}]}"""
                .formatted(tool, failed > 0 ? "failed" : "passed", passed, failed, failed > 0 ? "failed" : "passed");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> read(String headline, List<Map<String, Object>> todos) {
        Map<String, String> byTool = new LinkedHashMap<>();
        byTool.put("browserless", run("browserless", 1, 0));
        byTool.put("playwright", run("playwright", 0, 1));
        return (Map<String, Object>) JsonReader.parse(RunsComparedJson.json(byTool, "browserless", headline, todos));
    }

    @Test
    void theRunsToDosAreItsTodosNotProblems() {
        // To-do replaces problem (#1080, ADR 0041): the runs' To-dos, as a run's summary.json has its own
        Map<String, Object> todo = Map.of("kind", "compared", "title", "Passes on Browserless, fails on Playwright",
                "scenarios", List.of("../unified-evidence-playwright/EditPersonTest/edits/"));
        Map<String, Object> runs = read("1 test differs on another Testing Tool. 1 thing to do.", List.of(todo));

        assertFalse(runs.containsKey("problems"), runs.keySet().toString());
        assertEquals("1 test differs on another Testing Tool. 1 thing to do.", runs.get("headline"));
        assertEquals(List.of(todo), runs.get("todos"));
        assertEquals(1L, ((Number) runs.get("failed")).longValue());
    }

    @Test
    void withoutToDosThereIsNoTodosArray() {
        Map<String, Object> runs = read("No test fails, and there is nothing to do.", List.of());

        assertFalse(runs.containsKey("todos"), runs.keySet().toString());
        assertFalse(runs.containsKey("problems"), runs.keySet().toString());
        assertEquals(2, ((List<?>) runs.get("scenarios")).size());
    }
}
