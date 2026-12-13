package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * A run's problems (#1049): its scenarios grouped by cause, each with the view it happens in and its text in words,
 * read from the run's own {@code user-steps.json}, as {@code summary.json} gives them to the guided report.
 */
class RunProblemsTest {

    // ------------------------------------------------------------------ recorded user-steps.json, cut to what is read

    private static String step(String index, String text, String verb, String status, String extra) {
        return """
                {"type": "step", "index": "%s", "number": %s, "text": "%s", "verb": "%s", "status": "%s"%s}"""
                .formatted(index, index.substring(index.lastIndexOf('.') + 1), text.replace("\"", "\\\""), verb, status,
                        extra == null ? "" : ", " + extra);
    }

    private static String path(String from, String to) {
        return """
                "viewChanges": [{"change": "~", "kind": "path", "states": [{"state": "path", "from": "%s", "to": "%s"}],
                 "text": "~ path “%s” → “%s”"}]""".formatted(from, to, from, to);
    }

    private static String unnamed(String... controls) {
        return "\"unnamed\": [" + String.join(", ", List.of(controls).stream()
                .map(c -> "\"" + c.replace("\"", "\\\"") + "\"").toList()) + "]";
    }

    private static ScenarioResult scenario(String cls, String method, String status, String failure,
            String findings, String... steps) {
        String json = """
                {"schemaVersion": 1, "testClass": "demo.%s", "testMethod": "%s", "displayName": "%s",
                 "tool": "browserless", "status": "%s", "startedAt": "2026-12-10T10:00:00Z", "durationMs": 10,
                 %s %s "steps": [%s]}""".formatted(cls, method, method, status,
                failure == null ? "" : "\"failure\": " + failure + ",",
                findings == null ? "" : "\"findings\": " + findings + ",", String.join(",\n", steps));
        return ScenarioResult.parse(json, "target/surefire-reports/unified-evidence/" + cls + "/" + method + "/");
    }

    private static String didYouMean(String index, String lookup, String suggestion) {
        return """
                {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "message": "failed",
                 "stepIndex": "%s", "stepNumber": %s,
                 "expected": "exactly one text field labelled “E-mail”", "found": "none",
                 "nearMisses": ["text field “Email”", "text field “Name”"],
                 "suggestion": "%s", "lookup": "%s"}""".formatted(index, index, suggestion.replace("\"", "\\\""),
                lookup.replace("\"", "\\\""));
    }

    private static final String LOOKUP = "find(UnifiedTextField.class).withLabel(\"E-mail\")";
    private static final String SUGGESTION = "find(UnifiedTextField.class).withLabel(\"Email\")";

    /** Fails at step 3 on Profile, opened by its class: the lookup's label changed. */
    private static ScenarioResult savesName() {
        return scenario("ProfileViewTest", "savesName", "failed", didYouMean("3", LOOKUP, SUGGESTION), null,
                step("1", "open Profile", "open", "passed", path("/", "/profile")),
                step("2", "fill text field “Name” with “Alice”", "fill", "passed", null),
                step("3", "fill text field “E-mail” with “alice@example.com”", "fill", "failed", null));
    }

    /** The same lookup failing the same way in another view, reached by clicking. */
    private static ScenarioResult changesTheEmail() {
        return scenario("EditPersonTest", "changesTheEmail", "failed", didYouMean("2", LOOKUP, SUGGESTION), null,
                step("1", "click side nav item “People”", "click", "passed", path("/", "/people")),
                step("2", "fill text field “E-mail” with “alan@bletchley.uk”", "fill", "failed", null));
    }

    /** A timed-out assertion with no Did you mean, on a path no test opened by class; shows the date picker. */
    private static ScenarioResult paysWithCard() {
        String failure = """
                {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "message": "failed",
                 "stepIndex": "3", "stepNumber": 3,
                 "expected": "text “Payment accepted”", "found": "“Processing…” (for 10 s)"}""";
        return scenario("CheckoutTest", "paysWithCard", "failed", failure, null,
                step("1", "open “checkout”", "open", "passed", "\"values\": [\"checkout\"], " + path("/", "/checkout")
                        + ", " + unnamed("date picker (no name)")),
                step("2", "click button “Pay”", "click", "passed", null),
                step("3", "see text “Payment accepted”", "see", "failed", null));
    }

    /** Passes, but its action changed nothing; shows an Unnamed Control on Profile. */
    private static ScenarioResult givesStars() {
        String findings = """
                [{"kind": "changed-nothing", "stepIndex": "2", "stepNumber": 2,
                  "text": "give “3” stars to star rating “Food”: Changed nothing"}]""";
        return scenario("AddonTest", "givesStars", "passed", null, findings,
                step("1", "open Profile", "open", "passed",
                        path("/", "/profile") + ", " + unnamed("text field (no name; placeholder “Nickname”)",
                                "date picker (no name)")),
                step("2", "give “3” stars to star rating “Food”", "give", "passed", null),
                step("3", "see star rating “Food” (stars “3”)", "see", "passed", null));
    }

    /** Passes, ends with an action nothing checks; shows the date picker on People too. */
    private static ScenarioResult listsPeople() {
        return scenario("PeopleTest", "listsPeople", "passed", null, null,
                step("1", "open People", "open", "passed", path("/", "/people") + ", " + unnamed("date picker (no name)")),
                step("2", "click button “Refresh”", "click", "passed", null));
    }

    private static List<ScenarioResult> run() {
        return List.of(savesName(), changesTheEmail(), paysWithCard(), givesStars(), listsPeople());
    }

    private static List<RunProblems.Problem> problems() {
        return RunProblems.of(run());
    }

    private static List<String> dirs(RunProblems.Problem p) {
        List<String> dirs = new ArrayList<>();
        p.scenarios().forEach(s -> dirs.add(RunSummaryJson.dirInRun(s)));
        return dirs;
    }

    // ------------------------------------------------------------------------------------------------------- tests

    @Test
    void problemsAreOrderedFailuresThenWhatMayProveNothingThenFindingsThenLater() {
        assertEquals(List.of("fails", "fails", "proves-nothing", "finding", "finding", "later"),
                problems().stream().map(RunProblems.Problem::kind).toList());
    }

    @Test
    void lookupsThatFailWithTheSameDidYouMeanAreOneProblemWithADecision() {
        RunProblems.Problem p = problems().get(0);

        assertEquals(List.of("ProfileViewTest/savesName/", "EditPersonTest/changesTheEmail/"), dirs(p));
        assertEquals("2 tests look for “E-mail”; the page has “Email”", p.title());
        assertEquals("Expected exactly one text field labelled “E-mail”, found none. Nearby: text field “Email”, "
                + "text field “Name”.", p.detail());
        assertEquals("fill text field “E-mail” with “alice@example.com”", p.step().get("text"));
        assertEquals("Which is right, “E-mail” or “Email”?", p.decision().question());
        assertEquals(List.of("“Email” is right: change the tests", "“E-mail” is right: change the application back"),
                p.decision().options().stream().map(RunProblems.Option::label).toList());
        assertTrue(p.decision().options().get(0).note().contains(SUGGESTION));
    }

    @Test
    void aFailureWithoutDidYouMeanIsItsOwnProblemInWords() {
        RunProblems.Problem p = problems().get(1);

        assertEquals(List.of("CheckoutTest/paysWithCard/"), dirs(p));
        assertEquals("Step 3 fails: see text “Payment accepted”", p.title());
        assertEquals("Expected text “Payment accepted”, found “Processing…” (for 10 s).", p.detail());
        assertNull(p.decision());
    }

    @Test
    void theViewIsTheClassTheTestOpenedOrTheNameItsPathWasOpenedByElseThePath() {
        List<RunProblems.Problem> problems = problems();

        // opened by its class
        assertEquals(List.of("Profile", "People"), problems.get(0).views());
        // reached by a click: /people is named People because another scenario opened People there
        assertEquals("People", RunProblems.Views.of(run()).before(changesTheEmail(), "2"));
        // a path no scenario opened a class at
        assertEquals(List.of("/checkout"), problems.get(1).views());
    }

    @Test
    void anActionThatChangedNothingMayProveNothing() {
        RunProblems.Problem p = problems().get(2);

        assertEquals(List.of("AddonTest/givesStars/"), dirs(p));
        assertEquals("A step changes nothing: give “3” stars to star rating “Food”", p.title());
        assertEquals("give “3” stars to star rating “Food”: Changed nothing. The test passes, so it may prove nothing.",
                p.detail());
        assertEquals(List.of("Profile"), p.views());
    }

    @Test
    void theSameDoubtOnTheSameStepAndViewInSeveralTestsIsOneProblem() {
        ScenarioResult again = scenario("AddonTest", "givesStarsTwice", "passed", null, """
                [{"kind": "changed-nothing", "stepIndex": "2", "stepNumber": 2,
                  "text": "give “3” stars to star rating “Food”: Changed nothing"}]""",
                step("1", "open Profile", "open", "passed", null),
                step("2", "give “3” stars to star rating “Food”", "give", "passed", null),
                step("3", "see star rating “Food” (stars “3”)", "see", "passed", null));
        List<RunProblems.Problem> doubts = RunProblems.of(List.of(givesStars(), again)).stream()
                .filter(p -> p.kind().equals("proves-nothing")).toList();

        assertEquals(1, doubts.size());
        assertEquals(List.of("AddonTest/givesStars/", "AddonTest/givesStarsTwice/"), dirs(doubts.get(0)));
        assertTrue(doubts.get(0).detail().endsWith("2 tests do this and pass, so they may prove nothing."));
    }

    @Test
    void theDoubtsOnTheChecksAfterAStepAreCountedNotListed() {
        ScenarioResult doubted = scenario("AddonTest", "givesStarsAndChecks", "passed", null, """
                [{"kind": "changed-nothing", "stepIndex": "2", "stepNumber": 2,
                  "text": "give “3” stars to star rating “Food”: Changed nothing"},
                 {"kind": "misplaced-assertion", "stepIndex": "3", "stepNumber": 3,
                  "text": "see star rating “Food” (stars “3”): Misplaced assertion"},
                 {"kind": "misplaced-assertion", "stepIndex": "4", "stepNumber": 4,
                  "text": "see star rating “Food” enabled: Misplaced assertion"}]""",
                step("1", "open Profile", "open", "passed", null),
                step("2", "give “3” stars to star rating “Food”", "give", "passed", null),
                step("3", "see star rating “Food” (stars “3”)", "see", "passed", null),
                step("4", "see star rating “Food” enabled", "see", "passed", null));
        RunProblems.Problem p = RunProblems.of(List.of(doubted)).get(0);

        assertEquals("give “3” stars to star rating “Food”: Changed nothing, and 2 more doubts after it."
                + " The test passes, so it may prove nothing.", p.detail());
    }

    @Test
    void anUnnamedControlSeenOnEveryViewIsOneProblemInEveryView() {
        RunProblems.Problem every = problems().get(3);

        assertTrue(every.everyView());
        assertEquals("A control has no name, in every view", every.title());
        assertEquals("date picker (no name). Seen in 3 tests.", every.detail());
        assertEquals(List.of("CheckoutTest/paysWithCard/", "AddonTest/givesStars/", "PeopleTest/listsPeople/"),
                dirs(every));
    }

    @Test
    void unnamedControlsSeenOnOneViewAreOneProblemOnThatView() {
        RunProblems.Problem profile = problems().get(4);

        assertFalse(profile.everyView());
        assertEquals("A control has no name, on Profile", profile.title());
        assertEquals(List.of("Profile"), profile.views());
        assertEquals("text field (no name; placeholder “Nickname”). Seen in 1 test, which passes.", profile.detail());
    }

    @Test
    void testsThatEndWithoutACheckAreOneProblemForLater() {
        RunProblems.Problem later = problems().get(5);

        assertEquals("A test ends without a check", later.title());
        assertEquals(List.of("PeopleTest/listsPeople/"), dirs(later));
    }

    @Test
    void theHeadlineSaysWhatTheRunFoundInWordsAndHowManyThingsToDo() {
        assertEquals("3 tests fail, 1 test may not check what it should and 3 tests show controls without a name. "
                + "5 things to do, in this order.", RunProblems.headline(3, problems()));
        assertEquals("No test fails, but 1 test may not check what it should and 1 test shows controls without a "
                + "name. 2 things to do, in this order.", RunProblems.headline(0, RunProblems.of(List.of(givesStars()))));
        assertEquals("No test fails, and there is nothing to do.", RunProblems.headline(0, List.of()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void summaryJsonCarriesTheHeadlineAndTheTodos() {
        String json = new RunSummaryJson(new RunSummary("Browserless", run(), 0, null), s -> List.of()).json();
        Map<String, Object> summary = (Map<String, Object>) JsonReader.parse(json);

        assertEquals("3 tests fail, 1 test may not check what it should and 3 tests show controls without a name. "
                + "5 things to do, in this order.", summary.get("headline"));
        List<Map<String, Object>> problems = (List<Map<String, Object>>) summary.get("todos");
        assertEquals(6, problems.size());
        Map<String, Object> first = problems.get(0);
        assertEquals("fails", first.get("kind"));
        // summary.json lists the scenarios by test class, and the problems keep that order
        assertEquals(List.of("EditPersonTest/changesTheEmail/", "ProfileViewTest/savesName/"), first.get("scenarios"));
        assertEquals(List.of("People", "Profile"), first.get("views"));
        assertEquals("2", ((Map<String, Object>) first.get("step")).get("index"));
        assertEquals("Which is right, “E-mail” or “Email”?", ((Map<String, Object>) first.get("decision")).get("question"));
        assertEquals(true, problems.get(3).get("everyView"));
    }

    @Test
    void eachToDoIsNamedOnceInWordsForTheReportTheSummaryAndTheLog() {
        ScenarioResult a = scenario("ATest", "a", "failed", null, null, step("1", "open Home", "open", "passed", null));
        ScenarioResult b = scenario("BTest", "b", "failed", null, null, step("1", "open Home", "open", "passed", null));
        java.util.function.BiFunction<String, String, RunProblems.Problem> one = (kind, title) -> new RunProblems.Problem(
                kind, title, "", List.of(), false, List.of(a), null, null);
        java.util.function.BiFunction<String, String, RunProblems.Problem> two = (kind, title) -> new RunProblems.Problem(
                kind, title, "", List.of(), false, List.of(a, b), null, null);
        Map<String, Object> sides = Map.of("compared", Map.of("sides", List.of(Map.of("tool", "selenium"),
                Map.of("tool", "playwright", "here", true))));
        Map<String, Object> lost = Map.of("viewport", Map.of("size", "375x667", "line", "button “Pay”"));
        Map<String, Object> finding = Map.of("viewport", Map.of("size", "375x667", "finding", "x overflows"));

        assertEquals("Fix a failing test", one.apply("fails", "Step 2 fails: click").name());
        assertEquals("Fix 2 failing tests", two.apply("fails", "Step 2 fails: click").name());
        assertEquals("Make a test check something", one.apply("proves-nothing", "A step changes nothing").name());
        assertEquals("Make 2 tests check something", two.apply("proves-nothing", "A step changes nothing").name());
        assertEquals("Name a control", one.apply("finding", "A control has no name, on Home").name());
        assertEquals("Name 3 controls", two.apply("finding", "3 controls have no name, in every view").name());
        assertEquals("Make a test end the same on Selenium", new RunProblems.Problem("compared", "Passes on", "",
                List.of(), false, List.of(a), null, null, sides).name());
        assertEquals("Make 2 tests end the same on both Testing Tools", two.apply("compared", "Passes on").name());
        assertEquals("Keep a component within reach at 375x667", new RunProblems.Problem("viewport", "t", "", List.of(),
                false, List.of(a), null, null, lost).name());
        assertEquals("Fix a Layout Finding at 375x667", new RunProblems.Problem("viewport", "t", "", List.of(), false,
                List.of(a), null, null, finding).name());
        assertEquals("A test ends without a check", one.apply("later", "A test ends without a check").name());
        // summary.json carries the name, which the report reads rather than words again
        assertEquals("Fix 2 failing tests", two.apply("fails", "t").json(s -> s.testMethod()).get("name"));
        assertEquals("ATest › a and 1 other test", two.apply("fails", "t").testInWords());
    }
}
