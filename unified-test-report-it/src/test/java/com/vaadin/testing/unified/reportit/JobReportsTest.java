package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNav;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * A job's own report (#1085): a Replay's and a recheck's report are pages of their To-do, in the shell of the run,
 * with what was tried on it; served, and from disk.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(LiveReview.class)
@BaseUrl(provider = LiveReview.class)
class JobReportsTest {

    @Test
    @DisplayName("A Replay's and a recheck's report are pages of their To-do, with what was tried on it")
    void reportsArePagesOfTheirToDo(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        int checkout = Report.toDo(page, "click button “Pay”");

        // a Replay, ended from the page
        page.navigate("report.html#todo=" + checkout + "&stage=1");
        page.find(UnifiedNativeButton.class).withText("Replay before step 2").click();
        UnifiedContainer live = page.find(UnifiedContainer.class).withClassName("g-live");
        assertThat(live.find(UnifiedParagraph.class).withClassName("g-live-head").withTimeout(Report.JOB)).exists();
        live.find(UnifiedNativeButton.class).withText("Run step 2").click();
        assertThat(live.find(UnifiedContainer.class).withClassName("g-answer")).hasTextContaining("Card declined");
        live.find(UnifiedNativeButton.class).withText("End Replay").click();
        UnifiedContainer replay = page.find(UnifiedContainer.class).withClassName("g-replay");
        assertThat(Report.result(replay, "The Replay ended")).exists();
        assertThat(replay.find(UnifiedLink.class).withText("Its report")).exists();

        // a recheck that still fails, then one after the developer's change that passes
        page.find(UnifiedNativeButton.class).withText("4. Recheck Run it again").click();
        UnifiedContainer box = Report.job(page, "recheck");
        UnifiedNativeButton recheck = page.find(UnifiedNativeButton.class).withText("Recheck now");
        recheck.click();
        assertThat(Report.result(box, "Still fails")).exists();
        page.backendStep("the developer adds the receipt check to CheckoutTest",
                () -> review.change("src/test/java/demo/CheckoutTest.java", "class CheckoutTest { /* receipt */ }\n"));
        recheck.click();
        assertThat(Report.fixedNote(page)).exists();

        // the passing recheck's report: a page of its To-do, in the shell of the run it rechecked
        box.find(UnifiedParagraph.class).withTextContaining("Passes now").find(UnifiedLink.class).withText("its report")
                .click();
        assertThat(page).hasPathMatching(
                Pattern.quote("session/" + review.jobDir("3-recheck-") + "/report.html"));
        UnifiedContainer verdict = page.find(UnifiedContainer.class).withId("verdict");
        assertThat(verdict.find(UnifiedContainer.class).withId("verdict-words"))
                .hasText("✓ Passes. To-do " + checkout + " is done.");
        assertThat(verdict).hasTextContaining("CheckoutTest.java");
        UnifiedList crumbs = page.find(UnifiedNav.class).withId("crumbs").find(UnifiedList.class);
        assertThat(crumbs.find(UnifiedListItem.class)).hasCount(3);
        assertThat(crumbs.find(UnifiedListItem.class).withText("To do")).exists();
        assertThat(crumbs.find(UnifiedListItem.class).withTextContaining(checkout + ". ")).exists();
        // "Recheck 2, 10:42": its time by a pattern waits on #1130
        assertThat(crumbs.find(UnifiedListItem.class).withTextContaining("Recheck 2, ")).exists();
        assertThat(page.find(UnifiedContainer.class).withId("run-words")).hasTextContaining("failed");
        // one or more, retried, waits on #1130
        assertFalse(page.find(UnifiedContainer.class).withId("intro").find(UnifiedSpan.class).withClassName("term")
                .all().isEmpty(), "the intro underlines its glossary words");

        // tried on this to-do: the Replay, the recheck that failed, this one, in the order they ran
        UnifiedNav tried = page.find(UnifiedNav.class).withAccessibleName("Tried on this to-do");
        assertThat(tried.find(UnifiedContainer.class).withClassName("chip")).hasCount(3);
        assertThat(tried.find(UnifiedLink.class).withTextContaining("Replay before step 2")).exists();
        assertThat(tried.find(UnifiedLink.class).withClassName("ko")).exists();
        assertThat(tried.find(UnifiedSpan.class).withAttribute("aria-current", "page")).hasTextContaining("Recheck 2");
        assertThat(page.find(UnifiedContainer.class).withId("since"))
                .hasTextContaining("Step 2 passes now (it failed in the run).");
        assertThat(page.find(UnifiedLink.class).withId("next-todo")).hasText("Next to-do →");

        // the Replay's report from its chip: a page of the same To-do
        tried.find(UnifiedLink.class).withTextContaining("Replay before step 2").click();
        assertThat(page).hasPathMatching(Pattern.quote("session/" + review.jobDir("1-replay-") + "/replay/") + ".*");
        assertThat(page.find(UnifiedContainer.class).withId("verdict-words"))
                .hasText("Held before step 2, then ended by you");
        assertThat(crumbs.find(UnifiedListItem.class).withTextContaining("Replay before step 2, ")).exists();
        UnifiedList triedThere = page.find(UnifiedList.class).withId("tried");
        assertThat(triedThere.find(UnifiedListItem.class)).hasCount(2);
        assertThat(page.find(UnifiedContainer.class).withId("verdict").find(ReportButton.class).runningAJob())
                .isVisible();

        // Back to the to-do: the run's coach, at See it
        page.find(UnifiedLink.class).withId("crumb-back").click();
        assertThat(page.find(UnifiedNativeButton.class).withText("Replay before step 2")).exists();
        // at #todo=1&stage=1: the fragment waits on #1129
        assertThat(page).hasPath("report.html");

        // from disk, the recheck's page still finds its run and its session
        page.navigate(review.fileUrl("target/unified-review/session/" + review.jobDir("3-recheck-") + "/report.html"));
        assertThat(page.find(UnifiedContainer.class).withId("verdict-words")).hasTextContaining("✓ Passes.");
        assertThat(tried.find(UnifiedContainer.class).withClassName("chip")).hasCount(3);
        assertThat(crumbs.find(UnifiedListItem.class).withText("To do")).exists();
        assertThat(page).hasNoErrors();
    }
}
