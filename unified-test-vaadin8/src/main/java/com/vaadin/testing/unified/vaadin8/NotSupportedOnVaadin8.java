package com.vaadin.testing.unified.vaadin8;

/**
 * A Wrapper, filter, read or call the Vaadin 8 Testing Tool doesn't support (ADR 0031): it fails at once, naming
 * the reason and the Parity Check, never finding nothing. An {@link UnsupportedOperationException}, which the Unified
 * API fails on without waiting (#611).
 */
public final class NotSupportedOnVaadin8 extends UnsupportedOperationException {

    private static final String PARITY_CHECK = " A test that needs it can't be part of the Parity Check: leave out"
            + " @ParityCheck, or change the test to what both applications have.";

    /**
     * @param what what the test asked for: {@code UnifiedCheckbox}, {@code withTheme("small")},
     *        {@code columnWithId("owner")}
     * @param why why the Vaadin 8 Testing Tool has no counterpart
     */
    NotSupportedOnVaadin8(String what, String why) {
        super(message(what, why));
    }

    /** {@code <what> is not supported on Vaadin 8: <why>.} and the Parity Check. */
    static String message(String what, String why) {
        return what + " is not supported on Vaadin 8: " + why + "." + PARITY_CHECK;
    }

    /** A Wrapper type outside the subset the Vaadin 8 Testing Tool supports (ADR 0031). */
    static NotSupportedOnVaadin8 wrapper(String wrapper) {
        return new NotSupportedOnVaadin8(wrapper, "Vaadin 8 has no counterpart for it. The Vaadin 8 Testing Tool finds"
                + " text fields, date and date-time fields, checkboxes, radio button groups, combo boxes, buttons,"
                + " menu bars, links, windows as dialogs, tab sheets, accordion panels, uploads, login forms,"
                + " notifications, grids, containers by id, and Labels as UnifiedSpan or UnifiedDiv"
                + " withClassName(\"v-label\")");
    }
}
