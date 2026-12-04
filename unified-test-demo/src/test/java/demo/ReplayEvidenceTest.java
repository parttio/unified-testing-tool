package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

/**
 * A Replay keeps every kind of evidence of its scenario (ADR 0026), in its own directory, linked from its own
 * {@code report.html}: on every Testing Tool a snapshot and the Findable View after every User Step and the
 * application's DEBUG lines; on Playwright also its trace, its network requests and every console message. What a
 * Testing Tool can't give, the report says it left out.
 */
class ReplayEvidenceTest {

    /** Replayed by the test below; tagged so Surefire doesn't run it on its own. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class Replayed {
        @Test
        @DisplayName("The user saves a draft and loads a chart, both of which go wrong behind their back")
        void savesADraftAndLoadsAChart(UnifiedPage page) {
            page.navigate(DraftErrorsView.class);
            page.find(UnifiedButton.class).withText("Save draft").click();
            page.find(UnifiedButton.class).withText("Load chart").click();
        }
    }

    @Test
    void aReplayKeepsEveryKindOfEvidenceTheTestingToolCanGiveAndSaysWhatItLeftOut(@TempDir Path dir)
            throws Exception {
        TestingTool tool = TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless"));
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(Replayed.class))
                .configurationParameter("vaadin.testing.tool", tool.name().toLowerCase())
                .configurationParameter("vaadin.testing.evidence-dir", dir.toString())
                // step 9 never comes: the Replay runs to the end without holding
                .configurationParameter("vaadin.testing.replay.step", "9")
                .configurationParameter("vaadin.testing.replay.headless", "true")
                // the settings say no; a Replay keeps them for its scenario whatever they say
                .configurationParameter("vaadin.testing.user-steps.server-log", "off")
                .configurationParameter("vaadin.testing.playwright.trace", "off")
                .build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.execute(request, listener);
        assertEquals(1, listener.getSummary().getTestsSucceededCount(), listener.getSummary().getFailures().toString());

        Path replay = dir.resolve("replay").resolve("ReplayEvidenceTest$Replayed.savesADraftAndLoadsAChart");
        Path scenario = replay.resolve("ReplayEvidenceTest$Replayed").resolve("savesADraftAndLoadsAChart");
        Path steps = scenario.resolve("steps");
        String snapshot = tool.hasRealBrowser() ? ".png" : ".tree.txt";
        for (String n : new String[] {"001", "002", "003"}) {
            assertTrue(Files.exists(steps.resolve(n + snapshot)), n + snapshot);
            assertTrue(Files.readString(steps.resolve(n + ".view.txt")).startsWith("Findable view of “/draft-errors”"),
                    n + ".view.txt");
        }
        String text = Files.readString(scenario.resolve("user-steps.txt"));
        assertTrue(text.contains("· server DEBUG DraftErrorsView: Saving the draft"), text);
        assertTrue(text.contains("⚠ server ERROR DraftErrorsView: Could not save the draft"), text);
        String json = Files.readString(scenario.resolve("user-steps.json"));
        String html = Files.readString(replay.resolve("report.html"));
        assertTrue(html.contains("<h3>Evidence of this Replay</h3>"), html);
        assertTrue(html.contains("href=\"ReplayEvidenceTest$Replayed/savesADraftAndLoadsAChart/steps/003.view.txt\">"
                + "view</a>"), html);
        assertTrue(html.contains("down to DEBUG for <code>demo</code>"), html);

        switch (tool) {
            case PLAYWRIGHT -> {
                assertTrue(Files.size(scenario.resolve("trace.zip")) > 0);
                assertTrue(Files.readString(scenario.resolve("network.txt")).lines()
                        .anyMatch(l -> l.contains("POST") && l.contains("during “click button “Save draft””")),
                        Files.readString(scenario.resolve("network.txt")));
                assertTrue(text.contains("· console INFO: Loading the chart"), text);
                assertTrue(json.contains("\"leftOut\": []"), json);
                assertTrue(html.contains("ReplayEvidenceTest$Replayed/savesADraftAndLoadsAChart/trace.zip"), html);
                assertTrue(html.contains("<a href=\"ReplayEvidenceTest$Replayed/savesADraftAndLoadsAChart/network.txt\">"
                        + "network.txt</a>"), html);
            }
            case SELENIUM -> {
                assertFalse(Files.exists(scenario.resolve("trace.zip")));
                assertTrue(html.contains("<li class=\"left-out\">Playwright's trace: <strong>left out</strong>, "
                        + "Selenium has no trace"), html);
                assertTrue(html.contains("<li class=\"left-out\">Network requests: <strong>left out</strong>, "
                        + "Selenium doesn&#39;t see"), html);
                // Chrome's log, which the Replay's own browser keeps at every level
                assertTrue(text.lines().anyMatch(l -> l.contains("· console INFO: ") && l.contains("Loading the chart")),
                        text);
            }
            case BROWSERLESS -> {
                assertTrue(html.contains("<li class=\"left-out\">Playwright's trace: <strong>left out</strong>, "
                        + "Browserless runs no browser"), html);
                assertTrue(html.contains("<li class=\"left-out\">Network requests: <strong>left out</strong>, "
                        + "Browserless runs no browser"), html);
                assertTrue(html.contains("<li class=\"left-out\">Every browser console message: <strong>left out"
                        + "</strong>, Browserless runs no browser"), html);
            }
            // not in the Parity Check: a vaadin8 run skips it
            case VAADIN_8 -> throw new IllegalStateException("The demo has no Vaadin 8 run");
        }
    }
}
