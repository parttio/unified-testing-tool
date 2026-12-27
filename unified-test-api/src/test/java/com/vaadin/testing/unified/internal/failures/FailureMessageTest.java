package com.vaadin.testing.unified.internal.failures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The layout of a Unified failure's message (spec chapter 12, "Failures"). */
class FailureMessageTest {

    @Test
    void listsEveryPartWithFixedLabelsInAFixedOrder() {
        int[] steps = { 5 };
        FailureParts parts = FailureParts.of("exactly one text field labelled “Email” in dialog “Edit person”", "none")
                .nearMisses(List.of("text field “E-mail”", "text field “Name”", "combo box “Email”"))
                .suggestion("find(UnifiedTextField.class).withLabel(\"E-mail\")")
                .waited(Duration.ofSeconds(10), "vaadin.testing.timeout")
                .tool("playwright (chromium)");
        parts.failedStep(5, () -> steps[0], "fill text field “Email” with “alan@bletchley.uk”");
        parts.stepChain(List.of("Edit Alan Turing", "Fill in the form"));
        parts.codePath(List.of("EditPersonTest.java:13 (editsAPersonInTheDialog)", "EditPersonTest.java:24 (editPerson)"));
        parts.scenario("Editing a person in the dialog updates the grid");
        parts.evidenceDir("target/surefire-reports/unified-evidence/EditPersonTest/editsAPersonInTheDialog/");
        UnifiedAssertionError error = new UnifiedAssertionError(parts, null);

        steps[0] = 10; // the test went on (assertThrows) or ended: the total is read when the message is
        assertEquals("""
                Editing a person in the dialog updates the grid
                  Failed at     User Step 5 of 10: fill text field “Email” with “alan@bletchley.uk”
                  In step       Edit Alan Turing › Fill in the form
                  Expected      exactly one text field labelled “Email” in dialog “Edit person”
                  Found         none
                  Nearby        text field “E-mail”, text field “Name”, combo box “Email”
                  Did you mean  find(UnifiedTextField.class).withLabel("E-mail")
                  Waited        10 s (vaadin.testing.timeout)
                  Tool          playwright (chromium)
                  Code          EditPersonTest.java:13 (editsAPersonInTheDialog) ← EditPersonTest.java:24 (editPerson)
                  Evidence      target/surefire-reports/unified-evidence/EditPersonTest/editsAPersonInTheDialog/""",
                error.getMessage());
        assertEquals("Expected exactly one text field labelled “Email” in dialog “Edit person”, found none",
                error.getSummary());
        assertEquals(Optional.of(5), error.getFailedStepNumber());
        assertEquals(Optional.of(10), error.getStepCount());
        assertEquals(List.of("Edit Alan Turing", "Fill in the form"), error.getStepChain());
        assertEquals(Optional.of("find(UnifiedTextField.class).withLabel(\"E-mail\")"), error.getSuggestion());
        assertEquals(Optional.of(Duration.ofSeconds(10)), error.getWaited());
        assertEquals("playwright (chromium)", error.getTool());
    }

    @Test
    void leavesOutLinesWithNothingToSayAndStartsWithTheSummaryWithoutAScenario() {
        FailureParts parts = FailureParts.of("button “Save” to be enabled", "false")
                .waited(Duration.ofMillis(1500), "withTimeout").tool("browserless");

        assertEquals("""
                Expected button “Save” to be enabled, found false
                  Expected      button “Save” to be enabled
                  Found         false
                  Waited        1.5 s (withTimeout)
                  Tool          browserless""", new UnifiedAssertionError(parts, null).getMessage());
    }

    @Test
    void namesTheJavaScriptCallsTheApplicationWaitsFor() {
        String secret = "s3cr3t-that-the-limit-cuts";
        FailureParts parts = FailureParts.of("one span", "none").waitingJavaScript(List.of("return  a;\n", "return b;",
                "return b;", "x".repeat(90) + secret, "return d;"));
        parts.mask(text -> text.replace(secret, "••••"));

        assertEquals("""
                Expected one span, found none
                  Expected      one span
                  Found         none
                  Waiting       for the browser's answer to “return a;”, “return b;”, “%s••••” and 1 more. \
                Browserless runs no JavaScript: answer it with a JavaScriptHandler in @BrowserlessTestConfig"""
                .formatted("x".repeat(90)), new UnifiedAssertionError(parts, null).getMessage());
    }

    @Test
    void masksSecretValuesInEveryPart() {
        FailureParts parts = FailureParts.of("password field to have value “hunter2”", "“hunter”");
        parts.mask(text -> text.replace("hunter2", "••••"));

        assertEquals("Expected password field to have value “••••”, found “hunter”",
                new UnifiedAssertionError(parts, null).getSummary());
    }

    private static ViewDiff.ViewChange change(String text) {
        return new ViewDiff.ViewChange(ViewDiff.Change.APPEARED, null, "notification", null, List.of(), 0, text);
    }

    private static FailureParts changedBy(String... lines) {
        FailureParts parts = FailureParts.of("notification “Saved Alan M. Turing”", "no notification")
                .nearMisses(List.of("notification “Invalid email”"));
        parts.changedBy(new FailureParts.ChangedBy(3, "2.1", "click button “Save”",
                new ViewDiff(java.util.Arrays.stream(lines).map(FailureMessageTest::change).toList())));
        return parts;
    }

    @Test
    void changedByListsTheLastActionsViewChangesRightAfterFound() {
        UnifiedAssertionError error = new UnifiedAssertionError(changedBy("+ notification “Invalid email”",
                "~ text field “Email”: valid → invalid (“Enter a valid email”)"), null);

        assertEquals("""
                Expected notification “Saved Alan M. Turing”, found no notification
                  Expected      notification “Saved Alan M. Turing”
                  Found         no notification
                  Changed by    click button “Save” (User Step 3):
                                  + notification “Invalid email”
                                  ~ text field “Email”: valid → invalid (“Enter a valid email”)
                  Nearby        notification “Invalid email”""", error.getMessage());
        assertEquals(Optional.of(new UnifiedAssertionError.ChangedBy(3, "click button “Save”",
                List.of("+ notification “Invalid email”",
                        "~ text field “Email”: valid → invalid (“Enter a valid email”)"))),
                error.getChangedBy());
    }

    @Test
    void changedBySaysNothingOnOneLineWhenTheLastActionChangedNothing() {
        UnifiedAssertionError error = new UnifiedAssertionError(changedBy(), null);

        assertEquals("  Changed by    click button “Save” (User Step 3): nothing",
                error.getMessage().lines().filter(l -> l.contains("Changed by")).findFirst().orElseThrow());
        assertEquals(List.of(), error.getChangedBy().orElseThrow().viewChanges());
    }

    /** The {@code Changed by} line after an action whose only change is the one it states itself. */
    private static String onlyStated(String step) {
        FailureParts parts = FailureParts.of("notification “Saved”", "no notification");
        parts.changedBy(new FailureParts.ChangedBy(3, "3", step,
                new ViewDiff(List.of(), List.of(change("~ the component the action states")))));
        UnifiedAssertionError error = new UnifiedAssertionError(parts, null);
        assertTrue(error.getChangedBy().orElseThrow().onlyStated());
        assertEquals(List.of(), error.getChangedBy().orElseThrow().viewChanges());
        return error.getMessage().lines().filter(l -> l.contains("Changed by")).findFirst().orElseThrow()
                .substring("  Changed by    ".length());
    }

    @Test
    void changedBySaysOnlyWhatTheActionStatesInTheWordsOfItsVerb() {
        assertEquals("fill text field “Name” with “Ada” (User Step 3): only what it typed",
                onlyStated("fill text field “Name” with “Ada”"));
        assertEquals("clear text field “Name” (User Step 3): only what it cleared",
                onlyStated("clear text field “Name”"));
        assertEquals("choose “Paris” in combo box “City” (User Step 3): only what it chose",
                onlyStated("choose “Paris” in combo box “City”"));
        assertEquals("select “Ada”, “Alan” in multi-select combo box “People” (User Step 3): only what it selected",
                onlyStated("select “Ada”, “Alan” in multi-select combo box “People”"));
        assertEquals("check checkbox “Subscribe” (User Step 3): only what it checked",
                onlyStated("check checkbox “Subscribe”"));
        assertEquals("uncheck checkbox “Subscribe” (User Step 3): only what it unchecked",
                onlyStated("uncheck checkbox “Subscribe”"));
        assertEquals("select tab “Details” in tab sheet (User Step 3): only the tab it selected",
                onlyStated("select tab “Details” in tab sheet"));
        assertEquals("expand details “Shipping” (User Step 3): only what it expanded",
                onlyStated("expand details “Shipping”"));
        assertEquals("collapse details “Shipping” (User Step 3): only what it collapsed",
                onlyStated("collapse details “Shipping”"));
        assertEquals("open dialog “Edit person” (User Step 3): only what it opened",
                onlyStated("open dialog “Edit person”"));
        assertEquals("close dialog “Edit person” (User Step 3): only what it closed",
                onlyStated("close dialog “Edit person”"));
        assertEquals("toggle row “Ada” (User Step 3): only what it states",
                onlyStated("toggle row “Ada”"));
    }

    @Test
    void changedBySaysNothingOnlyForAnActionThatChangedNothingAtAll() {
        FailureParts parts = FailureParts.of("notification “Saved”", "no notification");
        parts.changedBy(new FailureParts.ChangedBy(3, "3", "fill text field “Name” with “Ada”", new ViewDiff(List.of())));
        UnifiedAssertionError error = new UnifiedAssertionError(parts, null);

        assertTrue(error.getMessage().contains("Changed by    fill text field “Name” with “Ada” (User Step 3): nothing"));
        assertEquals(false, error.getChangedBy().orElseThrow().onlyStated());
    }

    @Test
    void changedByListsTheViewChangesOfAnActionThatAlsoChangedWhatItStates() {
        FailureParts parts = FailureParts.of("notification “Saved”", "no notification");
        parts.changedBy(new FailureParts.ChangedBy(3, "3", "fill text field “Email” with “ada”",
                new ViewDiff(List.of(change("+ notification “Invalid email”")), List.of(change("~ text field")))));
        UnifiedAssertionError error = new UnifiedAssertionError(parts, null);

        assertTrue(error.getMessage().contains("Changed by    fill text field “Email” with “ada” (User Step 3):\n"
                + "                  + notification “Invalid email”"), error.getMessage());
        assertEquals(false, error.getChangedBy().orElseThrow().onlyStated());
    }

    @Test
    void changedByShowsFiveLinesAndCountsTheRest() {
        UnifiedAssertionError error = new UnifiedAssertionError(
                changedBy("+ a", "+ b", "+ c", "+ d", "+ e", "+ f", "+ g", "+ h"), null);

        assertEquals("""
                Expected notification “Saved Alan M. Turing”, found no notification
                  Expected      notification “Saved Alan M. Turing”
                  Found         no notification
                  Changed by    click button “Save” (User Step 3):
                                  + a
                                  + b
                                  + c
                                  + d
                                  + e
                                  … 3 more in user-steps.json
                  Nearby        notification “Invalid email”""", error.getMessage());
        assertEquals(8, error.getChangedBy().orElseThrow().viewChanges().size(), "every line in code");
    }

    @Test
    void changedByIsMaskedAndAbsentWithoutALastAction() {
        FailureParts parts = changedBy("~ password field “PIN”: “1234” → “12345”");
        parts.mask(text -> text.replace("12345", "••••"));
        assertEquals(List.of("~ password field “PIN”: “1234” → “••••”"),
                new UnifiedAssertionError(parts, null).getChangedBy().orElseThrow().viewChanges());

        UnifiedAssertionError without = new UnifiedAssertionError(FailureParts.of("x", "y"), null);
        assertEquals(Optional.empty(), without.getChangedBy());
        assertTrue(without.getMessage().lines().noneMatch(l -> l.contains("Changed by")));
    }

    @Test
    void listsTheValuesSeenWhileWaiting() {
        assertEquals("“Saving…”, then “Saved Alan Turing”", FailureMessage.sequence(List.of("“Saving…”",
                "“Saved Alan Turing”")));
        assertEquals("1, then …, then 4, then 5, then 6", FailureMessage.sequence(List.of("1", "2", "3", "4", "5", "6")));
        assertEquals("300 ms", FailureMessage.duration(Duration.ofMillis(300)));
        assertEquals("10 s", FailureMessage.duration(Duration.ofSeconds(10)));
    }
}
