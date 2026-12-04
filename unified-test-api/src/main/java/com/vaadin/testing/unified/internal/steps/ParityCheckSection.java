package com.vaadin.testing.unified.internal.steps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A Parity Check (ADR 0035): the migrated application's run compared with the Vaadin 8 run, the reference, counting
 * only the scenarios marked {@code @ParityCheck} ({@code parityCheck} in their {@code user-steps.json}). It opens
 * with a verdict line; the failures come by side, on the migrated app only (regressions), on both, then on Vaadin 8
 * only; then the scenarios that pass on both and take different User Steps. A failure on the migrated app only gets
 * a Migration Constraint {@link Hint} when how it failed says which.
 *
 * @param migrated the migrated application's Testing Tool as shown, {@code Playwright}
 * @param comparison the comparison it is made from, as the run made it (for whether both runs are of the same code)
 * @param scenarios the {@code @ParityCheck} scenarios that ran on both: {@code here} the migrated application's,
 *        {@code there} Vaadin 8's, in the migrated run's order
 */
public record ParityCheckSection(String migrated, RunComparison comparison, List<RunComparison.Difference> scenarios) {

    /** The reference's name in the section. */
    public static final String VAADIN_8 = "Vaadin 8";

    /** What a failure on Vaadin 8 says when the Vaadin 8 Testing Tool lacks what the test asked for (ADR 0031). */
    static final String NOT_SUPPORTED = "is not supported on Vaadin 8";

    /**
     * The Parity Check a comparison is, or empty when neither side is a Vaadin 8 run or both are.
     *
     * @param thisTool the Testing Tool of the run that made the comparison, as stored or shown
     */
    public static Optional<ParityCheckSection> of(String thisTool, RunComparison comparison) {
        if (!comparison.parityCheck(thisTool)) {
            return Optional.empty();
        }
        boolean flipped = RunComparison.isVaadin8(thisTool);
        List<RunComparison.Difference> marked = new ArrayList<>();
        for (RunComparison.Difference d : comparison.matched()) {
            if (!d.here().parityCheck() && !d.there().parityCheck()) {
                continue;
            }
            marked.add(flipped ? new RunComparison.Difference(d.there(), d.here(), d.parting()
                    .map(p -> new RunComparison.Parting(p.position(), p.there(), p.here()))) : d);
        }
        // the reference is named as such in the section's lines, "the Vaadin 8 run"
        RunComparison named = flipped ? comparison : new RunComparison(VAADIN_8, comparison.both(),
                comparison.differences(), comparison.onlyHere(), comparison.onlyThere(), comparison.otherRevisions(),
                comparison.matched());
        return Optional.of(new ParityCheckSection(flipped ? comparison.otherTool() : thisTool, named,
                List.copyOf(marked)));
    }

    /** {@code Parity Check: Playwright (migrated app) compared with Vaadin 8}. */
    public String title() {
        return "Parity Check: " + migrated + " (migrated app) compared with " + VAADIN_8;
    }

    public long passBoth() {
        return scenarios.stream().filter(d -> d.here().passed() && d.there().passed()).count();
    }

    /**
     * {@code Parity: 41 of 44 scenarios pass on both apps; 2 fail on the migrated app only; 1 fails on Vaadin 8
     * only}.
     */
    public String verdict() {
        long n = passBoth();
        int m = scenarios.size();
        int a = failedMigratedOnly().size();
        int b = failedVaadin8Only().size();
        return "Parity: " + n + " of " + m + (m == 1 ? " scenario " : " scenarios ") + (n == 1 ? "passes" : "pass")
                + " on both apps; " + a + (a == 1 ? " fails" : " fail") + " on the migrated app only; " + b
                + (b == 1 ? " fails" : " fail") + " on " + VAADIN_8 + " only";
    }

    /** Failed on the migrated app and passed on Vaadin 8: regressions, what the Parity Check exists to find. */
    public List<RunComparison.Difference> failedMigratedOnly() {
        return scenarios.stream().filter(d -> d.here().failed() && !d.there().failed()).toList();
    }

    /** Failed on both: the test or the scenario is wrong. */
    public List<RunComparison.Difference> failedBoth() {
        return scenarios.stream().filter(d -> d.here().failed() && d.there().failed()).toList();
    }

    /** Failed on Vaadin 8 only: the old application, or what the Vaadin 8 Testing Tool doesn't support. */
    public List<RunComparison.Difference> failedVaadin8Only() {
        return scenarios.stream().filter(d -> !d.here().failed() && d.there().failed()).toList();
    }

    /** Passed on both, with different User Steps. */
    public List<RunComparison.Difference> differentSteps() {
        return scenarios.stream().filter(d -> d.here().passed() && d.there().passed() && d.parting().isPresent())
                .toList();
    }

    /**
     * How the scenario ended on each side: {@code failed on Playwright, passed on Vaadin 8}, {@code failed on
     * both}, or {@code passed on both, different User Steps}; a failure the Vaadin 8 Testing Tool doesn't support is
     * labelled {@code not supported on Vaadin 8}.
     */
    public String sides(RunComparison.Difference d) {
        String line = d.here().status().equals(d.there().status())
                ? d.here().status() + " on both" + (d.here().failed() ? "" : ", different User Steps")
                : d.here().status() + " on " + migrated + ", " + d.there().status() + " on " + VAADIN_8;
        return line + (notSupportedOnVaadin8(d.there()) ? " · not supported on " + VAADIN_8 : "");
    }

    /** Whether a scenario failed because the Vaadin 8 Testing Tool doesn't support what it asked for (ADR 0031). */
    public static boolean notSupportedOnVaadin8(ScenarioResult s) {
        String message = s.failure() == null ? null : ScenarioResult.string(s.failure(), "message");
        return s.failed() && message != null && message.contains(NOT_SUPPORTED);
    }

    // ---------------------------------------------------------------- hints

    /** The Migration Constraints a hint can name. */
    public enum Constraint {
        /** The migrated application keeps the visible texts. */
        VISIBLE_TEXTS,
        /** It keeps the ids. */
        IDS,
        /** It keeps the paths, up to the path conversion (ADR 0032). */
        PATHS,
        /** A Label becomes a Span or Div that keeps the class {@code v-label}. */
        LABELS,
        /** A type changes only along the type table (ADR 0031). */
        TYPES,
        /**
         * A control Vaadin 8 renders no name for, which the Vaadin 8 Testing Tool names by a stand-in, gets an
         * {@code aria-label} with that name (ADR 0034).
         */
        ARIA_LABEL
    }

    /**
     * A Migration Constraint the failure on the migrated app points at: a hint, not a verdict.
     *
     * @param constraint which
     * @param detail for {@link Constraint#VISIBLE_TEXTS} the failure's "Did you mean", for {@link Constraint#TYPES}
     *        the Near Miss of the other type, for {@link Constraint#ARIA_LABEL} where the Vaadin 8 run's stand-in name
     *        came from ({@code alt}, {@code tooltip}, {@code nameMap}); else null
     */
    public record Hint(Constraint constraint, String detail) {

        /** The hint in words, code shown by {@code code}. */
        public String text(UnaryOperator<String> code) {
            return switch (constraint) {
                case VISIBLE_TEXTS -> "keep the " + VAADIN_8 + " app's visible texts (Migration Constraint)."
                        + (detail == null ? "" : " Did you mean " + code.apply(detail) + "?");
                case IDS -> "keep the ids the " + VAADIN_8 + " app sets (Migration Constraint).";
                case PATHS -> "keep the " + VAADIN_8 + " app's paths, up to the path conversion (Migration Constraint).";
                case LABELS -> "a " + VAADIN_8 + " " + code.apply("Label") + " becomes a " + code.apply("Span")
                        + " or " + code.apply("Div") + " that keeps the class " + code.apply("v-label")
                        + " (Migration Constraint).";
                case TYPES -> "change a component's type only along the type table (Migration Constraint): found as "
                        + code.apply(detail) + ".";
                case ARIA_LABEL -> "give the control an " + code.apply("aria-label") + " with " + switch (detail) {
                    case "alt" -> "the old image's alt text";
                    case "tooltip" -> "the old tooltip's text";
                    default -> "the name the Name Map gave it on " + VAADIN_8;
                } + " (Migration Constraint, ADR 0034).";
            };
        }
    }

    /** {@code exactly one } or {@code a 2nd }: how a lookup's expectation starts. */
    private static final Pattern EXPECTED_START = Pattern.compile("^(exactly one|a \\d+(st|nd|rd|th)) ");
    /** How a lookup names its main filter ({@code LookupFailures}): label and text, which the page shows. */
    private static final Pattern VISIBLE_NAME = Pattern.compile(
            " (labelled|with text|with a label containing|with text containing) “([^”]*)”");
    /** Its accessible name. */
    private static final Pattern ACCESSIBLE_NAME = Pattern.compile(
            " (named|with an accessible name containing) “([^”]*)”");
    /** The id filter among the others, {@code (id “save”)}; not {@code test id}. */
    private static final Pattern ID = Pattern.compile("[(,] ?id “");
    private static final String LABEL_CLASS = "class name “v-label”";
    /** A Near Miss: {@code integer field “Age”}, maybe {@code (hidden)}. */
    private static final Pattern NEAR_MISS = Pattern.compile("^([^“]+) “([^”]*)”( \\(hidden\\))?$");

    /**
     * The Migration Constraint a failure on the migrated app points at, from what its {@code user-steps.json}
     * records: the failure's expectation and Near Misses, or the failed User Step. Empty when it matches none.
     * <ul>
     * <li>{@code hasPath}: the paths;</li>
     * <li>a lookup that found none, with a Near Miss of another type with exactly the wanted name: the type table;
     * </li>
     * <li>a lookup whose wanted name is there on a component of the same type, ruled out by another filter:
     * {@code withClassName("v-label")}, Labels keep {@code v-label}; {@code withId}, the ids;</li>
     * <li>an accessible-name lookup whose step the Vaadin 8 run matched through a stand-in name: an
     * {@code aria-label} with that name. The Vaadin 8 step is the one with the failed step's index and text, and
     * its Step Target records where the name came from ({@code nameFrom});</li>
     * <li>a label or text lookup with Near Misses: the visible texts, with the failure's "Did you mean";</li>
     * <li>a lookup without a name: {@code withClassName("v-label")}, Labels; {@code withId}, the ids.</li>
     * </ul>
     * A lookup by accessible name gets no visible-texts hint: a name the page shows reads as a label or text.
     *
     * @param s the migrated application's scenario
     * @param vaadin8 the same scenario's Vaadin 8 run, or null
     */
    public static Optional<Hint> hint(ScenarioResult s, ScenarioResult vaadin8) {
        Map<String, Object> failure = s.failure();
        if (!s.failed() || failure == null) {
            return Optional.empty();
        }
        String expected = ScenarioResult.string(failure, "expected");
        String stepIndex = ScenarioResult.string(failure, "stepIndex");
        String step = Optional.ofNullable(stepIndex).flatMap(s::entry)
                .map(e -> ScenarioResult.string(e, "text")).orElse(null);
        if (expected != null && expected.startsWith("the page to have path")
                || step != null && step.startsWith("see path ")) {
            return Optional.of(new Hint(Constraint.PATHS, null));
        }
        Matcher start = expected == null ? null : EXPECTED_START.matcher(expected);
        if (start == null || !start.find() || !"none".equals(ScenarioResult.string(failure, "found"))) {
            return Optional.empty();
        }
        String lookup = ownLookup(expected.substring(start.end()));
        boolean labelClass = lookup.contains(LABEL_CLASS);
        boolean id = ID.matcher(lookup).find();
        Matcher visible = VISIBLE_NAME.matcher(lookup);
        Matcher accessible = ACCESSIBLE_NAME.matcher(lookup);
        Matcher name = visible.find() ? visible : accessible.find() ? accessible : null;
        if (name != null) {
            String kind = lookup.substring(0, name.start());
            String wanted = name.group(2);
            boolean sameType = false;
            String otherType = null;
            for (String miss : nearMisses(failure)) {
                Matcher m = NEAR_MISS.matcher(miss);
                if (m.matches() && m.group(2).equals(wanted)) {
                    if (m.group(1).equals(kind)) {
                        sameType = true;
                    } else if (otherType == null) {
                        otherType = m.group(1) + " “" + m.group(2) + "”";
                    }
                }
            }
            if (otherType != null && !sameType) {
                return Optional.of(new Hint(Constraint.TYPES, otherType));
            }
            if (sameType) {
                // the name is there: another filter ruled the component out
                return labelClass ? Optional.of(new Hint(Constraint.LABELS, null))
                        : id ? Optional.of(new Hint(Constraint.IDS, null)) : Optional.empty();
            }
            String nameFrom = name == accessible ? nameFrom(vaadin8, stepIndex, step) : null;
            if (nameFrom != null) {
                return Optional.of(new Hint(Constraint.ARIA_LABEL, nameFrom));
            }
            if (name == visible && !nearMisses(failure).isEmpty()) {
                return Optional.of(new Hint(Constraint.VISIBLE_TEXTS, ScenarioResult.string(failure, "suggestion")));
            }
        }
        if (labelClass) {
            return Optional.of(new Hint(Constraint.LABELS, null));
        }
        return id ? Optional.of(new Hint(Constraint.IDS, null)) : Optional.empty();
    }

    /**
     * Where the Vaadin 8 run's stand-in name came from at the failed step: its step with the same index and text
     * records it ({@code nameFrom}); null when it has no such step, or matched a name Vaadin 8 renders.
     */
    private static String nameFrom(ScenarioResult vaadin8, String stepIndex, String text) {
        if (vaadin8 == null || stepIndex == null || text == null) {
            return null;
        }
        return vaadin8.entry(stepIndex).filter(e -> text.equals(ScenarioResult.string(e, "text")))
                .map(e -> ScenarioResult.string(e, "nameFrom")).orElse(null);
    }

    /** The lookup without its scope: up to the first {@code  in } outside quotes. */
    static String ownLookup(String target) {
        boolean quoted = false;
        for (int i = 0; i < target.length(); i++) {
            char c = target.charAt(i);
            if (c == '“') {
                quoted = true;
            } else if (c == '”') {
                quoted = false;
            } else if (!quoted && target.startsWith(" in ", i)) {
                return target.substring(0, i);
            }
        }
        return target;
    }

    private static List<String> nearMisses(Map<String, Object> failure) {
        return failure.get("nearMisses") instanceof List<?> list
                ? list.stream().filter(String.class::isInstance).map(String.class::cast).toList() : List.of();
    }
}
