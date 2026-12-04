package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedTextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Paths, the same on both applications: the demo's routes, and the Vaadin 8 copy's views by the same names. The CI job
 * runs this class a second time against the copy's {@code #!} variant ({@code /fragment}, with
 * {@code vaadin.testing.vaadin8.fragment-navigation=true}): there {@code navigate("users")} must open
 * {@code /fragment/#!users}, or the users grid isn't there, and the path checks read the view after {@code #!}.
 */
@UnifiedUITest
@ParityCheck
class NavigationParityTest {

    @Test
    @DisplayName("The user opens the profile by its path and sees its title")
    void opensAViewByItsPath(UnifiedPage page) {
        page.navigate("profile");

        assertThat(page).hasPath("profile").hasPathMatching("prof\\w+").hasTitle("Profile");
        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).exists();
    }

    @Test
    @DisplayName("The user goes from the profile to the users")
    void goesFromViewToView(UnifiedPage page) {
        page.navigate("/profile");
        assertThat(page).hasPath("/profile");

        page.navigate("users");

        assertThat(page).hasPath("users").hasPathMatching("/u.*");
        assertThat(page.find(UnifiedGrid.class).withTestId("users")).hasRowCount(120);
    }
}
