package com.vaadin.testing.unified.internal.steps;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A run's To-dos (#1049), for the guided report: its scenarios grouped by cause, most important first, each with
 * the views it happens in and its text in words, read from the run's own {@code user-steps.json} and written into
 * {@code summary.json} (ADR 0039: what the page shows is in the files). No AI Agent writes any of it.
 *
 * <ol>
 * <li>{@code fails}: lookups that failed with the same Did you mean are one To-do, with the decision the run can
 * offer (change the tests, or change the application back); any other failure is one To-do per failed step, the
 * scenarios that failed at the same step the same way together.</li>
 * <li>{@code proves-nothing}: a passing scenario whose action changed nothing, or whose assertion reads what its step
 * didn't change.</li>
 * <li>{@code finding}: Unnamed Controls, one To-do per view, and one for those seen on every view the run
 * reached.</li>
 * <li>{@code later}: the scenarios that end without a check, as one To-do.</li>
 * </ol>
 * A run compared with another Testing Tool has its {@code compared} To-dos after its failures, and runs compared
 * by {@code CompareRuns} have {@code compared} and {@code viewport} To-dos ({@link ComparedProblems}, #1057).
 */
public final class RunProblems {

    private RunProblems() {
    }

    /** One option of a decision: what the person picks, and what it means. */
    public record Option(String label, String note) {
    }

    /** A decision the run itself can offer the person; never an AI Agent's (#1043). */
    public record Decision(String question, List<Option> options) {
    }

    /**
     * One cause.
     *
     * @param step the failing (or doubtful) step of its first scenario: {@code index}, {@code number}, {@code text};
     *        null when it has none
     * @param views the views it happens in, by name when a scenario opened the view's class there, else by path;
     *        empty when not known or {@code everyView}
     * @param more what its kind adds, as {@code summary.json} has it: {@code compared} and {@code viewport}
     *        (#1057); empty for the others
     */
    public record Problem(String kind, String title, String detail, List<String> views, boolean everyView,
            List<ScenarioResult> scenarios, Map<String, Object> step, Decision decision, Map<String, Object> more) {

        public Problem(String kind, String title, String detail, List<String> views, boolean everyView,
                List<ScenarioResult> scenarios, Map<String, Object> step, Decision decision) {
            this(kind, title, detail, views, everyView, scenarios, step, decision, Map.of());
        }

        /**
         * The To-do as what to do, in a few words (ADR 0041): {@code Fix a failing test}, {@code Make 2 tests check
         * something}, {@code Name 2 controls}, {@code Make a test end the same on Selenium}, {@code Keep a component
         * within reach at 375x667}. Its title, what the run found, is the line of why under it. The report,
         * {@code summary.md} and the build log all say it in these words: {@code summary.json} carries it as
         * {@code name}.
         */
        public String name() {
            int n = scenarios.size();
            switch (kind) {
            case "fails":
                return n > 1 ? "Fix " + n + " failing tests" : "Fix a failing test";
            case "proves-nothing":
                return n > 1 ? "Make " + n + " tests check something" : "Make a test check something";
            case "finding": {
                Matcher m = CONTROLS.matcher(title);
                return m.find() ? "Name " + m.group(1) + " controls" : "Name a control";
            }
            case "compared": {
                String other = null;
                if (more.get("compared") instanceof Map<?, ?> c && c.get("sides") instanceof List<?> sides) {
                    for (Object side : sides) {
                        if (side instanceof Map<?, ?> s && !Boolean.TRUE.equals(s.get("here"))
                                && s.get("tool") != null) {
                            other = ComparedProblems.shown(String.valueOf(s.get("tool")));
                            break;
                        }
                    }
                }
                return (n > 1 ? "Make " + n + " tests end the same" : "Make a test end the same")
                        + (other == null ? " on both Testing Tools" : " on " + other);
            }
            case "viewport": {
                Map<?, ?> v = more.get("viewport") instanceof Map<?, ?> m ? m : Map.of();
                return (v.get("line") != null ? "Keep a component within reach at " : "Fix a Layout Finding at ")
                        + v.get("size");
            }
            default:
                return title;
            }
        }

        /**
         * The To-do's test in words, as the report says it: {@code CheckoutTest › pays}, then how many more,
         * {@code and 2 other tests}.
         */
        public String testInWords() {
            if (scenarios.isEmpty()) {
                return "";
            }
            ScenarioResult s = scenarios.get(0);
            String test = s.testClass().substring(s.testClass().lastIndexOf('.') + 1).replace("$", " › ") + " › "
                    + s.testMethod();
            int more = scenarios.size() - 1;
            return test + (more == 0 ? "" : " and " + more + (more == 1 ? " other test" : " other tests"));
        }

        /** {@code summary.json}'s To-do, as {@link #json(java.util.function.Function)} has it. */
        public Map<String, Object> asJson(java.util.function.Function<ScenarioResult, String> dirs) {
            return json(dirs);
        }

        /** As {@code summary.json} has it. */
        Map<String, Object> json(java.util.function.Function<ScenarioResult, String> dirs) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("kind", kind);
            m.put("name", name());
            m.put("title", title);
            m.put("detail", detail);
            m.put("views", views);
            if (everyView) {
                m.put("everyView", true);
            }
            m.put("scenarios", scenarios.stream().map(dirs).toList());
            if (step != null) {
                m.put("step", step);
            }
            if (decision != null) {
                Map<String, Object> d = new LinkedHashMap<>();
                d.put("question", decision.question());
                d.put("options", decision.options().stream().map(o -> {
                    Map<String, Object> option = new LinkedHashMap<>();
                    option.put("label", o.label());
                    option.put("note", o.note());
                    return option;
                }).toList());
                m.put("decision", d);
            }
            m.putAll(more);
            return m;
        }
    }

    // ------------------------------------------------------------------------------------------------- the To-dos

    public static List<Problem> of(List<ScenarioResult> scenarios) {
        return of(scenarios, null, List.of());
    }

    /**
     * The run's To-dos, with those of its comparisons with other Testing Tools after its failures (#1057): a run
     * compared with another through {@code vaadin.testing.user-steps.compare-dir}.
     *
     * @param tool the run's Testing Tool, as stored or shown; null without comparisons
     */
    public static List<Problem> of(List<ScenarioResult> scenarios, String tool, List<RunComparison> comparisons) {
        Views views = Views.of(scenarios);
        List<Problem> problems = new ArrayList<>();
        problems.addAll(failures(scenarios, views));
        if (tool != null) {
            problems.addAll(ComparedProblems.compared(tool, comparisons, views, null));
        }
        problems.addAll(provesNothing(scenarios, views));
        problems.addAll(unnamed(scenarios, views));
        List<ScenarioResult> unchecked = scenarios.stream().filter(s -> s.unchecked().isPresent()).toList();
        if (!unchecked.isEmpty()) {
            problems.add(new Problem("later",
                    unchecked.size() == 1 ? "A test ends without a check" : unchecked.size() + " tests end without a check",
                    "They pass as long as nothing throws: the result of their last action is never checked.", List.of(),
                    false, unchecked, null, null));
        }
        return problems;
    }

    /**
     * The run in one sentence, as the To do list opens with it (ADR 0041): what the run found, by kind of To-do, in
     * words, then how many things to do: {@code 1 test fails and 2 tests may not check what they should. 3 things to
     * do, in this order.}
     */
    public static String headline(long failed, List<Problem> problems) {
        List<Problem> todo = problems.stream().filter(p -> !p.kind().equals("later")).toList();
        if (todo.isEmpty()) {
            return problems.isEmpty() ? "No test fails, and there is nothing to do."
                    : "No test fails, and there is nothing to do now. Later: " + lowerFirst(problems.get(0).title()) + ".";
        }
        List<String> found = new ArrayList<>();
        // a failure that is only a To-do of another kind, a test that fails on one Testing Tool of runs compared, is
        // said by that kind: one test, said once
        if (failed > 0 && todo.stream().anyMatch(p -> p.kind().equals("fails"))) {
            found.add(failed == 1 ? "1 test fails" : failed + " tests fail");
        }
        tests(todo, "proves-nothing").ifPresent(n -> found.add(n == 1 ? "1 test may not check what it should"
                : n + " tests may not check what they should"));
        tests(todo, "finding").ifPresent(n -> found.add(n == 1 ? "1 test shows controls without a name"
                : n + " tests show controls without a name"));
        tests(todo, "compared").ifPresent(n -> found.add(n == 1 ? "1 test differs on another Testing Tool"
                : n + " tests differ on another Testing Tool"));
        tests(todo, "viewport").ifPresent(n -> found.add(n == 1 ? "1 test loses something at a Viewport"
                : n + " tests lose something at a Viewport"));
        if (failed == 0) {
            found.add(0, "No test fails");
        }
        String said = found.size() == 1 ? found.get(0)
                : String.join(", ", found.subList(0, found.size() - 1)) + " and " + found.get(found.size() - 1);
        if (failed == 0) {
            // “No test fails, but 2 tests may not check what they should”
            said = found.size() == 2 ? found.get(0) + ", but " + found.get(1)
                    : found.get(0) + ", but " + String.join(", ", found.subList(1, found.size() - 1)) + " and "
                            + found.get(found.size() - 1);
        }
        return said + ". " + (todo.size() == 1 ? "1 thing to do." : todo.size() + " things to do, in this order.");
    }

    /** How many tests a kind of To-do is in, if any: a test run on two Testing Tools, or at two Viewports, is one. */
    private static Optional<Long> tests(List<Problem> problems, String kind) {
        long n = problems.stream().filter(p -> p.kind().equals(kind)).flatMap(p -> p.scenarios().stream())
                .map(s -> s.testClass() + "#" + s.testMethod() + "#" + s.displayName()).distinct().count();
        return n == 0 ? Optional.empty() : Optional.of(n);
    }

    private record Group(String key, List<ScenarioResult> scenarios) {
    }

    /** The failures as To-dos, most tests first: those of runs compared too, every run's together. */
    public static List<Problem> failures(List<ScenarioResult> scenarios, Views views) {
        Map<String, List<ScenarioResult>> groups = new LinkedHashMap<>();
        for (ScenarioResult s : scenarios) {
            if (s.failed() && s.failure() != null) {
                groups.computeIfAbsent(failureKey(s.failure(), s), k -> new ArrayList<>()).add(s);
            }
        }
        List<Problem> problems = new ArrayList<>();
        groups.values().forEach(group -> problems.add(failure(group, views)));
        // more tests first; the run's order otherwise
        problems.sort(Comparator.comparingInt((Problem p) -> -p.scenarios().size()));
        return problems;
    }

    private static String failureKey(Map<String, Object> failure, ScenarioResult s) {
        String suggestion = ScenarioResult.string(failure, "suggestion");
        if (suggestion != null) {
            return "did-you-mean\n" + ScenarioResult.string(failure, "lookup") + "\n" + suggestion;
        }
        String expected = ScenarioResult.string(failure, "expected");
        String step = stepText(s, ScenarioResult.string(failure, "stepIndex"));
        if (expected != null && step != null) {
            return "same\n" + step + "\n" + expected + "\n" + ScenarioResult.string(failure, "found");
        }
        return "one\n" + RunSummaryJson.dirInRun(s);
    }

    private static Problem failure(List<ScenarioResult> group, Views views) {
        ScenarioResult first = group.get(0);
        Map<String, Object> f = first.failure();
        String index = ScenarioResult.string(f, "stepIndex");
        Map<String, Object> step = step(first, index);
        List<String> where = distinct(group.stream().map(s -> views.before(s, ScenarioResult.string(s.failure(), "stepIndex"))));
        String expected = ScenarioResult.string(f, "expected");
        String found = ScenarioResult.string(f, "found");
        StringBuilder detail = new StringBuilder();
        if (expected != null) {
            detail.append("Expected ").append(expected).append(found == null ? "." : ", found " + found + ".");
            List<?> near = f.get("nearMisses") instanceof List<?> l ? l : List.of();
            if (!near.isEmpty()) {
                detail.append(" Nearby: ").append(String.join(", ", near.stream().map(String::valueOf).toList()))
                        .append('.');
            }
        } else {
            detail.append(firstLine(Optional.ofNullable(ScenarioResult.string(f, "cause"))
                    .orElse(ScenarioResult.string(f, "message"))));
        }
        String suggestion = ScenarioResult.string(f, "suggestion");
        String tests = group.size() == 1 ? "The test" : group.size() + " tests";
        if (suggestion != null) {
            String[] pair = renamed(ScenarioResult.string(f, "lookup"), suggestion, expected);
            String title;
            Decision decision;
            String recipe = "Did you mean: " + suggestion + ". The ApplyDidYouMean recipe writes it into the "
                    + (group.size() == 1 ? "test." : "tests.");
            String back = "The application was changed by mistake: change it back, and the "
                    + (group.size() == 1 ? "test stays" : "tests stay") + " as " + (group.size() == 1 ? "it is." : "they are.");
            String change = group.size() == 1 ? "change the test" : "change the tests";
            if (pair != null) {
                title = tests + (group.size() == 1 ? " looks for “" : " look for “") + pair[0] + "”; the page has “"
                        + pair[1] + "”";
                decision = new Decision("Which is right, “" + pair[0] + "” or “" + pair[1] + "”?",
                        List.of(new Option("“" + pair[1] + "” is right: " + change, recipe),
                                new Option("“" + pair[0] + "” is right: change the application back", back)));
            } else {
                title = tests + (group.size() == 1 ? " finds nothing; the run suggests another lookup"
                        : " find nothing; the run suggests another lookup");
                decision = new Decision("Is the suggested lookup right?", List.of(new Option("Yes: " + change, recipe),
                        new Option("No: change the application back", back)));
            }
            return new Problem("fails", title, detail.toString(), where, false, group, step, decision);
        }
        String title = step != null ? "Step " + step.get("number") + " fails: " + step.get("text")
                : (group.size() == 1 ? "The test fails" : group.size() + " tests fail") + " outside its User Steps";
        return new Problem("fails", title, detail.toString(), where, false, group, step, null);
    }

    private static final Pattern CONTROLS = Pattern.compile("^(\\d+) controls");
    private static final Pattern LITERAL = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern CURLY = Pattern.compile("“([^”]*)”");

    /**
     * The one string the failed lookup and its Did you mean differ in, as the ApplyDidYouMean recipe reads it:
     * {@code {wanted, suggested}}; null when they differ in more than one, or the lookup isn't known.
     */
    static String[] renamed(String lookup, String suggestion, String expected) {
        List<String> suggested = matches(LITERAL, suggestion);
        if (lookup != null) {
            List<String> wanted = matches(LITERAL, lookup);
            if (wanted.size() != suggested.size()) {
                return null;
            }
            String[] pair = null;
            for (int i = 0; i < wanted.size(); i++) {
                if (!wanted.get(i).equals(suggested.get(i))) {
                    if (pair != null) {
                        return null;
                    }
                    pair = new String[] { wanted.get(i), suggested.get(i) };
                }
            }
            return pair;
        }
        List<String> wanted = expected == null ? List.of() : matches(CURLY, expected);
        return wanted.size() == 1 && suggested.size() == 1 && !wanted.get(0).equals(suggested.get(0))
                ? new String[] { wanted.get(0), suggested.get(0) } : null;
    }

    private static List<String> matches(Pattern p, String text) {
        List<String> out = new ArrayList<>();
        Matcher m = p.matcher(text);
        while (m.find()) {
            out.add(m.group(1).replace("\\\"", "\""));
        }
        return out;
    }

    private static List<Problem> provesNothing(List<ScenarioResult> scenarios, Views views) {
        // the same doubt on the same step in the same view is one cause, whichever tests show it
        Map<String, List<ScenarioResult>> groups = new LinkedHashMap<>();
        Map<String, List<Map<String, Object>>> doubtsOf = new HashMap<>();
        for (ScenarioResult s : scenarios) {
            if (!s.passed()) {
                continue;
            }
            List<Map<String, Object>> doubts = s.findings().stream()
                    .filter(f -> "changed-nothing".equals(f.get("kind")) || "misplaced-assertion".equals(f.get("kind")))
                    .toList();
            if (doubts.isEmpty()) {
                continue;
            }
            Map<String, Object> f = doubts.get(0);
            String index = ScenarioResult.string(f, "stepIndex");
            String key = f.get("kind") + "\n" + stepText(s, index) + "\n" + views.before(s, index);
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
            doubtsOf.putIfAbsent(key, doubts);
        }
        List<Problem> problems = new ArrayList<>();
        groups.forEach((key, group) -> {
            ScenarioResult s = group.get(0);
            List<Map<String, Object>> doubts = doubtsOf.get(key);
            Map<String, Object> f = doubts.get(0);
            String index = ScenarioResult.string(f, "stepIndex");
            Map<String, Object> step = step(s, index);
            String text = step == null ? "" : String.valueOf(step.get("text"));
            String title = "changed-nothing".equals(f.get("kind")) ? "A step changes nothing: " + text
                    : "A check reads what its step didn't change: " + text;
            // the first doubt in words; the others, on the checks after it, counted
            int more = doubts.size() - 1;
            String detail = ScenarioResult.string(f, "text")
                    + (more == 0 ? "" : ", and " + (more == 1 ? "1 more doubt" : more + " more doubts") + " after it")
                    + (group.size() == 1 ? ". The test passes, so it may prove nothing."
                            : ". " + group.size() + " tests do this and pass, so they may prove nothing.");
            problems.add(new Problem("proves-nothing", title, detail,
                    distinct(java.util.stream.Stream.of(views.before(s, index))), false, group, step, null));
        });
        problems.sort(Comparator.comparingInt((Problem p) -> -p.scenarios().size()));
        return problems;
    }

    private static List<Problem> unnamed(List<ScenarioResult> scenarios, Views views) {
        // control → view → scenarios, in the run's order
        Map<String, Map<String, Set<ScenarioResult>>> seen = new LinkedHashMap<>();
        Set<String> reached = new LinkedHashSet<>();
        for (ScenarioResult s : scenarios) {
            if (s.viewDiffsOff()) {
                continue;
            }
            String current = null;
            for (Map<String, Object> entry : flat(s.steps())) {
                current = views.after(entry, current);
                if (current != null) {
                    reached.add(current);
                }
                if (entry.get("unnamed") instanceof List<?> controls && current != null) {
                    for (Object c : controls) {
                        seen.computeIfAbsent(String.valueOf(c), k -> new LinkedHashMap<>())
                                .computeIfAbsent(current, k -> new LinkedHashSet<>()).add(s);
                    }
                }
            }
        }
        List<String> everywhere = new ArrayList<>();
        Map<String, List<String>> byView = new LinkedHashMap<>();
        seen.forEach((control, where) -> {
            if (reached.size() > 1 && where.keySet().containsAll(reached)) {
                everywhere.add(control);
            } else {
                where.keySet().forEach(v -> byView.computeIfAbsent(v, k -> new ArrayList<>()).add(control));
            }
        });
        List<Problem> problems = new ArrayList<>();
        if (!everywhere.isEmpty()) {
            problems.add(unnamedProblem(everywhere, null, scenarios, seen));
        }
        byView.forEach((view, controls) -> problems.add(unnamedProblem(controls, view, scenarios, seen)));
        problems.sort(Comparator.comparingInt((Problem p) -> p.everyView() ? 0 : 1)
                .thenComparingInt(p -> -p.scenarios().size()));
        return problems;
    }

    private static Problem unnamedProblem(List<String> controls, String view, List<ScenarioResult> run,
            Map<String, Map<String, Set<ScenarioResult>>> seen) {
        Set<ScenarioResult> in = new LinkedHashSet<>();
        for (String c : controls) {
            seen.get(c).forEach((v, s) -> {
                if (view == null || view.equals(v)) {
                    in.addAll(s);
                }
            });
        }
        List<ScenarioResult> ordered = run.stream().filter(in::contains).toList();
        String where = view == null ? "in every view" : "on " + view;
        String title = (controls.size() == 1 ? "A control has no name, " : controls.size() + " controls have no name, ")
                + where;
        boolean allPass = ordered.stream().allMatch(ScenarioResult::passed);
        String detail = String.join("; ", controls) + ". Seen in "
                + (ordered.size() == 1 ? "1 test" + (allPass ? ", which passes." : ".")
                        : ordered.size() + " tests" + (allPass ? ", which pass." : "."));
        return new Problem("finding", title, detail, view == null ? List.of() : List.of(view), view == null, ordered,
                null, null);
    }

    // ----------------------------------------------------------------------------------------------------- the views

    /**
     * Which view a scenario is on at each of its steps: the view class it opened ({@code open Profile}, from
     * {@code page.open(ProfileView.class)}), or else the path of its last {@code path} View Change, named after
     * the view any scenario of the run opened at that path.
     */
    public record Views(Map<String, String> names) {

        public static Views of(List<ScenarioResult> scenarios) {
            Map<String, String> names = new HashMap<>();
            for (ScenarioResult s : scenarios) {
                for (Map<String, Object> entry : flat(s.steps())) {
                    String name = openedView(entry);
                    String path = pathTo(entry);
                    if (name != null && path != null) {
                        names.putIfAbsent(path, name);
                    }
                }
            }
            return new Views(names);
        }

        /** The view the step with this index ran on: the view after the step before it; null when not known. */
        public String before(ScenarioResult s, String index) {
            String current = null;
            for (Map<String, Object> entry : flat(s.steps())) {
                if (index != null && index.equals(entry.get("index"))) {
                    return current;
                }
                current = after(entry, current);
            }
            return current;
        }

        /** The view the step with this index left the scenario on: where a measurement after it was taken. */
        public String afterStep(ScenarioResult s, String index) {
            String before = before(s, index);
            return index == null ? before : s.entry(index).map(e -> after(e, before)).orElse(before);
        }

        String after(Map<String, Object> entry, String current) {
            String name = openedView(entry);
            if (name != null) {
                return name;
            }
            String path = pathTo(entry);
            return path == null ? current : names.getOrDefault(path, path);
        }

        /** {@code open Profile} as {@code page.open(ProfileView.class)} words it; not {@code open “profile”}. */
        private static String openedView(Map<String, Object> entry) {
            String text = ScenarioResult.string(entry, "text");
            if (!"open".equals(entry.get("verb")) || text == null || !text.startsWith("open ")
                    || text.startsWith("open “") || text.startsWith("open a ")) {
                return null;
            }
            String name = text.substring(5);
            int with = name.indexOf(" with ");
            return with < 0 ? name : name.substring(0, with);
        }

        private static String pathTo(Map<String, Object> entry) {
            String to = null;
            for (Map<String, Object> change : ScenarioResult.entries(entry.get("viewChanges"))) {
                if ("path".equals(change.get("kind"))) {
                    for (Map<String, Object> state : ScenarioResult.entries(change.get("states"))) {
                        if ("path".equals(state.get("state")) && state.get("to") instanceof String t) {
                            to = t;
                        }
                    }
                }
            }
            return to;
        }
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** Every entry in order, groups opened, a group before its steps. */
    static List<Map<String, Object>> flat(List<Map<String, Object>> entries) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> e : entries) {
            out.add(e);
            out.addAll(flat(ScenarioResult.entries(e.get("steps"))));
        }
        return out;
    }

    static Map<String, Object> step(ScenarioResult s, String index) {
        if (index == null) {
            return null;
        }
        return s.entry(index).map(e -> {
            Map<String, Object> step = new LinkedHashMap<>();
            step.put("index", index);
            if (e.get("number") != null) {
                step.put("number", e.get("number"));
            }
            step.put("text", ScenarioResult.string(e, "text"));
            return step;
        }).orElse(null);
    }

    private static String stepText(ScenarioResult s, String index) {
        Map<String, Object> step = step(s, index);
        return step == null ? null : ScenarioResult.string(step, "text");
    }

    private static List<String> distinct(java.util.stream.Stream<String> views) {
        return views.filter(v -> v != null).distinct().toList();
    }

    static String firstLine(String text) {
        if (text == null) {
            return "";
        }
        String line = text.strip().lines().findFirst().orElse("");
        return line.length() > 160 ? line.substring(0, 157) + "…" : line;
    }

    private static String lowerFirst(String s) {
        return s.isEmpty() ? s : Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }
}
