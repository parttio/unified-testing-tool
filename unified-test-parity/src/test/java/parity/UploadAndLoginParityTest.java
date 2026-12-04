package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedUpload;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Upload and Login of ADR 0031's subset, run unchanged on the Vaadin 8 copy (Upload, LoginForm) and on its migrated
 * twin in the demo.
 */
@UnifiedUITest
@ParityCheck
class UploadAndLoginParityTest {

    @Test
    @DisplayName("The user uploads notes.txt and sees what was received")
    void uploadsAFile(UnifiedPage page) {
        page.navigate("parity-upload");

        page.find(UnifiedUpload.class).withId("attachment").upload("notes.txt", "text/plain",
                "Ring twice".getBytes(StandardCharsets.UTF_8));

        assertThat(page.find(UnifiedNotification.class).withText("Received notes.txt: Ring twice")).isOpen();
    }

    @Test
    @DisplayName("The user signs in as admin")
    void signsIn(UnifiedPage page) {
        page.navigate("parity-login");
        UnifiedLogin login = page.find(UnifiedLogin.class).withId("login");

        assertTrue(login.isOpen());
        assertFalse(login.isForgotPasswordButtonVisible());
        login.login("admin", "secret");

        assertThat(page.find(UnifiedNotification.class).withText("Welcome admin")).isOpen();
    }

    @Test
    @DisplayName("A wrong password is turned down")
    void turnsDownAWrongPassword(UnifiedPage page) {
        page.navigate("parity-login");

        page.find(UnifiedLogin.class).withId("login").login("admin", "guess");

        assertThat(page.find(UnifiedNotification.class).withText("Wrong password")).isOpen();
    }
}
