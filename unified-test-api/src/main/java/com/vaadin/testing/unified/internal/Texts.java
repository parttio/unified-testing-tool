package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.spi.Filter;

/**
 * How a Wrapper's own text filters and checks ({@code withHeaderTitle}, {@code hasHeaderTitle}, ...) compare a text
 * the user reads: as the exact text filters do, whitespace normalised (#707).
 */
public final class Texts {

    private Texts() {
    }

    /**
     * Whether {@code actual}, stripped and with each run of whitespace one space, is {@code expected}; false when
     * {@code actual} is null. The same rule as {@code withText(..)}: {@link Filter#matches}.
     */
    public static boolean reads(String actual, String expected) {
        return expected != null && new Filter(Filter.Kind.TEXT, null, expected, true).matches(actual);
    }

    /** {@code text} as the text filters compare it: stripped, each run of whitespace one space; null stays null. */
    public static String asRead(String text) {
        return text == null ? null : BrowserQueries.normalize(text);
    }
}
