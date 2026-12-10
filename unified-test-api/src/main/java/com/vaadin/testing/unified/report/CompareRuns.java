package com.vaadin.testing.unified.report;

import com.vaadin.testing.unified.internal.BuildOutput;
import com.vaadin.testing.unified.internal.report.UnifiedReport;

import com.vaadin.testing.unified.internal.steps.ComparedProblems;
import com.vaadin.testing.unified.internal.steps.Revision;
import com.vaadin.testing.unified.internal.steps.RunProblems;
import com.vaadin.testing.unified.internal.steps.RunComparison;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.RunsComparedJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import com.vaadin.testing.unified.internal.steps.UserStepsReport;
import com.vaadin.testing.unified.internal.steps.ViewportComparison;
import com.vaadin.testing.unified.internal.steps.ViewportComparisonReport;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Compares runs of the same Unified UI Tests on different Testing Tools after they have ended, from their evidence
 * directories: for CI, where each Testing Tool has a job of its own and none has another's evidence while it runs.
 *
 * <pre>
 * java -cp unified-test-api.jar com.vaadin.testing.unified.report.CompareRuns [--out &lt;dir&gt;] &lt;evidence dir&gt; ...
 * </pre>
 *
 * Every {@code user-steps.json} under the directories is read, at any depth, and sorted by its Testing Tool. Each
 * Testing Tool is compared with the reference: a Vaadin 8 run when there is one, making each section a Parity Check
 * of the migrated application (ADR 0035); else Browserless when it is there, since it is the run a developer
 * repeats; else the first by name. The comparison is the one a run makes with
 * {@code vaadin.testing.user-steps.compare-dir} (spec chapter 12): the scenarios that pass on one and fail on the
 * other, those that take different User Steps and where they part, and whether both runs tested the same code.
 * <p>
 * A Testing Tool run at several Viewports is also compared Viewport by Viewport, with the widest (ADR 0011): its
 * {@code viewport-comparison.json} goes into {@code --out <dir>} ({@code target/runs-compared} without it), and
 * the Testing Tools are compared at their widest Viewport.
 * <p>
 * The comparison is written into {@code --out <dir>} as a Unified Report (ADR 0039, #1035): {@code report.html}
 * opens on the runs' problems (#1057), the scenarios that differ and what the Viewports lose, by view, with every
 * scenario of every run and a Compare view per comparison behind them, each scenario's evidence read from its run's
 * directory, where it stays. Its {@code summary.json} holds the runs and their problems.
 * <p>
 * It prints Markdown, and appends it to the GitHub job summary when {@code GITHUB_STEP_SUMMARY} is set. It reports:
 * the exit code is 0 whatever the runs say, and 2 when there is nothing to compare: neither two Testing Tools nor
 * one at two Viewports.
 */
public final class CompareRuns {
    private CompareRuns() {}

    /** Where the comparison's report goes without {@code --out}. */
    static final Path DEFAULT_OUT = Path.of("target/runs-compared");

    public static void main(String[] args) throws IOException {
        List<String> rest = new ArrayList<>(List.of(args));
        Path outDir = DEFAULT_OUT;
        int out = rest.indexOf("--out");
        if (out >= 0 && out + 1 < rest.size()) {
            outDir = Path.of(rest.get(out + 1));
            rest.remove(out + 1);
            rest.remove(out);
        }
        if (rest.isEmpty()) {
            System.err.println("Usage: CompareRuns [--out <dir>] <evidence dir> <evidence dir> ...");
            System.exit(2);
        }
        // UTF-8 whatever the machine's default is: the output has “quotes” and is read by tools
        int status = run(rest.stream().map(Path::of).toList(), outDir, System.getenv("GITHUB_STEP_SUMMARY"),
                BuildOutput.stdout(), System.err);
        System.exit(status);
    }

    /**
     * @param directories the runs' evidence directories; one that doesn't exist is said and left out
     * @param stepSummary the file of the GitHub job summary, or null
     * @return the exit code
     */
    static int run(List<Path> directories, String stepSummary, PrintStream out, PrintStream log) throws IOException {
        return run(directories, DEFAULT_OUT, stepSummary, out, log);
    }

    /**
     * {@link #run(List, String, PrintStream, PrintStream)}, writing a Viewport Comparison's page and JSON into
     * {@code outDir}.
     */
    static int run(List<Path> directories, Path outDir, String stepSummary, PrintStream out, PrintStream log)
            throws IOException {
        Map<String, List<ScenarioResult>> byTool = new TreeMap<>();
        List<Revision.OfRun> runs = new ArrayList<>();
        for (Path directory : directories) {
            if (!Files.isDirectory(directory)) {
                log.println("No evidence in " + directory + ": left out");
                continue;
            }
            List<Path> files;
            try (Stream<Path> walk = Files.walk(directory)) {
                files = walk.filter(Files::isRegularFile).sorted().toList();
            }
            for (Path file : files) {
                String name = file.getFileName().toString();
                try {
                    if (name.equals(UserStepsReport.JSON_FILE)) {
                        ScenarioResult scenario = ScenarioResult.parse(Files.readString(file, StandardCharsets.UTF_8),
                                (file.getParent() + "/").replace('\\', '/'));
                        if (scenario.tool() != null) {
                            byTool.computeIfAbsent(scenario.tool().toLowerCase(Locale.ROOT), t -> new ArrayList<>())
                                    .add(scenario);
                        }
                    } else if (name.equals(RunSummaryJson.FILE)) {
                        Revision.read(Files.readString(file, StandardCharsets.UTF_8)).ifPresent(runs::add);
                    }
                } catch (IOException | RuntimeException e) {
                    log.println("Left out, unreadable: " + file + " (" + e.getMessage() + ")");
                }
            }
        }
        StringBuilder md = new StringBuilder();
        // every run, every Viewport: the report opens any of them, while the Testing Tools compare at the widest
        Map<String, List<ScenarioResult>> allByTool = new TreeMap<>(byTool);
        List<String> viewportComparisons = new ArrayList<>();
        List<ViewportComparison> byViewport = new ArrayList<>();
        // a Testing Tool run at several Viewports: a Viewport Comparison (ADR 0011)
        for (Map.Entry<String, List<ScenarioResult>> tool : byTool.entrySet()) {
            ViewportComparison comparison = ViewportComparison.of(tool.getKey(), tool.getValue());
            if (comparison.sizes().size() >= 2) {
                md.append(md.length() == 0 ? "" : "\n").append(ViewportComparisonReport.markdown(comparison));
                String json = ViewportComparisonReport.json(comparison, outDir);
                viewportComparisons.add(json);
                byViewport.add(comparison);
                Files.createDirectories(outDir);
                Files.writeString(outDir.resolve(ViewportComparisonReport.JSON_FILE), json, StandardCharsets.UTF_8);
                tool.setValue(atWidest(tool.getValue()));
            }
        }
        if (byTool.size() < 2 && md.length() == 0) {
            log.println("Nothing to compare: " + (byTool.isEmpty() ? "no user-steps.json found"
                    : "only " + byTool.keySet().iterator().next() + " ran, at one Viewport") + " in " + directories);
            return 2;
        }
        // a Vaadin 8 run is the reference of a Parity Check: the migrated application compared with the old (ADR 0035)
        String reference = byTool.containsKey(RunComparison.VAADIN_8) ? RunComparison.VAADIN_8
                : byTool.containsKey("browserless") ? "browserless" : byTool.keySet().iterator().next();
        Map<String, List<RunComparison>> comparisons = new LinkedHashMap<>();
        if (byTool.size() >= 2) {
            md.append(md.length() == 0 ? "" : "\n").append("### Unified UI Tests · Testing Tools compared\n");
            for (Map.Entry<String, List<ScenarioResult>> tool : byTool.entrySet()) {
                if (tool.getKey().equals(reference)) {
                    continue;
                }
                List<RunComparison> comparison = RunComparison.of(tool.getKey(), tool.getValue(),
                        byTool.get(reference), runs);
                comparisons.put(tool.getKey(), comparison);
                // the comparison's words are this run's, so each Testing Tool is "this run" in its own section
                RunSummary summary = new RunSummary(shown(tool.getKey()), tool.getValue(), 0, null, null, comparison,
                        revision(runs, tool.getKey()));
                md.append(summary.comparisonsMarkdown().replace("#### Compared with " + shown(reference),
                        "#### " + shown(tool.getKey()) + " compared with " + shown(reference)));
            }
        }
        Path page = report(allByTool, comparisons, reference, runs, viewportComparisons, byViewport, outDir);
        out.print(md);
        appendToSummary(stepSummary, md);
        // not in the Markdown: the job summary can't link a file on the runner
        log.println("Compared in the Unified Report: " + page.toAbsolutePath().normalize().toUri()
                + "   (open it in a browser)");
        return 0;
    }

    /**
     * Writes the comparison into {@code outDir} as a Unified Report: every scenario of every run, keyed by its
     * directory from there, each Testing Tool's comparison with the reference, and the Viewport Comparisons.
     *
     * @return its {@code report.html}
     */
    private static Path report(Map<String, List<ScenarioResult>> byTool, Map<String, List<RunComparison>> comparisons,
            String reference, List<Revision.OfRun> runs, List<String> viewportComparisons,
            List<ViewportComparison> byViewport, Path outDir) throws IOException {
        Function<ScenarioResult, String> dirs = s -> ViewportComparisonReport.dir(s.evidencePath(), outDir);
        Function<ScenarioResult, List<String>> evidence = s -> evidence(s, outDir);
        Map<String, String> summaries = new LinkedHashMap<>();
        List<ScenarioResult> all = new ArrayList<>();
        // the reference first: the others are compared with it
        List<String> tools = new ArrayList<>(byTool.keySet());
        tools.remove(reference);
        tools.add(0, reference);
        for (String tool : tools) {
            RunSummary summary = new RunSummary(shown(tool), byTool.get(tool), 0, null, null,
                    comparisons.getOrDefault(tool, List.of()), revision(runs, tool));
            summaries.put(tool, new RunSummaryJson(summary, evidence, Map.of(), null, dirs).json());
            all.addAll(byTool.get(tool));
        }
        Files.createDirectories(outDir);
        List<RunProblems.Problem> problems = problems(all, comparisons, byViewport, dirs, outDir);
        long failed = all.stream().filter(ScenarioResult::failed).count();
        String summary = RunsComparedJson.json(summaries, reference, RunProblems.headline(failed, problems),
                problems.stream().map(p -> p.asJson(dirs)).toList());
        // the comparison's own summary.json: its problems, for an AI Agent as for the page (ADR 0039)
        Files.writeString(outDir.resolve(RunSummaryJson.FILE), summary, StandardCharsets.UTF_8);
        UnifiedReport.write(outDir, summary, all, dirs,
                ",\nviewportComparisons: [" + String.join(",\n", viewportComparisons.stream().map(String::strip)
                        .toList()) + "]");
        return outDir.resolve(UnifiedReport.FILE);
    }

    /**
     * The problems the runs compared open on (#1057): each Testing Tool's differences with the reference, then what
     * each Viewport Comparison finds, then the failures no difference explains, those of every run together, so a
     * test that fails alike on every run is one problem.
     */
    private static List<RunProblems.Problem> problems(List<ScenarioResult> all,
            Map<String, List<RunComparison>> comparisons, List<ViewportComparison> byViewport,
            Function<ScenarioResult, String> dirs, Path outDir) {
        RunProblems.Views views = RunProblems.Views.of(all);
        List<RunProblems.Problem> problems = new ArrayList<>();
        java.util.Set<ScenarioResult> differ = new java.util.HashSet<>();
        comparisons.forEach((tool, list) -> {
            problems.addAll(ComparedProblems.compared(tool, list, views, dirs));
            list.forEach(c -> c.differences().forEach(d -> {
                differ.add(d.here());
                differ.add(d.there());
            }));
        });
        Map<String, ScenarioResult> byPath = new java.util.HashMap<>();
        all.forEach(s -> byPath.putIfAbsent(s.evidencePath(), s));
        for (ViewportComparison vc : byViewport) {
            problems.addAll(ComparedProblems.viewports(vc, byPath::get, views, outDir));
        }
        problems.addAll(RunProblems.failures(all.stream().filter(s -> !differ.contains(s)).toList(), views));
        return problems;
    }

    /**
     * A scenario's evidence files, from {@code outDir}: its failure evidence and its recordings, those still there.
     */
    private static List<String> evidence(ScenarioResult s, Path outDir) {
        Path dir = Path.of(s.evidencePath());
        List<String> names = new ArrayList<>();
        if (s.failed() && s.failure() != null && s.failure().get("evidence") instanceof List<?> listed) {
            listed.stream().filter(String.class::isInstance).map(String.class::cast).forEach(names::add);
        }
        names.add("trace.zip");
        names.add(UnifiedReport.NETWORK_FILE);
        String from = ViewportComparisonReport.dir(s.evidencePath(), outDir);
        return names.stream().distinct().filter(n -> Files.isRegularFile(dir.resolve(n))).map(n -> from + n).toList();
    }

    private static void appendToSummary(String stepSummary, CharSequence md) throws IOException {
        if (stepSummary != null && !stepSummary.isBlank()) {
            Files.writeString(Path.of(stepSummary), md + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        }
    }

    /** A Testing Tool's scenarios at its widest Viewport: what the Testing Tool comparison compares. */
    private static List<ScenarioResult> atWidest(List<ScenarioResult> scenarios) {
        int widest = scenarios.stream().filter(s -> s.viewport() != null && !s.fixedViewport())
                .mapToInt(s -> s.viewport().width()).max().orElse(-1);
        return scenarios.stream().filter(s -> s.viewport() == null || s.fixedViewport() || s.viewport().width() == widest)
                .toList();
    }

    /** What the Testing Tool's run tested, when its summary.json files agree on it; else null. */
    private static Revision revision(List<Revision.OfRun> runs, String tool) {
        List<Revision> revisions = runs.stream().filter(r -> tool.equalsIgnoreCase(r.tool())).map(Revision.OfRun::revision)
                .filter(java.util.Objects::nonNull).distinct().toList();
        return revisions.size() == 1 ? revisions.get(0) : null;
    }

    private static String shown(String tool) {
        return Character.toUpperCase(tool.charAt(0)) + tool.substring(1);
    }
}
