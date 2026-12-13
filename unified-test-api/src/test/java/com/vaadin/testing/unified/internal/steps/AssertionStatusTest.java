package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Each action's Assertion Status (ADR 0027, #830): how many of its View Changes a later assertion reads, which View
 * Changes have no assertion, and which assertions are Misplaced. The save changes the Total, shows a notification and
 * disables Save.
 */
class AssertionStatusTest {

    private final FakePage fake = new FakePage()
            .add("vaadin-text-field", "label", "Name", "value", "Alan", "node", "1:7")
            .add("vaadin-text-field", "label", "Total", "value", "10", "node", "1:8")
            .add("vaadin-button", "text", "Save", "node", "1:9");
    private final UnifiedPage page = fake.page;

    AssertionStatusTest() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    private Map<String, String> component(String label) {
        return fake.components.stream()
                .filter(c -> label.equals(c.get("label")) || label.equals(c.get("text"))).findFirst().orElseThrow();
    }

    /** What clicking Save does: the Total changes, a notification appears and Save is disabled. */
    private void saveChangesThree() {
        fake.onClick = () -> {
            component("Total").put("value", "15");
            fake.add("vaadin-notification", "text", "Saved Alan", "node", "1:20");
            component("Save").put("enabled", "false");
        };
    }

    private StepRecorder.Step step(int n) {
        return (StepRecorder.Step) fake.steps.entries().get(n - 1);
    }

    private UnifiedButton save() {
        return page.find(UnifiedButton.class).withText("Save");
    }

    private UnifiedTextField field(String label) {
        return page.find(UnifiedTextField.class).withLabel(label);
    }

    @Test
    void aFocusAndAClickThatOnlyMoveFocusAreAssertedByHasFocus() {
        FakePage recipe = new FakePage()
                .add("vaadin-button", "text", "Add a note", "node", "1:7")
                .add("vaadin-text-field", "label", "Note", "node", "1:8");
        recipe.steps.viewDiffs(ViewDiff.viewer(recipe.page.run()));
        // a browser: focus() and a click focus their button, whose listener then focuses the field (#1170)
        recipe.onFocus = c -> recipe.moveFocus(c);
        recipe.onClick = () -> recipe.moveFocus(recipe.components.get(1)); // the field was shown already

        UnifiedButton addNote = recipe.page.find(UnifiedButton.class).withText("Add a note");
        addNote.focus();
        assertThat(addNote).hasFocus();
        addNote.click();
        assertThat(recipe.page.find(UnifiedTextField.class).withLabel("Note")).hasFocus();
        recipe.steps.testReturned();

        List<StepRecorder.Step> steps = recipe.steps.entries().stream().map(StepRecorder.Step.class::cast).toList();
        assertEquals("Asserted", steps.get(0).assertionStatus().text(), "focus states where focus goes");
        assertNull(steps.get(1).misplacedAfter());
        assertEquals("Asserted (1/1)", steps.get(2).assertionStatus().text());
        assertEquals(List.of("~ text field “Note”: not focused → focused"),
                steps.get(2).viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList());
        assertNull(steps.get(3).misplacedAfter());
    }

    @Test
    void aClickThatOnlyMovesAStateThePageMarksWithAriaIsAssertedByTheAssertionOnIt() {
        FakePage chapters = new FakePage()
                .add("vaadin-button", "text", "Open", "aria-pressed", "true", "node", "1:7")
                .add("vaadin-button", "text", "Pay", "aria-pressed", "false", "node", "1:8");
        chapters.steps.viewDiffs(ViewDiff.viewer(chapters.page.run()));
        chapters.onClick = () -> {
            chapters.components.get(0).put("aria-pressed", "false");
            chapters.components.get(1).put("aria-pressed", "true");
        };

        chapters.page.find(UnifiedButton.class).withText("Pay").click();
        assertThat(chapters.page.find(UnifiedButton.class).withText("Pay")).exists();
        assertThat(chapters.page.find(UnifiedButton.class).withText("Open")).exists();
        chapters.steps.testReturned();

        StepRecorder.Step click = (StepRecorder.Step) chapters.steps.entries().get(0);
        assertEquals("Asserted (2/2)", click.assertionStatus().text());
        assertNull(((StepRecorder.Step) chapters.steps.entries().get(1)).misplacedAfter());
    }

    /**
     * A plain page, as the Unified Report is (#1162): a live panel, a container the Findable View doesn't list, whose
     * Run button adds an answer div with no role to it. Plain HTML has no Flow node.
     */
    private static FakePage livePanel() {
        FakePage live = new FakePage()
                .add("div", "testId", "live", "text", "Live: held before step 2")
                .add("button", "in", "live", "text", "Run step 2");
        live.steps.viewDiffs(ViewDiff.viewer(live.page.run()));
        live.onClick = () -> {
            live.components.get(0).put("text", "Live: held before step 2 Card declined");
            live.add("div", "in", "live", "className", "g-answer", "text", "Card declined");
        };
        return live;
    }

    @Test
    void aClickThatOnlyAddsTextToAContainerAStepNamedIsAssertedByTheAssertionInsideIt() {
        FakePage live = livePanel();
        UnifiedContainer panel = live.page.find(UnifiedContainer.class).withTestId("live");

        assertThat(panel).hasTextContaining("Live");
        panel.find(UnifiedNativeButton.class).withText("Run step 2").click();
        assertThat(panel.find(UnifiedContainer.class).withClassName("g-answer")).hasTextContaining("Card declined");
        live.steps.testReturned();

        StepRecorder.Step click = (StepRecorder.Step) live.steps.entries().get(1);
        assertEquals(List.of("~ container (test id “live”): text adds “Card declined”"),
                click.viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList());
        assertEquals("Asserted (1/1)", click.assertionStatus().text());
        assertNull(((StepRecorder.Step) live.steps.entries().get(2)).misplacedAfter());
    }

    @Test
    void aContainerNoStepNamedBeforeTheActionIsNotReadForIt() {
        FakePage live = livePanel();

        live.page.find(UnifiedNativeButton.class).withText("Run step 2").click();
        assertThat(live.page.find(UnifiedContainer.class).withClassName("g-answer")).hasTextContaining("Card");
        live.steps.testReturned();

        StepRecorder.Step click = (StepRecorder.Step) live.steps.entries().get(0);
        assertEquals("Changed nothing", click.assertionStatus().text());
    }

    @Test
    void aContainerTextChangeNoAssertionReadsHasNoAssertionAndNoSuggestion() {
        FakePage live = livePanel();
        UnifiedContainer panel = live.page.find(UnifiedContainer.class).withTestId("live");

        assertThat(panel).exists();
        panel.find(UnifiedNativeButton.class).withText("Run step 2").click();
        live.steps.testReturned();

        StepRecorder.Step click = (StepRecorder.Step) live.steps.entries().get(1);
        assertEquals("Not asserted (0/1)", click.assertionStatus().text());
        assertEquals(List.of("~ container (test id “live”): text adds “Card declined”"), noAssertion(click));
    }

    @Test
    void aSaveWhoseEveryChangeIsAssertedIsAsserted() {
        saveChangesThree();

        save().click();
        assertThat(field("Total")).hasValue("15");
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan");
        assertThat(save()).isDisabled();
        fake.steps.testReturned();

        AssertionStatus status = step(1).assertionStatus();
        assertEquals(AssertionStatus.Status.ASSERTED, status.status());
        assertEquals(3, status.asserted());
        assertEquals(3, status.changes());
    }

    private static List<String> noAssertion(StepRecorder.Step action) {
        return action.assertionStatus().noAssertion().stream().map(ViewDiff.ViewChange::text).toList();
    }

    @Test
    void anAssertionOnlyOnAnUnchangedFieldLeavesTheSaveNotAssertedAndIsMisplaced() {
        saveChangesThree();

        save().click();
        assertThat(field("Name")).hasValue("Alan");
        fake.steps.testReturned();

        assertEquals("Not asserted (0/3)", step(1).assertionStatus().text());
        assertEquals(List.of("+ notification “Saved Alan”", "~ text field “Total”: “10” → “15”",
                "~ button “Save”: enabled → disabled"), noAssertion(step(1)));
        assertSame(step(1), step(2).misplacedAfter());
    }

    @Test
    void aLooseAssertionOnTheNotificationReadsItsAppearance() {
        saveChangesThree();

        save().click();
        assertThat(page.find(UnifiedNotification.class)).exists();
        fake.steps.testReturned();

        assertEquals("Partly asserted (1/3)", step(1).assertionStatus().text());
        assertNull(step(2).misplacedAfter(), "not flagged after a partly asserted action");
    }

    @Test
    void anAssertionOnTheNotificationOnlyLeavesTotalAndSaveWithNoAssertion() {
        saveChangesThree();

        save().click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan");
        fake.steps.testReturned();

        assertEquals(AssertionStatus.Status.PARTLY_ASSERTED, step(1).assertionStatus().status());
        assertEquals(List.of("~ text field “Total”: “10” → “15”", "~ button “Save”: enabled → disabled"),
                noAssertion(step(1)));
    }

    @Test
    void anActionWithNoAssertionAfterItIsNotAssertedWithoutAMisplacedFlag() {
        saveChangesThree();

        save().click();
        fake.onClick = () -> { };
        field("Name").setValue("Ada");
        fake.steps.testReturned();

        assertEquals("Not asserted (0/3)", step(1).assertionStatus().text());
        assertNull(step(2).misplacedAfter());
    }

    @Test
    void aClickThatMissedChangedNothingAndTheAssertionAfterItIsMisplaced() {
        field("Name").element().click();
        assertThat(field("Name")).hasValue("Alan");
        fake.steps.testReturned();

        assertEquals(AssertionStatus.Status.CHANGED_NOTHING, step(1).assertionStatus().status());
        assertEquals("Changed nothing", step(1).assertionStatus().text());
        assertSame(step(1), step(2).misplacedAfter());
        assertEquals(List.of(
                "changed-nothing click text field “Name”: Changed nothing",
                "misplaced-assertion see text field “Name” with value “Alan”: Misplaced assertion: click text field “Name” didn't change it"),
                fake.steps.assertionFindings().stream().map(f -> f.kind() + " " + f.text()).toList());
    }

    @Test
    void aChangeReadOnlyAfterTheComponentChangedAgainHasNoAssertion() {
        fake.add("vaadin-text-field", "label", "Qty", "value", "1", "node", "1:10");
        fake.onClick = () -> { };
        // the Total follows the quantity, as the application computes it
        page.find(UnifiedTextField.class).withLabel("Qty").setValue("2");
        component("Total").put("value", "20");
        page.find(UnifiedTextField.class).withLabel("Qty").setValue("3");
        component("Total").put("value", "30");
        assertThat(field("Total")).hasValue("30");
        fake.steps.testReturned();

        assertEquals(List.of("~ text field “Total”: “10” → “20”"), noAssertion(step(1)));
        assertEquals("Asserted (1/1)", step(2).assertionStatus().text());
        assertEquals(List.of("not-asserted fill text field “Qty” with “2”: Not asserted (0/1)"),
                fake.steps.assertionFindings().stream().map(f -> f.kind() + " " + f.text()).toList());
    }

    @Test
    void aFillWhoseOnlyChangeIsTheValueItTypedIsAssertedNotChangedNothing() {
        field("Name").setValue("Ada");
        assertThat(field("Name")).hasValue("Ada");
        fake.steps.testReturned();

        assertEquals(List.of(), step(1).viewDiff().changes(), "the value the step states is left out");
        assertFalse(step(1).viewDiff().changedNothing(), "but the fill changed the field");
        assertEquals("Asserted", step(1).assertionStatus().text());
        assertNull(step(2).misplacedAfter());
        assertEquals(List.of(), fake.steps.assertionFindings());
    }

    /** What clicking Save does here: it fills in the Name, as clicking a row of a grid fills in its form. */
    private void saveFillsInTheName() {
        fake.onClick = () -> component("Name").put("value", "Alan Turing");
    }

    @Test
    void aChangeTheNextActionStatesEndsTheReadingOfTheComponentsEarlierChange() {
        saveFillsInTheName();

        save().click();
        fake.onClick = () -> { };
        field("Name").setValue("Alan M. Turing");
        assertThat(field("Name")).hasValue("Alan M. Turing");
        fake.steps.testReturned();

        assertEquals("Not asserted (0/1)", step(1).assertionStatus().text(),
                "the assertion is about the value the fill typed, not what the click did to the Name");
        assertEquals("Asserted", step(2).assertionStatus().text());
        assertEquals(List.of("not-asserted click button “Save”: Not asserted (0/1)"),
                fake.steps.assertionFindings().stream().map(f -> f.kind() + " " + f.text()).toList());
    }

    @Test
    void aChangeTheNextActionStatesOnAnotherComponentLeavesTheReadingOpen() {
        saveFillsInTheName();

        save().click();
        fake.onClick = () -> { };
        field("Total").setValue("12");
        assertThat(field("Name")).hasValue("Alan Turing");
        fake.steps.testReturned();

        assertEquals("Asserted (1/1)", step(1).assertionStatus().text());
    }

    @Test
    void aChangeAnActionInAnotherWindowStatesLeavesTheReadingOpen() {
        UnifiedPage other = page.openWindow();
        saveFillsInTheName();

        save().click();
        fake.onClick = () -> { };
        other.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
        assertThat(field("Name")).hasValue("Alan M. Turing");
        fake.steps.testReturned();

        assertEquals("Asserted (1/1)", step(2).assertionStatus().text(),
                "the fill in window 2 is not in this window's timeline");
    }

    @Test
    void aGetterReadOfTheChangedComponentReadsItsChange() {
        fake.onClick = () -> component("Total").put("value", "15");

        save().click();
        assertEquals("15", field("Total").getValue());
        fake.steps.testReturned();

        assertEquals("Asserted (1/1)", step(1).assertionStatus().text());
    }

    @Test
    void describeAndTheEscapeHatchReadNothing() {
        fake.onClick = () -> component("Total").put("value", "15");

        save().click();
        page.describe();
        field("Total").element().tryUnwrap(StringBuilder.class);
        fake.steps.testReturned();

        assertEquals("Not asserted (0/1)", step(1).assertionStatus().text());
    }

    @Test
    void anActionFollowedByABackendStepHasNoAssertionStatus() {
        saveChangesThree();

        save().click();
        page.backendStep("order is stored", () -> { });
        fake.onClick = () -> { };
        field("Name").setValue("Ada");
        fake.steps.testReturned();

        assertNull(step(1).assertionStatus());
        assertEquals(List.of(), fake.steps.assertionFindings());
    }

    @Test
    void aNavigationHasNoAssertionStatus() {
        page.navigate("people");
        fake.onClick = () -> fake.path = "profile";
        save().click();
        fake.steps.testReturned();

        assertNull(step(1).assertionStatus(), "open");
        assertNull(step(2).assertionStatus(), "a click that opened another path");
    }

    @Test
    void aTestThatFailedHasNoAssertionStatuses() {
        saveChangesThree();

        save().click();
        assertThrows(AssertionError.class, () -> assertThat(field("Name")).hasValue("Ada"));

        assertNull(step(1).assertionStatus(), "the test method didn't return");
        assertEquals(List.of(), fake.steps.assertionFindings());
    }

    @Test
    void goingBackHasTheViewDiffOfWhatTheHistoryBroughtBack() {
        // issue #1142: the browser's Back is an action, with its View Diff
        fake.onHistory = () -> {
            fake.components.remove(component("Save"));
            fake.add("vaadin-dialog", "headerTitle", "Edit person", "node", "1:30");
        };

        page.goBack();
        assertThat(page.find(UnifiedDialog.class).withHeaderTitle("Edit person")).exists();
        fake.steps.testReturned();

        assertEquals(List.of("+ dialog “Edit person”", "- button “Save”"),
                step(1).viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList());
    }

    @Test
    void anAssertionOnAComponentInsideADialogThatAppearedReadsTheDialog() {
        fake.onClick = () -> {
            fake.add("vaadin-dialog", "headerTitle", "Edit person", "node", "1:30");
            fake.add("vaadin-text-field", "label", "Email", "value", "alan@example.com", "node", "1:31",
                    "ancestors", "1:30");
        };

        save().click();
        assertThat(field("Email")).hasValue("alan@example.com");
        fake.steps.testReturned();

        assertEquals(List.of("+ dialog “Edit person” (1 component)"),
                step(1).viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList());
        assertEquals("Asserted (1/1)", step(1).assertionStatus().text());
    }

    @Test
    void anAssertionThatAVanishedComponentIsGoneReadsItsVanishing() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person", "node", "1:30");
        fake.onClick = () -> fake.components.removeIf(c -> "Edit person".equals(c.get("headerTitle")));

        save().click();
        assertThat(page.find(UnifiedDialog.class).withHeaderTitle("Edit person")).doesNotExist();
        fake.steps.testReturned();

        assertEquals("Asserted (1/1)", step(1).assertionStatus().text());
        assertNull(step(2).misplacedAfter());
    }

    @Test
    void anActionOnAComponentThatAppearedReadsItsAppearance() {
        fake.onClick = () -> {
            if (fake.components.stream().noneMatch(c -> "Delete".equals(c.get("text")))) {
                fake.add("vaadin-button", "text", "Delete", "node", "1:40");
            }
        };

        save().click();
        page.find(UnifiedButton.class).withText("Delete").click();
        fake.steps.testReturned();

        assertEquals("Asserted (1/1)", step(1).assertionStatus().text());
    }

    @Test
    void aVanishedComponentIsReadByItsLastLookup() {
        fake.onClick = () -> fake.add("vaadin-dialog", "headerTitle", "Edit person", "testId", "edit", "opened", "true",
                "node", "1:30");
        save().click();
        assertThat(page.find(UnifiedDialog.class).withTestId("edit")).isOpen();

        fake.onClick = () -> fake.components.removeIf(c -> "edit".equals(c.get("testId")));
        save().click();
        assertThat(page.find(UnifiedDialog.class).withTestId("edit")).doesNotExist();
        fake.steps.testReturned();

        assertEquals("Asserted (1/1)", step(1).assertionStatus().text());
        assertEquals(List.of("- dialog “Edit person”"),
                step(3).viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList());
        assertEquals("Asserted (1/1)", step(3).assertionStatus().text());
    }

    @Test
    @SuppressWarnings("unchecked")
    void theFindingsAreInUserStepsJsonAndSummaryJson() {
        saveChangesThree();
        save().click();
        assertThat(field("Name")).hasValue("Alan");
        fake.steps.testReturned();
        fake.steps.finish();

        String userSteps = new UserStepsReport("demo.SaveTest", "saves", "Saving", "browserless", "passed", null,
                fake.steps).json();
        List<Map<String, Object>> findings = (List<Map<String, Object>>) ((Map<String, Object>) JsonReader
                .parse(userSteps)).get("findings");
        assertEquals(List.of(
                Map.of("kind", "not-asserted", "stepIndex", "1", "stepNumber", 1L,
                        "text", "click button “Save”: Not asserted (0/3)"),
                Map.of("kind", "misplaced-assertion", "stepIndex", "2", "stepNumber", 2L,
                        "text", "see text field “Name” with value “Alan”: Misplaced assertion: click button “Save” didn't change it")),
                findings.stream().map(f -> Map.of("kind", f.get("kind"), "stepIndex", f.get("stepIndex"),
                        "stepNumber", ((Number) f.get("stepNumber")).longValue(), "text", f.get("text"))).toList());

        ScenarioResult scenario = ScenarioResult.parse(userSteps, "SaveTest/saves/");
        Map<String, Object> run = (Map<String, Object>) JsonReader.parse(new RunSummaryJson(
                new RunSummary("Browserless", List.of(scenario), 0, null), s -> List.of()).json());
        Map<String, Object> summarized = ((List<Map<String, Object>>) run.get("scenarios")).get(0);
        assertEquals(findings, summarized.get("findings"));
    }
}
