package com.vaadin.testing.unified.spi;

import java.util.regex.Pattern;

/**
 * One filter of a query, as the adapter receives it. {@code exact} is false for the {@code ...Containing}
 * variants, which match case-insensitively (as in Dramafinder). {@code name} is used by {@link Kind#ATTRIBUTE}; an
 * {@code ATTRIBUTE} filter whose {@code value} is null matches an element that has the attribute, whatever its value.
 * {@link Kind#WITHOUT_ATTRIBUTE} matches an element that doesn't have the attribute {@code name}: the core adds it to
 * tell apart component classes that share a tag (an {@code Anchor} is an {@code <a>} without {@code router-link}).
 * With a {@code value}, it matches an element whose attribute {@code name} is not that value, or that hasn't it: a
 * Wrapper's {@code :not([type="checkbox"])} (#1128). {@link Kind#TEXT_MATCHING} matches the text {@link Kind#TEXT}
 * reads, normalized, against the regular expression {@code value} as a whole; its flags lead it as an inline group,
 * {@code (?i)}: see {@link #textMatching(Pattern)} (#1149).
 */
public record Filter(Kind kind, String name, String value, boolean exact) {

    public enum Kind { LABEL, ACCESSIBLE_NAME, TEXT, PLACEHOLDER, TEST_ID, ID, CLASS_NAME, THEME, ATTRIBUTE, WITHOUT_ATTRIBUTE,
        TEXT_MATCHING }

    /** The flags a pattern may have, as its inline group spells them: the ones a browser's regular expression has. */
    private static final int PORTABLE_FLAGS = Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL;

    private static final Pattern LEADING_FLAGS = Pattern.compile("^\\(\\?([a-zA-Z]+)\\)");

    /** Escapes a browser's regular expression reads otherwise, or not at all: as a letter, silently, for most. */
    private static final String NOT_PORTABLE_ESCAPES = "pPhHRXGeaNKk";

    /**
     * A {@link Kind#TEXT_MATCHING} filter: {@code pattern}'s text, its flags first as one inline group, {@code (?is)}
     * for {@link Pattern#CASE_INSENSITIVE} and {@link Pattern#DOTALL}, whether given as flags or as the pattern's own
     * leading groups. A browser matches it as a JavaScript regular expression, which has only the flags {@code i},
     * {@code m} and {@code s}; {@link Pattern#LITERAL} is spelled {@code \Q..\E}.
     *
     * @throws IllegalArgumentException for any other flag, and for what a browser's regular expression reads
     *         otherwise: an inline flag group past the start, an atomic group, a possessive quantifier, or an escape
     *         such as {@code \p{L}} or {@code \h}
     */
    public static Filter textMatching(Pattern pattern) {
        int flags = pattern.flags();
        String regex = pattern.pattern();
        if ((flags & Pattern.LITERAL) != 0) {
            flags &= ~Pattern.LITERAL;
            regex = Pattern.quote(regex);
        }
        if ((flags & ~PORTABLE_FLAGS) != 0) {
            throw new IllegalArgumentException("withTextMatching(..) takes the flags CASE_INSENSITIVE, MULTILINE,"
                    + " DOTALL and LITERAL, which match alike on every Testing Tool: not those of " + pattern);
        }
        StringBuilder inline = new StringBuilder();
        flags(flags, inline);
        for (var leading = LEADING_FLAGS.matcher(regex); leading.find(); leading = LEADING_FLAGS.matcher(regex)) {
            for (char c : leading.group(1).toCharArray()) {
                if ("ims".indexOf(c) < 0) {
                    throw notPortable(pattern, "the inline flag " + c);
                }
                if (inline.indexOf(String.valueOf(c)) < 0) {
                    inline.append(c);
                }
            }
            regex = regex.substring(leading.end());
        }
        requirePortable(pattern, regex);
        return new Filter(Kind.TEXT_MATCHING, null, inline.isEmpty() ? regex : "(?" + inline + ")" + regex, true);
    }

    private static void flags(int flags, StringBuilder inline) {
        if ((flags & Pattern.CASE_INSENSITIVE) != 0) {
            inline.append('i');
        }
        if ((flags & Pattern.MULTILINE) != 0) {
            inline.append('m');
        }
        if ((flags & Pattern.DOTALL) != 0) {
            inline.append('s');
        }
    }

    /** Fails on the Java syntax a browser's regular expression reads otherwise; skips {@code \Q..\E} and escapes. */
    private static void requirePortable(Pattern pattern, String regex) {
        boolean inClass = false;
        for (int i = 0; i < regex.length(); i++) {
            char c = regex.charAt(i);
            char next = i + 1 < regex.length() ? regex.charAt(i + 1) : 0;
            if (c == '\\') {
                if (next == 'Q') {
                    int end = regex.indexOf("\\E", i + 2);
                    i = end < 0 ? regex.length() : end + 1;
                } else {
                    if (NOT_PORTABLE_ESCAPES.indexOf(next) >= 0) {
                        throw notPortable(pattern, "the escape \\" + next);
                    }
                    i++;
                }
            } else if (inClass) {
                if (c == ']') {
                    inClass = false;
                } else if (c == '[' || c == '&' && next == '&') {
                    throw notPortable(pattern, "a class inside a class");
                }
            } else if (c == '[') {
                inClass = true;
                if (next == ']' || next == '^' && i + 2 < regex.length() && regex.charAt(i + 2) == ']') {
                    i += next == ']' ? 1 : 2; // a ']' first in a class is a character of it
                }
            } else if (c == '(' && next == '?' && i + 2 < regex.length()) {
                char kind = regex.charAt(i + 2);
                if (kind == '>') {
                    throw notPortable(pattern, "an atomic group");
                }
                if (Character.isLetter(kind) || kind == '-') {
                    throw notPortable(pattern, "an inline flag group past the start");
                }
            } else if ((c == '*' || c == '+' || c == '?' || c == '}') && next == '+') {
                throw notPortable(pattern, "a possessive quantifier");
            }
        }
    }

    private static IllegalArgumentException notPortable(Pattern pattern, String what) {
        return new IllegalArgumentException("withTextMatching(..) takes a pattern that matches alike on every Testing"
                + " Tool, in Java and as a browser's JavaScript regular expression: " + what + " in “" + pattern
                + "” doesn't");
    }

    /** The patterns of the filters matched lately: a grid row lookup matches every cell of a column. */
    private static final java.util.Map<String, Pattern> PATTERNS = new java.util.concurrent.ConcurrentHashMap<>();

    /** {@code value} compiled: case folded beyond ASCII under {@code (?i)}, as a browser folds it. */
    private static Pattern compiled(String regex) {
        if (PATTERNS.size() > 256) {
            PATTERNS.clear();
        }
        return PATTERNS.computeIfAbsent(regex, r -> Pattern.compile(r, Pattern.UNICODE_CASE));
    }

    public boolean matches(String actual) {
        if (actual == null) {
            return false;
        }
        String normalized = normalize(actual);
        if (kind == Kind.TEXT_MATCHING) {
            return compiled(value).matcher(normalized).matches();
        }
        return exact ? normalized.equals(value)
                : normalized.toLowerCase(java.util.Locale.ROOT).contains(value.toLowerCase(java.util.Locale.ROOT));
    }

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    /**
     * Stripped, each run of whitespace one space. A grid row lookup matches every cell of a column, so the
     * pattern is compiled once, and a text with only single spaces is not copied.
     */
    static String normalize(String text) {
        String stripped = text.strip();
        for (int i = 0; i < stripped.length(); i++) {
            char c = stripped.charAt(i);
            if (c == ' ' ? i + 1 < stripped.length() && isRegexWhitespace(stripped.charAt(i + 1))
                    : isRegexWhitespace(c)) {
                return WHITESPACE.matcher(stripped).replaceAll(" ");
            }
        }
        return stripped;
    }

    /** Whitespace as {@link Pattern}'s {@code \s} matches it: {@code [ \t\n\x0B\f\r]}. */
    private static boolean isRegexWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\u000B' || c == '\f' || c == '\r';
    }

    @Override
    public String toString() {
        String method = switch (kind) {
            case LABEL -> "withLabel";
            case ACCESSIBLE_NAME -> "withAccessibleName";
            case TEXT -> "withText";
            case PLACEHOLDER -> "withPlaceholder";
            case TEST_ID -> "withTestId";
            case ID -> "withId";
            case CLASS_NAME -> "withClassName";
            case THEME -> "withTheme";
            case ATTRIBUTE -> "withAttribute";
            case WITHOUT_ATTRIBUTE -> "withoutAttribute";
            case TEXT_MATCHING -> "withTextMatching";
        };
        if (kind == Kind.TEXT_MATCHING) {
            // as Java writes it, backslashes doubled, so it can be pasted back
            return method + "(\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\")";
        }
        if (kind == Kind.WITHOUT_ATTRIBUTE) {
            return method + "(\"" + name + "\"" + (value == null ? "" : ", \"" + value + "\"") + ")";
        }
        String arg = kind == Kind.ATTRIBUTE ? "\"" + name + "\", \"" + value + "\"" : "\"" + value + "\"";
        return method + (exact ? "" : "Containing") + "(" + arg + ")";
    }
}
