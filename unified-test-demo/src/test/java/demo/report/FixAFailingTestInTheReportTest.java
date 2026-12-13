package demo.report;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;

import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * PROTOTYPE (#1112): the Unified Report's "fix a failing test" flow, written as a Unified UI Test against a Review
 * Server on a canned run. Throwaway code: what it needed is the finding.
 *
 * <pre>
 * mvn test -pl unified-test-demo -Dvaadin.testing.tool=playwright -Dtest='FixAFailingTestInTheReportTest'
 * </pre>
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@BaseUrl(provider = ReviewHarness.class)
class FixAFailingTestInTheReportTest {

    @Test
    @DisplayName("A developer follows the first To-do, fixes the test and rechecks it")
    void fixesTheFailingTestAndRechecksIt(UnifiedPage page) {
        ReviewHarness review = ReviewHarness.get();
        page.navigate("/?token=" + review.token());

        assertThat(page.find(UnifiedParagraph.class).withId("headline")).hasTextContaining("1 test fails");
        page.find(UnifiedLink.class).withTextContaining("Start").click();

        // the card's stages: Understand, See it, Fix, Recheck
        page.find(NativeButton.class).withText("Next: See it →").click();
        page.find(NativeButton.class).withText("Next: Fix →").click();
        page.find(NativeButton.class).withText("Next: Recheck →").click();

        page.find(NativeButton.class).withText("Recheck now").click();
        assertThat(page.find(UnifiedParagraph.class).withTextContaining("Still fails").withTimeout(Duration.ofSeconds(20)))
                .isVisible();

        review.fixCheckoutTest();
        page.find(NativeButton.class).withText("Recheck now").click();
        assertThat(page.find(UnifiedParagraph.class).withId("fixed-note").withTimeout(Duration.ofSeconds(20)))
                .hasTextContaining("Fixed and rechecked");
    }
}
