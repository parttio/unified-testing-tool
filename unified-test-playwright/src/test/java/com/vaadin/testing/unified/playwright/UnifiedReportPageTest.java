package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.steps.RunSummary;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Unified Report (ADR 0039) as a person opens it: {@code report.html} from a file, in Chromium, with no server
 * and nothing fetched from the network.
 */
class UnifiedReportPageTest {

    /** A failed scenario: a screenshot with its Step Target, a View Diff of 12 changes, and a boxed failure. */
    private static final String CHECKOUT = """
            {
              "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
              "displayName": "A guest pays", "tool": "playwright", "status": "failed",
              "startedAt": "2026-11-20T10:00:00Z", "durationMs": 2000, "stepCount": 2,
              "failure": {
                "type": "java.lang.AssertionError", "message": "no receipt", "stepIndex": "2", "stepNumber": 2,
                "codePath": [], "highlight": {"x": 0.1, "y": 0.25, "width": 0.3, "height": 0.05}
              },
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open",
                 "status": "passed", "durationMs": 10, "snapshot": "steps/001.png",
                 "callSite": {"className": "demo.CheckoutTest", "file": "CheckoutTest.java", "line": 12, "method": "pays"},
                 "highlight": {"x": 0.5, "y": 0.125, "width": 0.25, "height": 0.0625},
                 "assertionStatus": {"status": "partly-asserted", "changes": 12, "asserted": 10},
                 "viewChanges": [%s]},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Pay”", "verb": "click",
                 "status": "failed", "durationMs": 1800, "error": "AssertionError: no receipt",
                 "snapshot": "steps/002.png", "highlight": {"missing": "gone"}}
              ]
            }
            """.formatted(viewChanges());

    /** A passed Browserless scenario whose step's tree marks the component it clicked; its name is markup. */
    private static final String PEOPLE = """
            {
              "schemaVersion": 1, "testClass": "demo.PeopleTest", "testMethod": "edits",
              "displayName": "<b>People</b> are edited", "tool": "browserless", "status": "passed",
              "replay": "mvn test -Dtest='PeopleTest#edits' -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=browserless",
              "startedAt": "2026-11-20T10:00:03Z", "durationMs": 300, "stepCount": 2,
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open",
                 "status": "passed", "durationMs": 10},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click",
                 "status": "passed", "durationMs": 20, "snapshot": "steps/002.tree.txt"}
              ]
            }
            """;

    /** A Replay a person and an AI Agent paired on: its conversation follows its steps. */
    private static final String PAIRED = """
            {
              "schemaVersion": 1, "testClass": "demo.AskTest", "testMethod": "asks",
              "displayName": "A Replay paired on", "tool": "playwright", "status": "passed",
              "startedAt": "2026-11-20T10:00:05Z", "durationMs": 100, "stepCount": 1,
              "steps": [{"type": "step", "index": "1", "number": 1, "text": "open Ask", "verb": "open",
                         "status": "passed", "durationMs": 10}],
              "replayEvidence": {"driver": "agent", "handActionsBefore": ["1"], "conversation": [
                {"at": "2026-12-08T10:00:00Z", "from": "agent", "kind": "note", "text": "Save <never> enables"},
                {"at": "2026-12-08T10:00:05Z", "from": "person", "kind": "hands", "text": "1"},
                {"at": "2026-12-08T10:00:09Z", "from": "person", "kind": "driver", "text": "agent"},
                {"at": "2026-12-08T10:00:12Z", "from": "agent", "kind": "command", "text": "step"}]}
            }
            """;

    /** A scenario recorded on video: its steps start at 0, 0.6 and 1.2 s, the second with its target's box. */
    private static final String RECORDED = """
            {
              "schemaVersion": 1, "testClass": "demo.VideoTest", "testMethod": "plays",
              "displayName": "A recorded scenario", "tool": "playwright", "status": "passed",
              "startedAt": "2026-11-20T10:00:06Z", "durationMs": 2000, "stepCount": 3,
              "video": {"file": "video.webm"},
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open Video", "verb": "open",
                 "status": "passed", "durationMs": 10, "video": {"startMs": 0}},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Go”", "verb": "click",
                 "status": "passed", "durationMs": 10,
                 "video": {"startMs": 600, "box": {"x": 0.25, "y": 0.5, "width": 0.5, "height": 0.25}}},
                {"type": "step", "index": "3", "number": 3, "text": "see text “Gone”", "verb": "see",
                 "status": "passed", "durationMs": 10, "video": {"startMs": 1200}}
              ]
            }
            """;

    private static String viewChanges() {
        List<String> changes = new ArrayList<>();
        changes.add("{\"text\": \"+ Notification “Paid”\", \"noAssertion\": true,"
                + " \"suggestion\": \"see(notification(\\\"Paid\\\"))\"}");
        for (int i = 2; i <= 12; i++) {
            changes.add("{\"text\": \"text field “Line " + i + "” = " + i + "\"}");
        }
        return String.join(", ", changes);
    }

    private static Playwright playwright;
    private static Browser browser;
    private static Path recording;
    private Page page;
    private Path report;
    private final List<String> problems = new ArrayList<>();

    @BeforeAll
    static void launch() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
        // a real recording, as Playwright writes it for a Video Walkthrough: red for a second, then blue. Playwright
        // records a frame only when the page changes, so a counter keeps it changing to the end: a still page would
        // end the video at its last change, about a second in
        com.microsoft.playwright.BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                .setRecordVideoDir(Path.of("target/unified-report-video")).setRecordVideoSize(320, 180));
        Page recorded = context.newPage();
        recorded.setContent("<body style='margin:0;background:red'><p id=t style='color:white'></p><script>"
                + "setTimeout(() => document.body.style.background = 'blue', 1000);"
                + "let n = 0; setInterval(() => document.getElementById('t').textContent = ++n, 100)</script>");
        recorded.waitForTimeout(2500);
        context.close();
        recording = recorded.video().path();
    }

    @AfterAll
    static void close() {
        playwright.close();
    }

    @BeforeEach
    void write(@TempDir Path evidence) throws Exception {
        ScenarioResult checkout = scenario(evidence, "CheckoutTest/pays", CHECKOUT);
        png(evidence.resolve("CheckoutTest/pays/steps/001.png"));
        png(evidence.resolve("CheckoutTest/pays/steps/002.png"));
        png(evidence.resolve("CheckoutTest/pays/failure.png"));
        ScenarioResult people = scenario(evidence, "PeopleTest/edits", PEOPLE);
        Files.writeString(evidence.resolve("PeopleTest/edits/steps/002.tree.txt"), """
                Location: /people

                └── VerticalLayout[]
                    ├── TextField[label='Name', value='Ann']
                    └── Button[text='Save']  ← this step
                """);
        ScenarioResult paired = scenario(evidence, "AskTest/asks", PAIRED);
        ScenarioResult video = scenario(evidence, "VideoTest/plays", RECORDED);
        Files.copy(recording, evidence.resolve("VideoTest/plays/video.webm"));
        List<ScenarioResult> scenarios = List.of(checkout, people, paired, video);
        String json = new RunSummaryJson(new RunSummary("Playwright", scenarios, 0, null),
                s -> s == checkout ? List.of("CheckoutTest/pays/failure.png") : List.of()).json();
        UnifiedReport.write(evidence, json, scenarios);
        report = evidence.resolve(UnifiedReport.FILE);

        page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1400, 900));
        page.onConsoleMessage(m -> {
            if ("error".equals(m.type())) {
                problems.add("console: " + m.text());
            }
        });
        page.onPageError(e -> problems.add("page error: " + e));
        page.onRequest(r -> {
            if (!r.url().startsWith("file:") && !r.url().startsWith("data:")) {
                problems.add("request: " + r.url());
            }
        });
    }

    @AfterEach
    void noErrorsAndNothingFromTheNetwork() {
        assertEquals(List.of(), problems);
    }

    private static ScenarioResult scenario(Path evidence, String dir, String json) throws Exception {
        Path scenarioDir = evidence.resolve(dir);
        Files.createDirectories(scenarioDir.resolve("steps"));
        Files.writeString(scenarioDir.resolve("user-steps.json"), json);
        return ScenarioResult.parse(json, scenarioDir.toString().replace('\\', '/') + "/");
    }

    private static void png(Path file) throws Exception {
        ImageIO.write(new BufferedImage(800, 480, BufferedImage.TYPE_INT_RGB), "png", file.toFile());
    }

    private void open(String hash) {
        page.navigate(report.toUri() + hash);
        page.locator("#app:not([hidden])").waitFor();
    }

    @Test
    void theRunOpensOnItsFailedScenariosAndTheSearchFindsAStepInAnother() {
        open("");
        assertTrue(page.locator("#side").textContent().contains("1 failed"));
        assertEquals("Failed", page.locator("h2.view-title").textContent());
        Locator cells = page.locator("vaadin-grid-cell-content");
        assertTrue(cells.filter(new Locator.FilterOptions().setHasText("A guest pays")).count() > 0);

        open("#view=all");
        page.locator("#search input").fill("save");
        Locator row = cells.filter(new Locator.FilterOptions().setHasText("are edited"));
        row.first().waitFor();
        assertTrue(row.first().textContent().contains("step 2: click button “Save”"), row.first().textContent());
        assertEquals("1 of 4", page.locator("#count").textContent());
        assertTrue(page.url().endsWith("#view=all&q=save"), page.url());
    }

    @Test
    void aFailedScenarioOpensOnItsFailedStepWithTheFailureScreenshotBoxed() {
        open("#scenario=CheckoutTest/pays/");
        assertTrue(page.locator("#side .failure").textContent().contains("no receipt"));
        assertEquals("2", page.locator("#steps .sstep.sel").getAttribute("data-i"));
        Locator shot = page.locator("main a.shot");
        assertTrue(shot.locator("img").getAttribute("src").endsWith("CheckoutTest/pays/failure.png"));
        assertBoxAt(shot, 0.1, 0.25, 0.3, 0.05);

        page.keyboard().press("Escape");
        page.locator("h2.view-title").waitFor();
        assertFalse(page.url().contains("scenario="), page.url());
    }

    @Test
    void arrowsMoveBetweenStepsAndAStepShowsItsTargetAndWhatItChanged() {
        open("#scenario=CheckoutTest/pays/");
        page.keyboard().press("ArrowUp");
        assertEquals("1", page.locator("#steps .sstep.sel").getAttribute("data-i"));
        assertTrue(page.url().endsWith("&step=1"), page.url());
        assertBoxAt(page.locator("main a.shot"), 0.5, 0.125, 0.25, 0.0625);

        Locator changes = page.locator("main vaadin-details[data-id=changes]");
        assertTrue(changes.textContent().contains("12 changes · ⚠ Partly asserted (10/12)"), changes.textContent());
        Locator lines = changes.locator("ul.changes > li");
        assertEquals(11, lines.count(), "ten changes, then how many more");
        assertEquals("… 2 more", lines.nth(10).textContent().strip());
        Locator first = lines.first();
        assertTrue(first.textContent().contains("No assertion"));
        assertTrue(first.locator(".suggest").textContent().contains("see(notification(\"Paid\")) after CheckoutTest.java:12"),
                first.textContent());
        assertEquals("see(notification(\"Paid\"))", first.locator("vaadin-button.copy").getAttribute("data-copy"));
        assertFalse(lines.nth(1).textContent().contains("No assertion"));

        page.keyboard().press("ArrowDown");
        assertEquals("2", page.locator("#steps .sstep.sel").getAttribute("data-i"));
    }

    @Test
    void aBrowserlessStepShowsItsTreeWithTheComponentItActedOnAndNamesAreText() {
        open("#view=all&scenario=PeopleTest/edits/&step=2");
        Locator target = page.locator("main .tree .target");
        target.first().waitFor();
        assertTrue(target.first().textContent().contains("Button"), target.first().textContent());
        assertTrue(target.first().textContent().contains("this step"));
        assertTrue(page.locator("main .tree").textContent().contains("Ann"));
        assertTrue(page.locator("main").textContent().contains("Location: /people"));

        assertTrue(page.locator("#side h2.side-title").textContent().contains("<b>People</b> are edited"));
        assertEquals(0, page.locator("#side h2.side-title b").count(), "a name is never markup");
    }

    @Test
    void aScenarioWithAReplayLineCanBeRunAgainWithTheEvidenceItLacks() {
        open("#view=all&scenario=PeopleTest/edits/");
        Locator again = page.locator("#run-again");
        // it kept a tree after a step: the video and the trace are offered, which run on Playwright
        assertEquals(List.of("a Video Walkthrough", "Playwright's trace"), again.locator("option").allTextContents());
        assertTrue(again.locator(".hint").textContent().startsWith("runs on Playwright, not Browserless"),
                again.locator(".hint").textContent());

        again.locator("select").selectOption("Playwright's trace");
        again.locator("vaadin-button").click();
        Locator line = again.locator(".again-line code");
        line.waitFor();
        assertEquals("mvn test -Dtest='PeopleTest#edits' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.playwright.trace=on", line.textContent());

        open("#scenario=CheckoutTest/pays/");
        assertEquals(0, page.locator("#run-again").count(), "no Replay line, nothing to run again");
    }

    @Test
    void aPairedReplayShowsItsConversationAfterItsSteps() {
        open("#view=all&scenario=AskTest/asks/");
        Locator said = page.locator("#side ol.said > li");
        assertEquals(4, said.count());
        assertTrue(page.locator("#side").textContent().contains("The AI Agent drove last."));
        assertTrue(said.nth(0).textContent().contains("AI Agent Save <never> enables"), said.nth(0).textContent());
        assertTrue(said.nth(1).textContent().contains("Person used the page by hand before step 1"));
        assertTrue(said.nth(2).textContent().contains("Person let the AI Agent drive"));
        assertTrue(said.nth(3).textContent().contains("AI Agent ran step"));
        assertTrue(page.locator(".replay-evidence").textContent().contains("conversation.json"));
    }

    @Test
    void aRecordedScenarioPlaysItsVideoFromDiskWithItsStepsAsChapters() {
        open("");
        assertTrue(page.locator("#side vaadin-side-nav-item[data-view=video]").textContent().contains("Video Walkthroughs"));

        open("#view=video&scenario=VideoTest/plays/");
        Locator player = page.locator("main vaadin-details[data-id=video] .player");
        player.waitFor();
        assertEquals("video", page.locator("main vaadin-details").first().getAttribute("data-id"), "the video comes first");
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", player.locator("video").elementHandle());

        // picking a step seeks the video to where it starts
        page.locator("#steps .sstep[data-i='3']").click();
        page.waitForFunction("v => Math.abs(v.currentTime - 1.2) < 0.05", player.locator("video").elementHandle());
        assertTrue(page.locator("main .player .caption").textContent().contains("see text “Gone”"));

        // the video's position picks the step, which shows its target on the video
        player.locator("video").evaluate("v => { v.currentTime = 0.8; }");
        page.waitForFunction("() => document.querySelector('#steps .sstep.sel').dataset.i === '2'");
        assertTrue(page.url().contains("&step=2"), page.url());
        Locator caption = page.locator("main .player .caption");
        assertTrue(caption.textContent().contains("click button “Go”"), caption.textContent());
        BoundingBox video = player.locator("video").boundingBox();
        BoundingBox box = player.locator(".target").boundingBox();
        assertEquals(video.x + 0.25 * video.width, box.x, 1.5);
        assertEquals(video.y + 0.5 * video.height, box.y, 1.5);
        assertEquals(0.5 * video.width, box.width, 1.5);

        page.keyboard().press("h");
        assertFalse(player.locator(".target").isVisible(), "h hides the Step Target");

        // played, it goes through the steps, holding on each, and the step list follows
        page.locator("#steps .sstep[data-i='1']").click();
        player.locator("button.hold-ms[data-ms='800']").click();
        player.locator("vaadin-button.play").click();
        page.waitForFunction("() => document.querySelector('#steps .sstep.sel').dataset.i === '2'");
        assertTrue(player.locator(".hold").isVisible(), "it holds on the step it reached");
        page.waitForFunction("() => document.querySelector('#steps .sstep.sel').dataset.i === '3'",
                null, new Page.WaitForFunctionOptions().setTimeout(5000));
        assertTrue(page.locator("main .player video").evaluate("v => v.isConnected").equals(true));
        assertEquals(0, page.locator("a[href*='walkthrough.html']").count());
    }

    /** The box sits at these fractions of its screenshot, give or take a pixel. */
    private static void assertBoxAt(Locator shot, double x, double y, double width, double height) {
        shot.locator("img").waitFor();
        shot.page().waitForFunction("img => img.complete && img.naturalWidth > 0", shot.locator("img").elementHandle());
        BoundingBox image = shot.locator("img").boundingBox();
        Locator target = shot.locator(".target");
        target.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        BoundingBox box = target.boundingBox();
        assertEquals(image.x + x * image.width, box.x, 1.5, "left");
        assertEquals(image.y + y * image.height, box.y, 1.5, "top");
        assertEquals(width * image.width, box.width, 1.5, "width");
        assertEquals(height * image.height, box.height, 1.5, "height");
    }
}
