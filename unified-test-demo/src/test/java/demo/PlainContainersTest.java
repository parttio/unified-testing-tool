package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * An action whose only effect is text appearing or showing in a plain container a User Step named, which the Findable
 * View doesn't list, is a View Change (#1162), the same on every Testing Tool: the assertion after it, inside that
 * container, reads it, and is no Misplaced Assertion. The statuses are judged when the test method returns, so this
 * test reads them after it.
 */
@UnifiedSpringBootTest
class PlainContainersTest {

    private StepRecorder steps;

    @Test
    @DisplayName("Text an action adds to, or shows in, a container a step named is a View Change the assertion inside it reads")
    void textAnActionAddsToAContainerAStepNamedIsAViewChange(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        steps = ((UnifiedPageImpl) page).run().steps();
        page.navigate(PlainContainersView.class);
        UnifiedContainer live = page.find(UnifiedContainer.class).withId("live");
        assertThat(live).hasTextContaining("Live: held before step 2");
        live.find(UnifiedButton.class).withText("Run step 2").click();
        assertThat(live.find(UnifiedContainer.class).withClassName("answer")).hasText("Card declined");

        UnifiedContainer card = page.find(UnifiedContainer.class).withId("card");
        assertThat(card).hasTextContaining("Recheck");
        card.find(UnifiedButton.class).withText("Copy the line").click();
        assertThat(card.find(UnifiedContainer.class).withClassName("line")).isVisible();
    }

    @AfterEach
    void eachActionReadsAsAssertedAndNoAssertionIsMisplaced() {
        if (steps == null) {
            return;
        }
        List<String> statuses = new ArrayList<>();
        for (StepRecorder.Entry entry : steps.entries()) {
            StepRecorder.Step step = (StepRecorder.Step) entry;
            if (step.assertionStatus() != null) {
                statuses.add(step.phrase().render() + ": " + step.assertionStatus().text());
                step.viewDiff().changes().forEach(change -> statuses.add("    " + change.text()));
            }
            if (step.misplacedAfter() != null) {
                statuses.add(step.phrase().render() + ": Misplaced assertion after "
                        + step.misplacedAfter().phrase().render());
            }
        }
        assertEquals(List.of(
                "click button “Run step 2” in container (id “live”): Asserted (1/1)",
                "    ~ container (id “live”): text adds “Card declined”",
                "click button “Copy the line” in container (id “card”): Asserted (1/1)",
                "    ~ container (id “card”): text adds “mvn test -Dtest=CheckoutTest”"),
                statuses, String.join("\n", statuses));
    }
}
