package com.vaadin.testing.unified.archunit.fixtures;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Only some tests are in the Parity Check: the rule follows those into the class's own helpers, and checks the
 * {@code @BeforeEach}, which runs for them too (three violations). The other tests may name views.
 */
@UnifiedUITest
public class ParityCheckMethodsFixture {

    @BeforeEach
    void openTheProfile(UnifiedPage page) {
        page.navigate(ParityViewFixture.class);
    }

    @Test
    @ParityCheck
    @DisplayName("A helper opens the profile by its view class")
    void navigatesInAHelper(UnifiedPage page) {
        openByClass(page);
    }

    @Test
    @ParityCheck
    @DisplayName("A lambda checks the profile view")
    void checksIsAtInALambda(UnifiedPage page) {
        Runnable check = () -> assertThat(page).isAt(ParityViewFixture.class);
        check.run();
    }

    @Test
    @ParityCheck
    @DisplayName("The user opens the profile by its path")
    void staysOnPaths(UnifiedPage page) {
        page.navigate("profile");
        assertThat(page).hasPath("profile");
    }

    @Test
    @DisplayName("Outside the Parity Check, the user opens the profile by its view class")
    void navigatesByViewClassOutside(UnifiedPage page) {
        openByClass(page);
        assertThat(page).isAt(ParityViewFixture.class);
    }

    private void openByClass(UnifiedPage page) {
        page.navigate(ParityViewFixture.class);
    }
}
