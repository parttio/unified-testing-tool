package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedDateTimePicker;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedPasswordField;
import com.vaadin.testing.unified.component.UnifiedRadioButtonGroup;
import com.vaadin.testing.unified.component.UnifiedTextArea;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The fields of ADR 0031's subset, run unchanged on the Vaadin 8 copy's fields view (DateField, DateTimeField,
 * CheckBox, RadioButtonGroup, ComboBox, TextArea, PasswordField) and on its migrated twin in the demo.
 */
@UnifiedUITest
@ParityCheck
class FieldsParityTest {

    private static final LocalDate CHRISTMAS = LocalDate.of(2026, 12, 24);

    @Test
    @DisplayName("The user picks a start date, then clears it")
    void setsAndClearsADate(UnifiedPage page) {
        page.navigate("parity-fields");
        UnifiedDatePicker start = page.find(UnifiedDatePicker.class).withLabel("Start date");

        start.setValue(CHRISTMAS);
        assertEquals(CHRISTMAS, start.getValue());
        assertEquals("Start date", start.getLabel());

        start.clear();
        assertNull(start.getValue());
    }

    @Test
    @DisplayName("The user sets a meeting's date and time")
    void setsADateAndTime(UnifiedPage page) {
        page.navigate("parity-fields");
        UnifiedDateTimePicker meeting = page.find(UnifiedDateTimePicker.class).withLabel("Meeting");

        meeting.setValue(CHRISTMAS.atTime(10, 30));

        assertEquals(LocalDateTime.of(2026, 12, 24, 10, 30), meeting.getValue());
    }

    @Test
    @DisplayName("The user subscribes, then unsubscribes")
    void checksAndUnchecksACheckbox(UnifiedPage page) {
        page.navigate("parity-fields");
        UnifiedCheckbox subscribe = page.find(UnifiedCheckbox.class).withLabel("Subscribe");

        assertFalse(subscribe.isChecked());
        subscribe.check();
        assertTrue(subscribe.isChecked());
        subscribe.uncheck();
        assertFalse(subscribe.isChecked());
        assertEquals("Subscribe", subscribe.getLabel());
    }

    @Test
    @DisplayName("The user picks a size among Small, Medium and Large")
    void selectsARadioButton(UnifiedPage page) {
        page.navigate("parity-fields");
        UnifiedRadioButtonGroup size = page.find(UnifiedRadioButtonGroup.class).withLabel("Size");

        assertEquals(List.of("Small", "Medium", "Large"), size.getItems());
        assertNull(size.getSelectedItem());

        size.selectItem("Large");

        assertEquals("Large", size.getSelectedItem());
    }

    @Test
    @DisplayName("The user picks a country, then clears it")
    void selectsAndClearsAComboBoxItem(UnifiedPage page) {
        page.navigate("parity-fields");
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");

        assertEquals(List.of("Finland", "Germany", "Sweden"), country.getItems());
        assertEquals("Pick a country", country.getPlaceholder());

        country.selectItem("Sweden");
        assertEquals("Sweden", page.find(UnifiedComboBox.class).withPlaceholder("Pick a country").getSelectedItem());

        country.clear();
        assertNull(country.getSelectedItem());
    }

    @Test
    @DisplayName("The user types notes and a password")
    void typesIntoATextAreaAndAPasswordField(UnifiedPage page) {
        page.navigate("parity-fields");

        UnifiedTextArea notes = page.find(UnifiedTextArea.class).withLabel("Notes");
        notes.setValue("Ring twice");
        UnifiedPasswordField password = page.find(UnifiedPasswordField.class).withLabel("Password");
        password.setValue("secret");

        assertEquals("Ring twice", notes.getValue());
        assertEquals("secret", password.getValue());
    }

    @Test
    @DisplayName("The user fills in every field and submits them")
    void submitsEveryField(UnifiedPage page) {
        page.navigate("parity-fields");

        page.find(UnifiedDatePicker.class).withLabel("Start date").setValue(CHRISTMAS);
        page.find(UnifiedDateTimePicker.class).withLabel("Meeting").setValue(CHRISTMAS.atTime(10, 30));
        page.find(UnifiedCheckbox.class).withLabel("Subscribe").check();
        page.find(UnifiedRadioButtonGroup.class).withLabel("Size").selectItem("Medium");
        page.find(UnifiedComboBox.class).withLabel("Country").selectItem("Finland");
        page.find(UnifiedTextArea.class).withLabel("Notes").setValue("Ring twice");
        page.find(UnifiedPasswordField.class).withLabel("Password").setValue("secret");
        page.find(UnifiedButton.class).withText("Submit").click();

        assertThat(page.find(UnifiedNotification.class).withText(
                "Submitted: 2026-12-24 / 2026-12-24T10:30 / true / Medium / Finland / Ring twice / 6")).isOpen();
    }
}
