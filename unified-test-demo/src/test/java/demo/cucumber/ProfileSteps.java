package demo.cucumber;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import demo.ProfileView;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

// --8<-- [start:steps]
public class ProfileSteps {

    private final UnifiedHooks unified;

    public ProfileSteps(UnifiedHooks unified) {
        this.unified = unified;
    }

    @Given("I am on the profile page")
    public void open() {
        unified.page().navigate(ProfileView.class);
    }

    @When("I save the name {string} and the email {string}")
    public void save(String name, String email) {
        unified.page().find(UnifiedTextField.class).withLabel("Name").setValue(name);
        unified.page().find(UnifiedTextField.class).withLabel("Email").setValue(email);
        unified.page().find(UnifiedButton.class).withText("Save").click();
    }

    @Then("I see {string}")
    public void see(String text) {
        assertThat(unified.page().find(UnifiedNotification.class)).isOpen().hasText(text);
    }
    // --8<-- [end:steps]

    @Then("the email is marked {string}")
    public void emailIsMarked(String message) {
        assertThat(unified.page().find(UnifiedTextField.class).withLabel("Email")).isInvalid().hasErrorMessage(message);
    }

    @When("I click {string}")
    public void click(String text) {
        unified.page().find(UnifiedButton.class).withText(text).click();
    }

    @When("something else goes wrong")
    public void somethingElseGoesWrong() {
        throw new IllegalStateException("not the page's fault");
    }
}
