package com.vaadin.testing.unified.query;

import java.util.regex.Pattern;

/** Components with visible text content. */
public interface TextFilter<SELF> {
    SELF withText(String text);
    SELF withTextContaining(String part);

    /**
     * Components whose text, as {@link #withText(String)} reads it, matches this regular expression as a whole, as
     * {@code hasTextMatching(..)} checks it: for a text the test only partly knows, such as a time, a date or a
     * generated id, {@code withTextMatching("Recheck \\d+, \\d\\d:\\d\\d")}.
     *
     * <p>A browser matches the pattern as a JavaScript regular expression: write what both read alike, such as
     * {@code \d}, {@code \w}, {@code \s}, classes, groups, alternation, quantifiers and {@code Pattern.quote(..)}.
     *
     * @throws java.util.regex.PatternSyntaxException at once, if {@code regex} is not a regular expression
     */
    SELF withTextMatching(String regex);

    /**
     * {@link #withTextMatching(String)} with a compiled pattern, whose flags may be
     * {@link Pattern#CASE_INSENSITIVE}, {@link Pattern#MULTILINE}, {@link Pattern#DOTALL} and
     * {@link Pattern#LITERAL}: those a browser's regular expression has too.
     *
     * @throws IllegalArgumentException at once, for any other flag
     */
    SELF withTextMatching(Pattern pattern);
}
