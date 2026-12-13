package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedNumberField;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.playwright.PlaywrightPace;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A Product Video's pace on the Playwright adapter (#1101): with a pace set, a text field is typed one key at a time
 * and the server still gets the value, a pause comes before each action, and the other fields are set as usual.
 */
@UnifiedSpringBootTest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
class PlaywrightPaceTest {

    @Test
    @DisplayName("The user types their name and email key by key, then saves")
    void typesKeyByKeyAndTheServerGetsTheValue(UnifiedPage page) {
        page.navigate(ProfileView.class);
        PlaywrightPace pace = page.unwrap(PlaywrightPace.class);
        pace.set(Duration.ZERO, Duration.ofMillis(60));
        try {
            long start = System.nanoTime();
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
            page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com");
            long typed = (System.nanoTime() - start) / 1_000_000;
            // 22 keys, 21 gaps between them at least
            assertTrue(typed >= 20 * 60, "typed in " + typed + " ms");
        } finally {
            pace.set(Duration.ZERO, Duration.ZERO);
        }
        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alice");
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alice");
    }

    @Test
    @DisplayName("The user sets a height, a birthday and a country at a slow pace")
    void otherFieldsAreSetAsUsualAfterAPause(UnifiedPage page) {
        page.navigate(PreferencesView.class);
        PlaywrightPace pace = page.unwrap(PlaywrightPace.class);
        pace.set(Duration.ofMillis(300), Duration.ofMillis(60));
        try {
            long start = System.nanoTime();
            page.find(UnifiedNumberField.class).withLabel("Height (cm)").setValue(170.0);
            page.find(UnifiedDatePicker.class).withLabel("Birthday").setValue(LocalDate.of(1990, 5, 17));
            long took = (System.nanoTime() - start) / 1_000_000;
            assertTrue(took >= 2 * 300, "a pause before each action: " + took + " ms");
        } finally {
            pace.set(Duration.ZERO, Duration.ZERO);
        }
        assertThat(page.find(UnifiedNumberField.class).withLabel("Height (cm)")).hasValue(170.0);
        assertThat(page.find(UnifiedDatePicker.class).withLabel("Birthday")).hasValue(LocalDate.of(1990, 5, 17));

        page.navigate(OrderView.class);
        pace.set(Duration.ofMillis(100), Duration.ofMillis(60));
        try {
            page.find(UnifiedComboBox.class).withLabel("Country").selectItem("Germany");
        } finally {
            pace.set(Duration.ZERO, Duration.ZERO);
        }
        assertThat(page.find(UnifiedComboBox.class).withLabel("Country")).hasSelectedItem("Germany");
    }
}
