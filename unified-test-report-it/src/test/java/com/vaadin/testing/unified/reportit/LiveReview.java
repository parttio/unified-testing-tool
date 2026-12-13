package com.vaadin.testing.unified.reportit;

import com.sun.net.httpserver.HttpServer;
import com.vaadin.testing.unified.BaseUrlProvider;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.console.Replay;
import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.review.ReviewCommands;
import com.vaadin.testing.unified.internal.review.ReviewJobs;
import com.vaadin.testing.unified.internal.review.ReviewServer;
import com.vaadin.testing.unified.internal.steps.Phrase;
import com.vaadin.testing.unified.internal.steps.ReplayReport;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * A Review Server of its own for each test, for the Unified Report's served flows (ADR 0040, ADR 0043): the test
 * declares {@code @ExtendWith(LiveReview.class)} and {@code @BaseUrl(provider = LiveReview.class)}, and takes a
 * {@link Review} parameter.
 * <ul>
 * <li>A git checkout of a small project, with a run's evidence of five scenarios: {@code CheckoutTest} fails with no
 * Did you mean, {@code SignUpTest} fails with one, {@code MenuTest} fails and passes on a recheck with nothing
 * changed, {@code ProfileTest} passes with a step that changed nothing, {@code OrdersTest} passes on a view with two
 * Unnamed Controls.</li>
 * <li>A stand-in build ({@link ReviewJobs.Launcher}) that writes what a run of the job's line writes. The person's
 * changes, written with {@link Review#change}, turn its scenarios green. A {@code git} line runs git on the
 * checkout.</li>
 * <li>A stand-in held Replay: an endpoint that answers as ADR 0026's does, or a real {@link Replay} with its own
 * console page, after {@link Review#realReplay()}.</li>
 * </ul>
 * Each test gets a fresh checkout and server, since its rechecks and changes are its own; they are closed and deleted
 * after it, once no job is running. A test checks the page's console with {@code assertThat(page).hasNoErrors()},
 * and that it sends no request beyond the server and the run's files with {@code hasNoRequestsOutside("file:")}. It
 * uses the internal classes directly: they are in this repository and versioned with it, and nobody else needs this
 * setup.
 */
public final class LiveReview implements BaseUrlProvider, BeforeEachCallback, AfterEachCallback, ParameterResolver {

    /** The running test's review; the module's tests run one at a time. */
    private static volatile Review current;

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        current = new Review();
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        Review review = current;
        current = null;
        if (review != null) {
            review.close();
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == Review.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return current;
    }

    @Override
    public String baseUrl(Class<?> testClass) {
        if (current == null) {
            throw new IllegalStateException("no Review: declare @ExtendWith(LiveReview.class) on " + testClass.getName());
        }
        return "http://127.0.0.1:" + current.server.port();
    }

    /** One test's checkout, its run's evidence and the Review Server on it. */
    public static final class Review {

        /** A failure with no Did you mean: a recheck after a change to the test turns it green. */
        private static final String CHECKOUT = """
                {
                  "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
                  "displayName": "A guest pays", "tool": "playwright", "status": "failed",
                  "startedAt": "2026-11-20T10:00:00Z", "durationMs": 2000, "stepCount": 2,
                  "replay": "mvn test -Dtest='CheckoutTest#pays' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
                  "failure": {"type": "java.lang.AssertionError", "message": "no receipt", "stepIndex": "2", "stepNumber": 2, "codePath": []},
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open", "status": "passed", "durationMs": 10%s},
                    {"type": "step", "index": "2", "number": 2, "text": "click button “Pay”", "verb": "click", "status": "failed", "durationMs": 1800%s}
                  ]%s
                }
                """;

        /** A Did you mean: the suggested change is applied on a click. */
        private static final String SIGN_UP = """
                {
                  "schemaVersion": 1, "testClass": "demo.SignUpTest", "testMethod": "typesEmail",
                  "displayName": "A visitor signs up", "tool": "playwright", "status": "failed",
                  "startedAt": "2026-11-20T10:00:08Z", "durationMs": 2000, "stepCount": 2,
                  "replay": "mvn test -Dtest='SignUpTest#typesEmail' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
                  "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "message": "no field", "stepIndex": "2", "stepNumber": 2, "codePath": [],
                    "expected": "exactly one text field with label “E-mail”", "found": "none", "nearMisses": ["text field “Email”"],
                    "lookup": "find(UnifiedTextField.class).withLabel(\\"E-mail\\")", "suggestion": "find(UnifiedTextField.class).withLabel(\\"Email\\")"},
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Sign Up", "verb": "open", "status": "passed", "durationMs": 10},
                    {"type": "step", "index": "2", "number": 2, "text": "fill text field “E-mail” with “ann@example.com”", "verb": "fill", "status": "failed", "durationMs": 1800}
                  ]
                }
                """;

        /** A failure that a recheck passes with nothing changed: flaky, not fixed. */
        private static final String MENU = """
                {
                  "schemaVersion": 1, "testClass": "demo.MenuTest", "testMethod": "opens",
                  "displayName": "The menu opens", "tool": "playwright", "status": "failed",
                  "startedAt": "2026-11-20T10:00:09Z", "durationMs": 2000, "stepCount": 2,
                  "replay": "mvn test -Dtest='MenuTest#opens' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
                  "failure": {"type": "java.lang.AssertionError", "message": "timed out", "stepIndex": "2", "stepNumber": 2, "codePath": []},
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Menu", "verb": "open", "status": "passed", "durationMs": 10},
                    {"type": "step", "index": "2", "number": 2, "text": "see text “Orders”", "verb": "see", "status": "failed", "durationMs": 1800}
                  ]
                }
                """;

        /** A test that passes but may prove nothing (#1068): its Save changes nothing it checks. */
        private static final String PROFILE = """
                {
                  "schemaVersion": 1, "testClass": "demo.ProfileTest", "testMethod": "savesName",
                  "displayName": "A user saves their name", "tool": "playwright", "status": "passed",
                  "startedAt": "2026-11-20T10:00:10Z", "durationMs": 900, "stepCount": 3,
                  "replay": "mvn test -Dtest='ProfileTest#savesName' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Profile", "verb": "open", "status": "passed", "durationMs": 10},
                    {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "passed", "durationMs": 20},
                    {"type": "step", "index": "3", "number": 3, "text": "see text “Profile”", "verb": "see", "status": "passed", "durationMs": 5}
                  ],
                  "findings": [{"kind": "changed-nothing", "stepIndex": "2", "text": "Clicking button “Save” changed nothing on the page"}]
                }
                """;

        /** A test that passes on a view with two Unnamed Controls (#1068). */
        private static final String ORDERS = """
                {
                  "schemaVersion": 1, "testClass": "demo.OrdersTest", "testMethod": "lists",
                  "displayName": "The orders are listed", "tool": "playwright", "status": "passed",
                  "startedAt": "2026-11-20T10:00:11Z", "durationMs": 900, "stepCount": 2,
                  "replay": "mvn test -Dtest='OrdersTest#lists' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
                  "steps": [
                    {"type": "step", "index": "1", "number": 1, "text": "open Orders", "verb": "open", "status": "passed", "durationMs": 10,
                     "unnamed": ["button with icon “vaadin:trash”", "button with icon “vaadin:edit”"]},
                    {"type": "step", "index": "2", "number": 2, "text": "see text “Orders”", "verb": "see", "status": "passed", "durationMs": 5}
                  ]
                }
                """;

        static final Map<String, String> FIXTURES = Map.of("CheckoutTest/pays/", checkout(false),
                "SignUpTest/typesEmail/", SIGN_UP, "MenuTest/opens/", MENU, "ProfileTest/savesName/", PROFILE,
                "OrdersTest/lists/", ORDERS);

        private static String checkout(boolean video) {
            return CHECKOUT.formatted(video ? ", \"video\": {\"startMs\": 0}" : "", video ? ", \"video\": {\"startMs\": 600}" : "",
                    video ? ",\n  \"video\": {\"file\": \"video.webm\"}" : "");
        }


        /** An AI Agent's answer to request 1 for CheckoutTest/pays/: the receipt check, with a patch and an option without. */
        static final String DIAGNOSIS = """
                {
                  "schemaVersion": 1,
                  "request": 1,
                  "scenario": "CheckoutTest/pays/",
                  "finding": "The view shows the receipt in a dialog after the payment; the test looks for it on the page before the dialog opens. `CheckoutTest` names no receipt.",
                  "filesRead": ["src/test/java/demo/CheckoutTest.java", "src/main/java/demo/CheckoutView.java"],
                  "question": "Should the test wait for the receipt dialog?",
                  "options": [
                    {"label": "Yes: check the receipt in the dialog", "patch": "diff --git a/src/test/java/demo/CheckoutTest.java b/src/test/java/demo/CheckoutTest.java\n--- a/src/test/java/demo/CheckoutTest.java\n+++ b/src/test/java/demo/CheckoutTest.java\n@@ -1 +1 @@\n-class CheckoutTest {}\n+class CheckoutTest { /* receipt */ }\n", "note": "The test follows the view."},
                    {"label": "No: the view should show it inline", "patch": null, "note": "A change to the view, for its owner."}
                  ],
                  "otherDecisions": ["The test checks no total."]
                }
                """;


        private static final String REPLAY_TOKEN = "cd".repeat(24);
        /** Where the AI Agent writes its answer to the checkout's Test Diagnosis request. */
        static final String ANSWER = "target/unified-review/diagnoses/CheckoutTest.pays.json";

        private final Path project;
        private final Path evidence;
        private final ReviewServer server;
        private final HttpServer endpoint;
        /** The commands the stand-in Replay heard; it ends on {@code end}. */
        private final List<String> heard = new CopyOnWriteArrayList<>();
        private final CountDownLatch replayEnded = new CountDownLatch(1);
        /** Whether a Replay job runs a real Replay, with its own endpoint and console page, in place of the stand-in. */
        private volatile boolean realReplay;

        Review() throws IOException, InterruptedException {
            project = Files.createTempDirectory("unified-report-it");
            // a checkout: the test's code committed, the build's files ignored, as in a project
            Files.createDirectories(project.resolve("src/test/java/demo"));
            Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"), "class CheckoutTest {}\n");
            Files.writeString(project.resolve("src/test/java/demo/ProfileTest.java"), "class ProfileTest {}\n");
            Files.createDirectories(project.resolve("src/main/java/demo"));
            Files.writeString(project.resolve("src/main/java/demo/OrdersView.java"), "class OrdersView {}\n");
            Files.writeString(project.resolve(".gitignore"), "target/\n");
            String commit = RunEvidence.commitAll(project);

            evidence = project.resolve("target/surefire-reports/unified-evidence");
            RunEvidence.write(evidence, FIXTURES, commit);
            endpoint = replayEndpoint();
            server = ReviewServer.start(evidence, project.resolve("target/unified-review"),
                    ReviewCommands.read(evidence, project, project, "1.2.3"), project, this::build, 0,
                    Map.of("version", "1.2.3"));
        }

        /** The token that lets the served report's buttons run jobs: {@code mvn unified:review} opens {@code /?token=..}. */
        public String token() {
            return server.token();
        }

        /** The Review Server's port: a page served elsewhere, such as a Replay's console page, is at another. */
        public int port() {
            return server.port();
        }

        /** The run's report as a file, opened from disk: {@code file:///../report.html}. */
        public String reportOnDisk() {
            return evidence.resolve("report.html").toUri().toString();
        }

        /** A file of the checkout, from disk: {@code file:///..}. */
        public String fileUrl(String path) {
            return project.resolve(path).toUri().toString();
        }

        /** The person's change in their IDE, or what an AI Agent writes: the checkout's file at {@code path} now holds {@code text}. */
        public void change(String path, String text) {
            try {
                Files.createDirectories(project.resolve(path).getParent());
                Files.writeString(project.resolve(path), text);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** What the checkout's file at {@code path} holds. */
        public String read(String path) {
            try {
                return Files.readString(project.resolve(path));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** The commands the stand-in Replay heard, in order. */
        public List<String> heard() {
            return List.copyOf(heard);
        }

        /** From now on, a Replay job runs a real Replay, with its own endpoint and console page. */
        public void realReplay() {
            realReplay = true;
        }

        /** The job directory of the session whose name starts with {@code prefix}, as the server named it. */
        public String jobDir(String prefix) {
            try (var dirs = Files.list(project.resolve("target/unified-review/session"))) {
                return dirs.map(d -> d.getFileName().toString()).filter(n -> n.startsWith(prefix)).findFirst()
                        .orElseThrow(() -> new AssertionError("no job " + prefix));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** Closes the server once no job is running, then deletes the checkout. */
        void close() throws InterruptedException {
            replayEnded.countDown();
            // a job still running, a recheck queued behind a Replay, writes into the checkout (#1093)
            for (long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(60); server.jobs().busy()
                    && System.nanoTime() < until;) {
                Thread.sleep(50);
            }
            server.close();
            endpoint.stop(0);
            RunEvidence.delete(project);
        }

        private static final Pattern TEST = Pattern.compile("-Dtest=([A-Za-z]+)#([A-Za-z]+)");

        /** The build: what a run of the line writes, into the job's evidence directory. */
        private int build(List<String> words, Path dir, ReviewJobs.Output output) throws IOException, InterruptedException {
            if (words.get(0).equals("git")) {
                // apply-patch: git itself, on the real checkout
                return ReviewJobs.PROCESS.run(words, dir, output);
            }
            output.line("[INFO] Scanning for projects...");
            String last = words.get(words.size() - 1);
            if (words.stream().anyMatch(w -> w.contains("rewrite-maven-plugin"))) {
                output.line("[INFO] Changes have been made to src/test/java/demo/SignUpTest.java by:");
                return 0;
            }
            Path jobDir = Path.of(last.substring("-Dvaadin.testing.evidence-dir=".length()));
            Matcher m = TEST.matcher(String.join(" ", words));
            String scenario = m.find() ? m.group(1) + "/" + m.group(2) + "/" : null;
            if (realReplay && words.stream().anyMatch(w -> w.startsWith("-Dvaadin.testing.replay.step="))) {
                return realReplay(jobDir.resolve("replay/" + scenario.replace('/', '.').replaceAll("\\.$", "")), output);
            }
            if (words.stream().anyMatch(w -> w.startsWith("-Dvaadin.testing.replay.step="))) {
                Path replay = Files.createDirectories(jobDir.resolve("replay/" + scenario.replace('/', '.').replaceAll("\\.$", "")));
                output.line("Replay held before User Step 2: click button “Pay”");
                Files.writeString(replay.resolve("console.json"), "{\"port\": " + endpoint.getAddress().getPort()
                        + ", \"token\": \"" + REPLAY_TOKEN + "\", \"pid\": 1, \"test\": \"CheckoutTest.pays\"}");
                replayEnded.await(60, TimeUnit.SECONDS);
                Files.deleteIfExists(replay.resolve("console.json"));
                writeReplay(replay);
                return 0;
            }
            boolean fixed = Files.readString(project.resolve("src/test/java/demo/CheckoutTest.java")).contains("receipt");
            Map<String, String> wrote = new java.util.LinkedHashMap<>();
            for (Map.Entry<String, String> s : FIXTURES.entrySet()) {
                if (scenario != null && !scenario.equals(s.getKey())) {
                    continue;
                }
                boolean passes = s.getKey().startsWith("MenuTest") || s.getKey().startsWith("CheckoutTest") && fixed;
                String json = s.getKey().startsWith("CheckoutTest") && words.contains("-Dvaadin.testing.video=on")
                        ? checkout(true) : s.getValue();
                // the person's own fixes: an assertion on what Save changed, names for the icon buttons
                if (s.getKey().startsWith("ProfileTest")
                        && Files.readString(project.resolve("src/test/java/demo/ProfileTest.java")).contains("notification")) {
                    json = json.replaceAll("(?s),\\s*\"findings\": \\[\\{.*?\\}\\]", "")
                            .replace("see text “Profile”", "see notification “Saved”");
                }
                if (s.getKey().startsWith("OrdersTest")
                        && Files.readString(project.resolve("src/main/java/demo/OrdersView.java")).contains("setAriaLabel")) {
                    json = json.replaceAll("(?s),\\s*\"unnamed\": \\[[^\\]]*\\]", "");
                }
                wrote.put(s.getKey(), passes ? RunEvidence.passing(json) : json);
            }
            RunEvidence.write(jobDir, wrote, null);
            if (words.contains("-Dvaadin.testing.video=on")) {
                try (var video = LiveReview.class.getResourceAsStream("recording.webm")) {
                    Files.copy(video, jobDir.resolve(scenario).resolve("video.webm"));
                }
            }
            output.line("[INFO] Tests run: " + wrote.size());
            return wrote.values().stream().anyMatch(j -> j.contains("\"status\": \"failed\"")) ? 1 : 0;
        }

        /**
         * The report the stand-in Replay of CheckoutTest leaves when it ends, as a Replay writes it: held before step 2,
         * ended by the end command, with the commands it heard.
         */
        private void writeReplay(Path dir) throws IOException {
            StringBuilder said = new StringBuilder();
            for (String command : heard) {
                said.append(said.isEmpty() ? "" : ", ").append("{\"at\": \"").append(java.time.Instant.now())
                        .append("\", \"from\": \"person\", \"kind\": \"command\", \"via\": \"report\", \"text\": \"")
                        .append(command.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"}");
            }
            String json = """
                    {
                      "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
                      "displayName": "A guest pays", "tool": "playwright", "browser": "chromium", "status": "failed",
                      "startedAt": "%s", "durationMs": 5000, "stepCount": 1,
                      "failure": {"type": "com.vaadin.testing.unified.internal.console.Replay$Ended",
                                  "message": "Replay ended: ended by the end command", "codePath": []},
                      "steps": [{"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open",
                                 "status": "passed", "durationMs": 10}],
                      "replayEvidence": {"driver": "person", "conversation": [%s]}
                    }
                    """.formatted(java.time.Instant.now(), said);
            Path scenarioDir = Files.createDirectories(dir.resolve("CheckoutTest/pays"));
            Files.writeString(scenarioDir.resolve("user-steps.json"), json);
            ScenarioResult result = ScenarioResult.parse(json, scenarioDir.toString().replace('\\', '/') + "/");
            ReplayReport replay = ReplayReport.of(result, ReplayReport.Origin.ofEvidence(checkout(false), null, null), "2",
                    "visible", new ReplayReport.Held("2", false, "click button “Pay”"));
            String summary = new RunSummaryJson(new RunSummary("Playwright", List.of(result), 0, null), s -> List.of(),
                    Map.of(), replay).json();
            UnifiedReport.write(dir, summary, List.of(result));
        }


        /**
         * A real Replay of CheckoutTest, held before its step 2 with a console page for a person (ADR 0026), its files in
         * the job's evidence as a Replay writes them: the server reads its console.json. It ends on {@code end}.
         */
        private int realReplay(Path dir, ReviewJobs.Output output) {
            Replay replay = new Replay("2", "CheckoutTest#pays", dir, java.time.Duration.ofMinutes(1),
                    new java.io.PrintStream(java.io.OutputStream.nullOutputStream(), true, StandardCharsets.UTF_8));
            StepRecorder steps = new StepRecorder();
            replay.originalRun(null);
            replay.ranOn("Playwright", "chromium");
            replay.page((UnifiedPage) java.lang.reflect.Proxy.newProxyInstance(LiveReview.class.getClassLoader(),
                    new Class<?>[] { UnifiedPage.class }, (proxy, method, args) -> switch (method.getName()) {
                        case "describe" -> "Findable view of “/checkout”: 1 component\n"
                                + "button “Pay”  page.find(UnifiedButton.class).withText(\"Pay\")\n";
                        case "toString" -> "page";
                        default -> null;
                    }));
            replay.window(new Replay.Window() {
                @Override
                public boolean openConsolePage(String url) {
                    // the Replay's own second window, in the test's browser: not this page's
                    return true;
                }

                @Override
                public boolean consolePageOpen() {
                    return true;
                }

                @Override
                public boolean browserClosed() {
                    return false;
                }

                @Override
                public boolean spotlight(UnifiedElement target) {
                    return false;
                }

                @Override
                public void clearSpotlight() {
                }
            });
            output.line("Replay held before User Step 2: click button “Pay”");
            steps.holds(replay);
            String status = "passed";
            try {
                steps.action(() -> Phrase.of("open Checkout", null), null, () -> {
                });
                steps.action(() -> Phrase.of("click button “Pay”", null), null, () -> {
                });
            } catch (Replay.Ended e) {
                status = "ended";
            } finally {
                steps.holds(null);
                replay.testEnded(status);
                replay.close();
            }
            return 0;
        }

        /** A held Replay's endpoint, as ADR 0026 has it: its token in X-Replay-Token, status and commands. */
        private HttpServer replayEndpoint() throws IOException {
            HttpServer http = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            http.createContext("/", exchange -> {
                try (exchange) {
                    String answer;
                    if (!REPLAY_TOKEN.equals(exchange.getRequestHeaders().getFirst("X-Replay-Token"))) {
                        answer = "{\"error\": \"wrong token\"}";
                    } else if (exchange.getRequestURI().getPath().equals("/status")) {
                        answer = """
                                {"held": "before User Step 2: click button “Pay”", "failure": "AssertionError: no receipt",
                                 "code": "page.find(UnifiedButton.class).withText(\\"Pay\\").click()",
                                 "target": "spotlighted on the page", "heldStep": 2, "tool": "playwright"}""";
                    } else {
                        String command = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                        heard.add(command);
                        if (command.equals("end")) {
                            answer = "{\"ended\": true}";
                            replayEnded.countDown();
                        } else if (command.startsWith("find ")) {
                            answer = "{\"matches\": 1, \"found\": [\"button “Pay”   page.find(UnifiedButton.class).withText(\\\"Pay\\\")\"]}";
                        } else {
                            answer = "{\"result\": \"failed\", \"error\": \"no receipt: the page shows “Card declined”\", \"held\": true}";
                        }
                    }
                    byte[] bytes = answer.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().add("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, bytes.length);
                    exchange.getResponseBody().write(bytes);
                }
            });
            http.start();
            return http;
        }
    }
}
