package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.component.UnifiedSideNav;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A Wrapper's own text filters and checks match what the user reads, with whitespace normalised, as {@code withText}
 * does; the getters return the text as the application set it (#707).
 */
@UnifiedSpringBootTest
class PaddedTextsTest {

    @Test
    @DisplayName("A dialog titled \" Edit  customer \" is found and checked as \"Edit customer\"")
    void dialogHeaderTitle(UnifiedPage page) {
        page.navigate(PaddedTextsView.class);
        page.find(UnifiedButton.class).withText("Edit customer").click();

        UnifiedDialog dialog = page.find(UnifiedDialog.class).withHeaderTitle("Edit customer");

        assertThat(dialog).isOpen().hasHeaderTitle("Edit customer");
        assertEquals(" Edit  customer ", dialog.getHeaderTitle());
    }

    @Test
    @DisplayName("A login overlay titled \" Bakery  staff \" is found and checked as \"Bakery staff\"")
    void loginTitle(UnifiedPage page) {
        page.navigate(PaddedSignInView.class);

        UnifiedLogin login = page.find(UnifiedLogin.class).withTitle("Bakery staff");

        assertThat(login).isOpen().hasTitle("Bakery staff");
        assertEquals(" Bakery  staff ", login.getTitle());
    }

    @Test
    @DisplayName("Details summarised \" Shipping  address \" are found and checked as \"Shipping address\"")
    void detailsSummaryText(UnifiedPage page) {
        page.navigate(PaddedTextsView.class);

        UnifiedDetails shipping = page.find(UnifiedDetails.class).withSummaryText("Shipping address");

        assertThat(shipping).isClosed().hasSummaryText("Shipping address");
    }

    @Test
    @DisplayName("A side nav labelled \" Admin  tools \" is found as \"Admin tools\"")
    void sideNavLabel(UnifiedPage page) {
        page.navigate(PaddedTextsView.class);

        UnifiedSideNav admin = page.find(UnifiedSideNav.class).withLabel("Admin tools");

        assertThat(admin).hasItems("Users");
    }

    @Test
    @DisplayName("A field labelled \" Company  name \" is found and checked as \"Company name\"")
    void fieldLabel(UnifiedPage page) {
        page.navigate(PaddedTextsView.class);

        UnifiedTextField company = page.find(UnifiedTextField.class).withLabel("Company name");

        assertThat(company).hasLabel("Company name");
        assertEquals(" Company  name ", company.getLabel());
    }

    @Test
    @DisplayName("A checkbox labelled \" Send  invoice \" is found and checked as \"Send invoice\"")
    void checkboxLabel(UnifiedPage page) {
        page.navigate(PaddedTextsView.class);

        UnifiedCheckbox invoice = page.find(UnifiedCheckbox.class).withLabel("Send invoice");

        assertThat(invoice).isNotChecked().hasLabel("Send invoice");
    }

    @Test
    @DisplayName("A lookup that misses \" Company  name \" suggests the label as the user reads it")
    void aFailureSuggestsTheNormalisedText(UnifiedPage page) {
        page.navigate(PaddedTextsView.class);
        UnifiedTextField company = page.find(UnifiedTextField.class).withLabel("Compnay name")
                .withTimeout(Duration.ofMillis(200));

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class, () -> company.setValue("Vaadin"));

        assertTrue(failure.getMessage().contains("Did you mean  find(UnifiedTextField.class).withLabel(\"Company name\")"),
                failure.getMessage());
    }
}
