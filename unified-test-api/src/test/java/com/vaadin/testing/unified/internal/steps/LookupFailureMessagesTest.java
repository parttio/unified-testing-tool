package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The failures of lookups, actions and assertions, with Near Misses, on a fake page. */
class LookupFailureMessagesTest {

    private final FakePage fake = new FakePage();
    private final UnifiedPage page = fake.page;

    @Test
    void aRenamedLabelListsNearMissesAndSuggestsTheClosest() {
        fake.add("vaadin-text-field", "label", "Name").add("vaadin-text-field", "label", "E-mail")
                .add("vaadin-combo-box", "label", "Role");
        fake.steps.describeTest("Editing a person updates the grid", "target/evidence/EditPersonTest/edits/");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class, () -> page.step("Edit Alan Turing",
                () -> page.find(UnifiedTextField.class).withLabel("Email").setValue("alan@bletchley.uk")));

        String[] lines = e.getMessage().split("\n");
        assertEquals(List.of(
                "Editing a person updates the grid",
                "  Failed at     User Step 1 of 1: fill text field “Email” with “alan@bletchley.uk”",
                "  In step       Edit Alan Turing",
                "  Expected      exactly one text field labelled “Email”",
                "  Found         none",
                "  Nearby        text field “E-mail”, text field “Name”",
                "  Did you mean  find(UnifiedTextField.class).withLabel(\"E-mail\")",
                "  Waited        200 ms (vaadin.testing.timeout)",
                "  Tool          browserless"), List.of(lines).subList(0, 9));
        assertTrue(lines[9].matches("  Code          LookupFailureMessagesTest\\.java:\\d+ \\(aRenamed\\w+\\)"
                + " ← LookupFailureMessagesTest\\.java:\\d+ \\(aRenamed\\w+\\)"), lines[9]);
        assertEquals("  Evidence      target/evidence/EditPersonTest/edits/", lines[10]);
        assertEquals(11, lines.length, e.getMessage());
    }

    @Test
    void suggestsAnotherKindWithTheExactName() {
        fake.add("vaadin-text-field", "label", "Name").add("vaadin-combo-box", "label", "Role");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedTextField.class).withLabel("Role").setValue("Admin"));

        assertEquals(List.of("text field “Name”", "combo box “Role”"), e.getNearMisses());
        assertEquals(Optional.of("find(UnifiedComboBox.class).withLabel(\"Role\")"), e.getSuggestion());
    }

    @Test
    void aLookupByTextSuggestsTheAccessibleNameThatMatchesExactly() {
        fake.add("vaadin-button", "text", "Save").add("vaadin-button", "label", "Delete account");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withText("Delete account").click());

        assertTrue(e.getNearMisses().contains("button “Delete account”"), e.getMessage());
        assertEquals(Optional.of("find(UnifiedButton.class).withAccessibleName(\"Delete account\")"),
                e.getSuggestion());
    }

    @Test
    void aTextPatternThatMatchesNoneListsTheTextsWithoutASuggestion() {
        // issue #1149
        fake.add("vaadin-button", "text", "Recheck 2, 10:42").add("vaadin-button", "text", "Recheck 2, 10:4");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withTextMatching("Recheck \\d+, \\d:\\d\\d").click());

        assertEquals("exactly one button with text matching “Recheck \\d+, \\d:\\d\\d”", e.getExpected());
        assertEquals("none", e.getFound());
        assertTrue(e.getNearMisses().contains("button “Recheck 2, 10:42”"), e.getMessage());
        assertEquals(Optional.empty(), e.getSuggestion(), "a near text is no pattern to swap in");
    }

    @Test
    void severalMatchesOfATextPatternListTheirTexts() {
        fake.add("vaadin-button", "text", "Recheck 1").add("vaadin-button", "text", "Recheck 2");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withTextMatching("Recheck \\d").click());

        assertEquals("exactly one button with text matching “Recheck \\d”", e.getExpected());
        assertEquals("2: button “Recheck 1”, button “Recheck 2”", e.getFound());
    }

    @Test
    void severalMatchesAreListedWithoutASuggestion() {
        fake.add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Save");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withText("Save").click());

        assertEquals("exactly one button with text “Save”", e.getExpected());
        assertEquals("2: button “Save”, button “Save”", e.getFound());
        assertEquals(List.of(), e.getNearMisses());
        assertEquals(Optional.empty(), e.getSuggestion());
    }

    @Test
    void severalMatchesMarkTheHiddenOnes() {
        fake.add("vaadin-button", "text", "Cancel").add("vaadin-button", "text", "Cancel", "visible", "false")
                .add("vaadin-button", "text", "Cancel", "visible", "false");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withText("Cancel").click());

        assertEquals("3: button “Cancel”, button “Cancel” (hidden), button “Cancel” (hidden)", e.getFound());
        assertTrue(e.getMessage().contains(
                "\n  Found         3: button “Cancel”, button “Cancel” (hidden), button “Cancel” (hidden)\n"),
                e.getMessage());
        assertEquals(Optional.empty(), e.getSuggestion());
    }

    @Test
    void theHiddenMarkGoesAfterTheContainer() {
        fake.add("vaadin-button", "text", "Cancel", "in", "form")
                .add("vaadin-button", "text", "Cancel", "in", "confirm", "visible", "false");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withText("Cancel").click());

        assertEquals("2: button “Cancel” in container (test id “form”), button “Cancel” in container"
                + " (test id “confirm”) (hidden)", e.getFound());
    }

    @Test
    void aFailingVisibilityReadLeavesTheMatchUnmarked() {
        fake.add("vaadin-button", "text", "Save", "visible", "throws")
                .add("vaadin-button", "text", "Save", "visible", "false");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withText("Save").click());

        assertEquals("exactly one button with text “Save”", e.getExpected());
        assertEquals("2: button “Save”, button “Save” (hidden)", e.getFound());
    }

    @Test
    void aDisabledButtonIsFoundButNotUsable() {
        fake.add("vaadin-button", "text", "Save", "enabled", "false");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> page.find(UnifiedButton.class).withText("Save").click());

        assertEquals("a visible and enabled button with text “Save”", e.getExpected());
        assertEquals("1, but disabled", e.getFound());
    }

    @Test
    void anAssertionTimeoutListsTheValuesSeenWhileWaiting() {
        fake.add("vaadin-notification", "text", "Saving…");
        new Thread(() -> {
            try {
                Thread.sleep(80);
            } catch (InterruptedException ignored) {
                return;
            }
            fake.components.get(0).put("text", "Saved Alan Turing");
        }).start();

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing"));

        assertEquals("notification to have text “Saved Alan M. Turing”", e.getExpected());
        assertEquals("“Saving…”, then “Saved Alan Turing”", e.getFound());
        assertEquals("see notification “Saved Alan M. Turing”", e.getFailedStep().orElseThrow());
    }
}
