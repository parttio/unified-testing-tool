package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
 * Unnamed Controls end to end (ADR 0038), on every Testing Tool: the profile's nickname field has only a placeholder,
 * so the View Diff views report it once, under the step that first showed it, and {@code hasNoUnnamedComponents()}
 * fails on it.
 */
class UnnamedControlsTest {

    static final String NICKNAME = "text field (no name; placeholder “Nickname”)";

    /** Opens the profile and types a name; tagged so Surefire doesn't run it on its own. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class OnTheProfile {
        @Test
        @DisplayName("Typing a name on the profile")
        void typesAName(UnifiedPage page) {
            page.navigate(ProfileView.class);
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan");
            assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alan");
        }
    }

    /** Asserts there is none on the profile; tagged so Surefire doesn't run it on its own. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class CheckingTheProfile {
        @Test
        @DisplayName("Checking the profile names every control")
        void hasNoUnnamedComponents(UnifiedPage page) {
            page.navigate(ProfileView.class);
            assertThat(page).hasNoUnnamedComponents();
        }
    }

    /**
     * Looks up the decorations, so the Findable View lists every span; tagged so Surefire doesn't run it on its own.
     */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class OnTheDecorations {
        @Test
        @DisplayName("Seeing the decorations a screen reader skips")
        void seesTheDecorations(UnifiedPage page) {
            page.navigate(DecorationsView.class);
            assertThat(page.find(UnifiedSpan.class).withId("help-marker")).isVisible();
            assertThat(page.find(UnifiedSpan.class).withId("save-icon")).isVisible();
            assertThat(page.find(UnifiedSpan.class).withId("hidden-badge")).isVisible();
            assertThat(page.find(UnifiedSpan.class).withId("shot-target")).isVisible();
        }
    }

    private static TestingTool tool() {
        return TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless"));
    }

    private static TestExecutionSummary run(Class<?> testClass, Path evidenceDir, Map<String, String> settings) {
        LauncherDiscoveryRequestBuilder builder = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass))
                .configurationParameter("vaadin.testing.tool", tool().name().toLowerCase())
                .configurationParameter("vaadin.testing.evidence-dir", evidenceDir.toString())
                .configurationParameter("vaadin.testing.user-steps.server-log", "off")
                .configurationParameter("vaadin.testing.user-steps.log", "none");
        settings.forEach(builder::configurationParameter);
        LauncherDiscoveryRequest request = builder.build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        return listener.getSummary();
    }

    /** Every step's {@code unnamed} lines in {@code user-steps.json}, groups entered, in order. */
    private static List<String> unnamed(JsonNode steps) {
        List<String> lines = new ArrayList<>();
        for (JsonNode step : steps) {
            if (step.has("unnamed")) {
                step.get("unnamed").forEach(line -> lines.add(line.asString()));
            }
            if (step.has("steps")) {
                lines.addAll(unnamed(step.get("steps")));
            }
        }
        return lines;
    }

    @Test
    @DisplayName("A field named only by its placeholder is reported once, in the Findable View's words")
    void aPlaceholderOnlyFieldIsReportedOnce(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(OnTheProfile.class, dir, Map.of());
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());

        Path test = dir.resolve("UnnamedControlsTest$OnTheProfile").resolve("typesAName");
        JsonNode json = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")));
        assertEquals(List.of(NICKNAME), unnamed(json.get("steps")), json.toString());
        String text = Files.readString(test.resolve("user-steps.txt"));
        assertTrue(text.contains("⚠ unnamed: " + NICKNAME), text);
    }

    @Test
    @DisplayName("A decoration hidden from assistive technology or inside a named button is no Unnamed Control (#1132)")
    void aDecorationIsNoUnnamedControl(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(OnTheDecorations.class, dir, Map.of());
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());

        Path test = dir.resolve("UnnamedControlsTest$OnTheDecorations").resolve("seesTheDecorations");
        JsonNode json = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")));
        assertEquals(List.of("button (no name; test id “close”)"), unnamed(json.get("steps")),
                json.toString());
    }

    @Test
    @DisplayName("With View Diffs off, nothing is looked for")
    void nothingIsReportedWithViewDiffsOff(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(OnTheProfile.class, dir, Map.of("vaadin.testing.view-diffs", "off"));
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());

        JsonNode json = new ObjectMapper().readTree(Files.readString(
                dir.resolve("UnnamedControlsTest$OnTheProfile").resolve("typesAName").resolve("user-steps.json")));
        assertEquals(List.of(), unnamed(json.get("steps")), json.toString());
        assertEquals(false, json.get("viewDiffs").asBoolean(), json.toString());
    }

    @Test
    @DisplayName("findings.unnamed=fail fails a passing test that showed one, naming it")
    void theSettingFailsAPassingTest(@TempDir Path dir) {
        TestExecutionSummary summary = run(OnTheProfile.class, dir,
                Map.of("vaadin.testing.findings.unnamed", "fail"));

        assertEquals(1, summary.getTestsFailedCount());
        String message = summary.getFailures().get(0).getException().getMessage();
        assertTrue(message.contains("1 Unnamed Control: " + NICKNAME + " (vaadin.testing.findings.unnamed=fail)"),
                message);
    }

    @Test
    @DisplayName("hasNoUnnamedComponents() fails on the profile and lists the field")
    void theAssertionListsIt(@TempDir Path dir) {
        TestExecutionSummary summary = run(CheckingTheProfile.class, dir, Map.of("vaadin.testing.timeout", "3s"));

        assertEquals(1, summary.getTestsFailedCount());
        String message = summary.getFailures().get(0).getException().getMessage();
        assertTrue(message.contains(NICKNAME), message);
    }
}
