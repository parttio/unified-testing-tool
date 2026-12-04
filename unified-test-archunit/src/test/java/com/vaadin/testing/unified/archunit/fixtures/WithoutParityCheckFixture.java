package com.vaadin.testing.unified.archunit.fixtures;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The code of {@link ParityCheckFixture} and {@link ParityCheckEscapeHatchFixture} without {@code @ParityCheck}: no
 * rule rejects it.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
public class WithoutParityCheckFixture {

    @Test
    @DisplayName("The user opens the profile by its view class")
    void navigatesByViewClass(UnifiedPage page) {
        page.navigate(ParityViewFixture.class);
    }

    @Test
    @DisplayName("The user opens a profile by its view class and a parameter")
    void navigatesByViewClassWithAParameter(UnifiedPage page) {
        page.navigate(ParityViewFixture.class, "alice");
    }

    @Test
    @DisplayName("The user opens the profile by its view class and a query")
    void navigatesByViewClassWithAQuery(UnifiedPage page) {
        page.navigate(ParityViewFixture.class, QueryParameters.empty());
    }

    @Test
    @DisplayName("The user lands on the profile view")
    void checksIsAt(UnifiedPage page) {
        page.navigate("profile");
        assertThat(page).isAt(ParityViewFixture.class);
    }

    @Test
    @DisplayName("A helper names the profile view")
    void namesAViewInAHelper(UnifiedPage page) {
        page.navigate(pathOf());
    }

    @Test
    @DisplayName("The user clicks Save through Playwright")
    void unwraps(UnifiedPage page) {
        page.find(UnifiedButton.class).withText("Save").unwrap(Locator.class).click();
    }

    @Test
    @DisplayName("The Name field's label is checked where the Testing Tool has the Flow component")
    void triesToUnwrap(UnifiedPage page) {
        page.find(UnifiedButton.class).withText("Save").tryUnwrap(TextField.class)
                .ifPresent(field -> field.getLabel());
    }

    @Test
    @DisplayName("The Escape Hatch reads the view")
    void entersAnEscapeHatch(UnifiedPage page) {
        BrowserlessFakeEscapeHatch.of(page);
    }

    @Test
    @DisplayName("A helper names a Playwright type")
    void dependsOnPlaywrightInAHelper(UnifiedPage page) {
        page.navigate(selector());
    }

    private static String pathOf() {
        return ParityViewFixture.class.getSimpleName().toLowerCase();
    }

    private static String selector() {
        return Locator.class.getSimpleName();
    }
}
