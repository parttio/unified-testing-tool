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
     * The User Steps from the second on, with each action's View Changes under it. The first navigation's differ:
     * a browser starts on a blank page, without a path, so each component it shows is a line of its own, while
     * Browserless starts on the root route, a path.
     */
    private static final List<String> STEPS = List.of(
            "   2  click row where Name is “Alan Turing” in grid",
            "      ~ text field “Name”: “” → “Alan Turing”",
            "      ~ text field “Email”: “” → “alan@example.com”",
            "      ~ button “Save”: disabled → enabled",
            "      ~ grid: selected none → “Alan Turing”",
            "   3  fill text field “Name” with “Alan M. Turing”",
            "      (changed nothing)",
            "   4  click button “Save”",
            "      + notification “Saved Alan M. Turing”",
            "      ~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”",
            "   5  see notification “Saved Alan M. Turing”",
            "   6  click text field “Email”",
            "      (changed nothing)",
            "   7  open Profile",
            "      ~ path “/people” → “/profile” (7 components)",
            "   8  click button “Change email”",
            "      + dialog “Change email” (3 components)");

    @Test
    void theTextListsEachActionsViewChangesAndTheJsonKeepsTheSameLines(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(EditAndOpenADialog.class, dir);
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());
        Path test = dir.resolve("ViewDiffsFilesTest$EditAndOpenADialog").resolve("editsAndOpensADialog");

        List<String> text = Files.readString(test.resolve("user-steps.txt")).lines().skip(1).toList();
        assertEquals("   1  open People", text.get(0));
        assertEquals(STEPS, text.subList(text.indexOf(STEPS.get(0)), text.size()), String.join("\n", text));

        List<String> fromJson = new ArrayList<>();
        for (JsonNode step : new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")))
                .get("steps")) {
            fromJson.add("   " + step.get("index").asString() + "  " + step.get("text").asString());
            if (step.has("viewChanges")) {
                if (step.get("viewChanges").isEmpty()) {
                    fromJson.add("      (changed nothing)");
                }
                step.get("viewChanges").forEach(c -> fromJson.add("      " + c.get("text").asString()));
            }
        }
        assertEquals(text, fromJson, "the JSON's texts are the text's lines");
        JsonNode save = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json"))).get("steps")
                .get(1).get("viewChanges").get(2);
        assertEquals("{\"change\":\"~\",\"kind\":\"button\",\"name\":\"Save\",\"states\":[{\"state\":\"disabled\","
                + "\"from\":\"disabled\",\"to\":\"enabled\"}],\"text\":\"~ button “Save”: disabled → enabled\"}",
                save.toString());
    }
}
