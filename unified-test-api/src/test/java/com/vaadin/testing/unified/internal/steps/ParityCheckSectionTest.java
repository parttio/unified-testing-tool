package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * The Parity Check section (ADR 0035), over fixture evidence: the migrated application's run against the Vaadin 8
 * run, the verdict line, the failures by side, and the Migration Constraint hints.
 */
class ParityCheckSectionTest {

    /** A {@code user-steps.json}: its steps, the last one failed when the scenario failed. */
    static String scenario(String tool, String method, String status, boolean parityCheck, String failure,
            String... steps) {
        List<String> entries = new ArrayList<>();
        for (int i = 0; i < steps.length; i++) {
            String verb = steps[i].substring(0, steps[i].indexOf(' '));
            boolean failed = status.equals("failed") && i == steps.length - 1;
            entries.add("""
                    {"type": "step", "index": "%d", "number": %d, "text": "%s", "verb": "%s", "status": "%s"}"""
                    .formatted(i + 1, i + 1, steps[i].replace("\"", "\\\""), verb, failed ? "failed" : "passed"));
        }
        return """
                {"schemaVersion": 1, "testClass": "demo.%sTest", "testMethod": "%s", "displayName": "%s",
                 "tool": "%s",%s "status": "%s", "startedAt": "2026-12-01T10:00:%02dZ", "durationMs": 1,%s
                 "steps": [%s]}
                """.formatted(Character.toUpperCase(method.charAt(0)) + method.substring(1), method, method, tool,
                parityCheck ? " \"parityCheck\": true," : "", status, Math.abs(method.hashCode()) % 60,
                failure == null ? "" : " \"failure\": {\"stepIndex\": \"" + steps.length + "\", " + failure + "},",
                String.join(",\n", entries));
    }

    static ScenarioResult read(String json) {
        ScenarioResult s = ScenarioResult.parse(json, "x/");
        return ScenarioResult.parse(json, "evidence/" + s.tool() + "/" + s.simpleClassName() + "/" + s.testMethod()
                + "/");
    }

    private static final String UNIFIED = "\"type\": \"com.vaadin.testing.unified.UnifiedAssertionError\"";

    /** A lookup's failure as {@code user-steps.json} records it. */
    static String lookupFailed(String expected, String suggestion, String... nearMisses) {
        return UNIFIED + ", \"message\": \"…\", \"expected\": \"" + expected + "\", \"found\": \"none\""
                + (nearMisses.length == 0 ? "" : ", \"nearMisses\": [" + IntStream.range(0, nearMisses.length)
                        .mapToObj(i -> "\"" + nearMisses[i] + "\"").collect(Collectors.joining(", ")) + "]")
                + (suggestion == null ? "" : ", \"suggestion\": \"" + suggestion.replace("\"", "\\\"") + "\"");
    }

    static final String NOT_SUPPORTED = "\"type\": \"com.vaadin.testing.unified.vaadin8.NotSupportedOnVaadin8\","
            + " \"message\": \"withTheme(\\\"small\\\") is not supported on Vaadin 8: Vaadin 8 puts no theme variants"
            + " in the page. A test that needs it can't be part of the Parity Check: leave out @ParityCheck, or change"
            + " the test to what both applications have.\"";

    /** The migrated application's run, on Playwright. */
    static List<ScenarioResult> migrated() {
        return List.of(
                read(scenario("playwright", "passes", "passed", true, null, "open “people”", "see grid")),
                read(scenario("playwright", "regresses", "failed", true,
                        lookupFailed("exactly one button with text “Save”", "find(UnifiedButton.class).withText(\"Store\")",
                                "button “Store”", "button “Cancel”"),
                        "open “people”", "click “Save” button")),
                read(scenario("playwright", "failsOnBoth", "failed", true,
                        UNIFIED + ", \"message\": \"…\", \"expected\": \"notification “Saved”\", \"found\": \"none\"",
                        "open “people”", "see notification “Saved”")),
                read(scenario("playwright", "themed", "passed", true, null, "open “people”", "click “Small” button")),
                read(scenario("playwright", "takesOtherSteps", "passed", true, null, "open “people”",
                        "see grid with 3 rows")),
                // no @ParityCheck: ran on the migrated app only, and would differ from anything
                read(scenario("playwright", "unmarked", "failed", false,
                        lookupFailed("exactly one button with text “Export”", null, "button “Save”"),
                        "open “people”", "click “Export” button")));
    }

    /** The Vaadin 8 run of the same tests. */
    static List<ScenarioResult> vaadin8() {
        return List.of(
                read(scenario("vaadin8", "passes", "passed", true, null, "open “people”", "see grid")),
                read(scenario("vaadin8", "regresses", "passed", true, null, "open “people”", "click “Save” button")),
                read(scenario("vaadin8", "failsOnBoth", "failed", true,
                        UNIFIED + ", \"message\": \"…\", \"expected\": \"notification “Saved”\", \"found\": \"none\"",
                        "open “people”", "see notification “Saved”")),
                read(scenario("vaadin8", "themed", "failed", true, NOT_SUPPORTED, "open “people”",
                        "click “Small” button")),
                read(scenario("vaadin8", "takesOtherSteps", "passed", true, null, "open “people”",
                        "see grid with 4 rows")),
                read(scenario("vaadin8", "unmarked", "passed", false, null, "open “people”", "click “Export” button")));
    }

    private static ParityCheckSection section() {
        RunComparison c = RunComparison.of("playwright", migrated(), vaadin8()).get(0);
        return ParityCheckSection.of("Playwright", c).orElseThrow();
    }

    @Test
    void aComparisonWithAVaadin8RunIsAParityCheckOfTheMigratedApp() {
        RunComparison c = RunComparison.of("playwright", migrated(), vaadin8()).get(0);
        assertEquals("Parity Check: Playwright (migrated app) compared with Vaadin 8",
                ParityCheckSection.of("Playwright", c).orElseThrow().title());

        RunComparison browserless = RunComparison.of("playwright", migrated(),
                migrated().stream().map(s -> read(scenario("browserless", s.testMethod(), "passed", true, null,
                        "open “people”"))).toList()).get(0);
        assertEquals(Optional.empty(), ParityCheckSection.of("Playwright", browserless), "no Vaadin 8 run: no Parity Check");
    }

    @Test
    void theVerdictLineCountsOnlyTheMarkedScenarios() {
        ParityCheckSection p = section();

        assertEquals("Parity: 2 of 5 tests pass on both apps; 1 fails on the migrated app only; 1 fails on Vaadin 8"
                + " only", p.verdict());
        assertTrue(p.scenarios().stream().noneMatch(d -> d.here().testMethod().equals("unmarked")),
                "an unmarked scenario ran on Vaadin 25 only, and is not compared");
    }

    @Test
    void theVerdictOfOneScenarioReadsWellWhetherItPassesOrNot() {
        assertEquals("Parity: 0 of 1 test passes on both apps; 1 fails on the migrated app only; 0 fail on Vaadin 8"
                + " only", verdictOfOne("failed"));
        assertEquals("Parity: 1 of 1 test passes on both apps; 0 fail on the migrated app only; 0 fail on Vaadin 8"
                + " only", verdictOfOne("passed"));
    }

    /** The verdict of one scenario that passed on Vaadin 8 and ended so on the migrated app. */
    private static String verdictOfOne(String migrated) {
        String failure = migrated.equals("failed") ? lookupFailed("grid", null) : null;
        RunComparison c = RunComparison.of("playwright",
                List.of(read(scenario("playwright", "only", migrated, true, failure, "see grid"))),
                List.of(read(scenario("vaadin8", "only", "passed", true, null, "see grid")))).get(0);
        return ParityCheckSection.of("Playwright", c).orElseThrow().verdict();
    }

    @Test
    void failuresComeBySideMigratedAppOnlyThenBothThenVaadin8Only() {
        ParityCheckSection p = section();

        assertEquals(List.of("regresses"), methods(p.failedMigratedOnly()));
        assertEquals(List.of("failsOnBoth"), methods(p.failedBoth()));
        assertEquals(List.of("themed"), methods(p.failedVaadin8Only()));
        assertEquals(List.of("takesOtherSteps"), methods(p.differentSteps()));
        assertEquals("passed on Playwright, failed on Vaadin 8 · not supported on Vaadin 8",
                p.sides(p.failedVaadin8Only().get(0)));
        assertEquals("failed on Playwright, passed on Vaadin 8", p.sides(p.failedMigratedOnly().get(0)));
    }

    private static List<String> methods(List<RunComparison.Difference> differences) {
        return differences.stream().map(d -> d.here().testMethod()).toList();
    }

    @Test
    void summaryMdWithACompareDirHoldingTheVaadin8RunShowsTheParityCheck() {
        RunSummary summary = new RunSummary("Playwright", migrated(), 0, null, null,
                RunComparison.of("playwright", migrated(), vaadin8()));

        assertEquals("""

                #### Parity Check: Playwright (migrated app) compared with Vaadin 8

                Parity: 2 of 5 tests pass on both apps; 1 fails on the migrated app only; 1 fails on Vaadin 8 only

                Whether both runs are of the same commit is not known: neither run recorded one.

                ##### Fails on the migrated app only

                **regresses (RegressesTest)** · failed on Playwright, passed on Vaadin 8

                - On Playwright: `UnifiedAssertionError: Expected exactly one button with text “Save”, found none`
                - Hint: keep the Vaadin 8 app's visible texts (Migration Constraint). \
                Did you mean `find(UnifiedButton.class).withText("Store")`?

                ##### Fails on both

                **failsOnBoth (FailsOnBothTest)** · failed on both

                - On Playwright: `UnifiedAssertionError: Expected notification “Saved”, found none`
                - On Vaadin 8: `UnifiedAssertionError: Expected notification “Saved”, found none`

                ##### Fails on Vaadin 8 only

                **themed (ThemedTest)** · passed on Playwright, failed on Vaadin 8 · not supported on Vaadin 8

                - On Vaadin 8: `NotSupportedOnVaadin8: withTheme("small") is not supported on Vaadin 8: Vaadin 8 \
                puts no theme variants in the page. A test that needs it can't be part of the Parity Check: leave out \
                @ParityCheck, or change the test to what both applications have.`

                ##### Different User Steps

                **takesOtherSteps (TakesOtherStepsTest)** · passed on both, different User Steps

                - Parts at step 2: `see grid with 3 rows` on Playwright, `see grid with 4 rows` on Vaadin 8
                """, summary.comparisonsMarkdown());
    }

    @Test
    void aVaadin8RunComparingWithTheMigratedAppsRunShowsTheSameSides() {
        RunSummary summary = new RunSummary("Vaadin 8", vaadin8(), 0, null, null,
                RunComparison.of("vaadin8", vaadin8(), migrated()));

        String md = summary.comparisonsMarkdown();

        assertTrue(md.startsWith("""

                #### Parity Check: Playwright (migrated app) compared with Vaadin 8

                Parity: 2 of 5 tests pass on both apps; 1 fails on the migrated app only; 1 fails on Vaadin 8 only
                """), md);
        assertTrue(md.contains("**regresses (RegressesTest)** · failed on Playwright, passed on Vaadin 8"), md);
        assertTrue(md.contains("- Parts at step 2: `see grid with 3 rows` on Playwright, `see grid with 4 rows` on"
                + " Vaadin 8"), md);
    }

    @Test
    @SuppressWarnings("unchecked")
    void summaryJsonHasTheParityCheckWithItsSidesInOrderAndItsHints() {
        RunSummary summary = new RunSummary("Playwright", migrated(), 0, null, null,
                RunComparison.of("playwright", migrated(), vaadin8()));

        Map<String, Object> json = (Map<String, Object>) JsonReader.parse(new RunSummaryJson(summary, s -> List.of()).json());

        Map<String, Object> compared = ((List<Map<String, Object>>) json.get("comparedWith")).get(0);
        Map<String, Object> parity = (Map<String, Object>) compared.get("parityCheck");
        assertEquals("Parity Check: Playwright (migrated app) compared with Vaadin 8", parity.get("title"));
        assertEquals("Parity: 2 of 5 tests pass on both apps; 1 fails on the migrated app only; 1 fails on Vaadin 8"
                + " only", parity.get("verdict"));
        List<Map<String, Object>> groups = (List<Map<String, Object>>) parity.get("groups");
        assertEquals(List.of("Fails on the migrated app only", "Fails on both", "Fails on Vaadin 8 only",
                "Different User Steps"), groups.stream().map(g -> g.get("heading")).toList());
        Map<String, Object> regression = ((List<Map<String, Object>>) groups.get(0).get("scenarios")).get(0);
        assertTrue(String.valueOf(regression.get("hint")).startsWith("keep the Vaadin 8 app's visible texts"),
                regression.toString());
        List<Object> sides = groups.stream().flatMap(g -> ((List<Map<String, Object>>) g.get("scenarios")).stream())
                .map(sc -> sc.get("sides")).toList();
        assertTrue(sides.contains("passed on Playwright, failed on Vaadin 8 · not supported on Vaadin 8"), sides.toString());
        // each one names its scenario as summary.json's scenarios do, so the report can open it
        List<Object> dirs = ((List<Map<String, Object>>) json.get("scenarios")).stream().map(sc -> sc.get("evidenceDir"))
                .toList();
        assertTrue(dirs.contains(regression.get("evidenceDir")), regression + " in " + dirs);
        assertEquals(summary.comparedLead(summary.comparisons().get(0)), compared.get("lead"));
    }

    // ---------------------------------------------------------------- hints

    private static Optional<ParityCheckSection.Hint> hint(String failure, String... steps) {
        return ParityCheckSection.hint(read(scenario("playwright", "fails", "failed", true, failure, steps)), null);
    }

    /** A {@code user-steps.json} whose step with this text records a stand-in name from {@code from}. */
    static String withNameFrom(String json, String stepText, String from) {
        String text = "\"text\": \"" + stepText + "\",";
        assertTrue(json.contains(text), json);
        return json.replace(text, text + " \"nameFrom\": \"" + from + "\",");
    }

    private static Optional<ParityCheckSection.Hint> hint(ParityCheckSection.Constraint constraint, String detail) {
        return Optional.of(new ParityCheckSection.Hint(constraint, detail));
    }

    @Test
    void aTextOrLabelLookupWithANearMissPointsAtTheVisibleTextsWithItsDidYouMean() {
        assertEquals(hint(ParityCheckSection.Constraint.VISIBLE_TEXTS, "find(UnifiedTextField.class).withLabel(\"E-mail\")"),
                hint(lookupFailed("exactly one text field labelled “Email” in dialog “Edit person”",
                        "find(UnifiedTextField.class).withLabel(\"E-mail\")", "text field “E-mail”"),
                        "type “a@b.c” into “Email” text field"));
        assertEquals(hint(ParityCheckSection.Constraint.VISIBLE_TEXTS, null),
                hint(lookupFailed("exactly one button with text “Save”", null, "button “Store”", "button “Close”"),
                        "click “Save” button"), "Near Misses without a suggestion");
        assertEquals(Optional.empty(), hint(lookupFailed("exactly one button with text “Save”", null),
                "click “Save” button"), "no Near Miss");
    }

    @Test
    void withIdPointsAtTheIds() {
        assertEquals(hint(ParityCheckSection.Constraint.IDS, null),
                hint(lookupFailed("exactly one layout (id “billing”)", null), "see layout (id “billing”)"));
        assertEquals(hint(ParityCheckSection.Constraint.IDS, null),
                hint(lookupFailed("exactly one button with text “Save” (id “save”)", null, "button “Save”"),
                        "click “Save” button (id “save”)"), "the named component is there: its id ruled it out");
        assertEquals(Optional.empty(), hint(lookupFailed("exactly one layout (test id “billing”)", null),
                "see layout (test id “billing”)"), "a test id is no id");
    }

    @Test
    void hasPathPointsAtThePaths() {
        assertEquals(hint(ParityCheckSection.Constraint.PATHS, null), hint(UNIFIED
                + ", \"message\": \"…\", \"expected\": \"the page to have path “people”\", \"found\": \"persons\"",
                "open “people”", "see path “people”"));
    }

    @Test
    void withClassNameVLabelPointsAtLabels() {
        assertEquals(hint(ParityCheckSection.Constraint.LABELS, null),
                hint(lookupFailed("exactly one span with text “Total” (class name “v-label”)", null, "span “Total”"),
                        "see span “Total” (class name “v-label”)"));
        assertEquals(hint(ParityCheckSection.Constraint.LABELS, null),
                hint(lookupFailed("exactly one span (class name “v-label”)", null), "see span (class name “v-label”)"));
    }

    @Test
    void foundUnderAnotherTypePointsAtTheTypeTable() {
        assertEquals(hint(ParityCheckSection.Constraint.TYPES, "integer field “Age”"),
                hint(lookupFailed("exactly one text field labelled “Age”", "find(UnifiedIntegerField.class).withLabel(\"Age\")",
                        "text field “Name”", "integer field “Age”"), "type “42” into “Age” text field"));
    }

    @Test
    void aFailureMatchingNoneGetsNoHint() {
        assertEquals(Optional.empty(), hint(UNIFIED + ", \"message\": \"…\", \"expected\": \"a visible and enabled"
                + " button with text “Save”\", \"found\": \"1, but disabled\"", "click “Save” button"));
        assertEquals(Optional.empty(), hint("\"type\": \"java.lang.AssertionError\", \"message\": \"expected 3\"",
                "see grid"));
        // a lookup by accessible name, without the Vaadin 8 run: a name the page shows reads as a label or text
        assertEquals(Optional.empty(), hint(lookupFailed("exactly one button named “Delete”", null, "button “Edit”"),
                "click “Delete” button"));
    }

    private static final String DELETE_FAILED = lookupFailed("exactly one button named “Delete”", null,
            "button “Edit”");

    /** The hint for the migrated app's failed {@code click “Delete” button}, against the Vaadin 8 run's steps. */
    private static Optional<ParityCheckSection.Hint> hintAgainst(String vaadin8Json) {
        return ParityCheckSection.hint(read(scenario("playwright", "deletes", "failed", true, DELETE_FAILED,
                "open “people”", "click “Delete” button")), read(vaadin8Json));
    }

    @Test
    void anAccessibleNameLookupTheVaadin8RunMatchedThroughAStandInPointsAtAnAriaLabel() {
        String vaadin8 = scenario("vaadin8", "deletes", "passed", true, null, "open “people”",
                "click “Delete” button");

        assertEquals(hint(ParityCheckSection.Constraint.ARIA_LABEL, "tooltip"),
                hintAgainst(withNameFrom(vaadin8, "click “Delete” button", "tooltip")));
        assertEquals(hint(ParityCheckSection.Constraint.ARIA_LABEL, "alt"),
                hintAgainst(withNameFrom(vaadin8, "click “Delete” button", "alt")));
        assertEquals(Optional.empty(), hintAgainst(vaadin8), "Vaadin 8 matched a name it renders");
        assertEquals(Optional.empty(), hintAgainst(withNameFrom(scenario("vaadin8", "deletes", "passed", true, null,
                "open “people”", "click “Remove” button"), "click “Remove” button", "tooltip")),
                "the Vaadin 8 step at that index is another step");
        assertEquals(Optional.empty(), ParityCheckSection.hint(read(scenario("playwright", "deletes", "failed", true,
                lookupFailed("exactly one button with text “Delete”", null), "open “people”",
                "click “Delete” button")), read(withNameFrom(vaadin8, "click “Delete” button", "tooltip"))),
                "a lookup by text, not by accessible name");
    }

    @Test
    void theParityCheckShowsTheAriaLabelHintOnlyWhenVaadin8MatchedThroughAStandIn() {
        List<ScenarioResult> migrated = List.of(read(scenario("playwright", "deletes", "failed", true, DELETE_FAILED,
                "open “people”", "click “Delete” button")));
        String vaadin8 = scenario("vaadin8", "deletes", "passed", true, null, "open “people”",
                "click “Delete” button");

        String standIn = new RunSummary("Playwright", migrated, 0, null, null, RunComparison.of("playwright",
                migrated, List.of(read(withNameFrom(vaadin8, "click “Delete” button", "tooltip")))))
                .comparisonsMarkdown();
        assertTrue(standIn.contains("""
                - On Playwright: `UnifiedAssertionError: Expected exactly one button named “Delete”, found none`
                - Hint: give the control an `aria-label` with the old tooltip's text (Migration Constraint, ADR 0034).
                """), standIn);

        String rendered = new RunSummary("Playwright", migrated, 0, null, null,
                RunComparison.of("playwright", migrated, List.of(read(vaadin8)))).comparisonsMarkdown();
        assertTrue(rendered.contains("**deletes (DeletesTest)** · failed on Playwright, passed on Vaadin 8"),
                rendered);
        assertFalse(rendered.contains("Hint:"), rendered);
    }

    @Test
    void theHintsInWords() {
        assertEquals("change a component's type only along the type table (Migration Constraint): found as"
                + " `integer field “Age”`.", new ParityCheckSection.Hint(ParityCheckSection.Constraint.TYPES,
                        "integer field “Age”").text(RunSummary::code));
        assertEquals("a Vaadin 8 `Label` becomes a `Span` or `Div` that keeps the class `v-label` (Migration"
                + " Constraint).", new ParityCheckSection.Hint(ParityCheckSection.Constraint.LABELS, null)
                        .text(RunSummary::code));
        assertEquals("keep the ids the Vaadin 8 app sets (Migration Constraint).",
                new ParityCheckSection.Hint(ParityCheckSection.Constraint.IDS, null).text(RunSummary::code));
        assertEquals("keep the Vaadin 8 app's paths, up to the path conversion (Migration Constraint).",
                new ParityCheckSection.Hint(ParityCheckSection.Constraint.PATHS, null).text(RunSummary::code));
        assertEquals("give the control an `aria-label` with the old image's alt text (Migration Constraint, ADR"
                + " 0034).", new ParityCheckSection.Hint(ParityCheckSection.Constraint.ARIA_LABEL, "alt")
                        .text(RunSummary::code));
        assertEquals("give the control an `aria-label` with the name the Name Map gave it on Vaadin 8 (Migration"
                + " Constraint, ADR 0034).", new ParityCheckSection.Hint(ParityCheckSection.Constraint.ARIA_LABEL,
                        "nameMap").text(RunSummary::code));
    }
}
