package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.console.Find;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The Unified Console's {@code find}: the Java lookup the Findable View prints, run on a fake page as it is now
 * (ADR 0026). Here, beside the Findable View's own tests, for the fake page.
 */
class ConsoleFindTest {

    private final FakePage fake = new FakePage();

    private String find(String lookup) {
        return Find.answer(fake.page, lookup);
    }

    @Test
    void aLookupTheViewPrintsFindsItsComponentWithItsLine() {
        fake.add("vaadin-text-field", "label", "Email").add("vaadin-button", "text", "Save");

        assertEquals("{\"matches\": 1, \"found\": [\"text field “Email”  "
                + "page.find(UnifiedTextField.class).withLabel(\\\"Email\\\")\"]}",
                find("page.find(UnifiedTextField.class).withLabel(\"Email\")"));
    }

    @Test
    void aLookupByATextPatternRunsWithItsJavaString() {
        fake.add("vaadin-button", "text", "Recheck 2, 10:42").add("vaadin-button", "text", "Save");

        assertTrue(find("page.find(UnifiedButton.class).withTextMatching(\"Recheck \\\\d+, .+\")")
                .startsWith("{\"matches\": 1,"), "one match");
    }

    @Test
    void aLookupByATextPatternIsWrittenAsJavaInTheStepsCode() {
        fake.add("vaadin-button", "text", "Recheck 2, 10:42");

        com.vaadin.testing.unified.component.UnifiedButton recheck = fake.page
                .find(com.vaadin.testing.unified.component.UnifiedButton.class).withTextMatching("Recheck \\d+, .+");

        assertEquals("page.find(UnifiedButton.class).withTextMatching(\"Recheck \\\\d+, .+\")",
                com.vaadin.testing.unified.internal.StepCode.lookup(
                        com.vaadin.testing.unified.internal.Wrappers.lazyElementOf(recheck)));
    }

    @Test
    void aConfirmDialogFoundByAPatternIsWrittenAsJavaAndRunsAgain() {
        // issue #1166: the dialog's own filter, a where(..), reads as itself with the pattern as a Java string
        fake.add("vaadin-confirm-dialog", "message", "Delete 3 orders?", "opened", "true", "buttons", "CONFIRM=Delete");

        com.vaadin.testing.unified.component.UnifiedConfirmDialog dialog = fake.page
                .find(com.vaadin.testing.unified.component.UnifiedConfirmDialog.class)
                .withTextMatching(java.util.regex.Pattern.compile("delete \\d+ \"orders\"\\?|.+",
                        java.util.regex.Pattern.CASE_INSENSITIVE));
        String code = com.vaadin.testing.unified.internal.StepCode.lookup(
                com.vaadin.testing.unified.internal.Wrappers.lazyElementOf(dialog));

        assertEquals("page.find(UnifiedConfirmDialog.class).withTextMatching(\"(?i)delete \\\\d+ \\\"orders\\\"\\\\?|.+\")",
                code);
        assertTrue(find(code).startsWith("{\"matches\": 1,"), find(code));
    }

    @Test
    void aMissAnswersDidYouMeanWithLookupsInTheSameForm() {
        fake.add("vaadin-text-field", "label", "Email").add("vaadin-text-field", "label", "Name");

        assertEquals("{\"matches\": 0, \"didYouMean\": [\"page.find(UnifiedTextField.class).withLabel(\\\"Email\\\")\", "
                + "\"page.find(UnifiedTextField.class).withLabel(\\\"Name\\\")\"]}",
                find("page.find(UnifiedTextField.class).withLabel(\"E-mail\")"));
    }

    @Test
    void aNameOfAnotherKindIsSuggestedAsThatKindsLookup() {
        fake.add("vaadin-email-field", "label", "Email");

        assertEquals("{\"matches\": 0, \"didYouMean\": [\"page.find(UnifiedEmailField.class).withLabel(\\\"Email\\\")\"]}",
                find("page.find(UnifiedTextField.class).withLabel(\"Email\")"));
    }

    @Test
    void everyLookupTheViewPrintsParsesAndFindsItsComponent() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person")
                .add("vaadin-text-field", "label", "Name", "value", "Alan")
                .add("vaadin-text-field", "placeholder", "Search")
                .add("vaadin-checkbox", "label", "Active")
                .add("vaadin-button", "text", "Save \"now\"")
                .add("vaadin-button", "testId", "close")
                .add("vaadin-form-layout", "testId", "billing")
                .add("vaadin-button", "text", "Pay", "in", "billing")
                .add("vaadin-button", "text", "Pay")
                .add("vaadin-button", "text", "Pin", "data-pin-date", "2026-11-23")
                .add("vaadin-button", "text", "Pin", "data-pin-date", "2026-11-24")
                .add("span", "text", "Week of 2026-11-16", "role", "button")
                .add("vaadin-grid");
        List<String> lines = fake.page.describe().lines().skip(1).toList();

        List<String> lookups = lines.stream().filter(l -> l.contains("page.")).toList();
        assertTrue(lookups.size() >= 10, String.join("\n", lines));
        for (String line : lookups) {
            String lookup = line.substring(line.indexOf("page."));
            String answer = find(lookup);
            assertTrue(answer.startsWith("{\"matches\": 1, \"found\": ["), lookup + " → " + answer);
        }
    }

    @Test
    void aLookupInAContainerFindsWhatTheContainerHolds() {
        fake.add("vaadin-form-layout", "testId", "billing")
                .add("vaadin-button", "text", "Pay", "in", "billing").add("vaadin-button", "text", "Pay");

        String answer = find("page.find(UnifiedContainer.class).withTestId(\"billing\").find(UnifiedButton.class)"
                + ".withText(\"Pay\")");

        assertTrue(answer.startsWith("{\"matches\": 1, \"found\": [\"button “Pay”"), answer);
    }

    @Test
    void severalMatchesAreEachListed() {
        fake.add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Save");

        assertEquals("{\"matches\": 2, \"found\": [\"button “Save”  not unique: 2 alike\", "
                + "\"button “Save”  not unique: 2 alike\"]}", find("page.find(UnifiedButton.class).withText(\"Save\")"));
    }

    @Test
    void aScopeThatFindsNoneIsTheMissWithTheRestOfTheLookupAfterItsSuggestion() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person").add("vaadin-button", "text", "Save");

        assertEquals("{\"matches\": 0, \"scope\": \"page.find(UnifiedDialog.class).withHeaderTitle(\\\"Edit persn\\\") "
                + "finds none\", \"didYouMean\": [\"page.find(UnifiedDialog.class).withHeaderTitle(\\\"Edit person\\\")"
                + ".find(UnifiedButton.class).withText(\\\"Save\\\")\"]}",
                find("page.find(UnifiedDialog.class).withHeaderTitle(\"Edit persn\").find(UnifiedButton.class)"
                        + ".withText(\"Save\")"));
    }

    @Test
    void aLookupWithoutPageOrWithSpacesAndASemicolonIsRead() {
        fake.add("vaadin-button", "text", "Save");

        assertTrue(find("find(UnifiedButton.class).withText(\"Save\")").startsWith("{\"matches\": 1"));
        assertTrue(find(" page\n    .find( UnifiedButton.class )\n    .withText( \"Save\" ) ;").startsWith("{\"matches\": 1"));
    }

    @Test
    void aFilterWithAnArgumentOfAnotherKindIsCalledWithIt() {
        fake.add("vaadin-button", "text", "Save", "tabindex", "3", "hidden", "true");

        assertTrue(find("page.find(UnifiedButton.class).withProperty(\"tabindex\", 3)").startsWith("{\"matches\": 1"));
        assertTrue(find("page.find(UnifiedButton.class).withClassNames(\"a\", \"b\")").startsWith("{\"matches\": 0"));
    }

    @Test
    void aLookupThatCantBeReadSaysWhichPart() {
        assertEquals("{\"error\": \"the lookup can't be read at character 45, “Email)”: “Email” in the arguments "
                + "of withLabel is Java the console can't run: give strings in quotes, numbers, true, false or X.class\"}",
                find("page.find(UnifiedTextField.class).withLabel(Email)"));
        assertEquals("{\"error\": \"the lookup can't be read at character 45, “\\\"Email)”: the string is not closed: "
                + "expected a closing \\\"\"}", find("page.find(UnifiedTextField.class).withLabel(\"Email)"));
        assertEquals("{\"error\": \"the lookup can't be read at character 1, “dialog.find(UnifiedButton.class)”: only "
                + "lookups on page can be run here; “dialog” is a variable of the test\"}",
                find("dialog.find(UnifiedButton.class)"));
    }

    @Test
    void anUnknownWrapperTypeOrFilterIsNamedWithTheClosest() {
        assertEquals("{\"error\": \"no Wrapper type UnifiedTextFeld (did you mean UnifiedTextField?); find(..) takes "
                + "a Wrapper of the Unified API or one the test has used\"}",
                find("page.find(UnifiedTextFeld.class).withLabel(\"Email\")"));
        String answer = find("page.find(UnifiedTextField.class).withLable(\"Email\")");
        assertTrue(answer.startsWith("{\"error\": \"UnifiedTextField has no filter withLable (did you mean withLabel?); "
                + "its filters: "), answer);
    }

    @Test
    void anActionIsNotRun() {
        fake.add("vaadin-button", "text", "Save");

        assertEquals("{\"error\": \"click(..) is no filter of UnifiedButton: find runs lookups only, no actions or "
                + "reads\"}", find("page.find(UnifiedButton.class).withText(\"Save\").click()"));
        assertEquals(List.of(), fake.actions);
    }

    @Test
    void findIsNoUserStepAndDoesNotWait() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person");
        long start = System.nanoTime();

        find("page.find(UnifiedDialog.class).withHeaderTitle(\"Edit\").find(UnifiedButton.class).withText(\"Save\")");

        // the fake page's timeout is 200 ms: a lookup that waited would take that long
        assertTrue(System.nanoTime() - start < 150_000_000L, "waited");
        assertEquals("(no User Steps)", fake.lines().strip());
    }

    @Test
    void aTemplateTheTestUsedIsEnteredByItsSimpleName() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT,
                new com.vaadin.testing.unified.ViewportSize("phone", 375, 667));
        browser.add("order-details", "testId", "details")
                .add("vaadin-button", "text", "Save", "id", "save", "in", "details");
        browser.page.findTemplate(FindableViewTest.OrderDetails.class); // the test has used it

        assertEquals("{\"matches\": 1, \"found\": [\"button “Save”  "
                + "page.findTemplate(OrderDetails.class).find(UnifiedButton.class).withId(\\\"save\\\")\"]}",
                Find.answer(browser.page, "page.findTemplate(OrderDetails.class).find(UnifiedButton.class).withId(\"save\")"));
    }
}
