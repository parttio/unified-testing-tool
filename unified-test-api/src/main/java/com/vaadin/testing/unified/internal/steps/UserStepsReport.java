package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Entry;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Gap;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Group;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Status;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Step;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One test's User Steps as {@code user-steps.txt} (also the CI log) and {@code user-steps.json}, schema version 1
 * (spec chapter 12, "user-steps.json, schema version 1").
 *
 * @param testClass the test class's binary name, e.g. {@code demo.EditPersonTest}
 * @param testMethod the test method's name
 * @param displayName the scenario: {@code @DisplayName}, or JUnit's default
 * @param tool the Testing Tool, lower case
 * @param status "passed", "failed" or "aborted"
 * @param failure what the test threw, or null
 * @param steps the recording, finished
 */
public record UserStepsReport(String testClass, String testMethod, String displayName, String tool, String status,
        Throwable failure, StepRecorder steps) {

    public static final int SCHEMA_VERSION = 1;
    public static final String TEXT_FILE = "user-steps.txt";
    public static final String JSON_FILE = "user-steps.json";

    private static final String PASSED_MARK = "✔";
    private static final String FAILED_MARK = "✘";
    private static final String INDENT = "   ";

    /** Writes both files into the directory, creating it. */
    public List<Path> write(Path directory) throws IOException {
        Files.createDirectories(directory);
        Path text = directory.resolve(TEXT_FILE);
        Path json = directory.resolve(JSON_FILE);
        Files.writeString(text, text(), StandardCharsets.UTF_8);
        Files.writeString(json, json(), StandardCharsets.UTF_8);
        return List.of(text, json);
    }

    // ---------------------------------------------------------------- text

    /**
     * <pre>
     * ✘ EditPersonTest › Editing a person in the dialog updates the grid   playwright · 10.8 s
     *    1  open People
     *    2  Edit Alan Turing
     *       2.1  click row where Name is “Alan Turing” in grid
     *    3  see notification “Saved Alan M. Turing”   ✘
     *    ✘ AssertionError: Expected …
     *      at EditPersonTest.java:13 (editsAPersonInTheDialog)
     * </pre>
     *
     * A Unified failure with a suggestion gets its {@code Did you mean} line under the {@code ✘} line, in the
     * failure message's wording; its Near Misses stay in the message and {@code user-steps.json}. An action's View
     * Changes are listed under it (ADR 0027): at most {@value ViewDiff#LISTED}, or {@code (changed nothing)}.
     */
    public String text() {
        return text(true);
    }

    /**
     * {@link #text()}, with or without each action's View Changes: the CI log leaves them out for a test that
     * passed (#801).
     */
    public String text(boolean viewChanges) {
        StringBuilder sb = new StringBuilder();
        sb.append(status.equals("failed") ? FAILED_MARK : status.equals("aborted") ? "–" : PASSED_MARK)
                .append(' ').append(scenario()).append(INDENT).append(tool).append(" · ")
                .append(seconds(steps.durationNanos())).append('\n');
        List<Entry> entries = steps.entries();
        if (entries.isEmpty()) {
            sb.append(INDENT).append("(no User Steps)\n");
        }
        logs(sb, steps.logsBeforeFirstEntry(), 1);
        text(sb, entries, 1, viewChanges);
        takenOver(sb);
        if (steps.logLinesLeftOut() > 0) {
            sb.append(INDENT).append(LOG_MARK).append(" … ").append(steps.logLinesLeftOut())
                    .append(" more log lines left out\n");
        }
        if (failure != null && status.equals("failed")) {
            sb.append(INDENT).append(FAILED_MARK).append(' ').append(steps.mask(firstLine(failure))).append('\n');
            if (failure instanceof UnifiedAssertionError unified) {
                changedBy(sb, unified);
            }
            if (failure instanceof UnifiedAssertionError unified && unified.getSuggestion().isPresent()) {
                sb.append(INDENT).append("  Did you mean  ").append(steps.mask(unified.getSuggestion().get()))
                        .append('\n');
            }
            List<CallSite> codePath = codePath();
            if (!codePath.isEmpty()) {
                sb.append(INDENT).append("  at ").append(String.join(" ← ", codePath.stream().map(String::valueOf).toList()))
                        .append('\n');
            }
        }
        return sb.toString();
    }

    /** Marks a warning or error line under the entry during which it was logged. */
    static final String LOG_MARK = "⚠";
    /** What starts an Unnamed Control's line under the step that first showed it (ADR 0038). */
    static final String UNNAMED_PREFIX = LOG_MARK + " unnamed: ";
    /** Marks an INFO or DEBUG line, which only a Replay keeps. */
    static final String INFO_MARK = "·";

    /** {@code ⚠ server ERROR PersonService: Could not save (IllegalStateException: no id)}, one line each. */
    private void logs(StringBuilder sb, List<StepRecorder.LogLine> lines, int depth) {
        for (StepRecorder.LogLine line : lines) {
            sb.append(indent(depth)).append(line.isError() || "WARN".equals(line.level()) ? LOG_MARK : INFO_MARK)
                    .append(' ').append(steps.mask(line.text())).append('\n');
        }
    }

    private void text(StringBuilder sb, List<Entry> entries, int depth, boolean viewChanges) {
        String indent = indent(depth);
        for (Entry entry : entries) {
            switch (entry) {
                case Step step -> {
                    sb.append(indent).append(withMark(line(step.index(), step.window(),
                            steps.mask(step.phrase().render()), step.status() == Status.FAILED), viewChanges ? mark(step) : null))
                            .append('\n');
                    List<String> listed = viewChanges ? listed(step) : null;
                    if (listed != null) {
                        viewChanges(sb, listed, depth + 1);
                    }
                    String misplaced = viewChanges ? misplacedSuggestion(step) : null;
                    if (misplaced != null) {
                        sb.append(indent(depth + 1)).append(suggestLine(misplaced, null)).append('\n');
                    }
                    logs(sb, steps.logs(step), depth + 1);
                    step.unnamed().forEach(line -> sb.append(indent(depth + 1)).append(UNNAMED_PREFIX)
                            .append(oneLine(line)).append('\n'));
                }
                case Group group -> {
                    sb.append(indent).append(line(group.index(), group.window(), steps.mask(group.text()), failedItself(group)))
                            .append('\n');
                    logs(sb, steps.logs(group), depth + 1);
                    text(sb, group.children(), depth + 1, viewChanges);
                }
                case Gap gap -> {
                    sb.append(indent).append(line(null, gap.window(), gap.text(), gap.status() == Status.FAILED))
                            .append('\n');
                    logs(sb, steps.logs(gap), depth + 1);
                }
            }
        }
    }

    /**
     * A Unified failure's {@code Changed by} under its {@code ✘} line, in the failure message's wording (#832): the
     * header, then the View Changes indented under it, as the message shows them.
     */
    private void changedBy(StringBuilder sb, UnifiedAssertionError failure) {
        UnifiedAssertionError.ChangedBy changedBy = failure.getChangedBy().orElse(null);
        if (changedBy == null) {
            return;
        }
        List<String> shown = com.vaadin.testing.unified.internal.failures.FailureMessage.changedBy(
                changedBy.step(), changedBy.stepNumber(), changedBy.viewChanges(), changedBy.viewChanges().size(),
                changedBy.onlyStated());
        sb.append(INDENT).append("  Changed by    ").append(oneLine(steps.mask(shown.get(0)))).append('\n');
        shown.stream().skip(1).forEach(line -> sb.append(INDENT).append(" ".repeat(18))
                .append(oneLine(steps.mask(line))).append('\n'));
    }

    /**
     * An action's View Changes under it, one line each, as {@link ViewDiff#listed} lists them; {@code (changed
     * nothing)} when there are none. The run summary lists those it reads back from {@code user-steps.json} with it.
     */
    static void viewChanges(StringBuilder sb, List<String> listed, int depth) {
        for (String change : listed.isEmpty() ? List.of(ViewDiff.CHANGED_NOTHING) : listed) {
            sb.append(indent(depth)).append(oneLine(change)).append('\n');
        }
    }

    /** The line with a mark after it, {@code ⚠ Partly asserted (1/3)}; the line alone without one. */
    static String withMark(String line, String mark) {
        return mark == null ? line : line + INDENT + mark;
    }

    /**
     * What a step's line says of its Assertion Status (ADR 0027, #830): an action's status, or a Misplaced
     * Assertion's {@code ⚠ Misplaced assertion: click button “Save” didn't change it}. Null for neither.
     */
    private String mark(Step step) {
        if (step.assertionStatus() != null) {
            return step.assertionStatus().mark();
        }
        return step.misplacedAfter() == null ? null
                : LOG_MARK + " " + AssertionStatus.misplaced(steps.mask(step.misplacedAfter().phrase().render()));
    }

    /** What a Misplaced Assertion suggests (#831); null for a step that is none. */
    private String misplacedSuggestion(Step step) {
        Step after = step.misplacedAfter();
        return after == null ? null
                : AssertionStatus.misplacedSuggestion(after.index(), steps.mask(after.phrase().render()));
    }

    /**
     * The lines listed under an action: its View Changes as {@link ViewDiff#listed} lists them, each that no
     * assertion reads marked {@code No assertion}. Null for a step without a View Diff, and for an action whose only
     * change is the one it states itself, which lists nothing.
     */
    private List<String> listed(Step step) {
        ViewDiff diff = step.viewDiff();
        if (diff == null || diff.onlyStated()) {
            return null;
        }
        AssertionStatus status = step.assertionStatus();
        List<String> lines = new ArrayList<>(listed(diff.changes().stream().map(c -> steps.mask(c.text())).toList(),
                diff.changes().stream().map(c -> status != null && status.noAssertion(c)).toList(),
                diff.changes().stream().map(c -> status == null ? null : status.suggestion(c)).toList(),
                where(step.callSite()), diff.changes().size()));
        diff.notRead().forEach(line -> lines.add(steps.mask(line)));
        return lines;
    }

    /** Where a suggested assertion is pasted: after the action's line, {@code EditPersonTest.java:42}; null unknown. */
    static String where(String file, int line) {
        return file == null || line < 0 ? null : file + ":" + line;
    }

    private static String where(CallSite site) {
        return site == null ? null : where(site.file(), site.line());
    }

    /** What a suggested assertion's line starts with (#831). */
    static final String SUGGEST = "suggest: ";

    /**
     * The line of a suggested assertion under its View Change, indented, not counted in the cap:
     * {@code   suggest: assertThat(..).hasValue("15")   after EditPersonTest.java:42}.
     */
    static String suggestLine(String suggestion, String where) {
        return "  " + SUGGEST + suggestion + (where == null ? "" : INDENT + "after " + where);
    }

    /**
     * The lines listed for an action's View Changes, as {@link ViewDiff#listed(List, int)} lists them, each listed
     * one that no assertion reads followed by {@code No assertion}, and by its suggested assertion's line when it
     * has one (#831).
     *
     * @param noAssertion for each of {@code texts}, whether no assertion reads it
     * @param suggestions for each of {@code texts}, the assertion suggested for it, or null
     * @param where where to paste them: after the action's line, {@code EditPersonTest.java:42}; null unknown
     */
    static List<String> listed(List<String> texts, List<Boolean> noAssertion, List<String> suggestions, String where,
            int total) {
        List<String> listed = ViewDiff.listed(texts, total);
        List<String> lines = new java.util.ArrayList<>();
        for (int i = 0; i < listed.size(); i++) {
            boolean change = i < Math.min(ViewDiff.LISTED, texts.size());
            if (change && Boolean.TRUE.equals(noAssertion.get(i))) {
                lines.add(withMark(listed.get(i), AssertionStatus.NO_ASSERTION));
                if (suggestions.get(i) != null) {
                    lines.add(suggestLine(suggestions.get(i), where));
                }
            } else {
                lines.add(listed.get(i));
            }
        }
        return lines;
    }

    /**
     * Whether a Backend Step failed in its own work, not in a User Step inside it, which carries the mark instead.
     * A User Task is never marked itself.
     */
    private static boolean failedItself(Group group) {
        return group.backend() && group.status() == Status.FAILED && !anyFailed(group.children());
    }

    private static boolean anyFailed(List<Entry> entries) {
        for (Entry entry : entries) {
            boolean failed = switch (entry) {
                case Step step -> step.status() == Status.FAILED;
                case Group group -> group.status() == Status.FAILED;
                case Gap gap -> gap.status() == Status.FAILED;
            };
            if (failed) {
                return true;
            }
        }
        return false;
    }

    /**
     * One entry of the list, without its indent: {@code 2.1  [window 2] fill text field “Name” with “Alan”   ✘}.
     * The run summary renders the entries it reads back from {@code user-steps.json} with it, so both read alike.
     *
     * @param index the entry's index, or null for a gap
     * @param window the window, or null for the test's first window
     * @param text the step's text, the group's name or the gap's text, already masked
     * @param failed whether to mark it failed; groups are not marked, their failed entry is
     */
    static String line(String index, String window, String text, boolean failed) {
        return (index == null ? "" : index + "  ") + window(window) + oneLine(text)
                + (failed ? INDENT + FAILED_MARK : "");
    }

    /** The indent of the list at a nesting depth. */
    static String indent(int depth) {
        return INDENT.repeat(depth);
    }

    /** Line breaks in a value or step name would break the list: they read as spaces. */
    private static String oneLine(String text) {
        return text.replaceAll("\\s*\\R\\s*", " ");
    }

    private static String window(String window) {
        return window == null ? "" : "[" + window + "] ";
    }

    /** {@code EditPersonTest › Editing a person in the dialog updates the grid}. */
    private String scenario() {
        String simple = testClass.substring(testClass.lastIndexOf('.') + 1).replace('$', '.');
        return simple + " › " + steps.maskScenario(displayName);
    }

    private static String seconds(long nanos) {
        return String.format(Locale.ROOT, "%.1f s", nanos / 1e9);
    }

    /**
     * {@code AssertionError: first line of the message}; for a Unified failure, its summary ({@code Expected …,
     * found …}): its message's first line is the scenario, which the report already names.
     */
    private static String firstLine(Throwable t) {
        String message = t instanceof UnifiedAssertionError unified ? unified.getSummary() : t.getMessage();
        String line = message == null ? "" : message.lines().findFirst().orElse("");
        line = line.length() > 300 ? line.substring(0, 299) + "…" : line;
        return t.getClass().getSimpleName() + (line.isEmpty() ? "" : ": " + line);
    }

    /**
     * Where the failure happened, outermost first: the step groups' call sites, then the failed User Step's, or
     * the first line of the failure's own stack trace outside the Unified API.
     */
    public List<CallSite> codePath() {
        if (failure == null) {
            return List.of();
        }
        Step failed = steps.stepThatThrew(failure);
        if (failed != null) {
            return failed.codePath();
        }
        List<CallSite> path = new ArrayList<>();
        for (Group group : steps.groupsThatThrew(failure)) {
            if (group.callSite() != null) {
                path.add(group.callSite());
            }
        }
        CallSite.of(failure).ifPresent(path::add);
        return path;
    }

    // ---------------------------------------------------------------- JSON

    public String json() {
        Json json = new Json();
        json.open('{');
        json.field("schemaVersion", SCHEMA_VERSION);
        json.field("testClass", testClass);
        json.field("testMethod", testMethod);
        json.field("displayName", steps.maskScenario(displayName));
        json.field("tool", tool);
        if (steps.parityCheck()) {
            json.bool("parityCheck", true);
        }
        json.optional("browser", steps.browser());
        if (!steps.viewDiffs()) {
            // no view was taken: the Unnamed Controls were not looked for (ADR 0038)
            json.bool("viewDiffs", false);
        }
        if (steps.invocation() != null) {
            json.field("invocation", steps.invocation());
        }
        if (steps.revision() != null) {
            json.field("commit", steps.revision().commit());
            json.optional("uncommittedChanges", steps.revision().uncommitted());
        }
        if (steps.viewport() != null) {
            json.key("viewport").open('{');
            json.field("name", steps.viewport().name());
            json.field("width", steps.viewport().width());
            json.field("height", steps.viewport().height());
            json.bool("fixed", steps.viewportFixed());
            json.close('}');
        }
        json.field("status", status);
        json.optional("replay", steps.scenarioReplayLine());
        json.field("startedAt", steps.startedAt().toString());
        json.field("durationMs", steps.durationNanos() / 1_000_000);
        json.field("stepCount", steps.stepCount());
        if (steps.videoRecorded()) {
            json.key("video").open('{');
            json.field("file", com.vaadin.testing.unified.spi.AdapterSession.VIDEO_FILE);
            json.close('}');
        } else if (steps.videoMissing() != null) {
            json.key("video").open('{');
            json.field("missing", steps.videoMissing());
            json.close('}');
        }
        if (steps.readsBeforeFirstEntry() > 0) {
            json.field("readsBeforeFirstEntry", steps.readsBeforeFirstEntry());
        }
        logs(json, "logsBeforeFirstEntry", steps.logsBeforeFirstEntry());
        if (steps.logLinesLeftOut() > 0) {
            json.field("logLinesLeftOut", steps.logLinesLeftOut());
        }
        if (failure != null && status.equals("failed")) {
            json.key("failure").open('{');
            json.field("type", failure.getClass().getName());
            json.field("message", steps.mask(failure.getMessage()));
            Step failed = steps.stepThatThrew(failure);
            if (failed != null) {
                json.field("stepIndex", failed.index());
                json.field("stepNumber", failed.number());
            }
            json.key("codePath").open('[');
            codePath().forEach(site -> callSite(json, site));
            json.close(']');
            highlight(json, steps.failureHighlight());
            if (!steps.failureEvidence().isEmpty()) {
                json.key("evidence").open('[');
                steps.failureEvidence().forEach(json::value);
                json.close(']');
            }
            if (failure instanceof UnifiedAssertionError unified) {
                json.optional("expected", steps.mask(unified.getExpected()));
                json.optional("found", steps.mask(unified.getFound()));
                if (!unified.getNearMisses().isEmpty()) {
                    json.key("nearMisses").open('[');
                    unified.getNearMisses().forEach(n -> json.value(steps.mask(n)));
                    json.close(']');
                }
                json.optional("suggestion", steps.mask(unified.getSuggestion().orElse(null)));
                json.optional("lookup", unified.getSuggestion().isPresent() ? steps.mask(unified.parts().lookup()) : null);
                json.optional("cause", steps.mask(unified.parts().cause()));
                changedBy(json, unified.parts().changedBy());
            }
            json.optional("replay", steps.replayLine());
            json.close('}');
        }
        StepRecorder.ReplayEvidence replay = steps.replayEvidence();
        if (replay != null) {
            json.key("replayEvidence").open('{');
            json.key("debugPackages").open('[');
            replay.debugPackages().forEach(json::value);
            json.close(']');
            json.key("leftOut").open('[');
            replay.leftOut().forEach((evidence, why) -> {
                json.open('{');
                json.field("evidence", evidence.key());
                json.field("why", why);
                json.close('}');
            });
            json.close(']');
            takenOver(json);
            // pairing (#905): who drove last, and the steps the page was used by hand before while held
            json.optional("driver", steps.driver());
            List<String> hands = steps.handActionsBefore();
            if (!hands.isEmpty()) {
                json.key("handActionsBefore").open('[');
                hands.forEach(json::value);
                json.close(']');
            }
            List<java.util.Map<String, String>> conversation = steps.conversation();
            if (!conversation.isEmpty()) {
                json.key("conversation").open('[');
                for (java.util.Map<String, String> entry : conversation) {
                    json.open('{');
                    for (String key : List.of("at", "from", "kind", "text")) {
                        json.field(key, entry.get(key));
                    }
                    if (entry.get("via") != null) {
                        // the person's command from the served report's live panel (#1068)
                        json.field("via", entry.get("via"));
                    }
                    json.close('}');
                }
                json.close(']');
            }
            json.close('}');
        }
        List<AssertionStatus.Finding> findings = steps.assertionFindings();
        if (!findings.isEmpty()) {
            json.key("findings").open('[');
            for (AssertionStatus.Finding finding : findings) {
                json.open('{');
                json.field("kind", finding.kind());
                json.field("stepIndex", finding.step().index());
                json.field("stepNumber", finding.step().number());
                json.field("text", finding.text());
                json.close('}');
            }
            json.close(']');
        }
        json.key("steps");
        entries(json, steps.entries());
        json.close('}');
        return json.toString() + "\n";
    }

    private void entries(Json json, List<Entry> entries) {
        json.open('[');
        for (Entry entry : entries) {
            json.open('{');
            switch (entry) {
                case Step step -> {
                    Phrase phrase = step.phrase();
                    json.field("type", "step");
                    json.field("index", step.index());
                    json.field("number", step.number());
                    json.field("text", steps.mask(phrase.render()));
                    json.field("verb", phrase.verb());
                    StepTarget target = phrase.target();
                    if (target != null) {
                        json.field("kind", target.kind());
                        json.optional("name", steps.mask(target.name()));
                        json.optional("nameFrom", target.nameFrom());
                        if (!target.filters().isEmpty()) {
                            json.key("filters").open('[');
                            target.filters().forEach(f -> json.value(steps.mask(f)));
                            json.close(']');
                        }
                        if (target.position() > 0) {
                            json.field("position", target.position());
                        }
                        json.optional("scope", steps.mask(target.scope()));
                    }
                    if (!phrase.values().isEmpty()) {
                        json.key("values").open('[');
                        phrase.values().forEach(v -> json.value(steps.mask(v)));
                        json.close(']');
                    }
                    common(json, step.window(), step.status(), step.durationNanos(), step.callSite(), step.error());
                    // in a Replay, the code that ran in place of the test's own (#907)
                    json.optional("edited", step.edited() == null ? null : steps.mask(step.edited()));
                    replayMarks(json, step.retried(), step.bypassed());
                    json.optional("snapshot", step.snapshot());
                    json.optional("view", step.view());
                    highlight(json, step.highlight());
                    video(json, step);
                    layout(json, step.layout());
                    if (!step.unnamed().isEmpty()) {
                        json.key("unnamed").open('[');
                        step.unnamed().forEach(json::value);
                        json.close(']');
                    }
                    viewChanges(json, step.viewDiff(), step.assertionStatus());
                    assertionStatus(json, step);
                    readsAfter(json, step);
                }
                case Group group -> {
                    json.field("type", group.backend() ? "backend" : "group");
                    json.field("index", group.index());
                    json.field("name", steps.mask(group.name()));
                    if (group.backend()) {
                        json.field("text", steps.mask(group.text()));
                    }
                    common(json, group.window(), group.status(), group.durationNanos(), group.callSite(),
                            group.error());
                    replayMarks(json, group.retried(), group.bypassed());
                    readsAfter(json, group);
                    json.key("steps");
                    entries(json, group.children());
                }
                case Gap gap -> {
                    json.field("type", "gap");
                    json.field("text", gap.text());
                    json.field("reason", gap.reason());
                    json.field("count", gap.count());
                    common(json, gap.window(), gap.status(), -1, gap.callSite(), gap.error());
                    readsAfter(json, gap);
                }
            }
            json.close('}');
        }
        json.close(']');
    }

    /** What the automatic layout checks measured during the step (ADR 0011). */
    private void layout(Json json, StepRecorder.Layout layout) {
        if (layout == null) {
            return;
        }
        json.key("layout").open('{');
        json.field("point", layout.point());
        json.optional("screenshot", layout.screenshot());
        json.key("findings").open('[');
        for (StepRecorder.LayoutFinding finding : layout.findings()) {
            json.open('{');
            json.field("kind", finding.kind());
            json.field("text", steps.mask(finding.text()));
            json.key("box").open('[');
            finding.box().forEach(n -> json.number(n));
            json.close(']');
            json.close('}');
        }
        json.close(']');
        if (!layout.components().isEmpty()) {
            json.key("components").open('[');
            for (StepRecorder.LayoutComponent component : layout.components()) {
                json.open('{');
                json.field("line", steps.mask(component.line()));
                json.field("reach", component.reach());
                json.optional("by", component.by() == null ? null : steps.mask(component.by()));
                json.close('}');
            }
            json.close(']');
        }
        json.close('}');
    }

    /**
     * A Unified failure's {@code Changed by} (#832): the action, by its index and number, in words, and its View
     * Changes as the steps have theirs; {@code onlyStated} when its only change is the one it states itself (#888).
     * None without it.
     */
    private void changedBy(Json json, com.vaadin.testing.unified.internal.failures.FailureParts.ChangedBy changedBy) {
        if (changedBy == null) {
            return;
        }
        json.key("changedBy").open('{');
        json.field("stepIndex", changedBy.stepIndex());
        json.field("stepNumber", changedBy.stepNumber());
        json.field("step", steps.mask(changedBy.step()));
        viewChanges(json, changedBy.viewDiff(), null);
        if (changedBy.onlyStated()) {
            json.bool("onlyStated", true);
        }
        json.close('}');
    }

    /**
     * An action's View Changes (ADR 0027): each one's change ({@code +}, {@code -}, {@code ~}), kind, name, changed
     * states, the components it counts, and its line, the Unified Console's {@code changes}. The first
     * {@value ViewDiff#KEPT}, then how many are left out. None for a step without a View Diff.
     */
    private void viewChanges(Json json, ViewDiff diff, AssertionStatus status) {
        if (diff == null) {
            return;
        }
        List<ViewDiff.ViewChange> kept = diff.changes().subList(0, Math.min(ViewDiff.KEPT, diff.changes().size()));
        json.key("viewChanges").open('[');
        for (ViewDiff.ViewChange change : kept) {
            json.open('{');
            json.field("change", change.change().sign());
            json.field("kind", change.kind());
            json.optional("name", steps.mask(change.name()));
            json.key("states").open('[');
            for (ViewDiff.StateChange state : change.states()) {
                json.open('{');
                json.field("state", state.state());
                json.field("from", steps.mask(state.from()));
                json.field("to", steps.mask(state.to()));
                json.close('}');
            }
            json.close(']');
            if (change.contents() > 0) {
                json.field("contents", change.contents());
            }
            json.field("text", steps.mask(change.text()));
            if (status != null && status.noAssertion(change)) {
                json.bool("noAssertion", true);
                json.optional("suggestion", status.suggestion(change));
            }
            json.close('}');
        }
        json.close(']');
        if (diff.changes().size() > kept.size()) {
            json.field("viewChangesLeftOut", diff.changes().size() - kept.size());
        }
        if (diff.stated()) {
            json.bool("statedChange", true);
        }
        if (!diff.notRead().isEmpty()) {
            // the Templates one of the views couldn't read (#1014), listed after the View Changes
            json.key("templatesNotRead").open('[');
            diff.notRead().forEach(line -> json.value(steps.mask(line)));
            json.close(']');
        }
    }

    /**
     * An action's Assertion Status ({@code status}, {@code asserted}, {@code changes}, {@code text}), or a
     * Misplaced Assertion's action ({@code afterIndex}, {@code afterNumber}) and words (ADR 0027, #830).
     */
    private void assertionStatus(Json json, Step step) {
        AssertionStatus status = step.assertionStatus();
        if (status != null) {
            json.key("assertionStatus").open('{');
            json.field("status", status.status().key());
            json.field("asserted", status.asserted());
            json.field("changes", status.changes());
            json.field("text", status.text());
            json.close('}');
        }
        Step after = step.misplacedAfter();
        if (after != null) {
            json.key("misplacedAssertion").open('{');
            json.field("afterIndex", after.index());
            json.field("afterNumber", after.number());
            json.field("text", AssertionStatus.misplaced(steps.mask(after.phrase().render())));
            json.field("suggestion", misplacedSuggestion(step));
            json.close('}');
        }
    }

    /**
     * Where a step starts in the Video Walkthrough, and its Step Target's box there before it acted (ADR 0036);
     * nothing without a video.
     */
    private static void video(Json json, Step step) {
        if (step.videoStartMillis() < 0) {
            return;
        }
        json.key("video").open('{');
        json.field("startMs", step.videoStartMillis());
        highlight(json, "box", step.videoBox());
        json.close('}');
    }

    /** Where a screenshot shows its Step Target: a box in fractions of the image, or why there is none. */
    static void highlight(Json json, com.vaadin.testing.unified.spi.Highlight highlight) {
        highlight(json, "highlight", highlight);
    }

    private static void highlight(Json json, String key, com.vaadin.testing.unified.spi.Highlight highlight) {
        if (highlight == null) {
            return;
        }
        json.key(key).open('{');
        if (highlight.missing() != null) {
            json.field("missing", highlight.missing());
        } else {
            json.fraction("x", highlight.x());
            json.fraction("y", highlight.y());
            json.fraction("width", highlight.width());
            json.fraction("height", highlight.height());
        }
        json.close('}');
    }

    /** Before a group's {@code steps}, so the file reads in the order things happened. */
    private void readsAfter(Json json, Entry entry) {
        int reads = steps.readsAfter(entry);
        if (reads > 0) {
            json.field("readsAfter", reads);
        }
        logs(json, "logs", steps.logs(entry));
    }

    /**
     * A Replay taken over (#937): {@code "takenOver": {"before": "3", "since": …, "moments": [{"at": …,
     * "handActions": 4, "screenshot": "steps/taken-over-1.png", "changes": […], "logs": […]}, …]}}, the moments in
     * the order they happened. Nothing for a Replay that wasn't.
     */
    private void takenOver(Json json) {
        String before = steps.takenOverAt();
        if (before == null) {
            return;
        }
        json.key("takenOver").open('{');
        json.field("before", before);
        java.time.Instant since = steps.takenOverSince();
        json.optional("since", since == null ? null : since.toString());
        json.key("moments").open('[');
        for (StepRecorder.Moment moment : steps.moments()) {
            json.open('{');
            json.field("at", moment.at().toString());
            json.field("handActions", moment.handActions());
            json.optional("screenshot", moment.screenshot());
            if (moment.changes() != null) {
                json.key("changes").open('[');
                moment.changes().forEach(json::value);
                json.close(']');
            }
            logs(json, "logs", moment.logs());
            json.close('}');
        }
        json.close(']');
        json.close('}');
    }

    /**
     * A Replay taken over (#937), after its steps: {@code ⇢ taken over before step 3, explored by hand}, then each
     * moment with its hand actions, its View Changes and its log lines.
     */
    private void takenOver(StringBuilder sb) {
        String before = steps.takenOverAt();
        if (before == null) {
            return;
        }
        List<StepRecorder.Moment> moments = steps.moments();
        sb.append(INDENT).append(TAKEN_OVER_MARK).append(" taken over before step ").append(before)
                .append(", explored by hand: ").append(moments.size()).append(moments.size() == 1 ? " moment" : " moments")
                .append('\n');
        java.time.format.DateTimeFormatter time = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                .withZone(java.time.ZoneId.systemDefault());
        for (StepRecorder.Moment moment : moments) {
            sb.append(indent(2)).append(time.format(moment.at())).append(" · ")
                    .append(moment.handActions() == 0 ? "no hand action"
                            : moment.handActions() + (moment.handActions() == 1 ? " hand action" : " hand actions"))
                    .append('\n');
            if (moment.changes() != null) {
                viewChanges(sb, moment.changes(), 3);
            }
            logs(sb, moment.logs(), 3);
        }
    }

    /** Marks where a Replay was taken over (#937). */
    static final String TAKEN_OVER_MARK = "⇢";

    private void logs(Json json, String key, List<StepRecorder.LogLine> lines) {
        if (lines.isEmpty()) {
            return;
        }
        json.key(key).open('[');
        for (StepRecorder.LogLine line : lines) {
            json.open('{');
            json.field("source", line.source());
            json.field("level", line.level());
            json.optional("logger", line.logger());
            json.field("message", steps.mask(line.message() == null ? "" : line.message()));
            json.optional("error", steps.mask(line.error()));
            json.field("text", steps.mask(line.text()));
            json.close('}');
        }
        json.close(']');
    }

    /** In a Replay, a step that ran again after it failed while held, or was moved past (#908); nothing otherwise. */
    private static void replayMarks(Json json, boolean retried, boolean bypassed) {
        if (retried) {
            json.bool("retried", true);
        }
        if (bypassed) {
            json.bool("bypassed", true);
        }
    }

    private void common(Json json, String window, Status status, long durationNanos, CallSite callSite,
            Throwable error) {
        json.optional("window", window);
        json.field("status", status.name().toLowerCase(Locale.ROOT));
        if (durationNanos >= 0) {
            json.field("durationMs", durationNanos / 1_000_000);
        }
        if (callSite != null) {
            json.key("callSite");
            callSite(json, callSite);
        }
        if (error != null) {
            json.field("error", steps.mask(firstLine(error)));
        }
    }

    private static void callSite(Json json, CallSite site) {
        json.open('{');
        json.optional("file", site.file());
        json.field("line", site.line());
        json.field("className", site.className());
        json.field("method", site.method());
        json.close('}');
    }

    /** A minimal JSON writer, two-space indented. */
    static final class Json {
        private final StringBuilder sb = new StringBuilder();
        private final List<Boolean> first = new ArrayList<>();
        private boolean afterKey;

        Json open(char bracket) {
            beforeValue();
            sb.append(bracket);
            first.add(true);
            return this;
        }

        Json close(char bracket) {
            boolean empty = first.remove(first.size() - 1);
            if (!empty) {
                newline();
            }
            sb.append(bracket);
            return this;
        }

        Json key(String key) {
            beforeValue();
            string(key);
            sb.append(": ");
            afterKey = true;
            return this;
        }

        void field(String key, String value) {
            key(key);
            value(value);
        }

        void field(String key, long value) {
            key(key);
            beforeValue();
            sb.append(value);
        }

        /** A number in an array, as written, without a needless {@code .0}. */
        void number(double value) {
            beforeValue();
            sb.append(value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value));
        }

        void bool(String key, boolean value) {
            key(key);
            beforeValue();
            sb.append(value);
        }

        /** A fraction from 0 to 1, to four places: a tenth of a pixel on a 1000-pixel image. */
        void fraction(String key, double value) {
            key(key);
            beforeValue();
            sb.append(String.format(java.util.Locale.ROOT, "%.4f", value));
        }

        void optional(String key, String value) {
            if (value != null) {
                field(key, value);
            }
        }

        void value(String value) {
            beforeValue();
            if (value == null) {
                sb.append("null");
            } else {
                string(value);
            }
        }

        /** A value read back from JSON, written as it was: an object, an array, a string, a number, a boolean or null. */
        void any(Object value) {
            if (value instanceof Map<?, ?> map) {
                open('{');
                map.forEach((k, v) -> {
                    key(String.valueOf(k));
                    any(v);
                });
                close('}');
            } else if (value instanceof List<?> list) {
                open('[');
                list.forEach(this::any);
                close(']');
            } else if (value instanceof String s) {
                value(s);
            } else {
                beforeValue();
                sb.append(value);
            }
        }

        private void beforeValue() {
            if (afterKey) {
                afterKey = false;
                return;
            }
            if (!first.isEmpty()) {
                int last = first.size() - 1;
                if (!first.get(last)) {
                    sb.append(',');
                }
                first.set(last, false);
                newline();
            }
        }

        private void newline() {
            sb.append('\n').append("  ".repeat(first.size()));
        }

        private void string(String s) {
            sb.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (c < 0x20) {
                            sb.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                    }
                }
            }
            sb.append('"');
        }

        @Override
        public String toString() {
            return sb.toString();
        }
    }
}
