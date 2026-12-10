package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Runs compared as problems (#1057): the scenarios that differ the same way are one, as failures are. */
class ComparedProblemsTest {

    private static ScenarioResult scenario(String cls, String tool, String status, String replay) {
        String failure = status.equals("failed") ? """
                "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "message": "failed",
                            "stepIndex": "2", "expected": "text “Saved”", "found": "none"},""" : "";
        String json = """
                {"schemaVersion": 1, "testClass": "demo.%s", "testMethod": "saves", "displayName": "saves",
                 "tool": "%s", "status": "%s", "startedAt": "2026-12-10T10:00:00Z", "durationMs": 10, %s %s
                 "steps": [{"type": "step", "index": "1", "number": 1, "text": "open Profile", "verb": "open", "status": "passed"},
                           {"type": "step", "index": "2", "number": 2, "text": "see text “Saved”", "verb": "see", "status": "%s"}]}"""
                .formatted(cls, tool, status, failure, replay == null ? "" : "\"replay\": \"" + replay + "\",", status);
        return ScenarioResult.parse(json, "evidence-" + tool + "/" + cls + "/saves/");
    }

    @Test
    void scenariosThatFailTheSameWayOnOneTestingToolOnlyAreOneProblemRecheckedTogether() {
        List<ScenarioResult> here = List.of(
                scenario("ProfileTest", "playwright", "failed",
                        "mvn test -Dtest=ProfileTest#saves -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright"),
                scenario("AccountTest", "playwright", "failed", null));
        List<ScenarioResult> there = List.of(scenario("ProfileTest", "browserless", "passed", null),
                scenario("AccountTest", "browserless", "passed", null));
        List<RunComparison> comparisons = RunComparison.of("playwright", here, there);

        List<RunProblems.Problem> problems = ComparedProblems.compared("playwright", comparisons,
                RunProblems.Views.of(here), null);

        assertEquals(1, problems.size(), problems.toString());
        RunProblems.Problem p = problems.get(0);
        assertEquals("Passes on Browserless, fails on Playwright at step 2", p.title());
        assertEquals("On Playwright: Expected text “Saved”, found none. 2 tests do this.", p.detail());
        assertEquals(List.of("Profile"), p.views());
        assertEquals(here, p.scenarios());
        Map<String, Object> json = p.asJson(s -> s.evidenceKey() + "/");
        @SuppressWarnings("unchecked")
        Map<String, Object> compared = (Map<String, Object>) json.get("compared");
        assertFalse(compared.containsKey("parityCheck"));
        // the other run isn't in this report: its side has no directory
        @SuppressWarnings("unchecked")
        Map<String, Object> other = (Map<String, Object>) ((List<?>) compared.get("sides")).get(0);
        assertEquals("browserless", other.get("tool"));
        assertFalse(other.containsKey("evidenceDir"));
        // both tests, by their own line where there is one: the Replay settings left out
        String recheck = (String) compared.get("recheck");
        assertTrue(recheck.endsWith("; mvn test -Dtest='ProfileTest#saves,AccountTest#saves' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.evidence-dir=target/unified-recheck/playwright"
                + " -Dvaadin.testing.user-steps.compare-dir=target/unified-recheck/browserless"), recheck);
        assertTrue(recheck.startsWith("mvn test -Dtest='ProfileTest#saves,AccountTest#saves' -Dvaadin.testing.tool=browserless"
                + " -Dvaadin.testing.evidence-dir=target/unified-recheck/browserless; "), recheck);
    }
}
