package com.vaadin.testing.unified.spi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Text matching: the text is stripped and its whitespace runs are one space, as before #443's fast path. */
class FilterTest {

    @Test
    void normalizesAsTheRegexDid() {
        for (String text : List.of("", " ", "Person 250", "  Person 250  ", "Person  250", "Person\t250",
                "Person \n 250", "a\u000Bb", "a\fb", "a\rb", "a   b", "a b", " \t a  b \r\n")) {
            assertEquals(text.strip().replaceAll("\\s+", " "), Filter.normalize(text), "\"" + text + "\"");
        }
    }

    @Test
    void matchesExactlyOrContainingIgnoringCase() {
        Filter exact = new Filter(Filter.Kind.TEXT, null, "Person 250", true);
        assertTrue(exact.matches(" Person\n  250 "));
        assertFalse(exact.matches("Person 2500"));
        assertFalse(exact.matches(null));

        Filter containing = new Filter(Filter.Kind.TEXT, null, "SON 25", false);
        assertTrue(containing.matches("Person  250"));
        assertFalse(containing.matches("Person 260"));
    }

    @Test
    void aPatternMatchesTheWholeNormalizedText() {
        Filter recheck = Filter.textMatching(Pattern.compile("Recheck \\d+, \\d\\d:\\d\\d"));
        // as Java writes it: pasted back, it finds the same
        assertEquals("withTextMatching(\"Recheck \\\\d+, \\\\d\\\\d:\\\\d\\\\d\")", recheck.toString());
        assertTrue(recheck.matches(" Recheck 2,\n 10:42 "));
        assertFalse(recheck.matches("Recheck 2, 10:42 again"), "the whole text, not a part of it");
        assertFalse(recheck.matches("recheck 2, 10:42"));
        assertFalse(recheck.matches(null));
    }

    @Test
    void aPatternsFlagsLeadItAsAnInlineGroup() {
        Filter any = Filter.textMatching(Pattern.compile("recheck \\d.*", Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
        assertEquals("(?is)recheck \\d.*", any.value());
        assertTrue(any.matches("RECHECK 2, 10:42"));

        Filter literal = Filter.textMatching(Pattern.compile("1. Fix (it)", Pattern.LITERAL));
        assertEquals("\\Q1. Fix (it)\\E", literal.value());
        assertTrue(literal.matches("1. Fix (it)"));
        assertFalse(literal.matches("1x Fix it"));
    }

    @Test
    void leadingFlagGroupsAndFlagsAreOneGroup() {
        Filter both = Filter.textMatching(Pattern.compile("(?i)(?m)recheck", Pattern.DOTALL | Pattern.CASE_INSENSITIVE));
        assertEquals("(?ims)recheck", both.value());
        assertTrue(both.matches("RECHECK"));
    }

    @Test
    void aCaseInsensitivePatternFoldsCaseBeyondAscii() {
        assertTrue(Filter.textMatching(Pattern.compile("ärger", Pattern.CASE_INSENSITIVE)).matches("ÄRGER"));
    }

    @Test
    void whatABrowserReadsOtherwiseFailsAtOnce() {
        for (String regex : List.of("a(?i)b", "a(?i:b)", "(?x)a", "(?>ab)", "\\d++", "a*+", "\\p{L}+", "a\\hb",
                "[a[b]]", "[a&&b]")) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> Filter.textMatching(Pattern.compile(regex)), regex);
            assertTrue(e.getMessage().startsWith("withTextMatching(..) takes"), e.getMessage());
        }
        // what reads alike: escaped quantifier characters, a class with a '+', a quote, groups and lookarounds
        for (String regex : List.of("\\++", "[*+]+", "[]a]", "\\Q(?>a++\\E", "(?:a|b)(?=c)(?<n>d)")) {
            assertEquals(regex, Filter.textMatching(Pattern.compile(regex)).value());
        }
    }

    @Test
    void aFlagABrowserHasNotFailsAtOnce() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Filter.textMatching(Pattern.compile("a b", Pattern.COMMENTS)));
        assertTrue(e.getMessage().contains("CASE_INSENSITIVE, MULTILINE, DOTALL and LITERAL"), e.getMessage());
    }
}
