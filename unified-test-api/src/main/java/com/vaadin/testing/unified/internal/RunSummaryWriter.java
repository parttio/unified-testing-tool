package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.review.ReviewLine;
import com.vaadin.testing.unified.internal.steps.BaseRun;
import com.vaadin.testing.unified.internal.steps.ChangedFiles;
import com.vaadin.testing.unified.internal.steps.RunComparison;
import com.vaadin.testing.unified.internal.steps.ReplayReport;
import com.vaadin.testing.unified.internal.steps.Revision;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import com.vaadin.testing.unified.internal.steps.UserStepsReport;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Writes the run's {@code summary.md}, {@code report.html} and {@code summary.json} to the evidence directory's root
 * and, in GitHub Actions, puts the summary in the job summary. Test Runner-neutral: the JUnit integration calls it at the end of the run.
 * <p>
 * <b>Which files belong to the run.</b> The {@code user-steps.json} under the evidence directory whose
 * {@code startedAt} is not before {@code runStart}. With Surefire's forks every fork rewrites the summary when it
 * ends, from the files of all forks, so the last one to end writes the whole run. Tests the run skipped without
 * running are listed per process in {@code .summary/skipped-<pid>.txt}, since they leave no {@code user-steps.json}.
 * <p>
 * <b>The base run.</b> With "Changed in this PR" and {@code vaadin.testing.user-steps.baseline-dir} set, every
 * {@code user-steps.json} under that directory, at any depth (a downloaded CI artifact keeps the module's path),
 * on this run's Testing Tool.
 *
 * @param settings the run's settings
 * @param workDir where git runs, the project's directory
 * @param runStart when the run started; files from earlier runs are ignored
 * @param env the environment ({@code GITHUB_STEP_SUMMARY}, {@code GITHUB_BASE_REF})
 * @param changedFiles the files changed against a base ref, e.g. {@link ChangedFiles#fromGit}
 * @param revision the code the run tests, e.g. {@link Revision#fromGit}
 * @param log where one-line notes go
 * @param commandLineSettings the {@code vaadin.testing.*} settings the run got as system properties, for
 *        {@code summary.json}, e.g. {@link #commandLineSettings(java.util.Properties)}
 */
public record RunSummaryWriter(Settings settings, Path workDir, Instant runStart, Map<String, String> env,
        Function<String, Optional<ChangedFiles>> changedFiles, Supplier<Optional<Revision>> revision,
        Consumer<String> log, Map<String, String> commandLineSettings) {

    public static final String GITHUB_STEP_SUMMARY = "GITHUB_STEP_SUMMARY";

    /**
     * The {@code vaadin.testing.*} settings among the JVM's system properties: what {@code -D}, Surefire's
     * {@code systemPropertyVariables} or Gradle's {@code systemProperty} gave the run, which a Replay line has to
     * carry since the project's files don't hold them. Blank values count as unset.
     */
    static java.util.Map<String, String> commandLineSettings(java.util.Properties properties) {
        java.util.Map<String, String> settings = new java.util.TreeMap<>();
        for (String name : properties.stringPropertyNames()) {
            String value = properties.getProperty(name);
            if (name.startsWith("vaadin.testing.") && value != null && !value.isBlank()) {
                settings.put(name, value);
            }
        }
        return settings;
    }
    static final String SKIPPED_DIR = ".summary";

    /** Asks git in {@code workDir}, and logs to stderr. */
    public static RunSummaryWriter of(Settings settings, Path workDir, Instant runStart, Map<String, String> env) {
        Consumer<String> log = line -> System.err.println("Unified UI Tests: " + line);
        return new RunSummaryWriter(settings, workDir, runStart, env,
                ref -> ChangedFiles.fromGit(ref, workDir, log), () -> Revision.fromGit(workDir), log,
                commandLineSettings(System.getProperties()));
    }

    /**
     * Writes {@code summary.md}, {@code report.html} and {@code summary.json}, if the run has any Unified UI Test,
     * and appends the summary to the GitHub job summary.
     *
     * @param skippedHere the Unified UI Tests this process skipped without running ({@code class#method})
     * @param processId names this process's list of skipped tests
     * @return the summary written, if any
     */
    public Optional<Path> write(Collection<String> skippedHere, String processId) throws IOException {
        return write(skippedHere, processId, null).map(Written::summary);
    }

    /**
     * Writes as {@link #write(Collection, String)} does, and returns what the build log says after the run (ADR
     * 0041, #1086): the report's link, on every run, then the next To-do with the link to its page, or that there is
     * nothing to do. Empty when the run has no Unified UI Test.
     */
    public List<String> writeForTheLog(Collection<String> skippedHere, String processId) throws IOException {
        return write(skippedHere, processId, null).map(Written::log).orElse(List.of());
    }

    /**
     * Writes a Replay's own {@code summary.md}, {@code report.html} and {@code summary.json}, its evidence directory
     * being this writer's: each opens with what the Replay says about itself.
     *
     * @param replay what the Replay says about itself, from its scenario's {@code user-steps.json}
     * @return what it said; empty when it recorded no scenario
     */
    public Optional<ReplayReport> writeReplay(Function<ScenarioResult, ReplayReport> replay) throws IOException {
        return write(List.of(), "replay", replay).map(Written::replay);
    }

    private record Written(Path summary, ReplayReport replay, List<String> log) {
    }

    /** At most this many characters of a To-do's why are in the build log's line. */
    static final int WHY_IN_LOG = 120;

    /**
     * The build log's lines after a run: {@code Unified Report: file://…/report.html   (open it in a browser)}, then
     * {@code Next to do: 1. Fix a failing test — CheckoutTest › pays: Step 2 fails: … → file://…/report.html#todo=1},
     * or {@code Nothing to do.}
     */
    static List<String> logLines(Path evidenceDir, RunSummary summary) {
        String page = evidenceDir.resolve(UnifiedReport.FILE).toAbsolutePath().normalize().toUri().toString();
        List<String> lines = new ArrayList<>();
        lines.add("Unified Report: " + page + "   (open it in a browser)");
        List<com.vaadin.testing.unified.internal.steps.RunProblems.Problem> all = summary.todos();
        Optional<com.vaadin.testing.unified.internal.steps.RunProblems.Problem> later = all.stream()
                .filter(p -> p.kind().equals("later")).findFirst();
        Optional<com.vaadin.testing.unified.internal.steps.RunProblems.Problem> next = all.stream()
                .filter(p -> !p.kind().equals("later")).findFirst();
        if (next.isPresent()) {
            com.vaadin.testing.unified.internal.steps.RunProblems.Problem p = next.get();
            String why = p.title().replaceAll("\\s*\\R\\s*", " ");
            why = why.length() > WHY_IN_LOG ? why.substring(0, WHY_IN_LOG - 1) + "…" : why;
            lines.add("Next to do: 1. " + p.name() + " — " + p.testInWords() + ": " + why + " → " + page
                    + "#todo=1");
        } else {
            lines.add(later.map(p -> "Nothing to do now. Later: " + Character.toLowerCase(p.title().charAt(0))
                    + p.title().substring(1) + ".").orElse("Nothing to do."));
        }
        return lines;
    }

    private Optional<Written> write(Collection<String> skippedHere, String processId,
            Function<ScenarioResult, ReplayReport> replayOf) throws IOException {
        Path evidenceDir = settings.evidenceDir();
        if (!skippedHere.isEmpty()) {
            Path list = evidenceDir.resolve(SKIPPED_DIR).resolve("skipped-" + processId + ".txt");
            Files.createDirectories(list.getParent());
            Files.writeString(list, String.join("\n", new TreeSet<>(skippedHere)) + "\n", StandardCharsets.UTF_8);
        }
        List<ScenarioResult> scenarios = scenarios(evidenceDir);
        int skipped = skipped(evidenceDir);
        if (scenarios.isEmpty() && skipped == 0) {
            return Optional.empty();
        }
        ChangedFiles changes = settings.userStepsChangedSince(env).flatMap(changedFiles).orElse(null);
        BaseRun base = changes == null ? null : settings.userStepsBaselineDir().map(this::baseRun).orElse(null);
        List<RunComparison> comparisons = settings.userStepsCompareDir().map(dir -> RunComparison.of(
                settings.tool().id(), scenarios, otherRuns(dir), summariesIn(dir))).orElse(List.of());
        Revision tested = revision.get().orElse(null);
        RunSummary summary = new RunSummary(toolName(), scenarios, skipped, changes, base, comparisons, tested);
        ReplayReport replay = replayOf == null || scenarios.isEmpty() ? null : replayOf.apply(scenarios.get(0));
        // a failed CI run says how to review it in a checkout (ADR 0040), in its build tool's form
        String runUrl = replay == null ? ReviewLine.runUrl(env).orElse(null) : null;
        String reviewLine = runUrl == null || summary.failed() == 0 ? null
                : maven(scenarios) ? ReviewLine.line(ReviewLine.version(), runUrl)
                : gradle(scenarios) ? ReviewLine.gradleLine(runUrl) : null;
        String markdown = (replay == null ? "" : "```\n" + String.join("\n", replay.header()) + "\n```\n\n")
                + summary.markdown(replay == null) + (reviewLine == null ? ""
                        : "\n#### Review this run in your checkout\n\n```\n" + reviewLine + "\n```\n"
                                + (reviewLine.startsWith("./gradlew ") ? "\n" + ReviewLine.gradleNote(ReviewLine.version()) + "\n" : ""));
        Path file = evidenceDir.resolve(RunSummary.FILE);
        Files.createDirectories(evidenceDir);
        Files.writeString(file, markdown, StandardCharsets.UTF_8);
        Function<ScenarioResult, List<String>> evidence = s -> evidence(evidenceDir, s);
        // where the module is in the repository, for the Review Server of a downloaded run (ADR 0040)
        String moduleDir = tested == null || replay != null ? null : Revision.moduleDir(workDir).orElse(null);
        String json = new RunSummaryJson(summary, evidence, commandLineSettings, replay, RunSummaryJson::dirInRun,
                moduleDir, runUrl).json();
        Files.writeString(evidenceDir.resolve(RunSummaryJson.FILE), json, StandardCharsets.UTF_8);
        UnifiedReport.write(evidenceDir, json, scenarios);
        String stepSummary = env.get(GITHUB_STEP_SUMMARY);
        if (stepSummary != null && !stepSummary.isBlank() && settings.userStepsGithubSummary()) {
            putInJobSummary(Path.of(stepSummary), key(evidenceDir), markdown);
        }
        if (reviewLine != null) {
            log.accept("review this run in your checkout: " + reviewLine);
        }
        return Optional.of(new Written(file, replay, replay == null ? logLines(evidenceDir, summary) : List.of()));
    }

    /** Whether the run's tests ran with Maven: their Replay lines say so. */
    static boolean maven(List<ScenarioResult> scenarios) {
        return ranWith(scenarios, "mvn ");
    }

    /** Whether the run's tests ran with Gradle: their Replay lines say so. */
    static boolean gradle(List<ScenarioResult> scenarios) {
        return ranWith(scenarios, "./gradlew ");
    }

    private static boolean ranWith(List<ScenarioResult> scenarios, String program) {
        return scenarios.stream().map(ScenarioResult::replay).filter(java.util.Objects::nonNull).findFirst()
                .map(line -> line.startsWith(program)).orElse(false);
    }

        private String toolName() {
        return settings.tool().displayName();
    }

    /** The run's {@code user-steps.json}: {@code <evidence-dir>/<class>/<method>/}, started in this run. */
    private List<ScenarioResult> scenarios(Path evidenceDir) throws IOException {
        if (!Files.isDirectory(evidenceDir)) {
            return List.of();
        }
        List<Path> files;
        try (Stream<Path> walk = Files.walk(evidenceDir, 3)) {
            files = walk.filter(p -> p.getFileName().toString().equals(UserStepsReport.JSON_FILE))
                    .filter(p -> evidenceDir.relativize(p).getNameCount() == 3).sorted().toList();
        }
        List<ScenarioResult> scenarios = new ArrayList<>();
        for (Path json : files) {
            String evidencePath = (evidenceDir.resolve(evidenceDir.relativize(json.getParent())).toString() + "/")
                    .replace('\\', '/');
            try {
                ScenarioResult scenario = ScenarioResult.parse(Files.readString(json, StandardCharsets.UTF_8),
                        evidencePath);
                if (!scenario.startedAt().isBefore(runStart)) {
                    scenarios.add(scenario);
                }
            } catch (IOException | RuntimeException e) {
                log.accept("left out of " + RunSummary.FILE + ", unreadable: " + json + " (" + e.getMessage() + ")");
            }
        }
        return scenarios;
    }

    /** Every readable {@code user-steps.json} under {@code dir}, at any depth; {@code what} names the run in the log. */
    private List<ScenarioResult> runIn(Path dir, String what) {
        List<ScenarioResult> scenarios = new ArrayList<>();
        if (Files.isDirectory(dir)) {
            List<Path> files;
            try (Stream<Path> walk = Files.walk(dir)) {
                files = walk.filter(p -> p.getFileName().toString().equals(UserStepsReport.JSON_FILE)).sorted()
                        .toList();
            } catch (IOException | RuntimeException e) {
                files = List.of();
                log.accept(what + " could not be read: " + dir + " (" + e.getMessage() + ")");
            }
            for (Path json : files) {
                String evidencePath = (json.getParent().toString() + "/").replace('\\', '/');
                try {
                    scenarios.add(ScenarioResult.parse(Files.readString(json, StandardCharsets.UTF_8), evidencePath));
                } catch (IOException | RuntimeException e) {
                    log.accept("left out of " + what + ", unreadable: " + json + " (" + e.getMessage() + ")");
                }
            }
        }
        return scenarios;
    }

    /** The scenarios under {@code dir} that ran on another Testing Tool than this run's; says so when there is none. */
    private List<ScenarioResult> otherRuns(Path dir) {
        List<ScenarioResult> others = runIn(dir, "the run to compare with").stream()
                .filter(s -> s.tool() != null && !s.tool().equalsIgnoreCase(settings.tool().id())).toList();
        if (others.isEmpty()) {
            log.accept("no run on another Testing Tool in " + dir + " to compare with");
        }
        return others;
    }

    /** The {@code summary.json} files under {@code dir}, at any depth: which run each is of. Unreadable ones are left out. */
    private List<Revision.OfRun> summariesIn(Path dir) {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        List<Revision.OfRun> runs = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(dir)) {
            for (Path file : walk.filter(p -> p.getFileName().toString().equals(RunSummaryJson.FILE)).sorted().toList()) {
                try {
                    Revision.read(Files.readString(file, StandardCharsets.UTF_8)).ifPresent(runs::add);
                } catch (IOException | RuntimeException e) {
                    // an unreadable summary says nothing about the run's commit
                }
            }
        } catch (IOException | RuntimeException e) {
            return List.of();
        }
        return runs;
    }

    /** The base run's scenarios under {@code dir} on this run's Testing Tool; none when it has no readable one. */
    private BaseRun baseRun(Path dir) {
        List<ScenarioResult> scenarios = runIn(dir, "the base run");
        BaseRun base = BaseRun.of(scenarios, settings.tool().id());
        if (base.isEmpty()) {
            log.accept("no base run in " + dir + " to compare User Steps with");
        }
        return base;
    }

    private boolean isFromThisRun(Path file) {
        try {
            return !Files.getLastModifiedTime(file).toInstant().isBefore(runStart);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * A scenario's failure evidence, then its Playwright trace and, in a Replay, its network requests, if this run
     * kept them.
     */
    private List<String> evidence(Path evidenceDir, ScenarioResult scenario) {
        List<String> files = new ArrayList<>(failureEvidence(evidenceDir, scenario));
        Path scenarioDir = Path.of(scenario.evidencePath());
        for (String recording : List.of("trace.zip", UnifiedReport.NETWORK_FILE)) {
            Path file = scenarioDir.resolve(recording);
            if (Files.isRegularFile(file) && isFromThisRun(file)) {
                files.add(evidenceDir.relativize(file).toString().replace('\\', '/'));
            }
        }
        return files;
    }

    /**
     * A failed scenario's failure evidence, as its {@code user-steps.json} names it ({@code failure.evidence}, in
     * the test's evidence directory), as paths relative to the evidence directory; files that are gone are left out.
     */
    static List<String> failureEvidence(Path evidenceDir, ScenarioResult scenario) {
        if (!scenario.failed() || scenario.failure() == null
                || !(scenario.failure().get("evidence") instanceof List<?> names)) {
            return List.of();
        }
        Path scenarioDir = Path.of(scenario.evidencePath());
        return names.stream().filter(String.class::isInstance).map(String.class::cast).map(scenarioDir::resolve)
                .filter(Files::isRegularFile)
                .map(f -> evidenceDir.toAbsolutePath().normalize().relativize(f.toAbsolutePath().normalize())
                        .toString().replace('\\', '/'))
                .toList();
    }

    /** The tests skipped without running, listed by this run's processes. */
    private int skipped(Path evidenceDir) throws IOException {
        Path dir = evidenceDir.resolve(SKIPPED_DIR);
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        TreeSet<String> tests = new TreeSet<>();
        try (Stream<Path> lists = Files.list(dir)) {
            for (Path list : lists.filter(p -> p.getFileName().toString().startsWith("skipped-")).toList()) {
                if (!Files.getLastModifiedTime(list).toInstant().isBefore(runStart)) {
                    Files.readAllLines(list, StandardCharsets.UTF_8).stream().filter(l -> !l.isBlank())
                            .forEach(tests::add);
                }
            }
        }
        return tests.size();
    }

    /** Names the run's block in the job summary: one per evidence directory and run. */
    private String key(Path evidenceDir) {
        String id = evidenceDir.toAbsolutePath().normalize() + "@" + runStart;
        return Integer.toHexString(id.hashCode());
    }

    /**
     * Appends the summary to the job summary file, or replaces the block an earlier fork of the same run put
     * there. Locked, since forks may end together.
     */
    static void putInJobSummary(Path file, String key, String markdown) throws IOException {
        String start = "<!-- unified-ui-tests " + key + " -->\n";
        String end = "<!-- /unified-ui-tests " + key + " -->\n";
        String block = start + markdown + end;
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.READ,
                StandardOpenOption.WRITE); FileLock lock = channel.lock()) {
            ByteBuffer buffer = ByteBuffer.allocate((int) channel.size());
            while (buffer.hasRemaining() && channel.read(buffer, buffer.position()) >= 0) {
                // read it all
            }
            String content = new String(buffer.array(), StandardCharsets.UTF_8);
            int from = content.indexOf(start);
            int to = from < 0 ? -1 : content.indexOf(end, from);
            String updated;
            if (from >= 0 && to >= 0) {
                updated = content.substring(0, from) + block + content.substring(to + end.length());
            } else {
                String separator = content.isEmpty() || content.endsWith("\n\n") ? ""
                        : content.endsWith("\n") ? "\n" : "\n\n";
                updated = content + separator + block;
            }
            byte[] bytes = updated.getBytes(StandardCharsets.UTF_8);
            channel.truncate(0);
            channel.write(ByteBuffer.wrap(bytes), 0);
        }
    }

    /**
     * When the run started. In a Surefire fork, the Maven JVM that started the forks (Surefire may start them
     * through a shell), so every fork reads the files of all forks of this run; otherwise this JVM.
     */
    public static Instant currentRunStart() {
        Instant jvmStart = Instant.ofEpochMilli(java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime());
        boolean surefireFork = System.getProperty("surefire.real.class.path") != null
                || System.getProperty("surefire.test.class.path") != null;
        if (!surefireFork) {
            return jvmStart;
        }
        Optional<ProcessHandle> ancestor = ProcessHandle.current().parent();
        for (int level = 0; level < 3 && ancestor.isPresent(); level++) {
            ProcessHandle.Info info = ancestor.get().info();
            boolean java = info.command().map(c -> Path.of(c).getFileName().toString().startsWith("java"))
                    .orElse(false);
            if (java) {
                return info.startInstant().filter(start -> start.isBefore(jvmStart)).orElse(jvmStart);
            }
            ancestor = ancestor.get().parent();
        }
        return jvmStart;
    }
}
