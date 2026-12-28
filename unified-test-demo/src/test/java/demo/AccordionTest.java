package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedAccordionPanel;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTemplate;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import demo.template.TripPlanner;
import demo.template.TripPlannerView;
import java.nio.file.Path;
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
    }

    @Test
    @DisplayName("On Browserless, the exception of an accordion's listener fails the test, unless it is routed")
    void theListenersExceptionFailsTheTest(@TempDir Path dir) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(Offline.class))
                .configurationParameter("vaadin.testing.tool", "browserless")
                .configurationParameter("vaadin.testing.browserless.route-errors-to-session", "false")
                .configurationParameter("vaadin.testing.evidence-dir", dir.toString())
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        TestExecutionSummary summary = listener.getSummary();

        assertEquals(1, summary.getTestsFailedCount());
        String failure = String.valueOf(summary.getFailures().get(0).getException());
        assertTrue(failure.contains("The hotels are offline"), failure);
    }
}
