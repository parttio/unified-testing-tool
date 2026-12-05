package petclinic;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedSpan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The welcome view (the empty path), the error view ({@code oups}) and the not-found view. */
@UnifiedUITest
@ParityCheck
class ErrorAndWelcomeParityTest {

    @Test
    @DisplayName("The user lands on the welcome page")
    void showsTheWelcomePage(UnifiedPage page) {
        page.navigate("");

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Welcome")).exists();
        assertThat(page).hasTitle("PetClinic :: a Spring Framework demonstration");
    }

    @Test
    @DisplayName("A view that fails shows the error page with its message")
    void showsTheErrorView(UnifiedPage page) {
        page.navigate("oups");

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Something happened...")).exists();
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withId("error-message"))
                .hasText("Expected: view used to showcase what happens when an exception is thrown");
    }

    @Test
    @DisplayName("The user opens the error page from the menu")
    void opensTheErrorViewFromTheMenu(UnifiedPage page) {
        page.navigate("");

        page.find(UnifiedButton.class).withText("Error").click();

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withId("error-message"))
                .hasText("Expected: view used to showcase what happens when an exception is thrown");
    }

    @Test
    @DisplayName("An unknown path says there is no such page, with a way back to the owners")
    void showsNotFound(UnifiedPage page) {
        page.navigate("no-such-page");

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Page not found")).exists();
        assertThat(page.find(UnifiedSpan.class).withClassName("v-label")
                .withText("There is no page called \"no-such-page\".")).exists();
        page.find(UnifiedButton.class).withText("Find owners").where(b -> !"nav-owners".equals(b.getAttribute("id")))
                .click();
        assertThat(page).hasPath("owners");
    }
}
