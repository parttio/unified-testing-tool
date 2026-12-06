package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.component.UnifiedPasswordField;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.ConfigurationSource;
import com.vaadin.testing.unified.internal.RunSummaryWriter;
import com.vaadin.testing.unified.internal.Settings;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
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
 * Runs Unified UI Tests through the JUnit Launcher, on this run's Testing Tool, and reads the User Steps they
 * left in the evidence directory: {@code <class>/<method>/user-steps.txt} and {@code user-steps.json}.
 */
class UserStepsFilesTest {

    /** Fails on purpose inside a step; tagged so Surefire doesn't run it on its own. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class FailingInAStep {
        @Test
        @DisplayName("A typo in a label fails inside the step")
        void fails(UnifiedPage page) {
            page.navigate(PeopleView.class);
            page.step("Edit Alan Turing", () -> {
                page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
                page.find(UnifiedTextField.class).withLabel("Nmae").setValue("Alan M. Turing");
            });
            page.find(UnifiedButton.class).withText("Save").click();
        }
    }

    /**
     * Signs in with a wrong password, then with the right one, and fails a check after: its User Steps, its
     * failure and its evidence must not show either password (#564).
     */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class SigningIn {
        static final String WRONG_PASSWORD = "tea-leaves";

        @Test
        @DisplayName("The barista signs in after a wrong password, then a check fails")
        void fails(UnifiedPage page) {
            page.navigate(SignInFormView.class);
            UnifiedLogin login = page.find(UnifiedLogin.class);
            login.login(SignInFormView.USERNAME, WRONG_PASSWORD);
            com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat(login).hasError();
            login.login(SignInFormView.USERNAME, SignInFormView.PASSWORD);
            com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat(page).isAt(PeopleView.class);
        }
    }

    /**
     * Fills a password field, then fails a property check on its value: the failure, the User Steps and the run's
     * summary must not show the typed value or the expected one (#990).
     */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class FailingAPasswordPropertyCheck {
        static final String TYPED = "correct horse";
        static final String EXPECTED = "battery staple";

        @Test
        @DisplayName("A property check on the password field fails")
        void fails(UnifiedPage page) {
            page.navigate(EmailSignUpView.class);
            UnifiedPasswordField password = page.find(UnifiedPasswordField.class).withLabel("Password");
            password.setValue(TYPED);
            com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat(password).hasProperty("value", EXPECTED);
        }
    }

    /**
     * Signs in as a seeded user whose password is its user name: the reports name the user, since the password is
     * hidden only where it would be written, not searched for in other texts (#605, #683).
     */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class PasswordInTheUserName {
        @Test
        @DisplayName("An admin with a wrong password stays on the form")
        void staysOnTheForm(UnifiedPage page) {
            page.navigate(SignInFormView.class);
            UnifiedLogin login = page.find(UnifiedLogin.class);
            page.step("Log in as admin", () -> login.login("admin", "admin"));
            page.step("Open Administration", () -> { });
            com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat(login).hasError();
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
                // these tests pin the User Steps' text; what the machine's application logs meanwhile is not theirs
                .configurationParameter("vaadin.testing.user-steps.server-log", "off")
                // the View Changes under each action are ViewDiffsFilesTest's: a browser's first navigation lists
                // the page's components one by one, Browserless's is one path line
                .configurationParameter("vaadin.testing.view-diffs", "off")
                .configurationParameter("vaadin.testing.timeout", "2s")
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        return listener.getSummary();
    }

    @Test
    void writesTheUserStepsOfAPassingTestWithNestedSteps(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(UserStepsTest.class, dir);
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());

        Path test = dir.resolve("UserStepsTest").resolve("editsAPersonInNestedSteps");
        List<String> lines = Files.readString(test.resolve("user-steps.txt")).lines().toList();
        String tool = tool().name().toLowerCase();
        assertTrue(lines.get(0).matches("✔ UserStepsTest › Editing a person in nested steps updates the grid   "
                + tool + " · \\d+\\.\\d s"), lines.get(0));
        assertEquals(List.of(
                "   1  open People",
                "   2  Edit Alan Turing",
                "      2.1  click row where Name is “Alan Turing” in grid",
                "      2.2  Change the name",
                "         2.2.1  fill text field “Name” with “Alan M. Turing”",
                "         2.2.2  fill text field “Email” with “••••”",
                "      2.3  click button “Save”",
                "   3  see notification “Saved Alan M. Turing”",
                "   4  see row where Name is “Alan M. Turing” with Email “••••” in grid"),
                lines.subList(1, lines.size()));

        JsonNode json = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")));
        assertEquals(1, json.get("schemaVersion").asInt());
        assertEquals(UserStepsTest.class.getName(), json.get("testClass").asString());
        assertEquals("editsAPersonInNestedSteps", json.get("testMethod").asString());
        assertEquals("Editing a person in nested steps updates the grid", json.get("displayName").asString());
        assertEquals(tool, json.get("tool").asString());
        assertEquals("passed", json.get("status").asString());
        assertEquals(7, json.get("stepCount").asInt());
        assertFalse(json.toString().contains("alan@example.com"), "the secret stays out of the report");

        JsonNode task = json.get("steps").get(1);
        assertEquals("group", task.get("type").asString());
        assertEquals("Edit Alan Turing", task.get("name").asString());
        assertEquals("UserStepsTest.java", task.get("callSite").get("file").asString());
        assertEquals("editPerson", task.get("callSite").get("method").asString());
        JsonNode nested = task.get("steps").get(1);
        assertEquals("2.2", nested.get("index").asString());
        assertEquals("Change the name", nested.get("name").asString());
        JsonNode fill = nested.get("steps").get(0);
        assertEquals("fill", fill.get("verb").asString());
        assertEquals("text field", fill.get("kind").asString());
        assertEquals("Name", fill.get("name").asString());
        assertEquals("Alan M. Turing", fill.get("values").get(0).asString());
        assertEquals("passed", fill.get("status").asString());
        assertEquals("UserStepsTest.java", fill.get("callSite").get("file").asString());
        JsonNode row = task.get("steps").get(0);
        assertEquals("row", row.get("kind").asString());
        assertEquals("grid", row.get("scope").asString());
    }

    @Test
    void marksTheFailedStepAndPointsAtTheStepThenTheInnerLine(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(FailingInAStep.class, dir);
        assertEquals(1, summary.getTotalFailureCount());

        Path test = dir.resolve("UserStepsFilesTest$FailingInAStep").resolve("fails");
        String text = Files.readString(test.resolve("user-steps.txt"));
        List<String> lines = text.lines().toList();
        assertTrue(lines.get(0).startsWith("✘ UserStepsFilesTest.FailingInAStep › A typo in a label fails inside"
                + " the step   " + tool().name().toLowerCase() + " · "), lines.get(0));
        assertEquals(List.of(
                "   1  open People",
                "   2  Edit Alan Turing",
                "      2.1  click row where Name is “Alan Turing” in grid",
                "      2.2  fill text field “Nmae” with “Alan M. Turing”   ✘"), lines.subList(1, 5));
        assertEquals("   ✘ UnifiedAssertionError: Expected exactly one text field labelled “Nmae”, found none",
                lines.get(5), text);
        assertEquals("     Did you mean  find(UnifiedTextField.class).withLabel(\"Name\")", lines.get(6), text);
        assertTrue(lines.get(7).matches("     at UserStepsFilesTest\\.java:\\d+ \\(fails\\)"
                + " ← UserStepsFilesTest\\.java:\\d+ \\(fails\\)"), text);
        assertEquals(8, lines.size(), text);

        Throwable failure = summary.getFailures().get(0).getException();
        assertTrue(Arrays.stream(failure.getSuppressed()).anyMatch(s -> s.getMessage().contains(text)),
                "the failure carries the User Steps: " + Arrays.toString(failure.getSuppressed()));

        JsonNode json = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")));
        assertEquals("failed", json.get("status").asString());
        assertEquals("2.2", json.get("failure").get("stepIndex").asString());
        JsonNode codePath = json.get("failure").get("codePath");
        assertEquals(2, codePath.size());
        assertTrue(codePath.get(0).get("line").asInt() < codePath.get(1).get("line").asInt(),
                "the step's call site first, then the line inside it: " + codePath);
        assertEquals("failed", json.get("steps").get(1).get("status").asString());
    }

    @Test
    void aFailedPropertyCheckOnAPasswordFieldNeverShowsEitherValue(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(FailingAPasswordPropertyCheck.class, dir);
        assertEquals(1, summary.getTotalFailureCount(), () -> summary.getFailures().toString());

        Path test = dir.resolve("UserStepsFilesTest$FailingAPasswordPropertyCheck").resolve("fails");
        // a launch inside this run writes no summary of its own: the run's summary, written from its User Steps
        Settings settings = Settings.from(ConfigurationSource.of(java.util.Map.of(
                Settings.EVIDENCE_DIR, dir.toString(), Settings.TOOL, tool().name().toLowerCase())));
        new RunSummaryWriter(settings, dir, java.time.Instant.EPOCH, java.util.Map.of(),
                ref -> java.util.Optional.empty(), java.util.Optional::empty, line -> { }, java.util.Map.of())
                .write(List.of(), "test");
        JsonNode failure = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json"))).get("failure");
        assertEquals("password field “Password” to have property value “••••”", failure.get("expected").asString());
        assertEquals("“••••”", failure.get("found").asString());
        List<String> written = List.of("user-steps.json", "user-steps.txt");
        for (Path file : java.util.stream.Stream.concat(written.stream().map(test::resolve),
                java.util.stream.Stream.of(dir.resolve("summary.json"))).toList()) {
            String content = Files.readString(file);
            assertTrue(content.contains("to have property value “••••”"), "the failure in " + file + ": " + content);
            assertFalse(content.contains(FailingAPasswordPropertyCheck.TYPED), "the typed value in " + file);
            assertFalse(content.contains(FailingAPasswordPropertyCheck.EXPECTED), "the expected value in " + file);
        }
        String thrown = summary.getFailures().get(0).getException().getMessage();
        assertFalse(thrown.contains(FailingAPasswordPropertyCheck.TYPED), thrown);
        assertFalse(thrown.contains(FailingAPasswordPropertyCheck.EXPECTED), thrown);
    }

    @Test
    void signingInNamesTheUserAndNeverShowsThePassword(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(SigningIn.class, dir);
        assertEquals(1, summary.getTotalFailureCount(), () -> summary.getFailures().toString());

        Path test = dir.resolve("UserStepsFilesTest$SigningIn").resolve("fails");
        List<String> lines = Files.readString(test.resolve("user-steps.txt")).lines().toList();
        assertEquals(List.of(
                "   1  open Sign In Form",
                "   2  sign in as “barista@vaadin.com” in login",
                "   3  see login with an error",
                "   4  sign in as “barista@vaadin.com” in login",
                "   5  open “/”"), lines.subList(1, 6), String.join("\n", lines));
        // every file the run wrote (steps, failure, evidence, the run's summary), and the failure itself
        try (var files = Files.walk(dir)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                String content = new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.ISO_8859_1);
                assertFalse(content.contains(SignInFormView.PASSWORD), "the password in " + file);
                assertFalse(content.contains(SigningIn.WRONG_PASSWORD), "the wrong password in " + file);
            }
        }
        String failure = summary.getFailures().get(0).getException().toString();
        assertFalse(failure.contains(SignInFormView.PASSWORD), failure);
    }

    @Test
    void aPasswordEqualToTheUserNameLeavesTheUserAndTheStepsReadable(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(PasswordInTheUserName.class, dir);
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());

        Path test = dir.resolve("UserStepsFilesTest$PasswordInTheUserName").resolve("staysOnTheForm");
        List<String> lines = Files.readString(test.resolve("user-steps.txt")).lines().toList();
        assertTrue(lines.get(0).startsWith("✔ UserStepsFilesTest.PasswordInTheUserName › "
                + "An admin with a wrong password stays on the form   "), lines.get(0));
        assertEquals(List.of(
                "   1  open Sign In Form",
                "   2  Log in as admin",
                "      2.1  sign in as “admin” in login",
                "   3  Open Administration",
                "   4  see login with an error"), lines.subList(1, lines.size()), String.join("\n", lines));
        JsonNode json = new ObjectMapper().readTree(Files.readString(test.resolve("user-steps.json")));
        assertEquals("An admin with a wrong password stays on the form", json.get("displayName").asString());
        assertEquals("sign in as “admin” in login",
                json.get("steps").get(1).get("steps").get(0).get("text").asString());
        assertEquals("Open Administration", json.get("steps").get(2).get("name").asString());
    }
}
