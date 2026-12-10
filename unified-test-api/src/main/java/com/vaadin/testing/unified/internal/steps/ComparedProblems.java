package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.ViewportSize;
import com.vaadin.testing.unified.internal.console.ReplayLine;
import com.vaadin.testing.unified.internal.steps.RunProblems.Problem;
import com.vaadin.testing.unified.internal.steps.RunProblems.Views;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Runs compared, as the guided report's problems (#1057), next to a run's own ({@link RunProblems}):
 * <ul>
 * <li>{@code compared}: a scenario that ends differently on another Testing Tool, or takes other User Steps there,
 * the scenarios that differ the same way together, as failures are; in a Parity Check (ADR 0035), only the
 * {@code @ParityCheck} scenarios, with the Migration Constraint the failure points at. Written by a run compared with
 * another ({@code vaadin.testing.user-steps.compare-dir}) and by {@code CompareRuns}.</li>
 * <li>{@code viewport}: in a Viewport Comparison (ADR 0011), a Layout Finding at a Viewport, or a component the widest
 * reaches and a Viewport loses (one that needs review), the scenarios that show it in the same view together. Written by
 * {@code CompareRuns}.</li>
 * </ul>
 * Each carries both sides, so the coach can show them side by side, and the line that runs it again on both Testing
 * Tools, or at both Viewports, from disk.
 */
public final class ComparedProblems {

    private ComparedProblems() {
    }

    // ------------------------------------------------------------------------------------- another Testing Tool

    /**
     * The problems of a run's comparisons with other Testing Tools: those that end differently first, then those that
     * take other User Steps, each in the run's order.
     *
     * @param tool the run's Testing Tool, as stored or shown
     * @param otherDirs each scenario of the other runs as the report keys it, when the report holds them
     *        ({@code CompareRuns}); null when it doesn't
     */
    public static List<Problem> compared(String tool, List<RunComparison> comparisons, Views views,
            Function<ScenarioResult, String> otherDirs) {
        List<Problem> ending = new ArrayList<>();
        List<Problem> steps = new ArrayList<>();
        for (RunComparison c : comparisons) {
            boolean parity = c.parityCheck(tool);
            Map<String, List<RunComparison.Difference>> groups = new LinkedHashMap<>();
            for (RunComparison.Difference d : c.differences()) {
                if (parity && !d.here().parityCheck() && !d.there().parityCheck()) {
                    continue;
                }
                groups.computeIfAbsent(key(d, parity), k -> new ArrayList<>()).add(d);
            }
            for (List<RunComparison.Difference> group : groups.values()) {
                Problem p = problem(id(tool), id(c.otherTool()), group, parity, views, otherDirs);
                (group.get(0).endsDifferently() ? ending : steps).add(p);
            }
        }
        List<Problem> problems = new ArrayList<>(ending);
        problems.addAll(steps);
        return problems;
    }

    /** The scenarios that differ the same way: the same results, the same step where they fail or part. */
    private static String key(RunComparison.Difference d, boolean parity) {
        String parting = d.parting().map(p -> p.position() + "\n" + p.here() + "\n" + p.there()).orElse("");
        return String.join("\n", d.here().status(), d.there().status(), String.valueOf(failedStep(d.here())),
                String.valueOf(failedStep(d.there())), String.valueOf(failure(d.here())),
                String.valueOf(failure(d.there())), parting,
                parity ? hint(d).map(h -> h.text(x -> x)).orElse("") : "");
    }

    private static Problem problem(String hereTool, String thereTool, List<RunComparison.Difference> group,
            boolean parity, Views views, Function<ScenarioResult, String> otherDirs) {
        RunComparison.Difference d = group.get(0);
        ScenarioResult here = d.here();
        ScenarioResult there = d.there();
        String hereName = shown(hereTool);
        String thereName = shown(thereTool);
        Optional<RunComparison.Parting> parting = d.parting();
        // the step the problem is about, in this run: where it failed, else where its steps part from the other's
        String index = here.failed() && here.failure() != null ? ScenarioResult.string(here.failure(), "stepIndex")
                : parting.map(p -> indexAt(here, p.position())).orElse(null);
        Map<String, Object> step = RunProblems.step(here, index);
        String title;
        StringBuilder detail = new StringBuilder();
        if (d.endsDifferently()) {
            ScenarioResult failing = here.failed() ? here : there;
            String failingName = here.failed() ? hereName : thereName;
            Object number = failedNumber(failing);
            title = "Passes on " + (here.failed() ? thereName : hereName) + ", fails on " + failingName
                    + (number == null ? "" : " at step " + number);
            detail.append("On ").append(failingName).append(": ").append(failure(failing)).append(' ');
            if (ParityCheckSection.notSupportedOnVaadin8(failing) && RunComparison.isVaadin8(failing.tool())) {
                detail.append("The Vaadin 8 Testing Tool doesn't support what the test asks for. ");
            }
        } else {
            Object number = step == null ? parting.map(RunComparison.Parting::position).orElse(null)
                    : step.getOrDefault("number", step.get("index"));
            title = (here.failed() ? "Fails on both" : "Passes on both") + ", but " + hereName
                    + " takes other User Steps" + (number == null ? "" : " from step " + number);
        }
        parting.ifPresent(p -> detail.append("At step ").append(p.position()).append(", ").append(hereName)
                .append(p.here() == null ? " has no more steps" : " runs “" + p.here() + "”").append(" and ")
                .append(thereName).append(p.there() == null ? " has no more steps." : " runs “" + p.there() + "”.")
                .append(' '));
        if (group.size() > 1) {
            detail.append(group.size()).append(" tests do this.");
        }
        Map<String, Object> compared = new LinkedHashMap<>();
        compared.put("tool", hereTool);
        compared.put("with", thereTool);
        if (parity) {
            compared.put("parityCheck", true);
        }
        // the passing side first; when both end alike, the one compared with
        boolean hereFirst = d.endsDifferently() && here.passed();
        List<Object> sides = new ArrayList<>();
        Map<String, Object> hereSide = side(hereTool, here, null);
        hereSide.put("here", true);
        Map<String, Object> thereSide = side(thereTool, there, otherDirs);
        sides.add(hereFirst ? hereSide : thereSide);
        sides.add(hereFirst ? thereSide : hereSide);
        compared.put("sides", sides);
        parting.ifPresent(p -> {
            Map<String, Object> at = new LinkedHashMap<>();
            at.put("step", p.position());
            if (p.here() != null) {
                at.put("here", p.here());
            }
            if (p.there() != null) {
                at.put("there", p.there());
            }
            compared.put("partsAt", at);
        });
        if (parity) {
            hint(d).ifPresent(h -> compared.put("hint", h.text(code -> "`" + code + "`")));
        }
        // the reference runs first (Vaadin 8 in a Parity Check), the other compared with it
        boolean thisFirst = parity ? RunComparison.isVaadin8(hereTool) : false;
        List<ScenarioResult> heres = group.stream().map(RunComparison.Difference::here).toList();
        List<ScenarioResult> theres = group.stream().map(RunComparison.Difference::there).toList();
        compared.put("recheck", thisFirst ? ReplayLine.onBoth(line(heres), line(theres))
                : ReplayLine.onBoth(line(theres), line(heres)));
        List<String> where = group.stream().map(x -> views.before(x.here(), here.failed() && x.here().failure() != null
                ? ScenarioResult.string(x.here().failure(), "stepIndex")
                : x.parting().map(p -> indexAt(x.here(), p.position())).orElse(null))).filter(v -> v != null)
                .distinct().toList();
        return new Problem("compared", title, detail.toString().strip(), where, false, heres, step, null,
                Map.of("compared", compared));
    }

    /** One side of a comparison: its Testing Tool, how it ended, its User Steps and where it failed among them. */
    private static Map<String, Object> side(String tool, ScenarioResult s, Function<ScenarioResult, String> dirs) {
        Map<String, Object> side = new LinkedHashMap<>();
        side.put("tool", tool);
        side.put("status", s.status());
        if (dirs != null) {
            side.put("evidenceDir", dirs.apply(s));
        }
        side.put("steps", s.stepLines().stream().map(String::strip).toList());
        String failed = s.failed() && s.failure() != null ? ScenarioResult.string(s.failure(), "stepIndex") : null;
        if (failed != null) {
            List<Map<String, Object>> flat = RunProblems.flat(s.steps());
            for (int i = 0; i < flat.size(); i++) {
                if (failed.equals(flat.get(i).get("index"))) {
                    side.put("failedAt", i + 1);
                }
            }
        }
        return side;
    }

    private static Optional<ParityCheckSection.Hint> hint(RunComparison.Difference d) {
        boolean flipped = RunComparison.isVaadin8(d.here().tool());
        return ParityCheckSection.hint(flipped ? d.there() : d.here(), flipped ? d.here() : d.there());
    }

    /** The {@code index} of the entry at this 1-based position among {@link ScenarioResult#stepLines()}. */
    private static String indexAt(ScenarioResult s, int position) {
        List<Map<String, Object>> flat = RunProblems.flat(s.steps());
        return position >= 1 && position <= flat.size() ? ScenarioResult.string(flat.get(position - 1), "index")
                : null;
    }

    private static String failedStep(ScenarioResult s) {
        return s.failed() && s.failure() != null ? ScenarioResult.string(s.failure(), "stepIndex") : null;
    }

    private static Object failedNumber(ScenarioResult s) {
        Map<String, Object> step = RunProblems.step(s, failedStep(s));
        return step == null ? null : step.getOrDefault("number", step.get("index"));
    }

    /** A failure in one sentence: its expectation, else its cause or message's first line; null for a pass. */
    private static String failure(ScenarioResult s) {
        if (!s.failed() || s.failure() == null) {
            return null;
        }
        String expected = ScenarioResult.string(s.failure(), "expected");
        if (expected != null) {
            String found = ScenarioResult.string(s.failure(), "found");
            return "Expected " + expected + (found == null ? "." : ", found " + found + ".");
        }
        String line = RunProblems.firstLine(Optional.ofNullable(ScenarioResult.string(s.failure(), "cause"))
                .orElse(ScenarioResult.string(s.failure(), "message")));
        return line.isEmpty() ? "it fails." : line.endsWith(".") ? line : line + ".";
    }

    // ------------------------------------------------------------------------------------- a Viewport Comparison

    /**
     * The problems of a Viewport Comparison: each component a Viewport loses that needs review, then each Layout
     * Finding, at one size in one view, the scenarios that show it together.
     *
     * @param runs each run's scenario, by its evidence directory as {@link ViewportComparison} keeps it
     * @param outDir where the report is written: the screenshots and directories are relative to it
     */
    public static List<Problem> viewports(ViewportComparison vc, Function<String, ScenarioResult> runs, Views views,
            Path outDir) {
        record Hit(ViewportComparison.Scenario x, ViewportComparison.Point point, String size, ScenarioResult run,
                ViewportComparison.Lost lost, String finding) {
        }
        Map<String, List<Hit>> lost = new LinkedHashMap<>();
        Map<String, List<Hit>> findings = new LinkedHashMap<>();
        String reference = vc.reference().toString();
        for (ViewportComparison.Scenario x : vc.scenarios()) {
            for (ViewportComparison.Point point : x.points()) {
                point.atSize().forEach((size, at) -> {
                    ScenarioResult run = runs.apply(x.evidence().get(size));
                    if (run == null) {
                        return;
                    }
                    String view = String.valueOf(views.afterStep(run, point.index()));
                    for (ViewportComparison.Lost l : at.lost()) {
                        if (!l.explained() && !size.equals(reference)) {
                            lost.computeIfAbsent(String.join("\n", l.line(), l.why(), size, view),
                                    k -> new ArrayList<>()).add(new Hit(x, point, size, run, l, null));
                        }
                    }
                    for (String f : at.findings()) {
                        findings.computeIfAbsent(String.join("\n", f, size, view), k -> new ArrayList<>())
                                .add(new Hit(x, point, size, run, null, f));
                    }
                });
            }
        }
        List<Problem> problems = new ArrayList<>();
        List<List<Hit>> groups = new ArrayList<>(lost.values());
        groups.addAll(findings.values());
        for (List<Hit> group : groups) {
            Hit h = group.get(0);
            ViewportComparison.AtSize at = h.point().atSize().get(h.size());
            ViewportComparison.AtSize widest = h.point().atSize().get(reference);
            String where = "point " + h.point().number() + " (" + h.point().step() + ")";
            Set<ScenarioResult> scenarios = new LinkedHashSet<>();
            group.forEach(x -> scenarios.add(x.run()));
            String title;
            String detail;
            if (h.lost() != null) {
                title = h.lost().line() + " " + h.lost().why() + " at " + h.size();
                detail = "The widest, " + reference + ", reaches it at " + where + "; at " + h.size() + " it is "
                        + h.lost().why() + ".";
            } else {
                // as the Layout Finding reads: it may start with a tag, vaadin-app-layout
                title = h.finding() + " at " + h.size();
                detail = "A Layout Finding at " + where + (h.size().equals(reference) ? ", at the widest Viewport."
                        : widest != null && widest.findings().contains(h.finding()) ? "; the widest, " + reference
                                + ", has it too." : "; the widest, " + reference + ", doesn't have it.");
            }
            if (scenarios.size() > 1) {
                detail += " Seen in " + scenarios.size() + " tests.";
            }
            Map<String, Object> viewport = new LinkedHashMap<>();
            viewport.put("size", h.size());
            viewport.put("reference", reference);
            viewport.put("point", h.point().number());
            viewport.put("step", h.point().step());
            if (h.lost() != null) {
                viewport.put("line", h.lost().line());
                viewport.put("why", h.lost().why());
            } else {
                viewport.put("finding", h.finding());
            }
            // the widest's screenshot, then this size's: the coach shows them side by side
            List<Object> shots = new ArrayList<>();
            for (String size : h.size().equals(reference) ? List.of(reference) : List.of(reference, h.size())) {
                ViewportComparison.AtSize a = size.equals(h.size()) ? at : widest;
                Map<String, Object> shot = new LinkedHashMap<>();
                shot.put("size", size);
                String dir = h.x().evidence().get(size);
                if (dir != null) {
                    shot.put("evidenceDir", ViewportComparisonReport.dir(dir, outDir));
                }
                if (a != null && a.screenshot() != null) {
                    shot.put("screenshot", ViewportComparisonReport.link(a.screenshot(), outDir));
                }
                shots.add(shot);
            }
            viewport.put("shots", shots);
            List<ViewportSize> sizes = vc.sizes().stream()
                    .filter(v -> v.toString().equals(reference) || v.toString().equals(h.size())).toList();
            viewport.put("recheck", ReplayLine.atViewports(line(List.copyOf(scenarios)), sizes));
            List<String> where2 = group.stream().map(x -> views.afterStep(x.run(), x.point().index()))
                    .filter(v -> v != null).distinct().toList();
            problems.add(new Problem("viewport", title, detail, where2, false, List.copyOf(scenarios),
                    RunProblems.step(h.run(), h.point().index()), null, Map.of("viewport", viewport)));
        }
        return problems;
    }

    // ----------------------------------------------------------------------------------------------- helpers

    /**
     * The line that runs these scenarios: the first one's Replay line, its test filter naming them all when it is
     * Surefire's; without a Replay line, Maven's for it on its Testing Tool.
     */
    static String line(List<ScenarioResult> scenarios) {
        ScenarioResult first = scenarios.get(0);
        String line = first.replay() != null ? first.replay()
                : "mvn test -Dtest=" + shell(simpleClass(first) + "#" + first.testMethod())
                        + (first.tool() == null ? "" : " -Dvaadin.testing.tool=" + id(first.tool()));
        List<String> tests = scenarios.stream().map(s -> simpleClass(s) + "#" + s.testMethod()).distinct()
                .toList();
        if (tests.size() > 1 && line.matches("^mvn test -Dtest=(?:'[^']*'|\\S+).*")) {
            line = line.replaceFirst("-Dtest=(?:'[^']*'|\\S+)",
                    java.util.regex.Matcher.quoteReplacement("-Dtest=" + shell(String.join(",", tests))));
        }
        return line;
    }

    /** {@code CheckoutTest}, {@code OuterTest$Inner}: as Surefire's {@code -Dtest} names a class. */
    private static String simpleClass(ScenarioResult s) {
        return s.testClass().substring(s.testClass().lastIndexOf('.') + 1);
    }

    private static String shell(String value) {
        return value.matches("[A-Za-z0-9_.,:/=@%+-]+") ? value : "'" + value.replace("'", "'\\''") + "'";
    }

    /** A Testing Tool as {@code vaadin.testing.tool} names it: {@code vaadin8}, from {@code Vaadin 8} too. */
    static String id(String tool) {
        return tool == null ? "" : tool.toLowerCase(Locale.ROOT).replace(" ", "");
    }

    /** A Testing Tool's name in a sentence: {@code Vaadin 8}, {@code Playwright}. */
    static String shown(String id) {
        try {
            return com.vaadin.testing.unified.TestingTool.parse(id).displayName();
        } catch (RuntimeException e) {
            return id.isEmpty() ? id : Character.toUpperCase(id.charAt(0)) + id.substring(1);
        }
    }
}
