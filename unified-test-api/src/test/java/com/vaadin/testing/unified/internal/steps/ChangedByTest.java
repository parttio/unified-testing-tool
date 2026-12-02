package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void aFillWhoseOnlyChangeIsTheValueItTypedChangedOnlyWhatItTyped() {
        opened();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());

        assertEquals(Optional.of(new ChangedBy(2, "fill text field “Name” with “Ada”", List.of(), true)),
                failureView(failure));
        assertEquals("  Changed by    fill text field “Name” with “Ada” (User Step 2): only what it typed",
                changedByLine(failure));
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
    void aSecretDeclaredAfterTheViewBeforeTheActionIsNoChangeAndNeverShows() {
        opened();
        fake.add("vaadin-text-field", "label", "Email", "node", "1:8", "value", "alan@example.com");
        fake.onClick = () -> save().put("enabled", "false");
        page.find(UnifiedButton.class).withText("Save").click();
        // only the failure's view knows the value is a secret
        page.secret("alan@example.com");

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isEnabled());

        assertEquals(Optional.of(new ChangedBy(2, "click button “Save”",
                List.of("~ button “Save”: enabled → disabled"))), failureView(failure));
        assertTrue(failure.getMessage().lines().noneMatch(l -> l.contains("alan@")), failure.getMessage());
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

    // ---------------------------------------------------------------- where it shows

    /** Save disables itself and shows Undo, then an assertion fails: Changed by has the two lines. */
    private UnifiedAssertionError saveThenFail() {
        opened();
        fake.onClick = () -> {
            save().put("enabled", "false");
            fake.add("vaadin-button", "text", "Undo", "node", "1:11");
        };
        page.find(UnifiedButton.class).withText("Save").click();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isEnabled());
        failureView(failure);
        fake.steps.finish();
        return failure;
    }

    private UserStepsReport report(UnifiedAssertionError failure) {
        return new UserStepsReport(ChangedByTest.class.getName(), "savesAPerson", "Saving a person", "browserless",
                "failed", failure, fake.steps);
    }

    private ScenarioResult readBack(UnifiedAssertionError failure) {
        return ScenarioResult.parse(report(failure).json(), "target/unified-evidence/ChangedByTest/savesAPerson/");
    }

    @Test
    void userStepsJsonHasItInTheFailureWithTheViewChangesTheStepsHave() throws Exception {
        UnifiedAssertionError failure = saveThenFail();

        tools.jackson.databind.JsonNode json = new tools.jackson.databind.ObjectMapper().readTree(report(failure).json());

        assertEquals("{\"stepIndex\":\"2\",\"stepNumber\":2,\"step\":\"click button “Save”\",\"viewChanges\":["
                + "{\"change\":\"~\",\"kind\":\"button\",\"name\":\"Save\",\"states\":[{\"state\":\"disabled\","
                + "\"from\":\"enabled\",\"to\":\"disabled\"}],\"text\":\"~ button “Save”: enabled → disabled\"},"
                + "{\"change\":\"+\",\"kind\":\"button\",\"name\":\"Undo\",\"states\":[],"
                + "\"text\":\"+ button “Undo”\"}]}", json.get("failure").get("changedBy").toString());
    }

    @Test
    void userStepsJsonHasNoneWithoutIt() throws Exception {
        on();
        page.find(UnifiedButton.class).withText("Save").click();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());
        failureView(failure);
        fake.steps.finish();

        tools.jackson.databind.JsonNode json = new tools.jackson.databind.ObjectMapper().readTree(report(failure).json());

        assertTrue(json.get("failure").has("expected"));
        assertTrue(!json.get("failure").has("changedBy"), json.toString());
    }

    @Test
    void userStepsTextHasItUnderTheFailure() {
        UnifiedAssertionError failure = saveThenFail();

        String text = report(failure).text();

        assertTrue(text.contains("   ✘ UnifiedAssertionError: Expected button “Save” to be enabled, found false\n"
                + "     Changed by    click button “Save” (User Step 2):\n"
                + "                     ~ button “Save”: enabled → disabled\n"
                + "                     + button “Undo”\n"), text);
    }

    @Test
    void theReportHasItAfterFound() {
        UnifiedAssertionError failure = saveThenFail();

        String html = new RunReport(new RunSummary("Browserless", List.of(readBack(failure)), 0, null),
                s -> List.of()).html();

        assertTrue(html.contains("<dt>Changed by</dt><dd>click button “Save” (User Step 2):<ul class=\"changed-by\">"
                + "<li>~ button “Save”: enabled → disabled</li><li>+ button “Undo”</li></ul></dd>"), html);
        assertTrue(html.indexOf("<dt>Found</dt>") < html.indexOf("<dt>Changed by</dt>"), html);
    }

    @Test
    void theSummaryHasItUnderTheError() {
        UnifiedAssertionError failure = saveThenFail();

        String md = new RunSummary("Browserless", List.of(readBack(failure)), 0, null).markdown();

        assertTrue(md.contains("- Error: `UnifiedAssertionError: Expected button “Save” to be enabled, found false`\n"
                + "- Changed by: `click button “Save”` (User Step 2):\n"
                + "  - `~ button “Save”: enabled → disabled`\n"
                + "  - `+ button “Undo”`\n"), md);
    }

    @Test
    void anActionThatChangedNothingIsOneLineEverywhere() {
        opened();
        page.find(UnifiedButton.class).withText("Save").click();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());
        failureView(failure);
        fake.steps.finish();
        ScenarioResult read = readBack(failure);

        assertTrue(report(failure).text().contains("\n     Changed by    click button “Save” (User Step 2): nothing\n"));
        assertTrue(new RunReport(new RunSummary("Browserless", List.of(read), 0, null), s -> List.of()).html()
                .contains("<dt>Changed by</dt><dd>click button “Save” (User Step 2): nothing</dd>"));
        assertTrue(new RunSummary("Browserless", List.of(read), 0, null).markdown()
                .contains("\n- Changed by: `click button “Save”` (User Step 2): nothing\n"));
    }

    /** The fill's typed value is its only change, then an assertion fails. */
    private UnifiedAssertionError fillThenFail() {
        opened();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());
        failureView(failure);
        fake.steps.finish();
        return failure;
    }

    @Test
    void userStepsJsonMarksAnActionWhoseOnlyChangeIsTheOneItStates() throws Exception {
        UnifiedAssertionError failure = fillThenFail();

        tools.jackson.databind.JsonNode json = new tools.jackson.databind.ObjectMapper().readTree(report(failure).json());

        assertEquals("{\"stepIndex\":\"2\",\"stepNumber\":2,\"step\":\"fill text field “Name” with “Ada”\","
                + "\"viewChanges\":[],\"statedChange\":true,\"onlyStated\":true}",
                json.get("failure").get("changedBy").toString());
    }

    @Test
    void anActionWhoseOnlyChangeIsTheOneItStatesSaysSoEverywhere() {
        UnifiedAssertionError failure = fillThenFail();
        ScenarioResult read = readBack(failure);

        assertTrue(report(failure).text().contains(
                "\n     Changed by    fill text field “Name” with “Ada” (User Step 2): only what it typed\n"),
                report(failure).text());
        assertTrue(new RunReport(new RunSummary("Browserless", List.of(read), 0, null), s -> List.of()).html()
                .contains("<dt>Changed by</dt><dd>fill text field “Name” with “Ada” (User Step 2): "
                        + "only what it typed</dd>"));
        assertTrue(new RunSummary("Browserless", List.of(read), 0, null).markdown()
                .contains("\n- Changed by: `fill text field “Name” with “Ada”` (User Step 2): only what it typed\n"));
    }

    @Test
    void everywhereItShowsFiveLinesAndCountsTheRest() {
        opened();
        fake.onClick = () -> {
            for (int i = 1; i <= 7; i++) {
                fake.add("vaadin-button", "text", "Item " + i, "node", "1:" + (100 + i));
            }
        };
        page.find(UnifiedButton.class).withText("Save").click();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled());
        failureView(failure);
        fake.steps.finish();
        ScenarioResult read = readBack(failure);

        assertTrue(report(failure).text().contains("                     + button “Item 5”\n"
                + "                     … 2 more in user-steps.json\n"));
        assertTrue(new RunReport(new RunSummary("Browserless", List.of(read), 0, null), s -> List.of()).html()
                .contains("<li>+ button “Item 5”</li><li class=\"more\">… 2 more in user-steps.json</li></ul>"));
        assertTrue(new RunSummary("Browserless", List.of(read), 0, null).markdown()
                .contains("  - `+ button “Item 5”`\n  - … 2 more in user-steps.json\n"));
    }
}
