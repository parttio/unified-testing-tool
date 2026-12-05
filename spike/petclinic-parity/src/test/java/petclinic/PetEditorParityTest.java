package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The pet form: {@code pet-edit/{ownerId}/new} and {@code pet-edit/{ownerId}/{petId}}. */
@UnifiedUITest
@ParityCheck
class PetEditorParityTest {

    @Test
    @DisplayName("The user adds a pet to an owner")
    void addsAPet(UnifiedPage page) {
        PetClinicTasks.addOwner(page, "Alan", PetClinicTasks.uniqueLastName());

        page.find(UnifiedButton.class).withText("Add New Pet").click();
        assertThat(page).hasPathMatching("pet-edit/\\d+/new");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("New Pet")).exists();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Bitsy");
        page.find(UnifiedDatePicker.class).withLabel("Birth Date").setValue(LocalDate.of(2021, 5, 17));
        UnifiedComboBox type = page.find(UnifiedComboBox.class).withLabel("Type");
        assertThat(type).hasItems("bird", "cat", "dog", "hamster", "lizard", "snake");
        type.selectItem("hamster");
        page.find(UnifiedButton.class).withText("Add Pet").click();

        assertThat(page.find(UnifiedNotification.class).withText("New Pet has been Added")).isOpen();
        assertThat(page).hasPathMatching("owner/\\d+");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Bitsy")).exists();
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("2021-05-17")).exists();
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("hamster")).exists();
    }

    @Test
    @DisplayName("The user renames a pet")
    void editsAPet(UnifiedPage page) {
        PetClinicTasks.addOwner(page, "Edsger", PetClinicTasks.uniqueLastName());
        addPet(page, "Rex", LocalDate.of(2019, 1, 2), "dog");

        page.find(UnifiedButton.class).withText("Edit Pet").click();
        assertThat(page).hasPathMatching("pet-edit/\\d+/\\d+");
        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");
        assertThat(name).hasValue("Rex");
        assertThat(page.find(UnifiedDatePicker.class).withLabel("Birth Date")).hasValue(LocalDate.of(2019, 1, 2));
        assertThat(page.find(UnifiedComboBox.class).withLabel("Type")).hasSelectedItem("dog");
        name.setValue("Rexy");
        page.find(UnifiedButton.class).withText("Update Pet").click();

        assertThat(page.find(UnifiedNotification.class).withText("Pet details has been edited")).isOpen();
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Rexy")).exists();
    }

    @Test
    @DisplayName("A pet can't take the name of another of the owner's pets")
    void rejectsADuplicateName(UnifiedPage page) {
        // Jean Coleman (6): Max (8) and Samantha (7); nothing is saved
        page.navigate("pet-edit/6/8");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withId("pet-owner")).hasText("Jean Coleman");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Edit Pet")).exists();

        UnifiedTextField name = page.find(UnifiedTextField.class).withLabel("Name");
        name.setValue("Samantha");
        page.find(UnifiedButton.class).withText("Update Pet").click();

        assertThat(name).isInvalid().hasErrorMessage("is already in use");
        assertThat(page).hasPath("pet-edit/6/8");
    }

    @Test
    @DisplayName("A pet's birth date can't be in the future")
    void rejectsABirthDateInTheFuture(UnifiedPage page) {
        page.navigate("pet-edit/6/new");

        page.find(UnifiedTextField.class).withLabel("Name").setValue("Future");
        UnifiedDatePicker birthDate = page.find(UnifiedDatePicker.class).withLabel("Birth Date");
        birthDate.setValue(LocalDate.now().plusYears(1));
        page.find(UnifiedComboBox.class).withLabel("Type").selectItem("cat");
        page.find(UnifiedButton.class).withText("Add Pet").click();

        assertThat(birthDate).isInvalid().hasErrorMessage("Date is out of allowed range");
        assertThat(page).hasPath("pet-edit/6/new");
    }

    @Test
    @DisplayName("A new pet needs a name, a birth date and a type")
    void requiresEveryField(UnifiedPage page) {
        page.navigate("pet-edit/6/new");

        page.find(UnifiedButton.class).withText("Add Pet").click();

        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).isInvalid().hasErrorMessage("is required");
        assertThat(page.find(UnifiedDatePicker.class).withLabel("Birth Date")).isInvalid()
                .hasErrorMessage("is required");
        assertThat(page.find(UnifiedComboBox.class).withLabel("Type")).isInvalid().hasErrorMessage("is required");
    }

    @Test
    @DisplayName("The user cancels a pet's form and is back on the owner")
    void cancelsThePetForm(UnifiedPage page) {
        page.navigate("owner/6");
        page.find(UnifiedContainer.class).withId("pet-7").find(UnifiedButton.class).withText("Edit Pet").click();
        assertThat(page).hasPath("pet-edit/6/7");

        page.find(UnifiedButton.class).withText("Cancel").click();

        assertThat(page).hasPath("owner/6");
    }

    static void addPet(UnifiedPage page, String name, LocalDate birthDate, String type) {
        page.step("Add the pet " + name, () -> {
            page.find(UnifiedButton.class).withText("Add New Pet").click();
            page.find(UnifiedTextField.class).withLabel("Name").setValue(name);
            page.find(UnifiedDatePicker.class).withLabel("Birth Date").setValue(birthDate);
            page.find(UnifiedComboBox.class).withLabel("Type").selectItem(type);
            // spike workaround: on Vaadin 8, a combo box without text input stays open after selectItem
            // (addsAPet shows it); Escape closes it, so that the scenarios after it can run
            page.pressKey("Escape");
            page.find(UnifiedButton.class).withText("Add Pet").click();
        });
    }
}
