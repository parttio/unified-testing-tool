package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The visit form: {@code visit-new/{ownerId}/{petId}}. */
@UnifiedUITest
@ParityCheck
class VisitParityTest {

    @Test
    @DisplayName("The visit form shows the pet and its previous visits")
    void showsThePetAndItsVisits(UnifiedPage page) {
        page.navigate("visit-new/6/7");

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("New Visit")).exists();
        UnifiedGrid pet = page.find(UnifiedGrid.class).where(g -> g.getText().contains("Owner"));
        assertThat(pet).hasColumnHeaders("Name", "Birth Date", "Type", "Owner").hasRowCount(1);
        assertThat(pet.row(0)).hasCellText("Name", "Samantha");
        assertThat(pet.row(0)).hasCellText("Owner", "Jean Coleman");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Previous Visits")).exists();
        UnifiedGrid previous = page.find(UnifiedGrid.class).where(g -> g.getText().contains("Description"));
        assertThat(previous.row().withCellText("Description", "rabies shot")).hasCellText("Date", "2013-01-01");
    }

    @Test
    @DisplayName("The user adds a visit, which then shows under the pet")
    void addsAVisit(UnifiedPage page) {
        PetClinicTasks.addOwner(page, "Barbara", PetClinicTasks.uniqueLastName());
        PetEditorParityTest.addPet(page, "Pip", LocalDate.of(2020, 3, 4), "bird");

        page.find(UnifiedButton.class).withText("Add Visit").click();
        assertThat(page).hasPathMatching("visit-new/\\d+/\\d+");
        page.find(UnifiedDatePicker.class).withLabel("Date").setValue(LocalDate.of(2026, 11, 30));
        page.find(UnifiedTextField.class).withLabel("Description").setValue("wing check");
        page.find(UnifiedButton.class).withText("Add Visit").click();

        assertThat(page.find(UnifiedNotification.class).withText("Your visit has been booked")).isOpen();
        assertThat(page).hasPathMatching("owner/\\d+");
        UnifiedGrid visits = page.find(UnifiedGrid.class);
        assertThat(visits.row().withCellText("Description", "wing check")).hasCellText("Visit Date", "2026-11-30");
    }

    @Test
    @DisplayName("A visit needs a description")
    void requiresADescription(UnifiedPage page) {
        page.navigate("visit-new/6/8");

        page.find(UnifiedDatePicker.class).withLabel("Date").setValue(LocalDate.of(2026, 11, 30));
        page.find(UnifiedButton.class).withText("Add Visit").click();

        assertThat(page.find(UnifiedTextField.class).withLabel("Description")).isInvalid()
                .hasErrorMessage("is required");
        assertThat(page).hasPath("visit-new/6/8");
    }
}
