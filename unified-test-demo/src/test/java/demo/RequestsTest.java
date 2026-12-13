package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Where the browser sends its requests: an application that works offline asks for nothing elsewhere (#1131). */
@UnifiedSpringBootTest
@RequiresBrowser
class RequestsTest {

    // --8<-- [start:noRequestOutsideTheApplication]
    @Test
    @DisplayName("The partner page asks for nothing outside the application")
    void asksForNothingOutsideTheApplication(UnifiedPage page) {
        page.navigate(PartnerView.class);

        assertThat(page.find(UnifiedParagraph.class).withText("We work with a partner.")).isVisible();
        assertThat(page).hasNoRequestsOutside();
    }
    // --8<-- [end:noRequestOutsideTheApplication]

    @Test
    @DisplayName("Showing the partner's logo from its CDN is a request outside the application")
    void aLogoFromACdnIsARequestOutsideTheApplication(UnifiedPage page) {
        page.navigate(PartnerView.class);

        page.find(UnifiedButton.class).withText("Show the partner logo").click();

        assertThat(page.find(UnifiedParagraph.class).withText("Our partner's logo is shown.")).isVisible();
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page).hasNoRequestsOutside());
        assertTrue(failure.getMessage().contains("1: " + PartnerView.LOGO), failure.getMessage());
    }

    // --8<-- [start:noRequestOutsideTheApplicationAndItsCdn]
    @Test
    @DisplayName("The partner's logo comes from the partner's CDN and nowhere else")
    void asksForNothingOutsideTheApplicationAndThePartnersCdn(UnifiedPage page) {
        page.navigate(PartnerView.class);

        page.find(UnifiedButton.class).withText("Show the partner logo").click();

        assertThat(page.find(UnifiedParagraph.class).withText("Our partner's logo is shown.")).isVisible();
        assertThat(page).hasNoRequestsOutside("https://cdn.example.com/");
    }
    // --8<-- [end:noRequestOutsideTheApplicationAndItsCdn]
}
