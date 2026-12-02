package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * Each action's Assertion Status where its View Diff shows (ADR 0027, #830): on its line in {@code user-steps.txt},
 * {@code summary.md} and {@code report.html}, with {@code No assertion} on each View Change no assertion reads and a
 * Misplaced Assertion's line; in {@code user-steps.json} as data.
 */
class AssertionStatusReportTest {

    private final FakePage fake = new FakePage()
            .add("vaadin-button", "text", "Save", "node", "1:9")
            .add("vaadin-text-field", "label", "Name", "value", "Alan", "node", "1:7");
    private final UnifiedPage page = fake.page;

    AssertionStatusReportTest() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    private UnifiedButton save() {
        return page.find(UnifiedButton.class).withText("Save");
    }

    private UnifiedTextField name() {
        return page.find(UnifiedTextField.class).withLabel("Name");
    }

    /**
     * Save disables itself and shows Undo, and only the disabling is asserted; the fill changes only the value it
     * states; the click on Name misses, and Name is asserted after it.
     */
    private void scenario() {
        fake.onClick = () -> {
            fake.components.get(0).put("enabled", "false");
            fake.add("vaadin-button", "text", "Undo", "node", "1:11");
        };
        save().click();
        assertThat(save()).isDisabled();
        name().setValue("Ada");
        fake.onClick = () -> { };
        name().element().click();
        assertThat(name()).hasValue("Ada");
        fake.steps.testReturned();
    }

    private UserStepsReport report() {
        fake.steps.finish();
        return new UserStepsReport(AssertionStatusReportTest.class.getName(), "saves", "Saving", "browserless",
                "passed", null, fake.steps);
    }

    private ScenarioResult readBack() {
        return ScenarioResult.parse(report().json(), "target/unified-evidence/AssertionStatusReportTest/saves/");
    }

    private static final List<String> STEPS = List.of(
            "1  click button “Save”   ⚠ Partly asserted (1/2)",
            "   ~ button “Save”: enabled → disabled",
            "   + button “Undo”   No assertion",
            "2  see button “Save” disabled",
            "3  fill text field “Name” with “Ada”",
            "4  click text field “Name”   ✗ Changed nothing",
            "   (changed nothing)",
            "5  see text field “Name” with value “Ada”   ⚠ Misplaced assertion: click text field “Name” didn't change it");

    @Test
    void textMarksEachActionsStatusEachViewChangeWithNoAssertionAndAMisplacedAssertion() {
        scenario();

        assertEquals(STEPS.stream().map(line -> "   " + line).toList(),
                report().text().lines().skip(1).filter(l -> !l.strip().startsWith("suggest: ")).toList());
    }

    @Test
    void anAssertedActionIsAQuietTick() {
        fake.onClick = () -> fake.components.get(0).put("enabled", "false");
        save().click();
        assertThat(save()).isDisabled();
        fake.steps.testReturned();

        assertEquals("   1  click button “Save”   ✔ 1/1", report().text().lines().skip(1).findFirst().orElseThrow());
    }

    @Test
    void jsonGivesTheStatusEachViewChangesNoAssertionAndTheMisplacedAssertion() throws Exception {
        scenario();

        JsonNode steps = new ObjectMapper().readTree(report().json()).get("steps");
        assertEquals("{\"status\":\"partly-asserted\",\"asserted\":1,\"changes\":2,\"text\":\"Partly asserted (1/2)\"}",
                steps.get(0).get("assertionStatus").toString());
        assertFalse(steps.get(0).get("viewChanges").get(0).has("noAssertion"));
        assertTrue(steps.get(0).get("viewChanges").get(1).get("noAssertion").asBoolean());
        assertTrue(steps.get(2).get("statedChange").asBoolean(), "the fill changed the value it states");
        assertEquals("changed-nothing", steps.get(3).get("assertionStatus").get("status").asString());
        assertEquals("{\"afterIndex\":\"4\",\"afterNumber\":4,"
                + "\"text\":\"Misplaced assertion: click text field “Name” didn't change it\","
                + "\"suggestion\":\"move it before step 4, or assert what click text field “Name” changed\"}",
                steps.get(4).get("misplacedAssertion").toString());
    }

    /** This test class's file, added in the pull request: its scenarios are new. */
    private static final ChangedFiles THIS_FILE_ADDED = ChangedFiles.of("origin/main", List.of(),
            List.of("unified-test-api/src/test/java/com/vaadin/testing/unified/internal/steps/"
                    + "AssertionStatusReportTest.java"), Map.of());

    @Test
    void summaryShowsThemUnderTheStepsOfAScenarioThePullRequestChanged() {
        scenario();

        String md = String.join("\n", new RunSummary("Browserless", List.of(readBack()), 0, THIS_FILE_ADDED)
                .markdown().lines().filter(l -> !l.strip().startsWith("suggest: ")).toList());

        assertTrue(md.contains("```text\n" + String.join("\n", STEPS) + "\n```"), md);
    }

    @Test
    void reportOpensTheChangesOfAnActionWithAViewChangeNoAssertionReads() {
        scenario();

        String html = new RunReport(new RunSummary("Browserless", List.of(readBack()), 0, null), s -> List.of())
                .html().replaceAll("<div class=\"suggest\">.*?</div>", "");

        assertTrue(html.contains("<details class=\"changes\" open><summary>2 changes · "
                + "<span class=\"status partly-asserted\">⚠ Partly asserted (1/2)</span></summary><ul>"
                + "<li>~ button “Save”: enabled → disabled</li>"
                + "<li>+ button “Undo” <span class=\"no-assertion\">No assertion</span></li></ul></details>"), html);
        assertTrue(html.contains("<div class=\"changes none\">changed nothing · "
                + "<span class=\"status changed-nothing\">✗ Changed nothing</span></div>"), html);
        assertTrue(html.contains("<div class=\"finding misplaced\">⚠ Misplaced assertion: click text field “Name” "
                + "didn&#39;t change it</div>"), html);
        assertEquals(1, html.split("class=\"changes none\"", -1).length - 1,
                "the fill whose only change is the value it states says nothing: " + html);
    }

    @Test
    void reportKeepsTheChangesOfAnAssertedActionFolded() {
        fake.onClick = () -> fake.components.get(0).put("enabled", "false");
        save().click();
        assertThat(save()).isDisabled();
        fake.steps.testReturned();

        String html = new RunReport(new RunSummary("Browserless", List.of(readBack()), 0, null), s -> List.of())
                .html();

        assertTrue(html.contains("<details class=\"changes\"><summary>1 change · "
                + "<span class=\"status asserted\">✔ 1/1</span></summary>"), html);
    }

    @Test
    void aPassingScenarioWithANotAssertedActionHasNoFailedMarkInItsText() {
        fake.onClick = () -> fake.components.get(0).put("enabled", "false");
        save().click();
        name().setValue("Ada");
        fake.steps.testReturned();

        String text = report().text();
        assertTrue(text.contains("click button “Save”   ✗ Not asserted (0/1)"), text);
        assertFalse(text.contains("✘"), "✘ marks a failed step only: " + text);
    }

    @Test
    void reportPutsTheStatusOnTheActionsOwnLineToo() {
        scenario();

        String html = new RunReport(new RunSummary("Browserless", List.of(readBack()), 0, null), s -> List.of())
                .html();

        assertTrue(html.contains("<span class=\"text\">click button “Save” "
                + "<span class=\"status partly-asserted\">⚠ Partly asserted (1/2)</span></span>"), html);
        assertTrue(html.contains("<span class=\"text\">click text field “Name” "
                + "<span class=\"status changed-nothing\">✗ Changed nothing</span></span>"), html);
    }
}
