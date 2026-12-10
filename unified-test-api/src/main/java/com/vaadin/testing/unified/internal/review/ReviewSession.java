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
        Files.createDirectories(dir);
        Path tmp = dir.resolve(FILE + ".tmp");
        Files.writeString(tmp, ReviewServer.json(m) + "\n", StandardCharsets.UTF_8);
        try {
            Files.move(tmp, dir.resolve(FILE), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, dir.resolve(FILE), StandardCopyOption.REPLACE_EXISTING);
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
        if (job.tree != null) {
            Map<String, Object> tree = new LinkedHashMap<>();
            tree.put("commit", job.tree.commit());
            if (job.tree.uncommitted() != null) {
                tree.put("uncommittedChanges", job.tree.uncommitted());
            }
            tree.put("files", job.tree.files());
            m.put("workingTree", tree);
        }
        return m;
    }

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
            String result = job.results.get(evidenceDir);
            if (result == null) {
                // a build that ran the test and wrote no result; a Replay or a recipe runs no test whose result counts
                if (RUNS_THE_TEST.contains(job.command.action()) && job.command.scenarios().contains(evidenceDir)
                        && (job.state.equals("failed") || job.state.equals("error"))) {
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
