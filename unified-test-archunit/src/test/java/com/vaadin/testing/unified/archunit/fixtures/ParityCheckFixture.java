package com.vaadin.testing.unified.archunit.fixtures;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.flow.router.QueryParameters;
import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedTextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * In the Parity Check, and names the application's views in each way the rule knows (five violations). Has no
 * Testing Tool code, so it passes {@code ALL}. {@link WithoutParityCheckFixture} is the same code without the
 * annotation.
 */
@UnifiedUITest
@ParityCheck
public class ParityCheckFixture {

    @Test
    @DisplayName("The user opens the profile by its view class")
    void navigatesByViewClass(UnifiedPage page) {
        page.navigate(ParityViewFixture.class);
    }

    @Test
    @DisplayName("The user opens a profile by its view class and a parameter")
    void navigatesByViewClassWithAParameter(UnifiedPage page) {
        page.navigate(ParityViewFixture.class, "alice");
    }

    @Test
    @DisplayName("The user opens the profile by its view class and a query")
    void navigatesByViewClassWithAQuery(UnifiedPage page) {
        page.navigate(ParityViewFixture.class, QueryParameters.empty());
    }

    @Test
    @DisplayName("The user lands on the profile view")
    void checksIsAt(UnifiedPage page) {
        page.navigate("profile");
        assertThat(page).isAt(ParityViewFixture.class);
    }

    @Test
    @DisplayName("A helper names the profile view")
    void namesAViewInAHelper(UnifiedPage page) {
        page.navigate(pathOf());
    }

    @Test
    @DisplayName("The user saves a name on the profile and sees its path")
    void staysOnPaths(UnifiedPage page) {
        page.navigate("profile");
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(page).hasPath("profile").hasPathMatching("prof.*");
        assertThat(page.find(UnifiedGrid.class)).exists();
    }

    private static String pathOf() {
        return ParityViewFixture.class.getSimpleName().toLowerCase();
    }
}
