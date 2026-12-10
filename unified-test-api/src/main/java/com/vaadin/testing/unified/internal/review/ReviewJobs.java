package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The Review Server's jobs (ADR 0040): one at a time, since two builds in one module write the same {@code target/};
 * another waits, and says what for. Each job writes into a directory of its own under the review's, numbered in
 * order: its evidence ({@code -Dvaadin.testing.evidence-dir}), its build's output ({@value #LOG}), and the result of
 * each scenario it ran, read from that evidence's {@code summary.json} once it ends.
 */
public final class ReviewJobs {

    /** The build's output, in the job's directory. */
    public static final String LOG = "build.log";
    /** The last lines of a job's output it keeps in memory, for the page. */
    static final int TAIL = 200;

    /** Starts a command: a process, or in tests anything that ends with an exit code. */
    public interface Launcher {
        /** Runs the command in {@code dir}, its output into {@code output}, and returns its exit code. */
        int run(List<String> words, Path dir, Output output) throws IOException, InterruptedException;
    }

    /** Where a job's output goes, line by line. */
    public interface Output {
        void line(String line);
    }

    /** The job's state: {@code queued}, {@code running}, {@code passed}, {@code failed} (its build), or {@code error}. */
    public static final class Job {
        final int id;
        final ReviewCommands.Command command;
        final Path dir;
        final Instant queued = Instant.now();
        volatile String state = "queued";
        volatile Instant started;
        volatile Instant ended;
        volatile Integer exitCode;
        volatile String error;
        /** Each scenario's result, by evidence directory, from the job's {@code summary.json}. */
        volatile Map<String, String> results = Map.of();
        final Deque<String> tail = new ArrayDeque<>();

        Job(int id, ReviewCommands.Command command, Path dir) {
            this.id = id;
            this.command = command;
            this.dir = dir;
        }

        public int id() {
            return id;
        }

        public String state() {
            return state;
        }

        public Map<String, String> results() {
            return results;
        }

        public ReviewCommands.Command command() {
            return command;
        }

        public Path dir() {
            return dir;
        }

        synchronized List<String> tail() {
            return List.copyOf(tail);
        }

        synchronized void add(String line) {
            tail.addLast(line);
            while (tail.size() > TAIL) {
                tail.removeFirst();
            }
        }

        boolean done() {
            return !state.equals("queued") && !state.equals("running");
        }
    }

    private final Path jobsDir;
    private final Path workingDir;
    private final Launcher launcher;
    private final ReviewCommands commands;
    private final Path evidence;
    private final List<Job> jobs = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "unified-review-jobs");
        t.setDaemon(true);
        return t;
    });

    /**
     * @param jobsDir where each job gets its directory
     * @param workingDir where the commands run: the module
     * @param evidence the run's evidence the review started from, which no job writes to
     */
    public ReviewJobs(Path jobsDir, Path workingDir, ReviewCommands commands, Path evidence, Launcher launcher) {
        this.jobsDir = jobsDir;
        this.workingDir = workingDir;
        this.commands = commands;
        this.evidence = evidence;
        this.launcher = launcher;
    }

    /**
     * Queues an action: its command is built now, from the run's data, and runs when every job before it has ended.
     *
     * @throws IllegalArgumentException when the run has no such scenario, step or line
     */
    public synchronized Job submit(String action, String scenario, String step) throws IOException {
        int id = jobs.size() + 1;
        Path dir = jobsDir.resolve(id + "-" + action + (scenario == null || scenario.isBlank() ? "" : "-" + slug(scenario)));
        ReviewCommands.Command command = commands.command(action, scenario, step, dir);
        Files.createDirectories(dir);
        commands.prepare(command, dir, evidence);
        Job job = new Job(id, command, dir);
        jobs.add(job);
        executor.submit(() -> run(job));
        return job;
    }

    public synchronized List<Job> jobs() {
        return List.copyOf(jobs);
    }

    public synchronized Job job(int id) {
        return id >= 1 && id <= jobs.size() ? jobs.get(id - 1) : null;
    }

    /** The job running now; null when none is. */
    public synchronized Job running() {
        return jobs.stream().filter(j -> j.state.equals("running")).findFirst().orElse(null);
    }

    /** Why a queued job waits: the job before it, still running; null when it doesn't. */
    public synchronized String waitingFor(Job job) {
        if (!job.state.equals("queued")) {
            return null;
        }
        Job running = running();
        return running == job ? null : running == null ? "the job before it is starting"
                : "job " + running.id + " (" + running.command.action() + ") is running; one job at a time, since two builds in one module write the same target/";
    }

    public boolean busy() {
        return jobs().stream().anyMatch(j -> !j.done());
    }

    /** Stops taking jobs; a running one is left to end. */
    public void shutdown() {
        executor.shutdownNow();
    }

    private void run(Job job) {
        job.started = Instant.now();
        job.state = "running";
        try (Writer log = Files.newBufferedWriter(job.dir.resolve(LOG), StandardCharsets.UTF_8)) {
            writeLine(log, "$ " + job.command.line());
            job.add("$ " + job.command.line());
            int exit = launcher.run(job.command.words(), workingDir, line -> {
                job.add(line);
                writeLine(log, line);
            });
            job.exitCode = exit;
            job.results = results(job);
            job.state = exit == 0 ? "passed" : "failed";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            job.state = "error";
            job.error = "stopped";
        } catch (IOException | RuntimeException e) {
            job.state = "error";
            job.error = String.valueOf(e.getMessage());
        } finally {
            job.ended = Instant.now();
        }
    }

    private static void writeLine(Writer log, String line) {
        try {
            log.write(line);
            log.write('\n');
            log.flush();
        } catch (IOException e) {
            // the log is a copy of the output the page shows
        }
    }

    /** Each scenario's status, from the {@code summary.json} the job's tests wrote; empty when they wrote none. */
    static Map<String, String> results(Job job) {
        Path summary = job.dir.resolve("summary.json");
        Map<String, String> out = new LinkedHashMap<>();
        if (!job.command.test() || !Files.isRegularFile(summary)) {
            return out;
        }
        try {
            if (JsonReader.parse(Files.readString(summary, StandardCharsets.UTF_8)) instanceof Map<?, ?> m
                    && m.get("scenarios") instanceof List<?> list) {
                for (Object o : list) {
                    if (o instanceof Map<?, ?> s && s.get("evidenceDir") instanceof String dir && s.get("status") instanceof String st) {
                        out.put(dir, st);
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            // a summary.json cut short: no result read
        }
        return out;
    }

    /** {@code ProfileViewTest/savesName/} as a directory name: {@code ProfileViewTest.savesName}. */
    static String slug(String scenario) {
        String s = scenario.replaceAll("/+$", "").replace('/', '.').replace(',', '+');
        s = s.replaceAll("[^A-Za-z0-9._+$-]", "_");
        return s.length() > 80 ? s.substring(0, 80) : s;
    }

    /** Runs a command as a process, its output and errors merged, line by line. */
    public static final Launcher PROCESS = (words, dir, output) -> {
        ProcessBuilder pb = new ProcessBuilder(words).directory(dir.toFile()).redirectErrorStream(true);
        Process process = pb.start();
        process.getOutputStream().close();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) {
                output.line(line);
            }
        } catch (IOException e) {
            output.line("(the build's output was cut: " + e.getMessage().toLowerCase(Locale.ROOT) + ")");
        }
        try {
            return process.waitFor();
        } catch (InterruptedException e) {
            process.destroy();
            throw e;
        }
    };
}
