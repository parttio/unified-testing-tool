package com.vaadin.testing.unified.internal.steps;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The run's {@code summary.md} (spec chapter 12, "Reports"), built from the {@code user-steps.json} of the run's
 * tests: a header with the counts, then what the report's To do list says, in the same order (ADR 0041, #1086),
 * then "Changed in this PR" when a base ref is known, the failed tests, then the passing tests without a check. A changed scenario's User Steps are diffed against the {@link BaseRun} when
 * there is one.
 * Passing scenarios count in the header only: a run's list of them is long to scroll past on the job summary,
 * and each one's User Steps are in its own {@code user-steps.txt}.
 *
 * @param tool the Testing Tool as shown, {@code Playwright}
 * @param scenarios the run's tests that injected a {@code UnifiedPage}
 * @param disabled how many Unified UI Tests the run skipped without running them; aborted scenarios count as
 *        skipped too
 * @param changes the files changed against the base ref, or null outside a PR
 * @param base the base branch's last run, to compare a changed scenario's User Steps with; null when none was
 *        asked for ({@code vaadin.testing.user-steps.baseline-dir} unset)
 * @param comparisons this run against runs of the same tests on other Testing Tools, one per tool; empty when
 *        none was asked for ({@code vaadin.testing.user-steps.compare-dir} unset) or found
 * @param revision the code this run tested, or null when git doesn't say
 */
public record RunSummary(String tool, List<ScenarioResult> scenarios, int disabled, ChangedFiles changes,
        BaseRun base, List<RunComparison> comparisons, Revision revision) {

    public static final String FILE = "summary.md";

    private static final Comparator<ScenarioResult> ORDER = Comparator.comparing(ScenarioResult::testClass)
            .thenComparing(ScenarioResult::startedAt).thenComparing(ScenarioResult::evidencePath);

    public RunSummary {
        scenarios = scenarios.stream().sorted(ORDER).toList();
    }

    /** Without a base run: changed scenarios show their User Steps in full. */
    public RunSummary(String tool, List<ScenarioResult> scenarios, int disabled, ChangedFiles changes) {
        this(tool, scenarios, disabled, changes, null);
    }

    /** Without this run's revision. */
    public RunSummary(String tool, List<ScenarioResult> scenarios, int disabled, ChangedFiles changes, BaseRun base,
            List<RunComparison> comparisons) {
        this(tool, scenarios, disabled, changes, base, comparisons, null);
    }

    /** Without a run on another Testing Tool to compare with. */
    public RunSummary(String tool, List<ScenarioResult> scenarios, int disabled, ChangedFiles changes, BaseRun base) {
        this(tool, scenarios, disabled, changes, base, List.of());
    }

    public long passed() {
        return scenarios.stream().filter(ScenarioResult::passed).count();
    }

    public long failed() {
        return scenarios.stream().filter(ScenarioResult::failed).count();
    }

    public long skipped() {
        return disabled + scenarios.stream().filter(ScenarioResult::aborted).count();
    }

    /**
     * The run's To-dos, in the order to do them, as {@code summary.json} and the report have them (ADR 0041), Later
     * last.
     */
    public List<RunProblems.Problem> todos() {
        return RunProblems.of(scenarios, tool, comparisons);
    }

    /** {@code summary.md}: what the report's To do list says, in the same order, then the run in detail. */
    public String markdown() {
        return markdown(true);
    }

    /**
     * {@code summary.md}: the header; with {@code todos}, what the report's home page says, in the same order (ADR
     * 0041): the sentence, the To-dos, each linked to its page in {@code report.html}, and Later in a line; then the
     * run in detail. A Replay's summary has no To-dos, as its report has none.
     */
    public String markdown(boolean todos) {
        StringBuilder md = new StringBuilder();
        md.append("### Unified UI Tests · ").append(tool).append(" · ").append(passed()).append(" passed, ")
                .append(failed()).append(" failed, ").append(skipped()).append(" skipped\n");
        if (todos) {
            todoList(md);
        }
        if (changes != null) {
            changed(md);
        }
        List<ScenarioResult> failed = scenarios.stream().filter(ScenarioResult::failed).toList();
        if (!failed.isEmpty()) {
            md.append("\n#### Failed tests\n");
            failed.forEach(s -> failed(md, s));
        }
        comparisons.forEach(c -> compared(md, c));
        unchecked(md);
        unnamed(md);
        return md.toString();
    }

    /**
     * The To do list, as the report's home page opens with it: the sentence, then each To-do in order, {@code N.
     * <what to do>: <test> — <why>}, linked to its page ({@code report.html#todo=N}, next to {@code summary.md}),
     * then Later in a line.
     */
    private void todoList(StringBuilder md) {
        List<RunProblems.Problem> all = todos();
        List<RunProblems.Problem> todo = all.stream().filter(p -> !p.kind().equals("later")).toList();
        md.append('\n').append(markdown(RunProblems.headline(failed(), all))).append('\n');
        if (!todo.isEmpty()) {
            md.append('\n');
            for (int i = 0; i < todo.size(); i++) {
                RunProblems.Problem p = todo.get(i);
                md.append(i + 1).append(". [").append(markdown(p.name())).append("](")
                        .append(todoLink(i + 1)).append("): ").append(markdown(p.testInWords())).append(" — ")
                        .append(markdown(p.title())).append('\n');
            }
        }
        all.stream().filter(p -> p.kind().equals("later")).findFirst().ifPresent(p -> md.append("\n**Later:** ")
                .append(markdown(Character.toLowerCase(p.title().charAt(0)) + p.title().substring(1)))
                .append(", listed under *Tests without a check* below.")
                .append('\n'));
    }

    /** A To-do's page in the report, as a link from a file next to it: {@code report.html#todo=2}. */
    public static String todoLink(int number) {
        return com.vaadin.testing.unified.internal.report.UnifiedReport.FILE + "#todo=" + number;
    }

    /**
     * The comparisons alone, each under {@code #### Compared with <Testing Tool>}: what {@code CompareRuns} prints
     * for runs that have ended. Empty without a run to compare with.
     */
    public String comparisonsMarkdown() {
        StringBuilder md = new StringBuilder();
        comparisons.forEach(c -> compared(md, c));
        return md.toString();
    }

    /** At most this many scenarios that differ from another Testing Tool's run are listed; the rest are counted. */
    static final int DIFFERENCES_LISTED = 10;

    private void compared(StringBuilder md, RunComparison c) {
        Optional<ParityCheckSection> parity = ParityCheckSection.of(tool, c);
        if (parity.isPresent()) {
            parity(md, parity.get());
            return;
        }
        md.append("\n#### Compared with ").append(c.otherTool()).append("\n\n").append(comparedLead(c)).append('\n');
        md.append('\n').append(c.sameCode(revision).orElse(true) ? "" : "**Not the same code.** ")
                .append(sameCodeLine(c, RunSummary::code)).append('\n');
        for (RunComparison.Difference d : c.differences().subList(0, Math.min(DIFFERENCES_LISTED,
                c.differences().size()))) {
            md.append("\n**").append(markdown(title(d.here()))).append("** · ")
                    .append(markdown(differenceLine(d, c.otherTool()))).append("\n\n");
            d.parting().ifPresent(p -> md.append("- Parts at step ").append(p.position()).append(": ")
                    .append(partingSide(p.here(), tool)).append(", ").append(partingSide(p.there(), c.otherTool()))
                    .append('\n'));
            ScenarioResult failed = d.here().failed() ? d.here() : d.there().failed() ? d.there() : null;
            if (d.endsDifferently() && failed != null) {
                md.append("- On ").append(failed == d.here() ? tool : c.otherTool()).append(": ")
                        .append(code(error(failed.failure() == null ? Map.of() : failed.failure()))).append('\n');
            }
        }
        if (c.differences().size() > DIFFERENCES_LISTED) {
            md.append("\n… and ").append(c.differences().size() - DIFFERENCES_LISTED).append(" more, in `")
                    .append(com.vaadin.testing.unified.internal.report.UnifiedReport.FILE).append("`\n");
        }
    }

    /**
     * A Parity Check (ADR 0035): the verdict line, whether both runs are of the same code, the failures by side
     * with their hints, then the scenarios that take different User Steps (at most ten, then a count).
     */
    private void parity(StringBuilder md, ParityCheckSection p) {
        md.append("\n#### ").append(markdown(p.title())).append("\n\n").append(p.verdict()).append('\n');
        md.append('\n').append(p.comparison().sameCode(revision).orElse(true) ? "" : "**Not the same code.** ")
                .append(sameCodeLine(p.comparison(), RunSummary::code)).append('\n');
        if (p.scenarios().isEmpty()) {
            md.append("\nNo test that ran on both apps is marked `@ParityCheck`.\n");
        }
        paritySide(md, p, "Fails on the migrated app only", p.failedMigratedOnly(), true);
        paritySide(md, p, "Fails on both", p.failedBoth(), false);
        paritySide(md, p, "Fails on " + ParityCheckSection.VAADIN_8 + " only", p.failedVaadin8Only(), false);
        List<RunComparison.Difference> steps = p.differentSteps();
        if (!steps.isEmpty()) {
            md.append("\n##### Different User Steps\n");
            for (RunComparison.Difference d : steps.subList(0, Math.min(DIFFERENCES_LISTED, steps.size()))) {
                md.append("\n**").append(markdown(title(d.here()))).append("** · ").append(markdown(p.sides(d)))
                        .append("\n\n");
                d.parting().ifPresent(pt -> md.append("- Parts at step ").append(pt.position()).append(": ")
                        .append(partingSide(pt.here(), p.migrated())).append(", ")
                        .append(partingSide(pt.there(), ParityCheckSection.VAADIN_8)).append('\n'));
            }
            if (steps.size() > DIFFERENCES_LISTED) {
                md.append("\n… and ").append(steps.size() - DIFFERENCES_LISTED).append(" more, in `")
                        .append(com.vaadin.testing.unified.internal.report.UnifiedReport.FILE).append("`\n");
            }
        }
    }

    /** The failures of one side, each with where its steps part, each side's error, and its hint. */
    private static void paritySide(StringBuilder md, ParityCheckSection p, String heading,
            List<RunComparison.Difference> failures, boolean hints) {
        if (failures.isEmpty()) {
            return;
        }
        md.append("\n##### ").append(heading).append('\n');
        for (RunComparison.Difference d : failures) {
            md.append("\n**").append(markdown(title(d.here()))).append("** · ").append(markdown(p.sides(d)))
                    .append("\n\n");
            d.parting().ifPresent(pt -> md.append("- Parts at step ").append(pt.position()).append(": ")
                    .append(partingSide(pt.here(), p.migrated())).append(", ")
                    .append(partingSide(pt.there(), ParityCheckSection.VAADIN_8)).append('\n'));
            if (d.here().failed()) {
                md.append("- On ").append(p.migrated()).append(": ").append(code(error(failureOf(d.here()))))
                        .append('\n');
            }
            if (d.there().failed()) {
                md.append("- On ").append(ParityCheckSection.VAADIN_8).append(": ")
                        .append(code(error(failureOf(d.there())))).append('\n');
            }
            if (hints) {
                ParityCheckSection.hint(d.here(), d.there()).ifPresent(h -> md.append("- Hint: ")
                        .append(h.text(RunSummary::code)).append('\n'));
            }
        }
    }

    private static Map<String, Object> failureOf(ScenarioResult s) {
        return s.failure() == null ? Map.of() : s.failure();
    }

    /** {@code 118 tests ran on both Testing Tools: 1 ends differently, …}, then those that ran on one only. */
    String comparedLead(RunComparison c) {
        StringBuilder lead = new StringBuilder();
        lead.append(c.both()).append(c.both() == 1 ? " test ran" : " tests ran")
                .append(" on both Testing Tools: ");
        if (c.differences().isEmpty()) {
            lead.append("same result and same User Steps on each.");
        } else {
            lead.append(c.endDifferently()).append(c.endDifferently() == 1 ? " ends" : " end")
                    .append(" differently, ").append(c.takeDifferentSteps())
                    .append(c.takeDifferentSteps() == 1 ? " takes" : " take").append(" different User Steps.");
        }
        if (c.onlyHere() > 0 || c.onlyThere() > 0) {
            lead.append(' ').append(c.onlyHere()).append(" ran on ").append(tool).append(" only, ")
                    .append(c.onlyThere()).append(" on ").append(c.otherTool()).append(" only.");
        }
        return lead.toString();
    }

    /**
     * Whether the two runs tested the same code: {@code Both runs are of commit abc1234.}, or what each is of,
     * or that it isn't known.
     *
     * @param commit how a commit is shown, e.g. as code
     */
    String sameCodeLine(RunComparison c, java.util.function.UnaryOperator<String> commit) {
        List<Revision> others = c.otherRevisions();
        if (revision == null || others.isEmpty()) {
            String who = revision == null && others.isEmpty() ? "neither run recorded one"
                    : revision == null ? "this run recorded none" : "the " + c.otherTool() + " run recorded none";
            return "Whether both runs are of the same commit is not known: " + who + ".";
        }
        if (c.sameCode(revision).orElse(false)) {
            return "Both runs are of commit " + commit.apply(revision.shortCommit())
                    + (revision.uncommitted() == null ? "." : ", with the same uncommitted changes.");
        }
        String there = others.size() > 1
                ? "several commits (" + String.join(", ", others.stream().map(r -> commit.apply(r.shortCommit()))
                        .distinct().toList()) + ")"
                : "commit " + commit.apply(others.get(0).shortCommit()) + (others.get(0).uncommitted() == null ? ""
                        : others.get(0).commit().equals(revision.commit()) && revision.uncommitted() != null
                                ? " with other uncommitted changes" : " with uncommitted changes");
        return "This run is of commit " + commit.apply(revision.shortCommit())
                + (revision.uncommitted() == null ? "" : " with uncommitted changes") + ", the " + c.otherTool()
                + " run of " + there + ". A difference below may come from the code, not from the Testing Tool.";
    }

    /** {@code passed on Browserless, failed on Playwright}, or {@code passed on both, different User Steps}. */
    String differenceLine(RunComparison.Difference d, String otherTool) {
        if (d.endsDifferently()) {
            return d.here().status() + " on " + tool + ", " + d.there().status() + " on " + otherTool;
        }
        return d.here().status() + " on both, different User Steps";
    }

    private static String partingSide(String line, String tool) {
        return (line == null ? "no more steps" : code(line)) + " on " + tool;
    }

    /** At most this many scenarios without a check are listed; the rest are counted. */
    static final int UNCHECKED_LISTED = 10;

    /**
     * The passing scenarios that end without a check ({@link ScenarioResult#unchecked()}) and never used an Escape
     * Hatch: the ones the section lists.
     */
    public List<ScenarioResult> unchecked() {
        return scenarios.stream().filter(s -> s.unchecked().isPresent() && !s.escapeHatch()).toList();
    }

    /**
     * The passing scenarios that end without a check and recorded an Escape Hatch gap ({@link
     * ScenarioResult#escapeHatch()}): their checks may be in code the report can't see, so they are counted apart.
     */
    public List<ScenarioResult> uncheckedEscapeHatch() {
        return scenarios.stream().filter(s -> s.unchecked().isPresent() && s.escapeHatch()).toList();
    }

    private void unchecked(StringBuilder md) {
        List<ScenarioResult> unchecked = unchecked();
        List<ScenarioResult> escapeHatch = uncheckedEscapeHatch();
        if (unchecked.isEmpty() && escapeHatch.isEmpty()) {
            return;
        }
        md.append("\n#### Tests without a check\n\n");
        if (!unchecked.isEmpty()) {
            md.append(unchecked.size())
                    .append(unchecked.size() == 1 ? " passing test ends" : " passing tests end")
                    .append(" on User Steps that nothing checks: no `see` step follows them, and the test reads no")
                    .append(" value after them.\n\n");
            for (ScenarioResult s : unchecked.subList(0, Math.min(UNCHECKED_LISTED, unchecked.size()))) {
                md.append("- **").append(markdown(title(s))).append("** · ")
                        .append(uncheckedLine(s.unchecked().orElseThrow(), RunSummary::code)).append('\n');
            }
            if (unchecked.size() > UNCHECKED_LISTED) {
                md.append("- … and ").append(unchecked.size() - UNCHECKED_LISTED).append(" more, in `")
                        .append(com.vaadin.testing.unified.internal.report.UnifiedReport.FILE).append("`\n");
            }
        }
        if (!escapeHatch.isEmpty()) {
            if (!unchecked.isEmpty()) {
                md.append('\n');
            }
            List<String> names = escapeHatch.stream().limit(3).map(s -> markdown(s.displayName())).toList();
            md.append(escapeHatchLead(escapeHatch.size(), !unchecked.isEmpty())).append(": ")
                    .append(String.join(", ", names)).append(escapeHatch.size() > 3 ? ", … " : ". ")
                    .append(escapeHatchPointer(RunSummary::code)).append('\n');
        }
    }

    /**
     * Where the Escape Hatch line points the reader: {@code assertThat(..)} for checks of the UI, a Backend Step
     * for the others (ADR 0024), each name rendered by {@code code}.
     */
    static String escapeHatchPointer(java.util.function.UnaryOperator<String> code) {
        return "Their checks may be assertions the report can't see: move checks of the UI to "
                + code.apply("assertThat(..)") + ", and declare the others with " + code.apply("page.backendStep(..)")
                + ".";
    }

    /**
     * {@code <n> more used the Escape Hatch and end on User Steps the report sees no check for}, or {@code <n>
     * passing scenarios used ..} when no other scenario is listed before them.
     */
    static String escapeHatchLead(int count, boolean afterOthers) {
        return count + (afterOthers ? " more" : count == 1 ? " passing test" : " passing tests")
                + " used the Escape Hatch and " + (count == 1 ? "ends" : "end")
                + " on User Steps the report sees no check for";
    }

    /** {@code no check}, or {@code no check after: <the last steps>}: at most three steps, then the count. */
    static String uncheckedLine(ScenarioResult.Unchecked unchecked, java.util.function.UnaryOperator<String> step) {
        if (unchecked.all()) {
            return "no check";
        }
        List<String> steps = unchecked.steps();
        String shown = String.join(", ", steps.stream().limit(3).map(step).toList());
        return "no check after: " + shown + (steps.size() > 3 ? " and " + (steps.size() - 3) + " more" : "");
    }

    /** At most this many scenarios with Unnamed Controls are listed, and this many of each one's; the rest counted. */
    static final int UNNAMED_LISTED = 10;
    static final int UNNAMED_PER_SCENARIO = 3;

    /**
     * The scenarios that showed an Unnamed Control (ADR 0038), each with its own in the Findable View's words; and
     * how many scenarios took no View Diff view, so that their Unnamed Controls were not looked for.
     */
    private void unnamed(StringBuilder md) {
        List<ScenarioResult> unnamed = scenarios.stream().filter(s -> !s.unnamed().isEmpty()).toList();
        long notLookedFor = scenarios.stream().filter(s -> !s.aborted() && s.viewDiffsOff()).count();
        if (unnamed.isEmpty() && notLookedFor == 0) {
            return;
        }
        md.append("\n#### Unnamed controls\n\n");
        if (!unnamed.isEmpty()) {
            md.append(unnamed.size()).append(unnamed.size() == 1 ? " test shows" : " tests show")
                    .append(" fields, buttons or dialogs with no label, text or accessible name, which users of a")
                    .append(" screen reader can't name either.\n\n");
            for (ScenarioResult s : unnamed.subList(0, Math.min(UNNAMED_LISTED, unnamed.size()))) {
                List<String> lines = s.unnamed();
                md.append("- **").append(markdown(title(s))).append("** · ")
                        .append(String.join(", ", lines.stream().limit(UNNAMED_PER_SCENARIO).map(RunSummary::code)
                                .toList()))
                        .append(lines.size() > UNNAMED_PER_SCENARIO
                                ? " and " + (lines.size() - UNNAMED_PER_SCENARIO) + " more" : "")
                        .append('\n');
            }
            if (unnamed.size() > UNNAMED_LISTED) {
                md.append("- … and ").append(unnamed.size() - UNNAMED_LISTED).append(" more, in `")
                        .append(com.vaadin.testing.unified.internal.report.UnifiedReport.FILE).append("`\n");
            }
        }
        if (notLookedFor > 0) {
            md.append(unnamed.isEmpty() ? "" : "\n").append("Not looked for in ").append(notLookedFor)
                    .append(notLookedFor == 1 ? " test" : " tests")
                    .append(": View Diffs are off (`vaadin.testing.view-diffs=off`), and the Unnamed Controls are read")
                    .append(" from their views.\n");
        }
    }

    private void changed(StringBuilder md) {
        md.append("\n#### Changed in this PR\n\n");
        List<ScenarioResult> touched = scenarios.stream().filter(changes::touches).toList();
        if (touched.isEmpty()) {
            md.append("No test calls code changed since ").append(code(changes.baseRef())).append(".\n");
            return;
        }
        md.append(touched.size()).append(touched.size() == 1 ? " test calls" : " tests call")
                .append(" code changed since ").append(code(changes.baseRef())).append(".\n");
        if (base != null && base.isEmpty()) {
            md.append("No base run found to compare their User Steps with.\n");
        }
        for (ScenarioResult s : touched) {
            md.append("\n**").append(markdown(mark(s) + " " + title(s))).append("** · ");
            if (changes.isNew(s)) {
                md.append("new\n\n");
                steps(md, s);
            } else {
                changedSteps(md, s);
            }
        }
    }

    /**
     * A changed scenario: why it is listed, then its User Steps against the base run's when there is one, else in
     * full. A scenario whose steps didn't change gets no steps: the reviewer reads the code change instead.
     */
    private void changedSteps(StringBuilder md, ScenarioResult s) {
        Optional<StepsDiff> diff = diff(s);
        md.append("changed");
        if (diff.isEmpty()) {
            md.append(base == null || base.isEmpty() ? "" : " · not in the base run");
        } else if (diff.get().isEmpty()) {
            md.append(" · same User Steps as the base run");
        } else {
            md.append(" · User Steps +").append(diff.get().added()).append(" −").append(diff.get().removed())
                    .append(" against the base run");
        }
        md.append("\n\nCalled from changed files: ").append(String.join(", ", why(s).stream()
                .map(w -> code(w.file()) + (w.methods().isEmpty() ? "" : " (" + markdown(String.join(", ",
                        w.methods())) + ")")).toList())).append('\n');
        if (diff.isEmpty()) {
            md.append('\n');
            steps(md, s);
        } else if (!diff.get().isEmpty()) {
            String text = diff.get().text();
            String fence = fence(text);
            md.append('\n').append(fence).append("diff\n").append(text).append(fence).append('\n');
        }
    }

    /** A changed file a scenario calls from, and the methods calling from it. */
    public record Why(String file, List<String> methods) {
    }

    /** Why a scenario is under "Changed in this PR": the changed files it calls from. Empty outside a PR. */
    public List<Why> why(ScenarioResult s) {
        return changes == null ? List.of()
                : changes.callersByFile(s).entrySet().stream().map(e -> new Why(e.getKey(), e.getValue())).toList();
    }

    /** How a scenario's User Steps differ from the base run's; empty without a base run or without it in there. */
    public Optional<StepsDiff> diff(ScenarioResult s) {
        return base == null ? Optional.empty() : base.find(s).map(before -> StepsDiff.of(before, s));
    }

    private void failed(StringBuilder md, ScenarioResult s) {
        md.append("\n**").append(markdown(mark(s) + " " + title(s))).append("**\n\n");
        Map<String, Object> failure = s.failure() == null ? Map.of() : s.failure();
        Optional<Map<String, Object>> step = Optional.ofNullable(ScenarioResult.string(failure, "stepIndex"))
                .flatMap(s::entry);
        if (step.isPresent()) {
            Object number = step.get().get("number");
            md.append("- Failed at: User Step ").append(number == null ? step.get().get("index") : number).append(": ")
                    .append(code(ScenarioResult.string(step.get(), "text"))).append('\n');
        } else {
            md.append("- Failed at: outside any User Step").append(codePathEnd(failure)).append('\n');
        }
        md.append("- Error: ").append(code(error(failure))).append('\n');
        changedBy(md, ScenarioResult.changedBy(failure));
        nearMisses(md, s);
        md.append("- Evidence: ").append(code(s.evidencePath())).append('\n');
        String replay = ScenarioResult.string(failure, "replay");
        if (replay != null) {
            // a fenced block: GitHub gives it a copy button
            String fence = fence(replay);
            md.append("- Replay, holds before the failed step:\n\n  ").append(fence).append("shell\n  ")
                    .append(replay).append("\n  ").append(fence).append('\n');
            if (com.vaadin.testing.unified.internal.console.ReplayLine.note(replay).isPresent()) {
                md.append("\n  Needs the `build.gradle` snippet that forwards `-D` to the tests: [Replaying a CI failure]("
                        + com.vaadin.testing.unified.internal.console.ReplayLine.GRADLE_SNIPPET_URL + ").\n");
            }
        }
    }

    /** {@code Changed by}: the action in code, then its View Changes nested under it (#832). */
    private static void changedBy(StringBuilder md, List<String> shown) {
        if (shown == null) {
            return;
        }
        String header = shown.get(0);
        int at = header.lastIndexOf(" (User Step ");
        md.append("- Changed by: ").append(code(header.substring(0, at))).append(header.substring(at)).append('\n');
        for (String line : shown.subList(1, shown.size())) {
            md.append("  - ").append(line.startsWith("… ") ? markdown(line) : code(line)).append('\n');
        }
    }

    /** The failed lookup's Near Misses and the suggestion, from the {@code failure} object. */
    private void nearMisses(StringBuilder md, ScenarioResult s) {
        Map<String, Object> failure = s.failure() == null ? Map.of() : s.failure();
        List<String> nearMisses = failure.get("nearMisses") instanceof List<?> list
                ? list.stream().filter(String.class::isInstance).map(String.class::cast).toList() : List.of();
        if (!nearMisses.isEmpty()) {
            md.append("- Nearby: ").append(markdown(String.join(", ", nearMisses))).append('\n');
        }
        String suggestion = ScenarioResult.string(failure, "suggestion");
        if (suggestion != null) {
            md.append("- Did you mean: ").append(code(suggestion)).append('\n');
        }
    }

    /** {@code  (EditPersonTest.java:13)}: the last call site of the failure's code path, if any. */
    private static String codePathEnd(Map<String, Object> failure) {
        List<Map<String, Object>> path = ScenarioResult.entries(failure.get("codePath"));
        if (path.isEmpty()) {
            return "";
        }
        Map<String, Object> site = path.get(path.size() - 1);
        String file = ScenarioResult.string(site, "file");
        String where = file != null ? file : String.valueOf(site.get("className"));
        Object line = site.get("line");
        String at = where + (line instanceof Number n && n.intValue() >= 0 ? ":" + n : "") + " ("
                + site.get("method") + ")";
        return ", " + code(at);
    }

    /**
     * {@code AssertionError: first line of the message}; for a Unified failure, {@code UnifiedAssertionError:
     * Expected …, found …} (the first line of its message is the scenario, already the heading).
     */
    static String error(Map<String, Object> failure) {
        String type = Optional.ofNullable(ScenarioResult.string(failure, "type")).orElse("failure");
        String simple = type.substring(type.lastIndexOf('.') + 1);
        String expected = ScenarioResult.string(failure, "expected");
        if (expected != null) {
            String found = ScenarioResult.string(failure, "found");
            return simple + ": Expected " + expected + (found == null ? "" : ", found " + found);
        }
        String message = ScenarioResult.string(failure, "message");
        String first = message == null ? "" : message.lines().map(String::strip).filter(l -> !l.isEmpty())
                .findFirst().orElse("");
        return first.isEmpty() ? simple : simple + ": " + first;
    }

    /** A scenario's User Steps unfolded, each action's View Changes under it: only a changed scenario's are. */
    private static void steps(StringBuilder md, ScenarioResult s) {
        String text = s.stepsText(true);
        String fence = fence(text);
        md.append(fence).append("text\n").append(text).append(fence).append('\n');
    }

    private static String mark(ScenarioResult s) {
        return s.failed() ? "✘" : s.aborted() ? "–" : "✔";
    }

    /** The scenario, and its class to tell scenarios of the same name apart. */
    private static String title(ScenarioResult s) {
        return s.displayName() + " (" + s.simpleClassName() + ")";
    }

    /** A code span that holds any text: a fence longer than the longest run of backticks in it. */
    static String code(String text) {
        String oneLine = text == null ? "" : text.replaceAll("\\s*\\R\\s*", " ");
        String ticks = "`".repeat(longestBacktickRun(oneLine) + 1);
        String pad = oneLine.startsWith("`") || oneLine.endsWith("`") ? " " : "";
        return ticks + pad + oneLine + pad + ticks;
    }

    private static String fence(String text) {
        return "`".repeat(Math.max(3, longestBacktickRun(text) + 1));
    }

    private static int longestBacktickRun(String text) {
        int longest = 0;
        int run = 0;
        for (int i = 0; i < text.length(); i++) {
            run = text.charAt(i) == '`' ? run + 1 : 0;
            longest = Math.max(longest, run);
        }
        return longest;
    }

    /** Text in Markdown: HTML and Markdown's inline characters escaped. */
    static String markdown(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : html(text).toCharArray()) {
            if ("\\`*_[]#|~".indexOf(c) >= 0) {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /** Text in HTML, e.g. in {@code <summary>}. */
    static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replaceAll("\\s*\\R\\s*", " ");
    }
}
