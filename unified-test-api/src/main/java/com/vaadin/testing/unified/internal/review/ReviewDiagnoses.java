package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import com.vaadin.testing.unified.internal.steps.WorkingTree;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * The Test Diagnoses of a review (ADR 0040, #1048). The page's <i>Ask your AI Agent</i> writes a request,
 * {@code requests/<n>.md}: the scenario, its evidence files, the session's history for it, and the task. The person
 * pastes one line into the AI Agent session they already have open; the server never starts an AI Agent. The AI Agent
 * answers in {@code diagnoses/<scenario>.json}, a {@link TestDiagnosis}; the server watches that directory, and when
 * the answer arrives, compares the working tree with the one recorded with the request: the AI Agent was told to
 * change no file, and the files that changed anyway are shown, with their diff, beside its answer.
 * <p>
 * Each request keeps what the server knows of it in {@code requests/<n>.json}: the scenario, when it was made, the
 * working tree then, and when its answer arrived, with the working tree then and the files changed in between. A
 * restarted review reads them back.
 */
public final class ReviewDiagnoses implements AutoCloseable {

    /** Where the requests are, in the review's directory. */
    public static final String REQUESTS = "requests";
    /** Where the answers are, in the review's directory, beside the patches {@code apply-patch} takes. */
    public static final String DIAGNOSES = ReviewJobs.DIAGNOSES;
    /** The skill that describes the request and the answer, as {@code AddTestDiagnosisSkill} installs it. */
    public static final String SKILL = ".claude/skills/diagnose-unified-ui-tests/SKILL.md";
    /** The largest answer read; a longer one is shown cut, as text. */
    static final int MAX_ANSWER = 256 * 1024;
    /** The largest diff of the files the AI Agent changed that the page gets. */
    static final int MAX_DIFF = 64 * 1024;
    /** The most evidence files the request lists for a directory. */
    static final int MAX_FILES = 40;

    /** A request, and its answer once it arrived. */
    static final class Request {
        final int id;
        final String scenario;
        final Instant requestedAt;
        final WorkingTree tree;
        volatile Arrival arrival;

        Request(int id, String scenario, Instant requestedAt, WorkingTree tree) {
            this.id = id;
            this.scenario = scenario;
            this.requestedAt = requestedAt;
            this.tree = tree;
        }
    }

    /**
     * An answer as the server saw it arrive: the file's time and size, the working tree then, and the files that
     * changed since the request, with their diff against the request's commit.
     *
     * @param note why the files that changed are not known, or null
     */
    record Arrival(long modified, long size, Instant at, WorkingTree tree, List<String> changed, String diff,
            boolean diffCut, String note) {
    }

    private final Path reviewDir;
    private final Path evidence;
    private final ReviewCommands commands;
    private final ReviewJobs jobs;
    private final Path workingDir;
    private final Function<Path, Optional<WorkingTree>> trees;
    private final Path top;
    private final Map<Integer, Request> requests = new TreeMap<>();
    private final ScheduledExecutorService watcher;

    /**
     * Reads back the review's requests, and watches {@value #DIAGNOSES}/ every {@code everyMillis}, when it is more
     * than 0.
     *
     * @param workingDir where the tests run: the module, in its git checkout
     * @param trees the working tree in a directory, as git says
     */
    ReviewDiagnoses(Path reviewDir, Path evidence, ReviewCommands commands, ReviewJobs jobs, Path workingDir,
            Function<Path, Optional<WorkingTree>> trees, long everyMillis) {
        this.reviewDir = reviewDir.toAbsolutePath().normalize();
        this.evidence = evidence.toAbsolutePath().normalize();
        this.commands = commands;
        this.jobs = jobs;
        this.workingDir = workingDir.toAbsolutePath().normalize();
        this.trees = trees;
        this.top = commands.checkout().map(p -> p.toAbsolutePath().normalize()).orElse(this.workingDir);
        load();
        if (everyMillis > 0) {
            watcher = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "unified-review-diagnoses");
                t.setDaemon(true);
                return t;
            });
            watcher.scheduleWithFixedDelay(this::checkQuietly, everyMillis, everyMillis, TimeUnit.MILLISECONDS);
        } else {
            watcher = null;
        }
    }

    public static ReviewDiagnoses start(Path reviewDir, Path evidence, ReviewCommands commands, ReviewJobs jobs,
            Path workingDir) {
        return new ReviewDiagnoses(reviewDir, evidence, commands, jobs, workingDir, WorkingTree::of, 1000);
    }

    @Override
    public void close() {
        if (watcher != null) {
            watcher.shutdownNow();
        }
    }

    Path requestsDir() {
        return reviewDir.resolve(REQUESTS);
    }

    Path diagnosesDir() {
        return reviewDir.resolve(DIAGNOSES);
    }

    /** The answer's file name: the scenario's directory as one name, {@code CheckoutTest.pays.json}. */
    static String answerName(String scenario) {
        return ReviewJobs.slug(scenario) + ".json";
    }

    /** A path as the AI Agent and the person read it: from the checkout's root, else the module's. */
    String shown(Path path) {
        Path p = path.toAbsolutePath().normalize();
        return (p.startsWith(top) ? top.relativize(p) : p).toString().replace('\\', '/');
    }

    // ---------------------------------------------------------------- the request

    /**
     * Writes a request for a scenario of the run, and records the working tree.
     *
     * @return the request as the API sends it, with the line to paste
     * @throws IllegalArgumentException when the run has no such scenario
     */
    public synchronized Map<String, Object> request(String scenario) throws IOException {
        ReviewCommands.Scenario s = scenario == null ? null : commands.scenarios().get(scenario);
        if (s == null) {
            throw new IllegalArgumentException("no scenario " + scenario + " in this run");
        }
        int id = requests.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        Files.createDirectories(requestsDir());
        Files.createDirectories(diagnosesDir());
        Path file = requestsDir().resolve(id + ".md");
        Files.writeString(file, requestText(id, s), StandardCharsets.UTF_8);
        // after the request is written: the answer is compared with the tree as the AI Agent found it
        Request r = new Request(id, scenario, Instant.now(), trees.apply(workingDir).orElse(null));
        requests.put(id, r);
        save(r);
        return json(r);
    }

    /** The line the person pastes into their AI Agent session. */
    String line(Request r) {
        return "Run the Test Diagnosis in " + shown(requestsDir().resolve(r.id + ".md"));
    }

    String requestText(int id, ReviewCommands.Scenario s) {
        ScenarioResult result = s.result();
        Path dir = evidence.resolve(s.dir()).normalize();
        Path answer = diagnosesDir().resolve(answerName(s.dir()));
        StringBuilder sb = new StringBuilder();
        sb.append("# Test Diagnosis request ").append(id).append("\n\n");
        sb.append("A person reviewing a run of Unified UI Tests asks you, their AI Agent, for a Test Diagnosis of one scenario: "
                + "why it fails or proves nothing, read from its code and its evidence, ending in a decision for them to make. "
                + "The task is at the end. The skill `diagnose-unified-ui-tests` (`" + SKILL + "`, when the project has it) "
                + "describes this request; this file is enough without it.\n\n");
        sb.append("Paths are relative to `").append(top.getFileName() == null ? top : top.getFileName())
                .append("/`, the directory of the checkout: this request is `").append(shown(requestsDir().resolve(id + ".md")))
                .append("`.\n\n");

        sb.append("## The scenario\n\n");
        sb.append("- Evidence directory in the run: `").append(s.dir()).append("` (the `scenario` of your answer)\n");
        sb.append("- Test: `").append(result.testClass()).append('#').append(result.testMethod()).append('`');
        if (result.displayName() != null && !result.displayName().isBlank()
                && !result.displayName().equals(result.testMethod() + "()")) {
            sb.append(", “").append(result.displayName()).append('”');
        }
        sb.append('\n');
        sb.append("- Result: ").append(result.status()).append(result.tool() == null ? "" : " on " + result.tool()).append('\n');
        Map<String, Object> failure = result.failure();
        if (failure != null) {
            Object index = failure.get("stepIndex");
            if (index instanceof String i) {
                result.entry(i).map(e -> e.get("text") instanceof String t ? t : e.get("line") instanceof String l ? l : null)
                        .ifPresent(t -> sb.append("- Failed at User Step ").append(i).append(": ").append(t).append('\n'));
            }
            String type = failure.get("type") instanceof String t ? t.substring(t.lastIndexOf('.') + 1) + ": " : "";
            if (failure.get("expected") instanceof String expected) {
                sb.append("- Failure: ").append(type).append("expected ").append(expected)
                        .append(failure.get("found") instanceof String found ? ", found " + found : "").append('\n');
            } else if (failure.get("message") instanceof String m) {
                sb.append("- Failure: ").append(type).append(m.lines().findFirst().orElse("")).append('\n');
            }
            if (failure.get("suggestion") instanceof String sug) {
                sb.append("- Did you mean: `").append(sug).append("`\n");
            }
        } else if (!result.findings().isEmpty()) {
            sb.append("- Findings: ").append(result.findings().size()).append(" (in `user-steps.txt`, under their steps)\n");
        }
        result.unchecked().ifPresent(u -> sb.append(u.all() ? "- No step of it is checked: it ends without a check\n"
                : "- Steps nothing checks: " + String.join(", ", u.steps()) + "\n"));
        String replay = failure != null && failure.get("replay") instanceof String r ? r : result.replay();
        if (replay != null) {
            sb.append("- Replay line, to hold it before ").append(failure != null && failure.get("replay") != null
                    ? "the failing step" : "a step").append(": `").append(replay).append("`\n");
        }
        source(result.testClass()).ifPresent(p -> sb.append("- The test's code: `").append(shown(p)).append("`\n"));
        sb.append('\n');

        sb.append("## Its evidence\n\n");
        sb.append("Start with `user-steps.txt`: the User Steps in words, the failure and the page under its step.\n\n");
        files(dir, sb);
        Path summary = evidence.resolve("summary.json");
        if (Files.isRegularFile(summary)) {
            sb.append("- `").append(shown(summary)).append("`: the run, every scenario's result\n");
        }
        sb.append('\n');

        sb.append("## The session's history for it\n\n");
        ReviewSession.Scenario history = jobs.session().scenario(s.dir(), jobs.jobs());
        sb.append(history.history().isEmpty() ? "Nothing yet." : history.line()).append("\n\n");
        boolean any = false;
        for (ReviewJobs.Job job : jobs.jobs()) {
            if (!job.command.scenarios().contains(s.dir()) && !job.results.containsKey(s.dir())) {
                continue;
            }
            any = true;
            sb.append("- Job ").append(job.id).append(", ").append(job.command.action()).append(": ").append(job.state);
            String r = job.results.get(s.dir());
            if (r != null) {
                sb.append(", the test ").append(r);
            }
            sb.append(". `").append(shown(job.dir)).append("/`");
            Path own = job.dir.resolve(s.dir()).normalize();
            if (r != null && own.startsWith(job.dir) && Files.isDirectory(own)) {
                sb.append(", its evidence `").append(shown(own)).append("/`");
            }
            sb.append('\n');
        }
        if (any) {
            sb.append('\n');
        }
        sb.append("The whole session: `").append(shown(jobs.session().dir().resolve(ReviewSession.FILE))).append("`.\n\n");

        sb.append("## The task\n\n");
        sb.append("1. Read the evidence above, then the test's code and the application code it drives. Where the evidence "
                + "isn't enough, Replay the scenario before the step and look at the held page.\n");
        sb.append("2. Find the cause: why the scenario fails, or why it proves nothing. Decide who is wrong, the test or the "
                + "application, from what the code says it should do; when you can't tell, that is the question.\n");
        sb.append("3. Change no file of the project. The person decides what changes, on the page, after reading your answer: "
                + "an option with a patch is applied only when they click it.\n");
        sb.append("4. Write your answer to `").append(shown(answer)).append("`, in the format below, as one file. The page "
                + "shows it as soon as it is there, marked as your Test Diagnosis. Then tell the person it is there.\n\n");

        sb.append("## The answer's format\n\n");
        sb.append("```json\n").append("""
                {
                  "schemaVersion": 1,
                  "request": %d,
                  "scenario": "%s",
                  "finding": "The cause, in a few sentences: what happens, where in the code, and why the test sees it.",
                  "filesRead": ["src/test/java/…/SomeTest.java", "src/main/java/…/SomeView.java"],
                  "question": "The decision the person makes, as one question.",
                  "options": [
                    {"label": "Change the test: …", "patch": "diff --git a/src/… b/src/…\\n--- a/src/…\\n+++ b/src/…\\n@@ … @@\\n…\\n", "note": "What it changes, and what it costs."},
                    {"label": "Change the application: …", "patch": null, "note": "Why there is no patch: …"}
                  ],
                  "otherDecisions": ["Anything else worth deciding that you saw on the way, one per entry."]
                }
                """.formatted(id, s.dir().replace("\\", "\\\\").replace("\"", "\\\""))).append("```\n\n");
        sb.append("- `request` and `scenario` as above; `finding` and `question` non-empty; `filesRead` the files you read, "
                + "at least one, paths from the checkout's root.\n");
        sb.append("- `options`: one to " + TestDiagnosis.MAX_OPTIONS + ", each with a `label`, a `note` (may be empty), "
                + "and a `patch`: a unified diff as `git diff` writes it, paths from the checkout's root, that "
                + "`git apply` takes; or `null` when the option is no change to apply (a question to someone, or a "
                + "change too wide for a patch).\n");
        sb.append("- `otherDecisions`: optional, a list of texts.\n");
        sb.append("- A file not in this format is shown to the person as its text, with no options.\n");
        return sb.toString();
    }

    /** The test class's source file, under the module's {@code src/}; empty when it isn't found. */
    private Optional<Path> source(String testClass) {
        if (testClass == null || testClass.isBlank()) {
            return Optional.empty();
        }
        String path = com.vaadin.testing.unified.internal.steps.ChangedFiles.sourcePath(testClass, null);
        Path src = workingDir.resolve("src");
        if (!Files.isDirectory(src)) {
            return Optional.empty();
        }
        try (Stream<Path> found = Files.find(src, 16, (p, a) -> a.isRegularFile() && p.toString().replace('\\', '/').endsWith("/" + path))) {
            return found.findFirst();
        } catch (IOException | RuntimeException e) {
            return Optional.empty();
        }
    }

    /** The files of a scenario's evidence directory, with what each holds. */
    private void files(Path dir, StringBuilder sb) {
        if (!Files.isDirectory(dir)) {
            sb.append("- `").append(shown(dir)).append("/`: not there any more\n");
            return;
        }
        List<Path> files = new ArrayList<>();
        try (Stream<Path> all = Files.walk(dir, 3)) {
            all.filter(Files::isRegularFile).filter(f -> !PAGE_FILES.contains(f.getFileName().toString())).sorted((a, b) -> rank(a) != rank(b) ? rank(a) - rank(b) : a.compareTo(b))
                    .forEach(files::add);
        } catch (IOException | RuntimeException e) {
            // listed as far as it could be read
        }
        sb.append("In `").append(shown(dir)).append("/`:\n\n");
        for (Path f : files.subList(0, Math.min(MAX_FILES, files.size()))) {
            String name = dir.relativize(f).toString().replace('\\', '/');
            sb.append("- `").append(name).append('`');
            String what = WHAT.get(f.getFileName().toString());
            if (what != null) {
                sb.append(": ").append(what);
            }
            sb.append('\n');
        }
        if (files.size() > MAX_FILES) {
            sb.append("- and ").append(files.size() - MAX_FILES).append(" more files\n");
        }
    }

    /** The report page's own copies of the scenario's texts: nothing an AI Agent reads. */
    private static final Set<String> PAGE_FILES = Set.of("report-texts.js");

    private static final Map<String, String> WHAT = Map.of(
            "user-steps.txt", "the User Steps in words, each with what it changed, the failure under its step",
            "user-steps.json", "the same as data",
            "failure.view.txt", "the Findable View when it failed: what the test could find on the page",
            "failure.png", "the page when it failed",
            "failure.tree.txt", "the page's component tree when it failed, as Browserless saw it",
            "video.webm", "a video of the run, its steps as chapters",
            "trace.zip", "Playwright's trace");

    private static int rank(Path p) {
        String n = p.getFileName().toString();
        return n.equals("user-steps.txt") ? 0 : n.equals("user-steps.json") ? 1 : n.startsWith("failure") ? 2 : 3;
    }

    // ---------------------------------------------------------------- the answer

    /** Looks for answers now; the watcher does it every second. */
    public void check() {
        List<Request> latest;
        synchronized (this) {
            latest = latestPerScenario();
        }
        for (Request r : latest) {
            Path answer = diagnosesDir().resolve(answerName(r.scenario));
            if (!Files.isRegularFile(answer, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                continue;
            }
            long modified;
            long size;
            try {
                modified = Files.getLastModifiedTime(answer).toMillis();
                size = Files.size(answer);
            } catch (IOException e) {
                continue;
            }
            if (!answers(r, modified)) {
                continue;
            }
            Arrival before = r.arrival;
            if (before != null && before.modified() == modified && before.size() == size) {
                continue;
            }
            r.arrival = arrival(r, modified, size);
            try {
                save(r);
            } catch (IOException | RuntimeException e) {
                System.err.println("Unified UI Tests: the Test Diagnosis request could not be saved: " + e.getMessage());
            }
        }
    }

    private void checkQuietly() {
        try {
            check();
        } catch (RuntimeException e) {
            // the next look tries again
        }
    }

    /** An answer written before its request is an earlier request's: a second's slack for coarse file times. */
    private static boolean answers(Request r, long modified) {
        return modified >= r.requestedAt.toEpochMilli() - 1000;
    }

    private List<Request> latestPerScenario() {
        Map<String, Request> latest = new LinkedHashMap<>();
        for (Request r : requests.values()) {
            latest.put(r.scenario, r);
        }
        return new ArrayList<>(latest.values());
    }

    /** The working tree now, compared with the request's: the files changed in between, and their diff. */
    private Arrival arrival(Request r, long modified, long size) {
        Instant at = Instant.now();
        WorkingTree now = trees.apply(workingDir).orElse(null);
        if (now == null || r.tree == null) {
            return new Arrival(modified, size, at, now, List.of(), "", false,
                    "the working tree is not known: the project is not in a git checkout");
        }
        Set<String> changed = new TreeSet<>();
        String note = null;
        if (!now.commit().equals(r.tree.commit())) {
            note = "the commit changed, from " + r.tree.shortCommit() + " to " + now.shortCommit();
            git(true, "diff", "--name-only", r.tree.commit()).ifPresent(out -> out.lines().filter(l -> !l.isBlank()).forEach(changed::add));
            changed.addAll(now.files().keySet());
            changed.removeIf(p -> r.tree.files().containsKey(p) && java.util.Objects.equals(r.tree.files().get(p), now.files().get(p)));
        } else {
            changed.addAll(now.changedSince(r.tree));
        }
        String own = top.relativize(reviewDir).toString().replace('\\', '/');
        changed.removeIf(p -> !own.isEmpty() && (p.equals(own) || p.startsWith(own + "/")));
        StringBuilder diff = new StringBuilder();
        boolean cut = false;
        for (String path : changed) {
            if (diff.length() >= MAX_DIFF) {
                cut = true;
                break;
            }
            String one = fileDiff(r.tree.commit(), path);
            if (diff.length() + one.length() > MAX_DIFF) {
                diff.append(one, 0, MAX_DIFF - diff.length());
                cut = true;
                break;
            }
            diff.append(one);
        }
        return new Arrival(modified, size, at, now, List.copyOf(changed), diff.toString(), cut, note);
    }

    /** One file's diff against the request's commit: {@code git diff}, or a new file's whole content. */
    private String fileDiff(String commit, String path) {
        boolean tracked = git(false, "ls-files", "--error-unmatch", "--", path).isPresent()
                || git(false, "cat-file", "-e", commit + ":" + path).isPresent();
        if (tracked) {
            return git(true, "diff", commit, "--", path).orElse("");
        }
        if (Files.isRegularFile(top.resolve(path))) {
            return git(true, "diff", "--no-index", "--", "/dev/null", path).orElse("");
        }
        return "";
    }

    /** Runs git at the checkout's root; {@code differ} takes exit code 1 too, as {@code git diff --no-index} ends. */
    private Optional<String> git(boolean differ, String... args) {
        List<String> words = new ArrayList<>(List.of("git", "-c", "core.quotepath=off"));
        words.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(words).directory(top.toFile())
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            process.getOutputStream().close();
            CompletableFuture<String> out = CompletableFuture.supplyAsync(() -> read(process.getInputStream()));
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return Optional.empty();
            }
            int exit = process.exitValue();
            return exit == 0 || (differ && exit == 1) ? Optional.of(out.get(30, TimeUnit.SECONDS)) : Optional.empty();
        } catch (IOException | RuntimeException | java.util.concurrent.ExecutionException
                | java.util.concurrent.TimeoutException e) {
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    private static String read(InputStream in) {
        try (in) {
            // a diff is cut at MAX_DIFF anyway
            byte[] bytes = in.readNBytes(MAX_DIFF + 1);
            in.transferTo(java.io.OutputStream.nullOutputStream());
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    // ---------------------------------------------------------------- the API

    /** The latest request of each scenario, with its answer, as {@code GET /api/diagnoses} sends them. */
    public synchronized List<Map<String, Object>> list() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Request r : latestPerScenario()) {
            out.add(json(r));
        }
        return out;
    }

    /** The latest request for a scenario, with its answer; empty when it has none. */
    public synchronized Optional<Map<String, Object>> of(String scenario) {
        return latestPerScenario().stream().filter(r -> r.scenario.equals(scenario)).findFirst().map(this::json);
    }

    Map<String, Object> json(Request r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("request", r.id);
        m.put("scenario", r.scenario);
        m.put("requestFile", shown(requestsDir().resolve(r.id + ".md")));
        m.put("line", line(r));
        m.put("requestedAt", r.requestedAt.toString());
        Path answer = diagnosesDir().resolve(answerName(r.scenario));
        m.put("answerFile", shown(answer));
        m.put("answerName", answerName(r.scenario));
        Arrival a = r.arrival;
        Optional<String> text = a == null ? Optional.empty() : answerText(answer);
        if (a == null || text.isEmpty()) {
            m.put("state", "waiting");
            return m;
        }
        m.put("answeredAt", a.at().toString());
        TestDiagnosis.Read read = TestDiagnosis.read(text.get(), r.scenario, r.id);
        if (read.valid()) {
            m.put("state", "answered");
            m.put("diagnosis", read.diagnosis().json());
        } else {
            m.put("state", "malformed");
            m.put("errors", read.errors());
            String t = text.get();
            m.put("text", t.length() > MAX_DIFF ? t.substring(0, MAX_DIFF) : t);
            m.put("textCut", t.length() > MAX_DIFF);
        }
        m.put("changed", a.changed());
        if (!a.changed().isEmpty()) {
            m.put("diff", a.diff());
            m.put("diffCut", a.diffCut());
        }
        if (a.note() != null) {
            m.put("treeNote", a.note());
        }
        return m;
    }

    /** The answer's text, read now; empty when it is gone, a link, or not there yet. */
    private static Optional<String> answerText(Path answer) {
        if (!Files.isRegularFile(answer, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            return Optional.empty();
        }
        try (InputStream in = Files.newInputStream(answer)) {
            return Optional.of(new String(in.readNBytes(MAX_ANSWER), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * The patch of an answer's option, for {@code apply-patch}: the answer of the latest request whose answer file is
     * {@code name}, read and checked now.
     *
     * @throws IllegalArgumentException when there is no such answer, it isn't in the format, or the option has no patch
     */
    public synchronized String patch(String name, Object option) {
        Request request = null;
        for (Request r : latestPerScenario()) {
            if (answerName(r.scenario).equals(name)) {
                request = r;
            }
        }
        if (request == null || request.arrival == null) {
            throw new IllegalArgumentException("no Test Diagnosis " + name + " in the review's " + DIAGNOSES + "/");
        }
        Request asked = request;
        Optional<String> text = answerText(diagnosesDir().resolve(name));
        TestDiagnosis.Read read = text.map(t -> TestDiagnosis.read(t, asked.scenario, asked.id)).orElse(null);
        if (read == null || !read.valid()) {
            throw new IllegalArgumentException("the Test Diagnosis " + name + " is not in the format: it has no options");
        }
        int k = option instanceof Number n && n.doubleValue() == n.intValue() ? n.intValue() : -1;
        List<TestDiagnosis.Option> options = read.diagnosis().options();
        if (k < 0 || k >= options.size()) {
            throw new IllegalArgumentException("the Test Diagnosis " + name + " has no option " + option);
        }
        String patch = options.get(k).patch();
        if (patch == null) {
            throw new IllegalArgumentException("option " + k + " of " + name + " has no patch: it is no change to apply");
        }
        return patch;
    }

    /** The scenario a request's answer is for, by the answer's file name. */
    synchronized Optional<String> scenarioOf(String name) {
        return latestPerScenario().stream().filter(r -> answerName(r.scenario).equals(name)).map(r -> r.scenario).findFirst();
    }

    // ---------------------------------------------------------------- the record

    private void save(Request r) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("request", r.id);
        m.put("scenario", r.scenario);
        m.put("requestedAt", r.requestedAt.toString());
        m.put("workingTree", tree(r.tree));
        Arrival a = r.arrival;
        if (a != null) {
            Map<String, Object> am = new LinkedHashMap<>();
            am.put("at", a.at().toString());
            am.put("modified", a.modified());
            am.put("size", a.size());
            am.put("workingTree", tree(a.tree()));
            am.put("changed", a.changed());
            am.put("diff", a.diff());
            am.put("diffCut", a.diffCut());
            am.put("note", a.note());
            m.put("answer", am);
        }
        Files.createDirectories(requestsDir());
        Path tmp = requestsDir().resolve(r.id + ".json.tmp");
        Files.writeString(tmp, ReviewServer.json(m) + "\n", StandardCharsets.UTF_8);
        Files.move(tmp, requestsDir().resolve(r.id + ".json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    private static Map<String, Object> tree(WorkingTree t) {
        if (t == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("commit", t.commit());
        if (t.uncommitted() != null) {
            m.put("uncommittedChanges", t.uncommitted());
        }
        m.put("files", t.files());
        return m;
    }

    private static WorkingTree tree(Object o) {
        if (!(o instanceof Map<?, ?> t) || !(t.get("commit") instanceof String commit)) {
            return null;
        }
        Map<String, String> files = new LinkedHashMap<>();
        if (t.get("files") instanceof Map<?, ?> f) {
            f.forEach((k, v) -> files.put(String.valueOf(k), String.valueOf(v)));
        }
        return new WorkingTree(commit, t.get("uncommittedChanges") instanceof String u ? u : null, files);
    }

    /** Reads the requests a review made before: {@code requests/<n>.json}. */
    private void load() {
        if (!Files.isDirectory(requestsDir())) {
            return;
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(requestsDir(), "*.json")) {
            for (Path f : files) {
                try {
                    if (!(JsonReader.parse(Files.readString(f, StandardCharsets.UTF_8)) instanceof Map<?, ?> m)
                            || !(m.get("request") instanceof Number id) || !(m.get("scenario") instanceof String scenario)) {
                        continue;
                    }
                    Instant at = m.get("requestedAt") instanceof String s ? Instant.parse(s) : Instant.EPOCH;
                    Request r = new Request(id.intValue(), scenario, at, tree(m.get("workingTree")));
                    if (m.get("answer") instanceof Map<?, ?> a && a.get("modified") instanceof Number mod
                            && a.get("size") instanceof Number size) {
                        List<String> changed = a.get("changed") instanceof List<?> l ? l.stream().map(String::valueOf).toList() : List.of();
                        r.arrival = new Arrival(mod.longValue(), size.longValue(),
                                a.get("at") instanceof String s ? Instant.parse(s) : Instant.EPOCH, tree(a.get("workingTree")),
                                changed, a.get("diff") instanceof String d ? d : "", Boolean.TRUE.equals(a.get("diffCut")),
                                a.get("note") instanceof String n ? n : null);
                    }
                    requests.put(r.id, r);
                } catch (IOException | RuntimeException e) {
                    // a record cut short: that request is forgotten
                }
            }
        } catch (IOException e) {
            // no requests read
        }
    }
}
