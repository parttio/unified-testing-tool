package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.Revision;
import com.vaadin.testing.unified.internal.steps.WorkingTree;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Review Session (ADR 0040): the run a review started from, its base, which is never written to, and every job
 * since, each with its own evidence. A scenario's result is its latest job's; its history says how it got there, in
 * words: {@code failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to
 * `ProfileViewTest.java`}. It is files: {@value #FILE} in the session's directory, written after every change, read
 * back by a restarted review, and read by an AI Agent as it reads {@code summary.json}. {@code mvn clean} ends it.
 */
public final class ReviewSession {

    /** The session's record, in its directory. */
    public static final String FILE = "session.json";

    /** One scenario of the session: its latest result, and how it got there. */
    public record Scenario(String evidenceDir, String result, List<String> history, boolean flaky,
            boolean newFailure) {

        /** The history as one line. */
        public String line() {
            return String.join(" → ", history);
        }
    }

    private final Path dir;
    private final Path base;
    private final Map<String, String> baseResults = new LinkedHashMap<>();
    /** The base's To-dos, in {@code summary.json}'s order: the page's, by their place. */
    private final List<Map<?, ?>> baseTodos = new ArrayList<>();
    private final Revision baseRevision;
    private final String baseRunUrl;

    /**
     * @param dir the session's directory, {@code target/unified-review/session}
     * @param base the evidence the review started from
     */
    public ReviewSession(Path dir, Path base) throws IOException {
        this.dir = dir;
        this.base = base;
        Map<?, ?> summary = JsonReader.parse(Files.readString(base.resolve("summary.json"), StandardCharsets.UTF_8))
                instanceof Map<?, ?> m ? m : Map.of();
        if (summary.get("scenarios") instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> s && s.get("evidenceDir") instanceof String d && s.get("status") instanceof String st) {
                    baseResults.put(d, st);
                }
            }
        }
        if (summary.get("todos") instanceof List<?> list) {
            for (Object o : list) {
                baseTodos.add(o instanceof Map<?, ?> p ? p : Map.of());
            }
        }
                baseRevision = summary.get("commit") instanceof String c
                ? new Revision(c, summary.get("uncommittedChanges") instanceof String u ? u : null) : null;
        baseRunUrl = summary.get("runUrl") instanceof String u ? u : null;
    }

    public Path dir() {
        return dir;
    }

    /** The evidence the review started from. */
    public Path baseDir() {
        return base;
    }

    /** The jobs of the session as {@value #FILE} records them; none when it has none yet. */
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> savedJobs() {
        Path file = dir.resolve(FILE);
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try {
            if (JsonReader.parse(Files.readString(file, StandardCharsets.UTF_8)) instanceof Map<?, ?> m
                    && m.get("jobs") instanceof List<?> jobs) {
                List<Map<String, Object>> out = new ArrayList<>();
                for (Object o : jobs) {
                    if (o instanceof Map<?, ?> j) {
                        out.add((Map<String, Object>) j);
                    }
                }
                return out;
            }
        } catch (IOException | RuntimeException e) {
            // a session.json cut short: the review starts a new session
        }
        return List.of();
    }

    /** Writes {@value #FILE}: the base, every job, and each scenario's result and history. */
    synchronized void save(List<ReviewJobs.Job> jobs) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("schemaVersion", 1);
        m.put("base", base());
        List<Object> list = new ArrayList<>();
        for (ReviewJobs.Job job : jobs) {
            list.add(record(job));
        }
        m.put("jobs", list);
        List<Object> scenarios = new ArrayList<>();
        for (Scenario s : scenarios(jobs)) {
            scenarios.add(json(s));
        }
        m.put("scenarios", scenarios);
        m.put("todos", todos(jobs));
        Files.createDirectories(dir);
        write(FILE, ReviewServer.json(m) + "\n");
        // a job's report reads the session from a file as a script: a page opened from a file can fetch no JSON; it
        // finds the base's report from here
        Map<String, Object> script = new LinkedHashMap<>(m);
        script.put("baseReport", baseReport());
        write(SCRIPT, "// The Review Session's session.json, for a job's report.html (#1085).\nwindow.unifiedSession = "
                + ReviewServer.json(script) + ";\n");
    }

    /** The base's {@code report.html} from the session's directory: a relative path, else its {@code file:} URL. */
    private String baseReport() {
        Path page = base.toAbsolutePath().normalize().resolve(com.vaadin.testing.unified.internal.report.UnifiedReport.FILE);
        try {
            return dir.toAbsolutePath().normalize().relativize(page).toString().replace('\\', '/');
        } catch (IllegalArgumentException e) {
            // another drive
            return page.toUri().toString();
        }
    }

    /** Writes a file of the session: to a temporary file, then moved, so a reader never reads half of it. */
    private void write(String name, String text) throws IOException {
        Path tmp = dir.resolve(name + ".tmp");
        Files.writeString(tmp, text, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    Map<String, Object> base() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("evidenceDir", base.toString());
        if (baseRevision != null) {
            m.put("commit", baseRevision.commit());
            if (baseRevision.uncommitted() != null) {
                m.put("uncommittedChanges", baseRevision.uncommitted());
            }
        }
        if (baseRunUrl != null) {
            m.put("runUrl", baseRunUrl);
        }
        return m;
    }

    static Map<String, Object> json(Scenario s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("evidenceDir", s.evidenceDir());
        m.put("result", s.result());
        m.put("history", s.history());
        m.put("line", s.line());
        if (s.flaky()) {
            m.put("flaky", true);
        }
        if (s.newFailure()) {
            m.put("newFailure", true);
        }
        return m;
    }

    /** What {@value #FILE} keeps of a job. */
    Map<String, Object> record(ReviewJobs.Job job) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", job.id);
        m.put("action", job.command.action());
        m.put("command", job.command.line());
        m.put("scenarios", job.command.scenarios());
        m.put("test", job.command.test());
        m.put("dir", dir.relativize(job.dir).toString().replace('\\', '/'));
        m.put("state", job.state);
        m.put("queuedAt", job.queued.toString());
        if (job.started != null) {
            m.put("startedAt", job.started.toString());
        }
        if (job.ended != null) {
            m.put("endedAt", job.ended.toString());
        }
        if (job.exitCode != null) {
            m.put("exitCode", job.exitCode);
        }
        if (job.error != null) {
            m.put("error", job.error);
        }
        m.put("results", job.results);
        if (job.todos != null) {
            m.put("todos", job.todos);
        }
        page(job, m);
        return m;
    }

    private static final java.util.regex.Pattern REPLAY_STEP = java.util.regex.Pattern
            .compile("-Dvaadin\\.testing\\.replay\\.step=([0-9]+(?:\\.[0-9]+)*)");

    /**
     * What a job's report needs to be a page of its To-do (#1085), into {@code m}: the step a Replay held before
     * ({@code step}), the To-do the page asked from ({@code todo}, from 1), its own {@code report.html} in the job's
     * directory once written ({@code report}: a recheck's, or the Replay's {@code replay/<Class>.<method>/report.html}),
     * and the working tree it ran on ({@code workingTree}).
     */
    static void page(ReviewJobs.Job job, Map<String, Object> m) {
        if (job.command.action().equals("replay")) {
            java.util.regex.Matcher step = REPLAY_STEP.matcher(job.command.line());
            if (step.find()) {
                m.put("step", step.group(1));
            }
        }
        if (job.todo != null) {
            m.put("todo", job.todo);
        }
        String report = report(job);
        if (report != null) {
            m.put("report", report);
        }
        if (job.tree != null) {
            Map<String, Object> tree = new LinkedHashMap<>();
            tree.put("commit", job.tree.commit());
            if (job.tree.uncommitted() != null) {
                tree.put("uncommittedChanges", job.tree.uncommitted());
            }
            tree.put("files", job.tree.files());
            m.put("workingTree", tree);
        }
    }

    /** The job's own {@code report.html}, relative to its directory; null before it is written, or for none. */
    static String report(ReviewJobs.Job job) {
        String page = com.vaadin.testing.unified.internal.report.UnifiedReport.FILE;
        if (job.command.action().equals("replay")) {
            Path replays = job.dir.resolve(com.vaadin.testing.unified.internal.TestLifecycle.REPLAY_DIR);
            if (!Files.isDirectory(replays)) {
                return null;
            }
            try (java.util.stream.Stream<Path> dirs = Files.list(replays)) {
                return dirs.filter(d -> Files.isRegularFile(d.resolve(page))).sorted().findFirst()
                        .map(d -> job.dir.relativize(d.resolve(page)).toString().replace('\\', '/')).orElse(null);
            } catch (IOException | RuntimeException e) {
                return null;
            }
        }
        return job.command.test() && Files.isRegularFile(job.dir.resolve(page)) ? page : null;
    }

    /** The session's record as a script, {@value #SCRIPT}, for a job's report opened from a file (#1085). */
    public static final String SCRIPT = "session.js";

    /** Each scenario's latest result and history: the base's, then each job that ran it, in order. */
    public List<Scenario> scenarios(List<ReviewJobs.Job> jobs) {
        Set<String> dirs = new LinkedHashSet<>(baseResults.keySet());
        for (ReviewJobs.Job job : jobs) {
            dirs.addAll(job.results.keySet());
        }
        List<Scenario> out = new ArrayList<>();
        for (String d : dirs) {
            out.add(scenario(d, jobs));
        }
        return out;
    }

    // ---------------------------------------------------------------- the base's To-dos (#1068)

    /** The kinds of To-do a recheck tells fixed: a test's failure, or what its own evidence shows. */
    static final Set<String> RECHECKED_KINDS = Set.of("fails", "proves-nothing", "finding");

    /**
     * What this session's rechecks say of each of the base's To-dos, by its place in the base's {@code todos}
     * ({@code index}, from 0), with what each of its tests' rechecks tell ({@code scenarios}: by evidence directory, a
     * state or null); a To-do no recheck has told about is left out. Its {@code state}, once every test tells:
     * <ul>
     * <li>{@code fixed}: {@code fails}, each of its tests passes, and not with nothing changed since it failed;
     * {@code proves-nothing} and {@code finding}, each of its tests passes, its latest recheck's own evidence no longer
     * has the To-do, and the working tree changed since the last evidence that had it.</li>
     * <li>{@code flaky}: as fixed, but with nothing changed: a test that failed passes, or the To-do is gone from the
     * evidence, on the same code. Not fixed.</li>
     * <li>{@code still}: the latest recheck of a test passes, and its evidence still has the To-do.</li>
     * </ul>
     * A change is any change to the working tree, as each scenario's history says it: a file the scenario doesn't use
     * counts too. {@code compared} and {@code viewport} To-dos are not told: their recheck runs two Testing Tools,
     * or two Viewports, which the server doesn't run yet (ADR 0040, #1057).
     */
    public List<Map<String, Object>> todos(List<ReviewJobs.Job> jobs) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = 0; i < baseTodos.size(); i++) {
            Map<?, ?> p = baseTodos.get(i);
            String kind = String.valueOf(p.get("kind"));
            if (!RECHECKED_KINDS.contains(kind) || !(p.get("scenarios") instanceof List<?> dirs) || dirs.isEmpty()) {
                continue;
            }
            List<String> states = new ArrayList<>();
            Map<String, Object> each = new LinkedHashMap<>();
            for (Object d : dirs) {
                String one = kind.equals("fails") ? failsState(String.valueOf(d), jobs)
                        : evidenceState(ReviewJobs.todo(p), String.valueOf(d), jobs);
                states.add(one);
                each.put(String.valueOf(d), one);
            }
            String state = states.contains(null) ? null : states.contains("still") ? "still"
                    : states.contains("flaky") ? "flaky" : "fixed";
            if (states.stream().anyMatch(java.util.Objects::nonNull)) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("index", i);
                m.put("kind", kind);
                m.put("title", String.valueOf(p.get("title")));
                if (state != null) {
                    m.put("state", state);
                }
                m.put("scenarios", each);
                out.add(m);
            }
        }
        return out;
    }

    /** A failure: fixed when the test passes now, flaky when it passed with nothing changed, as its history says. */
    private String failsState(String evidenceDir, List<ReviewJobs.Job> jobs) {
        Scenario s = scenario(evidenceDir, jobs);
        if (s.history().size() < 2 || !"passed".equals(s.result())) {
            return null;
        }
        return s.flaky() ? "flaky" : "fixed";
    }

    /**
     * A To-do of the scenario's evidence: told by its latest job that ran it, when that job's evidence says which
     * To-dos it has. Gone after a change since the last evidence that had it (the base, or a job before), it is
     * fixed; gone with nothing changed, flaky.
     */
    private String evidenceState(Map<String, Object> todo, String evidenceDir, List<ReviewJobs.Job> jobs) {
        ReviewJobs.Job latest = null;
        for (ReviewJobs.Job job : jobs) {
            if (job.results.containsKey(evidenceDir)) {
                latest = job;
            }
        }
        if (latest == null || !"passed".equals(latest.results.get(evidenceDir)) || latest.todos == null) {
            return null;
        }
        if (has(todo, latest.todos.get(evidenceDir))) {
            return "still";
        }
        // the last evidence before it that had the To-do: a job's, or else the base's
        Point lastSeen = new Point(Kind.BASE, baseResults.get(evidenceDir), null, NOTHING);
        for (ReviewJobs.Job job : jobs) {
            if (job == latest) {
                break;
            }
            if (job.results.containsKey(evidenceDir) && job.todos != null
                    && has(todo, job.todos.get(evidenceDir))) {
                lastSeen = new Point(Kind.RESULT, job.results.get(evidenceDir), job.tree, NOTHING);
            }
        }
        return change(latest.tree, lastSeen).equals(NOTHING) ? "flaky" : "fixed";
    }

    /**
     * Whether a scenario's To-dos, in a run of its own, have the base's {@code todo}: a doubt by its title, which
     * names its step; Unnamed Controls by a view they share, or either seen on every view.
     */
    static boolean has(Map<String, Object> todo, List<Map<String, Object>> todos) {
        if (todos == null) {
            return false;
        }
        for (Map<String, Object> q : todos) {
            if (!todo.get("kind").equals(q.get("kind"))) {
                continue;
            }
            if (!todo.get("kind").equals("finding")) {
                if (todo.get("title").equals(q.get("title"))) {
                    return true;
                }
                continue;
            }
            if (Boolean.TRUE.equals(todo.get("everyView")) || Boolean.TRUE.equals(q.get("everyView"))) {
                return true;
            }
            List<?> views = (List<?>) todo.get("views");
            if (((List<?>) q.get("views")).stream().anyMatch(views::contains)) {
                return true;
            }
        }
        return false;
    }

    /** The actions whose build runs a scenario for its result: a Replay's verdict is its own, and a recipe runs none. */
    private static final Set<String> RUNS_THE_TEST = Set.of("recheck", "video", "recheck-all");

    /** What a point of a history is. */
    private enum Kind { BASE, BUILD_FAILED, FLAKY, NEW_FAILURE, RESULT }

    /** A point of a scenario's history: a result, the working tree it was reached on, and what changed before it. */
    private record Point(Kind kind, String result, WorkingTree tree, String change) {
    }

    Scenario scenario(String evidenceDir, List<ReviewJobs.Job> jobs) {
        List<Point> points = new ArrayList<>();
        String baseResult = baseResults.get(evidenceDir);
        if (baseResult != null) {
            points.add(new Point(Kind.BASE, baseResult, null, NOTHING));
        }
        for (ReviewJobs.Job job : jobs) {
            // before its result: a job that ends between the two reads has one
            String state = job.state;
            String result = job.results.get(evidenceDir);
            if (result == null) {
                // a build that ran the test and wrote no result; a Replay or a recipe runs no test whose result counts
                if (RUNS_THE_TEST.contains(job.command.action()) && job.command.scenarios().contains(evidenceDir)
                        && (state.equals("failed") || state.equals("error"))) {
                    points.add(new Point(Kind.BUILD_FAILED, null, job.tree, NOTHING));
                }
                continue;
            }
            Point before = lastResult(points);
            String change = before == null ? " (nothing to compare with)" : change(job.tree, before);
            Kind kind = Kind.RESULT;
            if (before != null && "failed".equals(before.result) && result.equals("passed") && change.equals(NOTHING)) {
                kind = Kind.FLAKY;
            } else if (before != null && "passed".equals(before.result) && result.equals("failed")
                    && job.command.action().equals("recheck-all")) {
                kind = Kind.NEW_FAILURE;
            }
            points.add(new Point(kind, result, job.tree, change));
        }
        List<String> history = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            history.add(words(points.get(i), i == points.size() - 1));
        }
        Point latest = lastResult(points);
        Point end = points.isEmpty() ? null : points.get(points.size() - 1);
        return new Scenario(evidenceDir, latest == null ? null : latest.result, history,
                end != null && end.kind == Kind.FLAKY, end != null && end.kind == Kind.NEW_FAILURE);
    }

    private String words(Point p, boolean latest) {
        String change = p.change.equals(NOTHING) ? ", nothing changed" : p.change;
        return switch (p.kind) {
            case BASE -> pastTense(p.result) + (baseRunUrl != null ? " in CI" : " in the run")
                    + (baseRevision != null ? " on " + shortCommit(baseRevision.commit()) : "");
            case BUILD_FAILED -> "the build failed here before it ran";
            case FLAKY -> latest ? "passes now, with nothing changed" : "passed here, with nothing changed";
            case NEW_FAILURE -> (latest ? "fails" : "failed here") + change + ": a new failure";
            case RESULT -> (latest ? presentTense(p.result) : pastTense(p.result) + " here") + change;
        };
    }

    private static Point lastResult(List<Point> points) {
        for (int i = points.size() - 1; i >= 0; i--) {
            if (points.get(i).result != null) {
                return points.get(i);
            }
        }
        return null;
    }

    static final String NOTHING = "";

    /**
     * What changed between the point before and a job's working tree, as words after the result: {@link #NOTHING},
     * {@code  after a change to `A.java`}, {@code  on 8b04e77} (another commit), or {@code  (the working tree is
     * not known)}.
     */
    private String change(WorkingTree now, Point before) {
        if (now == null) {
            return " (the working tree is not known)";
        }
        if (before.tree == null) {
            if (baseRevision == null) {
                return " (the run's commit is not known)";
            }
            if (!now.commit().equals(baseRevision.commit())) {
                return " on " + now.shortCommit();
            }
            return now.sameAs(baseRevision) ? NOTHING : " after a change to " + names(now.files().keySet());
        }
        if (!now.commit().equals(before.tree.commit())) {
            return " on " + now.shortCommit();
        }
        Set<String> changed = now.changedSince(before.tree);
        return changed.isEmpty() ? NOTHING : " after a change to " + names(changed);
    }

    /** {@code `A.java`, `B.java` and 3 more}: the files' names, not their paths. */
    static String names(Set<String> paths) {
        List<String> names = paths.stream().map(p -> "`" + p.substring(p.lastIndexOf('/') + 1) + "`").toList();
        if (names.isEmpty()) {
            return "untracked files";
        }
        if (names.size() <= 3) {
            return names.size() == 1 ? names.get(0)
                    : String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
        }
        return String.join(", ", names.subList(0, 3)) + " and " + (names.size() - 3) + " more";
    }

    private static String pastTense(String result) {
        return switch (result) {
            case "passed" -> "passed";
            case "failed" -> "failed";
            case "aborted" -> "was aborted";
            default -> result;
        };
    }

    private static String presentTense(String result) {
        return switch (result) {
            case "passed" -> "passes";
            case "failed" -> "fails";
            case "aborted" -> "is aborted";
            default -> result;
        };
    }

    private static String shortCommit(String commit) {
        return commit.length() > 7 ? commit.substring(0, 7) : commit;
    }
}
