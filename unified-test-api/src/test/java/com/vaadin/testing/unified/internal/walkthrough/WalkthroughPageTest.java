package com.vaadin.testing.unified.internal.walkthrough;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Video Walkthrough page written beside the report (ADR 0036). */
class WalkthroughPageTest {

    @TempDir
    Path evidence;

    private static ScenarioResult scenario(String method, String status, Map<String, Object> video) {
        return new ScenarioResult("demo.CheckoutTest", method, "pays \"by card\"", "playwright", status, Instant.EPOCH,
                0, null, List.of(), 0, "target/unified-evidence/CheckoutTest/" + method, null, false, "chromium",
                null, null, null, List.of(), false, video, false);
    }

    @Test
    void listsTheScenariosThatAskedForAVideoWithTheirVideoOrWhyThereIsNone() throws Exception {
        boolean playable = WalkthroughPage.write(evidence, List.of(
                scenario("pays", "passed", Map.of("file", "video.webm")),
                scenario("refunds", "failed", Map.of("missing", "Video Walkthrough needs Playwright")),
                scenario("browses", "passed", null)));

        assertTrue(playable);
        assertTrue(Files.readString(evidence.resolve(WalkthroughPage.FILE)).contains("<walkthrough-app>"));
        for (String asset : WalkthroughPage.ASSETS) {
            assertTrue(Files.size(evidence.resolve(asset)) > 0, asset);
        }
        assertEquals("""
                {"scenarios": [
                  {"dir": "CheckoutTest/pays/", "displayName": "pays \\"by card\\"", "testClass": "demo.CheckoutTest", \
                "testMethod": "pays", "status": "passed", "video": "video.webm"},
                  {"dir": "CheckoutTest/refunds/", "displayName": "pays \\"by card\\"", "testClass": "demo.CheckoutTest", \
                "testMethod": "refunds", "status": "failed", "missing": "Video Walkthrough needs Playwright"}
                ]}
                """, Files.readString(evidence.resolve(WalkthroughPage.INDEX)));
        assertTrue(WalkthroughPage.hasVideo(evidence));
    }

    @Test
    void aRunWhereNoneWasRecordedHasNothingToServe() throws Exception {
        assertFalse(WalkthroughPage.write(evidence, List.of(
                scenario("refunds", "passed", Map.of("missing", "selenium can't record one")))));
        assertTrue(Files.exists(evidence.resolve(WalkthroughPage.FILE)), "the page still says why");
        assertFalse(WalkthroughPage.hasVideo(evidence));
    }

    @Test
    void aRunThatAskedForNoneRemovesAnEarlierRunsPage() throws Exception {
        WalkthroughPage.write(evidence, List.of(scenario("pays", "passed", Map.of("file", "video.webm"))));

        assertFalse(WalkthroughPage.write(evidence, List.of(scenario("pays", "passed", null))));

        assertFalse(Files.exists(evidence.resolve(WalkthroughPage.FILE)));
        assertFalse(Files.exists(evidence.resolve(WalkthroughPage.INDEX)));
        for (String asset : WalkthroughPage.ASSETS) {
            assertFalse(Files.exists(evidence.resolve(asset)), asset);
        }
        assertFalse(WalkthroughPage.hasVideo(evidence));
    }
}
