package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNativeInput;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedTabs;
import com.vaadin.testing.unified.component.UnifiedVideo;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * See it, the second stage of a To-do (ADR 0041): a served report records a video of the failing test, and holds a
 * Replay of it live, with its commands, under the stage and under Test details (ADR 0026, #1083).
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(LiveReview.class)
@BaseUrl(provider = LiveReview.class)
class SeeItTest {

    @Test
    @DisplayName("A video recorded from the page plays in See it, with its steps as chapters")
    void recordsAVideo(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        int checkout = Report.toDo(page, "click button “Pay”");
        page.navigate("report.html#todo=" + checkout + "&stage=1&tab=video");
        page.find(UnifiedNativeButton.class).withText("Record a video").click();

        UnifiedList chapters = page.find(UnifiedList.class).withClassName("g-chapters");
        assertThat(chapters.withTimeout(Report.JOB)).exists();
        assertThat(chapters.find(UnifiedNativeButton.class)).hasCount(2);
        assertThat(chapters.find(UnifiedNativeButton.class).withClassName("bad")).hasCount(1);
        UnifiedVideo video = page.find(UnifiedVideo.class);
        assertTrue(video.getSource().startsWith("session/1-video-CheckoutTest.pays/CheckoutTest/pays/video.webm"),
                video.getSource());
        assertThat(video.withTimeout(Report.JOB)).isLoaded();
        assertTrue(video.getDuration() > 0.5, "its length: " + video.getDuration());
        assertThat(page.find(UnifiedNativeButton.class).withAttribute("data-tab", "video")
                .withAttribute("aria-selected", "true")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A Replay is held live in See it, and a recheck waits for it")
    void holdsAReplayLive(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        int checkout = Report.toDo(page, "click button “Pay”");
        page.navigate("report.html#todo=" + checkout + "&stage=1");
        page.find(UnifiedNativeButton.class).withText("Replay before step 2").click();

        UnifiedContainer live = page.find(UnifiedContainer.class).withClassName("g-live");
        assertThat(live.find(UnifiedParagraph.class).withClassName("g-live-head").withTimeout(Report.JOB))
                .hasTextContaining("Live: the test is held before User Step 2: click button “Pay”");
        assertThat(live).hasTextContaining("withText(\"Pay\").click()");
        live.find(UnifiedNativeButton.class).withText("Run step 2").click();
        assertThat(live.find(UnifiedContainer.class).withClassName("g-answer")).hasTextContaining("Card declined");
        live.find(UnifiedNativeInput.class).withAccessibleName("A lookup to try on the live page")
                .setValue("page.find(UnifiedButton.class).withText(\"Pay\")");
        live.find(UnifiedNativeButton.class).withText("Find").click();
        assertThat(live.find(UnifiedContainer.class).withClassName("g-answer")).hasCount(2);
        assertThat(live).hasTextContaining("1 match");

        // one job at a time: a recheck waits for the held Replay, and says so
        page.find(UnifiedNativeButton.class).withText("4. Recheck Run it again").click();
        page.find(UnifiedNativeButton.class).withText("Recheck now").click();
        assertThat(Report.result(Report.job(page, "recheck"), "Queued: job 1 (replay) is running")).exists();

        page.find(UnifiedNativeButton.class).withText("2. See it Watch it happen").click();
        live.find(UnifiedNativeButton.class).withText("End Replay").click();
        assertThat(live.withTimeout(Report.JOB)).doesNotExist();
        assertThat(page.find(UnifiedParagraph.class).withTextContaining("The Replay ended")).exists();
        page.backendStep("the Replay heard step, find and end", () -> assertEquals(
                List.of("step", "find page.find(UnifiedButton.class).withText(\"Pay\")", "end"), review.heard()));
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Replay before this step on Test details starts a Replay, as the To-do's does")
    void testDetailsStartsAReplay(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "#scenario=CheckoutTest/pays/");
        UnifiedContainer step = page.find(UnifiedContainer.class).withId("step");
        assertThat(step.find(ReportButton.class).withText("Replay before step 2").runningAJob()).exists();
        assertThat(step.find(ReportButton.class).showingItsLine()).doesNotExist();
        step.find(UnifiedNativeButton.class).withText("Replay before step 2").click();

        UnifiedContainer live = step.find(UnifiedContainer.class).withClassName("g-live");
        assertThat(live.find(UnifiedParagraph.class).withClassName("g-live-head").withTimeout(Report.JOB))
                .hasTextContaining("Live: the test is held before User Step 2: click button “Pay”");
        assertThat(live.find(UnifiedNativeButton.class).withText("Run step 2")).exists();

        live.find(UnifiedNativeButton.class).withText("End Replay").click();
        assertThat(live.withTimeout(Report.JOB)).doesNotExist();
        assertThat(step.find(UnifiedParagraph.class).withTextContaining("The Replay ended")).exists();
        page.backendStep("the Replay heard end", () -> assertEquals(List.of("end"), review.heard()));
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Open the full console shows the held Replay's own page, with the panel's commands in its Conversation")
    void opensTheFullConsole(UnifiedPage page, LiveReview.Review review) {
        review.realReplay();
        Report.openServed(page, review, "");
        int checkout = Report.toDo(page, "click button “Pay”");
        page.navigate("report.html#todo=" + checkout + "&stage=1");
        page.find(UnifiedNativeButton.class).withText("Replay before step 2").click();
        UnifiedContainer live = page.find(UnifiedContainer.class).withClassName("g-live");
        assertThat(live.find(UnifiedParagraph.class).withClassName("g-live-head").withTimeout(Report.JOB)).exists();

        // the panel's quick commands, as the person's
        live.find(UnifiedNativeButton.class).withText("Describe the page").click();
        assertThat(live.find(UnifiedContainer.class).withClassName("g-answer")).hasTextContaining("button “Pay”");
        live.find(UnifiedNativeInput.class).withAccessibleName("A lookup to try on the live page")
                .setValue("page.find(UnifiedButton.class).withText(\"Pay\")");
        live.find(UnifiedNativeButton.class).withText("Find").click();
        assertThat(live.find(UnifiedContainer.class).withClassName("g-answer")).hasCount(2);

        UnifiedLink open = live.find(UnifiedLink.class).withId("open-console");
        assertThat(open).hasText("Open the full console");
        assertThat(open).hasProperty("target", "_blank");
        assertThat(open).hasProperty("rel", "noopener noreferrer");
        assertThat(open).hasHref("/replay/console");
        // the Replay's own page, in the tab the click opens: the server sends it on to the Replay's endpoint, at the
        // Replay's own port, not the Review Server's, with its token
        UnifiedPage consolePage = page.windowOpenedBy(open::click);
        assertThat(consolePage).hasUrlMatching(
                "http://127\\.0\\.0\\.1:(?!" + review.port() + "/)[0-9]+/\\?token=[0-9a-f]+");

        // its Conversation has what the panel sent, as the person's own lines from the report
        consolePage.find(UnifiedTabs.class).selectTab("Conversation 2");
        UnifiedContainer history = consolePage.find(UnifiedContainer.class).withId("history");
        assertThat(history.find(UnifiedDetails.class).withClassName("h-report")).hasCount(2);
        assertThat(consolePage.find(UnifiedContainer.class).withId("history-count")).hasText("2");
        // newest first; the stand-in page finds nothing
        assertEquals(List.of("✗ You, from the report find page.find(UnifiedButton.class).withText(\"Pay\")",
                "✓ You, from the report describe"), history.find(UnifiedDetails.class).withClassName("h-report").all()
                        .stream().map(UnifiedDetails::getSummaryText).toList());

        // and what the panel sends while the console page is open shows there too
        live.find(UnifiedNativeButton.class).withText("Describe the page").click();
        assertThat(history.find(UnifiedDetails.class).withClassName("h-report")).hasCount(3);

        live.find(UnifiedNativeButton.class).withText("End Replay").click();
        assertThat(live.withTimeout(Report.JOB)).doesNotExist();
        assertThat(page.find(UnifiedParagraph.class).withTextContaining("The Replay ended")).exists();
        // the requests of both tabs, of one browser: the console page asks the Replay's own port, on loopback, whose
        // number the test doesn't know (it isn't the Review Server's, as the URL check above says); nothing leaves the
        // machine
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:", "http://127.0.0.1:");
        assertThat(consolePage).hasNoErrors();
    }
}
