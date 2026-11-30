package com.vaadin.testing.unified.internal.console;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The last run's failed scenarios (#782), which {@code vaadin.testing.replay.failed} replays one after another: read
 * from the {@code summary.json} in the evidence directory, each with the step its Replay line holds before. A
 * failed scenario without a Replay line (it failed before its first step) has nothing to hold before, and is left
 * out.
 * <p>
 * The build runs them in its own order, each a Replay of its own: {@code end} or {@code resume} lets the build go on
 * to the next one, and {@code end all} skips the rest ({@link #endAll}).
 */
public final class FailedScenarios {

    /**
     * One failed scenario of the last run.
     *
     * @param testClass the test class's binary name, {@code demo.EditPersonTest}
     * @param testMethod the test method's name
     * @param invocation the n-th run of a parameterized or repeated test; null otherwise
     * @param step the index its Replay line holds before, {@code 3} or {@code 2.1}
     */
    public record Scenario(String testClass, String testMethod, Integer invocation, String step) {
        @Override
        public String toString() {
            return testClass.substring(testClass.lastIndexOf('.') + 1) + "#" + testMethod
                    + (invocation == null ? "" : "[" + invocation + "]") + " before step " + step;
        }
    }

    /** The file whose presence, written during this build run, skips the remaining failed scenarios. */
    static final String ENDED_ALL = "replay-ended-all";

    private final List<Scenario> scenarios;
    private final String nothingToReplay;

    private FailedScenarios(List<Scenario> scenarios, String nothingToReplay) {
        this.scenarios = List.copyOf(scenarios);
        this.nothingToReplay = nothingToReplay;
    }

    /** What every test of a run reads: one read per {@code summary.json} and version of it, in this JVM. */
    private static final Map<String, FailedScenarios> READ = new ConcurrentHashMap<>();

    /**
     * The failed scenarios in {@code <evidenceDir>/summary.json}; none, with why, when it is missing or can't be
     * read. A Replay doesn't write that file (its report goes into its own directory), so it stays the last run's.
     */
    public static FailedScenarios read(Path evidenceDir) {
        Path file = evidenceDir.resolve(RunSummaryJson.FILE).toAbsolutePath();
        FileTime modified;
        try {
            modified = Files.getLastModifiedTime(file);
        } catch (IOException e) {
            return new FailedScenarios(List.of(), "no " + RunSummaryJson.FILE + " in " + evidenceDir.toAbsolutePath()
                    + ": run the tests first");
        }
        return READ.computeIfAbsent(file + "@" + modified.toMillis(), key -> parse(file));
    }

    private static FailedScenarios parse(Path file) {
        Object root;
        try {
            root = JsonReader.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            return new FailedScenarios(List.of(), file + " can't be read: " + e.getMessage());
        }
        List<Scenario> failed = new ArrayList<>();
        if (root instanceof Map<?, ?> summary && summary.get("scenarios") instanceof List<?> all) {
            for (Object each : all) {
                if (each instanceof Map<?, ?> s && "failed".equals(s.get("status"))
                        && s.get("failure") instanceof Map<?, ?> failure && failure.get("replay") instanceof String line
                        && s.get("testClass") instanceof String testClass
                        && s.get("testMethod") instanceof String testMethod) {
                    Integer invocation = s.get("invocation") instanceof Number n ? Integer.valueOf(n.intValue()) : null;
                    ReplayLine.step(line).ifPresent(
                            step -> failed.add(new Scenario(testClass, testMethod, invocation, step)));
                }
            }
        }
        return new FailedScenarios(failed, failed.isEmpty() ? "the last run has no failed scenario with a Replay line"
                : null);
    }

    private final java.util.concurrent.atomic.AtomicBoolean announced = new java.util.concurrent.atomic.AtomicBoolean();

    /** Says, once in this JVM, which scenarios the run replays, or why none. */
    public void announce(java.io.PrintStream out) {
        if (announced.compareAndSet(false, true)) {
            out.println(nothingToReplay != null
                    ? "Replay of the last run's failed scenarios: nothing to replay, " + nothingToReplay
                    : "Replay of the last run's " + scenarios.size() + " failed scenario" + (scenarios.size() == 1 ? "" : "s")
                            + ", one after another: " + String.join(", ", scenarios.stream().map(Scenario::toString).toList())
                            + ". end or resume goes on to the next one; end all skips the rest");
            out.flush();
        }
    }

    /** The failed scenarios, in the order of the summary. */
    public List<Scenario> scenarios() {
        return scenarios;
    }

    /** Why there is nothing to replay; empty when there is. */
    public Optional<String> nothingToReplay() {
        return Optional.ofNullable(nothingToReplay);
    }

    /** The step the scenario holds before; empty when it isn't a failed scenario of the last run. */
    public Optional<String> step(String testClass, String testMethod, Integer invocation) {
        return scenarios.stream()
                .filter(s -> s.testClass().equals(testClass) && s.testMethod().equals(testMethod)
                        && Objects.equals(s.invocation(), invocation))
                .map(Scenario::step).findFirst();
    }

    /** Whether a failed scenario is in the class, or in a class nested in it. */
    public boolean inClass(String testClass) {
        return scenarios.stream().anyMatch(s -> s.testClass().equals(testClass)
                || s.testClass().startsWith(testClass + "$"));
    }

    /** Whether a failed scenario is the method, or one of its invocations. */
    public boolean inMethod(String testClass, String testMethod) {
        return scenarios.stream().anyMatch(s -> s.testClass().equals(testClass) && s.testMethod().equals(testMethod));
    }

    // ---------------------------------------------------------------- end all

    /**
     * Skips the remaining failed scenarios of this build run, in this test JVM and the ones after it (Surefire's,
     * then Failsafe's): a file in the evidence directory's {@code replay/} folder.
     */
    public static void endAll(Path evidenceDir) {
        Path file = evidenceDir.resolve(com.vaadin.testing.unified.internal.TestLifecycle.REPLAY_DIR).resolve(ENDED_ALL);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, Instant.now().toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("The end of the Replay could not be written to " + file + ": " + e);
        }
    }

    /** Whether {@code end all} was sent during the build run that started at {@code runStart}. */
    public static boolean endedAll(Path evidenceDir, Instant runStart) {
        Path file = evidenceDir.resolve(com.vaadin.testing.unified.internal.TestLifecycle.REPLAY_DIR).resolve(ENDED_ALL);
        try {
            return Files.getLastModifiedTime(file).toInstant().isAfter(runStart);
        } catch (IOException e) {
            return false;
        }
    }
}
