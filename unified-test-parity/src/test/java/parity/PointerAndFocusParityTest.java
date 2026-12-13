package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedSpan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Hover, double-click, focus and where focus is (ADR 0044, ADR 0045), run unchanged on the Vaadin 8 copy's pointer
 * view and on its migrated twin in the demo (#1157). A Vaadin 8 field wraps the input it focuses: a combo box, a
 * date field and a checkbox have focus while their input has it.
 */
@UnifiedUITest
@ParityCheck
class PointerAndFocusParityTest {

    private static UnifiedSpan state(UnifiedPage page) {
        return page.find(UnifiedSpan.class).withClassName("v-label").withId("pointer-state");
    }

    @Test
    @DisplayName("The user rests the pointer on a word, and the application hears it")
    void hoversAWord(UnifiedPage page) {
        page.navigate("parity-pointer");
        assertThat(state(page)).hasText("Untouched");

        page.find(UnifiedSpan.class).withClassName("v-label").withText("Hover me").hover();

        assertThat(state(page)).hasText("Hovered");
    }

    @Test
    @DisplayName("The user double-clicks a word, and the application tells it from a single click")
    void doubleClicksAWord(UnifiedPage page) {
        page.navigate("parity-pointer");
        UnifiedSpan word = page.find(UnifiedSpan.class).withClassName("v-label").withText("Double-click me");

        word.click();
        assertThat(state(page)).hasText("Clicked once");

        word.doubleClick();
        assertThat(state(page)).hasText("Double-clicked");
    }

    @Test
    @DisplayName("The user focuses the Help button, then the Subscribe checkbox")
    void focusesAButtonThenACheckbox(UnifiedPage page) {
        page.navigate("parity-pointer");
        UnifiedButton help = page.find(UnifiedButton.class).withText("Help");
        UnifiedCheckbox subscribe = page.find(UnifiedCheckbox.class).withLabel("Subscribe");

        help.focus();
        assertThat(help).hasFocus();

        subscribe.focus();
        assertThat(subscribe).hasFocus();
        assertFalse(help.element().hasFocus(), "focus left the Help button");
    }

    @Test
    @DisplayName("Editing the country, then the start date, takes the user to that field")
    void theApplicationMovesFocusIntoAField(UnifiedPage page) {
        page.navigate("parity-pointer");
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");
        UnifiedDatePicker start = page.find(UnifiedDatePicker.class).withLabel("Start date");

        page.find(UnifiedButton.class).withText("Edit country").click();
        assertThat(country).hasFocus();

        page.find(UnifiedButton.class).withText("Edit start date").click();
        assertThat(start).hasFocus();
        assertFalse(country.element().hasFocus(), "focus left the country");
    }
}
