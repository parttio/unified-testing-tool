package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A pet form as PetClinic's, run unchanged on the Vaadin 8 copy's pet view and on its migrated twin in the demo. On
 * Vaadin 8 the type is a ComboBox without text input, whose popup covers the Add Pet button below it while open.
 */
@UnifiedUITest
@ParityCheck
class PetFormParityTest {

    @Test
    @DisplayName("The user names a pet, picks hamster as its type and adds it")
    void picksATypeAndAddsThePet(UnifiedPage page) {
        page.navigate("parity-pet");
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Bitsy");
        UnifiedComboBox type = page.find(UnifiedComboBox.class).withLabel("Type");

        // the popup is closed after the item is picked, so the button below it takes the click (#969)
        type.selectItem("hamster");
        page.find(UnifiedButton.class).withText("Add Pet").click();

        assertEquals("hamster", type.getSelectedItem());
        assertThat(page.find(UnifiedNotification.class).withText("Added Bitsy the hamster")).isOpen();
    }

    @Test
    @DisplayName("The user picks cat, changes it to snake and adds the pet")
    void changesTheTypeAndAddsThePet(UnifiedPage page) {
        page.navigate("parity-pet");
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Leo");
        UnifiedComboBox type = page.find(UnifiedComboBox.class).withLabel("Type");

        type.selectItem("cat");
        type.selectItem("snake");
        page.find(UnifiedButton.class).withText("Add Pet").click();

        assertEquals("snake", type.getSelectedItem());
        assertThat(page.find(UnifiedNotification.class).withText("Added Leo the snake")).isOpen();
    }

    @Test
    @DisplayName("A birth date after today is out of the allowed range, still after the type is picked")
    void rejectsABirthDateInTheFuture(UnifiedPage page) {
        page.navigate("parity-pet");
        UnifiedDatePicker birthDate = page.find(UnifiedDatePicker.class).withLabel("Birth Date");

        // set as a user types it, so that the field's own range check runs, and the text stays (#970)
        birthDate.setValue(LocalDate.now().plusYears(1));
        page.find(UnifiedComboBox.class).withLabel("Type").selectItem("cat");

        assertThat(birthDate).isInvalid().hasErrorMessage("Date is out of allowed range");
    }
}
