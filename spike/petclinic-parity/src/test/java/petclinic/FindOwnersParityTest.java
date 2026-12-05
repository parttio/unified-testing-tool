package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Find owners: {@code owners}, a last name field, a Find Owner button and the owners grid. */
@UnifiedUITest
@ParityCheck
class FindOwnersParityTest {

    @Test
    @DisplayName("An empty search lists every owner")
    void emptySearchListsEveryone(UnifiedPage page) {
        page.navigate("owners");

        page.find(UnifiedButton.class).withText("Find Owner").click();

        UnifiedGrid owners = page.find(UnifiedGrid.class).withId("owners-grid");
        assertThat(owners).hasColumnHeaders("Name", "Address", "City", "Telephone", "Pets");
        // other tests add owners to the shared database: the ten seeded ones are there, maybe more
        assertTrue(owners.getRowCount() >= 10, () -> "rows: " + owners.getRowCount());
        assertThat(owners.row().withCellText("Name", "George Franklin")).exists();
        assertThat(owners.row().withCellText("Name", "Jean Coleman")).hasCellText("Pets", "Max, Samantha");
        assertThat(owners.row().withCellText("Name", "Carlos Estaban")).hasCellText("City", "Waunakee");
    }

    @Test
    @DisplayName("A search by the start of a last name lists the owners it matches")
    void searchesByPrefix(UnifiedPage page) {
        page.navigate("owners");

        page.find(UnifiedTextField.class).withLabel("Last name").setValue("Dav");
        page.find(UnifiedButton.class).withText("Find Owner").click();

        UnifiedGrid owners = page.find(UnifiedGrid.class).withId("owners-grid");
        assertThat(owners).hasRowCount(2);
        assertThat(owners.row(0)).hasCellText("Name", "Betty Davis");
        assertThat(owners.row(1)).hasCellText("Name", "Harold Davis");
        assertThat(page).hasPath("owners");
    }

    @Test
    @DisplayName("A search that matches one owner opens that owner")
    void singleMatchOpensTheOwner(UnifiedPage page) {
        page.navigate("owners");

        page.find(UnifiedTextField.class).withLabel("Last name").setValue("Frank");
        page.find(UnifiedButton.class).withText("Find Owner").click();

        assertThat(page).hasPath("owner/1");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withId("owner-name"))
                .hasText("George Franklin");
    }

    @Test
    @DisplayName("A search that matches nobody says the owner has not been found")
    void noMatchSaysNotFound(UnifiedPage page) {
        page.navigate("owners");
        UnifiedTextField lastName = page.find(UnifiedTextField.class).withLabel("Last name");

        lastName.setValue("Nobody");
        page.find(UnifiedButton.class).withText("Find Owner").click();

        assertThat(lastName).isInvalid().hasErrorMessage("has not been found");
        assertThat(page.find(UnifiedGrid.class).withId("owners-grid")).isEmpty();
    }

    @Test
    @DisplayName("The user opens an owner from the list by its name")
    void opensAnOwnerFromTheList(UnifiedPage page) {
        page.navigate("owners");
        UnifiedGrid owners = page.find(UnifiedGrid.class).withId("owners-grid");

        owners.row().withCellText("Name", "Betty Davis").cell("Name").find(UnifiedButton.class)
                .withText("Betty Davis").click();

        assertThat(page).hasPath("owner/2");
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withId("owner-city"))
                .hasText("Sun Prairie");
    }

    @Test
    @DisplayName("The user opens an owner from a short list by its name")
    void opensAnOwnerFromAShortList(UnifiedPage page) {
        page.navigate("owners");
        page.find(UnifiedTextField.class).withLabel("Last name").setValue("Davis");
        page.find(UnifiedButton.class).withText("Find Owner").click();
        UnifiedGrid owners = page.find(UnifiedGrid.class).withId("owners-grid");

        owners.row().withCellText("Name", "Betty Davis").cell("Name").find(UnifiedButton.class)
                .withText("Betty Davis").click();

        assertThat(page).hasPath("owner/2");
    }

    @Test
    @DisplayName("The user goes to Find owners from the menu")
    void opensFindOwnersFromTheMenu(UnifiedPage page) {
        page.navigate("vets");

        page.find(UnifiedButton.class).withText("Find owners").click();

        assertThat(page).hasPath("owners");
        assertEquals("e.g. Davis", page.find(UnifiedTextField.class).withLabel("Last name").getPlaceholder());
    }
}
