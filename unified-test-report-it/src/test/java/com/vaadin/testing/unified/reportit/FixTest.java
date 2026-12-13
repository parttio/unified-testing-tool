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
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedSpan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Fix, the third stage of a To-do (ADR 0041): a served report applies a suggested change only on a click, and asks
 * the developer's AI Agent for a Test Diagnosis when the run has no decision to offer (#1048).
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(LiveReview.class)
@BaseUrl(provider = LiveReview.class)
class FixTest {

    private static final String CHECKOUT_TEST = "src/test/java/demo/CheckoutTest.java";

    @Test
    @DisplayName("The suggested change is applied only on a click")
    void appliesTheSuggestedChangeOnAClick(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        int signUp = Report.toDo(page, "“E-mail”");
        page.navigate("report.html#todo=" + signUp + "&stage=2");
        UnifiedNativeButton apply = page.find(UnifiedNativeButton.class).withText("Apply the suggested change");
        assertThat(apply).doesNotExist();
        page.find(UnifiedNativeButton.class).withText("“Email” is right: change the test").click();
        assertThat(Report.card(page)).hasTextContaining("Nothing is applied until you click");
        apply.click();
        assertThat(Report.result(Report.job(page, "apply"), "Applied to the working tree, not committed")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Ask your AI Agent gives a line to paste, and its answer shows with its decision")
    void asksTheAiAgent(UnifiedPage page, LiveReview.Review review) {
        askInFix(page, review);
        assertThat(page.find(UnifiedContainer.class).withId("diagnosis-line"))
                .hasText("Run the Test Diagnosis in target/unified-review/requests/1.md");
        UnifiedContainer diagnosis = page.find(UnifiedContainer.class).withClassName("g-diagnosis");
        assertThat(diagnosis).hasTextContaining(
                "Waiting for the answer in target/unified-review/diagnoses/CheckoutTest.pays.json");
        page.backendStep("the request names the test's code", () -> assertTrue(review
                .read("target/unified-review/requests/1.md")
                .contains("- The test's code: `src/test/java/demo/CheckoutTest.java`")));

        page.backendStep("the AI Agent writes its answer", () -> review.change(LiveReview.Review.ANSWER,
                LiveReview.Review.DIAGNOSIS));
        UnifiedContainer agent = page.find(UnifiedContainer.class).withClassName("g-agent");
        assertThat(agent.withTimeout(Report.JOB)).exists();
        assertThat(agent.find(UnifiedSpan.class).withClassName("g-agent-tag")).hasText("AI Agent");
        assertThat(agent).hasTextContaining(
                "Test Diagnosis by your AI Agent, from request 1: its reading of the code, not the run’s");
        assertThat(agent).hasTextContaining("The view shows the receipt in a dialog");
        assertThat(agent).hasTextContaining("Should the test wait for the receipt dialog?");
        assertThat(agent).hasTextContaining("The test checks no total.");
        assertThat(agent.find(UnifiedNativeButton.class).withClassName("g-option")).hasCount(2);
        assertThat(page.find(UnifiedContainer.class).withClassName("g-changed")).doesNotExist();
        UnifiedNativeButton applyThis = agent.find(UnifiedNativeButton.class).withText("Apply this change");
        assertThat(applyThis).doesNotExist();

        agent.find(UnifiedNativeButton.class).withTextContaining("No: the view should show it inline").click();
        assertThat(agent).hasTextContaining("No change to apply");
        agent.find(UnifiedNativeButton.class).withTextContaining("Yes: check the receipt in the dialog").click();
        assertThat(agent.find(UnifiedContainer.class).withClassName("g-diff"))
                .hasTextContaining("+class CheckoutTest { /* receipt */ }");
        page.backendStep("the test is not changed yet",
                () -> assertEquals("class CheckoutTest {}\n", review.read(CHECKOUT_TEST)));
        applyThis.click();
        assertThat(Report.result(agent.find(UnifiedContainer.class).withAttribute("data-job", "apply-patch"),
                "Applied to the working tree, not committed")).exists();
        page.backendStep("the test checks the receipt", () -> assertTrue(review.read(CHECKOUT_TEST).contains("receipt")));

        // and the recheck turns it green, after the change the option made
        page.find(UnifiedNativeButton.class).withText("4. Recheck Run it again").click();
        page.find(UnifiedNativeButton.class).withText("Recheck now").click();
        assertThat(Report.fixedNote(page)).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("An answer not in the format is shown as text, with no options")
    void showsAnAnswerNotInTheFormatAsText(UnifiedPage page, LiveReview.Review review) {
        askInFix(page, review);
        page.backendStep("the AI Agent writes an answer in its own words", () -> review.change(
                LiveReview.Review.ANSWER, "The receipt opens in a dialog. Wait for it in the test?\n"));
        UnifiedContainer agent = page.find(UnifiedContainer.class).withClassName("g-agent");
        assertThat(agent.find(UnifiedContainer.class).withAccessibleName("The answer as written").withTimeout(Report.JOB))
                .hasText("The receipt opens in a dialog. Wait for it in the test?");
        assertThat(agent).hasTextContaining("Not in the Test Diagnosis format, so it has no options: not JSON");
        assertThat(agent.find(UnifiedNativeButton.class).withClassName("g-option")).doesNotExist();
        assertThat(page.find(UnifiedNativeButton.class).withText("Apply this change")).doesNotExist();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The files the AI Agent changed are shown with their diff, beside its answer")
    void showsTheFilesTheAiAgentChanged(UnifiedPage page, LiveReview.Review review) {
        askInFix(page, review);
        // told to change nothing, it changed the test
        page.backendStep("the AI Agent changes the test, and writes its answer", () -> {
            review.change(CHECKOUT_TEST, "class CheckoutTest { /* wait */ }\n");
            review.change(LiveReview.Review.ANSWER, LiveReview.Review.DIAGNOSIS);
        });
        UnifiedContainer changed = page.find(UnifiedContainer.class).withClassName("g-changed");
        assertThat(changed.withTimeout(Report.JOB))
                .hasTextContaining("The AI Agent changed 1 file, though the request said to change none");
        assertThat(changed.find(UnifiedListItem.class)).hasTextContaining(CHECKOUT_TEST);
        UnifiedContainer diff = changed.find(UnifiedContainer.class).withClassName("g-diff");
        assertThat(diff).hasTextContaining("-class CheckoutTest {}");
        assertThat(diff).hasTextContaining("+class CheckoutTest { /* wait */ }");
        assertThat(page.find(UnifiedContainer.class).withClassName("g-agent")).isVisible();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    /** Opens Fix of the checkout's To-do, which the run offers no decision for, and asks the AI Agent. */
    private static void askInFix(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        int checkout = Report.toDo(page, "click button “Pay”");
        page.navigate("report.html#todo=" + checkout + "&stage=2");
        page.find(UnifiedNativeButton.class).withText("Ask your AI Agent").click();
        assertThat(page.find(UnifiedContainer.class).withId("diagnosis-line")).exists();
    }
}
