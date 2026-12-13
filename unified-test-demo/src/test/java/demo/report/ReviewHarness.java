package demo.report;

import com.vaadin.testing.unified.BaseUrlProvider;
import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.review.ReviewCommands;
import com.vaadin.testing.unified.internal.review.ReviewJobs;
import com.vaadin.testing.unified.internal.review.ReviewServer;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * PROTOTYPE (#1112): a Review Server on a canned run, for a Unified UI Test of the Unified Report. A git checkout with
 * one failing test, the run's evidence, and a stand-in build that passes CheckoutTest once its code has "receipt" in
 * it. Everything here reaches into {@code internal} packages: that is one of the prototype's findings.
 */
public final class ReviewHarness implements BaseUrlProvider {

    static final String CHECKOUT = """
            {
              "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
              "displayName": "A guest pays", "tool": "playwright", "status": "failed",
              "startedAt": "2026-11-20T10:00:00Z", "durationMs": 2000, "stepCount": 2,
              "replay": "mvn test -Dtest='CheckoutTest#pays' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
              "failure": {"type": "java.lang.AssertionError", "message": "no receipt", "stepIndex": "2", "stepNumber": 2, "codePath": []},
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open", "status": "passed", "durationMs": 10},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Pay”", "verb": "click", "status": "failed", "durationMs": 1800}
              ]
            }
            """;

    static final String ORDERS = """
            {
              "schemaVersion": 1, "testClass": "demo.OrdersTest", "testMethod": "lists",
              "displayName": "The orders are listed", "tool": "playwright", "status": "passed",
              "startedAt": "2026-11-20T10:00:11Z", "durationMs": 900, "stepCount": 2,
              "replay": "mvn test -Dtest='OrdersTest#lists' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open Orders", "verb": "open", "status": "passed", "durationMs": 10},
                {"type": "step", "index": "2", "number": 2, "text": "see text “Orders”", "verb": "see", "status": "passed", "durationMs": 5}
              ]
            }
            """;

    static final Map<String, String> FIXTURES = Map.of("CheckoutTest/pays/", CHECKOUT, "OrdersTest/lists/", ORDERS);

    private static ReviewHarness running;

    final Path project;
    final ReviewServer server;

    private ReviewHarness() throws Exception {
        project = Files.createTempDirectory("review-harness");
        Files.createDirectories(project.resolve("src/test/java/demo"));
        Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"), "class CheckoutTest {}\n");
        Files.writeString(project.resolve(".gitignore"), "target/\n");
        git("init", "-q");
        git("add", ".");
        git("-c", "user.name=t", "-c", "user.email=t@example.com", "commit", "-q", "-m", "first");
        String commit = git("rev-parse", "HEAD").strip();
        Path evidence = project.resolve("target/surefire-reports/unified-evidence");
        write(evidence, FIXTURES, commit);
        server = ReviewServer.start(evidence, project.resolve("target/unified-review"),
                ReviewCommands.read(evidence, project, project, "1.2.3"), project, this::build, 0,
                Map.of("version", "1.2.3"));
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
    }

    /** One server per JVM, started when the first test's session asks for its base URL. */
    static synchronized ReviewHarness get() {
        if (running == null) {
            try {
                running = new ReviewHarness();
            } catch (Exception e) {
                throw new IllegalStateException("the Review Server could not start", e);
            }
        }
        return running;
    }

    @Override
    public String baseUrl(Class<?> testClass) {
        return "http://127.0.0.1:" + get().server.port();
    }

    String token() {
        return server.token();
    }

    /** The person's own change, made in the IDE. */
    void fixCheckoutTest() {
        try {
            Files.writeString(project.resolve("src/test/java/demo/CheckoutTest.java"),
                    "class CheckoutTest { /* receipt */ }\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String git(String... args) throws IOException, InterruptedException {
        List<String> words = new ArrayList<>(List.of("git", "-C", project.toString()));
        words.addAll(List.of(args));
        Process p = new ProcessBuilder(words).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.waitFor() != 0) {
            throw new IOException(out);
        }
        return out;
    }

    private static void write(Path dir, Map<String, String> scenarios, String commit) throws Exception {
        List<ScenarioResult> results = new ArrayList<>();
        for (Map.Entry<String, String> s : new TreeMap<>(scenarios).entrySet()) {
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

    /** The stand-in build: what a run of the line writes, into the job's evidence directory. */
    private int build(List<String> words, Path dir, ReviewJobs.Output output) throws IOException, InterruptedException {
        if (words.get(0).equals("git")) {
            return ReviewJobs.PROCESS.run(words, dir, output);
        }
        output.line("[INFO] Scanning for projects...");
        String last = words.get(words.size() - 1);
        Path jobDir = Path.of(last.substring("-Dvaadin.testing.evidence-dir=".length()));
        boolean fixed = Files.readString(project.resolve("src/test/java/demo/CheckoutTest.java")).contains("receipt");
        String line = String.join(" ", words);
        Map<String, String> wrote = new LinkedHashMap<>();
        for (Map.Entry<String, String> s : FIXTURES.entrySet()) {
            String name = s.getKey().replaceFirst("/", "#").replace("/", "");
            if (line.contains("-Dtest=") && !line.contains(name)) {
                continue;
            }
            boolean passes = !s.getKey().startsWith("CheckoutTest") || fixed;
            wrote.put(s.getKey(), passes ? passing(s.getValue()) : s.getValue());
        }
        try {
            write(jobDir, wrote, null);
        } catch (IOException | RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
        output.line("[INFO] Tests run: " + wrote.size());
        return wrote.values().stream().anyMatch(j -> j.contains("\"status\": \"failed\"")) ? 1 : 0;
    }

    private static String passing(String json) {
        return json.replaceAll("(?s)\"failure\": \\{.*?\"codePath\": \\[\\][^\\n]*\\n", "")
                .replace("\"status\": \"failed\"", "\"status\": \"passed\"");
    }
}
