package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.browserless.BrowserlessTestConfig;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// --8<-- [start:registersAHandler]
@UnifiedSpringBootTest
@BrowserlessTestConfig(javaScriptHandlers = BrowserAddress.class)
class ShareViewTest {

    @Test
    @DisplayName("Sharing a page shows its path")
    void sharesThePage(UnifiedPage page) {
        page.navigate(ShareView.class);
        page.find(UnifiedButton.class).withText("Share").click();
        assertThat(page.find(UnifiedSpan.class).withText("Shared /share")).isVisible();
    }
}
// --8<-- [end:registersAHandler]
