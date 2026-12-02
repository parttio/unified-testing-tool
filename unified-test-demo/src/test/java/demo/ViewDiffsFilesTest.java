package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Each action's View Changes in the files of a real run (ADR 0027, #829): {@code user-steps.txt} lists them under the
 * action, and {@code user-steps.json} keeps them with the same text, the same on every Testing Tool.
 */
class ViewDiffsFilesTest {

    /** Edits a person, then opens a dialog on the Profile page; tagged so Surefire doesn't run it on its own. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class EditAndOpenADialog {
        @Test
        @DisplayName("Editing a person, then opening a dialog")
        void editsAndOpensADialog(UnifiedPage page) {
            page.navigate(PeopleView.class);
            page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
            page.find(UnifiedButton.class).withText("Save").click();
            assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");
            page.find(UnifiedTextField.class).withLabel("Email").element().click();
            page.navigate(ProfileView.class);
            page.find(UnifiedButton.class).withText("Change email").click();
        }
    }

    private static TestingTool tool() {
        return TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless"));
    }

    private static TestExecutionSummary run(Class<?> testClass, Path evidenceDir) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass))
                .configurationParameter("vaadin.testing.tool", tool().name().toLowerCase())
                .configurationParameter("vaadin.testing.evidence-dir", evidenceDir.toString())
                .configurationParameter("vaadin.testing.user-steps.server-log", "off")
                .configurationParameter("vaadin.testing.view-diffs", "on")
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        return listener.getSummary();
    }

    /**
     * The User Steps from the second on, with each action's View Changes and Assertion Status (#830) under it. The
     * first navigation's differ: a browser starts on a blank page, without a path, so each component it shows is a
     * line of its own, while Browserless starts on the root route, a path. The fill lists nothing: its only change is
     * the value it typed.
     */
    private static final List<String> STEPS = List.of(
            "   2  click row where Name is “Alan Turing” in grid   ✗ Not asserted (0/4)",
            "      ~ text field “Name”: “” → “Alan Turing”   No assertion",
            "      ~ text field “Email”: “” → “alan@example.com”   No assertion",
            "      ~ button “Save”: disabled → enabled   No assertion",
            "      ~ grid: selected none → “Alan Turing”   No assertion",
            "   3  fill text field “Name” with “Alan M. Turing”",
            "   4  click button “Save”   ⚠ Partly asserted (1/2)",
            "      + notification “Saved Alan M. Turing”",
            "      ~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”   No assertion",
            "   5  see notification “Saved Alan M. Turing”",
            "   6  click text field “Email”   ✗ Changed nothing",
            "      (changed nothing)",
            "   7  open Profile",
            "      ~ path “/people” → “/profile” (7 components)",
            "   8  click button “Change email”   ✗ Not asserted (0/1)",
            "      + dialog “Change email” (3 components)   No assertion");

    /** A line without the Assertion Status's marks, which {@code user-steps.json} keeps as data. */
    private static String unmarked(String line) {
        return line.replaceFirst(" {3}(?:[✔⚠✗] .*|No assertion)$", "");
    }

    @Test
    void theTextListsEachActionsViewChangesAndTheJsonKeepsTheSameLines(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(EditAndOpenADialog.class, dir);
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());
        Path test = dir.resolve("ViewDiffsFilesTest$EditAndOpenADialog").resolve("editsAndOpensADialog");

        // without the suggested assertions (#831), which ViewDiffSuggestionsTest pins
        List<String> text = Files.readString(test.resolve("user-steps.txt")).lines().skip(1)
                .filter(l -> !l.strip().startsWith("suggest: ")).toList();
        assertEquals("   1  open People", text.get(0));
        assertEquals(STEPS, text.subList(text.indexOf(STEPS.get(0)), text.size()), String.join("\n", text));

        List<String> fromJson = new ArrayList<>();
        for (JsonNode step : new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")))
                .get("steps")) {
            fromJson.add("   " + step.get("index").asString() + "  " + step.get("text").asString());
            if (step.has("viewChanges")) {
                if (step.get("viewChanges").isEmpty() && !step.has("statedChange")) {
                    fromJson.add("      (changed nothing)");
                }
                step.get("viewChanges").forEach(c -> fromJson.add("      " + c.get("text").asString()));
            }
        }
        assertEquals(text.stream().map(ViewDiffsFilesTest::unmarked).toList(), fromJson,
                "the JSON's texts are the text's lines");
        JsonNode steps = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json"))).get("steps");
        assertEquals("Not asserted (0/4)", steps.get(1).get("assertionStatus").get("text").asString());
        assertEquals("Changed nothing", steps.get(5).get("assertionStatus").get("text").asString());
        JsonNode save = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json"))).get("steps")
                .get(1).get("viewChanges").get(2);
        assertEquals("{\"change\":\"~\",\"kind\":\"button\",\"name\":\"Save\",\"states\":[{\"state\":\"disabled\","
                + "\"from\":\"disabled\",\"to\":\"enabled\"}],\"text\":\"~ button “Save”: disabled → enabled\","
                + "\"noAssertion\":true,"
                + "\"suggestion\":\"assertThat(page.find(UnifiedButton.class).withText(\\\"Save\\\")).isEnabled()\"}",
                save.toString());
    }
}
