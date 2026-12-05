package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedSpan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Owner details: {@code owner/{id}}, the owner's fields, and a card per pet ({@code pet-{id}}) with its visits.
 * Jean Coleman (6) has Max (8: rabies shot, neutered) and Samantha (7: rabies shot, spayed); no test changes her.
 */
@UnifiedUITest
@ParityCheck
class OwnerDetailsParityTest {

    @Test
    @DisplayName("The user sees an owner with the owner's pets and their visits")
    void showsOwnerPetsAndVisits(UnifiedPage page) {
        page.navigate("owner/6");

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Owner Information")).exists();
        assertThat(label(page, "owner-name")).hasText("Jean Coleman");
        assertThat(label(page, "owner-address")).hasText("105 N. Lake St.");
        assertThat(label(page, "owner-city")).hasText("Monona");
        assertThat(label(page, "owner-telephone")).hasText("6085552654");

        UnifiedContainer samantha = page.find(UnifiedContainer.class).withId("pet-7");
        assertThat(samantha.find(UnifiedSpan.class).withClassName("v-label").withText("Samantha")).exists();
        assertThat(samantha.find(UnifiedSpan.class).withClassName("v-label").withText("2012-09-04")).exists();
        UnifiedGrid samanthasVisits = samantha.find(UnifiedGrid.class);
        assertThat(samanthasVisits).hasColumnHeaders("Visit Date", "Description").hasRowCount(2);
        assertThat(samanthasVisits.row().withCellText("Description", "spayed")).hasCellText("Visit Date", "2013-01-04");

        UnifiedGrid maxsVisits = page.find(UnifiedContainer.class).withId("pet-8").find(UnifiedGrid.class);
        assertThat(maxsVisits.row().withCellText("Description", "neutered")).hasCellText("Visit Date", "2013-01-03");
    }

    @Test
    @DisplayName("An owner without visits for a pet shows that there are none")
    void showsAPetWithoutVisits(UnifiedPage page) {
        page.navigate("owner/1");

        UnifiedContainer leo = page.find(UnifiedContainer.class).withId("pet-1");
        assertThat(leo.find(UnifiedSpan.class).withClassName("v-label").withText("No visits yet.")).exists();
        assertThat(leo.find(UnifiedButton.class).withText("Edit Pet")).isEnabled();
        assertThat(leo.find(UnifiedButton.class).withText("Add Visit")).isEnabled();
    }

    @Test
    @DisplayName("The user goes from an owner to the owner's form and back")
    void goesToTheOwnerFormAndBack(UnifiedPage page) {
        page.navigate("owner/6");

        page.find(UnifiedButton.class).withText("Edit Owner").click();
        assertThat(page).hasPath("owner-edit/6");

        page.find(UnifiedButton.class).withText("Cancel").click();
        assertThat(page).hasPath("owner/6");
        assertThat(label(page, "owner-name")).hasText("Jean Coleman");
    }

    private static UnifiedSpan label(UnifiedPage page, String id) {
        return page.find(UnifiedSpan.class).withClassName("v-label").withId(id);
    }
}
