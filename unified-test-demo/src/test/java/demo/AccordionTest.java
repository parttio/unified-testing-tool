package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.flow.server.VaadinSession;
import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedAccordionPanel;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTemplate;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import demo.template.TripPlanner;
import demo.template.TripPlannerView;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/** An accordion the application opens itself, in a Template, runs the application's listeners (#864). */
@UnifiedSpringBootTest
class AccordionTest {

    private static UnifiedSpan span(UnifiedPage page, String id) {
        return page.find(UnifiedSpan.class).withId(id);
    }

    @Test
    @DisplayName("A panel the application opens in a Template shows its field and tells the application")
    void opensAPanelInATemplate(UnifiedPage page) {
        page.navigate(TripPlannerView.class);

        page.find(UnifiedButton.class).withText("Add a hotel").click();

        assertThat(span(page, "status")).hasText("Open panel: Lodging");
        assertThat(span(page, "travel")).hasText("Travel is hidden");
        UnifiedTemplate planner = page.findTemplate(TripPlanner.class);
        assertThat(planner.find(UnifiedAccordionPanel.class).withSummaryText("Lodging")).isOpen();
        assertThat(planner.find(UnifiedTextField.class).withLabel("Destination")).isHidden();
        planner.find(UnifiedTextField.class).withLabel("Hotel").setValue("Grand");
    }

    @Test
    @DisplayName("A listener that throws doesn't stop the other panel's listener")
    void runsEveryListener(UnifiedPage page) {
        page.navigate(TripPlannerView.class);
        page.find(UnifiedButton.class).withText("Go offline").click();

        page.find(UnifiedButton.class).withText("Add a hotel").click();

        assertThat(span(page, "travel")).hasText("Travel is hidden");
    }

    @Test
    @DisplayName("A dialog opened again starts with the first panel of its accordion open")
    void opensADialogWithAnAccordionAgain(UnifiedPage page) {
        page.navigate(ReusedAccordionView.class);

        for (int i = 0; i < 2; i++) {
            page.find(UnifiedButton.class).withText("Plan a trip").click();
            UnifiedDialog trip = page.find(UnifiedDialog.class).withHeaderTitle("Trip");
            assertThat(trip.find(UnifiedTextField.class).withLabel("Destination")).isVisible();
            assertThat(trip.find(UnifiedTextField.class).withLabel("Hotel")).isHidden();
            trip.find(UnifiedButton.class).withText("Close").click();
            assertThat(trip).doesNotExist();
        }
    }

    @Test
    @DisplayName("An accordion moved in the page opens the panel the application opens with it")
    void opensAPanelOfAMovedAccordion(UnifiedPage page) {
        page.navigate(ReusedAccordionView.class);
        assertThat(page.find(UnifiedTextField.class).withLabel("Adult")).isVisible();

        page.find(UnifiedButton.class).withText("Move the guests").click();

        assertThat(page.find(UnifiedTextField.class).withLabel("Child")).isVisible();
        assertThat(page.find(UnifiedTextField.class).withLabel("Adult")).isHidden();
    }

    /** Run by {@link #theListenersExceptionFailsTheTest}; tagged so Surefire doesn't run it alone. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class Offline {
        @Test
        @DisplayName("The user adds a hotel while the hotels are offline")
        void addsAHotel(UnifiedPage page) {
            page.navigate(TripPlannerView.class);
            page.find(UnifiedButton.class).withText("Go offline").click();
            page.find(UnifiedButton.class).withText("Add a hotel").click();
        }

        @Test
        @DisplayName("The user loads the page again while the hotels are offline")
        void reloads(UnifiedPage page) {
            page.navigate(TripPlannerView.class);
            page.find(UnifiedButton.class).withText("Go offline").click();
            page.reload();
            assertThat(page.find(UnifiedButton.class).withText("Go offline").withTimeout(Duration.ofSeconds(1)))
                    .isVisible();
        }
    }

    /** Run by {@link #aPageLoadedAgainStartsWithoutTheException}. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class OnlineAgain {
        @Test
        @DisplayName("The user loads the page again once the hotels are back online")
        void reloads(UnifiedPage page) {
            page.navigate(TripPlannerView.class);
            page.find(UnifiedButton.class).withText("Go offline").click();
            page.reload();
            UnifiedButton addHotel = page.find(UnifiedButton.class).withText("Add a hotel");
            assertThrows(UnifiedAssertionError.class,
                    () -> assertThat(addHotel.withTimeout(Duration.ofMillis(300))).isVisible());

            VaadinSession.getCurrent().setAttribute("trip-planner-offline", null);
            page.reload();

            assertThat(addHotel.withTimeout(Duration.ofMillis(300))).isVisible();
        }
    }

    @Test
    @DisplayName("On Browserless, a page loaded again doesn't fail for what the page before it threw")
    void aPageLoadedAgainStartsWithoutTheException(@TempDir Path dir) {
        TestExecutionSummary summary = runOnBrowserless(OnlineAgain.class, dir);

        assertEquals(1, summary.getTestsSucceededCount(),
                () -> summary.getFailures().stream().map(f -> String.valueOf(f.getException())).toList().toString());
    }

    @Test
    @DisplayName("On Browserless, the exception of an accordion's listener fails the test, unless it is routed")
    void theListenersExceptionFailsTheTest(@TempDir Path dir) {
        TestExecutionSummary summary = runOnBrowserless(Offline.class, dir);

        assertEquals(2, summary.getTestsFailedCount());
        summary.getFailures().forEach(f -> assertTrue(
                String.valueOf(f.getException()).contains("The hotels are offline"), f.getException().toString()));
    }

    /** With the exceptions of listeners thrown into the test, Browserless's default. */
    private static TestExecutionSummary runOnBrowserless(Class<?> test, Path dir) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(test))
                .configurationParameter("vaadin.testing.tool", "browserless")
                .configurationParameter("vaadin.testing.browserless.route-errors-to-session", "false")
                .configurationParameter("vaadin.testing.evidence-dir", dir.toString())
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        return listener.getSummary();
    }
}
