package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/** What the fixtures of the Unified Report's tests share: a checkout's git, and a run's evidence as a run writes it. */
final class RunEvidence {

    private RunEvidence() {
    }

    /** Runs git on the checkout, with fixed dates, so a commit's hash is the same on every run. */
    static String git(Path project, String... args) throws IOException, InterruptedException {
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

    /** Commits everything in the checkout as its first commit, and returns its hash. */
    static String commitAll(Path project) throws IOException, InterruptedException {
        git(project, "init", "-q");
        git(project, "add", ".");
        git(project, "-c", "user.name=Unified", "-c", "user.email=unified@example.com", "commit", "-q", "-m",
                "The run's code");
        return git(project, "rev-parse", "HEAD").strip();
    }

    /** A run's evidence, as a run writes it: each scenario's user-steps.json, summary.json and report.html. */
    static void write(Path dir, Map<String, String> scenarios, String commit) throws IOException {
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

    /** The scenario as it is when it passes: no failure, every step passed. */
    static String passing(String json) {
        return json.replaceAll("(?s)\"failure\": \\{.*?\"codePath\": \\[\\][^\\n]*\\n", "")
                .replace("\"status\": \"failed\"", "\"status\": \"passed\"");
    }

    /** Deletes a directory and everything in it; what can't be deleted is left to the system. */
    static void delete(Path dir) {
        try (Stream<Path> files = Files.walk(dir)) {
            files.sorted(Comparator.reverseOrder()).forEach(f -> f.toFile().delete());
        } catch (IOException e) {
            // a temporary directory: the system cleans it up
        }
    }
}
