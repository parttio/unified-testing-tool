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
import com.vaadin.testing.unified.internal.steps.ReplayReport;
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
              "displayName": "A video plays", "tool": "playwright", "status": "passed",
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

    /**
     * A failed lookup with a Did you mean, recorded on video: the guided report offers its decision, and plays the
     * video with the failing step as a red chapter.
     */
    private static final String SIGN_UP = """
            {
              "schemaVersion": 1, "testClass": "demo.SignUpTest", "testMethod": "typesEmail",
              "displayName": "A visitor signs up", "tool": "playwright", "status": "failed",
              "startedAt": "2026-11-20T10:00:08Z", "durationMs": 2000, "stepCount": 2,
              "video": {"file": "video.webm"},
              "failure": {
                "type": "com.vaadin.testing.unified.UnifiedAssertionError", "message": "no field",
                "stepIndex": "2", "stepNumber": 2, "codePath": [],
                "expected": "exactly one text field with label “E-mail”", "found": "none",
                "nearMisses": ["text field “Email”"],
                "lookup": "find(UnifiedTextField.class).withLabel(\\"E-mail\\")",
                "suggestion": "find(UnifiedTextField.class).withLabel(\\"Email\\")",
                "evidence": ["failure.view.txt"],
                "replay": "mvn test -Dtest='SignUpTest#typesEmail' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright"
              },
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open Sign Up", "verb": "open",
                 "status": "passed", "durationMs": 10, "video": {"startMs": 0}},
                {"type": "step", "index": "2", "number": 2, "text": "fill text field “E-mail” with “ann@example.com”",
                 "verb": "fill", "status": "failed", "durationMs": 1800,
                 "video": {"startMs": 600, "box": {"x": 0.25, "y": 0.5, "width": 0.5, "height": 0.25}}}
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
    private Path evidence;
    private List<ScenarioResult> scenarios;
    private final List<String> errors = new ArrayList<>();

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
        ScenarioResult signUp = scenario(evidence, "SignUpTest/typesEmail", SIGN_UP);
        Files.copy(recording, evidence.resolve("SignUpTest/typesEmail/video.webm"));
        Files.writeString(evidence.resolve("SignUpTest/typesEmail/failure.view.txt"), """
                Findable view of “/sign-up” on playwright (chromium) at Viewport 1280 × 720: 2 components
                text field “Email”   page.find(UnifiedTextField.class).withLabel("Email")
                button “Sign up”     page.find(UnifiedButton.class).withText("Sign up")
                """);
        scenarios = List.of(checkout, people, paired, video, signUp);
        this.evidence = evidence;
        String json = new RunSummaryJson(new RunSummary("Playwright", scenarios, 0, null),
                s -> s == checkout ? List.of("CheckoutTest/pays/failure.png") : List.of()).json();
        UnifiedReport.write(evidence, json, scenarios);
        report = evidence.resolve(UnifiedReport.FILE);

        // screenshots for a review (-Dshots=<dir>) at twice the pixels
        page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1400, 900)
                .setDeviceScaleFactor(System.getProperty("shots") != null ? 2 : 1));
        page.onConsoleMessage(m -> {
            if ("error".equals(m.type())) {
                errors.add("console: " + m.text());
            }
        });
        page.onPageError(e -> errors.add("page error: " + e));
        page.onRequest(r -> {
            if (!r.url().startsWith("file:") && !r.url().startsWith("data:")) {
                errors.add("request: " + r.url());
            }
        });
    }

    @AfterEach
    void noErrorsAndNothingFromTheNetwork() {
        assertEquals(List.of(), errors);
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
    void theRunOpensOnItsToDoListInOrderWithStartOnTheNext() {
        open("");
        // a sentence of what the run found, then how many are done: from disk, the page can't tell
        assertEquals("2 tests fail. 2 things to do, in this order.", page.locator("#headline").innerText());
        assertTrue(page.locator("#progress").innerText().startsWith("0 of 2 done."), page.locator("#progress").innerText());
        assertTrue(page.locator("main .g-experimental").textContent().startsWith("Experimental."),
                "the guided report says it is experimental");

        // the To-dos in order, each a row in words: what to do, its kind, its test and view, why
        Locator rows = page.locator("ol#todos > li");
        assertEquals("list", page.locator("ol#todos").getAttribute("role"));
        assertEquals(2, rows.count());
        assertEquals(List.of("1", "2"), rows.locator("> .g-num").allInnerTexts());
        assertEquals(List.of("1. Fix a failing test", "2. Fix a failing test"), rows.locator(".g-name").allTextContents());
        assertEquals(List.of("Failing test", "Failing test"), rows.locator(".g-kind").allInnerTexts(),
                "a To-do's kind is a word");
        assertEquals("CheckoutTest › pays · on the Checkout view", rows.nth(0).locator(".g-where").innerText());
        assertEquals("Step 2 fails: click button “Pay”", rows.nth(0).locator(".g-reason").innerText());
        assertEquals("SignUpTest › typesEmail · on the Sign Up view", rows.nth(1).locator(".g-where").innerText());
        assertEquals("The test looks for “E-mail”; the page has “Email”", rows.nth(1).locator(".g-reason").innerText());
        // Start on the next only, Open on the others, each named for its To-do
        assertEquals(List.of("Start →", "Open"), rows.locator(".g-go").allInnerTexts());
        assertEquals(1, page.locator("main .g-go.pri").count());
        assertEquals("Start to-do 1: Fix a failing test", rows.nth(0).locator(".g-go").getAttribute("aria-label"));
        assertEquals("Next", rows.nth(0).locator(".g-next").textContent());
        assertEquals(0, rows.nth(1).locator(".g-next").count());
        // no badge says a number or a colour alone
        assertEquals(0, page.locator("main .g-pin").count());

        // Later, folded: the tests that end without a check
        Locator later = page.locator("details#later");
        assertFalse(later.evaluate("d => d.open").equals(true), "Later is folded");
        assertTrue(later.locator("summary").innerText().startsWith("Later: "), later.locator("summary").innerText());
        later.locator("summary").click();
        assertTrue(later.innerText().contains("PeopleTest › edits"), later.innerText());
        // from disk, nothing is done in this session
        assertEquals(0, page.locator("#fixed").count());

        rows.nth(1).locator(".g-go").click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().endsWith("#todo=2"), page.url());
        assertTrue(page.locator(".g-top .g-chip").textContent().contains("fill text field “E-mail”"));

        page.locator("#crumb-back").click();
        page.locator("#headline").waitFor();
        page.locator("main a[data-view-link=all]").click();
        page.locator("h2.view-title").waitFor();
        assertEquals("All tests", page.locator("h2.view-title").textContent());
    }

    @Test
    void theMapOfViewsIsAPageOfItsOwnFromTheToDoList() {
        open("");
        page.locator("#map-link").click();
        page.locator(".g-map").waitFor();
        assertTrue(page.url().endsWith("#view=map"), page.url());
        assertEquals("Where they are in the app", page.locator("h2.view-title").innerText());
        assertEquals(List.of("To do", "Where they are in the app"), crumbs());
        assertEquals("← Back to the To do list", page.locator("#crumb-back").innerText());
        assertEquals("page", page.locator("#rail a[data-item=home]").getAttribute("aria-current"));
        Locator views = page.locator("main .g-view");
        assertEquals(List.of("Checkout 1 To-do", "Sign Up 1 To-do"), views.locator("h3").allInnerTexts().subList(0, 2));
        Locator checkout = views.nth(0).locator(".g-todo");
        assertEquals("1.", checkout.locator(".g-num").innerText());
        assertTrue(checkout.innerText().contains("Fix a failing test"), checkout.innerText());
        assertTrue(checkout.innerText().contains("Step 2 fails: click button “Pay”"), checkout.innerText());
        // the views whose tests pass, folded into one tile
        Locator passing = views.last();
        assertTrue(passing.textContent().contains("other views"), passing.textContent());
        assertTrue(passing.textContent().contains("People"), passing.textContent());
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "home-map.png")).setFullPage(true));
        }

        // a To-do opened from the map goes back to the map
        views.nth(1).locator(".g-todo").click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().endsWith("#todo=2&view=map"), page.url());
        assertEquals(List.of("To do", "Where they are in the app", "2. Fix a failing test"), crumbs());
        page.locator("#crumb-back").click();
        page.locator(".g-map").waitFor();
        page.locator("#crumb-back").click();
        page.locator("#headline").waitFor();
    }

    @Test
    void aRunWithNothingToDoSaysSoClearly() throws Exception {
        List<ScenarioResult> passing = List.of(scenarios.get(3));
        String json = new RunSummaryJson(new RunSummary("Playwright", passing, 0, null), s -> List.of()).json();
        UnifiedReport.write(evidence, json, passing);
        open("");
        assertEquals("No test fails, and there is nothing to do.", page.locator("#headline").innerText());
        assertEquals("✓ Nothing to do. The test passed on Playwright, with nothing to look at.",
                page.locator("#nothing-to-do").innerText().strip());
        assertEquals(0, page.locator("#todos").count());
        assertEquals(0, page.locator("#progress").count(), "no progress without To-dos");
        assertEquals(0, page.locator("#map-link").count(), "no map without To-dos");
        assertEquals("0 left", menuCount("home"));
        assertEquals(0, page.locator("#serve").count(), "no buttons, so no line on what they do opened from a file");
        assertTrue(page.locator("#intro").innerText().contains("What this run asks of you: nothing now."),
                page.locator("#intro").innerText());
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "home-all-passing.png")).setFullPage(true));
        }
    }

    @Test
    void aToDosCoachWalksItsTestThroughUnderstandSeeItFixAndRecheckFromDisk() {
        open("#todo=1");
        Locator card = page.locator(".g-card");
        assertTrue(card.textContent().contains("CheckoutTest › pays checks that A guest pays"), card.textContent());
        assertTrue(card.locator(".g-step-card").textContent().contains("Failed at step 2 of 2"));
        assertTrue(card.locator(".g-step-card .s").textContent().contains("click button “Pay”"));

        assertTrue(page.locator("main .g-experimental").isVisible(), "the coach says it is experimental too");
        // the stages are a wizard's: each with what it is for, the current one marked, those before it seen, not done
        Locator stages = page.locator(".g-stages button");
        assertEquals(List.of("1. Understand", "2. See it", "3. Fix", "4. Recheck"), stages.locator(".g-stage-name").allTextContents());
        assertEquals("What went wrong", stages.first().locator(".g-stage-hint").textContent());
        assertEquals("step", stages.first().getAttribute("aria-current"));

        page.locator("button.pri[data-stage='1']").click();
        assertTrue(page.url().endsWith("#todo=1&stage=1"), page.url());
        assertEquals(List.of("seen", "on", "", ""), stages.evaluateAll("bs => bs.map(b => b.className)"));
        Locator marked = card.locator("ol.steps li.fails");
        assertEquals(1, marked.count());
        assertTrue(marked.textContent().contains("click button “Pay”"), marked.textContent());
        // no video: the page at the failing step is the failure's screenshot, and the Video tab offers to record one
        assertEquals("The page at step 2: screenshot", card.locator("[data-tab=page]").innerText());
        card.locator("[data-tab=page]").click();
        assertTrue(card.locator("a.shot img").getAttribute("src").endsWith("CheckoutTest/pays/failure.png"));
        card.locator("[data-tab=video]").click();
        assertTrue(card.textContent().contains("This run kept no video"), card.textContent());

        page.locator("button.pri[data-stage='2']").click();
        card.locator("button[data-line]").click();
        Locator ask = card.locator(".g-line code");
        ask.waitFor();
        assertTrue(ask.textContent().contains("CheckoutTest#pays"), ask.textContent());
        assertTrue(ask.textContent().contains("change nothing yet"), ask.textContent());

        page.locator("button.pri[data-stage='3']").click();
        card.locator("button[data-line]").click();
        Locator recheck = card.locator(".g-line code");
        recheck.waitFor();
        assertEquals("mvn test -Dtest='CheckoutTest#pays'", recheck.textContent());
        card.locator("[data-next]").click();
        assertTrue(page.url().endsWith("#todo=2"), page.url());

        page.keyboard().press("Escape");
        page.locator("#headline").waitFor();
    }

    @Test
    void anOldProblemLinkStillOpensItsToDo() {
        // #problem=N, before To-do replaced problem (#1080), still opens the To-do with that number
        open("#problem=2&stage=1&tab=page");
        page.locator(".g-coach").waitFor();
        assertTrue(page.locator(".g-top .g-chip").textContent().contains("fill text field “E-mail”"),
                page.locator(".g-top .g-chip").textContent());
        assertEquals("on", page.locator(".g-stages button").nth(1).getAttribute("class"));

        page.locator("button.pri[data-stage='2']").click();
        assertTrue(page.url().endsWith("#todo=2&stage=2"), page.url());
    }

    @Test
    void theGuidedPagesSayToDoAndTestNeverProblemOrScenario() {
        // ADR 0041: a person reads To-do and test; problem and scenario are words of the code
        List<String> pages = new ArrayList<>();
        open("");
        page.locator("#headline").waitFor();
        pages.add("home: " + page.locator("body").innerText());
        Locator kinds = page.locator("main #todos .g-kind");
        assertEquals(List.of("Failing test", "Failing test"), kinds.allInnerTexts(), "a To-do's kind is a word");
        for (int stage = 0; stage < 4; stage++) {
            open("#todo=2&stage=" + stage);
            page.locator(".g-card").waitFor();
            pages.add("To-do 2, stage " + stage + ": " + page.locator("body").innerText());
        }
        open("#view=all");
        page.locator("vaadin-grid-cell-content .g-num").first().waitFor();
        pages.add("all tests: " + page.locator("body").innerText());
        open("#scenario=CheckoutTest/pays/");
        page.locator("#steps").waitFor();
        pages.add("a test: " + page.locator("body").innerText());

        for (String text : pages) {
            String lower = text.toLowerCase(java.util.Locale.ROOT);
            assertFalse(lower.contains("problem"), text);
            assertFalse(lower.contains("scenario"), text);
        }
    }

    @Test
    void aDidYouMeanOffersItsDecisionAndTheVideoMarksTheFailingStep() {
        open("#todo=2&stage=1&tab=view");
        Locator hit = page.locator(".g-tab pre.findable .hit");
        hit.first().waitFor();
        assertEquals(1, hit.count());
        assertTrue(hit.textContent().startsWith("text field “Email”"), hit.textContent());

        page.locator(".g-tabs [data-tab=video]").click();
        Locator chapters = page.locator(".g-chapters button");
        chapters.first().waitFor();
        assertEquals(2, chapters.count());
        assertTrue(chapters.nth(1).getAttribute("class").contains("bad"));
        assertTrue(chapters.nth(1).textContent().contains("fill text field “E-mail” with “ann@example.com”"));
        assertTrue(chapters.nth(1).textContent().contains("failed here"));
        Locator video = page.locator(".g-player video");
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", video.elementHandle());
        assertEquals(1, page.locator(".g-timeline i.bad").count(), "the failing step marked on the timeline");
        chapters.nth(0).click();
        page.waitForFunction("v => v.currentTime < 0.1", video.elementHandle());
        assertTrue(chapters.nth(0).getAttribute("class").contains("on"));
        assertTrue(page.locator(".g-replay").textContent().contains("Replay before step 2"));

        page.locator("button.pri[data-stage='2']").click();
        Locator options = page.locator(".g-option");
        assertEquals(List.of("“Email” is right: change the test", "“E-mail” is right: change the application back"),
                options.allTextContents());
        options.first().click();
        assertTrue(page.locator(".g-card").textContent().contains("ApplyDidYouMean"));
        assertTrue(page.locator(".g-card code.g-cmd").textContent().contains("rewrite.activeRecipes"));
    }

    @Test
    void theSidePanelOnlyBrowsesAndEachTestNamesItsToDoAndTheSearchFindsAStep() {
        // the To-dos are the one way to what needs fixing (#1056): no list of the failed or the passed tests
        open("#view=all");
        assertTrue(page.locator("#run-words").textContent().contains("2 failed"));
        assertEquals("[home, all, video]",
                page.locator("#rail .menu a").evaluateAll("items => items.map(i => i.dataset.item)").toString());
        assertEquals("To-do", page.locator("vaadin-grid-column#c-look").getAttribute("header"));
        Locator cells = page.locator("vaadin-grid-cell-content");
        Locator pays = cells.filter(new Locator.FilterOptions().setHasText("Step 2 fails: click button “Pay”"));
        pays.first().waitFor();
        assertEquals("1.", pays.first().locator(".g-num").textContent(), "the To-do's number, as the To do list has it");
        assertEquals(0, cells.filter(new Locator.FilterOptions().setHasText("partly asserted")).count(),
                "no badges of what the steps left unchecked");

        open("#view=failed");
        page.locator("#headline").waitFor();

        open("#view=all");
        page.locator("#search input").fill("save");
        Locator row = cells.filter(new Locator.FilterOptions().setHasText("are edited"));
        row.first().waitFor();
        assertTrue(row.first().textContent().contains("step 2: click button “Save”"), row.first().textContent());
        assertEquals("1 of 5", page.locator("#count").textContent());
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

        // its To-do, continued in its coach: Understand says what the badges said
        assertTrue(page.locator("#side").isVisible(), "Test details opens with its side panel open");
        Locator in = page.locator("#side .g-in-todos");
        assertEquals("This test is in a To-do:", in.locator("p").innerText());
        assertEquals(1, in.locator("li").count());
        assertTrue(in.locator("li").textContent().contains("Step 2 fails: click button “Pay”"), in.textContent());
        assertFalse(page.locator("#side").textContent().contains("look at"), page.locator("#side").textContent());
        Locator go = in.locator("a[data-continue]");
        assertEquals("Continue this to-do →", go.innerText());
        go.click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().endsWith("#todo=1"), page.url());

        // back where the run opens: its To-dos
        open("#scenario=CheckoutTest/pays/");
        page.keyboard().press("Escape");
        page.locator("#headline").waitFor();
        assertFalse(page.url().contains("scenario="), page.url());
    }

    /** A Replay of CheckoutTest held before step 2, where a person tried two commands, then ended it. */
    private static final String CHECKOUT_REPLAYED = """
            {
              "schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays",
              "displayName": "A guest pays", "tool": "playwright", "browser": "chromium", "status": "failed",
              "startedAt": "2026-11-21T09:40:00Z", "durationMs": 360000, "stepCount": 1,
              "failure": {"type": "com.vaadin.testing.unified.internal.console.Replay$Ended",
                          "message": "Replay ended: ended by the end command", "codePath": [],
                          "replay": "mvn test -Dtest='CheckoutTest#pays' -Dvaadin.testing.replay.step=1"},
              "steps": [
                {"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open",
                 "status": "passed", "durationMs": 10, "snapshot": "steps/001.png"}
              ],
              "replayEvidence": {"driver": "person", "conversation": [
                {"at": "2026-11-21T09:41:00Z", "from": "person", "kind": "command", "text": "describe button \\"Pay\\""},
                {"at": "2026-11-21T09:45:00Z", "from": "person", "kind": "command", "text": "end"}]}
            }
            """;

    /** The Replay's conversation.json: its commands, each with its answer. */
    private static final String CONVERSATION = """
            {"driver": "person", "entries": [
              {"number": 1, "at": "2026-11-21T09:41:00Z", "from": "person", "kind": "command",
               "text": "describe button \\"Pay\\"", "answer": {"ok": true, "answer": "button “Pay”, disabled"}},
              {"number": 2, "at": "2026-11-21T09:45:00Z", "from": "person", "kind": "command", "text": "end",
               "answer": {"ok": true, "answer": "ended"}}]}
            """;

    @Test
    void aReplaysReportIsAPageOfItsToDoInTheShellAndBackReturnsToTheToDo() throws Exception {
        // the Replay's own report, where a local Replay writes it: replay/<Class>.<method>/ beside the run's report
        Path dir = evidence.resolve("replay/CheckoutTest.pays");
        ScenarioResult replayed = scenario(dir, "CheckoutTest/pays", CHECKOUT_REPLAYED);
        png(dir.resolve("CheckoutTest/pays/steps/001.png"));
        Files.writeString(dir.resolve(UnifiedReport.CONVERSATION_FILE), CONVERSATION);
        ReplayReport replay = ReplayReport.of(replayed, ReplayReport.Origin.ofEvidence(CHECKOUT, "../../summary.json",
                "../../report.html"), "2", "visible", new ReplayReport.Held("2", false, "click button “Pay”"));
        String json = new RunSummaryJson(new RunSummary("Playwright", List.of(replayed), 0, null), s -> List.of(),
                java.util.Map.of(), replay).json();
        UnifiedReport.write(dir, json, List.of(replayed));
        page.navigate(dir.resolve(UnifiedReport.FILE).toUri().toString());
        page.locator("#app:not([hidden])").waitFor();

        // the shell of the run it replayed: its words in the top bar, its menu, a breadcrumb to the To-do
        page.locator("#verdict").waitFor();
        assertTrue(page.locator("#run-words").textContent().contains("2 failed"), page.locator("#run-words").textContent());
        assertEquals(1, page.locator("#rail").count(), "the shell's main menu");
        String crumbs = String.join(" › ", page.locator("#crumbs ol > li").allInnerTexts());
        assertTrue(crumbs.matches("To do › 1\\. .+ › Replay before step 2, \\d\\d:\\d\\d"), crumbs);
        assertEquals("Held before step 2, then ended by you", page.locator("#verdict-words").innerText());
        String meta = page.locator("#verdict").innerText();
        assertTrue(meta.contains("Playwright (chromium)"), meta);
        // from disk, Replay again copies its line, held before the same step
        Locator again = page.locator("#verdict button[data-line]");
        assertEquals("Replay again", again.innerText());
        again.click();
        page.locator("#verdict .g-line", new Page.LocatorOptions().setHasText("-Dvaadin.testing.replay.step=2")).waitFor();
        assertTrue(page.locator("#intro").innerText().contains("where it held"), page.locator("#intro").innerText());
        assertTrue(page.locator("#intro .term").count() > 0, "the intro underlines its glossary words");

        // its steps: the one it ran, the one it held before, which the run had
        Locator steps = page.locator(".a-panel .sstep");
        assertEquals(2, steps.count());
        assertTrue(steps.nth(0).innerText().contains("ran"), steps.nth(0).innerText());
        assertTrue(steps.nth(1).innerText().contains("click button “Pay”"), steps.nth(1).innerText());
        assertTrue(steps.nth(1).innerText().contains("held before"), steps.nth(1).innerText());

        // what was tried on the page, with each answer
        Locator tried = page.locator("#tried");
        Locator commands = tried.locator("> li");
        assertEquals(2, commands.count());
        assertTrue(commands.nth(0).innerText().contains("describe button \"Pay\""), commands.nth(0).innerText());
        assertTrue(commands.nth(0).innerText().contains("disabled"), commands.nth(0).innerText());

        shot("replay-report.png");

        // Back to the to-do: the run's report, on the To-do's coach at See it
        page.locator("#crumb-back").click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().endsWith("/report.html#todo=1&stage=1"), page.url());
    }

    @Test
    void aReportWrittenBeforeReportsHadAToDoListOpensInTheShellOnAllTests() throws Exception {
        String json = new RunSummaryJson(new RunSummary("Playwright", scenarios, 0, null), s -> List.of()).json()
                .replace("\"headline\"", "\"before\"").replace("\"todos\"", "\"beforeTodos\"");
        UnifiedReport.write(evidence, json, scenarios);
        open("");

        assertEquals("All tests", page.locator("h2.view-title").textContent());
        assertTrue(page.locator("#crumbs").isVisible(), "the shell's breadcrumb");
        assertEquals("[all, video]",
                page.locator("#rail .menu a").evaluateAll("items => items.map(i => i.dataset.item)").toString());
        assertEquals("Result", page.locator("vaadin-grid-column#c-look").getAttribute("header"));
        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Failed at")).first().waitFor();
        assertEquals(0, page.locator("#headline").count(), "no To do list");
        String text = page.locator("#app").innerText();
        for (String old : List.of("Needs a look", "To look at", "What to look at")) {
            assertFalse(text.contains(old), old);
        }

        open("#scenario=CheckoutTest/pays/");
        assertTrue(page.locator("#side .failure").textContent().contains("no receipt"));
        assertEquals(0, page.locator("#side .g-in-todos").count());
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
        assertTrue(page.locator("#rail a[data-view=video]").textContent().contains("Videos"));

        open("#view=video&scenario=VideoTest/plays/");
        Locator player = page.locator("main vaadin-details[data-id=video] .player");
        player.waitFor();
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

    @Test
    void pickingAStepWhileTheVideoPlaysPausesItThereAndKeepsThatStep() {
        open("#view=video&scenario=VideoTest/plays/");
        Locator player = page.locator("main vaadin-details[data-id=video] .player");
        player.waitFor();
        Locator video = player.locator("video");
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", video.elementHandle());
        player.locator("button.hold-ms[data-ms='0']").click();

        // each step, picked while the video plays: it pauses where that step starts, not on the step before, and stays
        for (String[] step : new String[][] {{"1", "0", "open Video"}, {"2", "0.6", "click button “Go”"}, {"3", "1.2", "see text “Gone”"}}) {
            page.locator("#steps .sstep[data-i='1']").click();
            player.locator("vaadin-button.play").click();
            page.waitForFunction("v => !v.paused && v.currentTime > 0.1", video.elementHandle());
            page.locator("#steps .sstep[data-i='" + step[0] + "']").click();
            page.waitForFunction("v => v.paused && !v.seeking", video.elementHandle());
            page.waitForTimeout(400);
            assertEquals(Double.parseDouble(step[1]), (Double) video.evaluate("v => v.currentTime"), 0.05, "step " + step[0]);
            assertEquals(step[0], page.locator("#steps .sstep.sel").getAttribute("data-i"), "the step picked stays picked");
            assertTrue(player.locator(".caption").textContent().contains(step[2]), player.locator(".caption").textContent());
            assertEquals("Play", player.locator("vaadin-button.play").textContent());
        }

        // a seek that lands a frame before the step picked keeps it picked: the video is still on it
        page.locator("#steps .sstep[data-i='2']").click();
        video.evaluate("v => { v.currentTime = 0.57; }");
        page.waitForFunction("v => !v.seeking", video.elementHandle());
        page.waitForTimeout(300);
        assertEquals("2", page.locator("#steps .sstep.sel").getAttribute("data-i"));
        assertTrue(player.locator(".target").isVisible(), "its Step Target with it");

        // Play goes on from the step picked
        player.locator("vaadin-button.play").click();
        page.waitForFunction("() => document.querySelector('#steps .sstep.sel').dataset.i === '3'");
    }

    @Test
    void aChapterPickedWhileTheVideoPlaysOrHoldsPausesItThere() {
        open("#todo=2&stage=1&tab=video");
        Locator chapters = page.locator(".g-chapters button");
        chapters.first().waitFor();
        Locator video = page.locator(".g-player video");
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", video.elementHandle());
        Locator play = page.locator(".g-player vaadin-button.play");
        for (int n = 0; n < chapters.count(); n++) {
            chapters.nth(0).click();
            play.click();
            // the second step is reached and held on: a pick in the hold pauses too, and Play stays Play
            if (n == 1) page.locator(".g-player .hold").waitFor();
            else page.waitForFunction("v => !v.paused && v.currentTime > 0.1", video.elementHandle());
            chapters.nth(n).click();
            page.waitForTimeout(400);
            assertTrue((Boolean) video.evaluate("v => v.paused"), "chapter " + (n + 1));
            assertEquals(n == 0 ? 0 : 0.6, (Double) video.evaluate("v => v.currentTime"), 0.05);
            assertTrue(chapters.nth(n).getAttribute("class").contains("on"), "the chapter picked stays picked");
            assertEquals(1, page.locator(".g-chapters button.on").count());
            assertEquals("Play", play.textContent());
            assertFalse(page.locator(".g-player .hold").isVisible());
        }
    }

    @Test
    void theFullScreenIsThePlayersWithItsStepTargetCaptionAndChapters() {
        open("#todo=2&stage=1&tab=video");
        Locator video = page.locator(".g-player video");
        video.waitFor();
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", video.elementHandle());
        assertEquals("nofullscreen", video.getAttribute("controlslist"), "the video's own full screen is hidden");
        assertTrue((Boolean) video.evaluate("v => v.disablePictureInPicture"));
        BoundingBox small = video.boundingBox();

        page.locator(".g-player button.fullscreen").click();
        page.waitForFunction("() => document.fullscreenElement && document.fullscreenElement.matches('.g-player')");
        assertTrue(page.locator(".g-player .player").getAttribute("class").contains("fs"));
        assertEquals("true", page.locator(".g-player button.fullscreen").getAttribute("aria-pressed"));
        page.locator(".g-chapters button").nth(1).click();
        page.waitForFunction("v => !v.seeking && Math.abs(v.currentTime - 0.6) < 0.05", video.elementHandle());
        BoundingBox big = video.boundingBox();
        assertTrue(big.width > small.width, big.width + " > " + small.width);
        Locator target = page.locator(".g-player .target");
        assertTrue(target.isVisible(), "the Step Target is in the full screen");
        BoundingBox box = target.boundingBox();
        assertEquals(big.x + 0.25 * big.width, box.x, 1.5);
        assertEquals(big.y + 0.5 * big.height, box.y, 1.5);
        assertEquals(0.5 * big.width, box.width, 1.5);
        assertEquals(0.25 * big.height, box.height, 1.5);
        assertEquals(big.width / big.height, 16.0 / 9, 0.02, "the stage is the video's shape: no letterbox");
        Locator caption = page.locator(".g-player .caption");
        assertTrue(caption.isVisible());
        assertTrue(caption.textContent().contains("fill text field “E-mail”"), caption.textContent());

        // Space plays and pauses in it, and a chapter picked pauses there
        page.keyboard().press(" ");
        page.waitForFunction("() => document.querySelector('.g-player vaadin-button.play').textContent === 'Pause'");
        page.locator(".g-chapters button").nth(0).click();
        page.waitForFunction("v => v.paused && v.currentTime < 0.05", video.elementHandle());
        assertTrue(page.locator(".g-chapters button").nth(0).getAttribute("class").contains("on"));
        page.waitForFunction("() => !!document.fullscreenElement");

        // a double-click on the video leaves this full screen, as it enters it
        video.dblclick();
        page.waitForFunction("() => !document.fullscreenElement");
        assertFalse(page.locator(".g-player .player").getAttribute("class").contains("fs"));
        video.dblclick();
        page.waitForFunction("() => document.fullscreenElement && document.fullscreenElement.matches('.g-player')");
    }

    @Test
    void theScenarioPagesPlayerStaysInFullScreenAsItGoesFromStepToStep() {
        open("#view=video&scenario=VideoTest/plays/");
        Locator player = page.locator("main vaadin-details[data-id=video] .player");
        player.waitFor();
        page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", player.locator("video").elementHandle());
        player.locator("button.hold-ms[data-ms='0']").click();
        page.keyboard().press("f");
        // the player's own full screen, its chapters with it, as in the coach
        page.waitForFunction("() => document.fullscreenElement && document.fullscreenElement.matches('.g-player')");
        assertTrue(page.locator(".g-player .g-chapters").isVisible());
        page.keyboard().press(" ");
        page.waitForFunction("() => document.querySelector('#steps .sstep.sel').dataset.i === '3'");
        assertTrue((Boolean) page.evaluate("() => !!document.fullscreenElement"), "a step reached keeps the full screen");
        assertTrue(page.locator(".player .caption").textContent().contains("see text “Gone”"));
        page.keyboard().press("ArrowUp");
        page.waitForFunction("() => document.querySelector('.player .caption').textContent.includes('click button “Go”')");
        assertTrue(page.locator(".player .target").isVisible());
        assertTrue((Boolean) page.evaluate("() => !!document.fullscreenElement"));
        // leaving it, the step's evidence catches up with the step the video is on
        page.evaluate("() => document.exitFullscreen()");
        page.waitForFunction("() => document.querySelector('main .stephead h2').textContent.includes('step 2 of 3')");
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

    @Test
    void changedInThisPrIsAFilterOfTheToDosShownFirst() throws Exception {
        // the PR changed CheckoutTest: its failure is one of the two To-dos
        String json = new RunSummaryJson(new RunSummary("Playwright", scenarios, 0,
                com.vaadin.testing.unified.internal.steps.ChangedFiles.of("origin/main",
                        List.of("src/test/java/demo/CheckoutTest.java"), List.of(),
                        java.util.Map.of("src/test/java/demo/CheckoutTest.java", "class CheckoutTest {}"))),
                s -> List.of()).json();
        UnifiedReport.write(evidence, json, scenarios);
        open("");

        Locator filter = page.locator("#only-changed");
        assertEquals("1 of these To-dos is in tests this PR changed", filter.innerText().strip());
        assertEquals(true, page.evaluate("() => !!(document.getElementById('changed-filter').compareDocumentPosition("
                + "document.getElementById('todos')) & Node.DOCUMENT_POSITION_FOLLOWING)"), "the filter comes before the To-dos");
        assertEquals(2, page.locator("#todos > li").count());
        assertEquals("In a test this PR changed", page.locator("#todos > li").first().locator(".g-pr").innerText());

        filter.click();
        page.waitForFunction("() => location.hash.includes('changed=1')");
        Locator shown = page.locator("#todos > li");
        assertEquals(1, shown.count());
        assertTrue(shown.innerText().contains("Step 2 fails: click button “Pay”"), shown.innerText());
        assertEquals("1", shown.locator("> .g-num").innerText(), "a To-do keeps its number");
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "changed-filter.png")).setFullPage(true));
        }

        page.locator("#all-todos").click();
        page.waitForFunction("() => !location.hash.includes('changed=1')");
        assertEquals(2, page.locator("#todos > li").count());
    }

    // ------------------------------------------------------------------ the shell (#1081)

    private List<String> crumbs() {
        return page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList();
    }

    private String menuCount(String item) {
        return page.locator("#rail a[data-item=" + item + "] .count").innerText().strip();
    }

    @Test
    void everyGuidedPageNamesTheRunInWordsWithAMainMenuThatCountsWhatItLists() {
        open("");
        page.locator("#headline").waitFor();
        // landmarks: the top bar, the main menu, the breadcrumb and the page
        assertEquals(1, page.locator("header.topbar").count());
        assertEquals(1, page.locator("nav[aria-label='Main menu']").count());
        assertEquals(1, page.locator("nav[aria-label=Breadcrumb]").count());
        assertEquals(1, page.locator("main").count());

        String words = page.locator("#run-words").innerText();
        assertTrue(words.startsWith("Playwright run · "), words);
        assertTrue(words.endsWith(" · 3 of 5 tests passed, 2 failed"), words);
        assertFalse(words.contains("commit"), "no commit when summary.json has none: " + words);

        assertEquals("[home, all, video]",
                page.locator("#rail .menu a").evaluateAll("items => items.map(i => i.dataset.item)").toString(),
                "To do, All tests and Videos; no Compare without a base or runs compared");
        assertEquals(List.of("To do", "All tests", "Videos"), page.locator("#rail .menu .label").allInnerTexts());
        assertEquals("2 left", menuCount("home"));
        assertEquals("5 tests", menuCount("all"), "as many as the top bar counts");
        assertEquals("2 videos", menuCount("video"));
        assertEquals("page", page.locator("#rail a[data-item=home]").getAttribute("aria-current"));
        assertEquals(1, page.locator("#rail [aria-current]").count());
        assertTrue(page.locator("#help-toggle").isVisible(), "Help, at the bottom of the menu");
        assertFalse(page.locator("vaadin-drawer-toggle").isVisible(), "a wide page shows the menu, and no button for it");
        assertEquals(List.of("To do"), crumbs());
        assertEquals("page", page.locator("#crumbs li span").getAttribute("aria-current"));
        assertTrue(page.locator("main .g-experimental").isVisible());
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "shell-home.png")));
        }

        page.locator("#rail a[data-item=all]").click();
        page.locator("h2.view-title").waitFor();
        assertTrue(page.url().endsWith("#view=all"), page.url());
        assertEquals("page", page.locator("#rail a[data-item=all]").getAttribute("aria-current"));
        assertEquals(List.of("All tests"), crumbs());
        assertEquals("5 of 5", page.locator("#count").textContent());
        assertTrue(page.locator("main .g-experimental").isVisible(), "the notice is on every page");

        page.locator("#help-toggle").click();
        assertTrue(page.locator("#help").isVisible());
        assertEquals("true", page.locator("#help-toggle").getAttribute("aria-expanded"));
        page.locator("#help-close").click();
        assertFalse(page.locator("#help").isVisible());
    }

    /** The glossary the report ships, glossary.js, as the page reads it: each word and its definition. */
    @SuppressWarnings("unchecked")
    private java.util.Map<String, String> glossary() {
        return (java.util.Map<String, String>) page.evaluate(
                "() => Object.fromEntries(window.unifiedGlossary.map(g => [g.term, g.def]))");
    }

    private void shot(String name) {
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), name)));
        }
    }

    @Test
    void helpInTheMainMenuSaysHowToUseTheReportInFourLinesWithItsGlossaryAndTheGuide() {
        open("");
        page.locator("#headline").waitFor();
        page.locator("#help-toggle").click();
        Locator help = page.locator("#help");
        assertTrue(help.isVisible());
        assertEquals("true", page.locator("#help-toggle").getAttribute("aria-expanded"));
        assertEquals("help-title", page.evaluate("() => document.activeElement.id"), "Help opens on its title");
        assertEquals("How to use this report", help.locator("h3").first().innerText());
        Locator how = help.locator("#help-how > li");
        assertEquals(4, how.count(), "four lines");
        assertTrue(how.nth(0).innerText().startsWith("To do lists what this run asks of you"), how.nth(0).innerText());
        assertTrue(how.nth(1).innerText().contains("Understand, See it, Fix and Recheck"), how.nth(1).innerText());

        // the glossary: every word, with the same definition as under the underlined words
        java.util.Map<String, String> glossary = glossary();
        assertTrue(glossary.size() >= 10, glossary.toString());
        Locator words = help.locator("#help-words > div");
        assertEquals(glossary.size(), words.count());
        for (int i = 0; i < words.count(); i++) {
            String dt = words.nth(i).locator("dt").innerText();
            String word = glossary.keySet().stream().filter(dt::startsWith)
                    .max(java.util.Comparator.comparingInt(String::length)).orElse(dt);
            assertEquals(glossary.get(word), words.nth(i).locator("dd").innerText(), dt);
        }
        assertTrue(words.locator("dt").allInnerTexts().contains("Step (User Step)"),
                "with the name the code gives it: " + words.locator("dt").allInnerTexts());
        assertEquals("https://parttio.github.io/unified-testing-tool/guide/reports-and-failures/",
                help.locator("#help-guide").getAttribute("href"));
        shot("help-open.png");

        // Esc closes it, back on the Help button, and stays on the page
        page.keyboard().press("Escape");
        assertFalse(help.isVisible());
        assertEquals("help-toggle", page.evaluate("() => document.activeElement.id"));
        assertEquals("false", page.locator("#help-toggle").getAttribute("aria-expanded"));
        assertTrue(page.locator("#headline").isVisible());
    }

    @Test
    void anUnderlinedWordShowsItsDefinitionOnFocusAndOnHoverAndEscClosesIt() {
        open("#todo=1");
        page.locator(".g-card").waitFor();
        java.util.Map<String, String> glossary = glossary();
        Locator word = page.locator("#intro .term[data-term='To-do']");
        Locator tip = page.locator("#term-tip");
        assertFalse(tip.isVisible());

        // the keyboard: Tab reaches it, and its definition shows, as a tooltip and as its description
        word.focus();
        assertTrue(tip.isVisible());
        assertEquals("tooltip", tip.getAttribute("role"));
        assertEquals(glossary.get("To-do"), tip.innerText());
        assertEquals("0", word.getAttribute("tabindex"));
        assertEquals(glossary.get("To-do"), page.locator("#" + word.getAttribute("aria-describedby")).textContent(),
                "a screen reader reads the definition as the word's description");
        shot("term-focused.png");
        // Esc closes the definition, and only that: the coach stays
        page.keyboard().press("Escape");
        assertFalse(tip.isVisible());
        assertTrue(page.locator(".g-card").isVisible(), "Esc closed the definition, not the To-do");

        // the mouse
        Locator target = page.locator("#intro .term[data-term='Test']");
        target.hover();
        assertTrue(tip.isVisible());
        assertEquals(glossary.get("Test"), tip.innerText());
        page.mouse().move(5, 5);
        assertFalse(tip.isVisible());
    }

    @Test
    void eachGuidedPageOpensWithOneLineOfWhatItIsForAndEachUnderlinedWordHasItsDefinition() {
        java.util.Map<String, String> pages = new java.util.LinkedHashMap<>();
        pages.put("", "What this run asks of you");
        pages.put("#view=map", "Each view of the app");
        pages.put("#todo=1", "One To-do, a failing test, in four stages");
        pages.put("#todo=1&stage=1", "look at the steps");
        pages.put("#todo=1&stage=2", "change the code");
        pages.put("#todo=1&stage=3", "run the test again");
        pages.put("#todo=1&scenario=CheckoutTest/pays/", "Everything the run kept for this test");
        pages.put("#view=all", "Every test of this run");
        pages.put("#view=video", "The tests recorded on video");
        pages.put("#view=unchecked", "Later: passing tests");
        java.util.Set<String> used = new java.util.TreeSet<>();
        for (var at : pages.entrySet()) {
            open(at.getKey());
            Locator intro = page.locator("#intro");
            intro.waitFor();
            assertEquals(1, page.locator(".intro").count(), "one line on " + at.getKey());
            assertTrue(intro.innerText().contains(at.getValue()),
                    at.getKey() + ": " + intro.innerText());
            assertTrue(intro.innerText().contains("Next:"), "what to do next, on " + at.getKey() + ": " + intro.innerText());
            if (at.getKey().isEmpty()) {
                shot("home-intro.png");
            }
            // every underlined word, on every guided page, has its definition: no word without an entry
            java.util.Map<String, String> glossary = glossary();
            for (Locator word : page.locator("main .term, #app .term").all()) {
                String key = word.getAttribute("data-term");
                assertTrue(glossary.containsKey(key), "“" + key + "” on " + at.getKey() + " has no entry in glossary.js");
                assertFalse(glossary.get(key).isBlank(), key);
                assertEquals(glossary.get(key), page.locator("#" + word.getAttribute("aria-describedby")).textContent(), key);
                used.add(key);
            }
        }
        assertTrue(used.containsAll(List.of("Test", "Step", "To-do", "Recheck", "Replay", "Video", "Later", "Step Target",
                "What the test could find", "Review Server")), used.toString());
        // the Videos page is named as the menu names it
        open("#view=video");
        assertEquals("Videos", page.locator("h2.view-title").innerText());
    }

    @Test
    void allTestsCountsTheTestsSkippedWithoutStartingAsTheTopBarDoes() throws Exception {
        String json = new RunSummaryJson(new RunSummary("Playwright", scenarios, 2, null), s -> List.of()).json();
        UnifiedReport.write(evidence, json, scenarios);
        open("#view=all");
        page.locator("#not-started").waitFor();
        assertTrue(page.locator("#run-words").innerText().endsWith("3 of 7 tests passed, 2 failed, 2 skipped"),
                page.locator("#run-words").innerText());
        assertEquals("7 tests", menuCount("all"));
        assertTrue(page.locator("#not-started").innerText().startsWith("7 tests: the 5 ones below, and 2 tests skipped without starting"),
                page.locator("#not-started").innerText());
    }

    @Test
    void compareIsInTheMenuOnlyWhenThereIsABaseToCompareWith() throws Exception {
        String json = new RunSummaryJson(new RunSummary("Playwright", scenarios, 0,
                com.vaadin.testing.unified.internal.steps.ChangedFiles.of("origin/main",
                        List.of("src/test/java/demo/CheckoutTest.java"), List.of(),
                        java.util.Map.of("src/test/java/demo/CheckoutTest.java", "class CheckoutTest {}"))),
                s -> List.of()).json();
        UnifiedReport.write(evidence, json, scenarios);
        open("");
        page.locator("#headline").waitFor();
        assertEquals("[home, all, video, compare]",
                page.locator("#rail .menu a").evaluateAll("items => items.map(i => i.dataset.item)").toString());
        assertEquals("1 changed", menuCount("compare"));

        page.locator("#rail a[data-item=compare]").click();
        page.locator("h2.view-title").waitFor();
        assertEquals("Changed in this PR", page.locator("h2.view-title").innerText());
        assertEquals(List.of("Compare", "Changed in this PR"), crumbs());
        assertEquals("page", page.locator("#rail a[data-item=compare]").getAttribute("aria-current"));
    }

    @Test
    void aToDosPageAndATestsDetailsSayWhereTheyAreAndBackReturnsToTheCoachItCameFrom() {
        open("#todo=2&stage=1&tab=steps");
        page.locator(".g-card").waitFor();
        assertEquals(List.of("To do", "2. Fix a failing test"), crumbs());
        assertEquals("← Back to the To do list", page.locator("#crumb-back").innerText());
        assertEquals("page", page.locator("#rail a[data-item=home]").getAttribute("aria-current"),
                "a To-do's page is under To do");
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "shell-coach.png")));
        }

        assertEquals("Open the full test details", page.locator("#open-details").innerText());
        page.locator("#open-details").click();
        page.locator("#steps").waitFor();
        assertTrue(page.url().contains("scenario=SignUpTest%2FtypesEmail%2F"), page.url());
        assertTrue(page.url().contains("todo=2&stage=1&tab=steps"), "the coach it came from, in its link: " + page.url());
        assertEquals(List.of("To do", "2. Fix a failing test", "Test details"), crumbs());
        assertEquals("page", page.locator("#crumbs li").last().locator("span").getAttribute("aria-current"));
        assertEquals("← Back to the to-do", page.locator("#crumb-back").innerText());
        assertEquals("page", page.locator("#rail a[data-item=home]").getAttribute("aria-current"));
        assertTrue(page.locator("#side h2.side-title").isVisible(), "the test's page names its test");
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "shell-test-details.png")));
        }

        page.locator("#crumb-back").click();
        page.locator(".g-card").waitFor();
        assertTrue(page.url().endsWith("#todo=2&stage=1&tab=steps"), "back to the stage it was opened from: " + page.url());
        assertEquals("on", page.locator(".g-stages button").nth(1).getAttribute("class"));

        // so does Escape, and a test's page opened from a list goes back to that list
        page.locator("#open-details").click();
        page.locator("#steps").waitFor();
        page.keyboard().press("Escape");
        page.locator(".g-card").waitFor();
        assertTrue(page.url().endsWith("#todo=2&stage=1&tab=steps"), page.url());

        open("#view=all&scenario=PeopleTest/edits/");
        assertEquals(List.of("All tests", "Test details"), crumbs());
        assertEquals("← Back to All tests", page.locator("#crumb-back").innerText());
        page.locator("#crumb-back").click();
        page.locator("h2.view-title").waitFor();
        assertTrue(page.url().endsWith("#view=all"), page.url());
    }

    @Test
    void belowAbout50remTheMainMenuFoldsIntoADrawerTheKeyboardOpens() {
        page.setViewportSize(700, 900);
        open("");
        page.locator("#headline").waitFor();
        Locator toggle = page.locator("vaadin-drawer-toggle");
        assertTrue(toggle.isVisible(), "a button opens the main menu");
        assertFalse(page.locator("#rail a[data-item=all]").isVisible(), "the menu is folded away");
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "shell-narrow.png")));
        }
        toggle.focus();
        page.keyboard().press("Enter");
        page.locator("#rail a[data-item=all]").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        // the drawer slides in
        page.waitForFunction("() => document.getElementById('rail').getBoundingClientRect().left >= 0 && !document.getAnimations().length");
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "shell-narrow-menu.png")));
        }
        page.locator("#rail a[data-item=all]").click();
        page.locator("h2.view-title").waitFor();
        page.waitForFunction("() => !document.getElementById('app').drawerOpened");
        assertEquals(List.of("All tests"), crumbs());
    }

    // ------------------------------------------------------------------ the parts the coach and Test details share (#1083)

    /** The names of See it's tabs, or of a step's sections on Test details, without their marks. */
    private List<String> names(String selector) {
        @SuppressWarnings("unchecked")
        List<String> names = (List<String>) page.locator(selector).evaluateAll("els => els.map(e => e.childNodes[0].textContent.trim())");
        return names;
    }

    @Test
    void theCoachAndTestDetailsShowTheSameStepsWithTheSamePartsInTheSameOrder() {
        for (String[] at : new String[][] {{"1", "CheckoutTest/pays/", "2"}, {"2", "SignUpTest/typesEmail/", "2"}}) {
            open("#todo=" + at[0] + "&stage=1");
            Locator card = page.locator(".g-card");
            card.locator("ol.steps").waitFor();
            List<String> tabs = names(".g-tabs [role=tab]");
            assertEquals("Steps", tabs.get(0), tabs.toString());
            List<String> coachSteps = card.locator("ol.steps .sstep .txt").allInnerTexts();
            String failure = card.locator("section.failure[aria-label='The failure']").locator(".k, .s").allInnerTexts().toString();
            String why = card.locator("ol.steps .sstep .why").innerText();

            open("#scenario=" + at[1] + "&step=" + at[2]);
            page.locator("#steps").waitFor();
            List<String> sections = names("main vaadin-details .sum b");
            List<String> shared = tabs.subList(1, tabs.size());
            assertEquals(shared, sections.subList(0, shared.size()),
                    "the same parts in the same order for step " + at[2] + " of " + at[1] + ": " + sections);
            assertTrue(shared.contains("What step 2 changed"), shared.toString());
            if (at[0].equals("2")) {
                assertEquals(List.of("What the test could find at step 2", "What step 2 changed", "Video"), shared);
            } else {
                assertEquals(List.of("The page at step 2: screenshot", "What step 2 changed", "Video"), shared);
            }
            // one name for one part: the Findable View is what the test could find, never the page
            for (String name : sections) {
                assertFalse(name.startsWith("The page") && name.contains("find"), name);
                assertFalse(name.contains("when it failed"), name);
            }
            assertEquals(coachSteps, page.locator("#side ol.steps .sstep .txt").allInnerTexts(), "the same steps list");
            assertEquals(why, page.locator("#side ol.steps .sstep .why").innerText(), "the failing step's why, the same");
            assertEquals(failure, page.locator("#side section.failure[aria-label='The failure']").locator(".k, .s").allInnerTexts().toString(),
                    "the same failure card");
            if (System.getProperty("shots") != null) {
                page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "parts-test-details-" + at[0] + ".png")));
            }
        }

        // See it's tabs are a tab list: the arrow keys move between them
        open("#todo=2&stage=1&tab=steps");
        Locator steps = page.locator("[role=tab][data-tab=steps]");
        assertEquals("true", steps.getAttribute("aria-selected"));
        assertEquals("tab-panel", steps.getAttribute("aria-controls"));
        steps.focus();
        page.keyboard().press("ArrowRight");
        page.waitForFunction("() => location.hash.includes('tab=view')");
        assertEquals("true", page.locator("[role=tab][data-tab=view]").getAttribute("aria-selected"));
        assertTrue(page.locator("[role=tabpanel] pre.findable").isVisible());
        if (System.getProperty("shots") != null) {
            page.locator("[role=tab][data-tab=steps]").click();
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "parts-coach-see-it-steps.png")));
            page.locator("[role=tab][data-tab=video]").click();
            page.waitForFunction("v => v.readyState >= 1 && v.duration > 1", page.locator(".g-player video").elementHandle());
            page.locator("[role=tab][data-tab=video]").scrollIntoViewIfNeeded();
            page.evaluate("() => document.querySelector('[role=tab][data-tab=video]').scrollIntoView({block: 'start'})");
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "parts-coach-see-it-video.png")));
        }
    }

    @Test
    void theCoachShowsTheTestItWasOpenedFromEvenTheSecondOfItsToDo() throws Exception {
        // a second test with the same Did you mean: one To-do, of two tests
        ScenarioResult again = scenario(evidence, "SignUpTest/typesEmailAgain", SIGN_UP
                .replace("\"testMethod\": \"typesEmail\"", "\"testMethod\": \"typesEmailAgain\"")
                .replace("A visitor signs up", "A visitor signs up again").replace("\"video\": {\"file\": \"video.webm\"},", ""));
        Files.copy(evidence.resolve("SignUpTest/typesEmail/failure.view.txt"), evidence.resolve("SignUpTest/typesEmailAgain/failure.view.txt"));
        List<ScenarioResult> all = new ArrayList<>(scenarios);
        all.add(again);
        String json = new RunSummaryJson(new RunSummary("Playwright", all, 0, null),
                s -> s == scenarios.get(0) ? List.of("CheckoutTest/pays/failure.png") : List.of()).json();
        UnifiedReport.write(evidence, json, all);

        open("");
        Locator rows = page.locator("ol#todos > li");
        rows.first().waitFor();
        int n = 0;
        for (int k = 0; k < rows.count(); k++) {
            if (rows.nth(k).innerText().contains("SignUpTest")) {
                n = k + 1;
            }
        }
        assertTrue(rows.nth(n - 1).innerText().contains("Fix 2 failing tests"), rows.nth(n - 1).innerText());
        open("#todo=" + n);
        page.locator(".g-coach").waitFor();
        assertTrue(page.locator(".g-top").innerText().contains("SignUpTest › typesEmail · test 1 of 2"), page.locator(".g-top").innerText());

        // Test details of the second test: Continue this to-do opens its coach on that test, not on the first
        open("#view=all&scenario=SignUpTest/typesEmailAgain/");
        assertTrue(page.locator("#side").isVisible());
        Locator go = page.locator("#side .g-in-todos a[data-continue]");
        assertEquals(1, go.count());
        assertEquals("Continue this to-do: " + n + ". Fix 2 failing tests", go.getAttribute("aria-label"));
        go.click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().contains("#todo=" + n + "&test=SignUpTest%2FtypesEmailAgain%2F"), page.url());
        assertTrue(page.locator(".g-top").innerText().contains("SignUpTest › typesEmailAgain · test 2 of 2"), page.locator(".g-top").innerText());
        assertTrue(page.locator(".g-card").innerText().contains("checks that A visitor signs up again"), page.locator(".g-card").innerText());

        // See it shows that test, and its full details are that test's, whose Back returns to the coach on it
        page.locator("button.pri[data-stage='1']").click();
        assertTrue(page.url().contains("#todo=" + n + "&stage=1&test=SignUpTest%2FtypesEmailAgain%2F"), page.url());
        page.locator("#open-details").click();
        page.locator("#steps").waitFor();
        assertTrue(page.url().contains("scenario=SignUpTest%2FtypesEmailAgain%2F"), page.url());
        assertTrue(page.locator("#side h2.side-title").innerText().contains("A visitor signs up again"));
        page.locator("#crumb-back").click();
        page.locator(".g-card").waitFor();
        assertTrue(page.url().contains("#todo=" + n + "&stage=1&test=SignUpTest%2FtypesEmailAgain%2F"), page.url());
        assertTrue(page.locator(".g-top").innerText().contains("test 2 of 2"));

        // the coach links the To-do's other test, and opens on it
        page.locator(".g-stages [data-stage='0']").click();
        page.locator(".g-card a[data-coach-test='SignUpTest/typesEmail/']").click();
        page.waitForFunction("h => location.hash.startsWith(h) && !location.hash.includes('test=')", "#todo=" + n);
        assertTrue(page.locator(".g-top").innerText().contains("test 1 of 2"));
    }

    @Test
    void fromDiskReplayBeforeThisStepOnTestDetailsCopiesItsLine() {
        open("#scenario=SignUpTest/typesEmail/");
        Locator replay = page.locator("#step .g-replay button[data-line]");
        assertEquals("Replay before step 2", replay.innerText());
        assertEquals(0, page.locator("[data-act]").count(), "from disk, nothing runs");
        replay.click();
        Locator line = page.locator("#step .g-replay .g-line code");
        line.waitFor();
        assertEquals("mvn test -Dtest='SignUpTest#typesEmail' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright", line.textContent());
    }
}
