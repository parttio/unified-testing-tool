package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.browserless.BrowserlessTestConfig;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * A view that waits for an answer from the browser (#1226): Vaadin's {@code @BrowserlessTestConfig} gives it on
 * Browserless, a browser gives its own, and without one the failure names the waiting call. Needs Browserless Test
 * 25.4: the {@code oldest-vaadin} profile leaves this class, {@link ShareViewTest} and {@link BrowserAddress} out.
 */
class JavaScriptAnswersTest {

    @Nested
    @UnifiedSpringBootTest
    @BrowserlessTestConfig(javaScriptHandlers = BrowserAddress.class)
    class Registered {

        @Test
        @DisplayName("A second window's calls are answered too")
        void inASecondWindow(UnifiedPage page) {
            UnifiedPage second = page.openWindow();
            second.navigate(ShareView.class);
            second.find(UnifiedButton.class).withText("Share").click();
            assertThat(second.find(UnifiedSpan.class).withText("Shared /share")).isVisible();
        }

        @Test
        @RequiresTestingTool(TestingTool.BROWSERLESS)
        @DisplayName("A failure names no call that was answered")
        void anAnsweredCallIsNotNamed(UnifiedPage page) {
            page.navigate(ShareView.class);
            page.find(UnifiedButton.class).withText("Share").click();
            assertEquals(List.of(), waitingLines(page));
        }
    }

    @Nested
    @UnifiedSpringBootTest
    @RequiresTestingTool(TestingTool.BROWSERLESS)
    class NotRegistered {

        @Test
        @DisplayName("A failure names the call the view waits for, once however often it was sent")
        void namesTheWaitingCall(UnifiedPage page) {
            page.navigate(ShareView.class);
            page.find(UnifiedButton.class).withText("Share").click();
            page.find(UnifiedButton.class).withText("Share").click();
            assertEquals(List.of("  Waiting       for the browser's answer to “return window.location.href”."
                    + " Browserless runs no JavaScript: answer it with a JavaScriptHandler in @BrowserlessTestConfig"), waitingLines(page));
        }

        @Test
        @DisplayName("A failure names a component's script as the application wrote it, without Flow's wrapping")
        void namesAComponentsScript(UnifiedPage page) {
            page.navigate(ShareView.class);
            page.find(UnifiedButton.class).withText("Title").click();
            assertEquals(List.of("  Waiting       for the browser's answer to “return this.ownerDocument.title”."
                    + " Browserless runs no JavaScript: answer it with a JavaScriptHandler in @BrowserlessTestConfig"),
                    waitingLines(page));
        }

        @Test
        @DisplayName("A failure doesn't name a component's call once the user left its view")
        void notAViewTheUserLeft(UnifiedPage page) {
            page.navigate(ShareView.class);
            page.find(UnifiedButton.class).withText("Title").click();
            page.unwrap(BrowserlessUIContext.class).getUI().navigate(WelcomeView.class);
            assertEquals(List.of(), waitingLines(page));
        }

        @Test
        @DisplayName("A failure has no such line when nothing waits")
        void nothingWaits(UnifiedPage page) {
            page.navigate(ShareView.class);
            assertEquals(List.of(), waitingLines(page));
        }

        @Test
        @BrowserlessTestConfig(javaScriptHandlers = BrowserAddress.class)
        @DisplayName("A handler registered on the test method answers")
        void onTheMethod(UnifiedPage page) {
            page.navigate(ShareView.class);
            page.find(UnifiedButton.class).withText("Share").click();
            assertThat(page.find(UnifiedSpan.class).withText("Shared /share")).isVisible();
        }
    }

    private static List<String> waitingLines(UnifiedPage page) {
        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedSpan.class).withText("Not there")
                        .withTimeout(Duration.ofMillis(100))).isVisible());
        return failure.getMessage().lines().filter(l -> l.strip().startsWith("Waiting")).toList();
    }
}
