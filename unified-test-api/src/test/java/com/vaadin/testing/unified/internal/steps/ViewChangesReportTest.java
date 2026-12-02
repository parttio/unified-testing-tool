package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Each action's View Diff in the files the User Steps are in (ADR 0027, #829): {@code user-steps.txt},
 * {@code user-steps.json}, {@code report.html} and {@code summary.md}.
 */
class ViewChangesReportTest {

    private final FakePage fake = new FakePage()
            .add("vaadin-button", "text", "Save", "node", "1:9")
            .add("vaadin-text-field", "label", "Name", "node", "1:7");
    private final UnifiedPage page = fake.page;

    ViewChangesReportTest() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    private Map<String, String> save() {
        return fake.components.get(0);
    }

    /**
     * Save disables itself and shows Undo, and only the disabling is asserted; the fill changes nothing but the value
     * it states, which lists nothing (#830).
     */
    private void saveThenFill() {
        fake.onClick = () -> {
            save().put("enabled", "false");
            fake.add("vaadin-button", "text", "Undo", "node", "1:11");
        };
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        fake.steps.testReturned();
    }

    private UserStepsReport report(String status) {
        fake.steps.finish();
        return new UserStepsReport("demo.EditPersonTest", "savesAPerson", "Saving a person", "browserless", status,
                null, fake.steps);
    }

    /** The steps and their View Changes, without the assertions suggested for them (#831). */
    private List<String> steps(String text) {
        return text.lines().skip(1).filter(l -> !l.strip().startsWith("suggest: ")).toList();
    }

    /** The text without the lines of suggested assertions (#831), which SuggestedAssertionsTest covers. */
    private static String withoutSuggestions(String text) {
        return String.join("\n", text.lines().filter(l -> !l.strip().startsWith("suggest: ")).toList()) + "\n";
    }

    /** The page without the suggested assertions (#831), which SuggestedAssertionsTest covers. */
    private static String withoutSuggestionsHtml(String html) {
        return html.replaceAll("<div class=\"suggest\">.*?</div>", "");
    }

    @Test
    void textListsAnActionsViewChangesUnderIt() {
        saveThenFill();

        assertEquals(List.of(
                "   1  click button “Save”   ⚠ Partly asserted (1/2)",
                "      ~ button “Save”: enabled → disabled",
                "      + button “Undo”   No assertion",
                "   2  see button “Save” disabled",
                "   3  fill text field “Name” with “Ada”"), steps(report("passed").text()));
    }

    /** A click that shows twelve buttons, “Item 1” to “Item 12”. */
    private void showTwelve() {
        fake.onClick = () -> {
            for (int i = 1; i <= 12; i++) {
                fake.add("vaadin-button", "text", "Item " + i, "node", "1:" + (100 + i));
            }
        };
        page.find(UnifiedButton.class).withText("Save").click();
        fake.steps.testReturned();
    }

    @Test
    void textListsTenViewChangesThenCountsTheRest() {
        showTwelve();

        List<String> lines = steps(report("passed").text());
        assertEquals("   1  click button “Save”   ✗ Not asserted (0/12)", lines.get(0));
        assertEquals("      + button “Item 1”   No assertion", lines.get(1));
        assertEquals("      + button “Item 10”   No assertion", lines.get(10));
        assertEquals("      … 2 more", lines.get(11));
        assertEquals(12, lines.size(), String.join("\n", lines));
    }

    @Test
    void jsonGivesEachActionItsViewChangesWithTheTextLineForLine() throws Exception {
        saveThenFill();

        JsonNode steps = new ObjectMapper().readTree(report("passed").json()).get("steps");
        assertEquals("[{\"change\":\"~\",\"kind\":\"button\",\"name\":\"Save\",\"states\":[{\"state\":\"disabled\","
                + "\"from\":\"enabled\",\"to\":\"disabled\"}],\"text\":\"~ button “Save”: enabled → disabled\"},"
                + "{\"change\":\"+\",\"kind\":\"button\",\"name\":\"Undo\",\"states\":[],"
                + "\"text\":\"+ button “Undo”\",\"noAssertion\":true,"
                + "\"suggestion\":\"assertThat(page.find(UnifiedButton.class).withText(\\\"Undo\\\")).exists()\"}]",
                steps.get(0).get("viewChanges").toString());
        assertFalse(steps.get(1).has("viewChanges"), "an assertion has no View Diff");
        assertEquals("[]", steps.get(2).get("viewChanges").toString(), "nothing but the value it states");
        assertTrue(steps.get(2).get("statedChange").asBoolean());
    }

    @Test
    void jsonKeepsAHundredViewChangesAndCountsTheRest() throws Exception {
        fake.onClick = () -> {
            for (int i = 1; i <= 103; i++) {
                fake.add("vaadin-button", "text", "Item " + i, "node", "1:" + (100 + i));
            }
        };
        page.find(UnifiedButton.class).withText("Save").click();
        fake.steps.testReturned();

        JsonNode click = new ObjectMapper().readTree(report("passed").json()).get("steps").get(0);
        assertEquals(100, click.get("viewChanges").size());
        assertEquals("+ button “Item 100”", click.get("viewChanges").get(99).get("text").asString());
        assertEquals(3, click.get("viewChangesLeftOut").asInt());
    }

    @Test
    void aContainerOrANewPathCountsTheComponentsInIt() throws Exception {
        fake.onClick = () -> fake.path = "profile";
        page.find(UnifiedButton.class).withText("Save").click();
        fake.steps.testReturned();

        JsonNode change = new ObjectMapper().readTree(report("passed").json()).get("steps").get(0)
                .get("viewChanges").get(0);
        assertEquals("{\"change\":\"~\",\"kind\":\"path\",\"states\":[{\"state\":\"path\",\"from\":\"/people\","
                + "\"to\":\"/profile\"}],\"contents\":2,\"text\":\"~ path “/people” → “/profile” (2 components)\"}",
                change.toString());
    }

    /** The scenario as the run summary reads it back from its {@code user-steps.json}. */
    private ScenarioResult readBack(String status) {
        fake.steps.finish();
        String json = new UserStepsReport(ViewChangesReportTest.class.getName(), "savesAPerson", "Saving a person",
                "browserless", status, null, fake.steps).json();
        return ScenarioResult.parse(json, "target/unified-evidence/ViewChangesReportTest/savesAPerson/");
    }

    /** This test class's file, added in the pull request: its scenarios are new. */
    private static final ChangedFiles THIS_FILE_ADDED = ChangedFiles.of("origin/main", List.of(),
            List.of("unified-test-api/src/test/java/com/vaadin/testing/unified/internal/steps/ViewChangesReportTest.java"),
            Map.of());

    @Test
    void summaryListsThemUnderTheStepsOfAScenarioThePullRequestChanged() {
        saveThenFill();

        String md = withoutSuggestions(
                new RunSummary("Browserless", List.of(readBack("passed")), 0, THIS_FILE_ADDED).markdown());

        assertTrue(md.contains("```text\n"
                + "1  click button “Save”   ⚠ Partly asserted (1/2)\n"
                + "   ~ button “Save”: enabled → disabled\n"
                + "   + button “Undo”   No assertion\n"
                + "2  see button “Save” disabled\n"
                + "3  fill text field “Name” with “Ada”\n"
                + "```"), md);
    }

    @Test
    void summaryCapsThemAsTheTextDoes() {
        showTwelve();

        String md = withoutSuggestions(
                new RunSummary("Browserless", List.of(readBack("passed")), 0, THIS_FILE_ADDED).markdown());

        assertTrue(md.contains("   + button “Item 10”   No assertion\n   … 2 more\n```"), md);
    }

    @Test
    void summaryShowsNoneForAScenarioThePullRequestDidntChange() {
        saveThenFill();
        ScenarioResult failed = readBack("failed");

        String outsideAPr = new RunSummary("Browserless", List.of(failed), 0, null).markdown();
        String otherFileChanged = new RunSummary("Browserless", List.of(failed), 0, ChangedFiles.of("origin/main",
                List.of("unified-test-demo/src/test/java/demo/OtherTest.java"), List.of(), Map.of())).markdown();

        assertFalse(outsideAPr.contains("Undo"), outsideAPr);
        assertFalse(otherFileChanged.contains("Undo"), otherFileChanged);
    }

    @Test
    void reportFoldsThemBehindTheirCount() {
        saveThenFill();

        String html = withoutSuggestionsHtml(new RunReport(new RunSummary("Browserless",
                List.of(readBack("passed")), 0, null), s -> List.of()).html());

        assertTrue(html.contains("<summary>2 changes · <span class=\"status partly-asserted\">⚠ Partly asserted (1/2)"
                + "</span></summary><ul><li>~ button “Save”: enabled → disabled</li><li>+ button “Undo” "
                + "<span class=\"no-assertion\">No assertion</span></li></ul></details>"), html);
        assertFalse(html.contains("changes none"), "the fill lists nothing but the value it states: " + html);
        assertTrue(java.util.regex.Pattern.compile("see button “Save” disabled</span><span class=\"meta\">"
                + "<span class=\"dur\">\\d+ ms</span><span class=\"site\">[^<]*</span></span></li>").matcher(html)
                .find(), "the assertion has none: " + html);
    }

    @Test
    void reportListsTenAndCountsTheRestUnderTheFullCount() {
        showTwelve();

        String html = withoutSuggestionsHtml(new RunReport(new RunSummary("Browserless",
                List.of(readBack("passed")), 0, null), s -> List.of()).html());

        assertTrue(html.contains("<summary>12 changes · <span class=\"status not-asserted\">"), html);
        assertTrue(html.contains("<li>+ button “Item 10” <span class=\"no-assertion\">No assertion</span></li>"
                + "<li class=\"more\">… 2 more</li></ul>"), html);
    }

    @Test
    void theUnifiedConsoleHasAnActionsChangesSoFarAsTheTextListsThem() {
        fake.onClick = () -> {
            save().put("enabled", "false");
            fake.add("vaadin-button", "text", "Undo", "node", "1:11");
        };
        page.find(UnifiedButton.class).withText("Save").click();

        // held before the assertion: the View Diff waits for the next action, so the page is compared as it is now
        assertEquals(List.of("~ button “Save”: enabled → disabled", "+ button “Undo”"),
                fake.steps.viewChangesSoFar("1"));
        assertNull(((StepRecorder.Step) fake.steps.entries().get(0)).viewDiff(), "still waits for the next action");
        assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled();
        assertNull(fake.steps.viewChangesSoFar("2"), "an assertion has none");
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        fake.steps.testReturned();

        assertEquals(List.of("~ button “Save”: enabled → disabled", "+ button “Undo”"),
                fake.steps.viewChangesSoFar("1"));
        assertNull(fake.steps.viewChangesSoFar("3"), "the fill changed only the value it states: no lines (#830)");
        assertNull(fake.steps.viewChangesSoFar("4"), "no such step");
    }

    @Test
    void theUnifiedConsoleCapsThemAsTheTextDoes() {
        showTwelve();

        List<String> changes = fake.steps.viewChangesSoFar("1");
        assertEquals(11, changes.size(), changes.toString());
        assertEquals("… 2 more", changes.get(10));
    }

    @Test
    void aSecretDeclaredBetweenTwoViewsIsNoChangeAndNeverShows() throws Exception {
        fake.add("vaadin-text-field", "label", "Email", "node", "1:8", "value", "alan@example.com");
        page.find(UnifiedButton.class).withText("Save").click();
        // the view before the next action is the first to know the value is a secret
        String email = page.secret("alan@example.com");
        page.find(UnifiedTextField.class).withLabel("Name").setValue(email);
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        fake.steps.testReturned();

        UserStepsReport report = report("passed");
        assertEquals(List.of(
                "   1  click button “Save”   ✗ Changed nothing",
                "      (changed nothing)",
                "   2  fill text field “Name” with “••••”",
                "   3  fill text field “Name” with “Ada”"), steps(report.text()));
        assertFalse(report.json().contains("alan@example.com"), report.json());
    }

    @Test
    void theCiLogOfAPassedTestLeavesThemOut() {
        saveThenFill();

        assertEquals(List.of("   1  click button “Save”", "   2  see button “Save” disabled",
                "   3  fill text field “Name” with “Ada”"), steps(report("passed").text(false)));
    }
}
