package com.vaadin.testing.unified.internal.failures;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * The message of a {@link com.vaadin.testing.unified.UnifiedAssertionError} (spec chapter 12, "Failures"): the
 * scenario, then fixed labels in a fixed order, lines with nothing to say left out.
 *
 * <pre>
 * Editing a person in the dialog updates the grid
 *   Failed at     User Step 5 of 5: fill text field “Email” with “alan@bletchley.uk”
 *   In step       Edit Alan Turing
 *   Expected      exactly one text field labelled “Email” in dialog “Edit person”
 *   Found         none
 *   Waiting       for the browser's answer to “return window.location.href”. Browserless runs no JavaScript: …
 *   Changed by    click button “Edit” (User Step 4):
 *                   + dialog “Edit person” (4 components)
 *   Nearby        text field “E-mail”, text field “Name”, combo box “Role”
 *   Did you mean  find(UnifiedTextField.class).withLabel("E-mail")
 *   Waited        10 s (vaadin.testing.timeout)
 *   Tool          playwright (chromium)
 *   Code          EditPersonTest.java:13 (editsAPersonInTheDialog) ← EditPersonTest.java:24 (editPerson)
 *   Evidence      target/surefire-reports/unified-evidence/EditPersonTest/editsAPersonInTheDialog/  (failure.png, failure.view.txt)
 *   Replay        mvn test -Dtest='EditPersonTest#editsAPersonInTheDialog' -Dvaadin.testing.replay.step=2.3 …
 * </pre>
 */
public final class FailureMessage {
    private FailureMessage() {}

    static final String INDENT = "  ";
    /** The width of the label column, "Did you mean" and two spaces. */
    static final int LABEL_WIDTH = 14;

    public static String render(FailureParts parts) {
        StringBuilder sb = new StringBuilder(headline(parts));
        if (parts.hasFailedStep()) {
            Integer total = parts.totalSteps();
            line(sb, "Failed at", "User Step " + parts.stepNumber()
                    + (total == null || total < parts.stepNumber() ? "" : " of " + total) + ": " + parts.stepText());
        }
        if (!parts.stepChain().isEmpty()) {
            line(sb, "In step", String.join(" › ", parts.stepChain()));
        }
        line(sb, "Expected", parts.expected());
        line(sb, "Found", parts.found());
        line(sb, "Waiting", waiting(parts.waitingJavaScript()));
        changedBy(sb, parts);
        if (!parts.nearMisses().isEmpty()) {
            line(sb, "Nearby", String.join(", ", parts.nearMisses()));
        }
        line(sb, "Did you mean", parts.suggestion());
        line(sb, "Cause", parts.cause());
        if (parts.waited() != null) {
            line(sb, "Waited", duration(parts.waited())
                    + (parts.waitedSetting() == null ? "" : " (" + parts.waitedSetting() + ")"));
        }
        line(sb, "Tool", parts.tool());
        if (!parts.codePath().isEmpty()) {
            line(sb, "Code", String.join(" ← ", parts.codePath()));
        }
        line(sb, "Evidence", parts.evidenceDir() == null || parts.evidenceFiles().isEmpty() ? parts.evidenceDir()
                : parts.evidenceDir() + "  (" + String.join(", ", parts.evidenceFiles()) + ")");
        line(sb, "Replay", parts.replay());
        com.vaadin.testing.unified.internal.console.ReplayLine.note(parts.replay()).ifPresent(note -> line(sb, "", note));
        return sb.toString();
    }

    /** At most this many waiting calls under {@code Waiting}, and this much of each; the rest are counted. */
    static final int WAITING_CALLS = 3;
    static final int WAITING_LENGTH = 100;

    /** {@code for the browser's answer to “return window.location.href”. …}; null when no call waits (#1226). */
    private static String waiting(List<String> scripts) {
        if (scripts.isEmpty()) {
            return null;
        }
        int more = scripts.size() - WAITING_CALLS;
        return "for the browser's answer to " + scripts.stream().limit(WAITING_CALLS)
                .map(script -> script.strip().replaceAll("\\s+", " "))
                .map(script -> "“" + (script.length() > WAITING_LENGTH ? script.substring(0, WAITING_LENGTH) + "…"
                        : script) + "”")
                .collect(java.util.stream.Collectors.joining(", ")) + (more > 0 ? " and " + more + " more" : "")
                + ". Browserless runs no JavaScript: answer it with a JavaScriptHandler in @BrowserlessTestConfig";
    }

    /** At most this many View Change lines under {@code Changed by}; the rest are counted. */
    static final int CHANGED_BY_LINES = 5;

    /**
     * {@code Changed by    click button “Save” (User Step 3):}, then its View Changes one per line, at most
     * {@value #CHANGED_BY_LINES}; {@code … (User Step 3): nothing} when it changed nothing, {@code … (User Step 3):
     * only what it typed} when it changed only what it states.
     */
    private static void changedBy(StringBuilder sb, FailureParts parts) {
        FailureParts.ChangedBy changedBy = parts.changedBy();
        if (changedBy == null) {
            return;
        }
        List<String> lines = parts.changedByLines();
        List<String> shown = changedBy(parts.changedByStep(), changedBy.stepNumber(), lines, lines.size(),
                changedBy.onlyStated());
        line(sb, "Changed by", shown.get(0));
        String indent = INDENT + " ".repeat(LABEL_WIDTH + 2);
        shown.stream().skip(1).forEach(l -> sb.append('\n').append(indent).append(oneLine(l)));
    }

    /**
     * {@code Changed by} as every place that shows a failure shows it: the header, {@code click button “Save” (User
     * Step 3):}, {@code … (User Step 3): nothing}, or {@code … (User Step 3): only what it typed} after an action
     * whose only change is the one it states itself (#888); then at most {@value #CHANGED_BY_LINES} View Change lines and
     * {@code … 3 more in user-steps.json} for the rest.
     *
     * @param texts the View Changes' lines, in order; may be fewer than {@code total}
     * @param total how many View Changes the action made
     * @param onlyStated whether, without a View Change, the action changed what it states itself (#888)
     */
    public static List<String> changedBy(String step, int stepNumber, List<String> texts, int total,
            boolean onlyStated) {
        List<String> shown = new ArrayList<>();
        shown.add(step + " (User Step " + stepNumber + "):"
                + (total > 0 ? "" : onlyStated ? " " + onlyStated(step) : " nothing"));
        shown.addAll(texts.subList(0, Math.min(CHANGED_BY_LINES, texts.size())));
        if (total > CHANGED_BY_LINES) {
            shown.add("… " + (total - CHANGED_BY_LINES) + " more in user-steps.json");
        }
        return shown;
    }

    /**
     * What an action whose only change is the one it states itself changed, in the words of its verb (#888):
     * {@code fill … with “Ada”} changed {@code only what it typed}, {@code select tab …} {@code only the tab it
     * selected}; {@code only what it states} for a verb without words of its own. From the step's words, which
     * {@code user-steps.json} keeps too.
     */
    static String onlyStated(String step) {
        if (step.startsWith("select tab ")) {
            return "only the tab it selected";
        }
        String verb = step.split(" ", 2)[0];
        String done = switch (verb) {
            case "fill" -> "typed";
            case "clear" -> "cleared";
            case "choose" -> "chose";
            case "select" -> "selected";
            case "check" -> "checked";
            case "uncheck" -> "unchecked";
            case "expand" -> "expanded";
            case "collapse" -> "collapsed";
            case "open" -> "opened";
            case "close" -> "closed";
            default -> "states";
        };
        return "only what it " + done;
    }

    /** The scenario when known; otherwise the summary, so that the first line always says something. */
    static String headline(FailureParts parts) {
        String scenario = parts.scenario();
        return scenario != null && !scenario.isBlank() ? oneLine(scenario) : summary(parts);
    }

    /**
     * The failure in one line, for the User Step lists and the run summary: {@code Expected exactly one text field
     * labelled “Email”, found none}.
     */
    public static String summary(FailureParts parts) {
        String expected = parts.expected();
        String found = parts.found();
        if (expected == null) {
            return found == null ? "Unified UI Test failure" : "Found " + oneLine(found);
        }
        return "Expected " + oneLine(expected) + (found == null ? "" : ", found " + oneLine(found));
    }

    private static void line(StringBuilder sb, String label, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        sb.append('\n').append(INDENT).append(label).append(" ".repeat(Math.max(2, LABEL_WIDTH - label.length())))
                .append(oneLine(value));
    }

    private static String oneLine(String text) {
        return text.replaceAll("\\s*\\R\\s*", " ");
    }

    /** {@code 10 s}, {@code 1.5 s}, {@code 300 ms}. */
    public static String duration(Duration duration) {
        long millis = duration.toMillis();
        if (millis < 1000) {
            return millis + " ms";
        }
        return BigDecimal.valueOf(millis).movePointLeft(3).stripTrailingZeros().toPlainString() + " s";
    }

    /**
     * Values as a failure lists them: {@code “Saving…”, then “Saved Alan Turing”}. More than five: the first, an
     * ellipsis, and the last three.
     */
    public static String sequence(List<String> values) {
        List<String> shown = new ArrayList<>(values);
        if (shown.size() > 5) {
            List<String> cut = new ArrayList<>();
            cut.add(shown.get(0));
            cut.add("…");
            cut.addAll(shown.subList(shown.size() - 3, shown.size()));
            shown = cut;
        }
        return String.join(", then ", shown);
    }
}
