package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Not part of the Parity Check: a test in it uses no Escape Hatch (ADR 0033), so a vaadin8 run skips this class and
 * says why, and the Playwright and Selenium runs run it.
 */
@UnifiedUITest
class EscapeHatchTest {

    @Test
    @DisplayName("The Name field's label is checked where the Testing Tool has the Flow component")
    void escapeHatchIsOptional(UnifiedPage page) {
        page.navigate("profile");
        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");

        // the Flow component exists only on Browserless; the test still runs everywhere
        name.tryUnwrap(TextField.class).ifPresent(field -> assertEquals("Name", field.getLabel()));
        assertThat(page.find(UnifiedButton.class).withText("Save")).exists();
        assertThat(page.find(UnifiedButton.class).withText("No such button")).doesNotExist();
    }

    @Test
    @DisplayName("Unwrapping a type no Testing Tool has fails, naming @RequiresTestingTool")
    void unwrapNamesTheMissingAnnotation(UnifiedPage page) {
        page.navigate("profile");
        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");

        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> name.unwrap(java.io.File.class));
        assertTrue(e.getMessage().contains("@RequiresTestingTool"), e.getMessage());
    }
}
