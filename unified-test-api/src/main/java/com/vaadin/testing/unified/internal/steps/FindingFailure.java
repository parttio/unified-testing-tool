package com.vaadin.testing.unified.internal.steps;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A test that passed, failed when it closes by a Finding whose setting is {@code fail} (ADR 0037): it ends without a
 * check ({@code vaadin.testing.findings.no-check}), it logged an error ({@code vaadin.testing.findings.errors}), or it
 * showed an Unnamed Control ({@code vaadin.testing.findings.unnamed}, ADR 0038).
 * The message names each Finding, its setting and the way out. No User Step threw it.
 */
public final class FindingFailure extends AssertionError {

    static final String NO_CHECK = "vaadin.testing.findings.no-check";
    static final String ERRORS = "vaadin.testing.findings.errors";
    static final String UNNAMED = "vaadin.testing.findings.unnamed";

    private FindingFailure(String message) {
        super(message, null);
    }

    /**
     * The Findings of a test that passed, for the kinds set to {@code fail}; empty when none of them has one.
     *
     * @param noCheck whether {@code vaadin.testing.findings.no-check} is {@code fail}
     * @param errors whether {@code vaadin.testing.findings.errors} is {@code fail}
     * @param unnamed whether {@code vaadin.testing.findings.unnamed} is {@code fail}
     * @param steps the passed test's User Steps
     * @param testClass the passed test's class, which the check for a scenario without a check reads its User Steps
     *        with, as the next three
     * @param testMethod the passed test's method
     * @param displayName the passed test's display name
     * @param tool the Testing Tool it ran on
     * @return the failure naming each Finding, or empty
     */
    public static Optional<FindingFailure> of(boolean noCheck, boolean errors, boolean unnamed, StepRecorder steps,
            String testClass, String testMethod, String displayName, String tool) {
        List<String> found = new ArrayList<>();
        if (noCheck) {
            ScenarioResult scenario = ScenarioResult.parse(
                    new UserStepsReport(testClass, testMethod, displayName, tool, "passed", null, steps).json(), null);
            scenario.unchecked().filter(u -> !scenario.escapeHatch()).ifPresent(unchecked -> found.add(
                    capitalized(RunSummary.uncheckedLine(unchecked, s -> s)) + " (" + NO_CHECK + "=fail)."
                            + " Add a check of what the last steps did, such as assertThat(..).isVisible()."));
        }
        if (errors) {
            List<String> lines = steps.errors().stream().map(StepRecorder.LogLine::text).toList();
            if (!lines.isEmpty()) {
                found.add(lines.size() + (lines.size() == 1 ? " error" : " errors") + " logged: "
                        + String.join("; ", lines) + " (" + ERRORS + "=fail). Fix the error, or name the line in"
                        + " vaadin.testing.user-steps.ignored-errors when the test expects it.");
            }
        }
        if (unnamed) {
            List<String> lines = steps.unnamed();
            if (!lines.isEmpty()) {
                found.add(lines.size() + (lines.size() == 1 ? " Unnamed Control: " : " Unnamed Controls: ")
                        + String.join("; ", lines) + " (" + UNNAMED + "=fail). Give each a label, text or"
                        + " aria-label, which users of a screen reader need too.");
            }
        }
        return found.isEmpty() ? Optional.empty()
                : Optional.of(new FindingFailure("The test passed, but a Finding fails it: " + String.join("\n", found)));
    }

    private static String capitalized(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
