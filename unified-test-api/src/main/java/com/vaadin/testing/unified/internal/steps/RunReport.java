package com.vaadin.testing.unified.internal.steps;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The run's {@code report.html} (spec chapter 12, "Reports"): {@code summary.md}'s sections in a browser, with each
 * scenario's User Steps as a tree and links to its evidence. One file with its CSS and script inline, so it opens
 * from a downloaded CI artifact; links are relative to the evidence directory, where it is written.
 * <p>
 * In order: the header, "Changed in this PR" when the summary has a base ref, the failed scenarios, then the
 * passing ones, hidden until the reader asks for them (or searches). Under "Changed in this PR" each changed
 * scenario says which changed files it calls from, and, with a base run, shows its User Steps as a diff against it;
 * "Diff against base run" in the controls switches to the full steps.
 *
 * @param summary the run, as {@code summary.md} has it
 * @param evidenceFiles a scenario's evidence files, as paths relative to the evidence directory: its failure
 *        evidence, and its recording ({@code trace.zip}) if it has one
 * @param replay what a Replay says about itself, which its report opens with; null for a run's report
 */
public record RunReport(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles,
        ReplayReport replay) {

    /** A run's report, no Replay's. */
    public RunReport(RunSummary summary, Function<ScenarioResult, List<String>> evidenceFiles) {
        this(summary, evidenceFiles, null);
    }

    public static final String FILE = "report.html";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'")
            .withZone(ZoneOffset.UTC);

    public String html() {
        List<ScenarioResult> scenarios = summary.scenarios();
        ChangedFiles changes = summary.changes();
        List<ScenarioResult> failed = scenarios.stream().filter(ScenarioResult::failed).toList();
        List<ScenarioResult> passed = scenarios.stream().filter(ScenarioResult::passed).toList();

        StringBuilder h = new StringBuilder(16_384);
        h.append("<!doctype html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
                .append("<title>Unified UI Tests · ").append(esc(summary.tool())).append("</title>\n")
                .append("<style>").append(CSS).append("</style>\n</head>\n<body>\n<main>\n");
        replayHeader(h);
        header(h, scenarios);
        controls(h, passed.size(), changes != null, summary.base() != null && !summary.base().isEmpty(),
                scenarios.stream().anyMatch(RunReport::hasHighlight));
        if (changes != null) {
            changed(h, changes);
        }
        h.append("<section id=\"failed\">\n<h2>Failed scenarios</h2>\n");
        if (failed.isEmpty()) {
            h.append("<p class=\"none\">No scenario failed.</p>\n");
        }
        failed.forEach(s -> scenario(h, s, true, true, false));
        h.append("</section>\n");
        for (RunComparison c : summary.comparisons()) {
            Optional<ParityCheckSection> parity = ParityCheckSection.of(summary.tool(), c);
            if (parity.isPresent()) {
                parity(h, parity.get());
                continue;
            }
            h.append("<section class=\"compared\">\n<h2>Compared with ").append(esc(c.otherTool()))
                    .append("</h2>\n<p class=\"lead\">").append(esc(summary.comparedLead(c))).append("</p>\n")
                    .append("<p class=\"lead\">").append(c.sameCode(summary.revision()).orElse(true) ? ""
                            : "<strong>Not the same code.</strong> ")
                    .append(summary.sameCodeLine(c, commit -> "<code>" + esc(commit) + "</code>")).append("</p>\n");
            for (RunComparison.Difference d : c.differences()) {
                h.append("<div class=\"difference\">\n<p><span class=\"name\">").append(esc(d.here().displayName()))
                        .append("</span> <span class=\"class\">").append(esc(d.here().simpleClassName()))
                        .append("</span> <span class=\"badge\">").append(esc(summary.differenceLine(d, c.otherTool())))
                        .append("</span></p>\n");
                d.parting().ifPresent(p -> h.append("<p class=\"why\">Parts at step ").append(p.position())
                        .append(": ").append(partingSide(p.here(), summary.tool())).append(", ")
                        .append(partingSide(p.there(), c.otherTool())).append("</p>\n"));
                ScenarioResult failedOne = d.here().failed() ? d.here() : d.there().failed() ? d.there() : null;
                if (d.endsDifferently() && failedOne != null) {
                    h.append("<p class=\"why\">On ").append(esc(failedOne == d.here() ? summary.tool() : c.otherTool()))
                            .append(": <code>").append(esc(RunSummary.error(failedOne.failure() == null ? Map.of()
                                    : failedOne.failure()))).append("</code></p>\n");
                }
                h.append("</div>\n");
            }
            h.append("</section>\n");
        }
        List<ScenarioResult> unchecked = summary.unchecked();
        List<ScenarioResult> escapeHatch = summary.uncheckedEscapeHatch();
        if (!unchecked.isEmpty() || !escapeHatch.isEmpty()) {
            h.append("<section id=\"unchecked\">\n<h2>Scenarios without a check</h2>\n");
            if (!unchecked.isEmpty()) {
                h.append("<p class=\"lead\">").append(unchecked.size()).append(unchecked.size() == 1
                        ? " passing scenario ends" : " passing scenarios end")
                        .append(" on User Steps that nothing checks: no <code>see</code> step follows them, and the")
                        .append(" test reads no value after them.</p>\n");
                unchecked.forEach(s -> scenario(h, s, false, false, false));
            }
            if (!escapeHatch.isEmpty()) {
                h.append("<p class=\"lead\">")
                        .append(esc(RunSummary.escapeHatchLead(escapeHatch.size(), !unchecked.isEmpty())))
                        .append(". ").append(RunSummary.escapeHatchPointer(c -> "<code>" + esc(c) + "</code>"))
                        .append("</p>\n");
                escapeHatch.forEach(s -> scenario(h, s, false, false, false));
            }
            h.append("</section>\n");
        }
        h.append("<section id=\"passing\" hidden>\n<h2>Passing scenarios</h2>\n");
        passed.forEach(s -> scenario(h, s, false, false, false));
        h.append("</section>\n<p id=\"no-match\" class=\"none\" hidden>No scenario matches.</p>\n");
        h.append("</main>\n").append(VIEWER).append("<script>").append(SCRIPT).append("</script>\n</body>\n</html>\n");
        return h.toString();
    }

    /** A Replay's header: what it replayed, where, the run it came from (linked when on this machine), its verdict. */
    private void replayHeader(StringBuilder h) {
        if (replay == null) {
            return;
        }
        h.append("<pre class=\"replay\">");
        String page = replay.origin().ci() ? null : replay.origin().reportPage();
        for (String line : replay.header()) {
            String shown = esc(line);
            if (page != null && line.startsWith("  Original run: " + page)) {
                shown = shown.replaceFirst(java.util.regex.Pattern.quote(esc(page)), java.util.regex.Matcher
                        .quoteReplacement("<a href=\"" + esc(page) + "\">" + esc(page) + "</a>"));
            }
            h.append(shown).append('\n');
        }
        h.append("</pre>\n");
    }

    private void header(StringBuilder h, List<ScenarioResult> scenarios) {
        h.append("<header>\n<h1>Unified UI Tests <span class=\"tool\">").append(esc(summary.tool()))
                .append("</span></h1>\n<p class=\"counts\">")
                .append("<span class=\"count passed\">").append(summary.passed()).append(" passed</span>")
                .append("<span class=\"count failed\">").append(summary.failed()).append(" failed</span>")
                .append("<span class=\"count skipped\">").append(summary.skipped()).append(" skipped</span>");
        Optional<Instant> start = scenarios.stream().map(ScenarioResult::startedAt).min(Instant::compareTo);
        Optional<Instant> end = scenarios.stream().map(s -> s.startedAt().plusMillis(s.durationMs()))
                .max(Instant::compareTo);
        if (start.isPresent() && start.get().isAfter(Instant.EPOCH)) {
            h.append("<span class=\"when\">started ").append(TIME.format(start.get()));
            end.ifPresent(e -> h.append(", ").append(duration(Duration.between(start.get(), e).toMillis())));
            h.append("</span>");
        }
        h.append("</p>\n</header>\n");
    }

    /** Whether a screenshot of the scenario shows a Step Target: a step's, or its failure's. */
    private static boolean hasHighlight(ScenarioResult s) {
        if (s.failure() != null && s.failure().get("highlight") instanceof Map) {
            return true;
        }
        boolean[] found = {false};
        visit(s.steps(), e -> found[0] |= e.get("highlight") instanceof Map);
        return found[0];
    }

    private static void visit(List<Map<String, Object>> entries, java.util.function.Consumer<Map<String, Object>> f) {
        for (Map<String, Object> e : entries) {
            f.accept(e);
            visit(ScenarioResult.entries(e.get("steps")), f);
        }
    }

    /** A highlight's attribute: {@code data-highlight="x y w h"}, {@code data-missing="gone"}, or nothing. */
    private static String highlightAttribute(Object highlight) {
        if (!(highlight instanceof Map<?, ?> map)) {
            return "";
        }
        if (map.get("missing") instanceof String missing) {
            return " data-missing=\"" + esc(missing) + "\"";
        }
        return " data-highlight=\"" + fraction(map.get("x")) + " " + fraction(map.get("y")) + " "
                + fraction(map.get("width")) + " " + fraction(map.get("height")) + "\"";
    }

    /** A fraction as JSON had it, without float noise: {@code 0.1}, not {@code 0.1000000001}. */
    private static String fraction(Object value) {
        return value instanceof Number n ? java.math.BigDecimal.valueOf(n.doubleValue()).stripTrailingZeros()
                .toPlainString() : "0";
    }

    /** The box over an image, in % of it, which the CSS dims around: its spotlight. */
    private static String spotlight(Object highlight) {
        if (!(highlight instanceof Map<?, ?> map) || map.get("missing") != null) {
            return "";
        }
        return "<span class=\"spot\" style=\"left:" + percent(map.get("x")) + "%;top:" + percent(map.get("y"))
                + "%;width:" + percent(map.get("width")) + "%;height:" + percent(map.get("height")) + "%\"></span>";
    }

    private static String percent(Object value) {
        return value instanceof Number n ? java.math.BigDecimal.valueOf(n.doubleValue()).movePointRight(2)
                .stripTrailingZeros().toPlainString() : "0";
    }

    private static void controls(StringBuilder h, int passing, boolean changes, boolean baseRun,
            boolean highlights) {
        h.append("<nav class=\"controls\">\n")
                .append("<label><input type=\"checkbox\" id=\"show-passing\"> Show passing (").append(passing)
                .append(")</label>\n");
        if (changes) {
            h.append("<label><input type=\"checkbox\" id=\"changed-only\"> Changed only</label>\n");
        }
        if (baseRun) {
            h.append("<label title=\"Changed scenarios: their User Steps against the base branch's last run, or in ")
                    .append("full\"><input type=\"checkbox\" id=\"show-diff\" checked> Diff against base run</label>\n");
        }
        if (highlights) {
            h.append("<label><input type=\"checkbox\" id=\"highlight\" checked> highlight step targets</label>\n");
        }
        h.append("<input type=\"search\" id=\"search\" placeholder=\"Search scenarios and steps\" ")
                .append("aria-label=\"Search scenarios and steps\">\n</nav>\n");
    }

    private void changed(StringBuilder h, ChangedFiles changes) {
        List<ScenarioResult> touched = summary.scenarios().stream().filter(changes::touches).toList();
        h.append("<section id=\"changed\">\n<h2>Changed in this PR</h2>\n<p class=\"lead\">");
        if (touched.isEmpty()) {
            h.append("No scenario calls code changed since <code>").append(esc(changes.baseRef()))
                    .append("</code>.</p>\n");
        } else {
            h.append(touched.size()).append(touched.size() == 1 ? " scenario calls" : " scenarios call")
                    .append(" code changed since <code>").append(esc(changes.baseRef())).append("</code>.</p>\n");
        }
        // failed ones unfolded; passing ones a line each, as the reader scrolls past them
        touched.forEach(s -> scenario(h, s, s.failed(), false, true));
        h.append("</section>\n");
    }

    /**
     * One scenario: its title, then its User Steps, and for a failure what went wrong and its evidence.
     *
     * @param open shown unfolded
     * @param failure with the failure's details and evidence
     * @param changedSection under "Changed in this PR": with why, and the diff against the base run
     */
    private void scenario(StringBuilder h, ScenarioResult s, boolean open, boolean failure, boolean changedSection) {
        ChangedFiles changes = summary.changes();
        boolean changed = changes != null && changes.touches(s);
        boolean isNew = changed && changes.isNew(s);
        Optional<StepsDiff> diff = changedSection && !isNew ? summary.diff(s) : Optional.empty();
        boolean showDiff = diff.isPresent() && !diff.get().isEmpty();
        h.append("<details class=\"scenario ").append(esc(s.status() == null ? "" : s.status()))
                .append(showDiff ? " has-diff" : "").append('"')
                .append(" data-changed=\"").append(changed).append('"')
                .append(" data-search=\"").append(esc(searchText(s))).append('"')
                .append(open ? " open" : "").append(">\n<summary><span class=\"mark\" aria-label=\"")
                .append(s.failed() ? "failed" : s.aborted() ? "aborted" : "passed").append("\">")
                .append(s.failed() ? "✘" : s.aborted() ? "–" : "✔").append("</span> <span class=\"name\">")
                .append(esc(s.displayName())).append("</span> <span class=\"class\">")
                .append(esc(s.simpleClassName())).append("</span>");
        if (s.viewport() != null) {
            h.append(" <span class=\"badge viewport\" title=\"The Viewport this scenario ran at\">")
                    .append(esc(s.viewport().toString())).append("</span>");
        }
        if (changed) {
            h.append(" <span class=\"badge ").append(isNew ? "new" : "changed").append("\">")
                    .append(isNew ? "new" : "changed").append("</span>");
        }
        if (diff.isPresent()) {
            StepsDiff d = diff.get();
            h.append(" <span class=\"diffstat\">").append(d.isEmpty() ? "same User Steps as the base run"
                    : "<span class=\"add\">+" + d.added() + "</span> <span class=\"del\">−" + d.removed()
                            + "</span> against the base run").append("</span>");
        } else if (changedSection && !isNew && summary.base() != null && !summary.base().isEmpty()) {
            h.append(" <span class=\"diffstat\">not in the base run</span>");
        }
        Optional<ScenarioResult.Unchecked> unchecked = s.unchecked();
        if (unchecked.isPresent()) {
            h.append(s.escapeHatch() ? " <span class=\"badge escape-hatch\">Escape Hatch</span>"
                    : " <span class=\"badge unchecked\">no check</span>");
        }
        int findings = layoutFindings(s.steps());
        if (findings > 0) {
            h.append(" <span class=\"badge findings\">").append(findings)
                    .append(findings == 1 ? " Layout Finding" : " Layout Findings").append("</span>");
        }
        int unnamed = s.unnamed().size();
        if (unnamed > 0) {
            h.append(" <span class=\"badge findings\">").append(unnamed)
                    .append(unnamed == 1 ? " Unnamed Control" : " Unnamed Controls").append("</span>");
        }
        if (s.videoFile() != null) {
            h.append(" <a class=\"badge video\" href=\"").append(href(WALKTHROUGH_FILE) + "#" + href(evidenceDir(s)))
                    .append("\" title=\"").append(WALKTHROUGH_TITLE).append("\">▶ Video Walkthrough</a>");
        }
        if (s.durationMs() > 0) {
            h.append(" <span class=\"dur\">").append(duration(s.durationMs())).append("</span>");
        }
        h.append("</summary>\n");
        if (s.videoMissing() != null) {
            h.append("<p class=\"why\">").append(esc(s.videoMissing())).append("</p>\n");
        }
        if (unchecked.isPresent() && !unchecked.get().all()) {
            h.append("<p class=\"why\">").append(esc(RunSummary.uncheckedLine(unchecked.get(), t -> "“" + t + "”")))
                    .append("</p>\n");
        }
        if (changedSection && changed && !isNew) {
            h.append("<p class=\"why\">Called from changed files: ").append(String.join(", ", summary.why(s).stream()
                    .map(w -> "<code>" + esc(w.file()) + "</code>" + (w.methods().isEmpty() ? ""
                            : " (" + esc(String.join(", ", w.methods())) + ")")).toList())).append("</p>\n");
        }
        if (failure) {
            failure(h, s);
        }
        replayEvidence(h, s);
        if (showDiff) {
            h.append("<pre class=\"diff\" aria-label=\"User Steps against the base run\">");
            for (StepsDiff.Line line : diff.get().lines()) {
                String kind = switch (line.kind()) {
                    case ADDED -> "add";
                    case REMOVED -> "del";
                    case SAME -> "same";
                };
                String mark = switch (line.kind()) {
                    case ADDED -> "+ ";
                    case REMOVED -> "- ";
                    case SAME -> "  ";
                };
                h.append("<span class=\"").append(kind).append("\">").append(mark).append(esc(line.text()))
                        .append("</span>");
            }
            h.append("</pre>\n");
        }
        h.append("<ol class=\"steps\">\n");
        if (s.steps().isEmpty()) {
            h.append("<li class=\"gap\">(no User Steps)</li>\n");
        }
        entries(h, s.steps(), evidenceDir(s), s.viewport(), s.replay());
        h.append("</ol>\n");
        takenOver(h, s);
        conversation(h, s);
        h.append("<p class=\"files\"><a href=\"").append(href(evidenceDir(s) + UserStepsReport.TEXT_FILE))
                .append("\">user-steps.txt</a> · <a href=\"").append(href(evidenceDir(s) + UserStepsReport.JSON_FILE))
                .append("\">user-steps.json</a>");
        for (String trace : evidenceFiles.apply(s).stream().filter(RunReport::isTrace).toList()) {
            h.append(" · <a href=\"").append(href(trace)).append("\" title=\"").append(TRACE_TITLE)
                    .append("\">trace.zip</a>");
        }
        if (s.videoFile() != null) {
            h.append(" · <a href=\"").append(href(evidenceDir(s) + s.videoFile())).append("\">")
                    .append(esc(s.videoFile())).append("</a>");
        }
        for (String network : evidenceFiles.apply(s).stream().filter(RunReport::isNetwork).toList()) {
            h.append(" · <a href=\"").append(href(network)).append("\">").append(NETWORK_FILE).append("</a>");
        }
        runAgain(h, s);
        h.append("</p>\n</details>\n");
    }

    /**
     * What a scenario can be run again with (#1028): a choice of the evidence it doesn't have, and a button that
     * copies the build command that runs it with that evidence on, made from its Replay line. Nothing in a Replay's
     * report, whose run already records every kind, for a scenario without a Replay line, or when it has every kind.
     */
    private void runAgain(StringBuilder h, ScenarioResult s) {
        if (replay != null || s.replay() == null || s.replayEvidence() != null) {
            return;
        }
        String tool = com.vaadin.testing.unified.internal.console.ReplayLine.tool(s.replay()).orElse(s.tool());
        boolean vaadin8 = "vaadin8".equals(tool);
        boolean hasTrace = evidenceFiles.apply(s).stream().anyMatch(RunReport::isTrace);
        StringBuilder options = new StringBuilder();
        String first = null;
        String firstHint = null;
        for (var evidence : com.vaadin.testing.unified.internal.console.ReplayLine.Evidence.values()) {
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
            String line = com.vaadin.testing.unified.internal.console.ReplayLine.withEvidence(s.replay(), evidence);
            String hint = runAgainHint(evidence, tool, s.invocation() != null);
            if (first == null) {
                first = line;
                firstHint = hint;
            }
            options.append("<option value=\"").append(esc(line)).append("\" data-hint=\"").append(esc(hint))
                    .append("\">").append(esc(label)).append("</option>");
        }
        if (first == null) {
            return;
        }
        h.append(" · <span class=\"run-again\">Run again with <select aria-label=\"The evidence to run this ")
                .append("scenario again with\">").append(options).append("</select> <span class=\"replay\">")
                .append("<button type=\"button\" class=\"copy\" aria-label=\"Copy the build command that runs ")
                .append("this scenario again with this evidence\" data-copy=\"").append(esc(first)).append('"');
        if (com.vaadin.testing.unified.internal.console.ReplayLine.note(first).isPresent()) {
            h.append(" data-note=\"").append(esc(com.vaadin.testing.unified.internal.console.ReplayLine.GRADLE_NOTE))
                    .append("\" data-href=\"")
                    .append(esc(com.vaadin.testing.unified.internal.console.ReplayLine.GRADLE_SNIPPET_URL)).append('"');
        }
        h.append(">⧉</button><span class=\"copied\" role=\"status\"></span></span> <span class=\"hint\">")
                .append(esc(firstHint)).append("</span></span>");
    }

    /**
     * What to know before running a scenario again with this evidence: that it runs on Playwright, when it ran
     * elsewhere, and every invocation of a parameterized test; empty when nothing.
     */
    private static String runAgainHint(com.vaadin.testing.unified.internal.console.ReplayLine.Evidence evidence,
            String tool, boolean parameterized) {
        List<String> notes = new java.util.ArrayList<>();
        if (evidence.needsPlaywright() && !"playwright".equals(tool)) {
            notes.add("runs on Playwright, not " + toolName(tool)
                    + ", so what happened there may not happen again"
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
            if (ScenarioResult.string(entry, "snapshot") != null || hasSnapshot(ScenarioResult.entries(entry.get("steps")))) {
                return true;
            }
        }
        return false;
    }

    /** The Video Walkthrough page, beside the report in the evidence directory (ADR 0036). */
    public static final String WALKTHROUGH_FILE = "walkthrough.html";

    private static final String WALKTHROUGH_TITLE = "The recording of this test, with its User Steps as chapters: "
            + "served by the run that recorded it, at the link it printed";

    private static final String TRACE_TITLE = "Playwright trace: open it at trace.playwright.dev, or with Playwright's "
            + "show-trace";

    /** The network requests a Replay on Playwright recorded, one line each. */
    public static final String NETWORK_FILE = "network.txt";

    /**
     * What a Replay recorded of the scenario (ADR 0026), each kind with where it is, or why the Testing Tool left it
     * out. Nothing for a scenario no Replay replayed.
     */
    private void replayEvidence(StringBuilder h, ScenarioResult s) {
        Map<String, Object> replay = s.replayEvidence();
        if (replay == null) {
            return;
        }
        Map<String, String> leftOut = new java.util.HashMap<>();
        for (Map<String, Object> entry : ScenarioResult.entries(replay.get("leftOut"))) {
            leftOut.put(orEmpty(ScenarioResult.string(entry, "evidence")), orEmpty(ScenarioResult.string(entry, "why")));
        }
        List<String> files = evidenceFiles.apply(s);
        List<String> packages = replay.get("debugPackages") instanceof List<?> list
                ? list.stream().filter(String.class::isInstance).map(String.class::cast).toList() : List.of();
        h.append("<div class=\"replay-evidence\">\n<h3>Evidence of this Replay</h3>\n<ul>\n")
                .append("<li>A snapshot after every User Step, with its Step Target: the <em>screenshot</em> or ")
                .append("<em>tree</em> link on each step</li>\n")
                .append("<li>The Findable View after every User Step: the <em>view</em> link on each step</li>\n");
        replayItem(h, "Playwright's trace", leftOut.get("trace"),
                files.stream().filter(RunReport::isTrace).findFirst().map(f -> "<a href=\"" + href(f) + "\" title=\""
                        + TRACE_TITLE + "\">trace.zip</a>").orElse("not kept"));
        replayItem(h, "Network requests", leftOut.get("network"),
                files.stream().filter(RunReport::isNetwork).findFirst().map(f -> "<a href=\"" + href(f) + "\">"
                        + NETWORK_FILE + "</a>").orElse("not kept"));
        h.append("<li>The application's log lines, down to DEBUG for ")
                .append(packages.isEmpty() ? "none of its packages (none known)" : String.join(", ",
                        packages.stream().map(p -> "<code>" + esc(p) + "</code>").toList()))
                .append(": under each step</li>\n");
        replayItem(h, "Every browser console message", leftOut.get("console"), "under each step");
        if (replay.get("takenOver") instanceof Map<?, ?>) {
            h.append("<li>What happened while a person explored by hand, after taking the Replay over: ")
                    .append("<a href=\"#taken-over\">below the steps</a></li>\n");
        }
        if (!ScenarioResult.entries(replay.get("conversation")).isEmpty()) {
            h.append("<li>The conversation of the person and the AI Agent: <a href=\"#conversation\">below the ")
                    .append("steps</a>, with each answer in <code>conversation.json</code> next to the Replay's ")
                    .append("<code>console.json</code></li>\n");
        }
        h.append("</ul>\n</div>\n");
    }

    /**
     * A Replay a person took over (#937), after its steps: where, and each moment of the exploration in the order it
     * happened, with its hand actions, its screenshot, what changed on the page and the lines logged.
     */
    private void takenOver(StringBuilder h, ScenarioResult s) {
        Map<String, Object> replay = s.replayEvidence();
        if (replay == null || !(replay.get("takenOver") instanceof Map<?, ?> raw)) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> taken = (Map<String, Object>) raw;
        List<Map<String, Object>> moments = ScenarioResult.entries(taken.get("moments"));
        h.append("<section class=\"taken-over\" id=\"taken-over\">\n<h3>Taken over before step ")
                .append(esc(orEmpty(ScenarioResult.string(taken, "before")))).append("</h3>\n")
                .append("<p class=\"why\">A person explored the application by hand from here; the test ran no more ")
                .append("steps. Each moment is the page once it settled after their hand actions.</p>\n");
        if (moments.isEmpty()) {
            h.append("<p class=\"why\">Nothing was recorded: no hand action, and nothing logged.</p>\n");
        }
        h.append("<ol class=\"moments\">\n");
        java.time.format.DateTimeFormatter time = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                .withZone(java.time.ZoneId.systemDefault());
        for (Map<String, Object> moment : moments) {
            String at = ScenarioResult.string(moment, "at");
            int actions = moment.get("handActions") instanceof Number n ? n.intValue() : 0;
            h.append("<li><span class=\"at\">");
            try {
                h.append(at == null ? "" : time.format(java.time.Instant.parse(at)));
            } catch (java.time.format.DateTimeParseException e) {
                h.append(esc(at));
            }
            h.append("</span> · ").append(actions == 0 ? "no hand action"
                    : actions + (actions == 1 ? " hand action" : " hand actions"));
            String screenshot = ScenarioResult.string(moment, "screenshot");
            if (screenshot != null) {
                h.append(" · <a href=\"").append(href(evidenceDir(s) + screenshot)).append("\">screenshot</a>");
            }
            if (moment.get("changes") instanceof List<?> changes) {
                if (changes.isEmpty()) {
                    h.append("<div class=\"changes none\">changed nothing</div>");
                } else {
                    h.append("<details class=\"changes\" open><summary>").append(changes.size())
                            .append(changes.size() == 1 ? " change" : " changes").append("</summary><ul>");
                    for (Object change : changes) {
                        h.append("<li>").append(esc(String.valueOf(change))).append("</li>");
                    }
                    h.append("</ul></details>");
                }
            }
            logs(h, moment);
            h.append("</li>\n");
        }
        h.append("</ol>\n</section>\n");
    }

    /**
     * The conversation of a Replay a person and an AI Agent paired on (#905), after its steps: who drove last, then
     * each note, change of Driver, hand action and AI Agent command in the order it happened.
     */
    private void conversation(StringBuilder h, ScenarioResult s) {
        Map<String, Object> replay = s.replayEvidence();
        List<Map<String, Object>> entries = replay == null ? List.of()
                : ScenarioResult.entries(replay.get("conversation"));
        if (entries.isEmpty()) {
            return;
        }
        String driver = ScenarioResult.string(replay, "driver");
        h.append("<section class=\"conversation\" id=\"conversation\">\n<h3>Conversation</h3>\n");
        if (driver != null) {
            h.append("<p class=\"why\">").append("agent".equals(driver) ? "The AI Agent" : "The person")
                    .append(" drove last.</p>\n");
        }
        h.append("<ol class=\"said\">\n");
        java.time.format.DateTimeFormatter time = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                .withZone(java.time.ZoneId.systemDefault());
        for (Map<String, Object> entry : entries) {
            String at = ScenarioResult.string(entry, "at");
            String from = "agent".equals(ScenarioResult.string(entry, "from")) ? "AI Agent" : "Person";
            String kind = orEmpty(ScenarioResult.string(entry, "kind"));
            String text = orEmpty(ScenarioResult.string(entry, "text"));
            h.append("<li class=\"").append(esc(kind)).append("\"><span class=\"at\">");
            try {
                h.append(at == null ? "" : time.format(java.time.Instant.parse(at)));
            } catch (java.time.format.DateTimeParseException e) {
                h.append(esc(at));
            }
            h.append("</span> <strong>").append(from).append("</strong> ").append(switch (kind) {
                case "note" -> esc(text);
                case "driver" -> "agent".equals(text) ? "let the AI Agent drive" : "took the drive back";
                case "hands" -> "used the page by hand before step " + esc(text);
                default -> "ran <code>" + esc(text) + "</code>";
            }).append("</li>\n");
        }
        h.append("</ol>\n</section>\n");
    }

    private static void replayItem(StringBuilder h, String what, String whyLeftOut, String where) {
        if (whyLeftOut != null) {
            h.append("<li class=\"left-out\">").append(what).append(": <strong>left out</strong>, ")
                    .append(esc(whyLeftOut)).append("</li>\n");
        } else {
            h.append("<li>").append(what).append(": ").append(where).append("</li>\n");
        }
    }

    /**
     * A Parity Check (ADR 0035), as in {@code summary.md}: the verdict line, the failures by side with their hints,
     * then every scenario that takes different User Steps.
     */
    private void parity(StringBuilder h, ParityCheckSection p) {
        h.append("<section class=\"compared parity\">\n<h2>").append(esc(p.title())).append("</h2>\n")
                .append("<p class=\"lead\">").append(esc(p.verdict())).append("</p>\n")
                .append("<p class=\"lead\">").append(p.comparison().sameCode(summary.revision()).orElse(true) ? ""
                        : "<strong>Not the same code.</strong> ")
                .append(summary.sameCodeLine(p.comparison(), commit -> "<code>" + esc(commit) + "</code>"))
                .append("</p>\n");
        if (p.scenarios().isEmpty()) {
            h.append("<p class=\"none\">No scenario that ran on both apps is marked <code>@ParityCheck</code>.</p>\n");
        }
        paritySide(h, p, "Fails on the migrated app only", p.failedMigratedOnly(), true);
        paritySide(h, p, "Fails on both", p.failedBoth(), false);
        paritySide(h, p, "Fails on " + ParityCheckSection.VAADIN_8 + " only", p.failedVaadin8Only(), false);
        paritySide(h, p, "Different User Steps", p.differentSteps(), false);
        h.append("</section>\n");
    }

    private static void paritySide(StringBuilder h, ParityCheckSection p, String heading,
            List<RunComparison.Difference> listed, boolean hints) {
        if (listed.isEmpty()) {
            return;
        }
        h.append("<h3>").append(esc(heading)).append("</h3>\n");
        for (RunComparison.Difference d : listed) {
            h.append("<div class=\"difference\">\n<p><span class=\"name\">").append(esc(d.here().displayName()))
                    .append("</span> <span class=\"class\">").append(esc(d.here().simpleClassName()))
                    .append("</span> <span class=\"badge\">").append(esc(p.sides(d))).append("</span></p>\n");
            d.parting().ifPresent(pt -> h.append("<p class=\"why\">Parts at step ").append(pt.position())
                    .append(": ").append(partingSide(pt.here(), p.migrated())).append(", ")
                    .append(partingSide(pt.there(), ParityCheckSection.VAADIN_8)).append("</p>\n"));
            for (ScenarioResult side : List.of(d.here(), d.there())) {
                if (side.failed()) {
                    h.append("<p class=\"why\">On ").append(esc(side == d.here() ? p.migrated()
                            : ParityCheckSection.VAADIN_8)).append(": <code>").append(esc(RunSummary.error(
                                    side.failure() == null ? Map.of() : side.failure()))).append("</code></p>\n");
                }
            }
            if (hints) {
                ParityCheckSection.hint(d.here(), d.there()).ifPresent(hint -> h.append("<p class=\"why\">Hint: ")
                        .append(hint.text(c -> "<code>" + esc(c) + "</code>")).append("</p>\n"));
            }
            h.append("</div>\n");
        }
    }

    private static String partingSide(String line, String tool) {
        return (line == null ? "no more steps" : "<code>" + esc(line) + "</code>") + " on " + esc(tool);
    }

    private void failure(StringBuilder h, ScenarioResult s) {
        Map<String, Object> failure = s.failure() == null ? Map.of() : s.failure();
        h.append("<dl class=\"failure\">\n");
        Optional<Map<String, Object>> step = Optional.ofNullable(ScenarioResult.string(failure, "stepIndex"))
                .flatMap(s::entry);
        if (step.isPresent()) {
            Object number = step.get().get("number");
            row(h, "Failed at", "User Step " + (number == null ? step.get().get("index") : number) + ": "
                    + ScenarioResult.string(step.get(), "text"), false);
        } else {
            row(h, "Failed at", "outside any User Step", false);
        }
        String expected = ScenarioResult.string(failure, "expected");
        if (expected != null) {
            row(h, "Expected", expected, false);
            String found = ScenarioResult.string(failure, "found");
            if (found != null) {
                row(h, "Found", found, false);
            }
        } else {
            row(h, "Error", RunSummary.error(failure), true);
        }
        changedBy(h, ScenarioResult.changedBy(failure));
        List<String> nearMisses = failure.get("nearMisses") instanceof List<?> list
                ? list.stream().filter(String.class::isInstance).map(String.class::cast).toList() : List.of();
        if (!nearMisses.isEmpty()) {
            row(h, "Nearby", String.join(", ", nearMisses), false);
        }
        String suggestion = ScenarioResult.string(failure, "suggestion");
        if (suggestion != null) {
            row(h, "Did you mean", suggestion, true);
        }
        List<Map<String, Object>> path = ScenarioResult.entries(failure.get("codePath"));
        if (!path.isEmpty()) {
            row(h, "Code", String.join(" ← ", path.reversed().stream().map(RunReport::site).toList()), true);
        }
        h.append("</dl>\n");
        List<String> files = evidenceFiles.apply(s).stream().filter(f -> !isTrace(f) && !isNetwork(f)).toList();
        if (!files.isEmpty()) {
            h.append("<div class=\"evidence\">\n");
            for (String file : files) {
                if (file.endsWith(".png")) {
                    Object highlight = s.failure() == null ? null : s.failure().get("highlight");
                    h.append("<a class=\"shot\" href=\"").append(href(file)).append("\" data-image")
                            .append(highlightAttribute(highlight)).append("><img src=\"").append(href(file))
                            .append("\" alt=\"Screenshot when ").append(esc(s.displayName()))
                            .append(" failed\" loading=\"lazy\">").append(spotlight(highlight)).append("</a>\n");
                } else if (TreePage.isTree(file)) {
                    h.append("<iframe class=\"tree-frame\" src=\"").append(href(TreePage.pageFor(file)))
                            .append("\" title=\"Component tree when ").append(esc(s.displayName()))
                            .append(" failed\" loading=\"lazy\"></iframe>\n<p><a href=\"").append(href(file))
                            .append("\">").append(esc(file)).append("</a></p>\n");
                } else {
                    h.append("<p><a href=\"").append(href(file)).append("\">").append(esc(file))
                            .append("</a></p>\n");
                }
            }
            h.append("</div>\n");
        }
    }

    /** {@code Changed by}: the action, then its View Changes as a list, the last {@code … n more} muted (#832). */
    private static void changedBy(StringBuilder h, List<String> shown) {
        if (shown == null) {
            return;
        }
        h.append("<dt>Changed by</dt><dd>").append(esc(shown.get(0)));
        if (shown.size() > 1) {
            h.append("<ul class=\"changed-by\">");
            for (String line : shown.subList(1, shown.size())) {
                h.append(line.startsWith("… ") ? "<li class=\"more\">" : "<li>").append(esc(line)).append("</li>");
            }
            h.append("</ul>");
        }
        h.append("</dd>\n");
    }

    private static void row(StringBuilder h, String label, String value, boolean code) {
        h.append("<dt>").append(label).append("</dt><dd>").append(code ? "<code>" : "").append(esc(value))
                .append(code ? "</code>" : "").append("</dd>\n");
    }

    private static boolean isTrace(String file) {
        return file.endsWith(".zip");
    }

    private static boolean isNetwork(String file) {
        return file.equals(NETWORK_FILE) || file.endsWith("/" + NETWORK_FILE);
    }

    /**
     * The entries as a tree; {@code dir} is the scenario's evidence directory, for the snapshots' links, and
     * {@code replay} the scenario's Replay line for the copy buttons, null for none: inside a Backend Step, which a
     * Replay runs as one unit, or without a line.
     */
    private static void entries(StringBuilder h, List<Map<String, Object>> entries, String dir,
            com.vaadin.testing.unified.ViewportSize viewport, String replay) {
        for (Map<String, Object> entry : entries) {
            String type = ScenarioResult.string(entry, "type");
            boolean failed = "failed".equals(ScenarioResult.string(entry, "status"));
            String window = ScenarioResult.string(entry, "window");
            if (ScenarioResult.nests(entry)) {
                h.append("<li class=\"group").append("backend".equals(type) ? " backend" : "")
                        .append(failed ? " failed" : "").append("\"><details open><summary>");
                index(h, entry);
                h.append("<span class=\"text\">");
                window(h, window);
                h.append(esc(ScenarioResult.heading(entry))).append("</span>");
                boolean backend = "backend".equals(type);
                meta(h, entry, null, backend ? replay : null);
                h.append("</summary>\n");
                logs(h, entry);
                h.append("<ol>\n");
                entries(h, ScenarioResult.entries(entry.get("steps")), dir, viewport, backend ? null : replay);
                h.append("</ol></details></li>\n");
            } else if ("gap".equals(type)) {
                h.append("<li class=\"gap\">");
                window(h, window);
                h.append(esc(orEmpty(ScenarioResult.string(entry, "text"))));
                logs(h, entry);
                h.append("</li>\n");
            } else {
                h.append("<li class=\"step").append(failed ? " failed" : "").append("\">");
                index(h, entry);
                h.append("<span class=\"text\">");
                window(h, window);
                String status = statusSpan(entry);
                h.append(esc(orEmpty(ScenarioResult.string(entry, "text"))))
                        .append(failed ? " <span class=\"mark\" aria-label=\"failed\">✘</span>" : "")
                        .append(status.isEmpty() ? "" : " " + status)
                        .append("</span>");
                meta(h, entry, dir, replay);
                String error = ScenarioResult.string(entry, "error");
                if (failed && error != null) {
                    h.append("<div class=\"error\">").append(esc(error)).append("</div>");
                }
                viewChanges(h, entry);
                layoutFindings(h, entry, dir, viewport);
                unnamed(h, entry);
                logs(h, entry);
                h.append("</li>\n");
            }
        }
    }

    /**
     * An action's View Changes (ADR 0027), folded behind their count, {@code 3 changes}: the lines
     * {@code user-steps.txt} lists, at most {@value ViewDiff#LISTED}, then {@code … 7 more}. {@code changed
     * nothing} for an action that changed nothing a user sees; nothing for a step without a View Diff.
     */
    private static void viewChanges(StringBuilder h, Map<String, Object> entry) {
        misplaced(h, entry);
        List<ScenarioResult.ChangeLine> lines = ScenarioResult.viewChangeLines(entry);
        if (lines == null) {
            return;
        }
        String status = assertionStatus(entry);
        if (lines.isEmpty()) {
            h.append("<div class=\"changes none\">changed nothing").append(status).append("</div>");
            return;
        }
        int count = ScenarioResult.viewChangeCount(entry);
        // open when a View Change has no assertion: what the reader should look at (#830)
        boolean open = lines.stream().anyMatch(ScenarioResult.ChangeLine::noAssertion);
        h.append("<details class=\"changes\"").append(open ? " open" : "").append("><summary>").append(count)
                .append(count == 1 ? " change" : " changes").append(status).append("</summary><ul>");
        for (int i = 0; i < lines.size(); i++) {
            boolean more = i == ViewDiff.LISTED;
            ScenarioResult.ChangeLine line = lines.get(i);
            h.append(more ? "<li class=\"more\">" : "<li>").append(esc(line.text()));
            if (line.noAssertion()) {
                h.append(" <span class=\"no-assertion\">").append(AssertionStatus.NO_ASSERTION).append("</span>");
            }
            if (line.suggestion() != null) {
                suggestion(h, line.suggestion(), ScenarioResult.where(entry));
            }
            h.append("</li>");
        }
        h.append("</ul></details>");
    }

    /** {@code  · ✔ 3/3}, an action's Assertion Status after its count of changes (#830); empty without one. */
    private static String assertionStatus(Map<String, Object> entry) {
        String status = statusSpan(entry);
        return status.isEmpty() ? "" : " · " + status;
    }

    /**
     * An action's Assertion Status, {@code ✔ 3/3}, quiet, amber or red by its kind, on its line and after its count
     * of changes (#830); empty without one.
     */
    private static String statusSpan(Map<String, Object> entry) {
        String key = ScenarioResult.assertionStatusKey(entry);
        String mark = ScenarioResult.assertionMark(entry);
        return key == null || mark == null ? "" : "<span class=\"status " + esc(key) + "\">" + esc(mark) + "</span>";
    }

    /**
     * A suggested assertion under its View Change (#831), with a copy button and where to paste it:
     * {@code suggest: assertThat(..).hasValue("15") ⧉ after EditPersonTest.java:42}.
     */
    private static void suggestion(StringBuilder h, String suggestion, String where) {
        h.append("<div class=\"suggest\">").append(UserStepsReport.SUGGEST).append("<code>").append(esc(suggestion))
                .append("</code> <span class=\"replay\"><button type=\"button\" class=\"copy\" aria-label=\"Copy the "
                        + "suggested assertion\" data-copy=\"").append(esc(suggestion))
                .append("\">⧉</button><span class=\"copied\" role=\"status\"></span></span>");
        if (where != null) {
            h.append(" after ").append(esc(where));
        }
        h.append("</div>");
    }

    /** A Misplaced Assertion's amber line under its step (#830), and what it suggests (#831). */
    private static void misplaced(StringBuilder h, Map<String, Object> entry) {
        if (entry.get("misplacedAssertion") instanceof Map<?, ?> m && m.get("text") instanceof String text) {
            h.append("<div class=\"finding misplaced\">").append(UserStepsReport.LOG_MARK).append(' ')
                    .append(esc(text)).append("</div>");
            String suggestion = ScenarioResult.misplacedSuggestion(entry);
            if (suggestion != null) {
                h.append("<div class=\"finding misplaced suggest\">").append(UserStepsReport.SUGGEST)
                        .append(esc(suggestion)).append("</div>");
            }
        }
    }

    /** The amber lines of a measured step's Layout Findings, each linking its screenshot with its box (ADR 0011). */
    private static void layoutFindings(StringBuilder h, Map<String, Object> entry, String dir,
            com.vaadin.testing.unified.ViewportSize viewport) {
        if (!(entry.get("layout") instanceof Map<?, ?> layout)) {
            return;
        }
        String screenshot = layout.get("screenshot") instanceof String file ? file : null;
        for (Map<String, Object> finding : ScenarioResult.entries(layout.get("findings"))) {
            String kind = orEmpty(ScenarioResult.string(finding, "kind"));
            String icon = switch (kind) {
                case "scroll" -> "⇿";
                case "clipped" -> "▭";
                case "overlap" -> "⧉";
                default -> "•";
            };
            h.append("<div class=\"finding\">").append(icon).append(' ')
                    .append(esc(orEmpty(ScenarioResult.string(finding, "text"))));
            if (screenshot != null && dir != null) {
                h.append(" <a class=\"snap\" href=\"").append(href(dir + screenshot)).append("\" data-image")
                        .append(boxAttribute(finding.get("box"), viewport)).append(">screenshot</a>");
            }
            h.append("</div>");
        }
    }

    /** A box in CSS pixels as the screenshot's highlight: fractions of the Viewport; none without one. */
    private static String boxAttribute(Object box, com.vaadin.testing.unified.ViewportSize viewport) {
        if (viewport == null || !(box instanceof List<?> b) || b.size() != 4) {
            return "";
        }
        double[] scale = { viewport.width(), viewport.height(), viewport.width(), viewport.height() };
        StringBuilder attribute = new StringBuilder(" data-highlight=\"");
        for (int i = 0; i < 4; i++) {
            double value = b.get(i) instanceof Number n ? n.doubleValue() / scale[i] : 0;
            attribute.append(i == 0 ? "" : " ").append(java.math.BigDecimal.valueOf(Math.round(value * 10_000) / 10_000.0)
                    .stripTrailingZeros().toPlainString());
        }
        return attribute.append('"').toString();
    }

    /** The amber lines of the Unnamed Controls a step first showed (ADR 0038), in the Findable View's words. */
    private static void unnamed(StringBuilder h, Map<String, Object> entry) {
        if (entry.get("unnamed") instanceof List<?> lines) {
            for (Object line : lines) {
                h.append("<div class=\"finding\">unnamed: ").append(esc(String.valueOf(line))).append("</div>");
            }
        }
    }

    /** How many Layout Findings a scenario's measured steps have. */
    private static int layoutFindings(List<Map<String, Object>> entries) {
        int[] count = { 0 };
        visit(entries, entry -> {
            if (entry.get("layout") instanceof Map<?, ?> layout && layout.get("findings") instanceof List<?> f) {
                count[0] += f.size();
            }
        });
        return count[0];
    }

    /** The lines logged during or after the entry: the application's warnings and errors, the console's errors. */
    private static void logs(StringBuilder h, Map<String, Object> entry) {
        for (Map<String, Object> line : ScenarioResult.entries(entry.get("logs"))) {
            String level = orEmpty(ScenarioResult.string(line, "level"));
            boolean warning = level.equals("ERROR") || level.equals("WARN");
            h.append("<div class=\"log ").append(level.equals("ERROR") ? "error-line" : warning ? "warn-line"
                    : "info-line").append("\">").append(warning ? "⚠ " : "· ")
                    .append(esc(orEmpty(ScenarioResult.string(line, "text"))))
                    .append("</div>");
        }
    }

    private static void index(StringBuilder h, Map<String, Object> entry) {
        h.append("<span class=\"idx\">").append(esc(orEmpty(ScenarioResult.string(entry, "index")))).append("</span>");
    }

    private static void window(StringBuilder h, String window) {
        if (window != null) {
            h.append("<span class=\"window\">").append(esc(window)).append("</span>");
        }
    }

    /**
     * The copy button, snapshot link, duration and call site, at the end of the line. The button copies the
     * scenario's Replay line held before this step (#781); none without a {@code replay}.
     */
    private static void meta(StringBuilder h, Map<String, Object> entry, String dir, String replay) {
        h.append("<span class=\"meta\">");
        String index = ScenarioResult.string(entry, "index");
        if (replay != null && index != null) {
            String line = com.vaadin.testing.unified.internal.console.ReplayLine.atStep(replay, index);
            h.append("<span class=\"replay\"><button type=\"button\" class=\"copy\" aria-label=\"Copy the Replay line")
                    .append(" that holds before ").append("backend".equals(ScenarioResult.string(entry, "type"))
                            ? "Backend Step " : "User Step ").append(esc(index)).append("\" data-replay=\"")
                    .append(esc(line)).append('"');
            if (com.vaadin.testing.unified.internal.console.ReplayLine.note(line).isPresent()) {
                h.append(" data-note=\"").append(esc(com.vaadin.testing.unified.internal.console.ReplayLine.GRADLE_NOTE))
                        .append("\" data-href=\"")
                        .append(esc(com.vaadin.testing.unified.internal.console.ReplayLine.GRADLE_SNIPPET_URL)).append('"');
            }
            h.append(">⧉</button><span class=\"copied\" role=\"status\"></span></span>");
        }
        String snapshot = ScenarioResult.string(entry, "snapshot");
        if (snapshot != null && dir != null) {
            boolean image = snapshot.endsWith(".png");
            boolean tree = TreePage.isTree(snapshot);
            h.append("<a class=\"snap\" href=\"").append(href(dir + (tree ? TreePage.pageFor(snapshot) : snapshot)))
                    .append("\"").append(image ? " data-image" + highlightAttribute(entry.get("highlight"))
                            : tree ? " data-tree" : "").append(">")
                    .append(image ? "screenshot" : "tree").append("</a>");
        }
        String view = ScenarioResult.string(entry, "view");
        if (view != null && dir != null) {
            h.append("<a class=\"snap\" href=\"").append(href(dir + view)).append("\">view</a>");
        }
        if (entry.get("durationMs") instanceof Number n) {
            h.append("<span class=\"dur\">").append(duration(n.longValue())).append("</span>");
        }
        if (entry.get("callSite") instanceof Map<?, ?> site) {
            @SuppressWarnings("unchecked")
            Map<String, Object> callSite = (Map<String, Object>) site;
            h.append("<span class=\"site\">").append(esc(site(callSite))).append("</span>");
        }
        h.append("</span>");
    }

    /** {@code EditPersonTest.java:13 (editPerson)}. */
    private static String site(Map<String, Object> site) {
        String file = ScenarioResult.string(site, "file");
        String where = file != null ? file : String.valueOf(site.get("className"));
        Object line = site.get("line");
        return where + (line instanceof Number n && n.intValue() >= 0 ? ":" + n : "") + " (" + site.get("method")
                + ")";
    }

    /** What the search box matches: the scenario's name, class and every step's text, in lower case. */
    private static String searchText(ScenarioResult s) {
        return (s.displayName() + " " + s.simpleClassName() + " " + s.stepsText()).toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }

    /** The scenario's evidence directory relative to the report: its last two path segments. */
    private static String evidenceDir(ScenarioResult s) {
        String path = s.evidencePath().replace('\\', '/');
        String[] parts = path.split("/");
        int n = parts.length;
        return n >= 2 ? parts[n - 2] + "/" + parts[n - 1] + "/" : path;
    }

    static String duration(long ms) {
        if (ms < 1000) {
            return ms + " ms";
        }
        if (ms < 60_000) {
            return String.format(Locale.ROOT, "%.1f s", ms / 1000.0);
        }
        return (ms / 60_000) + " min " + (ms % 60_000) / 1000 + " s";
    }

    /** A relative link: each character outside the URL-safe set percent-encoded as UTF-8. */
    static String href(String path) {
        StringBuilder sb = new StringBuilder();
        for (byte b : path.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
            char c = (char) (b & 0xff);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || "-._~/$".indexOf(c) >= 0) {
                sb.append(c);
            } else {
                sb.append('%').append(String.format(Locale.ROOT, "%02X", b & 0xff));
            }
        }
        return sb.toString();
    }

    /** Text in HTML, in an element or a quoted attribute. */
    static String esc(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    private static final String CSS = """
            :root{--bg:#fbfbfa;--surface:#fff;--text:#1d1d1f;--muted:#5f6368;--line:#e3e3e0;--pass:#1a7f37;\
            --fail:#c62828;--fail-bg:#fdecea;--accent:#1f5fbf;--badge:#eef3fb;--code:#f3f3f1}
            @media (prefers-color-scheme: dark){:root{--bg:#141416;--surface:#1c1c1f;--text:#e8e8ea;--muted:#a0a0a8;\
            --line:#2e2e33;--pass:#57c470;--fail:#ff6b6b;--fail-bg:#3a1e1e;--accent:#7aa7ff;--badge:#22304a;--code:#26262b}}
            *{box-sizing:border-box}
            body{margin:0;background:var(--bg);color:var(--text);font:15px/1.5 system-ui,-apple-system,"Segoe UI",\
            Roboto,sans-serif}
            main{max-width:1000px;margin:0 auto;padding:24px 16px 64px}
            h1{font-size:22px;margin:0 0 4px}h1 .tool{color:var(--muted);font-weight:500}
            h2{font-size:17px;margin:32px 0 8px}
            pre.replay{margin:0 0 16px;padding:10px 12px;border:1px solid var(--line);border-radius:6px;\
            white-space:pre-wrap;overflow-wrap:anywhere}
            .counts{display:flex;flex-wrap:wrap;gap:6px 16px;margin:0;color:var(--muted)}
            .count{font-weight:600}.count.passed{color:var(--pass)}.count.failed{color:var(--fail)}
            .controls{position:sticky;top:0;z-index:1;display:flex;flex-wrap:wrap;gap:8px 16px;align-items:center;\
            margin:16px -16px 0;padding:10px 16px;background:var(--bg);border-bottom:1px solid var(--line)}
            .controls input[type=search]{flex:1 1 220px;min-width:0;padding:6px 10px;border:1px solid var(--line);\
            border-radius:6px;background:var(--surface);color:var(--text);font:inherit}
            .lead,.none{color:var(--muted)}
            details.scenario{background:var(--surface);border:1px solid var(--line);border-radius:8px;margin:8px 0;\
            padding:0 14px}
            details.scenario.failed{border-left:4px solid var(--fail)}
            details.scenario>summary{cursor:pointer;padding:10px 0;font-weight:600;overflow-wrap:anywhere}
            .mark{font-weight:700}.passed .mark,.scenario.passed>summary .mark{color:var(--pass)}
            .failed>summary .mark,.step.failed .mark{color:var(--fail)}
            .class{color:var(--muted);font-weight:400;font-size:13px}
            .badge{display:inline-block;padding:0 8px;border-radius:10px;background:var(--badge);color:var(--accent);\
            font-size:12px;font-weight:600}
            .dur,.site{color:var(--muted);font-weight:400;font-size:12px}
            .snap{font-size:12px;font-weight:400}
            img.snap-img{grid-column:2/-1;max-width:100%;margin:6px 0;border:1px solid var(--line);border-radius:6px}
            iframe.snap-tree,iframe.tree-frame{display:block;grid-column:2/-1;width:100%;height:60vh;min-height:240px;\
            margin:6px 0;border:1px solid var(--line);border-radius:6px;background:var(--surface);resize:vertical}
            ol.steps,ol.steps ol{list-style:none;margin:0;padding:0}
            ol.steps ol{padding-left:22px;border-left:1px solid var(--line);margin-left:6px}
            ol.steps li{padding:3px 0}
            li.step,li.group>details>summary{display:grid;grid-template-columns:2.6em minmax(0,1fr) auto;\
            column-gap:8px;align-items:baseline}
            li.group>details>summary{cursor:pointer;font-weight:600;list-style:none}
            li.group>details>summary::-webkit-details-marker{display:none}
            .idx{color:var(--muted);font-variant-numeric:tabular-nums;font-weight:400}
            .text{min-width:0;overflow-wrap:anywhere}
            .meta{display:flex;gap:8px;justify-content:flex-end;white-space:nowrap}
            .dur{white-space:nowrap}
            .window{font-size:12px;padding:0 6px;margin-right:6px;border-radius:4px;background:var(--code);\
            color:var(--muted);font-weight:400}
            li.gap{color:var(--muted);font-style:italic}
            li.step.failed{background:var(--fail-bg);border-radius:4px;padding:3px 6px;margin:0 -6px}
            .error{grid-column:2/-1;color:var(--fail);font-size:13px;overflow-wrap:anywhere}
            dl.failure{display:grid;grid-template-columns:max-content 1fr;gap:4px 12px;margin:0 0 12px;padding:10px 12px;\
            background:var(--fail-bg);border-radius:6px}
            dl.failure dt{color:var(--muted)}dl.failure dd{margin:0;min-width:0;overflow-wrap:anywhere}
            code{font:13px ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;background:var(--code);\
            padding:1px 4px;border-radius:4px}
            .evidence a{overflow-wrap:anywhere}
            .evidence img{max-width:100%;border:1px solid var(--line);border-radius:6px;margin:4px 0 12px}
            .shot{position:relative;display:inline-block;max-width:100%;line-height:0;overflow:hidden;\
            border:1px solid var(--line);border-radius:6px;background:var(--surface)}
            .evidence a.shot{margin:4px 0 12px}.shot img,.evidence .shot img{display:block;max-width:100%;\
            height:auto;margin:0;border:0;border-radius:0}
            .spot{position:absolute;pointer-events:none;border:2px solid var(--accent);border-radius:3px;\
            box-shadow:0 0 0 1px #fff,0 0 0 9999px rgba(0,0,0,.38)}
            body.no-highlight .spot{display:none}
            .viewer{position:fixed;inset:0;z-index:10;display:flex;flex-direction:column;background:var(--bg)}
            .viewer[hidden]{display:none}
            .viewer header{display:flex;flex-wrap:wrap;gap:8px 12px;align-items:baseline;padding:10px 16px;\
            border-bottom:1px solid var(--line)}
            .viewer .v-title{flex:1 1 240px;min-width:0;font-weight:600;overflow-wrap:anywhere}
            .viewer .v-title .idx{margin-right:6px}.viewer .v-title .mark{color:var(--fail)}
            .viewer button{font:inherit;padding:3px 10px;border:1px solid var(--line);border-radius:6px;\
            background:var(--surface);color:var(--text);cursor:pointer}
            .viewer .stage{flex:1;overflow:auto;padding:16px;text-align:center}
            .viewer .stage .shot{max-width:min(100%,1200px)}
            .viewer .note{color:var(--muted);font-size:13px;margin:8px 0 0}
            .viewer .strip{display:flex;gap:6px;overflow-x:auto;padding:8px 16px;border-top:1px solid var(--line)}
            .viewer .strip button{flex:0 0 auto;padding:0;line-height:0;border:2px solid transparent;\
            border-radius:4px;position:relative}
            .viewer .strip button[aria-current]{border-color:var(--accent)}
            .viewer .strip img{height:54px;border-radius:2px}
            .viewer .strip span{position:absolute;left:2px;top:2px;font:600 10px/1 system-ui,sans-serif;\
            background:var(--bg);color:var(--text);padding:2px 3px;border-radius:3px}
            .files{font-size:13px;margin:8px 0 12px}
            .diffstat{color:var(--muted);font-weight:400;font-size:12px}
            .diffstat .add,pre.diff .add{color:var(--pass)}.diffstat .del,pre.diff .del{color:var(--fail)}
            .log{margin:2px 0 2px 28px;font-size:12px;color:var(--muted);overflow-wrap:anywhere}\
            .log.error-line{color:var(--fail)}\
            .log.info-line{opacity:.8}\
            .replay-evidence{margin:8px 0;font-size:13px}.replay-evidence h3{font-size:14px;margin:4px 0}\
            .replay-evidence ul{margin:4px 0;padding-left:20px}.replay-evidence .left-out{color:var(--muted)}\
            .taken-over{margin:8px 0 12px;font-size:13px}.taken-over h3{font-size:14px;margin:4px 0}\
            .taken-over ol.moments{margin:4px 0;padding-left:20px}.taken-over ol.moments>li{margin:6px 0}\
            .taken-over .at{font-variant-numeric:tabular-nums}.taken-over .log{margin-left:0}\
            .conversation{margin:8px 0 12px;font-size:13px}.conversation h3{font-size:14px;margin:4px 0}\
            .conversation ol.said{margin:4px 0;padding-left:20px}.conversation .at{font-variant-numeric:tabular-nums;\
            color:var(--muted)}.conversation li.hands,.conversation li.driver{color:var(--muted)}\
            details.changes,.changes.none{grid-column:2/-1;font-size:12px;color:var(--muted)}\
            details.changes>summary{cursor:pointer;width:max-content}\
            details.changes ul{list-style:none;margin:2px 0;padding:0 0 0 14px;color:var(--text);\
            font:12px/1.5 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;overflow-wrap:anywhere}\
            details.changes li{padding:0}details.changes li.more{color:var(--muted)}\
            .status.asserted{color:var(--muted)}.status.partly-asserted,.changes .no-assertion{color:#9a6700}\
            .status.not-asserted,.status.changed-nothing{color:#cf222e}.step .text .status{font-size:12px}\
            .changes .no-assertion{font-family:system-ui,sans-serif}\
            .changes .suggest{padding-left:14px;color:var(--muted)}.changes .suggest code{color:var(--text)}\
            ul.changed-by{list-style:none;margin:2px 0;padding:0 0 0 14px;\
            font:12px/1.5 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;overflow-wrap:anywhere}\
            ul.changed-by li.more{color:var(--muted)}\
            .finding{margin:2px 0 2px 28px;font-size:12px;color:#9a6700;overflow-wrap:anywhere}\
            .badge.findings{background:#fff8e1;color:#9a6700}\
            a.badge.video{background:#e7f0fb;color:#1f5fbf;text-decoration:none}\
            .difference{margin:0 0 12px;padding:8px 12px;border:1px solid var(--line);border-radius:6px}\
            .difference p{margin:0 0 4px}\
            .why{margin:0 0 8px;color:var(--muted);font-size:13px;overflow-wrap:anywhere}
            pre.diff{margin:0 0 8px;padding:8px 10px;background:var(--code);border-radius:6px;overflow-x:auto;\
            font:13px/1.5 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace}
            pre.diff span{display:block}pre.diff .add{background:color-mix(in srgb,var(--pass) 12%,transparent)}
            pre.diff .del{background:color-mix(in srgb,var(--fail) 12%,transparent)}
            main:not(.full-steps) .has-diff>ol.steps{display:none}main.full-steps pre.diff{display:none}
            a{color:var(--accent)}
            .replay{display:inline-flex;gap:4px;align-items:baseline}
            button.copy{font:12px/1 system-ui,sans-serif;padding:2px 5px;border:1px solid var(--line);border-radius:4px;\
            background:var(--surface);color:var(--muted);cursor:pointer}
            button.copy:hover,button.copy:focus-visible{color:var(--accent);border-color:var(--accent)}
            .run-again select{font:12px system-ui,sans-serif}.run-again .hint{font-size:12px;color:var(--muted)}
            .run-again .hint:empty{display:none}
            .copied{font-size:12px;font-weight:400;color:var(--pass)}.copied.manual{color:var(--muted)}.copied:empty{display:none}
            code.replay-line{display:block;grid-column:2/-1;margin:4px 0;padding:4px 6px;font-weight:400;\
            white-space:pre-wrap;overflow-wrap:anywhere;user-select:all}
            details>code.replay-line{margin-left:calc(2.6em + 8px)}
            @media (max-width:600px){dl.failure{grid-template-columns:1fr}dl.failure dd{margin-bottom:6px}\
            li.step,li.group>details>summary{grid-template-columns:2.2em minmax(0,1fr)}\
            .meta{grid-column:2;justify-content:flex-start;white-space:normal;flex-wrap:wrap;gap:0 8px}\
            ol.steps ol{padding-left:10px;margin-left:2px}}
            """;

    /** The screenshot viewer: one scenario's screenshots, its Step Targets spotlighted; the script fills it. */
    private static final String VIEWER = """
            <div class="viewer" id="viewer" role="dialog" aria-modal="true" aria-label="Screenshot" hidden>
            <header><span class="v-title"></span><button type="button" data-v="prev">‹ prev</button>\
            <button type="button" data-v="next">next ›</button><a class="v-png" href="">open PNG</a>\
            <button type="button" data-v="close">close · Esc</button></header>
            <div class="stage"><span class="shot"><img alt=""><span class="spot"></span></span>\
            <p class="note" hidden></p></div>
            <div class="strip"></div>
            </div>
            """;

    /** Show passing, changed only, and search; without the script the passing section stays hidden. */
    private static final String SCRIPT = """
            (function(){
              var passing=document.getElementById('show-passing'),changed=document.getElementById('changed-only'),
                  search=document.getElementById('search'),none=document.getElementById('no-match');
              function apply(){
                var q=search.value.trim().toLowerCase(),only=changed&&changed.checked,shown=0;
                document.querySelectorAll('details.scenario').forEach(function(d){
                  var ok=(!q||d.dataset.search.indexOf(q)>=0)&&(!only||d.dataset.changed==='true');
                  d.hidden=!ok;
                  if(ok&&d.closest('section').id!=='passing'){shown++;}
                });
                var p=document.getElementById('passing');
                p.hidden=!(passing.checked||q);
                if(!p.hidden){p.querySelectorAll('details.scenario').forEach(function(d){if(!d.hidden){shown++;}});}
                ['changed','failed'].forEach(function(id){
                  var s=document.getElementById(id);
                  if(s){s.querySelectorAll('.none').forEach(function(n){n.hidden=!!(q||only);});}
                });
                none.hidden=!(q||only)||shown>0;
              }
              [passing,changed].forEach(function(c){if(c){c.addEventListener('change',apply);}});
              // changed scenarios: their diff against the base run, or their full steps
              var diff=document.getElementById('show-diff');
              if(diff){diff.addEventListener('change',function(){
                document.querySelector('main').classList.toggle('full-steps',!diff.checked);});}
              // the Step Targets' spotlights: on, or off for the whole report
              var hl=document.getElementById('highlight');
              function highlight(on){document.body.classList.toggle('no-highlight',!on);if(hl){hl.checked=on;}}
              if(hl){hl.addEventListener('change',function(){highlight(hl.checked);});}
              // a screenshot opens in the viewer, with its scenario's other screenshots; a tree opens under its step
              var viewer=document.getElementById('viewer'),frames=[],at=0,
                  NOTES={gone:'No box: the component is no longer on the page.',
                         outside:'No box: the component is outside the visible area.'};
              function frame(a){
                var li=a.closest('li'),t;
                if(li){
                  t='<span class="idx"></span><span class="t"></span>';
                }else{
                  t='<span class="mark">✘</span> <span class="t"></span>';
                }
                return {href:a.getAttribute('href'),box:a.getAttribute('data-highlight'),
                  missing:a.getAttribute('data-missing'),title:t,
                  idx:li?li.querySelector('.idx').textContent:'',
                  text:li?li.querySelector('.text').textContent
                    :'Failure: '+a.closest('details.scenario').querySelector('summary .name').textContent};
              }
              function show(i){
                at=(i+frames.length)%frames.length;
                var f=frames[at],title=viewer.querySelector('.v-title'),spot=viewer.querySelector('.spot'),
                    note=viewer.querySelector('.note');
                title.innerHTML=f.title;
                var idx=title.querySelector('.idx');if(idx){idx.textContent=f.idx;}
                title.querySelector('.t').textContent=f.text;
                viewer.querySelector('.stage img').src=f.href;
                viewer.querySelector('.v-png').href=f.href;
                if(f.box){
                  var b=f.box.split(' ');
                  spot.style.left=b[0]*100+'%';spot.style.top=b[1]*100+'%';
                  spot.style.width=b[2]*100+'%';spot.style.height=b[3]*100+'%';
                }
                spot.hidden=!f.box;
                note.hidden=!f.missing;note.textContent=f.missing?NOTES[f.missing]||'':'';
                viewer.querySelectorAll('.strip button').forEach(function(b,k){
                  if(k===at){b.setAttribute('aria-current','true');b.scrollIntoView({block:'nearest',inline:'nearest'});}
                  else{b.removeAttribute('aria-current');}
                });
              }
              function open(a){
                var scenario=a.closest('details.scenario'),
                    links=Array.prototype.slice.call(scenario.querySelectorAll('a.snap[data-image]'))
                      .concat(Array.prototype.slice.call(scenario.querySelectorAll('.evidence a.shot')));
                frames=links.map(frame);
                var strip=viewer.querySelector('.strip');strip.textContent='';
                frames.forEach(function(f,k){
                  var b=document.createElement('button'),img=document.createElement('img'),s=document.createElement('span');
                  b.type='button';b.title=f.text;img.src=f.href;img.alt='';img.loading='lazy';
                  s.textContent=f.idx||'✘';b.appendChild(img);b.appendChild(s);
                  b.addEventListener('click',function(){show(k);});
                  strip.appendChild(b);
                });
                viewer.hidden=false;
                show(links.indexOf(a));
                viewer.querySelector('[data-v=close]').focus();
              }
              function close(){viewer.hidden=true;}
              viewer.addEventListener('click',function(e){
                var v=e.target.closest('[data-v]');
                if(!v){return;}
                var what=v.getAttribute('data-v');
                if(what==='prev'){show(at-1);}else if(what==='next'){show(at+1);}else{close();}
              });
              document.addEventListener('keydown',function(e){
                if(viewer.hidden||e.ctrlKey||e.metaKey||e.altKey){return;}
                if(e.key==='Escape'){close();}
                else if(e.key==='ArrowRight'){show(at+1);}
                else if(e.key==='ArrowLeft'){show(at-1);}
                else if(e.key==='h'){highlight(document.body.classList.contains('no-highlight'));}
                else{return;}
                e.preventDefault();
              });
              document.addEventListener('click',function(e){
                var a=e.target.closest('a.snap[data-image],a.shot[data-image],a.snap[data-tree]');
                if(!a||e.ctrlKey||e.metaKey||e.shiftKey){return;}
                e.preventDefault();
                if(a.hasAttribute('data-image')){open(a);return;}
                var li=a.closest('li'),shown=li.querySelector(':scope > iframe.snap-tree');
                if(shown){shown.remove();return;}
                shown=document.createElement('iframe');
                shown.className='snap-tree';shown.title='The component tree after this step';
                shown.src=a.getAttribute('href');
                li.appendChild(shown);
              });
              // a step's copy button: its Replay line to the clipboard; where the clipboard API is missing or refused
              // (a report opened from file://), the line is selected under the step, copied if the browser lets it
              document.addEventListener('click',function(e){
                var b=e.target.closest('button.copy');
                if(!b){return;}
                e.preventDefault(); // a Backend Step's button is in its heading: it doesn't fold it
                var line=b.getAttribute('data-copy')||b.getAttribute('data-replay'),status=b.nextElementSibling,
                    row=b.closest('li.step')||b.closest('summary')||b.closest('p'),shown=row.parentNode.querySelector('.replay-line');
                if(shown){shown.remove();}
                function say(text,keep){
                  status.textContent=text;status.classList.toggle('manual',!!keep);
                  var note=b.getAttribute('data-note');
                  if(note){
                    var a=document.createElement('a');
                    a.href=b.getAttribute('data-href');a.textContent=note;
                    status.appendChild(document.createTextNode(' · '));status.appendChild(a);
                  }
                  clearTimeout(b.timer);
                  if(!keep&&!note){b.timer=setTimeout(function(){status.textContent='';},2000);}
                }
                function select(){
                  var code=document.createElement('code');
                  code.className='replay-line';code.textContent=line;
                  if(row.tagName==='SUMMARY'){row.after(code);}else{row.appendChild(code);}
                  var range=document.createRange(),sel=window.getSelection();
                  range.selectNodeContents(code);sel.removeAllRanges();sel.addRange(range);
                  var copied=false;
                  try{copied=document.execCommand('copy');}catch(err){}
                  if(copied){sel.removeAllRanges();code.remove();say('Copied');}else{say('Select and copy',true);}
                }
                if(navigator.clipboard&&window.isSecureContext){
                  navigator.clipboard.writeText(line).then(function(){say('Copied');},select);
                }else{
                  select();
                }
              });
              // a scenario's “Run again with”: its button copies the line of the evidence chosen (#1028)
              document.addEventListener('change',function(e){
                var select=e.target.closest('.run-again select');
                if(!select){return;}
                var box=select.closest('.run-again'),b=box.querySelector('button.copy'),
                    option=select.options[select.selectedIndex];
                b.setAttribute('data-copy',select.value);
                box.querySelector('.hint').textContent=option.getAttribute('data-hint');
                var shown=box.closest('p').querySelector('.replay-line');
                if(shown){shown.remove();}
              });
              search.addEventListener('input',apply);
            })();
            """;
}
