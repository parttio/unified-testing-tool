package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.internal.console.ReplayLine;
import com.vaadin.testing.unified.internal.steps.UserStepsReport.Json;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The run's {@code summary.json} (spec chapter 12, "summary.json, schema version 1"): the run of {@code summary.md}
 * as data, for agents and CI tooling. The verdict and the counts, then every scenario with where its files are;
 * a failed one with its {@code failure} object as in its {@code user-steps.json}, a scenario under "Changed in this
 * PR" with why it is there, a passing one without a check with the User Steps nothing checks. Paths are relative to the evidence directory, where the file is written.
 *
 * @param summary the run, as {@code summary.md} has it
 * @param evidenceFiles a scenario's evidence files, as paths relative to the evidence directory: its failure
 *        evidence, and its recording ({@code trace.zip}) if it has one
 * @param settings the {@code vaadin.testing.*} settings the run was given as system properties ({@code -D}), which
 *        a Replay line carries: the project's own files can't tell them
 * @param replay what a Replay says about itself, as the {@code replay} object of its {@code summary.json}; null
 *        for a run's
 */
public record RunSummaryJson(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles,
        Map<String, String> settings, ReplayReport replay, Function<ScenarioResult, String> dirs, String moduleDir,
        String runUrl) {

    /** Without the module's directory and the CI run's URL. */
    public RunSummaryJson(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles,
            Map<String, String> settings, ReplayReport replay, Function<ScenarioResult, String> dirs) {
        this(summary, evidenceFiles, settings, replay, dirs, null, null);
    }

    /** Each scenario's {@code evidenceDir} as a run's own report has it: {@code EditPersonTest/editsAPerson/}. */
    public static String dirInRun(ScenarioResult s) {
        return s.evidenceKey() + "/";
    }

    /** A run's {@code summary.json}, or a Replay's when {@code replay} is set. */
    public RunSummaryJson(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles,
            Map<String, String> settings, ReplayReport replay) {
        this(summary, evidenceFiles, settings, replay, RunSummaryJson::dirInRun);
    }

    public RunSummaryJson(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles) {
        this(summary, evidenceFiles, Map.of());
    }

    /** A run's {@code summary.json}, no Replay's. */
    public RunSummaryJson(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles,
            Map<String, String> settings) {
        this(summary, evidenceFiles, settings, null);
    }

    public static final String FILE = "summary.json";
    public static final int SCHEMA_VERSION = 1;

    public String json() {
        List<ScenarioResult> scenarios = summary.scenarios();
        Json json = new Json();
        json.open('{');
        json.field("schemaVersion", SCHEMA_VERSION);
        // the run's Testing Tool as vaadin.testing.tool names it: "Vaadin 8" is vaadin8
        json.field("tool", summary.tool().toLowerCase(Locale.ROOT).replace(" ", ""));
        List<String> browsers = scenarios.stream().map(ScenarioResult::browser).filter(b -> b != null)
                .distinct().toList();
        if (browsers.size() == 1) {
            json.field("browser", browsers.get(0));
        }
        json.field("status", summary.failed() > 0 ? "failed" : "passed");
        Optional<Instant> start = scenarios.stream().map(ScenarioResult::startedAt).min(Instant::compareTo)
                .filter(s -> s.isAfter(Instant.EPOCH));
        if (start.isPresent()) {
            Instant end = scenarios.stream().map(s -> s.startedAt().plusMillis(s.durationMs()))
                    .max(Instant::compareTo).orElse(start.get());
            json.field("startedAt", start.get().toString());
            json.field("durationMs", Duration.between(start.get(), end).toMillis());
        }
        Revision revision = summary.revision();
        if (revision != null) {
            json.field("commit", revision.commit());
            json.optional("uncommittedChanges", revision.uncommitted());
        }
        if (moduleDir != null) {
            json.field("moduleDir", moduleDir);
        }
        if (runUrl != null) {
            json.field("runUrl", runUrl);
        }
        if (replay != null) {
            replay(json, replay);
        }
        if (!settings.isEmpty()) {
            json.key("settings").open('{');
            new java.util.TreeMap<>(settings).forEach(json::field);
            json.close('}');
        }
        json.field("passed", summary.passed());
        json.field("failed", summary.failed());
        json.field("skipped", summary.skipped());
        if (replay == null) {
            // the guided report's To-dos (#1049, #1080): the run's scenarios by cause, in words, most important first
            List<RunProblems.Problem> problems = RunProblems.of(scenarios, summary.tool(), summary.comparisons());
            json.field("headline", RunProblems.headline(summary.failed(), problems));
            if (!problems.isEmpty()) {
                json.key("todos").any(problems.stream().map(p -> p.json(dirs)).toList());
            }
        }
        ChangedFiles changes = summary.changes();
        if (changes != null) {
            json.field("changedSince", changes.baseRef());
        }
        if (!summary.comparisons().isEmpty()) {
            json.key("comparedWith").open('[');
            for (RunComparison c : summary.comparisons()) {
                json.open('{');
                json.field("tool", c.otherTool().toLowerCase(Locale.ROOT));
                json.field("both", c.both());
                json.field("endDifferently", c.endDifferently());
                json.field("takeDifferentSteps", c.takeDifferentSteps());
                json.field("onlyHere", c.onlyHere());
                json.field("onlyThere", c.onlyThere());
                c.sameCode(revision).ifPresent(same -> json.key("sameCode").any(same));
                if (c.otherRevisions().size() == 1) {
                    json.field("commit", c.otherRevisions().get(0).commit());
                    json.optional("uncommittedChanges", c.otherRevisions().get(0).uncommitted());
                }
                // the lines summary.md and the report open the comparison with
                json.field("lead", summary.comparedLead(c));
                json.field("commitLine", summary.sameCodeLine(c, commit -> commit));
                ParityCheckSection.of(summary.tool(), c).ifPresent(p -> parityCheck(json, p));
                json.close('}');
            }
            json.close(']');
        }
        json.key("scenarios").open('[');
        scenarios.forEach(s -> scenario(json, s));
        json.close(']');
        json.close('}');
        return json + "\n";
    }

    /**
     * The {@code replay} object: the scenario replayed, the step it was set to hold before, where it ran, the run it
     * came from ({@code report} is null when that run's {@code summary.json} isn't on this machine), and the verdict.
     */
    private static void replay(Json json, ReplayReport r) {
        json.key("replay").open('{');
        json.field("of", r.of());
        json.field("heldBefore", r.heldBefore());
        json.field("tool", r.tool());
        json.field("browser", r.browser());
        json.key("origin").open('{');
        json.field("report", r.origin().ci() ? null : r.origin().report());
        json.field("commit", r.origin().commit());
        json.bool("ci", r.origin().ci());
        json.close('}');
        json.field("verdict", r.verdict());
        // the lines a Replay's summary.md and report open with; origin.reportPage links the original run's report
        json.key("header").any(r.header());
        json.field("reportPage", r.origin().ci() ? null : r.origin().reportPage());
        // the steps it changed (#908): a pass with any of them is passed-with-changes
        json.key("edited").any(r.changes().edited());
        json.key("retried").any(r.changes().retried());
        json.key("bypassed").any(r.changes().bypassed());
        // pairing (#905): the steps the page was used by hand before while held, and who drove last
        json.key("handActions").any(r.changes().handActions());
        json.field("driver", r.driver());
        // where a person took it over (#937): its verdict is taken-over
        json.field("takenOverAt", r.takenOverAt());
        json.close('}');
    }

    private void scenario(Json json, ScenarioResult s) {
        json.open('{');
        json.field("testClass", s.testClass());
        json.field("testMethod", s.testMethod());
        json.field("displayName", s.displayName());
        json.optional("browser", s.browser());
        if (s.invocation() != null) {
            json.field("invocation", s.invocation());
        }
        json.field("status", s.status());
        json.field("startedAt", s.startedAt().toString());
        json.field("durationMs", s.durationMs());
        String dir = dirs.apply(s);
        json.field("evidenceDir", dir);
        json.field("userSteps", dir + UserStepsReport.JSON_FILE);
        changed(json, s);
        differs(json, s);
        s.unchecked().ifPresent(unchecked -> {
            json.field("unchecked", unchecked.all() ? "all" : "end");
            json.key("uncheckedSteps").any(unchecked.steps());
            json.key("escapeHatch").any(s.escapeHatch());
        });
        if (!s.findings().isEmpty()) {
            json.key("findings").any(s.findings());
        }
        if (!s.unnamed().isEmpty()) {
            json.key("unnamed").any(s.unnamed());
        }
        if (s.failed()) {
            failed(json, s);
        }
        recordings(json, s);
        runAgain(json, s);
        json.close('}');
    }

    /**
     * What the scenario can be run again with (#1028): for each kind of evidence it doesn't have, its label, the build
     * command that runs it with that evidence on, made from its Replay line, and what to know before. Left out of a
     * Replay's report, whose run records every kind, for a scenario without a Replay line, and when it has every kind.
     */
    private void runAgain(Json json, ScenarioResult s) {
        if (replay != null || s.replay() == null || s.replayEvidence() != null) {
            return;
        }
        String tool = ReplayLine.tool(s.replay()).orElse(s.tool());
        boolean vaadin8 = "vaadin8".equals(tool);
        boolean hasTrace = evidenceFiles.apply(s).stream().anyMatch(f -> f.endsWith(".zip"));
        boolean opened = false;
        for (ReplayLine.Evidence evidence : ReplayLine.Evidence.values()) {
            String label = switch (evidence) {
                case VIDEO -> s.videoFile() != null || vaadin8 ? null : "a Video Walkthrough";
                case SNAPSHOTS -> hasSnapshot(s.steps()) ? null
                        : "browserless".equals(tool) ? "a component tree after every User Step"
                        : "a screenshot after every User Step";
                case TRACE -> hasTrace || vaadin8 ? null : "Playwright's trace";
            };
            if (label == null) {
                continue;
            }
            if (!opened) {
                json.key("runAgain").open('[');
                opened = true;
            }
            json.open('{');
            json.field("evidence", evidence.name().toLowerCase(Locale.ROOT));
            json.field("label", label);
            json.field("line", ReplayLine.withEvidence(s.replay(), evidence));
            json.field("hint", runAgainHint(evidence, tool, s.invocation() != null));
            json.close('}');
        }
        if (opened) {
            json.close(']');
        }
    }

    /**
     * What to know before running a scenario again with this evidence: that it runs on Playwright, when it ran
     * elsewhere, and every invocation of a parameterized test; empty when nothing.
     */
    private static String runAgainHint(ReplayLine.Evidence evidence, String tool, boolean parameterized) {
        List<String> notes = new java.util.ArrayList<>();
        if (evidence.needsPlaywright() && !"playwright".equals(tool)) {
            notes.add("runs on Playwright, not " + toolName(tool) + ", so what happened there may not happen again"
                    + ("browserless".equals(tool) ? "; needs unified-test-playwright on the test classpath" : ""));
        }
        if (parameterized) {
            notes.add("runs every invocation of this parameterized test");
        }
        return String.join("; ", notes);
    }

    /** The Testing Tool's name in a sentence, {@code Selenium}, from its id. */
    private static String toolName(String id) {
        try {
            return com.vaadin.testing.unified.TestingTool.parse(id).displayName();
        } catch (RuntimeException e) {
            return id == null ? "the tool it ran on" : id;
        }
    }

    /** Whether any of the entries, step groups opened, kept a snapshot. */
    private static boolean hasSnapshot(List<Map<String, Object>> entries) {
        for (Map<String, Object> entry : entries) {
            if (ScenarioResult.string(entry, "snapshot") != null
                    || hasSnapshot(ScenarioResult.entries(entry.get("steps")))) {
                return true;
            }
        }
        return false;
    }

    /** Its Playwright trace and, in a Replay, its network requests, where this run kept them. */
    private void recordings(Json json, ScenarioResult s) {
        for (String file : evidenceFiles.apply(s)) {
            if (file.endsWith(".zip")) {
                json.field("trace", file);
            } else if (file.equals(com.vaadin.testing.unified.internal.report.UnifiedReport.NETWORK_FILE) || file.endsWith("/" + com.vaadin.testing.unified.internal.report.UnifiedReport.NETWORK_FILE)) {
                json.field("network", file);
            }
        }
    }

    /**
     * A Parity Check (ADR 0035) as {@code summary.md} has it: the verdict, then its scenarios by side, each by its
     * {@code evidenceDir}, with how it ended on each side and, on the migrated app only, the Migration Constraint its
     * failure points at.
     */
    private void parityCheck(Json json, ParityCheckSection p) {
        json.key("parityCheck").open('{');
        json.field("title", p.title());
        json.field("verdict", p.verdict());
        json.field("passBoth", p.passBoth());
        json.field("scenarios", p.scenarios().size());
        json.key("groups").open('[');
        parityGroup(json, p, "Fails on the migrated app only", p.failedMigratedOnly(), true);
        parityGroup(json, p, "Fails on both", p.failedBoth(), false);
        parityGroup(json, p, "Fails on " + ParityCheckSection.VAADIN_8 + " only", p.failedVaadin8Only(), false);
        parityGroup(json, p, "Different User Steps", p.differentSteps(), false);
        json.close(']');
        json.close('}');
    }

    private void parityGroup(Json json, ParityCheckSection p, String heading,
            List<RunComparison.Difference> listed, boolean hints) {
        if (listed.isEmpty()) {
            return;
        }
        json.open('{');
        json.field("heading", heading);
        json.key("scenarios").open('[');
        for (RunComparison.Difference d : listed) {
            json.open('{');
            json.field("evidenceDir", dirs.apply(d.here()));
            json.field("sides", p.sides(d));
            if (hints) {
                ParityCheckSection.hint(d.here(), d.there())
                        .ifPresent(hint -> json.field("hint", hint.text(code -> "`" + code + "`")));
            }
            json.close('}');
        }
        json.close(']');
        json.close('}');
    }

    /** Under "Changed in this PR": new or changed, the changed files it calls from, the diff's counts. */
    private void changed(Json json, ScenarioResult s) {
        ChangedFiles changes = summary.changes();
        if (changes == null || !changes.touches(s)) {
            return;
        }
        boolean isNew = changes.isNew(s);
        json.field("change", isNew ? "new" : "changed");
        if (isNew) {
            return;
        }
        json.key("calledFromChangedFiles").open('[');
        for (RunSummary.Why why : summary.why(s)) {
            json.open('{');
            json.field("file", why.file());
            json.key("methods").any(why.methods());
            json.close('}');
        }
        json.close(']');
        summary.diff(s).ifPresent(diff -> {
            json.key("stepsDiff").open('{');
            json.field("added", diff.added());
            json.field("removed", diff.removed());
            json.key("lines").open('[');
            for (StepsDiff.Line line : diff.lines()) {
                json.open('{');
                json.field("kind", switch (line.kind()) {
                    case ADDED -> "added";
                    case REMOVED -> "removed";
                    case SAME -> "same";
                });
                json.field("text", line.text());
                json.close('}');
            }
            json.close(']');
            json.close('}');
        });
    }

    /** How the scenario differs on other Testing Tools: one object per tool it differs on. */
    private void differs(Json json, ScenarioResult s) {
        List<Map.Entry<RunComparison, RunComparison.Difference>> differences = summary.comparisons().stream()
                .flatMap(c -> c.differences().stream().filter(d -> d.here() == s).map(d -> Map.entry(c, d)))
                .toList();
        if (differences.isEmpty()) {
            return;
        }
        json.key("differsOn").open('[');
        for (Map.Entry<RunComparison, RunComparison.Difference> e : differences) {
            RunComparison.Difference d = e.getValue();
            json.open('{');
            json.field("tool", e.getKey().otherTool().toLowerCase(Locale.ROOT));
            json.field("status", d.there().status());
            d.parting().ifPresent(p -> {
                json.key("partsAt").open('{');
                json.field("step", p.position());
                json.optional("here", p.here());
                json.optional("there", p.there());
                json.close('}');
            });
            if (d.there().failure() != null) {
                json.key("failure").any(d.there().failure());
            }
            json.close('}');
        }
        json.close(']');
    }

    private void failed(Json json, ScenarioResult s) {
        Map<String, Object> failure = s.failure() == null ? Map.of() : s.failure();
        Optional.ofNullable(ScenarioResult.string(failure, "stepIndex")).flatMap(s::entry)
                .map(step -> ScenarioResult.string(step, "text")).ifPresent(text -> json.field("failedStep", text));
        if (s.failure() != null) {
            json.key("failure").any(s.failure());
            // the failure's Changed by as its message says it: the action, then at most five View Changes (#832)
            List<String> changedBy = ScenarioResult.changedBy(s.failure());
            if (changedBy != null) {
                json.key("changedByLines").any(changedBy);
            }
        }
        List<String> evidence = evidenceFiles.apply(s);
        if (!evidence.isEmpty()) {
            json.key("evidence").any(evidence);
        }
    }
}
