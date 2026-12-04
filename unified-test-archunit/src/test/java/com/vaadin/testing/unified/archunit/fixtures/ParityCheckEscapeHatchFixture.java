package com.vaadin.testing.unified.archunit.fixtures;

import com.microsoft.playwright.Locator;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * In the Parity Check, and enters an Escape Hatch in each way the rule knows (four violations). Declares its
 * Testing Tool, so it passes {@code ALL}.
 */
@UnifiedUITest
@ParityCheck
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
public class ParityCheckEscapeHatchFixture {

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

    private static String selector() {
        return Locator.class.getSimpleName();
    }
}
