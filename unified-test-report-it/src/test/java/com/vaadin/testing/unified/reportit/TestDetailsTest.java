package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedAside;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Test details, a test's page, opened from disk: its steps and each step's evidence, its To-dos, what it can be run
 * again with, a Replay's conversation, a local Replay's own report, and All tests with its search.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(DiskReport.class)
@BaseUrl(provider = DiskReport.class)
class TestDetailsTest {

    @Test
    @DisplayName("A failed test opens on its failed step, with the failure's screenshot boxed")
    void opensOnItsFailedStep(UnifiedPage page) {
        page.navigate("report.html#scenario=CheckoutTest/pays/");
        UnifiedAside side = Report.side(page);
        assertThat(side.find(UnifiedSection.class).withAccessibleName("The failure")).hasTextContaining("no receipt");
        assertThat(selectedStep(page)).hasTextContaining("click button “Pay”");
        UnifiedSection step = evidence(page);
        // the screenshot and its box are inside the link that opens it
        UnifiedLink shot = Report.shot(step);
        NativeImage screenshot = shot.find(NativeImage.class).withAttribute("src", "CheckoutTest/pays/failure.png");
        assertThat(screenshot).exists();
        // the box lands on the step's component in the screenshot, at the fractions of it the run measured
        assertThat(Report.stepTarget(shot)).isVisible().isPlacedAt(screenshot, 0.1, 0.25, 0.3, 0.05);

        // its To-do, continued in its coach: Understand says what the badges said
        assertThat(side).isVisible();
        UnifiedSection in = side.find(UnifiedSection.class).withAccessibleName("Its To-dos");
        assertThat(in.find(UnifiedParagraph.class)).hasText("This test is in a To-do:");
        assertThat(in.find(UnifiedListItem.class)).hasCount(1);
        assertThat(in.find(UnifiedListItem.class)).hasTextContaining("Step 2 fails: click button “Pay”");
        assertFalse(side.element().getText().contains("look at"), side.element().getText());
        UnifiedLink go = in.find(UnifiedLink.class);
        assertThat(go).hasText("Continue this to-do →");
        go.click();
        assertThat(Report.card(page)).exists();
        assertThat(Report.crumbs(page)).hasItems("To do", "1. Fix a failing test");
        assertThat(page).hasFragment("todo=1");

        // back where the run opens: its To-dos
        page.navigate("report.html#scenario=CheckoutTest/pays/");
        assertThat(selectedStep(page)).exists();
        page.pressKey("Escape");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        assertThat(page).hasFragment("");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The arrows move between steps, and a step shows its target and what it changed")
    void arrowsMoveBetweenSteps(UnifiedPage page) {
        page.navigate("report.html#scenario=CheckoutTest/pays/");
        assertThat(selectedStep(page)).hasTextContaining("click button “Pay”");
        page.pressKey("ArrowUp");
        assertThat(selectedStep(page)).hasTextContaining("open Checkout");
        assertThat(page).hasFragment("scenario=CheckoutTest%2Fpays%2F&step=1");
        UnifiedLink shot = Report.shot(evidence(page));
        assertThat(Report.stepTarget(shot)).isPlacedAt(shot.find(NativeImage.class), 0.5, 0.125, 0.25, 0.0625);

        UnifiedDetails changes = evidence(page).find(UnifiedDetails.class).withAttribute("data-id", "changes");
        assertThat(changes).hasTextContaining("12 changes · ⚠ Partly asserted (10/12)");
        UnifiedListItem line = changes.find(UnifiedList.class).withClassName("changes").find(UnifiedListItem.class);
        // ten changes, then how many more
        assertThat(line).hasCount(11);
        List<UnifiedListItem> lines = line.all();
        assertThat(lines.get(10)).hasText("… 2 more");
        assertThat(lines.get(0)).hasTextContaining("No assertion");
        assertThat(lines.get(0)).hasTextContaining("see(notification(\"Paid\")) after CheckoutTest.java:12");
        assertThat(changes.find(UnifiedButton.class).withAttribute("data-copy", "see(notification(\"Paid\"))")).exists();
        assertFalse(lines.get(1).element().getText().contains("No assertion"));

        page.pressKey("ArrowDown");
        assertThat(selectedStep(page)).hasTextContaining("click button “Pay”");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A Browserless step shows its tree with the component it acted on, and names are text")
    void aBrowserlessStepShowsItsTree(UnifiedPage page) {
        page.navigate("report.html#view=all&scenario=PeopleTest/edits/&step=2");
        UnifiedContainer tree = evidence(page).find(UnifiedContainer.class).withAttribute("role", "tree");
        UnifiedContainer target = tree.find(UnifiedContainer.class).withAttribute("role", "treeitem").withClassName("target");
        assertThat(target).isVisible();
        assertThat(target).hasTextContaining("Button");
        assertThat(target).hasTextContaining("this step");
        assertThat(tree).hasTextContaining("Ann");
        assertThat(evidence(page).find(UnifiedParagraph.class).withText("Location: /people")).exists();
        // a name is never markup: its tags show as text
        assertThat(Report.side(page).find(UnifiedHeading.class).withClassName("side-title")).hasTextContaining("<b>People</b> are edited");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A test with a Replay line can be run again with the evidence it lacks")
    void runAgainWithTheEvidenceItLacks(UnifiedPage page) {
        page.navigate("report.html#view=all&scenario=PeopleTest/edits/");
        UnifiedContainer again = page.find(UnifiedContainer.class).withId("run-again");
        NativeSelect with = again.find(NativeSelect.class).withAccessibleName("The evidence to run this test again with");
        // it kept a tree after a step: the video and the trace are offered, which run on Playwright
        assertEquals(List.of("a Video Walkthrough", "Playwright's trace"), with.getOptions());
        assertThat(again.find(UnifiedContainer.class).withClassName("hint")).hasTextContaining("runs on Playwright, not Browserless");

        with.selectOption("Playwright's trace");
        again.find(UnifiedButton.class).withAccessibleName("Copy the build command that runs this test again with this evidence").click();
        assertThat(Report.lineToRun(again)).hasText("mvn test -Dtest='PeopleTest#edits' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.playwright.trace=on");

        // no Replay line, nothing to run again
        page.navigate("report.html#scenario=CheckoutTest/pays/");
        assertThat(selectedStep(page)).exists();
        assertThat(page.find(UnifiedContainer.class).withId("run-again")).doesNotExist();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A paired Replay shows its conversation after its steps")
    void aPairedReplaysConversation(UnifiedPage page) {
        page.navigate("report.html#view=all&scenario=AskTest/asks/");
        UnifiedAside side = Report.side(page);
        UnifiedListItem said = side.find(UnifiedList.class).withClassName("said").find(UnifiedListItem.class);
        assertThat(said).hasCount(4);
        assertThat(side.find(UnifiedParagraph.class).withText("The AI Agent drove last.")).exists();
        List<UnifiedListItem> entries = said.all();
        assertThat(entries.get(0)).hasTextContaining("AI Agent Save <never> enables");
        assertThat(entries.get(1)).hasTextContaining("Person used the page by hand before step 1");
        assertThat(entries.get(2)).hasTextContaining("Person let the AI Agent drive");
        assertThat(entries.get(3)).hasTextContaining("AI Agent ran step");
        UnifiedDetails evidence = side.find(UnifiedDetails.class).withClassName("replay-evidence");
        evidence.open();
        assertThat(evidence.find(UnifiedListItem.class).withTextContaining("conversation.json")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("From disk, Replay before this step copies its line on Test details")
    void replayBeforeThisStepCopiesItsLine(UnifiedPage page) {
        page.navigate("report.html#scenario=SignUpTest/typesEmail/");
        UnifiedNativeButton replay = evidence(page).find(UnifiedNativeButton.class).withText("Replay before step 2");
        assertThat(replay).exists();
        // from disk, nothing runs
        assertThat(page.find(ReportButton.class).runningAJob()).doesNotExist();
        replay.click();
        assertThat(Report.lineToRun(evidence(page)))
                .hasText("mvn test -Dtest='SignUpTest#typesEmail' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A Replay's report is a page of its To-do in the shell, and Back returns to the To-do")
    void aReplaysReport(UnifiedPage page, DiskReport.Run run) {
        // the Replay's own report, where a local Replay writes it: replay/<Class>.<method>/ beside the run's report
        page.navigate(run.replayReport());

        // the shell of the run it replayed: its words in the top bar, its menu, a breadcrumb to the To-do
        UnifiedSection verdict = page.find(UnifiedSection.class).withAccessibleName("Verdict");
        assertThat(page.find(UnifiedParagraph.class).withId("verdict-words")).hasText("Held before step 2, then ended by you");
        assertThat(Report.runWords(page)).hasTextContaining("2 failed");
        assertThat(page.find(com.vaadin.testing.unified.component.UnifiedNav.class).withAccessibleName("Main menu")).exists();
        assertThat(Report.crumbs(page)).hasItemsMatching("To do", "1\\. .+", "Replay before step 2, \\d\\d:\\d\\d");
        assertThat(verdict).hasTextContaining("Playwright (chromium)");
        // from disk, Replay again copies its line, held before the same step
        UnifiedNativeButton again = verdict.find(UnifiedNativeButton.class).withText("Replay again");
        again.click();
        assertThat(Report.lineToRun(verdict)).hasTextContaining("-Dvaadin.testing.replay.step=2");
        assertThat(Report.intro(page)).hasTextContaining("where it held");
        // the intro underlines its glossary words: one or more
        assertThat(Report.intro(page).find(UnifiedSpan.class).withClassName("term")).exists();

        // its steps: the one it ran, the one it held before, which the run had
        UnifiedListItem step = page.find(UnifiedSection.class).withAccessibleName("Steps").find(UnifiedListItem.class).withClassName("sstep");
        assertThat(step).hasCount(2);
        assertThat(step.all().get(0)).hasTextContaining("ran");
        assertThat(step.all().get(1)).hasTextContaining("click button “Pay”");
        assertThat(step.all().get(1)).hasTextContaining("held before");

        // what was tried on the page, with each answer
        UnifiedListItem tried = page.find(UnifiedList.class).withId("tried").find(UnifiedListItem.class);
        assertThat(tried).hasCount(2);
        assertThat(tried.all().get(0)).hasTextContaining("describe button \"Pay\"");
        assertThat(tried.all().get(0)).hasTextContaining("disabled");

        // Back to the to-do: the run's report, on the To-do's coach at See it
        Report.back(page).click();
        assertThat(Report.stage(page, 1).withClassName("on")).exists();
        assertThat(Report.crumbs(page)).hasItems("To do", "1. Fix a failing test");
        assertThat(page).hasPath("report.html").hasFragment("todo=1&stage=1");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The side panel only browses; each test names its To-do, and the search finds a step")
    void allTestsAndItsSearch(UnifiedPage page) {
        // the To-dos are the one way to what needs fixing (#1056): no list of the failed or the passed tests
        page.navigate("report.html#view=all");
        assertThat(Report.runWords(page)).hasTextContaining("2 failed");
        assertThat(Report.mainMenu(page)).hasItemsContaining("To do", "All tests", "Videos");
        UnifiedGrid grid = page.find(UnifiedGrid.class).withAccessibleName("All tests");
        assertThat(grid).hasColumn("To-do");
        // the To-do's number, as the To do list has it
        assertThat(grid.row().withCellTextContaining("To-do", "Step 2 fails: click button “Pay”")).exists();
        assertTrue(grid.row().withCellTextContaining("To-do", "Step 2 fails: click button “Pay”").getCellText("To-do").startsWith("1."));
        // no badges of what the steps left unchecked
        assertThat(grid.row().withCellTextContaining("To-do", "partly asserted")).doesNotExist();

        // the old list of the failed tests is the To do list now
        page.navigate("report.html#view=failed");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();

        page.navigate("report.html#view=all");
        page.find(UnifiedTextField.class).withAccessibleName("Search tests, test classes and steps").setValue("save");
        assertThat(page.find(UnifiedSpan.class).withId("count")).hasText("1 of 5");
        assertThat(grid).hasRowCount(1);
        assertThat(grid.row().withCellTextContaining("Test", "are edited")).exists();
        assertThat(grid.row().withCellTextContaining("Test", "step 2: click button “Save”")).exists();
        assertThat(page).hasFragment("view=all&q=save");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    /** The step picked in the side's list. */
    private static UnifiedListItem selectedStep(UnifiedPage page) {
        return Report.side(page).find(UnifiedListItem.class).withAttribute("role", "option").withAttribute("aria-selected", "true");
    }

    /** The picked step's evidence. */
    private static UnifiedSection evidence(UnifiedPage page) {
        return page.find(UnifiedSection.class).withAccessibleName("The step’s evidence");
    }
}
