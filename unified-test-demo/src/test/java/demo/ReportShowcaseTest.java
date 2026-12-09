package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.Viewport;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * Scenarios that fill every part of the Unified Report: passes, failures of each kind, Findings, View Changes no
 * assertion reads, User Tasks, a Backend Step, a secret, a phone Viewport. Several fail on purpose, so it only runs
 * with {@code -Dreport.showcase=true}: see {@code scripts/report-showcase.sh}.
 */
@UnifiedSpringBootTest
@EnabledIfSystemProperty(named = "report.showcase", matches = "true")
class ReportShowcaseTest {

    // ---- passing ------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("Editing a person, in User Tasks, with a Backend Step: fully checked")
    void editsAPersonFullyChecked(UnifiedPage page) {
        page.navigate(PeopleView.class);
        page.step("Edit Alan Turing", () -> {
            page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
            page.step("Change name and email", () -> {
                page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
                page.find(UnifiedTextField.class).withLabel("Email").setValue(page.secret("alan@bletchley.uk"));
            });
            page.find(UnifiedButton.class).withText("Save").click();
        });
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");
        assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Alan M. Turing"))
                .hasCellText("Email", "alan@bletchley.uk");
        page.backendStep("the change is stored", () -> {
            // stands for a repository query
        });
    }

    @Test
    @DisplayName("Saving a profile: only the notification is checked (Partly asserted)")
    void savesProfilePartlyAsserted(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        page.find(UnifiedTextField.class).withLabel("Email").setValue("ada@example.com");
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Ada");
    }

    @Test
    @DisplayName("Opening the email dialog, without any check (Finding: no check, unnamed control)")
    void opensDialogWithoutCheck(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedButton.class).withText("Change email").click();
        page.find(UnifiedDialog.class).withHeaderTitle("Change email")
                .find(UnifiedTextField.class).withLabel("Email").setValue("new@example.com");
    }

    @Test
    @Viewport(width = 375, height = 667, name = "phone")
    @DisplayName("The profile on a phone (browser only: skipped on Browserless)")
    void profileOnAPhone(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Grace");
        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Grace");
    }

    // ---- failing on purpose -------------------------------------------------------------------------------------

    @Test
    @DisplayName("FAILS: the notification text is not what the test expects (near miss)")
    void failsOnWrongText(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Linus");
        page.find(UnifiedTextField.class).withLabel("Email").setValue("linus@example.com");
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Profile saved for Linus");
    }

    @Test
    @DisplayName("FAILS: a typo in a label (Did you mean)")
    void failsOnTypoInLabel(UnifiedPage page) {
        page.navigate(PeopleView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Grace Hopper").click();
        page.find(UnifiedTextField.class).withLabel("Nmae").setValue("Grace B. Hopper");
    }

    @Test
    @DisplayName("FAILS: Save is clicked before the email is filled (validation)")
    void failsOnValidation(UnifiedPage page) {
        page.step("Fill the profile", () -> {
            page.navigate(ProfileView.class);
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Margaret");
        });
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Margaret");
    }

    @Test
    @DisplayName("FAILS: a Backend Step that finds nothing stored")
    void failsInBackendStep(UnifiedPage page) {
        page.navigate(PeopleView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Ada Lovelace").click();
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Ada Lovelace");
        page.backendStep("Ada is stored twice", () -> {
            throw new AssertionError("expected 2 rows for 'Ada Lovelace', found 1");
        });
    }
}
