package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Where focus is, on every Testing Tool, and what is in full screen, in a browser (#1138). */
@UnifiedSpringBootTest
class FocusAndFullScreenTest {

    // --8<-- [start:hasFocus]
    @Test
    @DisplayName("Adding a note takes the user to it, ready to type")
    void addingANoteFocusesIt(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedButton addNote = page.find(UnifiedButton.class).withText("Add a note");

        addNote.focus();
        assertThat(addNote).hasFocus();

        addNote.click();
        assertThat(page.find(UnifiedTextField.class).withLabel("Note")).hasFocus();
    }
    // --8<-- [end:hasFocus]

    @Test
    @DisplayName("Where focus moves is a View Change, so the hasFocus() after it is no Misplaced Assertion")
    void focusMovingIsAViewChange(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        page.navigate(RecipeView.class);
        UnifiedButton addNote = page.find(UnifiedButton.class).withText("Add a note");

        addNote.focus();
        assertThat(addNote).hasFocus();
        addNote.click();
        UnifiedTextField note = page.find(UnifiedTextField.class).withLabel("Note");
        assertThat(note).hasFocus();
        assertThat(note).isVisible();
        // the next action ends the click's View Diff
        addNote.focus();

        List<StepRecorder.Step> steps = ((UnifiedPageImpl) page).run().steps().entries().stream()
                .filter(e -> e instanceof StepRecorder.Step).map(e -> (StepRecorder.Step) e).toList();
        // focus on the button the test focused is what the step says; with the field shown, focus is no line of its
        // own, and the hasFocus() on the field reads its showing (#1170)
        assertEquals(List.of(), changes(steps, "focus button “Add a note”"));
        assertTrue(changes(steps, "click button “Add a note”").stream()
                .allMatch(c -> c.endsWith("“Note”: hidden → visible")), () -> changes(steps, "click button “Add a note”").toString());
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

    // --8<-- [start:isFullScreen]
    @Test
    @RequiresBrowser
    @DisplayName("A double-click puts the method in full screen, for cooking, and another leaves it")
    void cookModeIsFullScreen(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedParagraph method = page.find(UnifiedParagraph.class).withId("method");
        assertThat(method).isNotFullScreen();

        method.doubleClick();
        assertThat(method).isFullScreen();

        method.doubleClick();
        assertThat(method).isNotFullScreen();
    }
    // --8<-- [end:isFullScreen]
}
