package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedIntegerField;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTemplate;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.AssertionStatus;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import demo.template.OrdersPanel;
import demo.template.OrdersPanelsView;
import demo.template.OrdersView;
import demo.template.SearchBar;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Each action's Assertion Status, the same on every Testing Tool (ADR 0027, #830): which of its View Changes a later
 * assertion reads, and which assertion is Misplaced. The statuses are judged when the test method returns and are not
 * in the reports yet (#829), so this test reads them from the page's User Steps after it.
 */
@UnifiedSpringBootTest
class AssertionStatusesTest {

    private StepRecorder steps;
    /** What the test expects of its actions' statuses, checked once the test method returned. */
    private List<String> expected;
    /** Whether the statuses list the assertion suggested for each View Change no assertion reads. */
    private boolean suggestions;

    /** The Templates each action's View Diff says it couldn't read (#1014), by the action; null to not check. */
    private List<String> notRead;

    @Test
    @DisplayName("An asserted save, a partly asserted one, a click nothing asserts, a missed click and a misplaced assertion")
    void eachActionHasItsAssertionStatus(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        UnifiedTextField total = page.find(UnifiedTextField.class).withLabel("Total");
        UnifiedIntegerField qty = page.find(UnifiedIntegerField.class).withLabel("Qty");
        UnifiedButton save = page.find(UnifiedButton.class).withText("Save");

        page.navigate(OrderLineView.class);
        qty.setValue(2);
        qty.setValue(3);
        assertThat(total).hasValue("30");

        save.click();
        assertThat(total).hasValue("35");
        assertThat(page.find(UnifiedNotification.class).withText("Saved 3 × Alan")).isOpen();
        assertThat(save).isDisabled();

        page.find(UnifiedButton.class).withText("Reset").click();
        save.click();
        assertThat(page.find(UnifiedNotification.class).withText("Saved 1 × Alan")).isOpen();

        page.find(UnifiedTextField.class).withLabel("Name").element().click();
        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alan");

        expected = List.of(
                "fill integer field “Qty” with “2”: Not asserted (0/1)",
                "    ~ text field “Total”: “10” → “20”  No assertion",
                "fill integer field “Qty” with “3”: Asserted (1/1)",
                "click button “Save”: Asserted (3/3)",
                "click button “Reset”: Not asserted (0/3)",
                "    ~ text field “Total”: “35” → “10”  No assertion",
                "    ~ integer field “Qty”: “3” → “1”  No assertion",
                "    ~ button “Save”: disabled → enabled  No assertion",
                "click button “Save”: Partly asserted (1/3)",
                "    ~ text field “Total”: “10” → “15”  No assertion",
                "    ~ button “Save”: enabled → disabled  No assertion",
                "click text field “Name”: Changed nothing",
                "see text field “Name” with value “Alan”: Misplaced assertion after click text field “Name”");
    }

    @Test
    @DisplayName("An assertion on a grid row reads the grid's and the row's View Changes")
    void anAssertionOnAGridRowReadsTheRowsChange(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        UnifiedGrid grid = page.find(UnifiedGrid.class);

        page.navigate(PeopleView.class);
        grid.row().withCellText("Name", "Alan Turing").click();
        assertThat(grid.row().withCellText("Name", "Alan Turing")).isSelected();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(grid.row().withCellText("Name", "Alan M. Turing")).exists();

        expected = List.of(
                "click row where Name is “Alan Turing” in grid: Partly asserted (1/4)",
                "    ~ text field “Name”: “” → “Alan Turing”  No assertion",
                "    ~ text field “Email”: “” → “alan@example.com”  No assertion",
                "    ~ button “Save”: disabled → enabled  No assertion",
                "fill text field “Name” with “Alan M. Turing”: Asserted",
                "click button “Save”: Partly asserted (1/2)",
                "    + notification “Saved Alan M. Turing”  No assertion");
    }

    @Test
    @DisplayName("A fill ends the reading of the field's earlier change: an assertion of the typed value reads the fill")
    void aChangeTheFillStatesEndsTheReadingOfTheFieldsEarlierChange(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");

        page.navigate(PeopleView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
        name.setValue("Alan M. Turing");
        assertThat(name).hasValue("Alan M. Turing");

        // the assertion is about the value the fill typed, not what the row click did to the Name (#884)
        expected = List.of(
                "click row where Name is “Alan Turing” in grid: Not asserted (0/4)",
                "    ~ text field “Name”: “” → “Alan Turing”  No assertion",
                "    ~ text field “Email”: “” → “alan@example.com”  No assertion",
                "    ~ button “Save”: disabled → enabled  No assertion",
                "    ~ grid: selected none → “Alan Turing”  No assertion",
                "fill text field “Name” with “Alan M. Turing”: Asserted");
    }

    @Test
    @DisplayName("Inside a Template a User Step acted in, a fill that enables a button is asserted, not Changed nothing")
    void aChangeInsideATemplateIsSeen(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        UnifiedTemplate panel = page.findTemplate(OrdersPanel.class);

        page.navigate(OrdersView.class);
        panel.findTemplate(SearchBar.class).find(UnifiedTextField.class).withId("filter").setValue("open");
        assertThat(panel.find(UnifiedButton.class).withId("apply")).isEnabled();

        // #943: the View Diff reads inside the Templates the steps acted in, so the fill changed something
        expected = List.of(
                "fill text field (id “filter”) with “open” in search bar in orders panel: Asserted (1/1)");
    }

    @Test
    @DisplayName("A change inside a Template no assertion reads is suggested with the lookup that enters the Template")
    void aChangeInsideATemplateIsSuggestedThroughTheTemplate(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        suggestions = true;

        page.navigate(OrdersView.class);
        page.findTemplate(OrdersPanel.class).findTemplate(SearchBar.class).find(UnifiedTextField.class)
                .withId("filter").setValue("open");

        expected = List.of(
                "fill text field (id “filter”) with “open” in search bar in orders panel: Not asserted (0/1)",
                "    ~ button “Apply filter”: disabled → enabled  No assertion",
                "        suggest: assertThat(page.findTemplate(OrdersPanel.class).find(UnifiedButton.class)"
                        + ".withId(\"apply\")).isEnabled()");
    }

    @Test
    @DisplayName("A Template a second one of its class makes ambiguous is still read where the step acted in it")
    void aTemplateThatBecomesAmbiguousIsReadWhereTheStepActedInIt(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        suggestions = true;

        page.navigate(OrdersPanelsView.class);
        page.findTemplate(OrdersPanel.class).findTemplate(SearchBar.class).find(UnifiedTextField.class)
                .withId("filter").setValue("open");
        assertThat(page.findTemplate(OrdersPanel.class).find(UnifiedButton.class).withId("apply")).isEnabled();
        UnifiedButton addPanel = page.find(UnifiedButton.class).withText("Add panel");
        addPanel.click();
        assertThat(addPanel).isDisabled();
        suggestions = false;
        page.find(UnifiedButton.class).withText("Hold applying").click();

        // #1001: after the click, the panel's lookup matches two; nothing inside the first is read as gone.
        // #1014: the first is still read, pinned, so a change inside it from outside is seen
        expected = List.of(
                "fill text field (id “filter”) with “open” in search bar in orders panel: Asserted (1/1)",
                "click button “Add panel”: Asserted (1/1)",
                "click button “Hold applying”: Not asserted (0/1)",
                "    ~ button “Apply filter”: enabled → disabled  No assertion");
    }

    @Test
    @DisplayName("With view-diffs.templates=all, a change inside a Template no step acted in is seen")
    void aChangeInsideATemplateNoStepActedInIsSeenWithAllTemplates(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        steps.allTemplates(true); // vaadin.testing.view-diffs.templates=all (#1000)

        page.navigate(OrdersPanelsView.class);
        UnifiedButton allow = page.find(UnifiedButton.class).withText("Allow applying");
        allow.click();

        expected = List.of(
                "click button “Allow applying”: Not asserted (0/1)",
                "    ~ button “Apply filter”: disabled → enabled  No assertion",
                "        suggest: assertThat(page.findTemplate(OrdersPanel.class).find(UnifiedButton.class)"
                        + ".withId(\"apply\")).isEnabled()");
        suggestions = true;
    }

    @Test
    @DisplayName("A Template whose lookup matches several, none the one the step acted in, is said not read")
    void aTemplateThatCantBeToldApartIsSaidNotRead(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();

        page.navigate(OrdersPanelsView.class);
        page.findTemplate(OrdersPanel.class).findTemplate(SearchBar.class).find(UnifiedTextField.class)
                .withId("filter").setValue("open");
        assertThat(page.findTemplate(OrdersPanel.class).find(UnifiedButton.class).withId("apply")).isEnabled();
        page.find(UnifiedButton.class).withText("Replace panels").click();

        // the click's own View Changes differ by Testing Tool: a browser's page view reaches into the panels
        expected = null;
        notRead = List.of("click button “Replace panels”: ? orders panel: not read (2 match)",
                "click button “Replace panels”: ? search bar in orders panel: not read (2 match)");
    }

    /** The statuses are judged once the test method returned: they are read after it. */
    @AfterEach
    void eachActionHasTheStatusItsAssertionsGiveIt() {
        if (steps == null) {
            return;
        }
        List<String> statuses = new ArrayList<>();
        for (StepRecorder.Entry entry : steps.entries()) {
            StepRecorder.Step step = (StepRecorder.Step) entry;
            AssertionStatus status = step.assertionStatus();
            if (status != null) {
                statuses.add(step.phrase().render() + ": " + status.text());
                status.noAssertion().forEach(change -> {
                    statuses.add("    " + change.text() + "  No assertion");
                    if (suggestions) {
                        statuses.add("        suggest: " + status.suggestion(change));
                    }
                });
            }
            if (step.misplacedAfter() != null) {
                statuses.add(step.phrase().render() + ": Misplaced assertion after "
                        + step.misplacedAfter().phrase().render());
            }
        }
        if (expected != null) {
            assertEquals(expected, statuses, String.join("\n", statuses));
        }
        if (notRead != null) {
            List<String> said = new ArrayList<>();
            for (StepRecorder.Entry entry : steps.entries()) {
                StepRecorder.Step step = (StepRecorder.Step) entry;
                if (step.viewDiff() != null) {
                    step.viewDiff().notRead().forEach(line -> said.add(step.phrase().render() + ": " + line));
                }
            }
            assertEquals(notRead, said, String.join("\n", said));
        }
    }
}
