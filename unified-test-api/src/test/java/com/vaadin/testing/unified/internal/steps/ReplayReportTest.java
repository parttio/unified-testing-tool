package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/** What a Replay says about itself (ADR 0026): its header and its verdict, from the run it replays and its own. */
class ReplayReportTest {

    private static final Instant ORIGINAL_START = Instant.parse("2026-11-29T14:02:31Z");

    /** The run being replayed, as its local evidence tells it. */
    private static ReplayReport.Origin local(String status, String failedAt, String tool, String browser) {
        return new ReplayReport.Origin("../../summary.json", "../../report.html", "3f2a9c1", false, tool, browser,
                status, failedAt, ORIGINAL_START);
    }

    /** The run being replayed, as a Replay line from CI tells it. */
    private static ReplayReport.Origin ci(String status, String failedAt, String tool, String browser) {
        return new ReplayReport.Origin(null, null, "3f2a9c1", true, tool, browser, status, failedAt, null);
    }

    /** The Replay's own {@code user-steps.json}: five User Steps, and a failure at {@code failedAt} unless null. */
    static ScenarioResult replayed(String tool, String browser, String failedAt) {
        return replayed(tool, browser, failedAt, java.util.Map.of());
    }

    /** {@link #replayed(String, String, String)}, with more fields on some steps, by index: {@code "\"retried\": true"}. */
    static ScenarioResult replayed(String tool, String browser, String failedAt, java.util.Map<Integer, String> more) {
        StringBuilder steps = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            steps.append(i == 1 ? "" : ", ").append("{\"type\": \"step\", \"index\": \"").append(i)
                    .append("\", \"number\": ").append(i).append(", \"text\": \"step ").append(i).append("\"")
                    .append(more.containsKey(i) ? ", " + more.get(i) : "").append("}");
        }
        String json = "{\"schemaVersion\": 1, \"testClass\": \"demo.EditPersonTest\", \"testMethod\": \"renamesAPerson\","
                + " \"displayName\": \"renames a person\", \"tool\": \"" + tool + "\""
                + (browser == null ? "" : ", \"browser\": \"" + browser + "\"") + ", \"invocation\": 2,"
                + " \"status\": \"" + (failedAt == null ? "passed" : "failed") + "\","
                + " \"startedAt\": \"2026-11-30T09:00:00Z\", \"durationMs\": 1200, \"stepCount\": 5,"
                + (failedAt == null ? ""
                        : " \"failure\": {\"type\": \"java.lang.AssertionError\", \"message\": \"no\", \"stepIndex\": \""
                                + failedAt + "\"},")
                + " \"steps\": [" + steps + "]}";
        return ScenarioResult.parse(json, "replay/EditPersonTest.renamesAPerson[2]/EditPersonTest/renamesAPerson[2]/");
    }

    private static ReplayReport report(ScenarioResult replay, ReplayReport.Origin origin) {
        return ReplayReport.of(replay, origin, "3", "visible", null);
    }

    @Test
    void aPassOnTheSameMachineToolAndBrowserIsFlaky() {
        ReplayReport report = report(replayed("selenium", "chrome", null), local("failed", "3", "selenium", "chrome"));

        assertEquals("flaky", report.verdict());
        assertEquals(List.of("Replay of EditPersonTest › renames a person, held before User Step 3 of 5",
                "  on selenium (chrome), visible",
                "  Original run: ../../report.html (failed at User Step 3, 2026-11-29 14:02 UTC)",
                "  Verdict: flaky — passed on the same machine, tool and browser"), report.header());
    }

    @Test
    void aCiFailureThatPassesHereIsNotFlakyButPassesLocally() {
        ReplayReport report = report(replayed("selenium", "chrome", null), ci("failed", "3", "selenium", "chrome"));

        assertEquals("passes-locally", report.verdict());
        assertEquals("  Original run: CI at 3f2a9c1 (its report is in the CI run's artifacts)", report.header().get(2));
        assertEquals("  Verdict: passes-locally — passed locally on selenium (chrome); CI failed at User Step 3."
                + " Not called flaky: CI's data, machine or timing may differ", report.header().get(3));
    }

    @Test
    void failingAtTheSameStepAgain() {
        ReplayReport report = report(replayed("selenium", "chrome", "3"), local("failed", "3", "selenium", "chrome"));

        assertEquals("fails-at-same-step", report.verdict());
        assertEquals("  Verdict: fails-at-same-step — fails at User Step 3 again", report.header().get(3));
    }

    @Test
    void failingAtTheSameStepOnAnotherToolSaysItIsNotSpecificToTheFirst() {
        ReplayReport report = report(replayed("playwright", "firefox", "3"), local("failed", "3", "selenium", "chrome"));

        assertEquals("fails-at-same-step", report.verdict());
        assertEquals("  Verdict: fails-at-same-step — fails at User Step 3 on playwright (firefox) too:"
                + " not specific to selenium (chrome)", report.header().get(3));
    }

    @Test
    void failingAtAnotherStep() {
        ReplayReport report = report(replayed("selenium", "chrome", "4"), local("failed", "3", "selenium", "chrome"));

        assertEquals("fails-at-other-step", report.verdict());
        assertEquals("  Verdict: fails-at-other-step — fails at User Step 4; the run failed at User Step 3",
                report.header().get(3));
    }

    @Test
    void aPassOnAnotherToolOrBrowserIsNotCalledFlaky() {
        for (ScenarioResult elsewhere : List.of(replayed("playwright", "firefox", null),
                replayed("selenium", "firefox", null))) {
            ReplayReport report = report(elsewhere, local("failed", "3", "selenium", "chrome"));

            assertEquals("passed-elsewhere", report.verdict());
            assertEquals("  Verdict: passed-elsewhere — passed on " + ReplayReport.ranOn(elsewhere.tool(),
                    elsewhere.browser()) + "; the run failed on selenium (chrome). Not called flaky: replay on"
                    + " selenium (chrome) to tell", report.header().get(3));
        }
    }

    @Test
    void aCiFailureThatPassesHereOnAnotherToolIsPassedElsewhere() {
        ReplayReport report = report(replayed("playwright", "chromium", null), ci("failed", "3", "browserless", null));

        assertEquals("passed-elsewhere", report.verdict());
    }

    @Test
    void replayingAPassingScenarioJustReportsItsResult() {
        ReplayReport passes = report(replayed("selenium", "chrome", null), local("passed", null, "selenium", "chrome"));
        ReplayReport fails = report(replayed("selenium", "chrome", "4"), local("passed", null, "selenium", "chrome"));

        assertEquals("passed", passes.verdict());
        assertEquals("  Original run: ../../report.html (passed, 2026-11-29 14:02 UTC)", passes.header().get(2));
        assertEquals("  Verdict: passed — the replayed scenario had passed; the Replay passed", passes.header().get(3));
        assertEquals("passed", fails.verdict());
        assertEquals("  Verdict: passed — the replayed scenario had passed; the Replay fails at User Step 4",
                fails.header().get(3));
    }

    /** Step 3 edited and retried, step 4 bypassed, as the Replay's {@code user-steps.json} marks them (#908). */
    private static final java.util.Map<Integer, String> CHANGED = java.util.Map.of(
            3, "\"status\": \"passed\", \"edited\": \"page.find(UnifiedButton.class).withText(\\\"Save\\\").click()\", "
                    + "\"retried\": true",
            4, "\"status\": \"failed\", \"bypassed\": true");

    @Test
    void aPassWithAnEditedRetriedOrBypassedStepIsPassedWithChangesNeverFlakyOrPassesLocally() {
        for (ReplayReport.Origin origin : List.of(local("failed", "3", "selenium", "chrome"),
                ci("failed", "3", "selenium", "chrome"), local("failed", "3", "playwright", "firefox"))) {
            ReplayReport report = report(replayed("selenium", "chrome", null, CHANGED), origin);

            assertEquals("passed-with-changes", report.verdict(), origin.toString());
            assertEquals("  Verdict: passed-with-changes — passed only with changes the test doesn't have: User Step 3"
                    + " edited and retried, User Step 4 bypassed. Not a pass of the test as it is", report.header().get(3));
        }
    }

    @Test
    void theReportListsTheEditedRetriedAndBypassedSteps() {
        ReplayReport report = report(replayed("selenium", "chrome", null, CHANGED), local("failed", "3", "selenium",
                "chrome"));

        assertEquals(new ReplayReport.Changes(List.of("3"), List.of("3"), List.of("4")), report.changes());
        assertEquals(new ReplayReport.Changes(List.of(), List.of(), List.of()),
                report(replayed("selenium", "chrome", null), local("failed", "3", "selenium", "chrome")).changes());
    }

    @Test
    void aPassWithChangesIsPassedWithChangesEvenWhenTheReplayedScenarioHadPassed() {
        ReplayReport report = report(replayed("selenium", "chrome", null, CHANGED), local("passed", null, "selenium",
                "chrome"));

        assertEquals("passed-with-changes", report.verdict());
    }

    @Test
    void aReplayThatFailsWithChangesStillFails() {
        ReplayReport report = report(replayed("selenium", "chrome", "5", CHANGED), local("failed", "3", "selenium",
                "chrome"));

        assertEquals("fails-at-other-step", report.verdict());
    }

    @Test
    void aRetryAloneIsAChangeToo() {
        ReplayReport report = report(replayed("selenium", "chrome", null, java.util.Map.of(2, "\"retried\": true")),
                local("failed", "2", "selenium", "chrome"));

        assertEquals("passed-with-changes", report.verdict());
        assertEquals("  Verdict: passed-with-changes — passed only with changes the test doesn't have: User Step 2"
                + " retried. Not a pass of the test as it is",
                report.header().get(3));
    }

    @Test
    void withoutTheOriginalRunsEvidenceThereIsNoVerdict() {
        ReplayReport report = report(replayed("selenium", "chrome", null), ReplayReport.Origin.unknown());

        assertNull(report.verdict());
        assertEquals(List.of("  Original run: not on this machine (no evidence of it in the evidence directory)",
                "  Verdict: none — nothing is known about the run being replayed"), report.header().subList(2, 4));
    }

    @Test
    void aReplayEndedWithEndHasNoVerdict() {
        String ended = "{\"schemaVersion\": 1, \"testClass\": \"demo.EditPersonTest\", \"testMethod\": \"renamesAPerson\","
                + " \"tool\": \"selenium\", \"browser\": \"chrome\", \"status\": \"failed\", \"steps\": [],"
                + " \"failure\": {\"type\": \"com.vaadin.testing.unified.internal.console.Replay$Ended\"}}";

        ReplayReport report = report(ScenarioResult.parse(ended, ""), local("failed", "3", "selenium", "chrome"));

        assertNull(report.verdict());
        assertEquals(List.of("Replay of EditPersonTest › renamesAPerson, set to hold before step 3, which it never"
                + " reached", "  on selenium (chrome), visible"), report.header().subList(0, 2));
        assertEquals("  Verdict: none — the Replay was ended before the test's end", report.header().get(3));
    }

    /** The Replay's own {@code user-steps.json} after {@code end} before step 3: steps 1 and 2 ran, 3 never did. */
    private static ScenarioResult endedBeforeStep3() {
        return ScenarioResult.parse("{\"schemaVersion\": 1, \"testClass\": \"demo.EditPersonTest\","
                + " \"testMethod\": \"renamesAPerson\", \"tool\": \"selenium\", \"browser\": \"chrome\","
                + " \"status\": \"failed\", \"steps\": [{\"type\": \"step\", \"index\": \"1\", \"text\": \"step 1\"},"
                + " {\"type\": \"step\", \"index\": \"2\", \"text\": \"step 2\"}],"
                + " \"failure\": {\"type\": \"com.vaadin.testing.unified.internal.console.Replay$Ended\"}}", "");
    }

    @Test
    void aReplayEndedWhereItHeldSaysItHeldThereNotThatItNeverReachedIt() {
        ReplayReport report = ReplayReport.of(endedBeforeStep3(), local("failed", "3", "selenium", "chrome"), "3",
                "visible", new ReplayReport.Held("3", false, "click button “Save”"));

        assertEquals("Replay of EditPersonTest › renamesAPerson, held before User Step 3 of 3",
                report.header().get(0));
    }

    @Test
    void aReplayEndedWhereItHeldBeforeABackendStepNamesIt() {
        ReplayReport report = ReplayReport.of(endedBeforeStep3(), local("failed", "3", "selenium", "chrome"), "3",
                "visible", new ReplayReport.Held("3", true, "backend: person is stored"));

        assertEquals("Replay of EditPersonTest › renamesAPerson, held before Backend Step 3 of 3",
                report.header().get(0));
    }

    @Test
    void aReplayEndedWhereItHeldBeforeANestedStepGivesNoCount() {
        ReplayReport report = ReplayReport.of(endedBeforeStep3(), local("failed", "2.1", "selenium", "chrome"), "2.1",
                "visible", new ReplayReport.Held("2.1", false, "click row “Alan Turing”"));

        assertEquals("Replay of EditPersonTest › renamesAPerson, held before User Step 2.1", report.header().get(0));
    }

    @Test
    void aReplayEndedWhereItHeldBeforeAStepWithoutTextNamesTheStepOnly() {
        ReplayReport report = ReplayReport.of(endedBeforeStep3(), local("failed", "3", "selenium", "chrome"), "3",
                "visible", new ReplayReport.Held("3", false, ""));

        assertEquals("Replay of EditPersonTest › renamesAPerson, held before step 3", report.header().get(0));
    }

    // ---------------------------------------------------------------- the run being replayed

    @Test
    void aLocalRunIsReadFromItsUserStepsJson() {
        String userSteps = "{\"schemaVersion\": 1, \"testClass\": \"demo.EditPersonTest\", \"testMethod\": \"renamesAPerson\","
                + " \"tool\": \"selenium\", \"browser\": \"chrome\", \"commit\": \"3f2a9c1e5b\", \"status\": \"failed\","
                + " \"startedAt\": \"2026-11-29T14:02:31Z\", \"failure\": {\"type\": \"x\", \"stepIndex\": \"2.1\"},"
                + " \"steps\": []}";

        assertEquals(new ReplayReport.Origin("../../summary.json", "../../report.html", "3f2a9c1", false, "selenium",
                "chrome", "failed", "2.1", ORIGINAL_START),
                ReplayReport.Origin.ofEvidence(userSteps, "../../summary.json", "../../report.html"));
    }

    @Test
    void aCiRunIsReadFromTheReplayLine() {
        assertEquals(ci("failed", "3", "selenium", "chrome"),
                ReplayReport.Origin.ofCi("3f2a9c1", "selenium/chrome,failed:3", "9"));
        assertEquals(ci("passed", null, "browserless", null),
                ReplayReport.Origin.ofCi("3f2a9c1", "browserless,passed", "9"));
    }

    @Test
    void aCiLineWithoutTheOriginIsAFailureAtTheHeldStepWhereTheReplayRuns() {
        ReplayReport.Origin origin = ReplayReport.Origin.ofCi("3f2a9c1", null, "3");

        assertEquals("passes-locally", report(replayed("selenium", "chrome", null), origin).verdict());
        assertEquals("fails-at-same-step", report(replayed("selenium", "chrome", "3"), origin).verdict());
    }
}
