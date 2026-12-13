package com.vaadin.testing.unified.reportit;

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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * A Review Server on a canned run, for Unified UI Tests of the Unified Report (ADR 0043): its address is the tests'
 * Base URL ({@code @BaseUrl(provider = CannedReview.class)}).
 * <ul>
 * <li>A git checkout of a small project, committed with fixed dates, so its commit is the same on every run.</li>
 * <li>The run's evidence: {@code CheckoutTest} fails at its second step, {@code OrdersTest} passes.</li>
 * <li>A stand-in build ({@link ReviewJobs.Launcher}): a recheck writes the evidence a run writes, and
 * {@code CheckoutTest} passes once its code has "receipt" in it, which {@link #fixCheckoutTest()} writes as the
 * person's change in their IDE. A {@code git} line, such as applying a patch, runs git on the checkout.</li>
 * </ul>
 * One server per JVM, started when the first test's session asks for its Base URL, and closed with the JVM, which
 * deletes the checkout. It uses the internal classes directly: they are in this repository and versioned with it, and
 * nobody else needs this setup.
 */
public final class CannedReview implements BaseUrlProvider {

    /** A guest pays; the run found no receipt after Pay. */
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

    /** The orders are listed: passes. */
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

    /** Each scenario's evidence directory, relative to the run's, and its {@code user-steps.json}. */
    static final Map<String, String> SCENARIOS = Map.of("CheckoutTest/pays/", CHECKOUT, "OrdersTest/lists/", ORDERS);

    private static final String CHECKOUT_TEST = "src/test/java/demo/CheckoutTest.java";

    private static CannedReview running;

    private final Path project;
    private final ReviewServer server;

    private CannedReview() throws IOException, InterruptedException {
        project = Files.createTempDirectory("unified-report-it");
        Files.createDirectories(project.resolve(CHECKOUT_TEST).getParent());
        Files.writeString(project.resolve(CHECKOUT_TEST), "class CheckoutTest {}\n");
        Files.writeString(project.resolve(".gitignore"), "target/\n");
        git("init", "-q");
        git("add", ".");
        git("-c", "user.name=Unified", "-c", "user.email=unified@example.com", "commit", "-q", "-m", "The run's code");
        Path evidence = project.resolve("target/surefire-reports/unified-evidence");
        write(evidence, SCENARIOS, git("rev-parse", "HEAD").strip());
        server = ReviewServer.start(evidence, project.resolve("target/unified-review"),
                ReviewCommands.read(evidence, project, project, "1.2.3"), project, this::build, 0,
                Map.of("version", "1.2.3"));
        Runtime.getRuntime().addShutdownHook(new Thread(this::close, "unified-report-it-close"));
    }

    /** The JVM's canned review, started on first use. */
    static synchronized CannedReview get() {
        if (running == null) {
            try {
                running = new CannedReview();
            } catch (IOException e) {
                throw new UncheckedIOException("the canned review could not start", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("interrupted while the canned review started", e);
            }
        }
        return running;
    }

    @Override
    public String baseUrl(Class<?> testClass) {
        return "http://127.0.0.1:" + get().server.port();
    }

    /** The path that opens the served report and lets its buttons run jobs: what {@code mvn unified:review} opens. */
    String entryPath() {
        return "/?token=" + server.token();
    }

    /** The person's change in their IDE: CheckoutTest now checks the receipt, and a recheck passes. */
    void fixCheckoutTest() {
        try {
            Files.writeString(project.resolve(CHECKOUT_TEST), "class CheckoutTest { /* receipt */ }\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void close() {
        server.close();
        try (Stream<Path> files = Files.walk(project)) {
            files.sorted(Comparator.reverseOrder()).forEach(f -> f.toFile().delete());
        } catch (IOException e) {
            // a temporary directory: the system cleans it up
        }
    }

    /** Runs git on the checkout, with fixed dates, so a commit's hash is the same on every run. */
    private String git(String... args) throws IOException, InterruptedException {
        List<String> words = new ArrayList<>(List.of("git", "-C", project.toString()));
        words.addAll(List.of(args));
        ProcessBuilder builder = new ProcessBuilder(words).redirectErrorStream(true);
        builder.environment().put("GIT_AUTHOR_DATE", "2026-11-20T10:00:00Z");
        builder.environment().put("GIT_COMMITTER_DATE", "2026-11-20T10:00:00Z");
        Process p = builder.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.waitFor() != 0) {
            throw new IOException(String.join(" ", words) + ": " + out);
        }
        return out;
    }

    /** A run's evidence, as a run writes it: each scenario's user-steps.json, summary.json and report.html. */
    private static void write(Path dir, Map<String, String> scenarios, String commit) throws IOException {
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

    /** The stand-in build: what a run of the job's line writes, into the job's evidence directory. */
    private int build(List<String> words, Path dir, ReviewJobs.Output output) throws IOException, InterruptedException {
        if (words.get(0).equals("git")) {
            return ReviewJobs.PROCESS.run(words, dir, output);
        }
        output.line("[INFO] Scanning for projects...");
        String last = words.get(words.size() - 1);
        Path jobDir = Path.of(last.substring("-Dvaadin.testing.evidence-dir=".length()));
        boolean fixed = Files.readString(project.resolve(CHECKOUT_TEST)).contains("receipt");
        String line = String.join(" ", words);
        Map<String, String> wrote = new LinkedHashMap<>();
        for (Map.Entry<String, String> s : SCENARIOS.entrySet()) {
            String test = s.getKey().replaceFirst("/", "#").replace("/", "");
            if (line.contains("-Dtest=") && !line.contains(test)) {
                continue;
            }
            boolean passes = !s.getKey().startsWith("CheckoutTest") || fixed;
            wrote.put(s.getKey(), passes ? passing(s.getValue()) : s.getValue());
        }
        write(jobDir, wrote, null);
        output.line("[INFO] Tests run: " + wrote.size());
        return wrote.values().stream().anyMatch(j -> j.contains("\"status\": \"failed\"")) ? 1 : 0;
    }

    /** The scenario as it is when it passes: no failure, every step passed. */
    private static String passing(String json) {
        return json.replaceAll("(?s)\"failure\": \\{.*?\"codePath\": \\[\\][^\\n]*\\n", "")
                .replace("\"status\": \"failed\"", "\"status\": \"passed\"");
    }
}
