package com.vaadin.testing.unified.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.vaadin.testing.unified.spi.Filter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BrowserQueriesTest {

    private static Filter f(Filter.Kind kind, String name, String value, boolean exact) {
        return new Filter(kind, name, value, exact);
    }

    @Test
    void putsWhatCssCanExpressIntoTheSelector() {
        List<Filter> filters = List.of(f(Filter.Kind.CLASS_NAME, null, "card", true),
                f(Filter.Kind.THEME, null, "primary", true), f(Filter.Kind.ATTRIBUTE, "role", "row", true),
                f(Filter.Kind.TEST_ID, null, "a\"b", true), f(Filter.Kind.TEXT, null, "Save", true));

        assertEquals("*[class~=\"card\"][theme~=\"primary\"][role=\"row\"][data-testid=\"a\\\"b\"]",
                BrowserQueries.selector("*", filters));
        assertEquals(1, BrowserQueries.remaining(filters).size());
        assertEquals("TEXT", BrowserQueries.remaining(filters).get(0).get("kind"));
    }

    @Test
    void asksThePageForAnAttributeWantedWithoutAValueAndForWhatCssCanExpress() {
        com.vaadin.testing.unified.spi.QuerySpec clickable = new com.vaadin.testing.unified.spi.QuerySpec(
                com.vaadin.flow.component.Component.class, "div", List.of(f(Filter.Kind.ATTRIBUTE, "role", null, true)),
                null);
        com.vaadin.testing.unified.spi.QuerySpec login = new com.vaadin.testing.unified.spi.QuerySpec(
                com.vaadin.flow.component.Component.class, "vaadin-login-overlay, vaadin-login-form",
                List.of(f(Filter.Kind.LABEL, null, "Name", true)), null);

        assertEquals(List.of("div[role]", ":is(vaadin-login-overlay,vaadin-login-form)"),
                BrowserQueries.presenceSelectors(List.of(clickable, login)));
    }

    @Test
    void leavesTheRestToThePage() {
        List<Filter> filters = List.of(f(Filter.Kind.CLASS_NAME, null, "two words", true),
                f(Filter.Kind.ATTRIBUTE, "on:click", "x", true), f(Filter.Kind.LABEL, null, "Name", false));

        assertEquals("vaadin-text-field", BrowserQueries.selector("vaadin-text-field", filters));
        assertEquals(3, BrowserQueries.remaining(filters).size());
    }

    @Test
    void namesCssPropertiesWithDashes() {
        assertEquals("background-color", BrowserQueries.cssName("backgroundColor"));
        assertEquals("gap", BrowserQueries.cssName("gap"));
        assertEquals("--lumo-space-m", BrowserQueries.cssName("--lumo-space-m"));
    }

    @Test
    void readsEachLookupsFactsFromTheViewScriptAndNoneForALookupItDidNotRun() {
        List<Object> enabledButton = java.util.Arrays.asList(true, true, null, false, false, null, false, false, false,
                null, null, null, null);
        List<Object> save = java.util.Arrays.asList(null, "Save", null, "save", "Save", null, null, false,
                java.util.Map.of("data-row", "2"), null, List.of(1, 9), enabledButton, 0, List.of(List.of(1, 3)));

        com.vaadin.testing.unified.spi.ViewFacts view = BrowserQueries.viewFacts(
                view("http://localhost:8080/people?q=1", java.util.Arrays.asList(List.of(save), null, List.of())), 3,
                null, href -> "path of " + href);
        List<List<com.vaadin.testing.unified.spi.ElementFacts>> facts = view.facts();

        assertEquals("path of http://localhost:8080/people?q=1", view.path());
        assertEquals(3, facts.size());
        com.vaadin.testing.unified.spi.ElementFacts read = facts.get(0).get(0);
        assertEquals(List.of("Save", "save", "2", "1:9", "[1:3]", "true"), List.of(read.text(), read.testId(),
                read.data().get("data-row"), String.valueOf(read.node()), String.valueOf(read.ancestors()),
                String.valueOf(read.state().enabled())));
        assertEquals(null, facts.get(1));
        assertEquals(List.of(), facts.get(2));
    }

    @Test
    void aViewScriptResultForOtherLookupsIsNone() {
        assertEquals(null, BrowserQueries.viewFacts(view("http://h/", List.of(List.of())), 2, null, href -> ""));
        assertEquals(null, BrowserQueries.viewFacts("error", 1, null, href -> ""));
        assertEquals(null, BrowserQueries.viewFacts(List.of(List.of()), 1, null, href -> ""));
        assertEquals(null, BrowserQueries.viewFacts(view("http://h/", List.of("not facts")), 1, null, href -> ""));
    }

    @Test
    void aPathTheTestingToolCantReadFromTheViewScriptsAddressIsNone() {
        com.vaadin.testing.unified.spi.ViewFacts view = BrowserQueries.viewFacts(
                view("about:blank", List.of(List.of())), 1, null, href -> {
                    throw new IllegalArgumentException("not the application's: " + href);
                });

        assertEquals(null, view.path());
        assertEquals(List.of(List.of()), view.facts());
        assertEquals(null, BrowserQueries.viewFacts(view(null, List.of(List.of())), 1, null, href -> href).path());
    }

    /** The view script's result: the page's address and each lookup's facts. */
    private static java.util.Map<String, Object> view(String href, List<?> lookups) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("href", href);
        result.put("lookups", lookups);
        return result;
    }

    @Test
    void givesThePageAPatternAsAJavaScriptRegularExpression() {
        Map<String, Object> f = BrowserQueries.remaining(List.of(
                Filter.textMatching(java.util.regex.Pattern.compile("recheck \\d+", java.util.regex.Pattern.CASE_INSENSITIVE))))
                .get(0);
        assertEquals("TEXT_MATCHING", f.get("kind"));
        assertEquals("^(?:recheck \\d+)$", f.get("value"));
        assertEquals("i", f.get("flags"));
    }

    @Test
    void spellsJavasOwnRegexSyntaxAsJavaScriptHasIt() {
        assertEquals(new BrowserQueries.JsRegex("^(?:1\\. Fix \\(it\\) \\d+)$", ""),
                BrowserQueries.jsRegex(java.util.regex.Pattern.quote("1. Fix (it)") + " \\d+"));
        assertEquals(new BrowserQueries.JsRegex("^(?:^To do$)$", "ms"), BrowserQueries.jsRegex("(?ms)\\ATo do\\z"));
        // an escaped backslash before a Q is no quote
        assertEquals(new BrowserQueries.JsRegex("^(?:a\\\\Qb)$", ""), BrowserQueries.jsRegex("a\\\\Qb"));
        assertEquals(new BrowserQueries.JsRegex("^(?:\\$5\\.00 \\/ month)$", ""),
                BrowserQueries.jsRegex("\\Q$5.00 / month"));
    }

    @Test
    void noScriptBindsAConstToAScriptDeclaredAfterIt() throws IllegalAccessException {
        // A script built with formatted(..) when the class loads embeds "null" for a script declared below it (#1173).
        for (java.lang.reflect.Field field : BrowserQueries.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                field.setAccessible(true);
                String script = (String) field.get(null);
                assertFalse(script.matches("(?s).*\\bconst \\w+ = null;.*"),
                        field.getName() + " binds a const to a null script");
            }
        }
    }
}
