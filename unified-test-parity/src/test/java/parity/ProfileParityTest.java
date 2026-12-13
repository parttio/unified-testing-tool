package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.UnifiedUITest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The demo's profile tests, run unchanged on the Vaadin 8 copy (the Vaadin 8 Testing Tool) and on the Vaadin 25 demo
 * (Playwright, Selenium). Left out: the Escape Hatch to TestBench 25's element (tool-specific by design) and the
 * server-side state, which only Browserless reads.
 */
@UnifiedUITest
@ParityCheck
class ProfileParityTest {
    @Test
    @DisplayName("The user saves a name and an email and sees a confirmation")
    void savesName(UnifiedPage page) {
        page.navigate("profile");

        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");
        name.setValue("Alice");
        page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com");
        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(page.find(UnifiedNotification.class)).isOpen().hasText("Saved Alice").hasTextMatching("Saved \\w+");
        assertThat(page.find(UnifiedNotification.class).withTextMatching("Saved \\w+")).exists();
        assertThat(name).hasValue("Alice").isValid();
    }

    @Test
    @DisplayName("Saving without an email marks the Email field as required")
    void requiresEmail(UnifiedPage page) {
        page.navigate("profile");

        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(page.find(UnifiedTextField.class).withLabel("Email"))
                .isInvalid()
                .hasErrorMessage("Email is required");
    }

    @Test
    @DisplayName("The user deletes the account with the icon-only button")
    void findsIconButtonByAccessibleName(UnifiedPage page) {
        page.navigate("profile");

        page.find(UnifiedButton.class).withAccessibleName("Delete account").click();

        assertThat(page.find(UnifiedNotification.class).withText("Account deleted")).isOpen();
    }

    @Test
    @DisplayName("The user types a nickname into the field with the Nickname placeholder")
    void findsByTestIdAndPlaceholder(UnifiedPage page) {
        page.navigate("profile");

        page.find(UnifiedTextField.class).withTestId("nickname").setValue("Ali");

        assertThat(page.find(UnifiedTextField.class).withPlaceholder("Nickname")).hasValue("Ali");
    }

    @Test
    @DisplayName("The Findable View lists the Name field once, as a text field")
    void listsATextFieldOnce(UnifiedPage page) {
        page.navigate("profile");

        String view = page.describe();

        // on Vaadin 8, a TextField is what five Wrapper types find (ADR 0031): it is listed under the first (#971)
        assertTrue(view.contains("text field \u201cName\u201d"), view);
        for (String other : List.of("email field", "number field", "integer field", "decimal field")) {
            assertFalse(view.contains(other + " \u201cName\u201d"), view);
        }
    }

    @Test
    @DisplayName("Archive is disabled and Save is enabled")
    void knowsDisabledButtons(UnifiedPage page) {
        page.navigate("profile");

        assertThat(page.find(UnifiedButton.class).withText("Archive")).isDisabled();
        assertThat(page.find(UnifiedButton.class).withText("Save")).isEnabled().hasText("Save");
    }

    @Test
    @RequiresBrowser
    @DisplayName("The Save button shows a pointer cursor in a real browser")
    void needsARealBrowser(UnifiedPage page) {
        page.navigate("profile");
        assertThat(page.find(UnifiedButton.class).withText("Save")).hasCssValue("cursor", "pointer");
    }

    @Test
    @DisplayName("After typing a name, a real browser takes a screenshot of the profile")
    void screenshotOnlyWithARealBrowser(UnifiedPage page) throws Exception {
        page.navigate("profile");
        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");
        name.setValue("Alice");
        assertThat(name).hasValue("Alice");

        Path file = Path.of("target/screenshots/profile-alice.png");
        Files.deleteIfExists(file);
        if (page.hasRealBrowser()) {
            page.screenshot(file);
        }

        assertEquals(page.hasRealBrowser(), Files.isRegularFile(file));
    }
}
