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
        // the Unified Report reads the Replay's evidence from its summary.json and user-steps.json (ADR 0039)
        assertTrue(Files.exists(replay.resolve("report.html")));
        String summary = Files.readString(replay.resolve("summary.json"));
        assertTrue(json.contains("\"view\": \"steps/003.view.txt\""), json);
        assertTrue(json.replaceAll("\\s+", "").contains("\"debugPackages\":[\"demo\"]"), json);
        switch (tool) {
            case PLAYWRIGHT -> {
                assertTrue(Files.size(scenario.resolve("trace.zip")) > 0);
                assertTrue(Files.readString(scenario.resolve("network.txt")).lines()
                        .anyMatch(l -> l.contains("POST") && l.contains("during “click button “Save draft””")),
                        Files.readString(scenario.resolve("network.txt")));
                assertTrue(text.contains("· console INFO: Loading the chart"), text);
                assertTrue(json.contains("\"leftOut\": []"), json);
                assertTrue(summary.contains("\"trace\": \"ReplayEvidenceTest$Replayed/savesADraftAndLoadsAChart/trace.zip\""),
                        summary);
                assertTrue(summary.contains(
                        "\"network\": \"ReplayEvidenceTest$Replayed/savesADraftAndLoadsAChart/network.txt\""), summary);
            }
            case SELENIUM -> {
                assertFalse(Files.exists(scenario.resolve("trace.zip")));
                assertLeftOut(json, "trace", "Selenium has no trace");
                assertLeftOut(json, "network", "Selenium doesn't see");
                // Chrome's log, which the Replay's own browser keeps at every level
                assertTrue(text.lines().anyMatch(l -> l.contains("· console INFO: ") && l.contains("Loading the chart")),
                        text);
            }
            case BROWSERLESS -> {
                assertLeftOut(json, "trace", "Browserless runs no browser");
                assertLeftOut(json, "network", "Browserless runs no browser");
                assertLeftOut(json, "console", "Browserless runs no browser");
            }
            // not in the Parity Check: a vaadin8 run skips it
            case VAADIN_8 -> throw new IllegalStateException("The demo has no Vaadin 8 run");
        }
    }

    /** The Replay's user-steps.json says it left this kind of evidence out, and why. */
    private static void assertLeftOut(String json, String evidence, String why) {
        assertTrue(java.util.regex.Pattern.compile("\\{\\s*\"evidence\": \"" + evidence + "\",\\s*\"why\": \""
                + java.util.regex.Pattern.quote(why)).matcher(json).find(), evidence + ": " + json);
    }
}
