package com.vaadin.testing.unified.internal.steps;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * An action User Step's Assertion Status (ADR 0027, #830): how many of its View Changes some later assertion reads.
 * Reported, never failing a test: failing on one is Fail by a setting's job (#721), by its {@link Finding} kinds.
 *
 * @param status Asserted, Partly asserted, Not asserted or Changed nothing
 * @param asserted how many of its View Changes a later assertion reads
 * @param changes how many View Changes it made; 0 for Changed nothing, and for an action whose only change is the
 *        one it states itself, such as the value {@code fill} typed, which is Asserted
 * @param noAssertion its View Changes that no assertion reads, each marked {@code No assertion}, in the View Diff's
 *        order
 * @param suggestions for each of {@code noAssertion}, the assertion suggested for it (#831), null when there is none
 *        to suggest
 */
public record AssertionStatus(Status status, int asserted, int changes, List<ViewDiff.ViewChange> noAssertion,
        List<String> suggestions) {

    public AssertionStatus {
        noAssertion = List.copyOf(noAssertion);
        suggestions = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(suggestions));
        if (suggestions.size() != noAssertion.size()) {
            throw new IllegalArgumentException("one suggestion, or null, for each View Change with no assertion");
        }
    }

    /** A status with no suggestions yet: they are added when the test method returned. */
    public AssertionStatus(Status status, int asserted, int changes, List<ViewDiff.ViewChange> noAssertion) {
        this(status, asserted, changes, noAssertion, java.util.Collections.nCopies(noAssertion.size(), null));
    }

    /** This status with these suggestions, one for each View Change with no assertion. */
    AssertionStatus withSuggestions(List<String> suggestions) {
        return new AssertionStatus(status, asserted, changes, noAssertion, suggestions);
    }

    /**
     * The assertion suggested for this View Change of the action (#831): {@code assertThat(page.find(
     * UnifiedTextField.class).withLabel("Total")).hasValue("15")}. Null when an assertion reads it, or there is none
     * to suggest.
     */
    public String suggestion(ViewDiff.ViewChange change) {
        for (int i = 0; i < noAssertion.size(); i++) {
            if (noAssertion.get(i) == change) {
                return suggestions.get(i);
            }
        }
        return null;
    }

    /** What an action's Assertion Status is. */
    public enum Status {
        /** Every View Change is read by a later assertion: a quiet {@code ✔}. */
        ASSERTED("Asserted", null),
        /** Some View Changes are read, some are not: amber. */
        PARTLY_ASSERTED("Partly asserted", "partly-asserted"),
        /** None of its View Changes is read: red. */
        NOT_ASSERTED("Not asserted", "not-asserted"),
        /** It made no View Change, so the assertions after it pass without it, as after a click that missed: red. */
        CHANGED_NOTHING("Changed nothing", "changed-nothing");

        private final String words;
        private final String findingKind;

        Status(String words, String findingKind) {
            this.words = words;
            this.findingKind = findingKind;
        }

        /** {@code Partly asserted}. */
        public String words() {
            return words;
        }

        /** Its finding's kind, {@code partly-asserted}; null for Asserted, which is no finding. */
        public String findingKind() {
            return findingKind;
        }

        /** How {@code user-steps.json} names it: {@code asserted}, {@code partly-asserted}, ... */
        public String key() {
            return findingKind == null ? "asserted" : findingKind;
        }

        /** The status {@code user-steps.json} names so; null for another name. */
        public static Status of(String key) {
            for (Status status : values()) {
                if (status.key().equals(key)) {
                    return status;
                }
            }
            return null;
        }
    }

    /** The finding kind of a {@link StepRecorder.Step#misplacedAfter() Misplaced Assertion}. */
    public static final String MISPLACED_ASSERTION = "misplaced-assertion";

    /** Whether no assertion reads this View Change of the action. */
    public boolean noAssertion(ViewDiff.ViewChange change) {
        Set<ViewDiff.ViewChange> unread = Collections.newSetFromMap(new IdentityHashMap<>());
        unread.addAll(noAssertion);
        return unread.contains(change);
    }

    /** {@code Partly asserted (1/3)}, {@code Changed nothing}, {@code Asserted (3/3)}. */
    public String text() {
        return status == Status.CHANGED_NOTHING || changes == 0 ? status.words()
                : status.words() + " (" + asserted + "/" + changes + ")";
    }

    /** The status on its action's line: {@link #mark(Status, int, int)}. */
    public String mark() {
        return mark(status, asserted, changes);
    }

    /**
     * The status on its action's line, as {@code user-steps.txt}, {@code summary.md} and {@code report.html} show
     * it: a quiet {@code ✔ 3/3}, an amber {@code ⚠ Partly asserted (1/3)}, a red {@code ✗ Not asserted (0/3)} or
     * {@code ✗ Changed nothing}. Null for an action whose only change is the one it states itself, which has
     * nothing to show.
     */
    public static String mark(Status status, int asserted, int changes) {
        return switch (status) {
            case ASSERTED -> changes == 0 ? null : "✔ " + asserted + "/" + changes;
            case PARTLY_ASSERTED -> "⚠ " + status.words() + " (" + asserted + "/" + changes + ")";
            case NOT_ASSERTED -> "✗ " + status.words() + " (" + asserted + "/" + changes + ")";
            case CHANGED_NOTHING -> "✗ " + status.words();
        };
    }

    /** What a View Change no assertion reads is marked with. */
    public static final String NO_ASSERTION = "No assertion";

    /** A Misplaced Assertion's words: {@code Misplaced assertion: click button “Save” didn't change it}. */
    public static String misplaced(String action) {
        return "Misplaced assertion: " + action + " didn't change it";
    }

    /**
     * What a Misplaced Assertion suggests (#831): {@code move it before step 3, or assert what click button “Save”
     * changed}.
     *
     * @param index the action's index, {@code 3}
     * @param action the action in words
     */
    public static String misplacedSuggestion(String index, String action) {
        return "move it before step " + index + ", or assert what " + action + " changed";
    }

    /**
     * One finding of the View Diffs: an action that is not Asserted, or a Misplaced Assertion. Reported in the
     * scenario's findings, never failing a test.
     *
     * @param kind {@code not-asserted}, {@code partly-asserted}, {@code changed-nothing} or
     *        {@code misplaced-assertion}
     * @param step the action, or the Misplaced Assertion's User Step
     * @param text what it says: {@code click button “Save”: Partly asserted (1/3)}, {@code see text field “Name”
     *        with “Alan”: Misplaced assertion: click button “Save” didn't change it}
     */
    public record Finding(String kind, StepRecorder.Step step, String text) {
    }
}
