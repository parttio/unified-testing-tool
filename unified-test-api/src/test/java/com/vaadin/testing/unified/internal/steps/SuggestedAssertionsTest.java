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
 * The assertion a View Diff suggests for each View Change no assertion reads (ADR 0027, #831): one per changed state,
 * with the value as it was seen, in the Findable View's page-level lookup, on an indented {@code suggest:} line that
 * names where to paste it.
 */
class SuggestedAssertionsTest {

    private final FakePage fake = new FakePage()
            .add("vaadin-text-field", "label", "Total", "value", "10", "node", "1:8")
            .add("vaadin-button", "text", "Save", "node", "1:9");
    private final UnifiedPage page = fake.page;

    SuggestedAssertionsTest() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    private Map<String, String> component(String name) {
        return fake.components.stream()
                .filter(c -> name.equals(c.get("label")) || name.equals(c.get("text"))).findFirst().orElseThrow();
    }

    private static int line() {
        return StackWalker.getInstance().walk(s -> s.skip(1).findFirst().orElseThrow()).getLineNumber();
    }

    /** The lines listed under the first step: its View Changes and their suggestions. */
    private List<String> underFirstStep() {
        fake.steps.testReturned();
        return fake.lines().lines().skip(1).takeWhile(l -> l.startsWith("      ")).map(String::strip).toList();
    }

    @Test
    void aValueNoAssertionReadsSuggestsHasValueWithTheValueSeenAfterTheActionsLine() {
        fake.onClick = () -> component("Total").put("value", "15");

        page.find(UnifiedButton.class).withText("Save").click(); int at = line();

        assertEquals(List.of("~ text field “Total”: “10” → “15”   No assertion",
                "suggest: assertThat(page.find(UnifiedTextField.class).withLabel(\"Total\")).hasValue(\"15\")"
                        + "   after SuggestedAssertionsTest.java:" + at),
                underFirstStep());
    }

    /** The suggested assertions of the test's actions, in order, without where to paste them. */
    private List<String> suggestions() {
        fake.steps.testReturned();
        return fake.lines().lines().map(String::strip).filter(l -> l.startsWith("suggest: "))
                .map(l -> l.substring("suggest: ".length()).replaceAll(" {3}after .*", "")).toList();
    }

    private void clickSave() {
        page.find(UnifiedButton.class).withText("Save").click();
    }

    @Test
    void aCheckboxThatGotCheckedSuggestsIsChecked() {
        fake.add("vaadin-checkbox", "label", "Subscribe", "node", "1:10");
        fake.onClick = () -> component("Subscribe").put("checked", "true");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedCheckbox.class).withLabel(\"Subscribe\")).isChecked()"),
                suggestions());
    }

    @Test
    void aCheckboxThatGotUncheckedSuggestsIsNotChecked() {
        fake.add("vaadin-checkbox", "label", "Subscribe", "checked", "true", "node", "1:10");
        fake.onClick = () -> component("Subscribe").put("checked", "false");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedCheckbox.class).withLabel(\"Subscribe\")).isNotChecked()"),
                suggestions());
    }

    @Test
    void aButtonThatGotDisabledSuggestsIsDisabledAndOneEnabledAgainIsEnabled() {
        fake.add("vaadin-button", "text", "Delete", "enabled", "false", "node", "1:11");
        fake.onClick = () -> {
            component("Save").put("enabled", "false");
            component("Delete").put("enabled", "true");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedButton.class).withText(\"Save\")).isDisabled()",
                "assertThat(page.find(UnifiedButton.class).withText(\"Delete\")).isEnabled()"), suggestions());
    }

    @Test
    void aComponentThatGotHiddenSuggestsIsHiddenAndOneShownAgainIsVisible() {
        fake.add("vaadin-button", "text", "Help", "node", "1:12")
                .add("vaadin-button", "text", "Undo", "visible", "false", "node", "1:13");
        fake.onClick = () -> {
            component("Help").put("visible", "false");
            component("Undo").put("visible", "true");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedButton.class).withText(\"Help\")).isHidden()",
                "assertThat(page.find(UnifiedButton.class).withText(\"Undo\")).isVisible()"), suggestions());
    }

    @Test
    void aFieldThatTurnedInvalidSuggestsIsInvalidAndOneThatTurnedValidIsValid() {
        fake.add("vaadin-text-field", "label", "Email", "value", "a@", "node", "1:14")
                .add("vaadin-text-field", "label", "Phone", "value", "1", "invalid", "true", "node", "1:15");
        fake.onClick = () -> {
            component("Email").put("invalid", "true");
            component("Email").put("errorMessage", "Enter a valid email");
            component("Phone").put("invalid", "false");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedTextField.class).withLabel(\"Email\")).isInvalid()",
                "assertThat(page.find(UnifiedTextField.class).withLabel(\"Phone\")).isValid()"), suggestions());
    }

    @Test
    void aChangedLineWithSeveralStatesSuggestsOneCallForEach() {
        fake.onClick = () -> {
            component("Total").put("value", "15");
            component("Total").put("enabled", "false");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedTextField.class).withLabel(\"Total\"))"
                + ".isDisabled().hasValue(\"15\")"), suggestions());
    }

    @Test
    void aComponentThatAppearedSuggestsExistsAndANotificationOrDialogIsOpen() {
        fake.onClick = () -> {
            fake.add("vaadin-button", "text", "Undo", "node", "1:20");
            fake.add("vaadin-notification", "text", "Saved", "node", "1:21");
            fake.add("vaadin-dialog", "headerTitle", "Receipt", "node", "1:22");
            fake.add("vaadin-text-field", "label", "Number", "value", "7", "node", "1:23", "ancestors", "1:22");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedButton.class).withText(\"Undo\")).exists()",
                "assertThat(page.find(UnifiedNotification.class).withText(\"Saved\")).isOpen()",
                "assertThat(page.find(UnifiedDialog.class).withHeaderTitle(\"Receipt\")).isOpen()"),
                suggestions().stream().sorted(java.util.Comparator.comparing(s -> s.contains("Undo") ? 0
                        : s.contains("Notification") ? 1 : 2)).toList());
    }

    @Test
    void aComponentThatVanishedSuggestsDoesNotExistOnItsLookupBeforeAndADialogIsClosed() {
        fake.add("vaadin-button", "text", "Skip", "node", "1:24")
                .add("vaadin-dialog", "headerTitle", "Welcome", "node", "1:25");
        fake.onClick = () -> fake.components.removeIf(c -> "Skip".equals(c.get("text"))
                || "Welcome".equals(c.get("headerTitle")));

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedDialog.class).withHeaderTitle(\"Welcome\")).isClosed()",
                "assertThat(page.find(UnifiedButton.class).withText(\"Skip\")).doesNotExist()"),
                suggestions());
    }

    @Test
    void aRenamedComponentSuggestsExistsOnItsNewName() {
        fake.onClick = () -> component("Save").put("text", "Saved");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedButton.class).withText(\"Saved\")).exists()"),
                suggestions());
    }

    @Test
    void aRenameWithAnotherChangedStateSuggestsThatStateOnTheNewName() {
        fake.onClick = () -> {
            component("Save").put("text", "Saved");
            component("Saved").put("enabled", "false");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedButton.class).withText(\"Saved\")).isDisabled()"),
                suggestions());
    }

    @Test
    void aNewSelectedTabSuggestsHasSelectedTab() {
        fake.add("vaadin-tabsheet", "tabs", "Orders,Users", "selected", "Orders", "node", "1:26");
        fake.onClick = () -> fake.components.stream().filter(c -> c.containsKey("tabs")).findFirst().orElseThrow()
                .put("selected", "Users");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedTabSheet.class)).hasSelectedTab(\"Users\")"),
                suggestions());
    }

    @Test
    void aGridWithAnotherRowCountSuggestsHasRowCount() {
        fake.add("vaadin-grid", "headers", "Name", "rows", "Alan;Ada", "node", "1:27");
        fake.onClick = () -> fake.components.stream().filter(c -> c.containsKey("rows")).findFirst().orElseThrow()
                .put("rows", "Alan;Ada;Grace");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class)).hasRowCount(3)"), suggestions());
    }

    @Test
    void aValueIsSuggestedInTheTypeTheFieldsAssertionTakesAndAnEmptyOneAsEmpty() {
        fake.add("vaadin-integer-field", "label", "Qty", "value", "1", "node", "1:28")
                .add("vaadin-number-field", "label", "Weight", "value", "1", "node", "1:29")
                .add("vaadin-text-field", "label", "Note", "value", "fragile", "node", "1:30");
        fake.onClick = () -> {
            component("Qty").put("value", "3");
            component("Weight").put("value", "2.5");
            component("Note").put("value", "");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedTextField.class).withLabel(\"Note\")).isEmpty()",
                "assertThat(page.find(UnifiedNumberField.class).withLabel(\"Weight\")).hasValue(2.5)",
                "assertThat(page.find(UnifiedIntegerField.class).withLabel(\"Qty\")).hasValue(3)"), suggestions());
    }

    @Test
    void aSecretValueIsNeverSuggested() {
        fake.onClick = () -> component("Total").put("value", "s3cret");
        fake.steps.secret("s3cret");

        clickSave();

        assertEquals(List.of(), suggestions());
        assertFalse(fake.lines().contains("s3cret"));
    }

    @Test
    void aStateWithNoAssertionGetsNoSuggestion() {
        fake.onClick = () -> component("Total").put("readonly", "true");

        clickSave();

        assertEquals(List.of(), suggestions());
        assertTrue(fake.lines().contains("~ text field “Total”: editable → read-only   No assertion"),
                fake.lines());
    }

    @Test
    void aComponentNothingOfItsOwnSinglesOutIsLookedUpThroughItsContainer() {
        fake.add("vaadin-text-field", "label", "Total", "value", "1", "node", "1:31", "ancestors", "1:30")
                .add("vaadin-dialog", "headerTitle", "Edit line", "node", "1:30");
        fake.onClick = () -> fake.components.stream().filter(c -> "1:31".equals(c.get("node"))).findFirst()
                .orElseThrow().put("value", "2");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedDialog.class).withHeaderTitle(\"Edit line\")"
                + ".find(UnifiedTextField.class).withLabel(\"Total\")).hasValue(\"2\")"), suggestions());
    }

    // ---------------------------------------------------------------- a Misplaced Assertion

    /** A click on Total that misses, then Total asserted: a Misplaced Assertion. */
    private void misplaced() {
        page.find(UnifiedTextField.class).withLabel("Total").element().click();
        assertThat(page.find(UnifiedTextField.class).withLabel("Total")).hasValue("10");
        fake.steps.testReturned();
    }

    @Test
    void aMisplacedAssertionSuggestsMovingItBeforeTheActionOrAssertingWhatTheActionChanged() {
        misplaced();

        assertEquals(List.of("1  click text field “Total”   ✗ Changed nothing",
                "   (changed nothing)",
                "2  see text field “Total” with value “10”   ⚠ Misplaced assertion: click text field “Total” didn't "
                        + "change it",
                "     suggest: move it before step 1, or assert what click text field “Total” changed"),
                fake.lines().lines().map(l -> l.substring(3)).toList());
    }

    // ---------------------------------------------------------------- user-steps.json, summary.md, report.html

    private UserStepsReport report() {
        fake.steps.finish();
        return new UserStepsReport(SuggestedAssertionsTest.class.getName(), "saves", "Saving", "browserless",
                "passed", null, fake.steps);
    }

    private ScenarioResult readBack() {
        return ScenarioResult.parse(report().json(), "target/unified-evidence/SuggestedAssertionsTest/saves/");
    }

    /** Save changes Total, nothing asserts it, then a click on Name misses and Name is asserted. */
    private void saveThenMisplaced() {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan", "node", "1:7");
        fake.onClick = () -> component("Total").put("value", "15");
        clickSave();
        fake.onClick = () -> { };
        page.find(UnifiedTextField.class).withLabel("Name").element().click();
        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alan");
        fake.steps.testReturned();
    }

    @Test
    void jsonGivesEachViewChangeWithNoAssertionItsSuggestionAndAMisplacedAssertionOne() throws Exception {
        saveThenMisplaced();

        JsonNode steps = new ObjectMapper().readTree(report().json()).get("steps");
        assertEquals("assertThat(page.find(UnifiedTextField.class).withLabel(\"Total\")).hasValue(\"15\")",
                steps.get(0).get("viewChanges").get(0).get("suggestion").asString());
        assertEquals("move it before step 2, or assert what click text field “Name” changed",
                steps.get(2).get("misplacedAssertion").get("suggestion").asString());
    }

    /** This test class's file, added in the pull request: its scenarios are new. */
    private static final ChangedFiles THIS_FILE_ADDED = ChangedFiles.of("origin/main", List.of(),
            List.of("unified-test-api/src/test/java/com/vaadin/testing/unified/internal/steps/"
                    + "SuggestedAssertionsTest.java"), Map.of());

    @Test
    void summaryListsTheSuggestionsAsUserStepsTxtDoes() {
        saveThenMisplaced();
        String txt = report().text();

        String md = new RunSummary("Browserless", List.of(readBack()), 0, THIS_FILE_ADDED).markdown();

        List<String> suggestLines = txt.lines().filter(l -> l.strip().startsWith("suggest: ")).toList();
        assertEquals(2, suggestLines.size(), txt);
        suggestLines.forEach(line -> assertTrue(md.contains(line.substring(3) + "\n"), md));
    }

    @Test
    void reportGivesEachSuggestionACopyButton() {
        saveThenMisplaced();

        String html = new RunReport(new RunSummary("Browserless", List.of(readBack()), 0, null), s -> List.of())
                .html();

        String code = "assertThat(page.find(UnifiedTextField.class).withLabel(&quot;Total&quot;)).hasValue(&quot;15&quot;)";
        assertTrue(html.contains("<div class=\"suggest\">suggest: <code>" + code + "</code> <span class=\"replay\">"
                + "<button type=\"button\" class=\"copy\" aria-label=\"Copy the suggested assertion\" data-copy=\""
                + code + "\">⧉</button><span class=\"copied\" role=\"status\"></span></span> after "
                + "SuggestedAssertionsTest.java:"), html);
        assertTrue(html.contains("<div class=\"finding misplaced suggest\">suggest: move it before step 2, or assert "
                + "what click text field “Name” changed</div>"), html);
    }

    // ---------------------------------------------------------------- a fill that changed only what it states

    @Test
    void aFillWhoseOnlyChangeIsTheValueItTypedGetsNoSuggestion() {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan", "node", "1:7");

        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");

        assertEquals(List.of(), suggestions());
        assertEquals("Asserted", ((StepRecorder.Step) fake.steps.entries().get(0)).assertionStatus().text());
    }

    // ---------------------------------------------------------------- grid rows (#828)

    private Map<String, String> grid() {
        return fake.components.stream().filter(c -> c.containsKey("keys")).findFirst().orElseThrow();
    }

    /** A grid of Ada and Alan, keyed 1 and 2, whose rows the View Diff compares one by one. */
    private void people() {
        fake.add("vaadin-grid", "headers", "Name,Email", "rows", "Ada|ada@x;Alan|alan@x", "keys", "1;2",
                "node", "1:40");
    }

    @Test
    void aChangedCellSuggestsHasCellTextOnTheRowByItsLabelAfterTheChange() {
        people();
        fake.onClick = () -> grid().put("rows", "Ada|ada@x;Alan|alan@y");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Alan\"))"
                + ".hasCellText(\"Email\", \"alan@y\")"), suggestions());
    }

    @Test
    void aRowRenamedByTheCellThatNamesItIsLookedUpByItsNewText() {
        people();
        fake.onClick = () -> grid().put("rows", "Ada|ada@x;Alan M.|alan@x");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Alan M.\"))"
                + ".hasCellText(\"Name\", \"Alan M.\")"), suggestions());
    }

    @Test
    void aRowThatAppearedSuggestsExistsAndOneThatVanishedDoesNotExist() {
        people();
        fake.onClick = () -> {
            grid().put("rows", "Alan|alan@x;Grace|grace@x");
            grid().put("keys", "2;3");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Grace\")).exists()",
                "assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Ada\")).doesNotExist()"),
                suggestions());
    }

    @Test
    void aRowWhoseDetailsOpenedSuggestsHasDetailsOpen() {
        people();
        fake.onClick = () -> grid().put("details", "0");

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Ada\"))"
                + ".hasDetailsOpen()"), suggestions());
    }

    @Test
    void aNewSelectionSuggestsIsSelectedOnEachSelectedRowAndNoneThatNoRowIsSelected() {
        people();
        fake.onClick = () -> grid().put("selected", "1");
        clickSave();
        fake.onClick = () -> grid().put("selected", "");
        clickSave();

        assertEquals(List.of(
                "assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Alan\")).isSelected()",
                "assertThat(page.find(UnifiedGrid.class).row().selected()).doesNotExist()"), suggestions());
    }

    @Test
    void aNewSortSuggestsTheColumnsSortDirection() {
        people();
        fake.onClick = () -> {
            grid().put("rows", "Alan|alan@x;Ada|ada@x");
            grid().put("keys", "2;1");
            grid().put("sort", "0:DESCENDING");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class).column(\"Name\")).isSortedDescending()"),
                suggestions());
    }

    @Test
    void moreRowLinesThanTheCapSuggestTheRowCount() {
        people();
        fake.onClick = () -> {
            grid().put("rows", "Ada|ada@x;Alan|alan@x;A|a;B|b;C|c;D|d;E|e;F|f");
            grid().put("keys", "1;2;3;4;5;6;7;8");
        };

        clickSave();

        assertEquals(List.of("assertThat(page.find(UnifiedGrid.class)).hasRowCount(8)"), suggestions());
    }
}
