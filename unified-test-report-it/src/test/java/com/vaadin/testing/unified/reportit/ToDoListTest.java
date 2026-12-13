package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNav;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * The To do list, where a run's report opens (ADR 0041), and the pages it leads to, opened from disk: the map of
 * views, Later, the filter of what a PR changed, and a report written before reports had To-dos.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(DiskReport.class)
@BaseUrl(provider = DiskReport.class)
class ToDoListTest {

    @Test
    @DisplayName("The run opens on its To do list, in order, with Start on the next")
    void opensOnItsToDoList(UnifiedPage page) {
        page.navigate("report.html");
        // a sentence of what the run found, then how many are done: from disk, the page can't tell
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).hasText("2 tests fail. 2 things to do, in this order.");
        assertThat(page.find(UnifiedParagraph.class).withId("progress")).hasTextContaining("0 of 2 done.");
        assertThat(experimental(page)).hasTextContaining("Experimental.");

        // the To-dos in order, each a row in words: what to do, its kind, its test and view, why
        List<UnifiedListItem> rows = Report.toDoRows(page);
        assertEquals(2, rows.size());
        assertThat(Report.toDos(page).withAttribute("role", "list")).exists();
        for (int i = 0; i < 2; i++) {
            UnifiedListItem row = rows.get(i);
            assertThat(row.find(UnifiedSpan.class).withClassName("g-num")).hasText(String.valueOf(i + 1));
            assertThat(row.find(UnifiedHeading.class)).hasText((i + 1) + ". Fix a failing test");
            // a To-do's kind is a word
            assertThat(row.find(UnifiedSpan.class).withClassName("g-kind")).hasText("Failing test");
        }
        assertThat(rows.get(0).find(UnifiedContainer.class).withClassName("g-where")).hasText("CheckoutTest › pays · on the Checkout view");
        assertThat(rows.get(0).find(UnifiedContainer.class).withClassName("g-reason")).hasText("Step 2 fails: click button “Pay”");
        assertThat(rows.get(1).find(UnifiedContainer.class).withClassName("g-where")).hasText("SignUpTest › typesEmail · on the Sign Up view");
        assertThat(rows.get(1).find(UnifiedContainer.class).withClassName("g-reason")).hasText("The test looks for “E-mail”; the page has “Email”");
        // Start on the next only, Open on the others, each named for its To-do
        assertThat(rows.get(0).find(UnifiedLink.class).withAccessibleName("Start to-do 1: Fix a failing test")).hasText("Start →");
        assertThat(rows.get(1).find(UnifiedLink.class).withAccessibleName("Open to-do 2: Fix a failing test")).hasText("Open");
        assertThat(rows.get(0).find(UnifiedSpan.class).withText("Next")).exists();
        assertThat(rows.get(1).find(UnifiedSpan.class).withText("Next")).doesNotExist();

        // Later, folded: the tests that end without a check
        NativeDetails later = page.find(NativeDetails.class).withId("later");
        assertFalse(later.isOpen(), "Later is folded");
        assertThat(later.find(UnifiedListItem.class).withText("PeopleTest › edits")).isHidden();
        later.toggle();
        assertThat(later.find(UnifiedListItem.class).withText("PeopleTest › edits")).isVisible();
        // from disk, nothing is done in this session
        assertThat(page.find(UnifiedSection.class).withId("fixed")).doesNotExist();

        rows.get(1).find(UnifiedLink.class).withText("Open").click();
        assertThat(Report.card(page)).exists();
        assertThat(page).hasFragment("todo=2");
        assertThat(Report.crumbs(page)).hasItems("To do", "2. Fix a failing test");
        assertThat(page.find(UnifiedSpan.class).withClassName("g-chip").withTextContaining("fill text field “E-mail”")).exists();

        Report.back(page).click();
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        page.find(UnifiedLink.class).withText("Browse all 5 tests →").click();
        assertThat(Report.title(page)).hasText("All tests");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The map of views is a page of its own, from the To do list")
    void theMapOfViews(UnifiedPage page) {
        page.navigate("report.html");
        page.find(UnifiedLink.class).withText("See where they are in the app →").click();
        assertThat(Report.title(page)).hasText("Where they are in the app");
        assertThat(page).hasFragment("view=map");
        assertThat(Report.crumbs(page)).hasItems("To do", "Where they are in the app");
        assertThat(Report.back(page)).hasText("← Back to the To do list");
        assertThat(Report.current(Report.menu(page, "home"))).exists();

        UnifiedSection checkout = page.find(UnifiedSection.class).withAccessibleName("Checkout");
        assertThat(checkout.find(UnifiedHeading.class)).hasText("Checkout 1 To-do");
        assertThat(page.find(UnifiedSection.class).withAccessibleName("Sign Up").find(UnifiedHeading.class)).hasText("Sign Up 1 To-do");
        UnifiedLink pay = checkout.find(UnifiedLink.class);
        assertThat(pay.find(UnifiedSpan.class).withClassName("g-num")).hasText("1.");
        assertThat(pay).hasTextContaining("Fix a failing test");
        assertThat(pay).hasTextContaining("Step 2 fails: click button “Pay”");
        // the views whose tests pass, folded into one tile
        UnifiedSection passing = page.find(UnifiedSection.class).withAccessibleName("Views whose tests pass");
        assertThat(passing).hasTextContaining("other views");
        assertThat(passing).hasTextContaining("People");

        // a To-do opened from the map goes back to the map
        page.find(UnifiedSection.class).withAccessibleName("Sign Up").find(UnifiedLink.class).click();
        assertThat(Report.card(page)).exists();
        assertThat(page).hasFragment("todo=2&view=map");
        assertThat(Report.crumbs(page)).hasItems("To do", "Where they are in the app", "2. Fix a failing test");
        Report.back(page).click();
        assertThat(Report.title(page)).hasText("Where they are in the app");
        Report.back(page).click();
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A run with nothing to do says so clearly")
    void nothingToDo(UnifiedPage page, DiskReport.Run run) {
        run.onlyPassing();
        page.navigate("report.html");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).hasText("No test fails, and there is nothing to do.");
        assertThat(page.find(UnifiedSection.class).withId("nothing-to-do"))
                .hasText("✓ Nothing to do. The test passed on Playwright, with nothing to look at.");
        assertThat(Report.toDos(page)).doesNotExist();
        assertThat(page.find(UnifiedParagraph.class).withId("progress")).doesNotExist();
        assertThat(page.find(UnifiedLink.class).withId("map-link")).doesNotExist();
        assertThat(Report.menuCount(page, "home")).hasText("0 left");
        // no buttons, so no line on what they do opened from a file
        assertThat(page.find(UnifiedContainer.class).withId("serve")).doesNotExist();
        assertThat(Report.intro(page)).hasTextContaining("What this run asks of you: nothing now.");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("An old problem link still opens its To-do")
    void anOldProblemLink(UnifiedPage page) {
        // #problem=N, before To-do replaced problem (#1080), still opens the To-do with that number
        page.navigate("report.html#problem=2&stage=1&tab=page");
        assertThat(page.find(UnifiedSpan.class).withClassName("g-chip").withTextContaining("fill text field “E-mail”")).exists();
        assertThat(Report.stage(page, 1).withAttribute("aria-current", "step")).exists();

        page.find(UnifiedNativeButton.class).withText("Next: Fix →").click();
        assertThat(Report.stage(page, 2).withAttribute("aria-current", "step")).exists();
        assertThat(page).hasFragment("todo=2&stage=2");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Changed in this PR is a filter of the To-dos, shown first")
    void changedInThisPr(UnifiedPage page, DiskReport.Run run) {
        // the PR changed CheckoutTest: its failure is one of the two To-dos
        run.changedCheckoutTest();
        page.navigate("report.html");
        UnifiedNativeButton filter = page.find(UnifiedNativeButton.class).withId("only-changed");
        assertThat(filter).hasText("1 of these To-dos is in tests this PR changed");
        assertThat(page.find(UnifiedParagraph.class).withId("changed-filter")).isBefore(Report.toDos(page));
        assertEquals(2, Report.toDoRows(page).size());
        assertThat(Report.toDoRows(page).get(0).find(UnifiedSpan.class).withClassName("g-pr")).hasText("In a test this PR changed");

        filter.click();
        assertThat(filter.withAttribute("aria-pressed", "true")).exists();
        assertThat(Report.toDos(page).find(UnifiedListItem.class).withClassName("g-item")).hasCount(1);
        UnifiedListItem shown = Report.toDoRows(page).get(0);
        assertThat(shown).hasTextContaining("Step 2 fails: click button “Pay”");
        // a To-do keeps its number
        assertThat(shown.find(UnifiedSpan.class).withClassName("g-num")).hasText("1");

        page.find(UnifiedLink.class).withId("all-todos").click();
        assertThat(Report.toDos(page).find(UnifiedListItem.class).withClassName("g-item")).hasCount(2);
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A report written before reports had a To do list opens on All tests")
    void writtenBeforeToDoLists(UnifiedPage page, DiskReport.Run run) {
        run.beforeToDoLists();
        page.navigate("report.html");
        assertThat(Report.title(page)).hasText("All tests");
        assertThat(page.find(UnifiedNav.class).withAccessibleName("Breadcrumb")).isVisible();
        assertThat(Report.mainMenu(page)).hasItemsContaining("All tests", "Videos");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).doesNotExist();
        String text = page.find(UnifiedContainer.class).withId("app").element().getText();
        for (String old : List.of("Needs a look", "To look at", "What to look at")) {
            assertFalse(text.contains(old), old);
        }

        page.navigate("report.html#scenario=CheckoutTest/pays/");
        assertThat(page.find(UnifiedSection.class).withClassName("failure")).hasTextContaining("no receipt");
        assertThat(page.find(UnifiedContainer.class).withClassName("g-in-todos")).doesNotExist();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("All tests counts the tests skipped without starting, as the top bar does")
    void countsTheSkipped(UnifiedPage page, DiskReport.Run run) {
        run.skipped(2);
        page.navigate("report.html#view=all");
        assertThat(Report.runWords(page)).hasTextContaining("3 of 7 tests passed, 2 failed, 2 skipped");
        assertThat(Report.menuCount(page, "all")).hasText("7 tests");
        assertThat(page.find(UnifiedParagraph.class).withId("not-started"))
                .hasTextContaining("7 tests: the 5 ones below, and 2 tests skipped without starting");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Compare is in the menu only when there is a base to compare with")
    void compareWithABase(UnifiedPage page, DiskReport.Run run) {
        page.navigate("report.html");
        assertThat(Report.menu(page, "compare")).doesNotExist();

        run.changedCheckoutTest();
        page.reload();
        assertThat(Report.mainMenu(page)).hasItemsContaining("To do", "All tests", "Videos", "Compare");
        assertThat(Report.menuCount(page, "compare")).hasText("1 changed");
        Report.menu(page, "compare").click();
        assertThat(Report.title(page)).hasText("Changed in this PR");
        assertThat(Report.crumbs(page)).hasItems("Compare", "Changed in this PR");
        assertThat(Report.current(Report.menu(page, "compare"))).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    private static UnifiedParagraph experimental(UnifiedPage page) {
        return page.find(UnifiedParagraph.class).withClassName("g-experimental");
    }
}
