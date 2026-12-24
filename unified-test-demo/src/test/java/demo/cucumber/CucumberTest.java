package demo.cucumber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClasspathResource;

import com.vaadin.testing.unified.TestingTool;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.EngineFilter;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/**
 * Runs {@code profile.feature} on Cucumber's own engine, where no JUnit extension runs, with hooks that open and
 * close each scenario through {@code UnifiedTest} (#1206), on the run's Testing Tool.
 */
class CucumberTest {

    private static final String EVIDENCE_DIR = "vaadin.testing.evidence-dir";

    @TempDir
    static Path dir;
    /** Each scenario's result, by its name and line: outline examples share theirs. */
    static final Map<String, TestExecutionResult> RESULTS = new TreeMap<>();

    @BeforeAll
    static void runTheFeature() {
        // UnifiedTest reads its settings from the system properties; two scenarios fail on purpose, so their evidence
        // stays out of the run's
        String before = System.getProperty(EVIDENCE_DIR);
        System.setProperty(EVIDENCE_DIR, dir.toString());
        try {
            LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request()
                    .selectors(selectClasspathResource("demo/cucumber/profile.feature"))
                    .filters(EngineFilter.includeEngines("cucumber"))
                    .configurationParameter("cucumber.glue", "demo.cucumber")
                    .configurationParameter("cucumber.junit-platform.naming-strategy", "long")
                    .build(), new TestExecutionListener() {
                        @Override
                        public void executionFinished(TestIdentifier id, TestExecutionResult result) {
                            if (id.isTest()) {
                                RESULTS.put(id.getDisplayName(), result);
                            }
                        }
                    });
        } finally {
            if (before == null) {
                System.clearProperty(EVIDENCE_DIR);
            } else {
                System.setProperty(EVIDENCE_DIR, before);
            }
        }
    }

    private static Throwable failureOf(String scenario) {
        return RESULTS.entrySet().stream().filter(e -> e.getKey().contains(scenario)).findFirst().orElseThrow()
                .getValue().getThrowable().orElseThrow();
    }

    private static String userSteps(String scenario) throws Exception {
        return Files.readString(dir.resolve("profile").resolve(scenario).resolve("user-steps.txt"));
    }

    @Test
    @DisplayName("Scenarios run on the run's Testing Tool, and only the two that fail on purpose fail")
    void runsTheScenarios() {
        assertEquals(5, RESULTS.size(), RESULTS::toString);
        assertEquals(List.of("A step outside the page fails", "The user looks for a missing button"),
                RESULTS.entrySet().stream().filter(e -> e.getValue().getThrowable().isPresent())
                        .map(e -> e.getKey().substring(e.getKey().lastIndexOf(" - ") + 3)).sorted().toList(),
                RESULTS::toString);
    }

    @Test
    @DisplayName("The reports name the feature and the scenario")
    void reportsTheUserSteps() throws Exception {
        String steps = userSteps("The-user-saves-the-profile");
        assertTrue(steps.startsWith("✔ profile › The user saves the profile"), steps);
        assertTrue(steps.contains("open Profile") && steps.contains("click button “Save”"), steps);
    }

    @Test
    @DisplayName("Each example of a scenario outline keeps its own reports")
    void keepsEachExamplesReports() throws Exception {
        assertTrue(userSteps("An-email-is-required").contains("“Alice”"));
        assertTrue(userSteps("An-email-is-required[2]").contains("“Bob”"));
    }

    @Test
    @DisplayName("A failed User Step is the scenario's failure, with its evidence")
    void reportsAFailedUserStep() throws Exception {
        String steps = userSteps("The-user-looks-for-a-missing-button");
        assertTrue(steps.startsWith("✘ "), steps);
        assertTrue(steps.contains("No such button") && steps.contains("at ProfileSteps.java:"), steps);
        String evidence = TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless")).hasRealBrowser()
                ? "failure.png" : "failure.tree.txt";
        assertTrue(Files.exists(dir.resolve("profile/The-user-looks-for-a-missing-button").resolve(evidence)));
        // Cucumber shows the same failure, so it names the evidence too
        Throwable failure = failureOf("The user looks for a missing button");
        assertTrue(Arrays.stream(failure.getSuppressed()).anyMatch(s -> s.getMessage().contains(evidence)),
                () -> Arrays.toString(failure.getSuppressed()));
        // a Replay line runs a JUnit test method, which a scenario doesn't have
        assertFalse(Files.readString(dir.resolve("profile/The-user-looks-for-a-missing-button/user-steps.json"))
                .contains("-Dtest="));
    }

    @Test
    @DisplayName("A failure outside the page still fails the scenario's report")
    void reportsAFailureOutsideThePage() throws Exception {
        String steps = userSteps("A-step-outside-the-page-fails");
        assertTrue(steps.startsWith("✘ ") && steps.contains("open Profile"), steps);
        assertTrue(steps.contains("The Test Runner reported a failure outside the User Steps"), steps);
    }
}
