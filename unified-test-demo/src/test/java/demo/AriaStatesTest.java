package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A state the page marks with ARIA, pressed, selected, expanded or current, is in the Findable View, and an action
 * that changes only that state is a View Change (#1135), the same on every Testing Tool; a tooltip is listed.
 */
@UnifiedSpringBootTest
class AriaStatesTest {

    @Test
    @DisplayName("The Findable View says which chapter is pressed, which step is selected and current")
    void theFindableViewSaysTheStatesThePageMarks(UnifiedPage page) {
        page.navigate(AriaStatesView.class);
        // looked up, so the Findable View lists every list item
        assertThat(page.find(UnifiedListItem.class).withText("Step 1")).exists();

        String view = page.describe();
        assertTrue(view.contains("button “Open” (pressed)"), view);
        assertTrue(view.contains("button “Pay”  "), view);
        assertTrue(view.contains("list item “Step 1” (selected; current step)"), view);
        assertTrue(view.contains("list item “Step 2”  ") || view.contains("list item “Step 2” (role option)"), view);
        assertTrue(view.contains("button “Help”  "), view);
        assertTrue(view.lines().noneMatch(l -> l.contains("A View Change")), "no tooltip yet: " + view);

        page.find(UnifiedButton.class).withText("Help").click();
        view = page.describe();
        assertTrue(view.contains("button “Help” (expanded)"), view);
        assertTrue(view.contains("div “A View Change: what an action changed” (role tooltip)"), view);
    }

    @Test
    @DisplayName("An action that only moves a state the page marks is a View Change, and the assertion on it is no Misplaced Assertion")
    void anActionThatOnlyMovesAnAriaStateIsAViewChange(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        page.navigate(AriaStatesView.class);
        assertThat(page.find(UnifiedListItem.class).withText("Step 1")).exists();

        page.find(UnifiedButton.class).withText("Pay").click();
        assertThat(page.find(UnifiedButton.class).withAttribute("aria-pressed", "true")).hasText("Pay");
        page.find(UnifiedButton.class).withText("Next").click();
        assertThat(page.find(UnifiedListItem.class).withAttribute("aria-selected", "true")).hasText("Step 2");
        page.find(UnifiedButton.class).withText("Help").click();
        assertThat(page.find(UnifiedButton.class).withAttribute("aria-expanded", "true")).hasText("Help");
        page.find(UnifiedButton.class).withText("Open").click();

        List<StepRecorder.Step> steps = ((UnifiedPageImpl) page).run().steps().entries().stream()
                .filter(e -> e instanceof StepRecorder.Step).map(e -> (StepRecorder.Step) e).toList();
        assertEquals(List.of("~ button “Open”: pressed → not pressed", "~ button “Pay”: not pressed → pressed"),
                changes(steps, "click button “Pay”"));
        assertEquals(List.of("~ list item “Step 1”: selected → not selected; current step → not current",
                "~ list item “Step 2”: not selected → selected; not current → current step"),
                changes(steps, "click button “Next”"));
        assertEquals(List.of("~ button “Help”: collapsed → expanded",
                "+ div (role tooltip) “A View Change: what an action changed”"),
                changes(steps, "click button “Help”"));
        for (StepRecorder.Step s : steps) {
            assertNull(s.misplacedAfter(), () -> s.phrase().render() + " is Misplaced after "
                    + s.misplacedAfter().phrase().render());
        }
    }

    private static List<String> changes(List<StepRecorder.Step> steps, String action) {
        StepRecorder.Step step = steps.stream().filter(s -> s.phrase().render().equals(action)).findFirst()
                .orElseThrow();
        return step.viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList();
    }
}
