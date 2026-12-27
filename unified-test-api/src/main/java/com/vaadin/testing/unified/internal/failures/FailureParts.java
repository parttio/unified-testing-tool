package com.vaadin.testing.unified.internal.failures;

import java.time.Duration;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.UnaryOperator;

/**
 * The parts of a {@link com.vaadin.testing.unified.UnifiedAssertionError}, filled in two stages: what the failing
 * call knows when it throws (expected, found, Near Misses, suggestion, waited, tool), then what only the test's
 * recording knows (the failed User Step, the step chain, the code path, the scenario, the evidence directory),
 * added by the User Step recorder and the test lifecycle before the Test Runner reports the failure. The message is
 * rendered from these parts every time it is read ({@link FailureMessage}), so it always holds the latest ones.
 */
public final class FailureParts {

    private volatile String scenario;
    private volatile boolean scenarioAuthored;
    private volatile Integer stepNumber;
    private volatile IntSupplier totalSteps;
    private volatile String stepText;
    private volatile List<String> stepChain = List.of();
    private volatile String expected;
    private volatile String found;
    private volatile List<String> nearMisses = List.of();
    private volatile String suggestion;
    private volatile String cause;
    private volatile String lookup;
    private volatile List<String> waitingJavaScript = List.of();
    private volatile Duration waited;
    private volatile String waitedSetting;
    private volatile String tool;
    private volatile List<String> codePath = List.of();
    private volatile String evidenceDir;
    private volatile List<String> evidenceFiles = List.of();
    private volatile String replay;
    private volatile ChangedBy changedBy;
    private volatile com.vaadin.testing.unified.internal.steps.ViewDiff.View viewWhileShown;
    private volatile UnaryOperator<String> mask = UnaryOperator.identity();

    /** {@code Expected …} and {@code Found …}: what was wanted, and what there was instead (null to leave out). */
    public static FailureParts of(String expected, String found) {
        FailureParts parts = new FailureParts();
        parts.expected = expected;
        parts.found = found;
        return parts;
    }

    // ---------------------------------------------------------------- known when thrown

    public FailureParts nearMisses(List<String> newNearMisses) {
        this.nearMisses = List.copyOf(newNearMisses);
        return this;
    }

    public FailureParts suggestion(String newSuggestion) {
        this.suggestion = newSuggestion;
        return this;
    }

    /**
     * The failed lookup or call as the test wrote it, in the form of the suggestion:
     * {@code find(UnifiedTextField.class).withLabel("E-mail")}. With the suggestion, it says what to change.
     */
    public FailureParts lookup(String failedLookup) {
        this.lookup = failedLookup;
        return this;
    }

    public FailureParts found(String newFound) {
        this.found = newFound;
        return this;
    }

    /**
     * The error the last attempt threw, as {@code UnsupportedOperationException: Browserless has no CSS}: its
     * simple class name and the first line of its message. None when the last attempt returned (#611).
     */
    public FailureParts cause(Throwable error) {
        this.cause = error == null ? null : oneLine(error);
        return this;
    }

    /**
     * {@code UnsupportedOperationException: Browserless has no CSS}: the simple class name, the message's first line.
     * A wait that didn't wait, inside one that did, is its message alone, already a failure's own words: {@code
     * Expected exactly one notification, found none}, for a notification that closed while a check waited (#1072).
     */
    public static String oneLine(Throwable error) {
        String message = error.getMessage() == null ? "" : error.getMessage().strip().lines().findFirst().orElse("");
        if (error instanceof com.vaadin.testing.unified.internal.TestRun.NotYetException && !message.isEmpty()) {
            return message;
        }
        return error.getClass().getSimpleName() + (message.isEmpty() ? "" : ": " + message);
    }

    /** How long the call waited, and where that timeout came from ({@code vaadin.testing.timeout}). */
    public FailureParts waited(Duration duration, String setting) {
        this.waited = duration;
        this.waitedSetting = setting;
        return this;
    }

    /** The JavaScript calls whose answer the application still waits for and the Testing Tool doesn't give (#1226). */
    public FailureParts waitingJavaScript(List<String> scripts) {
        this.waitingJavaScript = List.copyOf(scripts);
        return this;
    }

    /** {@code playwright (chromium)}. */
    public FailureParts tool(String newTool) {
        this.tool = newTool;
        return this;
    }

    // ---------------------------------------------------------------- added by the recording

    /** The failed User Step: its number, the number of User Steps the test recorded (read when shown), its text. */
    public void failedStep(int number, IntSupplier total, String text) {
        this.stepNumber = number;
        this.totalSteps = total;
        this.stepText = text;
    }

    /** The {@code page.step(..)} names the failure passed through, outermost first. */
    public void stepChain(List<String> names) {
        this.stepChain = List.copyOf(names);
    }

    /** Where it happened, outermost first: {@code EditPersonTest.java:13 (editsAPersonInTheDialog)}. */
    public void codePath(List<String> sites) {
        this.codePath = List.copyOf(sites);
    }

    public void scenario(String newScenario) {
        scenario(newScenario, false);
    }

    /**
     * The scenario; one its test's author wrote ({@code @DisplayName}, the method's name) is shown unmasked, as it
     * comes from the source, a parameterized or repeated invocation's name masked (ADR 0014).
     */
    public void scenario(String newScenario, boolean authored) {
        this.scenario = newScenario;
        this.scenarioAuthored = authored;
    }

    public void evidenceDir(String newEvidenceDir) {
        this.evidenceDir = newEvidenceDir;
    }

    /** The failure evidence written into the evidence directory: {@code failure.png}, {@code failure.view.txt}. */
    public void evidenceFiles(List<String> names) {
        this.evidenceFiles = List.copyOf(names);
    }

    /** The Replay line: the build command that runs the scenario again and holds it before the failed step. */
    public void replay(String line) {
        this.replay = line;
    }

    /**
     * {@code Changed by}: the View Diff of the last action that passed before the failure, from the view before it
     * to the view the failure takes for {@code failure.view.txt} (ADR 0027, #832).
     *
     * @param stepNumber its number among the test's User Steps, from 1
     * @param stepIndex its index in the User Steps tree, {@code 2.1}
     * @param step the action in words, {@code click button “Save”}
     * @param viewDiff what it changed; empty when it changed nothing
     */
    public record ChangedBy(int stepNumber, String stepIndex, String step,
            com.vaadin.testing.unified.internal.steps.ViewDiff viewDiff) {

        /**
         * Whether its only change is the one it states itself, such as the value {@code fill} typed (#888): no View
         * Change, yet not {@code nothing}.
         */
        public boolean onlyStated() {
            return viewDiff.onlyStated();
        }
    }

    /** {@code Changed by}; null for none: no action before the failure, or View Diffs off. */
    public void changedBy(ChangedBy newChangedBy) {
        this.changedBy = newChangedBy;
    }

    /**
     * The page while a check's target was there, taken as it waited, when the target was gone by the failure: what
     * {@code Changed by} compares with instead of the failure's own view, so a notification that closed while the
     * check waited is still listed under the action that opened it (#1072). Null otherwise.
     */
    public void viewWhileShown(com.vaadin.testing.unified.internal.steps.ViewDiff.View view) {
        this.viewWhileShown = view;
    }

    public com.vaadin.testing.unified.internal.steps.ViewDiff.View viewWhileShown() { return viewWhileShown; }

    /** Hides secret values ({@code page.secret(..)}, password fields) wherever the parts are shown. */
    public void mask(UnaryOperator<String> newMask) {
        this.mask = newMask == null ? UnaryOperator.identity() : newMask;
    }

    // ---------------------------------------------------------------- reading, masked

    public String scenario() { return scenarioAuthored ? scenario : masked(scenario); }
    public Integer stepNumber() { return stepNumber; }
    /** The User Steps the test recorded so far; after the test, all of them. Null when no step failed. */
    public Integer totalSteps() {
        IntSupplier total = totalSteps;
        return total == null ? null : total.getAsInt();
    }
    public String stepText() { return masked(stepText); }
    public List<String> stepChain() { return stepChain.stream().map(this::masked).toList(); }
    public String expected() { return masked(expected); }
    public String found() { return masked(found); }
    public List<String> nearMisses() { return nearMisses.stream().map(this::masked).toList(); }
    public String suggestion() { return masked(suggestion); }
    /** The error the last attempt threw, in one line; else null. */
    public String cause() { return masked(cause); }
    /** The failed lookup as code, when there is a suggestion to compare it with; else null. */
    public String lookup() { return masked(lookup); }
    /**
     * The JavaScript calls whose answer the application still waits for, each once. Masked before the message
     * shortens them: a secret value cut in two would no longer be found.
     */
    public List<String> waitingJavaScript() { return waitingJavaScript.stream().map(this::masked).distinct().toList(); }
    public Duration waited() { return waited; }
    public String waitedSetting() { return waitedSetting; }
    public String tool() { return tool; }
    public List<String> codePath() { return codePath; }
    public String evidenceDir() { return evidenceDir; }
    public List<String> evidenceFiles() { return evidenceFiles; }
    /** {@code Changed by}, once the test has ended with a view of the failure; else null. Not masked. */
    public ChangedBy changedBy() { return changedBy; }
    /** {@code Changed by}'s action in words, masked; null without one. */
    public String changedByStep() { return changedBy == null ? null : masked(changedBy.step()); }
    /** {@code Changed by}'s View Change lines, all of them, masked; empty without one. */
    public List<String> changedByLines() {
        ChangedBy c = changedBy;
        return c == null ? List.of() : java.util.stream.Stream.concat(c.viewDiff().changes().stream()
                .map(v -> masked(v.text())), c.viewDiff().notRead().stream().map(this::masked)).toList();
    }
    /** The Replay line, once the test has ended; else null. */
    public String replay() { return replay; }

    /** Whether the recording already added the failed User Step. */
    public boolean hasFailedStep() {
        return stepNumber != null;
    }

    private String masked(String text) {
        return text == null ? null : mask.apply(text);
    }
}
