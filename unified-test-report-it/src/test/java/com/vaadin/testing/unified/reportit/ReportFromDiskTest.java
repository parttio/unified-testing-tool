package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedSection;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * The Unified Report opened from disk (ADR 0040): no button runs anything, each shows its line to copy, and the page
 * says how to start the Review Server.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(LiveReview.class)
@BaseUrl(provider = LiveReview.class)
class ReportFromDiskTest {

    @Test
    @DisplayName("From disk, each button shows its line and the page says how to start the server")
    void eachButtonShowsItsLine(UnifiedPage page, LiveReview.Review review) {
        page.navigate(review.reportOnDisk());
        UnifiedContainer serve = page.find(UnifiedContainer.class).withId("serve");
        assertThat(serve).hasTextContaining("mvn unified:review");
        assertThat(serve).hasTextContaining("./gradlew unifiedReview");
        UnifiedSection everything = page.find(UnifiedSection.class).withAccessibleName("Recheck everything");
        everything.find(UnifiedNativeButton.class).withText("Recheck everything").click();
        assertThat(everything.find(UnifiedContainer.class).withClassName("g-line"))
                .hasTextContaining("mvn test -Dvaadin.testing.tool=playwright");
        int n = Report.toDo(page, "click button “Pay”");

        for (int stage = 0; stage < 4; stage++) {
            page.navigate(review.reportOnDisk() + "#todo=" + n + "&stage=" + stage + (stage == 1 ? "&tab=video" : ""));
            UnifiedContainer card = Report.card(page);
            assertThat(card).exists();
            assertThat(page.find(ReportButton.class).runningAJob()).doesNotExist();
            assertThat(serve).isVisible();
            // every button of the card does something: a stage, a tab, an option, or its line shown
            for (ReportButton b : card.find(ReportButton.class).all()) {
                assertTrue(b.doesSomething(), "a dead button: " + b.element().getText());
            }
            List<ReportButton> lines = card.find(ReportButton.class).showingItsLine().all();
            for (int i = 0; i < lines.size(); i++) {
                lines.get(i).click();
                assertThat(card.find(UnifiedContainer.class).withClassName("g-line").visible()).hasCount(i + 1);
            }
        }
        page.navigate(review.reportOnDisk() + "#todo=" + n + "&stage=1&tab=video");
        UnifiedContainer tab = page.find(UnifiedContainer.class).withClassName("g-tab");
        tab.find(ReportButton.class).showingItsLine().click();
        assertThat(tab.find(UnifiedContainer.class).withClassName("g-line")).hasTextContaining("-Dvaadin.testing.video=on");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }
}
