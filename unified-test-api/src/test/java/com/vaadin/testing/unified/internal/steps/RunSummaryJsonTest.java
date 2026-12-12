package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** {@code summary.json}: the run's verdict as data, from the same run as {@code summary.md}. */
class RunSummaryJsonTest {

    private static final String DIR = "target/surefire-reports/unified-evidence/";

    private static ScenarioResult scenario(String json, String evidence) {
        return ScenarioResult.parse(json, DIR + evidence + "/");
    }

    private static List<ScenarioResult> run() {
        return List.of(scenario(RunSummaryTest.ORDER_FAILED, "OrderTest/totals"),
                scenario(RunSummaryTest.EDIT_PERSON, "EditPersonTest/editsAPerson"),
                scenario(RunSummaryTest.CHECKOUT_FAILED, "CheckoutTest$AsGuest/paysByCard"),
                scenario(RunSummaryTest.ABORTED, "OrderTest/onlyOnFriday"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> read(RunSummary summary, Map<String, List<String>> evidence) {
        String json = new RunSummaryJson(summary, s -> evidence.getOrDefault(s.testMethod(), List.of())).json();
        return (Map<String, Object>) JsonReader.parse(json);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> scenarioOf(Map<String, Object> run, String method) {
        return ((List<Map<String, Object>>) run.get("scenarios")).stream()
                .filter(s -> method.equals(s.get("testMethod"))).findFirst().orElseThrow();
    }

    private static String withBrowser(String json, String browser, Integer invocation) {
        return json.replaceFirst("\"tool\":\\s*\"([a-z]+)\"", "\"tool\": \"$1\", \"browser\": \"" + browser + "\""
                + (invocation == null ? "" : ", \"invocation\": " + invocation));
    }

    @Test
    @SuppressWarnings("unchecked")
    void theRunsToDosAreItsTodosNotProblems() {
        // To-do replaces problem (#1080, ADR 0041): the run's To-dos, in the order to do them, under todos
        Map<String, Object> run = read(new RunSummary("Playwright", run(), 0, null), Map.of());

        assertFalse(run.containsKey("problems"), run.keySet().toString());
        List<Map<String, Object>> todos = (List<Map<String, Object>>) run.get("todos");
        assertFalse(todos.isEmpty(), run.toString());
        assertEquals("fails", todos.get(0).get("kind"));
        assertTrue(((List<?>) todos.get(0).get("scenarios")).stream().allMatch(d -> String.valueOf(d).endsWith("/")),
                todos.toString());
    }

    @Test
    void theRunAndEachScenarioNameTheirBrowserAndInvocation() {
        List<ScenarioResult> scenarios = List.of(
                scenario(withBrowser(RunSummaryTest.ORDER_FAILED, "chromium", 2), "OrderTest/totals[2]"),
                scenario(withBrowser(RunSummaryTest.EDIT_PERSON, "chromium", null), "EditPersonTest/editsAPerson"));
        Map<String, Object> run = read(new RunSummary("Playwright", scenarios, 0, null), Map.of());

        assertEquals("chromium", run.get("browser"));
        assertEquals("chromium", scenarioOf(run, "totals").get("browser"));
        assertEquals(2L, ((Number) scenarioOf(run, "totals").get("invocation")).longValue());
        assertNull(scenarioOf(run, "editsAPerson").get("invocation"));
    }

    @Test
    void aRunOnSeveralBrowsersNamesThemOnItsScenariosOnly() {
        List<ScenarioResult> scenarios = List.of(
                scenario(withBrowser(RunSummaryTest.ORDER_FAILED, "chromium", null), "OrderTest/totals"),
                scenario(withBrowser(RunSummaryTest.EDIT_PERSON, "firefox", null), "EditPersonTest/editsAPerson"));
        Map<String, Object> run = read(new RunSummary("Playwright", scenarios, 0, null), Map.of());

        assertFalse(run.containsKey("browser"));
        assertEquals("firefox", scenarioOf(run, "editsAPerson").get("browser"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void theSettingsGivenOnTheCommandLineAreRecorded() {
        String json = new RunSummaryJson(new RunSummary("Playwright", run(), 0, null), s -> List.of(),
                Map.of("vaadin.testing.tool", "playwright", "vaadin.testing.layout-findings", "fail")).json();
        Map<String, Object> run = (Map<String, Object>) JsonReader.parse(json);

        assertEquals(Map.of("vaadin.testing.tool", "playwright", "vaadin.testing.layout-findings", "fail"),
                run.get("settings"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void theModulesDirectoryAndTheCiRunAreRecordedForTheReviewServer() {
        String json = new RunSummaryJson(new RunSummary("Playwright", run(), 0, null), s -> List.of(), Map.of(), null,
                RunSummaryJson::dirInRun, "unified-test-demo",
                "https://github.com/acme/app/actions/runs/42").json();

        assertEquals("unified-test-demo", ((Map<String, Object>) JsonReader.parse(json)).get("moduleDir"));
        assertEquals("https://github.com/acme/app/actions/runs/42", ((Map<String, Object>) JsonReader.parse(json)).get("runUrl"));
        assertFalse(read(new RunSummary("Playwright", run(), 0, null), Map.of()).containsKey("moduleDir"));
    }

    @Test
    void withoutSettingsOnTheCommandLineThereIsNoSettingsObject() {
        assertFalse(read(new RunSummary("Playwright", run(), 0, null), Map.of()).containsKey("settings"));
    }

    @Test
    void aPassingRunIsShort() {
        RunSummary summary = new RunSummary("Browserless",
                List.of(scenario(RunSummaryTest.EDIT_PERSON, "EditPersonTest/editsAPerson")), 0, null);

        assertEquals("""
                {
                  "schemaVersion": 1,
                  "tool": "browserless",
                  "status": "passed",
                  "startedAt": "2026-11-16T10:00:01Z",
                  "durationMs": 1200,
                  "passed": 1,
                  "failed": 0,
                  "skipped": 0,
                  "headline": "No test fails, and there is nothing to do.",
                  "scenarios": [
                    {
                      "testClass": "demo.EditPersonTest",
                      "testMethod": "editsAPerson",
                      "displayName": "Editing a person updates the grid",
                      "status": "passed",
                      "startedAt": "2026-11-16T10:00:01Z",
                      "durationMs": 1200,
                      "evidenceDir": "EditPersonTest/editsAPerson/",
                      "userSteps": "EditPersonTest/editsAPerson/user-steps.json"
                    }
                  ]
                }
                """, new RunSummaryJson(summary, s -> List.of()).json());
    }

    @Test
    void theHeaderHasTheVerdictTheCountsAndTheRunsTime() {
        Map<String, Object> run = read(new RunSummary("Playwright", run(), 2, null), Map.of());

        assertEquals(1L, run.get("schemaVersion"));
        assertEquals("playwright", run.get("tool"));
        assertEquals("failed", run.get("status"));
        assertEquals(1L, run.get("passed"));
        assertEquals(2L, run.get("failed"));
        assertEquals(3L, run.get("skipped"), "two skipped without running, one aborted");
        assertEquals("2026-11-16T10:00:01Z", run.get("startedAt"));
        assertEquals(3_001L, run.get("durationMs"), "to the end of the scenario that ended last");
        assertFalse(run.containsKey("changedSince"));
        assertEquals(4, ((List<?>) run.get("scenarios")).size());
    }

    @Test
    void aFailedScenarioCarriesItsFailureAsInUserStepsJson() {
        Map<String, Object> run = read(new RunSummary("Playwright", run(), 0, null),
                Map.of("paysByCard", List.of("demo.CheckoutTest$AsGuest.paysByCard.png",
                        "CheckoutTest$AsGuest/paysByCard/trace.zip")));

        Map<String, Object> failed = scenarioOf(run, "paysByCard");
        assertEquals("failed", failed.get("status"));
        assertEquals("CheckoutTest$AsGuest/paysByCard/", failed.get("evidenceDir"));
        assertEquals("click button “Pay `now`”", failed.get("failedStep"));
        assertEquals(scenario(RunSummaryTest.CHECKOUT_FAILED, "x/y").failure(), failed.get("failure"));
        assertEquals("mvn test -Dtest='CheckoutTest$AsGuest#paysByCard' -Dvaadin.testing.replay.step=1.2"
                + " -Dvaadin.testing.tool=playwright", ((Map<?, ?>) failed.get("failure")).get("replay"),
                "the Replay line, as in the failure message");
        assertEquals(List.of("demo.CheckoutTest$AsGuest.paysByCard.png", "CheckoutTest$AsGuest/paysByCard/trace.zip"),
                failed.get("evidence"));

        Map<String, Object> outsideAStep = scenarioOf(run, "totals");
        assertFalse(outsideAStep.containsKey("failedStep"));
        assertFalse(outsideAStep.containsKey("evidence"));
        assertEquals("expected: <3> but was: <4>", ((Map<?, ?>) outsideAStep.get("failure")).get("message"));

        Map<String, Object> passed = scenarioOf(run, "editsAPerson");
        assertNull(passed.get("failure"));
        assertEquals("aborted", scenarioOf(run, "onlyOnFriday").get("status"));
    }

    @Test
    void inAPullRequestChangedScenariosSayWhyAndHowTheirStepsDiffer() {
        String checkout = "unified-test-demo/src/test/java/demo/CheckoutTest.java";
        ChangedFiles changes = ChangedFiles.of("origin/main",
                List.of(checkout, "unified-test-demo/src/test/java/demo/tasks/PeopleTasks.java"), List.of(),
                Map.of(checkout, "class CheckoutTest { void other() {} }"));
        BaseRun base = BaseRun.of(List.of(scenario(RunSummaryTest.EDIT_PERSON.replace("open People", "open Home"),
                "EditPersonTest/editsAPerson")), "playwright");

        Map<String, Object> run = read(new RunSummary("Playwright", run(), 0, changes, base), Map.of());

        assertEquals("origin/main", run.get("changedSince"));
        Map<String, Object> changed = scenarioOf(run, "editsAPerson");
        assertEquals("changed", changed.get("change"));
        assertEquals(List.of(Map.of("file", "PeopleTasks.java", "methods", List.of("editPerson"))),
                changed.get("calledFromChangedFiles"));
        @SuppressWarnings("unchecked")
        Map<String, Object> diff = (Map<String, Object>) changed.get("stepsDiff");
        assertEquals(1L, diff.get("added"));
        assertEquals(1L, diff.get("removed"));
        // the lines the report shows, as summary.md's diff has them
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) diff.get("lines");
        assertEquals(List.of(Map.of("kind", "removed", "text", "open Home"), Map.of("kind", "added", "text", "open People")),
                lines.subList(0, 2));
        assertTrue(lines.subList(2, lines.size()).stream().allMatch(l -> "same".equals(l.get("kind"))), lines.toString());

        Map<String, Object> added = scenarioOf(run, "paysByCard");
        assertEquals("new", added.get("change"));
        assertFalse(added.containsKey("stepsDiff"), "a new scenario has nothing to compare with");

        Map<String, Object> untouched = scenarioOf(run, "totals");
        assertFalse(untouched.containsKey("change"));
        assertFalse(untouched.containsKey("calledFromChangedFiles"));
    }

    @Test
    void aPassingScenarioWithoutACheckSaysWhichStepsNothingChecks() {
        String readsOnly = RunSummaryTest.EDIT_PERSON.replace("\"verb\": \"see\"", "\"verb\": \"click\"");
        String endsOnAnAction = RunSummaryTest.EDIT_PERSON.replace("editsAPerson", "savesLast")
                .replace("\"verb\": \"open\"", "\"verb\": \"see\"").replace("\"verb\": \"fill\"", "\"verb\": \"see\"");

        Map<String, Object> run = read(new RunSummary("Playwright", List.of(
                scenario(readsOnly, "EditPersonTest/editsAPerson"), scenario(endsOnAnAction, "EditPersonTest/savesLast"),
                scenario(RunSummaryTest.CHECKOUT_FAILED, "CheckoutTest$AsGuest/paysByCard")), 0, null), Map.of());

        // the Escape Hatch gap of EDIT_PERSON may hold a check: only the steps after it are unchecked
        assertEquals("end", scenarioOf(run, "editsAPerson").get("unchecked"));
        assertEquals(List.of("see notification “Saved”"), scenarioOf(run, "editsAPerson").get("uncheckedSteps"));
        assertEquals(true, scenarioOf(run, "editsAPerson").get("escapeHatch"), "it recorded an Escape Hatch gap");
        assertFalse(scenarioOf(run, "savesLast").containsKey("escapeHatch"), "only with unchecked");
        assertFalse(scenarioOf(run, "savesLast").containsKey("unchecked"), "it ends on a check");
        assertFalse(scenarioOf(run, "paysByCard").containsKey("unchecked"), "a failed scenario is not judged");
    }

    private static final String EDIT_PERSON_LINE = "mvn test -Dtest='EditPersonTest#editsAPerson'"
            + " -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=playwright"
            + " -Dvaadin.testing.playwright.browser=chromium";

    private static String withReplay(String json, String line) {
        return json.replaceFirst("\"status\": \"passed\",", "\"status\": \"passed\", \"replay\": \""
                + line.replace("\\", "\\\\") + "\",");
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> runAgainOf(String json) {
        Map<String, Object> run = read(new RunSummary("Playwright",
                List.of(scenario(json, "EditPersonTest/editsAPerson")), 0, null), Map.of());
        return (List<Map<String, Object>>) scenarioOf(run, "editsAPerson").get("runAgain");
    }

    @Test
    void aScenarioCanBeRunAgainWithTheEvidenceItLacksEachWithItsLine() {
        String recorded = withReplay(RunSummaryTest.EDIT_PERSON, EDIT_PERSON_LINE).replaceFirst(
                "\"tool\": \"([a-z]+)\",", "\"tool\": \"$1\", \"video\": {\"file\": \"video.webm\"},");

        // it has its video: a snapshot per step and the trace are offered, as plain runs
        assertEquals(List.of(
                Map.of("evidence", "snapshots", "label", "a screenshot after every User Step", "hint", "",
                        "line", "mvn test -Dtest='EditPersonTest#editsAPerson' -Dvaadin.testing.tool=playwright"
                                + " -Dvaadin.testing.playwright.browser=chromium"
                                + " -Dvaadin.testing.user-steps.snapshots=true"),
                Map.of("evidence", "trace", "label", "Playwright's trace", "hint", "",
                        "line", "mvn test -Dtest='EditPersonTest#editsAPerson' -Dvaadin.testing.tool=playwright"
                                + " -Dvaadin.testing.playwright.browser=chromium -Dvaadin.testing.playwright.trace=on")),
                runAgainOf(recorded));
        // without a Replay line, nothing to run
        assertEquals(null, runAgainOf(RunSummaryTest.EDIT_PERSON));
    }

    @Test
    void aVideoFromAnotherToolSaysItRunsOnPlaywright() {
        String selenium = withReplay(RunSummaryTest.EDIT_PERSON.replace("\"tool\": \"playwright\"",
                "\"tool\": \"selenium\""), "mvn test -Dtest='EditPersonTest#editsAPerson'"
                        + " -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=selenium"
                        + " -Dvaadin.testing.selenium.browser=chrome");

        Map<String, Object> video = runAgainOf(selenium).get(0);

        assertEquals("a Video Walkthrough", video.get("label"));
        assertEquals("mvn test -Dtest='EditPersonTest#editsAPerson' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.video=on", video.get("line"));
        assertEquals("runs on Playwright, not Selenium, so what happened there may not happen again",
                video.get("hint"));
    }
}
