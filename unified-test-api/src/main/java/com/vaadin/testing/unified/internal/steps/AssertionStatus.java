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
 */
public record AssertionStatus(Status status, int asserted, int changes, List<ViewDiff.ViewChange> noAssertion) {

    public AssertionStatus {
        noAssertion = List.copyOf(noAssertion);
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
