package com.vaadin.testing.unified.internal.steps;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One test's {@code user-steps.json}, read back for the run summary.
 *
 * @param testClass binary name, {@code demo.EditPersonTest}
 * @param testMethod the method's name
 * @param displayName the scenario
 * @param tool the Testing Tool, lower case
 * @param status {@code passed}, {@code failed} or {@code aborted}
 * @param startedAt when the test started
 * @param durationMs how long it ran, 0 when unknown
 * @param failure the {@code failure} object, or null
 * @param steps the entries, as read
 * @param readsBeforeFirstEntry how many values the test read before its first entry
 * @param evidencePath the test's evidence directory, as the summary shows it
 * @param viewport the Viewport the test ran at; null without a browser
 * @param fixedViewport whether the test declares its Viewport with {@code @Viewport}
 * @param browser the browser the test ran in ({@code chromium}); null without one, or when the file predates it
 * @param invocation the n-th run of a parameterized or repeated test; null otherwise
 * @param replay the scenario's Replay line, held before one of its steps, which each step's copy button re-aims
 *        ({@code replay}, else, in a file that predates it, {@code failure.replay}); null without one
 * @param replayEvidence what a Replay recorded of the scenario ({@code replayEvidence}, ADR 0026); null for a
 *        scenario no Replay replayed
 * @param findings the scenario's {@code findings}: the Assertion Statuses' (#830), each with its {@code kind},
 *        {@code stepIndex}, {@code stepNumber} and {@code text}; empty without any
 * @param parityCheck whether the test is marked {@code @ParityCheck} ({@code parityCheck}, ADR 0035)
 * @param video the scenario's {@code video} (ADR 0036): its Video Walkthrough's {@code file}, or why there is none
 *        ({@code missing}); null when none was asked for
 * @param viewDiffsOff whether the test took no View Diff views ({@code "viewDiffs": false}), so its Unnamed
 *        Controls were not looked for (ADR 0038)
 */
public record ScenarioResult(String testClass, String testMethod, String displayName, String tool, String status,
        Instant startedAt, long durationMs, Map<String, Object> failure, List<Map<String, Object>> steps, int readsBeforeFirstEntry,
        String evidencePath, com.vaadin.testing.unified.ViewportSize viewport, boolean fixedViewport, String browser,
        Integer invocation, String replay, Map<String, Object> replayEvidence, List<Map<String, Object>> findings,
        boolean parityCheck, Map<String, Object> video, boolean viewDiffsOff) {

    public ScenarioResult {
        findings = findings == null ? List.of() : List.copyOf(findings);
    }

    /**
     * Reads a {@code user-steps.json}.
     *
     * @throws IllegalArgumentException when it isn't JSON, or not schema version 1
     */
    public static ScenarioResult parse(String json, String evidencePath) {
        if (!(JsonReader.parse(json) instanceof Map<?, ?> root)) {
            throw new IllegalArgumentException("not a JSON object");
        }
        Map<String, Object> test = cast(root);
        if (!(test.get("schemaVersion") instanceof Number version) || version.intValue() != 1) {
            throw new IllegalArgumentException("schemaVersion is not 1: " + test.get("schemaVersion"));
        }
        String testClass = string(test, "testClass");
        String testMethod = string(test, "testMethod");
        String displayName = Optional.ofNullable(string(test, "displayName")).orElse(testMethod);
        Instant startedAt = Optional.ofNullable(string(test, "startedAt")).map(Instant::parse).orElse(Instant.EPOCH);
        Map<String, Object> failure = test.get("failure") instanceof Map<?, ?> f ? cast(f) : null;
        long durationMs = test.get("durationMs") instanceof Number n ? n.longValue() : 0;
        return new ScenarioResult(testClass, testMethod, displayName, string(test, "tool"), string(test, "status"),
                startedAt, durationMs, failure, entries(test.get("steps")),
                test.get("readsBeforeFirstEntry") instanceof Number n ? n.intValue() : 0, evidencePath,
                viewport(test.get("viewport")), test.get("viewport") instanceof Map<?, ?> v && Boolean.TRUE.equals(v.get("fixed")),
                string(test, "browser"), test.get("invocation") instanceof Number i ? Integer.valueOf(i.intValue()) : null,
                Optional.ofNullable(string(test, "replay")).orElse(failure == null ? null : string(failure, "replay")),
                test.get("replayEvidence") instanceof Map<?, ?> r ? cast(r) : null, entries(test.get("findings")),
                Boolean.TRUE.equals(test.get("parityCheck")), test.get("video") instanceof Map<?, ?> v ? cast(v) : null,
                Boolean.FALSE.equals(test.get("viewDiffs")));
    }

    /** Its Video Walkthrough's file in its evidence directory (ADR 0036); null without one. */
    public String videoFile() {
        return video == null ? null : string(video, "file");
    }

    /** Why the Video Walkthrough asked for was not recorded; null when it was, or none was asked for. */
    public String videoMissing() {
        return video == null ? null : string(video, "missing");
    }

    private static com.vaadin.testing.unified.ViewportSize viewport(Object json) {
        if (json instanceof Map<?, ?> v && v.get("width") instanceof Number w && v.get("height") instanceof Number h) {
            return new com.vaadin.testing.unified.ViewportSize(v.get("name") instanceof String n ? n : "", w.intValue(),
                    h.intValue());
        }
        return null;
    }

    public boolean passed() {
        return "passed".equals(status);
    }

    public boolean failed() {
        return "failed".equals(status);
    }

    public boolean aborted() {
        return "aborted".equals(status);
    }

    /**
     * The User Steps of a passed scenario that no check follows.
     *
     * @param all true when the scenario has no check at all
     * @param steps the steps' texts, in order: every one when {@code all}, else those after the last check
     */
    public record Unchecked(boolean all, List<String> steps) {
    }

    /**
     * What a passed scenario leaves unchecked, as far as its User Steps tell: the steps after its last check, or
     * all of them when it has none. Empty when it ends on a check, and for a failed or aborted scenario.
     * <p>
     * A check is a retrying assertion ({@code see}, {@code see no}). A failed step counts as one, since a passing
     * test that has it expected the failure, and so does a gap that may hold one ({@code waitUntil}, the Escape
     * Hatch). So does a value the test read ({@code readsAfter}): a plain assertion on it is no User Step, but
     * the read says the test looked at the result of the steps before it.
     */
    public Optional<Unchecked> unchecked() {
        if (!passed()) {
            return Optional.empty();
        }
        List<String> pending = new ArrayList<>();
        boolean[] checked = { readsBeforeFirstEntry > 0 };
        unchecked(steps, pending, checked);
        return pending.isEmpty() && checked[0] ? Optional.empty()
                : Optional.of(new Unchecked(!checked[0], List.copyOf(pending)));
    }

    /** Its Unnamed Controls (ADR 0038), each once, in the order its steps first showed them; empty without any. */
    public List<String> unnamed() {
        List<String> all = new ArrayList<>();
        unnamed(steps, all);
        return all;
    }

    private static void unnamed(List<Map<String, Object>> entries, List<String> all) {
        for (Map<String, Object> entry : entries) {
            if (entry.get("unnamed") instanceof List<?> lines) {
                lines.forEach(line -> all.add(String.valueOf(line)));
            }
            unnamed(entries(entry.get("steps")), all);
        }
    }

    /**
     * Whether the scenario recorded an Escape Hatch gap anywhere, step groups opened. Its checks may then be in
     * code the reports can't see (JUnit or AssertJ assertions on what the Escape Hatch read), so a scenario
     * without a check that has one is counted apart from the others.
     */
    public boolean escapeHatch() {
        return escapeHatch(steps);
    }

    private static boolean escapeHatch(List<Map<String, Object>> entries) {
        for (Map<String, Object> entry : entries) {
            if ("gap".equals(string(entry, "type")) && "Escape Hatch".equals(string(entry, "reason"))
                    || escapeHatch(entries(entry.get("steps")))) {
                return true;
            }
        }
        return false;
    }

    private static void unchecked(List<Map<String, Object>> entries, List<String> pending, boolean[] checked) {
        for (Map<String, Object> entry : entries) {
            String type = string(entry, "type");
            if ("backend".equals(type)) {
                // the User Steps inside it come first; then its own work, which may hold a check
                unchecked(entries(entry.get("steps")), pending, checked);
                checked[0] = true;
                pending.clear();
                continue;
            }
            boolean group = "group".equals(type);
            if (!group && isCheck(entry, type)) {
                checked[0] = true;
                pending.clear();
            } else if (!group && !"gap".equals(type)) {
                pending.add(orEmpty(string(entry, "text")));
            }
            if (entry.get("readsAfter") instanceof Number reads && reads.intValue() > 0) {
                checked[0] = true;
                pending.clear();
            }
            if (group) {
                unchecked(entries(entry.get("steps")), pending, checked);
            }
        }
    }

    private static boolean isCheck(Map<String, Object> entry, String type) {
        if ("failed".equals(string(entry, "status"))) {
            return true;
        }
        if ("gap".equals(type)) {
            String reason = string(entry, "reason");
            return "waitUntil".equals(reason) || "Escape Hatch".equals(reason);
        }
        String verb = string(entry, "verb");
        return "see".equals(verb) || "see no".equals(verb);
    }

    /** The test class without its package, nested classes with a dot: {@code UsersTest.AsAlice}. */
    public String simpleClassName() {
        return testClass.substring(testClass.lastIndexOf('.') + 1).replace('$', '.');
    }

    /** Every call site of the scenario's entries, groups included, in order. */
    public List<Map<String, Object>> callSites() {
        List<Map<String, Object>> sites = new ArrayList<>();
        collectCallSites(steps, sites);
        return sites;
    }

    private static void collectCallSites(List<Map<String, Object>> entries, List<Map<String, Object>> sites) {
        for (Map<String, Object> entry : entries) {
            if (entry.get("callSite") instanceof Map<?, ?> site) {
                sites.add(cast(site));
            }
            collectCallSites(entries(entry.get("steps")), sites);
        }
    }

    /** The entry with this index, searched through the groups. */
    public Optional<Map<String, Object>> entry(String index) {
        return entry(steps, index);
    }

    private static Optional<Map<String, Object>> entry(List<Map<String, Object>> entries, String index) {
        for (Map<String, Object> entry : entries) {
            if (index.equals(entry.get("index"))) {
                return Optional.of(entry);
            }
            Optional<Map<String, Object>> inside = entry(entries(entry.get("steps")), index);
            if (inside.isPresent()) {
                return inside;
            }
        }
        return Optional.empty();
    }

    /** The entries as {@code user-steps.txt} lists them, without the header, the failure and the View Changes. */
    public String stepsText() {
        return stepsText(false);
    }

    /**
     * The entries as {@code user-steps.txt} lists them, without the header and the failure.
     *
     * @param viewChanges whether to list each action's View Changes under it, as {@code user-steps.txt} does
     */
    public String stepsText(boolean viewChanges) {
        StringBuilder sb = new StringBuilder();
        if (steps.isEmpty()) {
            sb.append("(no User Steps)\n");
        }
        stepsText(sb, steps, 0, viewChanges);
        return sb.toString();
    }

    /**
     * The lines listed for a User Step's View Changes, as {@code user-steps.txt} lists them under it (ADR 0027):
     * at most {@value ViewDiff#LISTED}, then {@code … 7 more}, each that no assertion reads followed by
     * {@code No assertion} (#830); empty when it changed nothing. Null for an entry without a View Diff: no action, a
     * failed one, or View Diffs off; and for an action whose only change is the one it states itself.
     */
    static List<String> viewChanges(Map<String, Object> entry) {
        if (!listsViewChanges(entry)) {
            return null;
        }
        List<Map<String, Object>> changes = entries(entry.get("viewChanges"));
        return UserStepsReport.listed(changes.stream().map(c -> orEmpty(string(c, "text"))).toList(),
                changes.stream().map(c -> Boolean.TRUE.equals(c.get("noAssertion"))).toList(),
                changes.stream().map(c -> string(c, "suggestion")).toList(), where(entry), viewChangeCount(entry));
    }

    /** Where the assertions suggested for an action's View Changes are pasted: after its line (#831); null unknown. */
    static String where(Map<String, Object> entry) {
        return entry.get("callSite") instanceof Map<?, ?> site && site.get("file") instanceof String file
                && site.get("line") instanceof Number line ? UserStepsReport.where(file, line.intValue()) : null;
    }

    /** What a Misplaced Assertion suggests (#831); null for an entry that is none. */
    static String misplacedSuggestion(Map<String, Object> entry) {
        return entry.get("misplacedAssertion") instanceof Map<?, ?> misplaced
                && misplaced.get("suggestion") instanceof String suggestion ? suggestion : null;
    }

    /**
     * A View Change's line for {@code report.html}, unmarked.
     *
     * @param noAssertion whether no assertion reads it
     * @param suggestion the assertion suggested for it (#831); null for none
     */
    record ChangeLine(String text, boolean noAssertion, String suggestion) {
    }

    /**
     * {@link #viewChanges}, unmarked, each with whether no assertion reads it and its suggestion: for
     * {@code report.html}, which marks them itself. Null as there.
     */
    static List<ChangeLine> viewChangeLines(Map<String, Object> entry) {
        if (!listsViewChanges(entry)) {
            return null;
        }
        List<Map<String, Object>> changes = entries(entry.get("viewChanges"));
        List<String> lines = ViewDiff.listed(changes.stream().map(c -> orEmpty(string(c, "text"))).toList(),
                viewChangeCount(entry));
        List<ChangeLine> marked = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            boolean change = i < changes.size() && i < ViewDiff.LISTED;
            boolean noAssertion = change && Boolean.TRUE.equals(changes.get(i).get("noAssertion"));
            marked.add(new ChangeLine(lines.get(i), noAssertion,
                    noAssertion ? string(changes.get(i), "suggestion") : null));
        }
        return marked;
    }

    /** Whether the entry has View Changes to list, or none to say it changed nothing: not a stated change alone. */
    private static boolean listsViewChanges(Map<String, Object> entry) {
        return entry.get("viewChanges") instanceof List<?> list
                && !(list.isEmpty() && Boolean.TRUE.equals(entry.get("statedChange")));
    }

    /**
     * What a User Step's line says of its Assertion Status (#830): an action's {@code ⚠ Partly asserted (1/3)}, a
     * Misplaced Assertion's {@code ⚠ Misplaced assertion: click button “Save” didn't change it}. Null for neither.
     */
    static String assertionMark(Map<String, Object> entry) {
        if (entry.get("assertionStatus") instanceof Map<?, ?> status) {
            AssertionStatus.Status s = AssertionStatus.Status.of(String.valueOf(status.get("status")));
            if (s != null && status.get("asserted") instanceof Number asserted
                    && status.get("changes") instanceof Number changes) {
                return AssertionStatus.mark(s, asserted.intValue(), changes.intValue());
            }
        }
        if (entry.get("misplacedAssertion") instanceof Map<?, ?> misplaced && misplaced.get("text") instanceof String t) {
            return UserStepsReport.LOG_MARK + " " + t;
        }
        return null;
    }

    /** An action's status key, {@code partly-asserted}; null without one. */
    static String assertionStatusKey(Map<String, Object> entry) {
        return entry.get("assertionStatus") instanceof Map<?, ?> status && status.get("status") instanceof String key
                ? key : null;
    }

    /**
     * A failure's {@code Changed by} as the failure message shows it (#832): its header, then at most five View
     * Change lines and {@code … 3 more in user-steps.json}; {@code only what it typed} for its {@code onlyStated}.
     * Null when the failure has none.
     */
    static List<String> changedBy(Map<String, Object> failure) {
        if (failure == null || !(failure.get("changedBy") instanceof Map<?, ?> map)) {
            return null;
        }
        Map<String, Object> changedBy = cast(map);
        List<String> texts = entries(changedBy.get("viewChanges")).stream().map(c -> orEmpty(string(c, "text")))
                .toList();
        int number = changedBy.get("stepNumber") instanceof Number n ? n.intValue() : 0;
        return com.vaadin.testing.unified.internal.failures.FailureMessage.changedBy(
                orEmpty(string(changedBy, "step")), number, texts, viewChangeCount(changedBy),
                Boolean.TRUE.equals(changedBy.get("onlyStated")));
    }

    /** How many View Changes a User Step's View Diff has, as {@code user-steps.json} keeps and counts them. */
    static int viewChangeCount(Map<String, Object> entry) {
        int kept = entry.get("viewChanges") instanceof List<?> list ? list.size() : 0;
        return kept + (entry.get("viewChangesLeftOut") instanceof Number n ? n.intValue() : 0);
    }

    /** Whether the entry holds entries of its own: a User Task's step group, or a Backend Step. */
    static boolean nests(Map<String, Object> entry) {
        String type = string(entry, "type");
        return "group".equals(type) || "backend".equals(type);
    }

    /** The line of an entry that {@link #nests}: the User Task's name, {@code backend: <name>} for a Backend Step. */
    static String heading(Map<String, Object> entry) {
        return "backend".equals(string(entry, "type"))
                ? StepRecorder.BACKEND_PREFIX + orEmpty(string(entry, "name"))
                : orEmpty(string(entry, "name"));
    }

    private static boolean anyFailed(List<Map<String, Object>> entries) {
        return entries.stream().anyMatch(e -> "failed".equals(string(e, "status")));
    }

    private static void stepsText(StringBuilder sb, List<Map<String, Object>> entries, int depth,
            boolean viewChanges) {
        for (Map<String, Object> entry : entries) {
            String type = string(entry, "type");
            boolean failed = "failed".equals(string(entry, "status"));
            String window = string(entry, "window");
            sb.append(UserStepsReport.indent(depth));
            if (nests(entry)) {
                sb.append(UserStepsReport.line(string(entry, "index"), window, heading(entry),
                        "backend".equals(type) && failed && !anyFailed(entries(entry.get("steps")))))
                        .append('\n');
                stepsText(sb, entries(entry.get("steps")), depth + 1, viewChanges);
            } else {
                String line = UserStepsReport.line("gap".equals(type) ? null : string(entry, "index"), window,
                        orEmpty(string(entry, "text")), failed);
                sb.append(viewChanges ? UserStepsReport.withMark(line, assertionMark(entry)) : line).append('\n');
                List<String> changes = viewChanges ? viewChanges(entry) : null;
                if (changes != null) {
                    UserStepsReport.viewChanges(sb, changes, depth + 1);
                }
                String misplaced = viewChanges ? misplacedSuggestion(entry) : null;
                if (misplaced != null) {
                    sb.append(UserStepsReport.indent(depth + 1)).append(UserStepsReport.suggestLine(misplaced, null))
                            .append('\n');
                }
            }
        }
    }

    /**
     * The entries as lines without their indices, for comparing two runs: each line indented by its depth, a
     * User Step or gap as its window and text, a step group as its name.
     */
    public List<String> stepLines() {
        List<String> lines = new ArrayList<>();
        stepLines(lines, steps, 0);
        return lines;
    }

    private static void stepLines(List<String> lines, List<Map<String, Object>> entries, int depth) {
        for (Map<String, Object> entry : entries) {
            boolean group = nests(entry);
            lines.add(UserStepsReport.indent(depth)
                    + UserStepsReport.line(null, string(entry, "window"), group ? heading(entry)
                            : orEmpty(string(entry, "text")), false));
            if (group) {
                stepLines(lines, entries(entry.get("steps")), depth + 1);
            }
        }
    }

    /**
     * Where the scenario's files are under the evidence directory, {@code EditPersonTest/editsAPerson} or
     * {@code PersonTest/savesAll[2]}: the same in every run of the same test and invocation.
     */
    public String evidenceKey() {
        String[] parts = evidencePath.replace('\\', '/').replaceAll("/+$", "").split("/");
        return parts.length < 2 ? evidencePath : parts[parts.length - 2] + "/" + parts[parts.length - 1];
    }

    /** A JSON array of strings as a list; empty for anything else. */
    static List<String> strings(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream().filter(String.class::isInstance).map(String.class::cast).toList();
    }

    static String string(Map<String, Object> map, String key) {
        return map.get(key) instanceof String s ? s : null;
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    public static List<Map<String, Object>> entries(Object value) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (value instanceof List<?> items) {
            for (Object item : items) {
                if (item instanceof Map<?, ?> m) {
                    list.add(cast(m));
                }
            }
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> cast(Map<?, ?> map) {
        return (Map<String, Object>) map;
    }
}
