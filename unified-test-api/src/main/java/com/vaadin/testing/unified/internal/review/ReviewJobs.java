package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.WorkingTree;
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
import java.util.Optional;
import java.util.function.Function;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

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
        Instant queued = Instant.now();
        volatile String state = "queued";
        volatile Instant started;
        volatile Instant ended;
        volatile Integer exitCode;
        volatile String error;
        /** Each scenario's result, by evidence directory, from the job's {@code summary.json}. */
        volatile Map<String, String> results = Map.of();
        final Deque<String> tail = new ArrayDeque<>();
        /**
         * The To-dos each scenario is in, in the job's own evidence (#1068): by evidence directory, each To-do's
         * {@code kind}, {@code title}, {@code views} and {@code everyView}, as its {@code summary.json} has them; a
         * scenario in none has an empty list. Null when its {@code summary.json} doesn't say (none, or one written
         * before a run had To-dos).
         */
        volatile Map<String, List<Map<String, Object>>> todos;
        /** The working tree when it started; null before, or without git. */
        volatile WorkingTree tree;
        /**
         * The To-do of the base the page asked from (#1085), numbered from 1 as the report numbers it; null when it
         * didn't say.
         */
        volatile Integer todo;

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
    private final ReviewSession session;
    private final Function<Path, Optional<WorkingTree>> trees;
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
    public ReviewJobs(Path jobsDir, Path workingDir, ReviewCommands commands, Path evidence, Launcher launcher)
            throws IOException {
        this(new ReviewSession(jobsDir, evidence), workingDir, commands, launcher, WorkingTree::of);
    }

    /**
     * Resumes the session's jobs, if it has any: a job the last review left unended is an error.
     *
     * @param trees the working tree in a directory, as git says
     */
    ReviewJobs(ReviewSession session, Path workingDir, ReviewCommands commands, Launcher launcher,
            Function<Path, Optional<WorkingTree>> trees) {
        this.session = session;
        this.jobsDir = session.dir();
        this.workingDir = workingDir;
        this.commands = commands;
        this.evidence = session.baseDir();
        this.launcher = launcher;
        this.trees = trees;
        for (Map<String, Object> saved : session.savedJobs()) {
            Job job = restore(saved);
            if (job != null) {
                jobs.add(job);
            }
        }
    }

    public ReviewSession session() {
        return session;
    }

    /** A job as {@code session.json} has it. */
    private Job restore(Map<String, Object> m) {
        if (!(m.get("id") instanceof Number id) || !(m.get("action") instanceof String action)
                || !(m.get("dir") instanceof String dir) || id.intValue() != jobs.size() + 1) {
            return null;
        }
        List<String> scenarios = m.get("scenarios") instanceof List<?> l ? l.stream().map(String::valueOf).toList() : List.of();
        ReviewCommands.Command command = new ReviewCommands.Command(action, String.valueOf(m.get("command")), List.of(),
                scenarios, !Boolean.FALSE.equals(m.get("test")));
        Job job = new Job(id.intValue(), command, jobsDir.resolve(dir));
        job.queued = instant(m.get("queuedAt"), job.queued);
        job.todo = m.get("todo") instanceof Number n && n.intValue() > 0 ? n.intValue() : null;
        job.started = instant(m.get("startedAt"), null);
        job.ended = instant(m.get("endedAt"), null);
        job.exitCode = m.get("exitCode") instanceof Number n ? n.intValue() : null;
        job.error = m.get("error") instanceof String e ? e : null;
        String state = m.get("state") instanceof String st ? st : "error";
        if (state.equals("queued") || state.equals("running")) {
            state = "error";
            job.error = "the review ended before it did";
        }
        job.state = state;
        if (m.get("results") instanceof Map<?, ?> r) {
            Map<String, String> results = new LinkedHashMap<>();
            r.forEach((k, v) -> results.put(String.valueOf(k), String.valueOf(v)));
            job.results = results;
        }
        if (m.get("todos") instanceof Map<?, ?> p) {
            job.todos = todosOf(p);
        }
        if (m.get("workingTree") instanceof Map<?, ?> t && t.get("commit") instanceof String commit) {
            Map<String, String> files = new LinkedHashMap<>();
            if (t.get("files") instanceof Map<?, ?> f) {
                f.forEach((k, v) -> files.put(String.valueOf(k), String.valueOf(v)));
            }
            job.tree = new WorkingTree(commit, t.get("uncommittedChanges") instanceof String u ? u : null, files);
        }
        return job;
    }

    private static Instant instant(Object value, Instant otherwise) {
        try {
            return value instanceof String s ? Instant.parse(s) : otherwise;
        } catch (RuntimeException e) {
            return otherwise;
        }
    }

    /** Writes the session's record; a record that can't be written leaves the jobs running. */
    private void save() {
        try {
            session.save(jobs());
        } catch (IOException | RuntimeException e) {
            System.err.println("Unified UI Tests: the Review Session could not be saved: " + e.getMessage());
        }
    }

    /**
     * Queues an action: its command is built now, from the run's data, and runs when every job before it has ended.
     *
     * @throws IllegalArgumentException when the run has no such scenario, step or line
     */
    public synchronized Job submit(String action, String scenario, String step) throws IOException {
        return submit(action, scenario, step, null);
    }

    /**
     * Queues an action; {@code apply-patch} names its patch, a file of the review's {@value #DIAGNOSES} directory.
     *
     * @throws IllegalArgumentException when the run has no such scenario, step or line, or no such patch
     */
    public synchronized Job submit(String action, String scenario, String step, String patch) throws IOException {
        return submit(action, scenario, step, patch, null);
    }

    /**
     * Queues an action, as {@link #submit(String, String, String, String)}, for a To-do of the base: the page names it
     * (#1085), and the job's report is a page of that To-do.
     *
     * @param todo the To-do, numbered from 1; null for none
     */
    public synchronized Job submit(String action, String scenario, String step, String patch, Integer todo)
            throws IOException {
        int id = jobs.size() + 1;
        Path dir = jobsDir.resolve(id + "-" + action + (scenario == null || scenario.isBlank() ? "" : "-" + slug(scenario)));
        ReviewCommands.Command command;
        if ("apply-patch".equals(action)) {
            // read once: what is checked is what is applied, whatever happens to the file after the click
            return submitPatch(Files.readString(patch(patch), StandardCharsets.UTF_8), scenario);
        } else {
            command = commands.command(action, scenario, step, dir);
            Files.createDirectories(dir);
            commands.prepare(command, dir, evidence);
        }
        Job job = new Job(id, command, dir);
        job.todo = todo != null && todo > 0 ? todo : null;
        jobs.add(job);
        save();
        executor.submit(() -> run(job));
        return job;
    }

    /**
     * Queues {@code apply-patch} of a patch's text: a patch file's, or a Test Diagnosis option's, read once when the
     * person clicked. The job keeps it as {@code change.patch}.
     *
     * @throws IllegalArgumentException when the patch changes a file outside the checkout, or there is no checkout
     */
    public synchronized Job submitPatch(String text, String scenario) throws IOException {
        int id = jobs.size() + 1;
        Path dir = jobsDir.resolve(id + "-apply-patch" + (scenario == null || scenario.isBlank() ? "" : "-" + slug(scenario)));
        ReviewCommands.Command command = commands.applyPatch(text, scenario, dir);
        Files.createDirectories(dir);
        Files.writeString(dir.resolve(ReviewCommands.PATCH_FILE), text, StandardCharsets.UTF_8);
        Job job = new Job(id, command, dir);
        jobs.add(job);
        save();
        executor.submit(() -> run(job));
        return job;
    }

    /** Where the review keeps the Test Diagnoses and their patches, beside the session. */
    public static final String DIAGNOSES = "diagnoses";

    /** A patch the review keeps: a {@code .patch} or {@code .diff} file in {@value #DIAGNOSES}, nothing outside it. */
    Path patch(String name) {
        Path diagnoses = jobsDir.toAbsolutePath().normalize().getParent().resolve(DIAGNOSES);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("apply-patch names its patch, a file in " + DIAGNOSES + "/");
        }
        Path file = diagnoses.resolve(name).normalize();
        String n = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!file.startsWith(diagnoses) || !(n.endsWith(".patch") || n.endsWith(".diff")) || !Files.isRegularFile(file)
                || Files.isSymbolicLink(file)) {
            throw new IllegalArgumentException("no patch " + name + " in the review's " + DIAGNOSES + "/");
        }
        return file;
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

    /**
     * Stops taking jobs, interrupts a running one and waits up to 5 seconds for it to record how it ended: a job
     * reads as done before its last save, so returning at once could leave that save writing into a directory the
     * caller is about to delete.
     */
    public void shutdown() {
        executor.shutdownNow();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void run(Job job) {
        String state = "error";
        try {
            job.tree = trees.apply(workingDir).orElse(null);
            job.started = Instant.now();
            job.state = "running";
            save();
            state = execute(job);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            job.error = "stopped";
        } catch (IOException | RuntimeException | Error e) {
            // an Error too: a job that never ends keeps the page waiting, and the review from closing
            String message = e.getMessage();
            job.error = message == null ? e.toString() : message;
        }
        job.ended = Instant.now();
        // last: whoever reads the job as done may read everything else about it
        job.state = state;
        save();
    }

    /** Runs the job's command, keeps what came of it in the job, and returns the state it ends in. */
    private String execute(Job job) throws IOException, InterruptedException {
        try (Writer log = Files.newBufferedWriter(job.dir.resolve(LOG), StandardCharsets.UTF_8)) {
            writeLine(log, "$ " + job.command.line());
            job.add("$ " + job.command.line());
            ReviewJobs.Output output = line -> {
                job.add(line);
                writeLine(log, line);
            };
            if (!job.command.check().isEmpty()) {
                int checked = launcher.run(job.command.check(), workingDir, output);
                if (checked != 0) {
                    job.exitCode = checked;
                    job.error = "git apply --check refused the patch: nothing was changed";
                    return "failed";
                }
            }
            int exit = launcher.run(job.command.words(), workingDir, output);
            job.exitCode = exit;
            // before the results: a scenario with a result has its To-dos
            job.todos = todos(job);
            job.results = results(job);
            return exit == 0 ? "passed" : "failed";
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

    /**
     * The To-dos each scenario the job ran is in, from the {@code summary.json} its tests wrote (#1068): every
     * scenario with a result has a list, empty when it is in none. Null when the job ran no test, or its summary
     * doesn't say: a run writes {@code headline} with its To-dos, and leaves {@code todos} out when there are none.
     */
    static Map<String, List<Map<String, Object>>> todos(Job job) {
        Path summary = job.dir.resolve("summary.json");
        if (!job.command.test() || !Files.isRegularFile(summary)) {
            return null;
        }
        try {
            if (JsonReader.parse(Files.readString(summary, StandardCharsets.UTF_8)) instanceof Map<?, ?> m
                    && m.containsKey("headline")) {
                Map<String, List<Map<String, Object>>> out = new LinkedHashMap<>();
                if (m.get("scenarios") instanceof List<?> list) {
                    for (Object o : list) {
                        if (o instanceof Map<?, ?> s && s.get("evidenceDir") instanceof String dir) {
                            out.put(dir, new ArrayList<>());
                        }
                    }
                }
                if (m.get("todos") instanceof List<?> list) {
                    for (Object o : list) {
                        if (o instanceof Map<?, ?> todo && todo.get("scenarios") instanceof List<?> dirs) {
                            Map<String, Object> kept = todo(todo);
                            for (Object d : dirs) {
                                out.computeIfAbsent(String.valueOf(d), k -> new ArrayList<>()).add(kept);
                            }
                        }
                    }
                }
                return out;
            }
        } catch (IOException | RuntimeException e) {
            // a summary.json cut short: its To-dos not known
        }
        return null;
    }

    /** What the session keeps of a To-do, to tell it again in a later run: its kind, title and views. */
    static Map<String, Object> todo(Map<?, ?> todo) {
        Map<String, Object> kept = new LinkedHashMap<>();
        kept.put("kind", String.valueOf(todo.get("kind")));
        kept.put("title", String.valueOf(todo.get("title")));
        kept.put("views", todo.get("views") instanceof List<?> v ? v.stream().map(String::valueOf).toList() : List.of());
        if (Boolean.TRUE.equals(todo.get("everyView"))) {
            kept.put("everyView", true);
        }
        return kept;
    }

    /** A job's To-dos as {@code session.json} keeps them. */
    private static Map<String, List<Map<String, Object>>> todosOf(Map<?, ?> saved) {
        Map<String, List<Map<String, Object>>> out = new LinkedHashMap<>();
        saved.forEach((dir, list) -> {
            List<Map<String, Object>> todos = new ArrayList<>();
            if (list instanceof List<?> l) {
                for (Object o : l) {
                    if (o instanceof Map<?, ?> todo) {
                        todos.add(todo(todo));
                    }
                }
            }
            out.put(String.valueOf(dir), todos);
        });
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
