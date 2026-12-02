package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedAssertionError.ChangedBy;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * {@code Changed by} in a failure (ADR 0027, #832): the View Diff of the last action that passed before it, from
 * the view before that action to the view the failure takes for {@code failure.view.txt}.
 */
class ChangedByTest {

    private final FakePage fake = new FakePage()
            .add("vaadin-button", "text", "Save", "node", "1:9")
            .add("vaadin-text-field", "label", "Name", "node", "1:7");
    private final UnifiedPage page = fake.page;

    private void on() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    /** View Diffs on, and the page opened: the test's first action, which has no line of its own. */
    private void opened() {
        on();
        page.navigate("people");
    }

    private Map<String, String> save() {
        return fake.components.get(0);
    }

    /** What the test's end does with the failure: takes its view, then names what the last action changed. */
    private Optional<ChangedBy> failureView(UnifiedAssertionError failure) {
        fake.steps.changedBy(failure, ViewDiff.View.of(fake.page.run()));
        return failure.getChangedBy();
    }

    private static String changedByLine(UnifiedAssertionError failure) {
        return failure.getMessage().lines().filter(l -> l.contains("Changed by")).findFirst().orElseThrow();
    }

    @Test
    void anAssertionFailureNamesWhatTheLastActionChanged() {
        opened();
        fake.onClick = () -> save().put("enabled", "false");
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        page.find(UnifiedButton.class).withText("Save").click();

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isEnabled());

        assertEquals(Optional.of(new ChangedBy(3, "click button “Save”",
                List.of("~ button “Save”: enabled → disabled"))), failureView(failure));
        assertEquals("  Changed by    click button “Save” (User Step 3):", changedByLine(failure));
    }

    @Test
    void aClickThatMissedChangedNothing() {
        opened();
        page.find(UnifiedButton.class).withText("Save").click();

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        assertEquals(Optional.of(new ChangedBy(2, "click button “Save”", List.of())), failureView(failure));
        assertEquals("  Changed by    click button “Save” (User Step 2): nothing", changedByLine(failure));
    }

    @Test
    void aFailedActionNamesTheLastActionThatPassedBeforeIt() {
        opened();
        fake.onClick = () -> save().put("enabled", "false");
        page.find(UnifiedButton.class).withText("Save").click();

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedTextField.class).withLabel("E-mail").setValue("ada@example.com"));

        assertEquals(Optional.of(new ChangedBy(2, "click button “Save”",
                List.of("~ button “Save”: enabled → disabled"))), failureView(failure));
    }

    @Test
    void withoutAnActionBeforeTheFailureThereIsNoLine() {
        on();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        assertEquals(Optional.empty(), failureView(failure));
    }

    @Test
    void theTestsFirstActionHasNoLine() {
        on();
        page.navigate("people");

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        // the view before it is of what the Testing Tool showed before the test opened its page: Browserless a
        // root view, a browser a blank page
        assertEquals(Optional.empty(), failureView(failure));
    }

    @Test
    void aLaterNavigationHasItsLine() {
        on();
        page.navigate("people");
        page.find(UnifiedButton.class).withText("Save").click();
        page.navigate("profile");
        fake.path = "profile";

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        assertEquals(Optional.of(new ChangedBy(3, "open “profile”",
                List.of("~ path “/people” → “/profile” (2 components)"))),
                failureView(failure));
    }

    @Test
    void withViewDiffsOffThereIsNoLine() {
        page.find(UnifiedButton.class).withText("Save").click();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        assertEquals(Optional.empty(), failureView(failure));
    }
}
