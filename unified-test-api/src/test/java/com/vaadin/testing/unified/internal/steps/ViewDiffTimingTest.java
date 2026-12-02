package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * When the views of the View Diffs are taken (ADR 0027): just before each action User Step, after the assertions in
 * between, and when the test method returns; never after a failure, and not at all when they are off.
 */
class ViewDiffTimingTest {

    private final FakePage fake = new FakePage()
            .add("vaadin-button", "text", "Save", "node", "1:9")
            .add("vaadin-text-field", "label", "Name", "node", "1:7");
    private final UnifiedPage page = fake.page;

    private void on() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    /** How many views were taken: each asks the Testing Tool for every Wrapper type at once. */
    private long views() {
        return fake.finds.stream().filter("findEach"::equals).count();
    }

    private StepRecorder.Step step(int n) {
        return (StepRecorder.Step) fake.steps.entries().get(n - 1);
    }

    private static List<String> lines(StepRecorder.Step step) {
        return step.viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList();
    }

    private Map<String, String> save() {
        return fake.components.get(0);
    }

    @Test
    void anActionsViewDiffEndsAtTheViewBeforeTheNextActionAfterTheAssertionsInBetween() {
        on();
        fake.onClick = () -> save().put("enabled", "false");

        page.find(UnifiedButton.class).withText("Save").click();
        assertEquals(1, views());
        assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled();
        assertEquals(1, views(), "an assertion takes no view");
        assertNull(step(1).viewDiff(), "the View Diff waits for the next action");

        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        assertEquals(2, views());

        assertEquals(List.of("~ button “Save”: enabled → disabled"), lines(step(1)));
        assertNull(step(2).viewDiff(), "an assertion has no View Diff");
    }

    @Test
    void theLastActionsViewDiffEndsWhenTheTestMethodReturns() {
        on();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");

        fake.steps.testReturned();

        assertEquals(2, views());
        assertEquals(List.of(), step(1).viewDiff().changes(), "the value the step states is left out");
        assertTrue(step(1).viewDiff().stated(), "but it changed the field: not Changed nothing (#830)");
        fake.steps.testReturned();
        assertEquals(2, views(), "once");
    }

    @Test
    void aClickThatMissesChangesNothing() {
        on();
        page.find(UnifiedButton.class).withText("Save").click();
        fake.steps.testReturned();

        assertTrue(step(1).viewDiff().changedNothing());
    }

    @Test
    void anActionThatOpensAnotherPathHasOnePathLine() {
        on();
        fake.onClick = () -> fake.path = "profile";

        page.find(UnifiedButton.class).withText("Save").click();
        fake.steps.testReturned();

        assertEquals(List.of("~ path “/people” → “/profile” (2 components)"), lines(step(1)));
    }

    @Test
    void aFailedActionHasNoViewDiffAndNoViewIsTakenAfterIt() {
        on();
        page.find(UnifiedButton.class).withText("Save").click();
        fake.clickError = new IllegalStateException("intercepts pointer events");

        assertThrows(RuntimeException.class, () -> page.find(UnifiedButton.class).withText("Save").click());
        fake.steps.testReturned();

        assertEquals(2, views(), "one before each action, none after the failed one");
        assertTrue(step(1).viewDiff().changedNothing());
        assertNull(step(2).viewDiff());
    }

    @Test
    void aTestThatFailsAfterAnActionLeavesThatActionWithoutAViewDiff() {
        on();
        page.find(UnifiedButton.class).withText("Save").click();

        assertThrows(AssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        assertEquals(1, views());
        assertNull(step(1).viewDiff());
        assertEquals(List.of(), fake.steps.viewBeforeLastAction(null).components().stream()
                .filter(c -> c.states().contains("disabled")).toList(), "the view before it waits for the failure");
    }

    @Test
    void offTakesNoViewAtAll() {
        page.find(UnifiedButton.class).withText("Save").click();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        fake.steps.testReturned();

        assertEquals(0, views());
        assertNull(step(1).viewDiff());
        assertNull(step(2).viewDiff());
    }
}
