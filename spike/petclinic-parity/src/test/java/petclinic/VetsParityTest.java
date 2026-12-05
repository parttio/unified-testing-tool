package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedGrid;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Veterinarians: {@code vets}, a grid of names and specialties. */
@UnifiedUITest
@ParityCheck
class VetsParityTest {

    @Test
    @DisplayName("The user sees the veterinarians and their specialties")
    void listsTheVets(UnifiedPage page) {
        page.navigate("vets");

        UnifiedGrid vets = page.find(UnifiedGrid.class).withId("vets-grid");
        assertThat(vets).hasColumnHeaders("Name", "Specialties").hasRowCount(6);
        assertThat(vets.row().withCellText("Name", "Linda Douglas")).hasCellText("Specialties", "dentistry, surgery");
        assertThat(vets.row().withCellText("Name", "James Carter")).hasCellText("Specialties", "none");
    }

    @Test
    @DisplayName("The user sorts the veterinarians by last name")
    void sortsByLastName(UnifiedPage page) {
        page.navigate("vets");
        UnifiedGrid vets = page.find(UnifiedGrid.class).withId("vets-grid");

        vets.column("Name").sort(SortDirection.ASCENDING);

        assertThat(vets.column("Name")).hasCellTexts("James Carter", "Linda Douglas", "Sharon Jenkins",
                "Helen Leary", "Rafael Ortega", "Henry Stevens");
    }

    @Test
    @DisplayName("The user opens the veterinarians from the menu")
    void opensFromTheMenu(UnifiedPage page) {
        page.navigate("owners");

        page.find(UnifiedButton.class).withText("Veterinarians").click();

        assertThat(page).hasPath("vets").hasTitle("PetClinic :: a Spring Framework demonstration");
        assertThat(page.find(UnifiedGrid.class).withId("vets-grid")).hasRowCount(6);
    }
}
