package demo.report;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.productvideo.ProductVideo;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * PROTOTYPE (#1112): the same flow as a Product Video, to check that #1110 can record from it.
 *
 * <pre>
 * mvn test -pl unified-test-demo -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on -Dtest='FixAFailingTestVideoTest'
 * </pre>
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@BaseUrl(provider = ReviewHarness.class)
class FixAFailingTestVideoTest {

    @Test
    @DisplayName("Video: fix a failing test from the Unified Report")
    void fixAFailingTest(UnifiedPage page) {
        ReviewHarness review = ReviewHarness.get();
        ProductVideo video = ProductVideo.of(page).saveAs(Path.of("target/product-videos/fix-a-failing-test.webm"));
        video.title("Fix a failing test", "From the Unified Report");
        page.navigate("/?token=" + review.token());
        video.narrate("The report lists what the run asks of you, in order");

        UnifiedLink start = page.find(UnifiedLink.class).withTextContaining("Start");
        try (var callout = video.annotate(start, "The first To-do")) {
            video.narrate("Start walks you through it in four stages");
        }
        start.click();
        page.find(NativeButton.class).withText("Next: See it →").click();
        page.find(NativeButton.class).withText("Next: Fix →").click();
        video.narrate("Change the code in your IDE, then recheck");
        review.fixCheckoutTest();
        page.find(NativeButton.class).withText("Next: Recheck →").click();

        NativeButton recheck = page.find(NativeButton.class).withText("Recheck now");
        try (var callout = video.annotate(recheck, "Runs this test again")) {
            video.narrate("Recheck runs only this test, on your code as it is now");
        }
        recheck.click();
        assertThat(page.find(UnifiedParagraph.class).withId("fixed-note").withTimeout(Duration.ofSeconds(20)))
                .hasTextContaining("Fixed and rechecked");
        video.narrate("Fixed: the To-do moves to done");
        video.endNarration();
        video.outro("That's it");
    }
}
