package com.vaadin.testing.unified.internal.steps;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * What a Replay says about itself (ADR 0026): the header its {@code report.html} opens with and the build prints at
 * its end, and the {@code replay} object of its {@code summary.json}. The verdict compares the Replay's result with
 * the run it replays, and depends on where the Replay ran: only a pass on the same machine, Testing Tool and
 * browser is {@code flaky}.
 *
 * @param of the scenario replayed, {@code EditPersonTest#renamesAPerson[2]}
 * @param scenario the scenario as the header names it, {@code EditPersonTest › renames a person}
 * @param heldBefore the index of the User Step or Backend Step the Replay was set to hold before
 * @param held where it held, as the header says it: {@code User Step 3 of 5}
 * @param tool the Testing Tool the Replay ran on, lower case
 * @param browser the browser it ran in; null without one
 * @param window how it was shown: {@code visible}, {@code headless}, or null to say nothing
 * @param origin the run it replays
 * @param verdict one of {@link #VERDICTS}; null when there is none to give (see {@code verdictLine})
 * @param verdictLine the verdict as the header says it, after {@code Verdict: }
 * @param changes the steps the Replay edited, retried or bypassed (#908)
 * @param takenOverAt the index of the entry a person took the Replay over before (#937); null when no one did
 * @param driver who drove the Replay last, {@code person} or {@code agent} (#905); null when not known
 */
public record ReplayReport(String of, String scenario, String heldBefore, String held, String tool, String browser,
        String window, Origin origin, String verdict, String verdictLine, Changes changes, String takenOverAt,
        String driver) {

    /** Every verdict a Replay may give. */
    public static final List<String> VERDICTS = List.of("flaky", "passes-locally", "fails-at-same-step",
            "fails-at-other-step", "passed-elsewhere", "passed", "passed-with-changes", "taken-over");

    /**
     * The steps a Replay changed (ADR 0026, #908), by index, in the order the test ran them: {@code edited}, code ran
     * in a step's place; {@code retried}, a step ran again after it failed while held; {@code bypassed}, the Replay
     * moved past a step that failed while held. A Replay that passed with any of them didn't pass as the test is.
     */
    public record Changes(List<String> edited, List<String> retried, List<String> bypassed,
            List<String> handActions) {

        public Changes(List<String> edited, List<String> retried, List<String> bypassed) {
            this(edited, retried, bypassed, List.of());
        }

        /** The marks of the Replay's own {@code user-steps.json}, and the steps used by hand before (#905). */
        static Changes of(ScenarioResult replay) {
            Map<String, List<String>> marks = marks(replay);
            return new Changes(having(marks, "edited"), having(marks, "retried"), having(marks, "bypassed"),
                    handActionsBefore(replay));
        }

        /** {@code replayEvidence.handActionsBefore} of a Replay's {@code user-steps.json}: empty when none. */
        static List<String> handActionsBefore(ScenarioResult replay) {
            Map<String, Object> evidence = replay.replayEvidence();
            return evidence == null ? List.of() : ScenarioResult.strings(evidence.get("handActionsBefore"));
        }

        /** Each marked step's marks, by index, in the order of the steps: {@code 3 → [edited, retried]}. */
        private static Map<String, List<String>> marks(ScenarioResult replay) {
            Map<String, List<String>> marks = new java.util.LinkedHashMap<>();
            collect(replay.steps(), marks);
            return marks;
        }

        private static void collect(List<Map<String, Object>> entries, Map<String, List<String>> marks) {
            for (Map<String, Object> entry : entries) {
                String index = ScenarioResult.string(entry, "index");
                if (index != null) {
                    List<String> what = new ArrayList<>();
                    if (entry.get("edited") instanceof String) {
                        what.add("edited");
                    }
                    if (Boolean.TRUE.equals(entry.get("retried"))) {
                        what.add("retried");
                    }
                    if (Boolean.TRUE.equals(entry.get("bypassed"))) {
                        what.add("bypassed");
                    }
                    if (!what.isEmpty()) {
                        marks.put(index, what);
                    }
                }
                collect(ScenarioResult.entries(entry.get("steps")), marks);
            }
        }

        private static List<String> having(Map<String, List<String>> marks, String mark) {
            return marks.entrySet().stream().filter(e -> e.getValue().contains(mark)).map(Map.Entry::getKey).toList();
        }

        /** Whether the Replay changed nothing. */
        public boolean none() {
            return edited.isEmpty() && retried.isEmpty() && bypassed.isEmpty() && handActions.isEmpty();
        }

        /** {@code User Step 3 edited and retried, User Step 4 bypassed}, in the order of the steps. */
        static String words(ScenarioResult replay) {
            List<String> parts = new ArrayList<>();
            marks(replay).forEach((index, what) -> {
                String kind = replay.entry(index).map(e -> "backend".equals(e.get("type"))).orElse(false)
                        ? "Backend Step " : "User Step ";
                parts.add(kind + index + " " + String.join(" and ", what));
            });
            for (String index : handActionsBefore(replay)) {
                parts.add("the page used by hand before step " + index);
            }
            return String.join(", ", parts);
        }
    }

    /**
     * Where the Replay held before an entry, as it said so when it held there.
     *
     * @param index the entry's index, {@code "3"}
     * @param backend whether it is a Backend Step
     * @param text the entry in words; empty when not known
     */
    public record Held(String index, boolean backend, String text) {
    }

    /**
     * The run a Replay replays: its local evidence, or what a Replay line from CI says about it.
     *
     * @param report the original run's {@code summary.json}, relative to the Replay's directory; null when it isn't
     *        on this machine
     * @param reportPage the original run's {@code report.html}, or its scenario's evidence directory, relative to
     *        the Replay's directory; null when neither is on this machine
     * @param commit the commit it ran on; null when not known
     * @param ci whether it ran in CI
     * @param tool its Testing Tool, lower case; null when not known
     * @param browser its browser; null without one
     * @param status {@code passed}, {@code failed} or {@code aborted}; null when not known
     * @param failedAt the index of the User Step it failed at; null when it passed or failed outside a step
     * @param startedAt when it started; null when not known
     */
    public record Origin(String report, String reportPage, String commit, boolean ci, String tool, String browser,
            String status, String failedAt, Instant startedAt) {

        /** Nothing is known about the run being replayed. */
        public static Origin unknown() {
            return new Origin(null, null, null, false, null, null, null, null, null);
        }

        /**
         * The run as its scenario's {@code user-steps.json} on this machine tells it.
         *
         * @param userSteps the original scenario's {@code user-steps.json}
         * @param report its run's {@code summary.json}, relative to the Replay's directory; null when there is none
         * @param reportPage its run's {@code report.html}, else its scenario's evidence directory, relative to the
         *        Replay's directory
         */
        public static Origin ofEvidence(String userSteps, String report, String reportPage) {
            ScenarioResult run = ScenarioResult.parse(userSteps, "");
            Object commit = JsonReader.parse(userSteps) instanceof Map<?, ?> root ? root.get("commit") : null;
            String failedAt = run.failure() == null ? null : ScenarioResult.string(run.failure(), "stepIndex");
            return new Origin(report, reportPage, commit instanceof String c ? shortCommit(c) : null, false,
                    run.tool(), run.browser(), run.status(), run.failed() ? failedAt : null,
                    run.startedAt().isAfter(Instant.EPOCH) ? run.startedAt() : null);
        }

        /**
         * The run as a Replay line from CI tells it: {@code vaadin.testing.replay.commit}, and
         * {@code vaadin.testing.replay.origin}, {@code <tool>[/<browser>],failed[:<index>]} or
         * {@code <tool>[/<browser>],passed}. A line without {@code replay.origin} is taken to be a failure's, at
         * the step it holds before, on the Testing Tool and browser the Replay runs on (its tool is null here).
         */
        public static Origin ofCi(String commit, String origin, String heldBefore) {
            if (origin == null || origin.isBlank()) {
                return new Origin(null, null, commit, true, null, null, "failed", heldBefore, null);
            }
            String[] parts = origin.trim().split(",", 2);
            String[] ranOn = parts[0].split("/", 2);
            String result = parts.length > 1 ? parts[1].trim() : "";
            String status = result.startsWith("passed") ? "passed" : result.startsWith("failed") ? "failed" : null;
            String failedAt = "failed".equals(status) && result.startsWith("failed:") ? result.substring(7) : null;
            return new Origin(null, null, commit, true, ranOn[0].trim().toLowerCase(java.util.Locale.ROOT),
                    ranOn.length > 1 ? ranOn[1].trim() : null, status, failedAt, null);
        }

        private static String shortCommit(String commit) {
            return commit.length() > 7 ? commit.substring(0, 7) : commit;
        }
    }

    /**
     * What a Replay says about itself, once it has run.
     *
     * @param replay the Replay's own {@code user-steps.json}
     * @param origin the run it replays
     * @param heldBefore the index it was set to hold before ({@code vaadin.testing.replay.step})
     * @param window {@code visible}, {@code headless}, or null to say nothing
     * @param held where the Replay held before {@code heldBefore}; null when it never held there
     */
    public static ReplayReport of(ScenarioResult replay, Origin origin, String heldBefore, String window, Held held) {
        String simpleClass = replay.simpleClassName();
        String of = simpleClass + "#" + replay.testMethod()
                + (replay.invocation() == null ? "" : "[" + replay.invocation() + "]");
        if (origin.tool() == null && origin.status() != null) {
            // a line that doesn't say where the run ended ran where the Replay runs, unless a person edited it
            origin = new Origin(origin.report(), origin.reportPage(), origin.commit(), origin.ci(), replay.tool(),
                    replay.browser(), origin.status(), origin.failedAt(), origin.startedAt());
        }
        Changes changes = Changes.of(replay);
        String takenOver = takenOverAt(replay);
        String verdict = takenOver != null ? "taken-over" : verdict(replay, origin, changes);
        return new ReplayReport(of, simpleClass + " › " + replay.displayName(), heldBefore, held(replay, heldBefore, held),
                replay.tool(), replay.browser(), window, origin, verdict, verdictLine(verdict, replay, origin, changes),
                changes, takenOver, replay.replayEvidence() == null ? null
                        : ScenarioResult.string(replay.replayEvidence(), "driver"));
    }

    /**
     * Where a person took the Replay over (#937), from its {@code user-steps.json}'s {@code replayEvidence.takenOver};
     * null when no one did.
     */
    static String takenOverAt(ScenarioResult replay) {
        Map<String, Object> taken = takenOver(replay);
        return taken == null ? null : ScenarioResult.string(taken, "before");
    }

    /** The {@code replayEvidence.takenOver} object of a Replay's {@code user-steps.json}; null when no one took over. */
    static Map<String, Object> takenOver(ScenarioResult replay) {
        Map<String, Object> evidence = replay.replayEvidence();
        @SuppressWarnings("unchecked")
        Map<String, Object> taken = evidence != null && evidence.get("takenOver") instanceof Map<?, ?> t
                ? (Map<String, Object>) t : null;
        return taken;
    }

    /** The header, one line each, as {@code report.html} shows it and the build prints it. */
    public List<String> header() {
        List<String> lines = new ArrayList<>();
        lines.add("Replay of " + scenario + ", " + held);
        lines.add("  on " + ranOn(tool, browser) + (window == null ? "" : ", " + window));
        lines.add("  Original run: " + originLine());
        lines.add("  Verdict: " + verdictLine);
        return lines;
    }

    /** The original run as the header names it: where its report is, and how it ended. */
    String originLine() {
        if (origin.ci()) {
            return "CI at " + (origin.commit() == null ? "an unknown commit" : origin.commit())
                    + " (its report is in the CI run's artifacts)";
        }
        if (origin.reportPage() == null) {
            return "not on this machine (no evidence of it in the evidence directory)";
        }
        List<String> about = new ArrayList<>();
        if (origin.status() != null) {
            about.add("failed".equals(origin.status()) && origin.failedAt() != null
                    ? "failed at User Step " + origin.failedAt() : origin.status());
        }
        if (origin.startedAt() != null) {
            about.add(MINUTE.format(origin.startedAt()));
        }
        return origin.reportPage() + (about.isEmpty() ? "" : " (" + String.join(", ", about) + ")");
    }

    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
            .withZone(ZoneOffset.UTC);

    /**
     * Where the Replay held: {@code held before User Step 3 of 5}, or the step it never reached. A Replay ended
     * where it held ({@code end}, {@code end all}, the idle timeout) never ran that step, so its own
     * {@code user-steps.json} doesn't have it: the Replay says where it held instead ({@code held}), and the step
     * is the last one it reached.
     */
    private static String held(ScenarioResult replay, String heldBefore, Held held) {
        if (heldBefore == null) {
            return "held nowhere";
        }
        long top = replay.steps().stream().filter(e -> e.get("index") != null).count();
        return replay.entry(heldBefore).map(entry -> {
            String kind = "backend".equals(entry.get("type")) ? "Backend Step " : "User Step ";
            return "held before " + kind + heldBefore + (heldBefore.contains(".") ? "" : " of " + top);
        }).orElseGet(() -> {
            if (held == null) {
                return "set to hold before step " + heldBefore + ", which it never reached";
            }
            String index = held.index();
            if (held.text() == null || held.text().isEmpty()) {
                return "held before step " + index;
            }
            String kind = held.backend() ? "Backend Step " : "User Step ";
            return "held before " + kind + index + (index.contains(".") ? "" : " of " + Math.max(top, number(index)));
        });
    }

    private static long number(String index) {
        try {
            return Long.parseLong(index);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String verdict(ScenarioResult replay, Origin origin, Changes changes) {
        if (origin.status() == null || endedEarly(replay)) {
            return null;
        }
        if (replay.passed() && !changes.none()) {
            // its pass says what the test would need, not what the test does (#908)
            return "passed-with-changes";
        }
        if (!"failed".equals(origin.status())) {
            return "passed";
        }
        if (replay.passed()) {
            return !sameToolAndBrowser(replay, origin) ? "passed-elsewhere" : origin.ci() ? "passes-locally" : "flaky";
        }
        return Objects.equals(failedAt(replay), origin.failedAt()) ? "fails-at-same-step" : "fails-at-other-step";
    }

    private static String verdictLine(String verdict, ScenarioResult replay, Origin origin, Changes changes) {
        String here = ranOn(replay.tool(), replay.browser());
        String there = ranOn(origin.tool(), origin.browser());
        if (verdict == null) {
            return "none — " + (endedEarly(replay) ? "the Replay was ended before the test's end"
                    : "nothing is known about the run being replayed");
        }
        return verdict + " — " + switch (verdict) {
            case "taken-over" -> {
                int moments = ScenarioResult.entries(takenOver(replay).get("moments")).size();
                yield "a person took it over before step " + takenOverAt(replay) + " and explored by hand ("
                        + moments + (moments == 1 ? " moment" : " moments") + " of evidence). The test has no pass "
                        + "or fail of its own after it";
            }
            case "flaky" -> "passed on the same machine, tool and browser";
            case "passes-locally" -> "passed locally on " + here + "; CI failed" + at(origin.failedAt())
                    + ". Not called flaky: CI's data, machine or timing may differ";
            case "passed-elsewhere" -> "passed on " + here + "; the run failed on " + there
                    + ". Not called flaky: replay on " + there + " to tell";
            case "fails-at-same-step" -> "fails" + at(failedAt(replay))
                    + (sameToolAndBrowser(replay, origin) ? " again" : " on " + here + " too: not specific to " + there);
            case "fails-at-other-step" -> "fails" + at(failedAt(replay)) + "; the run failed" + at(origin.failedAt());
            case "passed-with-changes" -> "passed only with changes the test doesn't have: " + Changes.words(replay)
                    + ". Not a pass of the test as it is";
            default -> "the replayed scenario had passed; the Replay "
                    + (replay.passed() ? "passed" : replay.failed() ? "fails" + at(failedAt(replay)) : replay.status());
        };
    }

    private static String at(String index) {
        return index == null ? " outside a User Step" : " at User Step " + index;
    }

    /** Ended by the Replay's {@code end} (or its idle timeout), or aborted: the test didn't run to its end. */
    private static boolean endedEarly(ScenarioResult replay) {
        if (replay.aborted()) {
            return true;
        }
        Object type = replay.failure() == null ? null : replay.failure().get("type");
        return type instanceof String t && t.endsWith("Replay$Ended");
    }

    private static String failedAt(ScenarioResult replay) {
        return replay.failure() == null ? null : ScenarioResult.string(replay.failure(), "stepIndex");
    }

    private static boolean sameToolAndBrowser(ScenarioResult replay, Origin origin) {
        return replay.tool() != null && replay.tool().equalsIgnoreCase(origin.tool())
                && Objects.equals(replay.browser(), origin.browser());
    }

    /** {@code selenium (chrome)}, or the Testing Tool alone without a browser. */
    static String ranOn(String tool, String browser) {
        String name = tool == null ? "an unknown Testing Tool" : tool;
        return browser == null ? name : name + " (" + browser + ")";
    }
}
