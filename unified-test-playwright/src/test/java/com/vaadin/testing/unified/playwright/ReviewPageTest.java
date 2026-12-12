package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.sun.net.httpserver.HttpServer;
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
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Unified Report served by the Review Server (ADR 0040, #1047), in Chromium: its buttons run the run's own lines
 * as jobs, against a real server on a real git checkout. The builds are a stand-in that writes the evidence a run
 * writes (a {@link ReviewJobs.Launcher}), and the Replay a stand-in endpoint that answers as ADR 0026's does. The same
 * page opened from disk shows each button's line and how to start the server.
 */
class ReviewPageTest {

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

    private static final Map<String, String> FIXTURES = Map.of("CheckoutTest/pays/", checkout(false),
            "SignUpTest/typesEmail/", SIGN_UP, "MenuTest/opens/", MENU, "ProfileTest/savesName/", PROFILE,
            "OrdersTest/lists/", ORDERS);

    private static String checkout(boolean video) {
        return CHECKOUT.formatted(video ? ", \"video\": {\"startMs\": 0}" : "", video ? ", \"video\": {\"startMs\": 600}" : "",
                video ? ",\n  \"video\": {\"file\": \"video.webm\"}" : "");
    }

    /** The scenario as it is when it passes: no failure, every step passed. */
    private static String passing(String json) {
        return json.replaceAll("(?s)\"failure\": \\{.*?\"codePath\": \\[\\][^\\n]*\\n", "")
                .replace("\"status\": \"failed\"", "\"status\": \"passed\"");
    }

    private static Playwright playwright;
    private static Browser browser;
    private static Path recording;

    @TempDir
    Path project;
    Path evidence;
    ReviewServer server;
    HttpServer endpoint;
    Page page;
    final List<String> errors = new ArrayList<>();
    /** The commands the stand-in Replay heard; it ends on {@code end}. */
    final List<String> heard = new CopyOnWriteArrayList<>();
    final CountDownLatch replayEnded = new CountDownLatch(1);
    static final String REPLAY_TOKEN = "cd".repeat(24);

    @BeforeAll
    static void launch() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
        com.microsoft.playwright.BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                .setRecordVideoDir(Path.of("target/review-page-video")).setRecordVideoSize(320, 180));
        Page recorded = context.newPage();
        recorded.setContent("<body style='margin:0;background:green'><p id=t style='color:white'></p><script>"
                + "let n = 0; setInterval(() => document.getElementById('t').textContent = ++n, 100)</script>");
        recorded.waitForTimeout(1500);
        context.close();
        recording = recorded.video().path();
    }

    @AfterAll
    static void close() {
        playwright.close();
    }

    @BeforeEach
    void start() throws Exception {
        // a checkout: the test's code committed, the build's files ignored, as in a project
        Files.createDirectories(project.resolve("src/test/java/demo"));
        Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"), "class CheckoutTest {}\n");
        Files.writeString(project.resolve("src/test/java/demo/ProfileTest.java"), "class ProfileTest {}\n");
        Files.createDirectories(project.resolve("src/main/java/demo"));
        Files.writeString(project.resolve("src/main/java/demo/OrdersView.java"), "class OrdersView {}\n");
        Files.writeString(project.resolve(".gitignore"), "target/\n");
        git("init", "-q");
        git("add", ".");
        git("-c", "user.name=t", "-c", "user.email=t@example.com", "commit", "-q", "-m", "first");
        String commit = git("rev-parse", "HEAD").strip();

        evidence = project.resolve("target/surefire-reports/unified-evidence");
        write(evidence, FIXTURES, commit);
        endpoint = replayEndpoint();
        server = ReviewServer.start(evidence, project.resolve("target/unified-review"),
                ReviewCommands.read(evidence, project, project, "1.2.3"), project, this::build, 0, Map.of("version", "1.2.3"));

        page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1400, 1000)
                .setDeviceScaleFactor(System.getProperty("review.screenshots") != null ? 2 : 1));
        page.onConsoleMessage(m -> {
            if ("error".equals(m.type())) {
                errors.add("console: " + m.text());
            }
        });
        page.onPageError(e -> errors.add("page error: " + e));
        page.onRequest(r -> {
            if (!r.url().startsWith("http://127.0.0.1:" + server.port() + "/") && !r.url().startsWith("file:")
                    && !r.url().startsWith("data:")) {
                errors.add("request: " + r.url());
            }
        });
    }

    @AfterEach
    void stop() throws InterruptedException {
        replayEnded.countDown();
        page.close();
        // a job still running, a recheck queued behind a Replay, writes into the project while @TempDir deletes it (#1093)
        for (long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(60); server.jobs().busy() && System.nanoTime() < until;) {
            Thread.sleep(50);
        }
        server.close();
        endpoint.stop(0);
        assertEquals(List.of(), errors);
    }

    private String git(String... args) throws IOException, InterruptedException {
        List<String> words = new ArrayList<>(List.of("git", "-C", project.toString()));
        words.addAll(List.of(args));
        Process p = new ProcessBuilder(words).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), out);
        return out;
    }

    /** A run's evidence, as a run writes it: each scenario's user-steps.json, summary.json and report.html. */
    private static void write(Path dir, Map<String, String> scenarios, String commit) throws Exception {
        List<ScenarioResult> results = new ArrayList<>();
        for (Map.Entry<String, String> s : new java.util.TreeMap<>(scenarios).entrySet()) {
            Path scenarioDir = Files.createDirectories(dir.resolve(s.getKey()));
            Files.writeString(scenarioDir.resolve("user-steps.json"), s.getValue());
            results.add(ScenarioResult.parse(s.getValue(), scenarioDir.toString().replace('\\', '/') + "/"));
        }
        String json = new RunSummaryJson(new RunSummary("Playwright", results, 0, null), s -> List.of()).json();
        if (commit != null) {
            json = json.replaceFirst("\\{", "{\"commit\": \"" + commit + "\", ");
        }
        Files.writeString(dir.resolve("summary.json"), json);
        UnifiedReport.write(dir, json, results);
    }

    // ---------------------------------------------------------------- the stand-ins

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
            wrote.put(s.getKey(), passes ? passing(json) : json);
        }
        try {
            write(jobDir, wrote, null);
        } catch (IOException | RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
        if (words.contains("-Dvaadin.testing.video=on")) {
            Files.copy(recording, jobDir.resolve(scenario).resolve("video.webm"));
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

    /** Whether a Replay job runs a real Replay, with its own endpoint and console page, in place of the stand-in. */
    volatile boolean realReplay;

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
        replay.page((UnifiedPage) java.lang.reflect.Proxy.newProxyInstance(ReviewPageTest.class.getClassLoader(),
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

    // ---------------------------------------------------------------- the page

    private String base() {
        return "http://127.0.0.1:" + server.port() + "/report.html";
    }

    /** Opens the review as the goal prints it, then the page at {@code hash}, its buttons on. */
    private void openServed(String hash) {
        page.navigate(server.url());
        page.locator("#app:not([hidden])").waitFor();
        page.navigate(base() + hash);
        page.locator("#app:not([hidden])").waitFor();
        page.locator("[data-act]").first().waitFor();
    }

    /** The To-do whose title has {@code text}, by its number on the home page. */
    private int todo(String text) {
        Locator all = page.locator("#todos > li");
        all.first().waitFor();
        for (int i = 0; i < all.count(); i++) {
            if (all.nth(i).textContent().contains(text)) {
                return Integer.parseInt(all.nth(i).locator("> .g-num").textContent());
            }
        }
        throw new AssertionError("no To-do with " + text + ": " + all.allTextContents());
    }

    private Locator result(Locator box) {
        Locator r = box.locator(".g-result").last();
        r.waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        return r;
    }

    private void shot(String name) {
        String dir = System.getProperty("review.screenshots");
        if (dir != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(dir, name + ".png")).setFullPage(true));
        }
    }

    @Test
    void fromDiskEachButtonShowsItsLineAndThePageSaysHowToStartTheServer() {
        page.navigate(evidence.resolve("report.html").toUri().toString());
        page.locator("#app:not([hidden])").waitFor();
        shot("disk-home");
        assertTrue(page.locator("#serve").textContent().contains("mvn unified:review"), page.locator("#serve").textContent());
        assertTrue(page.locator("#serve").textContent().contains("./gradlew unifiedReview"));
        page.locator(".g-everything button[data-line]").click();
        assertTrue(page.locator(".g-everything .g-line code").textContent().startsWith("mvn test -Dvaadin.testing.tool=playwright"),
                page.locator(".g-everything .g-line code").textContent());
        int n = todo("click button “Pay”");

        for (int stage = 0; stage < 4; stage++) {
            page.navigate(evidence.resolve("report.html").toUri() + "#todo=" + n + "&stage=" + stage + (stage == 1 ? "&tab=video" : ""));
            page.locator(".g-card").waitFor();
            assertEquals(0, page.locator("[data-act]").count(), "no button runs anything from disk");
            assertTrue(page.locator("#serve").isVisible());
            // every button of the card does something: a stage, a tab, an option, or its line shown
            Locator buttons = page.locator(".g-card button");
            for (int i = 0; i < buttons.count(); i++) {
                Locator b = buttons.nth(i);
                boolean does = b.getAttribute("data-line") != null || b.getAttribute("data-stage") != null
                        || b.getAttribute("data-tab") != null || b.getAttribute("data-option") != null
                        || b.getAttribute("data-next") != null || "done".equals(b.getAttribute("id"));
                assertTrue(does, "a dead button: " + b.textContent());
            }
            Locator lines = page.locator(".g-card button[data-line]");
            for (int i = 0; i < lines.count(); i++) {
                lines.nth(i).click();
                page.locator(".g-card .g-line:not([hidden]) code").nth(i).waitFor();
            }
        }
        page.navigate(evidence.resolve("report.html").toUri() + "#todo=" + n + "&stage=1&tab=video");
        page.locator(".g-tab button[data-line]").click();
        assertTrue(page.locator(".g-tab .g-line code").textContent().contains("-Dvaadin.testing.video=on"),
                page.locator(".g-tab .g-line code").textContent());
        shot("disk-coach");
    }

    @Test
    void aRecheckThatPassesWithNothingChangedIsFlakyAndOneAfterAChangeIsFixed() throws Exception {
        openServed("");
        shot("served-home");
        assertEquals(0, page.locator("#serve").count(), "served: no line to start a server");
        int menu = todo("see text “Orders”"), checkout = todo("click button “Pay”");

        page.navigate(base() + "#todo=" + menu + "&stage=3");
        page.locator(".g-card [data-act=recheck]").click();
        Locator box = page.locator(".g-card [data-job=recheck]");
        Locator flaky = result(box);
        assertTrue(flaky.textContent().contains("Passes now, with nothing changed"), flaky.textContent());
        assertTrue(page.locator(".g-top").textContent().contains("flaky, not fixed"), page.locator(".g-top").textContent());
        assertTrue(page.locator(".g-history").textContent().contains("passes now, with nothing changed"),
                page.locator(".g-history").textContent());

        page.navigate(base() + "#todo=" + checkout + "&stage=3");
        page.locator(".g-card [data-act=recheck]").click();
        Locator still = result(box);
        assertTrue(still.textContent().contains("Still fails"), still.textContent());
        assertTrue(page.locator(".g-history").textContent().contains("fails here, nothing changed")
                || page.locator(".g-history").textContent().contains("fails, nothing changed"), page.locator(".g-history").textContent());
        shot("served-recheck-still-fails");

        // the person's own change, in the IDE
        Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"), "class CheckoutTest { /* receipt */ }\n");
        page.locator(".g-card [data-act=recheck]").click();
        page.locator("#fixed-note").waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        assertTrue(result(box).textContent().contains("Passes now"), result(box).textContent());
        assertTrue(page.locator(".g-top .g-chip.ok").textContent().contains("Fixed, rechecked"));
        assertTrue(page.locator(".g-history").textContent().contains("after a change to `CheckoutTest.java`")
                || page.locator(".g-history code").textContent().contains("CheckoutTest.java"), page.locator(".g-history").textContent());
        shot("served-recheck-fixed");

        page.locator("#crumb-back").click();
        Locator fixed = page.locator("#fixed");
        fixed.locator("li").first().waitFor();
        assertEquals(1, fixed.locator(".g-done-list > li").count());
        assertTrue(fixed.locator("h3").textContent().contains("Done in this session"), fixed.textContent());
        assertTrue(fixed.textContent().contains("click button “Pay”"), fixed.textContent());
        assertFalse(page.locator("#todos").textContent().contains("click button “Pay”"), "it left the To-dos");
        assertTrue(page.locator("#todos").textContent().contains("flaky, not fixed"), "a flaky pass stays");
        assertEquals("1 of 5 done in this session", page.locator("#progress").innerText().strip());
        assertEquals(1, page.locator("#todos .g-go.pri").count(), "Start on the next not done");
        assertTrue(page.locator("#todos > li.next .g-go").innerText().startsWith("Start"), "the first not done is next");

        page.locator(".g-everything [data-act=recheck-all]").click();
        Locator all = result(page.locator(".g-everything [data-job]"));
        assertTrue(all.textContent().contains("4 passed, 1 failed"), all.textContent());
        shot("served-home-fixed");
    }

    @Test
    void aVideoRecordedFromThePagePlaysInSeeItWithItsStepsAsChapters() {
        openServed("");
        int checkout = todo("click button “Pay”");
        page.navigate(base() + "#todo=" + checkout + "&stage=1&tab=video");
        Locator record = page.locator(".g-tab [data-act=video]");
        assertEquals("Record a video", record.textContent());
        record.click();

        Locator chapters = page.locator(".g-chapters button");
        chapters.first().waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        assertEquals(2, chapters.count());
        assertTrue(chapters.nth(1).getAttribute("class").contains("bad"));
        Locator video = page.locator(".g-player video");
        assertTrue(video.getAttribute("src").startsWith("session/1-video-CheckoutTest.pays/CheckoutTest/pays/video.webm"),
                video.getAttribute("src"));
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 0.5", video.elementHandle());
        assertTrue(page.url().contains("tab=video") || page.locator(".g-tabs [data-tab=video]").getAttribute("aria-selected").equals("true"));
        shot("served-video");
    }

    @Test
    void aReplayIsHeldLiveInSeeItAndARecheckWaitsForIt() {
        openServed("");
        int checkout = todo("click button “Pay”");
        page.navigate(base() + "#todo=" + checkout + "&stage=1");
        page.locator(".g-replay [data-act=replay]").click();

        Locator live = page.locator(".g-live");
        Locator head = live.locator(".g-live-head");
        head.waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        assertTrue(head.textContent().contains("Live: the test is held before User Step 2: click button “Pay”"), head.textContent());
        assertTrue(live.locator("code.g-cmd").textContent().contains("withText(\"Pay\").click()"));
        Locator step = live.locator("[data-replay=step]");
        assertEquals("Run step 2", step.textContent());

        step.click();
        Locator answer = live.locator(".g-answer").first();
        answer.locator(".ko").waitFor();
        assertTrue(answer.locator("dl").textContent().contains("failed"), answer.textContent());
        assertTrue(answer.textContent().contains("Card declined"), answer.textContent());
        live.locator(".g-find input").fill("page.find(UnifiedButton.class).withText(\"Pay\")");
        live.locator(".g-find button").click();
        page.locator(".g-answer pre").first().waitFor();
        assertTrue(live.locator(".g-answer").first().textContent().contains("1 match"), live.textContent());
        shot("served-replay-live");

        // one job at a time: a recheck waits for the held Replay, and says so
        page.locator(".g-stages [data-stage='3']").click();
        page.locator(".g-card [data-act=recheck]").click();
        Locator queued = page.locator(".g-card [data-job=recheck] p");
        queued.first().waitFor();
        assertTrue(queued.first().textContent().contains("Queued: job 1 (replay) is running"), queued.first().textContent());

        page.locator(".g-stages [data-stage='1']").click();
        page.locator(".g-live [data-replay=end]").click();
        page.locator(".g-live").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED).setTimeout(20_000));
        assertTrue(page.locator(".g-replay .g-result").textContent().contains("The Replay ended"));
        assertEquals(List.of("step", "find page.find(UnifiedButton.class).withText(\"Pay\")", "end"), heard);
    }

    /** The job directory of the session whose name starts with {@code prefix}, as the server named it. */
    private String jobDir(String prefix) throws IOException {
        try (var dirs = Files.list(project.resolve("target/unified-review/session"))) {
            return dirs.map(d -> d.getFileName().toString()).filter(n -> n.startsWith(prefix)).findFirst()
                    .orElseThrow(() -> new AssertionError("no job " + prefix));
        }
    }

    @Test
    void aReplaysAndARechecksReportArePagesOfTheirToDoWithWhatWasTriedOnIt() throws Exception {
        openServed("");
        int checkout = todo("click button “Pay”");

        // a Replay, ended from the page
        page.navigate(base() + "#todo=" + checkout + "&stage=1");
        page.locator(".g-replay [data-act=replay]").click();
        Locator live = page.locator(".g-live");
        live.locator(".g-live-head").waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        live.locator("[data-replay=step]").click();
        live.locator(".g-answer .ko").first().waitFor();
        live.locator("[data-replay=end]").click();
        page.locator(".g-replay .g-result").waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        Locator its = page.locator(".g-replay .g-result a", new Page.LocatorOptions().setHasText("Its report"));
        assertEquals(1, its.count(), page.locator(".g-replay .g-result").textContent());

        // a recheck that still fails, then one after the person's change that passes
        page.locator(".g-stages [data-stage='3']").click();
        Locator box = page.locator(".g-card [data-job=recheck]");
        page.locator(".g-card [data-act=recheck]").click();
        assertTrue(result(box).textContent().contains("Still fails"), result(box).textContent());
        Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"), "class CheckoutTest { /* receipt */ }\n");
        page.locator(".g-card [data-act=recheck]").click();
        page.locator("#fixed-note").waitFor(new Locator.WaitForOptions().setTimeout(20_000));

        // the passing recheck's report: a page of its To-do, in the shell of the run it rechecked
        page.locator(".g-card [data-job=recheck] .g-result a", new Page.LocatorOptions().setHasText("its report")).last().click();
        page.locator("#verdict").waitFor();
        assertTrue(page.url().contains("/session/" + jobDir("3-recheck-") + "/report.html"), page.url());
        assertEquals("✓ Passes. To-do " + checkout + " is done.", page.locator("#verdict-words").innerText());
        assertTrue(page.locator("#verdict").innerText().contains("CheckoutTest.java"), page.locator("#verdict").innerText());
        List<String> crumbs = page.locator("#crumbs ol > li").allInnerTexts();
        assertEquals(3, crumbs.size(), crumbs.toString());
        assertEquals("To do", crumbs.get(0));
        assertTrue(crumbs.get(1).startsWith(checkout + ". "), crumbs.toString());
        assertTrue(crumbs.get(2).matches("Recheck 2, \\d\\d:\\d\\d"), crumbs.toString());
        assertTrue(page.locator("#run-words").textContent().contains("failed"), page.locator("#run-words").textContent());
        assertTrue(page.locator("#intro .term").count() > 0, "the intro underlines its glossary words");

        // tried on this to-do: the Replay, the recheck that failed, this one, in the order they ran
        Locator chips = page.locator("#tried-chips .chip");
        assertEquals(3, chips.count(), page.locator("#tried-chips").innerText());
        assertTrue(chips.nth(0).innerText().contains("Replay before step 2"), chips.nth(0).innerText());
        assertTrue(chips.nth(1).getAttribute("class").contains("ko"), chips.nth(1).innerText());
        assertEquals("page", chips.nth(2).getAttribute("aria-current"));
        assertTrue(page.locator("#since").innerText().contains("Step 2 passes now (it failed in the run)."), page.locator("#since").innerText());
        Locator next = page.locator("#next-todo");
        assertTrue(next.innerText().startsWith("Next to-do") || next.innerText().startsWith("Back to the To do list"), next.innerText());
        shot("served-recheck-report");

        // the Replay's report from its chip: a page of the same To-do
        chips.nth(0).click();
        page.locator("#verdict-words").waitFor();
        assertTrue(page.url().contains("/session/" + jobDir("1-replay-") + "/replay/"), page.url());
        assertEquals("Held before step 2, then ended by you", page.locator("#verdict-words").innerText());
        crumbs = page.locator("#crumbs ol > li").allInnerTexts();
        assertTrue(crumbs.get(2).matches("Replay before step 2, \\d\\d:\\d\\d"), crumbs.toString());
        Locator tried = page.locator("#tried > li");
        assertEquals(2, tried.count(), page.locator("#tried").innerText());
        assertTrue(tried.nth(0).innerText().contains("step"), tried.nth(0).innerText());
        assertTrue(page.locator("#verdict [data-act=replay]").isVisible(), "served, Replay again starts one");
        shot("served-replay-report");

        // Back to the to-do: the run's coach, at See it
        page.locator("#crumb-back").click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().endsWith("/report.html#todo=" + checkout + "&stage=1"), page.url());

        // from disk, the recheck's page still finds its run and its session
        page.navigate(project.resolve("target/unified-review/session/" + jobDir("3-recheck-") + "/report.html").toUri().toString());
        page.locator("#verdict-words").waitFor();
        assertTrue(page.locator("#verdict-words").innerText().startsWith("✓ Passes."), page.locator("#verdict-words").innerText());
        assertEquals(3, page.locator("#tried-chips .chip").count());
        assertEquals("To do", page.locator("#crumbs ol > li").first().innerText());
    }

    @Test
    void replayBeforeThisStepOnTestDetailsStartsAReplayAsTheCoachDoes() {
        // served, Test details' Replay is the coach's (#1083): it starts the Replay, held live under it
        openServed("#scenario=CheckoutTest/pays/");
        Locator replay = page.locator("#step .g-replay [data-act=replay]");
        assertEquals("Replay before step 2", replay.textContent());
        assertEquals(0, page.locator("#step .g-replay button[data-line]").count(), "served, it doesn't only copy a line");
        replay.click();

        Locator live = page.locator("#step .g-live");
        Locator head = live.locator(".g-live-head");
        head.waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        assertTrue(head.textContent().contains("Live: the test is held before User Step 2: click button “Pay”"), head.textContent());
        assertEquals("Run step 2", live.locator("[data-replay=step]").textContent());
        shot("served-test-details-replay");

        live.locator("[data-replay=end]").click();
        page.locator("#step .g-live").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED).setTimeout(20_000));
        assertTrue(page.locator("#step .g-replay .g-result").textContent().contains("The Replay ended"));
        assertEquals(List.of("end"), heard);
    }

    @Test
    void openTheFullConsoleShowsTheHeldReplaysOwnPageWithThePanelsCommandsInItsConversation() {
        realReplay = true;
        openServed("");
        int checkout = todo("click button “Pay”");
        page.navigate(base() + "#todo=" + checkout + "&stage=1");
        page.locator(".g-replay [data-act=replay]").click();
        Locator live = page.locator(".g-live");
        live.locator(".g-live-head").waitFor(new Locator.WaitForOptions().setTimeout(20_000));

        // the panel's quick commands, as the person's
        live.locator("[data-replay=describe]").click();
        live.locator(".g-answer pre").first().waitFor();
        assertTrue(live.locator(".g-answer").first().textContent().contains("button “Pay”"), live.textContent());
        live.locator(".g-find input").fill("page.find(UnifiedButton.class).withText(\"Pay\")");
        live.locator(".g-find button").click();
        page.waitForCondition(() -> live.locator(".g-answer").count() == 2 && !live.locator(".g-answer").first().textContent().contains("…"));

        Locator open = live.locator("#open-console");
        assertEquals("Open the full console", open.textContent().strip());
        assertEquals("_blank", open.getAttribute("target"));
        assertTrue(open.getAttribute("rel").contains("noopener"));
        shot("served-replay-open-console");
        Page console = page.context().waitForPage(open::click);
        console.onPageError(e -> errors.add("console page error: " + e));
        console.locator("#top").waitFor();
        // the Replay's own page, at its own endpoint: not embedded, not through the server
        assertFalse(console.url().startsWith("http://127.0.0.1:" + server.port() + "/"), console.url());
        assertTrue(console.url().matches("http://127\\.0\\.0\\.1:[0-9]+/\\?token=[0-9a-f]+"), console.url());

        // its Conversation has what the panel sent, as the person's own lines from the report
        console.locator("#history-tab").click();
        console.waitForCondition(() -> console.locator("#history .h-report").count() == 2);
        assertEquals("2", console.locator("#history-count").textContent().strip());
        @SuppressWarnings("unchecked")
        List<String> lines = (List<String>) console.evaluate("() => [...document.querySelectorAll('#history .h-report .h-line')]"
                + ".map(l => l.querySelector('.h-who').textContent + ' ' + l.querySelector('.h-cmd').textContent)");
        assertEquals(List.of("You, from the report find page.find(UnifiedButton.class).withText(\"Pay\")",
                "You, from the report describe"), lines);

        // and what the panel sends while the console page is open shows there too
        live.locator("[data-replay=describe]").click();
        console.waitForCondition(() -> console.locator("#history .h-report").count() == 3);
        if (System.getProperty("review.screenshots") != null) {
            console.screenshot(new Page.ScreenshotOptions().setFullPage(true)
                    .setPath(Path.of(System.getProperty("review.screenshots"), "served-replay-console-conversation.png")));
        }
        console.close();

        live.locator("[data-replay=end]").click();
        page.locator(".g-live").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED).setTimeout(20_000));
        assertTrue(page.locator(".g-replay .g-result").textContent().contains("The Replay ended"));
    }

    @Test
    void aDoubtAndUnnamedControlsMoveUnderFixedAfterAChangeAndARecheckButNotAfterARecheckWithNothingChanged()
            throws Exception {
        openServed("");
        int doubt = todo("A step changes nothing: click button “Save”"), unnamed = todo("2 controls have no name");

        // rechecks with nothing changed: they pass, as before, and their evidence still has the To-do
        page.navigate(base() + "#todo=" + doubt + "&stage=3");
        assertTrue(page.locator(".g-card").textContent().contains("A recheck with nothing changed doesn’t move it"),
                page.locator(".g-card").textContent());
        page.locator(".g-card [data-act=recheck]").click();
        Locator box = page.locator(".g-card [data-job=recheck]");
        assertTrue(result(box).textContent().contains("Passes, but its evidence still has the To-do"), result(box).textContent());
        assertTrue(page.locator(".g-top").textContent().contains("its evidence still has it"), page.locator(".g-top").textContent());
        page.navigate(base() + "#todo=" + unnamed + "&stage=3");
        page.locator(".g-card [data-act=recheck]").click();
        assertTrue(result(box).textContent().contains("Passes, but its evidence still has the To-do"), result(box).textContent());
        page.locator("#crumb-back").click();
        page.locator("#headline").waitFor();
        assertEquals(0, page.locator("#fixed li").count(), "neither moved");
        assertTrue(page.locator("#fixed").textContent().contains("Nothing yet"), page.locator("#fixed").textContent());
        assertTrue(page.locator("#todos").textContent().contains("click button “Save”"));
        assertTrue(page.locator("#todos").textContent().contains("2 controls have no name"));

        // the person's own changes: an assertion on what Save changed, names for the icon buttons
        Files.writeString(project.resolve("src/test/java/demo/ProfileTest.java"),
                "class ProfileTest { /* assert the notification */ }\n");
        page.navigate(base() + "#todo=" + doubt + "&stage=3");
        page.locator(".g-card [data-act=recheck]").click();
        page.locator("#fixed-note").waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        assertTrue(result(box).textContent().contains("Passes, and the To-do is gone from its evidence"), result(box).textContent());
        assertTrue(page.locator(".g-top .g-chip.ok").textContent().contains("Fixed, rechecked"));

        Files.writeString(project.resolve("src/main/java/demo/OrdersView.java"),
                "class OrdersView { /* trash.setAriaLabel(\"Delete\"); edit.setAriaLabel(\"Edit\"); */ }\n");
        page.navigate(base() + "#todo=" + unnamed + "&stage=3");
        page.locator(".g-card [data-act=recheck]").click();
        page.locator("#fixed-note").waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        shot("served-recheck-unnamed-fixed");

        page.locator("#crumb-back").click();
        Locator fixed = page.locator("#fixed");
        fixed.locator("li").first().waitFor();
        assertEquals(2, fixed.locator(".g-done-list > li").count());
        assertTrue(fixed.textContent().contains("click button “Save”") && fixed.textContent().contains("2 controls have no name"),
                fixed.textContent());
        assertFalse(page.locator("#todos").textContent().contains("click button “Save”"), "it left the To-dos");
        assertFalse(page.locator("#todos").textContent().contains("2 controls have no name"), "it left the To-dos");
        shot("served-home-doubt-and-unnamed-fixed");
    }

    @Test
    void theSuggestedChangeIsAppliedOnlyOnAClick() {
        openServed("");
        int signUp = todo("“E-mail”");
        page.navigate(base() + "#todo=" + signUp + "&stage=2");
        assertEquals(0, page.locator("[data-act=apply]").count(), "nothing to apply before an option is picked");
        page.locator(".g-option").first().click();
        Locator apply = page.locator("[data-act=apply]");
        assertEquals("Apply the suggested change", apply.textContent());
        assertTrue(page.locator(".g-card").textContent().contains("Nothing is applied until you click"));
        apply.click();
        Locator applied = result(page.locator("[data-job=apply]"));
        assertTrue(applied.textContent().contains("Applied to the working tree, not committed"), applied.textContent());
        shot("served-apply");
    }

    // ---------------------------------------------------------------- a Test Diagnosis (#1048)

    /** An AI Agent's answer to request 1 for CheckoutTest/pays/: the receipt check, with a patch and an option without. */
    private static final String DIAGNOSIS = """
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

    private Path answerFile() {
        return project.resolve("target/unified-review/diagnoses/CheckoutTest.pays.json");
    }

    /** Opens Fix of the checkout's To-do, which the run offers no decision for, and asks the AI Agent. */
    private void askInFix() {
        openServed("");
        int checkout = todo("click button “Pay”");
        page.navigate(base() + "#todo=" + checkout + "&stage=2");
        Locator ask = page.locator(".g-diagnosis [data-ask]");
        assertEquals("Ask your AI Agent", ask.textContent());
        ask.click();
        page.locator("#diagnosis-line").waitFor();
    }

    @Test
    void askYourAiAgentGivesALineToPasteAndItsAnswerShowsWithItsDecision() throws Exception {
        askInFix();
        assertEquals("Run the Test Diagnosis in target/unified-review/requests/1.md", page.locator("#diagnosis-line").textContent());
        assertTrue(page.locator(".g-diagnosis").textContent().contains("Waiting for the answer in target/unified-review/diagnoses/CheckoutTest.pays.json"),
                page.locator(".g-diagnosis").textContent());
        String request = Files.readString(project.resolve("target/unified-review/requests/1.md"));
        assertTrue(request.contains("- The test's code: `src/test/java/demo/CheckoutTest.java`"), request);
        shot("served-diagnosis-waiting");

        // the AI Agent, in the person's own session, writes its answer
        Files.createDirectories(answerFile().getParent());
        Files.writeString(answerFile(), DIAGNOSIS);
        Locator agent = page.locator(".g-agent");
        agent.waitFor(new Locator.WaitForOptions().setTimeout(10_000));
        assertTrue(agent.locator(".g-agent-tag").textContent().contains("AI Agent"));
        assertTrue(agent.textContent().contains("Test Diagnosis by your AI Agent, from request 1: its reading of the code, not the run’s"),
                agent.textContent());
        assertTrue(agent.textContent().contains("The view shows the receipt in a dialog"), agent.textContent());
        assertTrue(agent.textContent().contains("Should the test wait for the receipt dialog?"));
        assertTrue(agent.textContent().contains("The test checks no total."));
        assertEquals(2, agent.locator(".g-option").count());
        assertEquals(0, page.locator(".g-changed").count(), "it changed nothing");
        assertEquals(0, page.locator("[data-apply-diagnosis]").count(), "nothing to apply before an option is picked");

        agent.locator(".g-option").nth(1).click();
        assertTrue(agent.textContent().contains("No change to apply"), agent.textContent());
        agent.locator(".g-option").nth(0).click();
        assertTrue(agent.locator(".g-diff").textContent().contains("+class CheckoutTest { /* receipt */ }"));
        shot("served-diagnosis-answered");
        assertTrue(Files.readString(project.resolve("src/test/java/demo/CheckoutTest.java")).equals("class CheckoutTest {}\n"));
        agent.locator("[data-apply-diagnosis]").click();
        Locator applied = result(agent.locator("[data-job=apply-patch]"));
        assertTrue(applied.textContent().contains("Applied to the working tree, not committed"), applied.textContent());
        assertTrue(Files.readString(project.resolve("src/test/java/demo/CheckoutTest.java")).contains("receipt"));

        // and the recheck turns it green, after the change the option made
        page.locator(".g-stages [data-stage='3']").click();
        page.locator(".g-card [data-act=recheck]").click();
        page.locator("#fixed-note").waitFor(new Locator.WaitForOptions().setTimeout(20_000));
        shot("served-diagnosis-applied-rechecked");
    }

    @Test
    void anAnswerNotInTheFormatIsShownAsTextWithNoOptions() throws Exception {
        askInFix();
        Files.createDirectories(answerFile().getParent());
        Files.writeString(answerFile(), "The receipt opens in a dialog. Wait for it in the test?\n");
        Locator text = page.locator(".g-agent .g-answer-text");
        text.waitFor(new Locator.WaitForOptions().setTimeout(10_000));
        assertEquals("The receipt opens in a dialog. Wait for it in the test?\n", text.textContent());
        assertTrue(page.locator(".g-agent").textContent().contains("Not in the Test Diagnosis format, so it has no options: not JSON"),
                page.locator(".g-agent").textContent());
        assertEquals(0, page.locator(".g-agent .g-option").count());
        assertEquals(0, page.locator("[data-apply-diagnosis]").count());
        shot("served-diagnosis-malformed");
    }

    @Test
    void theFilesTheAiAgentChangedAreShownWithTheirDiffBesideItsAnswer() throws Exception {
        askInFix();
        // told to change nothing, it changed the test
        Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"), "class CheckoutTest { /* wait */ }\n");
        Files.createDirectories(answerFile().getParent());
        Files.writeString(answerFile(), DIAGNOSIS);
        Locator changed = page.locator(".g-changed");
        changed.waitFor(new Locator.WaitForOptions().setTimeout(10_000));
        assertTrue(changed.textContent().contains("The AI Agent changed 1 file, though the request said to change none"),
                changed.textContent());
        assertTrue(changed.locator("li").textContent().contains("src/test/java/demo/CheckoutTest.java"));
        String diff = changed.locator(".g-diff").textContent();
        assertTrue(diff.contains("-class CheckoutTest {}") && diff.contains("+class CheckoutTest { /* wait */ }"), diff);
        assertTrue(page.locator(".g-agent").isVisible(), "beside its answer");
        shot("served-diagnosis-changed-a-file");
    }
}
