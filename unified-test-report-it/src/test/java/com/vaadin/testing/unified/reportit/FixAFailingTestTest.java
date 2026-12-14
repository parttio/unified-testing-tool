package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.productvideo.ProductVideo;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Unified Report's first flow (ADR 0043, #1118): a developer follows the run's first To-do through its four
 * stages, rechecks it, changes the code and rechecks it again, on a Review Server serving a canned run.
 * <p>
 * It is also the report's Product Video "Fix a failing test" (#1110, ADR 0042), in the docs and recorded on each
 * release: the narration and callouts are drawn only when it is recorded.
 *
 * <pre>
 * mvn test -pl unified-test-report-it -Dtest=FixAFailingTestTest -Dvaadin.testing.video=on
 * </pre>
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@BaseUrl(provider = CannedReview.class)
class FixAFailingTestTest {

    /** A recheck runs a build, the stand-in's included: longer than an action's default wait. */
    private static final Duration RECHECK = Duration.ofSeconds(20);

    @Test
    @DisplayName("A developer follows the first To-do, fixes the test and rechecks it")
    void followsTheFirstToDoAndFixesTheTest(UnifiedPage page) {
        CannedReview review = CannedReview.get();
        ProductVideo video = ProductVideo.of(page).saveAs(Path.of("target/product-videos/fix-a-failing-test.webm"));
        video.title("Fix a failing test", "From the Unified Report's first To-do to a passing recheck");
        page.navigate("/?token=" + page.secret(review.token()));

        assertThat(page.find(UnifiedParagraph.class).withId("headline")).hasText("1 test fails. 1 thing to do.");
        assertThat(page.find(UnifiedLink.class).withText("To do 1 left")).exists();
        video.narrate("The Unified Report opens on what to do. Here, one test fails.");
        UnifiedLink start = page.find(UnifiedLink.class).withAccessibleName("Start to-do 1: Fix a failing test");
        ProductVideoClips.click(video, start, start::click, "The first To-do",
                "Each failure is a To-do. Start the first one.");

        video.narrate("Understand: the User Step that failed, and what the test expected to find.");
        next(video, page, "Next: See it →", "Next, see it happen.");
        // the failing step is at the bottom of See it: the caption goes to the top while it is shown
        video.captionsAt(ProductVideo.CaptionPlace.TOP);
        video.narrate("See it: the test's User Steps, up to the one that failed.");
        next(video, page, "Next: Fix →", "Next, fix it.");
        video.captionsAt(ProductVideo.CaptionPlace.BOTTOM);
        video.narrate("Fix: where to change the code, or the test.");
        next(video, page, "Next: Recheck →", "Then recheck it.");

        // a recheck with nothing changed: it still fails
        UnifiedNativeButton recheck = page.find(UnifiedNativeButton.class).withText("Recheck now");
        ProductVideoClips.click(video, recheck, recheck::click, "Runs this test again",
                "Recheck now runs the test again, from the Review Server.");
        assertThat(page.find(UnifiedParagraph.class).withTextContaining("Still fails").withTimeout(RECHECK)).exists();
        video.narrate("Nothing has changed yet, so it still fails.");

        // the person's change, then a recheck: fixed, and the To-do is done
        review.fixCheckoutTest();
        video.narrate("Change the code in your IDE, then recheck.");
        ProductVideoClips.click(video, recheck, recheck::click, "", "");
        assertThat(page.find(UnifiedParagraph.class).withId("fixed-note").withTimeout(RECHECK))
                .hasTextContaining("Fixed and rechecked");
        assertThat(page.find(UnifiedLink.class).withText("To do 0 left")).exists();
        video.narrate("It passes. The To-do is done, and nothing is left to do.");
        video.endNarration();
        video.outro("Fix a failing test", "Understand, see it, fix, recheck");
    }

    /** The open To-do's button to its next stage, clicked as the viewer is told where it goes. */
    private static void next(ProductVideo video, UnifiedPage page, String button, String line) {
        UnifiedNativeButton next = page.find(UnifiedNativeButton.class).withText(button);
        ProductVideoClips.click(video, next, next::click, "", line);
    }
}
