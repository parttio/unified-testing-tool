package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The owner form: {@code owner-edit/new} and {@code owner-edit/{id}}, with Bean Validation. */
@UnifiedUITest
@ParityCheck
class OwnerEditorParityTest {

    @Test
    @DisplayName("The user adds an owner, who then shows on the owner's page")
    void addsAnOwner(UnifiedPage page) {
        String lastName = PetClinicTasks.uniqueLastName();
        page.navigate("owners");

        page.find(UnifiedButton.class).withText("Add Owner").click();
        assertThat(page).hasPath("owner-edit/new");
        PetClinicTasks.fillOwner(page, "Ada", lastName, "1 Spike Street", "Espoo", "0401112222");
        page.find(UnifiedButton.class).withText("Add Owner").click();

        assertThat(page.find(UnifiedNotification.class).withText("New Owner Created")).isOpen();
        assertThat(page).hasPathMatching("owner/\\d+");
        assertThat(label(page, "owner-name")).hasText("Ada " + lastName);
        assertThat(label(page, "owner-city")).hasText("Espoo");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("This owner has no pets yet."))
                .exists();
    }

    @Test
    @DisplayName("An owner with empty fields and a telephone with letters is not saved, saying why")
    void showsValidationErrors(UnifiedPage page) {
        page.navigate("owner-edit/new");

        page.find(UnifiedTextField.class).withLabel("Telephone").setValue("call me");
        page.find(UnifiedButton.class).withText("Add Owner").click();

        assertThat(page).hasPath("owner-edit/new");
        assertThat(page.find(UnifiedTextField.class).withLabel("First Name")).isInvalid()
                .hasErrorMessage("must not be blank");
        assertThat(page.find(UnifiedTextField.class).withLabel("City")).isInvalid()
                .hasErrorMessage("must not be blank");
        assertThat(page.find(UnifiedTextField.class).withLabel("Telephone")).isInvalid()
                .hasErrorMessage("numeric value out of bounds (<10 digits>.<0 digits> expected)");
    }

    @Test
    @DisplayName("The user edits an owner's city and telephone")
    void editsAnOwner(UnifiedPage page) {
        String lastName = PetClinicTasks.uniqueLastName();
        PetClinicTasks.addOwner(page, "Grace", lastName);

        page.find(UnifiedButton.class).withText("Edit Owner").click();
        assertThat(page).hasPathMatching("owner-edit/\\d+");
        assertThat(page.find(UnifiedTextField.class).withLabel("Last Name")).hasValue(lastName);
        page.find(UnifiedTextField.class).withLabel("City").setValue("Vantaa");
        page.find(UnifiedTextField.class).withLabel("Telephone").setValue("0409998888");
        page.find(UnifiedButton.class).withText("Update Owner").click();

        assertThat(page.find(UnifiedNotification.class).withText("Owner Values Updated")).isOpen();
        assertThat(page).hasPathMatching("owner/\\d+");
        assertThat(label(page, "owner-city")).hasText("Vantaa");
        assertThat(label(page, "owner-telephone")).hasText("0409998888");
    }

    @Test
    @DisplayName("Clearing a required field of an existing owner is not saved")
    void editKeepsRequiredFields(UnifiedPage page) {
        page.navigate("owner-edit/3");

        UnifiedTextField address = page.find(UnifiedTextField.class).withLabel("Address");
        assertThat(address).hasValue("2693 Commerce St.");
        address.clear();
        page.find(UnifiedButton.class).withText("Update Owner").click();

        assertThat(address).isInvalid().hasErrorMessage("must not be blank");
        assertThat(page).hasPath("owner-edit/3");
    }

    private static UnifiedSpan label(UnifiedPage page, String id) {
        return page.find(UnifiedSpan.class).withClassName("v-label").withId(id);
    }
}
