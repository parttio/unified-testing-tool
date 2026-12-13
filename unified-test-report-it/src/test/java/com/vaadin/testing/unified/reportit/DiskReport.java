package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.BaseUrlProvider;
import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.steps.ChangedFiles;
import com.vaadin.testing.unified.internal.steps.ReplayReport;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * A run's Unified Report written to disk for each test, as a person opens it: {@code report.html} from a file, with
 * no server (ADR 0039). The test declares {@code @ExtendWith(DiskReport.class)} and takes a {@link Run} parameter.
 * <ul>
 * <li>{@code CheckoutTest} fails at step 2: screenshots with their Step Targets, a View Diff of 12 changes, a boxed
 * failure.</li>
 * <li>{@code SignUpTest} fails a lookup with a Did you mean, recorded on video.</li>
 * <li>{@code PeopleTest} passes on Browserless, with a component tree; its name is markup.</li>
 * <li>{@code AskTest} is a Replay a person and an AI Agent paired on.</li>
 * <li>{@code VideoTest} passes, recorded on video: red for a second, then blue, its steps at 0, 0.6 and 1.2 s.</li>
 * </ul>
 * Each test gets its own directory, deleted after it. It uses the internal classes directly: they are in this
 * repository and versioned with it, and nobody else needs this setup.
 */
public final class DiskReport implements BaseUrlProvider, BeforeEachCallback, AfterEachCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(DiskReport.class);

    /** The running test's run: its session opens after {@code beforeEach}, at the Base URL this gives. */
    private static volatile Run current;

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        current = new Run();
        context.getStore(NAMESPACE).put(Run.class, current);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        Run run = context.getStore(NAMESPACE).remove(Run.class, Run.class);
        current = null;
        if (run != null) {
            RunEvidence.delete(run.evidence);
        }
    }

    /** The run's directory as a {@code file:} address: {@code page.navigate("report.html#todo=1")} opens its report. */
    @Override
    public String baseUrl(Class<?> testClass) {
        Run run = current;
        if (run == null) {
            throw new IllegalStateException("declare @ExtendWith(DiskReport.class) with @BaseUrl(provider = DiskReport.class)");
        }
        return run.evidence.toUri().toString();
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == Run.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return context.getStore(NAMESPACE).get(Run.class, Run.class);
    }

    /** One test's run on disk: its evidence and its report. */
    public static final class Run {

        /** A failed scenario: a screenshot with its Step Target, a View Diff of 12 changes, and a boxed failure. */
        private static final String CHECKOUT = """
                {
                  "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
                  "displayName": "A guest pays", "tool": "playwright", "status": "failed",
                  "startedAt": "2026-11-20T10:00:00Z", "durationMs": 2000, "stepCount": 2,
                  "failure": {
                    "type": "java.lang.AssertionError", "message": "no receipt", "stepIndex": "2", "stepNumber": 2,
                    "codePath": [], "highlight": {"x": 0.1, "y": 0.25, "width": 0.3, "height": 0.05}
                  },
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open",
                     "status": "passed", "durationMs": 10, "snapshot": "steps/001.png",
                     "callSite": {"className": "demo.CheckoutTest", "file": "CheckoutTest.java", "line": 12, "method": "pays"},
                     "highlight": {"x": 0.5, "y": 0.125, "width": 0.25, "height": 0.0625},
                     "assertionStatus": {"status": "partly-asserted", "changes": 12, "asserted": 10},
                     "viewChanges": [%s]},
                    {"type": "step", "index": "2", "number": 2, "text": "click button “Pay”", "verb": "click",
                     "status": "failed", "durationMs": 1800, "error": "AssertionError: no receipt",
                     "snapshot": "steps/002.png", "highlight": {"missing": "gone"}}
                  ]
                }
                """.formatted(viewChanges());

        /** A passed Browserless scenario whose step's tree marks the component it clicked; its name is markup. */
        private static final String PEOPLE = """
                {
                  "schemaVersion": 1, "testClass": "demo.PeopleTest", "testMethod": "edits",
                  "displayName": "<b>People</b> are edited", "tool": "browserless", "status": "passed",
                  "replay": "mvn test -Dtest='PeopleTest#edits' -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=browserless",
                  "startedAt": "2026-11-20T10:00:03Z", "durationMs": 300, "stepCount": 2,
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open",
                     "status": "passed", "durationMs": 10},
                    {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click",
                     "status": "passed", "durationMs": 20, "snapshot": "steps/002.tree.txt"}
                  ]
                }
                """;

        /** A Replay a person and an AI Agent paired on: its conversation follows its steps. */
        private static final String PAIRED = """
                {
                  "schemaVersion": 1, "testClass": "demo.AskTest", "testMethod": "asks",
                  "displayName": "A Replay paired on", "tool": "playwright", "status": "passed",
                  "startedAt": "2026-11-20T10:00:05Z", "durationMs": 100, "stepCount": 1,
                  "steps": [{"type": "step", "index": "1", "number": 1, "text": "open Ask", "verb": "open",
                             "status": "passed", "durationMs": 10}],
                  "replayEvidence": {"driver": "agent", "handActionsBefore": ["1"], "conversation": [
                    {"at": "2026-12-08T10:00:00Z", "from": "agent", "kind": "note", "text": "Save <never> enables"},
                    {"at": "2026-12-08T10:00:05Z", "from": "person", "kind": "hands", "text": "1"},
                    {"at": "2026-12-08T10:00:09Z", "from": "person", "kind": "driver", "text": "agent"},
                    {"at": "2026-12-08T10:00:12Z", "from": "agent", "kind": "command", "text": "step"}]}
                }
                """;

        /** A scenario recorded on video: its steps start at 0, 0.6 and 1.2 s, the second with its target's box. */
        private static final String RECORDED = """
                {
                  "schemaVersion": 1, "testClass": "demo.VideoTest", "testMethod": "plays",
                  "displayName": "A video plays", "tool": "playwright", "status": "passed",
                  "startedAt": "2026-11-20T10:00:06Z", "durationMs": 2000, "stepCount": 3,
                  "video": {"file": "video.webm"},
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Video", "verb": "open",
                     "status": "passed", "durationMs": 10, "video": {"startMs": 0}},
                    {"type": "step", "index": "2", "number": 2, "text": "click button “Go”", "verb": "click",
                     "status": "passed", "durationMs": 10,
                     "video": {"startMs": 600, "box": {"x": 0.25, "y": 0.5, "width": 0.5, "height": 0.25}}},
                    {"type": "step", "index": "3", "number": 3, "text": "see text “Gone”", "verb": "see",
                     "status": "passed", "durationMs": 10, "video": {"startMs": 1200}}
                  ]
                }
                """;

        /**
         * A failed lookup with a Did you mean, recorded on video: the guided report offers its decision, and plays the
         * video with the failing step as a red chapter.
         */
        private static final String SIGN_UP = """
                {
                  "schemaVersion": 1, "testClass": "demo.SignUpTest", "testMethod": "typesEmail",
                  "displayName": "A visitor signs up", "tool": "playwright", "status": "failed",
                  "startedAt": "2026-11-20T10:00:08Z", "durationMs": 2000, "stepCount": 2,
                  "video": {"file": "video.webm"},
                  "failure": {
                    "type": "com.vaadin.testing.unified.UnifiedAssertionError", "message": "no field",
                    "stepIndex": "2", "stepNumber": 2, "codePath": [],
                    "expected": "exactly one text field with label “E-mail”", "found": "none",
                    "nearMisses": ["text field “Email”"],
                    "lookup": "find(UnifiedTextField.class).withLabel(\\"E-mail\\")",
                    "suggestion": "find(UnifiedTextField.class).withLabel(\\"Email\\")",
                    "evidence": ["failure.view.txt"],
                    "replay": "mvn test -Dtest='SignUpTest#typesEmail' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright"
                  },
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Sign Up", "verb": "open",
                     "status": "passed", "durationMs": 10, "video": {"startMs": 0}},
                    {"type": "step", "index": "2", "number": 2, "text": "fill text field “E-mail” with “ann@example.com”",
                     "verb": "fill", "status": "failed", "durationMs": 1800,
                     "video": {"startMs": 600, "box": {"x": 0.25, "y": 0.5, "width": 0.5, "height": 0.25}}}
                  ]
                }
                """;

        private static String viewChanges() {
            List<String> changes = new ArrayList<>();
            changes.add("{\"text\": \"+ Notification “Paid”\", \"noAssertion\": true,"
                    + " \"suggestion\": \"see(notification(\\\"Paid\\\"))\"}");
            for (int i = 2; i <= 12; i++) {
                changes.add("{\"text\": \"text field “Line " + i + "” = " + i + "\"}");
            }
            return String.join(", ", changes);
        }

        /** A Replay of CheckoutTest held before step 2, where a person tried two commands, then ended it. */
        private static final String CHECKOUT_REPLAYED = """
                {
                  "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
                  "displayName": "A guest pays", "tool": "playwright", "browser": "chromium", "status": "failed",
                  "startedAt": "2026-11-21T09:40:00Z", "durationMs": 360000, "stepCount": 1,
                  "failure": {"type": "com.vaadin.testing.unified.internal.console.Replay$Ended",
                              "message": "Replay ended: ended by the end command", "codePath": [],
                              "replay": "mvn test -Dtest='CheckoutTest#pays' -Dvaadin.testing.replay.step=1"},
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open",
                     "status": "passed", "durationMs": 10, "snapshot": "steps/001.png"}
                  ],
                  "replayEvidence": {"driver": "person", "conversation": [
                    {"at": "2026-11-21T09:41:00Z", "from": "person", "kind": "command", "text": "describe button \\"Pay\\""},
                    {"at": "2026-11-21T09:45:00Z", "from": "person", "kind": "command", "text": "end"}]}
                }
                """;

        /** The Replay's conversation.json: its commands, each with its answer. */
        private static final String CONVERSATION = """
                {"driver": "person", "entries": [
                  {"number": 1, "at": "2026-11-21T09:41:00Z", "from": "person", "kind": "command",
                   "text": "describe button \\"Pay\\"", "answer": {"ok": true, "answer": "button “Pay”, disabled"}},
                  {"number": 2, "at": "2026-11-21T09:45:00Z", "from": "person", "kind": "command", "text": "end",
                   "answer": {"ok": true, "answer": "ended"}}]}
                """;

        private final Path evidence;
        private final List<ScenarioResult> scenarios;

        Run() throws IOException {
            evidence = Files.createTempDirectory("unified-report-disk");
            ScenarioResult checkout = scenario(evidence, "CheckoutTest/pays", CHECKOUT);
            png(evidence.resolve("CheckoutTest/pays/steps/001.png"));
            png(evidence.resolve("CheckoutTest/pays/steps/002.png"));
            png(evidence.resolve("CheckoutTest/pays/failure.png"));
            ScenarioResult people = scenario(evidence, "PeopleTest/edits", PEOPLE);
            Files.writeString(evidence.resolve("PeopleTest/edits/steps/002.tree.txt"), """
                    Location: /people

                    └── VerticalLayout[]
                        ├── TextField[label='Name', value='Ann']
                        └── Button[text='Save']  ← this step
                    """);
            ScenarioResult paired = scenario(evidence, "AskTest/asks", PAIRED);
            ScenarioResult video = scenario(evidence, "VideoTest/plays", RECORDED);
            video(evidence.resolve("VideoTest/plays/video.webm"));
            ScenarioResult signUp = scenario(evidence, "SignUpTest/typesEmail", SIGN_UP);
            video(evidence.resolve("SignUpTest/typesEmail/video.webm"));
            Files.writeString(evidence.resolve("SignUpTest/typesEmail/failure.view.txt"), FINDABLE_VIEW);
            scenarios = List.of(checkout, people, paired, video, signUp);
            write(scenarios, 0, null, UnaryOperator.identity());
        }

        /** The run's report with only the passing {@code VideoTest}: nothing to do. */
        public void onlyPassing() {
            write(List.of(scenarios.get(3)), 0, null, UnaryOperator.identity());
        }

        /** The run's report as written before reports had a To do list. */
        public void beforeToDoLists() {
            write(scenarios, 0, null, json -> json.replace("\"headline\"", "\"before\"")
                    .replace("\"todos\"", "\"beforeTodos\""));
        }

        /** The run's report with {@code count} tests skipped without starting. */
        public void skipped(int count) {
            write(scenarios, count, null, UnaryOperator.identity());
        }

        /** The run's report of a PR that changed {@code CheckoutTest}, compared with {@code origin/main}. */
        public void changedCheckoutTest() {
            write(scenarios, 0, ChangedFiles.of("origin/main", List.of("src/test/java/demo/CheckoutTest.java"), List.of(),
                    Map.of("src/test/java/demo/CheckoutTest.java", "class CheckoutTest {}")), UnaryOperator.identity());
        }

        /** The run's report with a second test of the same Did you mean, {@code SignUpTest.typesEmailAgain}: one To-do, of two tests. */
        public void signUpTwice() {
            try {
                ScenarioResult again = scenario(evidence, "SignUpTest/typesEmailAgain", SIGN_UP
                        .replace("\"testMethod\": \"typesEmail\"", "\"testMethod\": \"typesEmailAgain\"")
                        .replace("A visitor signs up", "A visitor signs up again")
                        .replace("\"video\": {\"file\": \"video.webm\"},", ""));
                Files.writeString(evidence.resolve("SignUpTest/typesEmailAgain/failure.view.txt"), FINDABLE_VIEW);
                List<ScenarioResult> all = new ArrayList<>(scenarios);
                all.add(again);
                write(all, 0, null, UnaryOperator.identity());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /**
         * A local Replay's own report of {@code CheckoutTest}, held before step 2, where a person tried two commands
         * and ended it: in {@code replay/CheckoutTest.pays/} beside the run's report. Returns its path from the Base URL.
         */
        public String replayReport() {
            try {
                Path dir = evidence.resolve("replay/CheckoutTest.pays");
                ScenarioResult replayed = scenario(dir, "CheckoutTest/pays", CHECKOUT_REPLAYED);
                png(dir.resolve("CheckoutTest/pays/steps/001.png"));
                Files.writeString(dir.resolve(UnifiedReport.CONVERSATION_FILE), CONVERSATION);
                ReplayReport replay = ReplayReport.of(replayed, ReplayReport.Origin.ofEvidence(CHECKOUT,
                        "../../summary.json", "../../report.html"), "2", "visible",
                        new ReplayReport.Held("2", false, "click button “Pay”"));
                String json = new RunSummaryJson(new RunSummary("Playwright", List.of(replayed), 0, null),
                        s -> List.of(), Map.of(), replay).json();
                UnifiedReport.write(dir, json, List.of(replayed));
                return "replay/CheckoutTest.pays/" + UnifiedReport.FILE;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private void write(List<ScenarioResult> results, int skipped, ChangedFiles changed, UnaryOperator<String> edit) {
            ScenarioResult checkout = scenarios == null ? null : scenarios.get(0);
            String json = new RunSummaryJson(new RunSummary("Playwright", results, skipped, changed),
                    s -> s == checkout || s.evidenceKey().equals("CheckoutTest/pays")
                            ? List.of("CheckoutTest/pays/failure.png") : List.of()).json();
            try {
                UnifiedReport.write(evidence, edit.apply(json), results);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private static ScenarioResult scenario(Path evidence, String dir, String json) throws IOException {
            Path scenarioDir = evidence.resolve(dir);
            Files.createDirectories(scenarioDir.resolve("steps"));
            Files.writeString(scenarioDir.resolve("user-steps.json"), json);
            return ScenarioResult.parse(json, scenarioDir.toString().replace('\\', '/') + "/");
        }

        private static void png(Path file) throws IOException {
            ImageIO.write(new BufferedImage(800, 480, BufferedImage.TYPE_INT_RGB), "png", file.toFile());
        }

        private static void video(Path file) throws IOException {
            try (InputStream video = DiskReport.class.getResourceAsStream("recording.webm")) {
                Files.copy(video, file);
            }
        }

        private static final String FINDABLE_VIEW = """
                Findable view of “/sign-up” on playwright (chromium) at Viewport 1280 × 720: 2 components
                text field “Email”   page.find(UnifiedTextField.class).withLabel("Email")
                button “Sign up”     page.find(UnifiedButton.class).withText("Sign up")
                """;
    }
}
