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
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Unified Report's first flow (ADR 0043, #1118): a developer follows the run's first To-do through its four
 * stages, rechecks it, changes the code and rechecks it again, on a Review Server serving a canned run.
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
        page.navigate("/?token=" + page.secret(review.token()));

        assertThat(page.find(UnifiedParagraph.class).withId("headline")).hasText("1 test fails. 1 thing to do.");
        assertThat(page.find(UnifiedLink.class).withText("To do 1 left")).exists();
        page.find(UnifiedLink.class).withAccessibleName("Start to-do 1: Fix a failing test").click();

        page.find(UnifiedNativeButton.class).withText("Next: See it →").click();
        page.find(UnifiedNativeButton.class).withText("Next: Fix →").click();
        page.find(UnifiedNativeButton.class).withText("Next: Recheck →").click();

        // a recheck with nothing changed: it still fails
        UnifiedNativeButton recheck = page.find(UnifiedNativeButton.class).withText("Recheck now");
        recheck.click();
        assertThat(page.find(UnifiedParagraph.class).withTextContaining("Still fails").withTimeout(RECHECK)).exists();

        // the person's change, then a recheck: fixed, and the To-do is done
        review.fixCheckoutTest();
        recheck.click();
        assertThat(page.find(UnifiedParagraph.class).withId("fixed-note").withTimeout(RECHECK))
                .hasTextContaining("Fixed and rechecked");
        assertThat(page.find(UnifiedLink.class).withText("To do 0 left")).exists();
    }
}
