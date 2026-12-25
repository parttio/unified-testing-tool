package com.vaadin.testing.unified.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScenarioNamesTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = { "Price < 100 | Price > 100", "Discount is 5 | Discount is -5",
            "Sign in | Sign-in", "Saves été | Saves ete", "Is it saved | Is it saved?", "'Two  spaces' | Two spaces" })
    void namesThatDifferAreDifferentTests(String one, String other) {
        TestLifecycle.TestId first = ScenarioNames.id("differ", one);
        TestLifecycle.TestId second = ScenarioNames.id("differ", other);

        assertNotEquals(first.methodName(), second.methodName());
        assertNull(first.invocation());
        assertNull(second.invocation());
        assertEquals(other, second.displayName());
    }

    @Test
    void groupsThatDifferAreDifferentTests() {
        TestLifecycle.TestId first = ScenarioNames.id("orders (new)", "Saves");
        TestLifecycle.TestId second = ScenarioNames.id("orders [new]", "Saves");
        assertNotEquals(first.className(), second.className());
        assertNull(second.invocation());
    }

    @Test
    void aNameWithSpecialCharactersIsNumberedWhenItRunsAgain() {
        TestLifecycle.TestId first = ScenarioNames.id("again", "Price < 100");
        TestLifecycle.TestId second = ScenarioNames.id("again", "Price < 100");
        assertEquals(first.methodName(), second.methodName());
        assertEquals(2, second.invocation());
        assertTrue(first.methodName().matches("Price-100-[0-9a-f]+"), first.methodName());
    }

    @ParameterizedTest
    @CsvSource({ "profile,An email is required,profile,An-email-is-required",
            "User profile,Saves 2 users,User-profile,Saves-2-users",
            "user-profile,Saves,user-profile,Saves", "user_profile,first_name is saved,user_profile,first_name-is-saved" })
    void plainNamesStayReadable(String group, String name, String groupDir, String nameDir) {
        TestLifecycle.TestId id = ScenarioNames.id(group, name);
        assertEquals(groupDir, id.className());
        assertEquals(nameDir, id.methodName());
    }
}
