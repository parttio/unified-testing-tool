package com.vaadin.testing.unified.internal.console;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The scenario's steps as the Unified Console shows them (#897): one row per User Step and Backend Step, each with
 * its User Task, and where the Replay is. The steps still to come are the original run's, from its
 * {@code user-steps.json}; without one, only the steps run so far are known, and the list says so. A run that
 * failed recorded nothing after its failure: the steps after it are known once the Replay reaches them.
 * <p>
 * The Replay tells it what runs, on the test thread; the console page reads it on another, so every method is
 * synchronized.
 */
final class ScenarioSteps {

    private static final String EDITED = "edited";
    private static final String RETRIED = "retried";
    private static final String BYPASSED = "bypassed";
    /** The marks in the order the list names them, as the Replay's {@code summary.json} does. */
    private static final List<String> MARKS = List.of(EDITED, RETRIED, BYPASSED);

    /** What the list says when the original run's steps aren't known. */
    static final String UNKNOWN = "Only the steps run so far are known: there is no earlier run of this scenario"
            + " on this machine to tell the steps still to come";
    /** What the list says when the original run stopped at its failure, before its later steps. */
    static final String AFTER_FAILURE = "The original run stopped at its failure: the steps after it are unknown"
            + " until the Replay reaches them";

    /** What the list says when the steps after the original run's failure are another run's, which passed (#922). */
    static String borrowed(String run) {
        return "The original run stopped at its failure: the steps after it are " + run + "'s, which passed, and may"
                + " not be the ones the Replay runs";
    }

    /**
     * One row.
     *
     * @param index the entry's index, {@code "2.1"}
     * @param words what it does, as the reports say it; a Backend Step's name
     * @param kind {@code action}, {@code assertion} or {@code backend}, as {@code simulate} names them
     * @param taskIndex the index of the innermost User Task it is in; null outside any
     * @param task that User Task's name; null outside any
     * @param from the run the row is borrowed from, {@code the Browserless run}, when the original run stopped
     *        before it (#922); null for the original run's own rows and the Replay's
     */
    private record Row(String index, String words, String kind, String taskIndex, String task, String from) {
        Row(String index, String words, String kind, String taskIndex, String task) {
            this(index, words, kind, taskIndex, task, null);
        }
    }

    /** The original run's rows, by index; empty when unknown. */
    private final Map<String, Row> original = new TreeMap<>(ScenarioSteps::compareIndexes);
    /** Whether every step still to come is known: the original run ran to its end. */
    private final boolean known;
    /** Why they aren't; null when they are. */
    private final String unknownWhy;
    /** The index of the row the original run failed at, and its failure in words; null when it didn't. */
    private final String originalFailedAt;
    /** The original run's failure in words, for that row; null when it didn't fail. */
    private final String originalFailure;

    /** The rows the Replay reached, by index: the step's own words now. */
    private final Map<String, Row> reached = new TreeMap<>(ScenarioSteps::compareIndexes);
    /** The rows that failed in the Replay. */
    private final java.util.Set<String> failed = new java.util.HashSet<>();
    /** The row the Replay is held before; null when it isn't held before one. */
    private String held;
    /** The Replay's marks on a row, by index (#900): {@code edited}, {@code retried}, {@code bypassed}. */
    private final Map<String, Set<String>> marks = new HashMap<>();

    private ScenarioSteps(String unknownWhy, String originalFailedAt, String originalFailure) {
        this.known = unknownWhy == null;
        this.unknownWhy = unknownWhy;
        this.originalFailedAt = originalFailedAt;
        this.originalFailure = originalFailure;
    }

    /**
     * The step list of a Replay.
     *
     * @param originalUserSteps the original run's {@code user-steps.json}; null when there is none on this machine
     */
    static ScenarioSteps of(String originalUserSteps) {
        return of(originalUserSteps, null, null);
    }

    /**
     * The step list of a Replay, with the steps after the original run's failure taken from another run of the
     * scenario that passed (#922): one on another Testing Tool, or the Base Run. They are listed with where they are
     * from, since the test may have changed or the Replay may take another way; the Replay's own words replace them as
     * it reaches them.
     *
     * @param originalUserSteps the original run's {@code user-steps.json}; null when there is none on this machine
     * @param otherUserSteps another run's {@code user-steps.json}; null for none. Used only when it passed and the
     *        original didn't
     * @param otherRun that run in words, {@code the Browserless run}
     */
    static ScenarioSteps of(String originalUserSteps, String otherUserSteps, String otherRun) {
        Map<?, ?> root = parse(originalUserSteps);
        if (root == null || !(root.get("steps") instanceof List<?> entries)) {
            return new ScenarioSteps(UNKNOWN, null, null);
        }
        Map<?, ?> failure = root.get("failure") instanceof Map<?, ?> f ? f : null;
        String failedAt = failure == null ? null : string(failure, "stepIndex");
        // a run that failed or was aborted recorded nothing after it stopped
        boolean ranToItsEnd = "passed".equals(root.get("status"));
        Map<?, ?> other = ranToItsEnd || otherRun == null ? null : parse(otherUserSteps);
        boolean borrows = other != null && "passed".equals(other.get("status"))
                && other.get("steps") instanceof List<?>;
        ScenarioSteps steps = new ScenarioSteps(ranToItsEnd ? null : borrows ? borrowed(otherRun) : AFTER_FAILURE,
                failedAt, failure == null ? null : failureInWords(failure));
        steps.read(entries, null, null);
        if (borrows) {
            ScenarioSteps theirs = new ScenarioSteps(null, null, null);
            theirs.read((List<?>) other.get("steps"), null, null);
            String last = steps.original.isEmpty() ? null : ((TreeMap<String, Row>) steps.original).lastKey();
            String after = failedAt != null ? failedAt : last;
            theirs.original.values().stream()
                    .filter(r -> after == null || compareIndexes(r.index(), after) > 0
                            && !after.startsWith(r.index() + "."))
                    .filter(r -> !steps.original.containsKey(r.index()))
                    .forEach(r -> steps.original.put(r.index(), new Row(r.index(), r.words(), r.kind(),
                            r.taskIndex(), r.task(), otherRun)));
        }
        return steps;
    }

    private static Map<?, ?> parse(String json) {
        try {
            return json == null ? null : JsonReader.parse(json) instanceof Map<?, ?> m ? m : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void read(List<?> entries, String taskIndex, String task) {
        for (Object e : entries) {
            if (!(e instanceof Map<?, ?> entry) || string(entry, "index") == null) {
                continue;
            }
            String index = string(entry, "index");
            switch (String.valueOf(entry.get("type"))) {
                case "step" -> {
                    String verb = string(entry, "verb");
                    original.put(index, new Row(index, orEmpty(string(entry, "text")),
                            "see".equals(verb) || "see no".equals(verb) ? "assertion" : "action", taskIndex, task));
                }
                // its own User Steps run as one unit with it: they are no rows of their own
                case "backend" -> original.put(index, new Row(index, orEmpty(string(entry, "name")), "backend",
                        taskIndex, task));
                case "group" -> {
                    if (entry.get("steps") instanceof List<?> children) {
                        read(children, index, orEmpty(string(entry, "name")));
                    }
                }
                default -> {
                    // a gap: no step
                }
            }
        }
    }

    /** {@code Expected …, found …} for a Unified failure; else its type and its message's first line. */
    private static String failureInWords(Map<?, ?> failure) {
        String expected = string(failure, "expected");
        String found = string(failure, "found");
        if (expected != null) {
            return "Expected " + expected + (found == null ? "" : ", found " + found);
        }
        String type = orEmpty(string(failure, "type"));
        String simple = type.substring(type.lastIndexOf('.') + 1);
        String first = orEmpty(string(failure, "message")).lines().findFirst().orElse("");
        return first.isEmpty() ? simple : simple + ": " + first;
    }

    // ---------------------------------------------------------------- what the Replay tells

    /**
     * A User Step or Backend Step is about to start; the steps before it have run.
     *
     * @param words what it does, as the recorder says it before it runs
     * @param taskIndex the index of the innermost User Task it is in; null outside any
     */
    synchronized void before(String index, String words, boolean backend, String taskIndex, String task) {
        String said = words == null ? "" : words;
        if (backend && said.startsWith(StepRecorder.BACKEND_PREFIX)) {
            said = said.substring(StepRecorder.BACKEND_PREFIX.length());
        }
        Row before = original.get(index);
        String kind = backend ? "backend"
                : before != null && !"backend".equals(before.kind()) ? before.kind()
                        // as the recorder says an assertion: see, see no
                        : said.startsWith("see ") ? "assertion" : "action";
        reached.put(index, new Row(index, said.isEmpty() && before != null ? before.words() : said, kind, taskIndex,
                task));
        // a step that failed while held is held before again, to run again (#908)
        failed.remove(index);
    }

    /** The step failed in the Replay; until it starts again. */
    synchronized void failed(String index) {
        failed.add(index);
    }

    /**
     * The step runs again after it failed while held: a retry, whose attempt takes the failed one's place, as the
     * recorder's entry does; an edit of the failed attempt is no longer the step's.
     */
    synchronized void retried(String index) {
        marks.put(index, new HashSet<>(List.of(RETRIED)));
    }

    /** Code other than the step's own ran in its place ({@code run '<code>'}). */
    synchronized void edited(String index) {
        marks.computeIfAbsent(index, i -> new HashSet<>()).add(EDITED);
    }

    /** The Replay moved past the step after it failed, without running it again. */
    synchronized void bypassed(String index) {
        marks.computeIfAbsent(index, i -> new HashSet<>()).add(BYPASSED);
    }

    /** Held before this step; null: not held before one (running, or held after a failure). */
    synchronized void held(String index) {
        held = index;
    }

    /** The step a person took the Replay over before (#937): it never runs. */
    private String takenOver;

    /** A person took the Replay over before this step (#937): its row says so, not that it ran or is held. */
    synchronized void takenOver(String index) {
        takenOver = index;
        held = null;
    }

    // ---------------------------------------------------------------- what the console shows

    /** The last step's index when every step is known, for {@code run-to} (#904); null when they aren't. */
    synchronized String lastIndex() {
        if (!known) {
            return null;
        }
        TreeMap<String, Row> rows = rows();
        return rows.isEmpty() ? null : rows.lastKey();
    }

    /** The held step's place in the list, from 1; 0 when it isn't held before one. */
    synchronized int heldStep() {
        if (held == null) {
            return 0;
        }
        int n = 1;
        for (String index : rows().keySet()) {
            if (index.equals(held)) {
                return n;
            }
            n++;
        }
        return 0;
    }

    /**
     * The list as the console answers it: {@code steps}, one object per row with its {@code index}, {@code words},
     * {@code kind}, {@code state} ({@code ran}, {@code held}, {@code failed}, {@code takenOver} (#937) or {@code toCome}), its User Task as
     * {@code taskIndex} and {@code task}, {@code from} on a row still to come that is another run's (#922), and the
     * original run's failure as {@code originalFailure} on the row it
     * failed at, and the Replay's {@code marks} on it ({@code edited}, {@code retried}, {@code bypassed}), when it has
     * any; then {@code stepsKnown}, whether every step to come is known, with {@code stepsNote} saying why not,
     * {@code heldStep} when held before one, and {@code stepCount} when every step is known.
     */
    synchronized Json json() {
        return json(index -> false);
    }

    /**
     * {@link #json()}, with {@code view: true} on each User Step that ran and has a view of the page right after it
     * (#902), which the console page shows as a snapshot: a Backend Step runs as one unit and has none.
     *
     * @param viewed whether a view was kept after the step with this index
     */
    synchronized Json json(java.util.function.Predicate<String> viewed) {
        Map<String, Row> rows = rows();
        String failedRow = failedRow(rows.keySet());
        List<Json> list = new ArrayList<>();
        for (Row row : rows.values()) {
            String state = state(row.index());
            Json item = Json.object().with("index", row.index()).with("words", row.words()).with("kind", row.kind())
                    .with("state", state);
            if ("ran".equals(state) && !"backend".equals(row.kind()) && viewed.test(row.index())) {
                item.with("view", true);
            }
            if (row.taskIndex() != null) {
                item.with("taskIndex", row.taskIndex()).with("task", row.task());
            }
            if (row.from() != null && !reached.containsKey(row.index())) {
                item.with("from", row.from());
            }
            if (row.index().equals(failedRow)) {
                item.with("originalFailure", originalFailure);
            }
            Set<String> marked = marks.get(row.index());
            if (marked != null && !marked.isEmpty()) {
                item.with("marks", MARKS.stream().filter(marked::contains).toList());
            }
            list.add(item);
        }
        Json json = Json.object().with("steps", list).with("stepsKnown", known);
        if (!known) {
            json.with("stepsNote", unknownWhy);
        }
        int heldStep = heldStep();
        if (heldStep > 0) {
            json.with("heldStep", heldStep);
        }
        if (known) {
            json.with("stepCount", rows.size());
        }
        return json;
    }

    private String state(String index) {
        if (failed.contains(index)) {
            return "failed";
        }
        if (index.equals(held)) {
            return "held";
        }
        if (index.equals(takenOver)) {
            return "takenOver";
        }
        return reached.containsKey(index) ? "ran" : "toCome";
    }

    /** Every row: the original run's, with the Replay's own words where it reached them, and any it added. */
    private TreeMap<String, Row> rows() {
        TreeMap<String, Row> rows = new TreeMap<>(ScenarioSteps::compareIndexes);
        rows.putAll(original);
        rows.putAll(reached);
        return rows;
    }

    /** The row the original run failed at: its own, or the Backend Step a failed User Step inside it is in. */
    private String failedRow(java.util.Set<String> indexes) {
        if (originalFailedAt == null) {
            return null;
        }
        if (indexes.contains(originalFailedAt)) {
            return originalFailedAt;
        }
        return indexes.stream().filter(i -> originalFailedAt.startsWith(i + ".")).findFirst().orElse(null);
    }

    /** {@code 2.9} before {@code 2.10}: each part by its number. */
    static int compareIndexes(String a, String b) {
        String[] x = a.split("\\.");
        String[] y = b.split("\\.");
        for (int i = 0; i < Math.min(x.length, y.length); i++) {
            int c = compareParts(x[i], y[i]);
            if (c != 0) {
                return c;
            }
        }
        return Integer.compare(x.length, y.length);
    }

    private static int compareParts(String a, String b) {
        try {
            return Long.compare(Long.parseLong(a), Long.parseLong(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    private static String string(Map<?, ?> map, String key) {
        return map.get(key) instanceof String s ? s : null;
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }
}
