package com.vaadin.testing.unified.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
 * Runs compared by {@link CompareRuns} as a person opens them (#1035): the Unified Report it writes into
 * {@code --out}, from a file, each scenario's evidence read from its own run's directory.
 */
class ComparedRunsPageTest {

    private static final String COMMIT = "1f5fbf0000000000000000000000000000000abc";

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private Path dir;
    private final List<String> errors = new ArrayList<>();
    private final ByteArrayOutputStream log = new ByteArrayOutputStream();

    @BeforeAll
    static void launch() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void close() {
        playwright.close();
    }

    @BeforeEach
    void open(@TempDir Path dir) {
        this.dir = dir;
        page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1400, 900));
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

    /** One Testing Tool's evidence artifact, as its CI job uploaded it, with the run's summary.json. */
    private Path run(String name, String tool, String json) throws Exception {
        Path evidence = dir.resolve("unified-evidence-" + name).resolve("unified-evidence");
        Path test = evidence.resolve("EditPersonTest/edits");
        Files.createDirectories(test.resolve("steps"));
        Files.createDirectories(test.resolve("layout"));
        Files.writeString(test.resolve("user-steps.json"), json);
        Files.writeString(evidence.resolve("summary.json"), "{\"schemaVersion\": 1, \"tool\": \"" + tool
                + "\", \"commit\": \"" + COMMIT + "\", \"scenarios\": []}");
        return dir.resolve("unified-evidence-" + name);
    }

    private static String scenario(String tool, String status, String viewport, String failure, String steps) {
        return """
                {"schemaVersion": 1, "testClass": "demo.EditPersonTest", "testMethod": "edits",
                 "displayName": "Editing a person", "tool": "%s", "status": "%s", "parityCheck": true,%s%s
                 "startedAt": "2026-11-16T10:00:05Z", "durationMs": 1,
                 "steps": [%s]}
                """.formatted(tool, status, viewport, failure, steps);
    }

    private void openReport(String hash) {
        Path report = dir.resolve("compared/report.html");
        page.navigate(report.toUri() + hash);
        page.locator("vaadin-app-layout").waitFor();
    }

    private int compare(Path... runs) throws Exception {
        return CompareRuns.run(List.of(runs), dir.resolve("compared"), null,
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8),
                new PrintStream(log, true, StandardCharsets.UTF_8));
    }

    @Test
    void aParityCheckIsItsToDosAndEachTestOpensFromItsOwnRunWithItsTexts() throws Exception {
        Path vaadin8 = run("vaadin8", "vaadin8", scenario("vaadin8", "passed", "", "", """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed"},
                {"type": "step", "index": "2", "number": 2, "text": "see notification “Saved”", "verb": "see", "status": "passed"}"""));
        Path browserless = run("browserless", "browserless", scenario("browserless", "failed", "", """
                 "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError",
                             "expected": "notification “Saved”", "found": "none", "stepIndex": "2"},""", """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "snapshot": "steps/001.tree.txt"},
                {"type": "step", "index": "2", "number": 2, "text": "see notification “Saved”", "verb": "see", "status": "failed"}"""));
        Files.writeString(browserless.resolve("unified-evidence/EditPersonTest/edits/steps/001.tree.txt"), """
                Location: /people

                └── VerticalLayout[]
                    └── Button[text='Save']  ← this step
                """);

        assertEquals(0, compare(vaadin8, browserless));
        openReport("");

        // the top bar names both runs, and the main menu lists each with its counts (#1081)
        assertTrue(page.locator("#run-words").innerText().startsWith("Runs compared on Vaadin 8 and Browserless · "),
                page.locator("#run-words").innerText());
        Locator rail = page.locator("#rail");
        assertTrue(rail.locator(".runhead").innerText().contains("Runs compared"), rail.innerText());
        assertTrue(rail.locator(".runs").innerText().contains("Vaadin 8 (reference)"), rail.innerText());
        assertTrue(rail.locator(".runs").innerText().contains("Browserless"), rail.innerText());
        assertTrue(page.locator("a[href='summary.json']").isVisible(), "the comparison's summary.json, with its To-dos");
        // the Parity Check is its To-dos (#1057), and its verdict a line over them: no Compare list (#1056)
        assertEquals("[home, all]", rail.locator(".menu a").evaluateAll("items => items.map(i => i.dataset.item)").toString());
        Locator side = page.locator("#side");
        Locator verdict = page.locator("main .g-compared");
        assertTrue(verdict.innerText().startsWith("Browserless compared with Vaadin 8: Parity: 0 of 1 scenario pass on both apps"),
                verdict.innerText());
        assertTrue(page.locator("#todos > li").innerText().contains("Passes on Vaadin 8, fails on Browserless"),
                page.locator("#todos > li").innerText());
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "parity.png")));
        }

        // every test of both runs, each with its Testing Tool and its To-do
        page.locator("main a[data-view-link=all]").click();
        Locator grid = page.locator("#grid");
        grid.locator("vaadin-grid-cell-content", new Locator.LocatorOptions().setHasText("Passes on Vaadin 8, fails on Browserless")).first().waitFor();
        assertTrue(grid.innerText().contains("Vaadin 8"), grid.innerText());
        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Editing a person"))
                .filter(new Locator.FilterOptions().setHasText("Browserless")).first().click();
        page.waitForFunction("() => location.hash.includes('scenario=')");
        assertTrue(page.url().contains("unified-evidence-browserless"), page.url());
        assertTrue(side.innerText().contains("On Browserless"), side.innerText());
        assertTrue(page.locator("main").innerText().contains("On Vaadin 8"), page.locator("main").innerText());

        // its tree is in its run's report-texts.js, which names no scenario: the page that loaded it keys it
        page.locator("#steps .sstep[data-i='1']").click();
        Locator target = page.locator("main .tree .target");
        target.first().waitFor();
        assertTrue(target.first().textContent().contains("Button"), target.first().textContent());
    }

    @Test
    void aViewportComparisonIsAMatrixWhoseCellShowsBothScreenshotsWhatIsLostAndWhereTheStepsPart() throws Exception {
        String desktopSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png", "findings": [],
                  "components": [{"line": "button “Save”", "reach": "visible"}, {"line": "button “Menu”", "reach": "visible"},
                                 {"line": "button “Export”", "reach": "visible"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "click side nav item “Plan”", "verb": "click", "status": "passed"}""";
        String phoneSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png",
                  "findings": [{"kind": "scroll", "text": "the page scrolls sideways by 40 px", "box": [0, 0, 375, 667]}],
                  "components": [{"line": "button “Save”", "reach": "visible"},
                                 {"line": "button “Menu”", "reach": "hidden", "by": "the AppLayout drawer"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "open the drawer", "verb": "open", "status": "failed"}""";
        Path desktop = run("desktop", "playwright", scenario("playwright", "passed",
                "\"viewport\": {\"name\": \"desktop\", \"width\": 1280, \"height\": 720, \"fixed\": false},", "",
                desktopSteps));
        Path phone = run("phone", "playwright", scenario("playwright", "failed",
                "\"viewport\": {\"name\": \"phone\", \"width\": 375, \"height\": 667, \"fixed\": false},", "",
                phoneSteps));
        png(desktop.resolve("unified-evidence/EditPersonTest/edits/layout/001.png"), 640, 360);
        png(phone.resolve("unified-evidence/EditPersonTest/edits/layout/001.png"), 375, 667);

        assertEquals(0, compare(desktop, phone));
        assertFalse(Files.exists(dir.resolve("compared/viewport-comparison.html")));
        openReport("#view=viewports-playwright");

        assertEquals("Viewports on Playwright", page.locator("main h2.view-title").innerText());
        // its line of what it is for and what to do next, its words underlined (#1084)
        assertTrue(page.locator("main #intro").innerText().contains("compared with the widest. Next: pick a cell"),
                page.locator("main #intro").innerText());
        assertEquals("[Test, Viewport, Layout Finding]",
                page.locator("main #intro .term").evaluateAll("ts => ts.map(t => t.dataset.term)").toString());
        // runs compared at Viewports have something to compare: Compare in the main menu, and in the breadcrumb (#1081)
        assertEquals("2 Viewports", page.locator("#rail a[data-item=compare] .count").innerText());
        assertEquals("page", page.locator("#rail a[data-item=compare]").getAttribute("aria-current"));
        assertEquals(List.of("Compare", "Viewports on Playwright"), page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList());
        Locator cell = page.locator(".vp-cell[data-size='phone 375 × 667']");
        assertEquals("✘ fails1 ⚠1 lost⑂ parts at step 2", cell.innerText().replace("\n", ""));
        assertEquals("✔", page.locator(".vp-cell[data-size='desktop 1280 × 720']").innerText());

        cell.click();
        page.waitForFunction("() => location.hash.includes('size=')");
        Locator detail = page.locator("#vp-detail");
        assertEquals(2, detail.locator(".vp-shots img").count());
        detail.locator(".vp-shots img").last().evaluate("img => img.decode()");
        assertTrue((Boolean) detail.locator(".vp-shots img").last().evaluate("img => img.naturalWidth === 375"),
                "the phone's screenshot, read from its run's directory");
        assertTrue(detail.innerText().contains("⚠ the page scrolls sideways by 40 px"), detail.innerText());
        assertEquals("− button “Export” missing, needs review", detail.locator(".lost:not(.explained)").innerText());
        assertTrue(detail.locator(".lost.explained").innerText().startsWith("◌ button “Menu” hidden in the AppLayout drawer"));
        assertTrue(detail.innerText().contains("takes other User Steps from step 2"), detail.innerText());
        detail.locator(".vp-steps summary").click();
        assertTrue(detail.locator(".vp-fork").innerText().contains("open the drawer"));
        assertTrue(detail.locator(".vp-fork").innerText().contains("click side nav item “Plan”"));
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "viewports.png")).setFullPage(true));
        }

        // the cell's link opens the run at that Viewport, Back returns to the cell
        detail.locator("a[data-open]").first().click();
        page.waitForFunction("() => location.hash.includes('scenario=')");
        assertTrue(page.url().contains("unified-evidence-phone"), page.url());
        page.goBack();
        page.locator("#vp-detail .vp-shots").waitFor();
    }

    private static void png(Path file, int width, int height) throws Exception {
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", file.toFile());
    }

    // ------------------------------------------------------------------ runs compared as To-dos (#1057)

    private static final String OPEN = """
            {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed"}""";

    @Test
    void runsComparedOpenOnTheirToDosAndADifferenceShowsBothRunsPartingWithTheParityChecksHint() throws Exception {
        Path vaadin8 = run("vaadin8", "vaadin8", scenario("vaadin8", "passed", "", "", OPEN + """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "passed"},
                {"type": "step", "index": "3", "number": 3, "text": "see notification “Saved”", "verb": "see", "status": "passed"}"""));
        Path playwright = run("playwright", "playwright", scenario("playwright", "failed", "", """
                 "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "stepIndex": "2",
                             "expected": "exactly one button with text “Save”", "found": "none",
                             "nearMisses": ["button “Save all”"],
                             "suggestion": "find(UnifiedButton.class).withText(\\"Save all\\")"},""", OPEN + """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "failed"}"""));

        assertEquals(0, compare(vaadin8, playwright));
        openReport("");

        assertEquals("1 test differs on another Testing Tool. 1 thing to do.", page.locator("#headline").innerText());
        assertTrue(page.locator(".g-sub").innerText().contains("on Vaadin 8 and Playwright"), page.locator(".g-sub").innerText());
        // the same To do list as a run's: what to do, its kind in words, its test on its Testing Tool, why
        Locator todo = page.locator("#todos > li");
        assertEquals(1, todo.count());
        assertEquals("1. Make a test end the same on Vaadin 8", todo.locator(".g-name").textContent());
        assertEquals("Differs on another Testing Tool", todo.locator(".g-kind").innerText());
        assertTrue(todo.locator(".g-where").innerText().contains("on Playwright"), todo.locator(".g-where").innerText());
        assertTrue(todo.locator(".g-reason").innerText().contains("Passes on Vaadin 8, fails on Playwright at step 2"), todo.innerText());
        assertEquals("Start →", todo.locator(".g-go").innerText());
        shot("compared-home.png");
        // its view, on the map
        page.locator("#map-link").click();
        assertTrue(page.locator("main .g-view[aria-label='People'] .g-todo").innerText().contains("Passes on Vaadin 8"));
        page.locator("#crumb-back").click();

        todo.locator(".g-go").click();
        page.locator(".g-coach").waitFor();
        Locator card = page.locator(".g-card");
        assertTrue(card.innerText().contains("It ran on Vaadin 8 and on Playwright, in a Parity Check, and passed on Vaadin 8,"
                + " failed on Playwright"), card.innerText());

        page.locator("button.pri[data-stage='1']").click();
        Locator sides = card.locator(".g-side");
        assertEquals(2, sides.count());
        assertTrue(sides.nth(0).locator("h3").innerText().contains("Vaadin 8"), sides.nth(0).innerText());
        assertTrue(sides.nth(1).locator("h3").innerText().contains("Playwright"), sides.nth(1).innerText());
        // Playwright fails at step 2 and stops, so they part at step 3, where Vaadin 8 runs on
        assertTrue(sides.nth(1).locator("li.fails").innerText().contains("click button “Save”"));
        assertTrue(sides.nth(1).locator("li.fails").innerText().contains("failed here"));
        assertTrue(sides.nth(1).locator("li.part").innerText().contains("no more steps"));
        assertTrue(sides.nth(0).locator("li.part").innerText().contains("see notification “Saved”"));
        assertTrue(sides.nth(0).locator("li.part").innerText().contains("the runs part here"));
        assertEquals(3, sides.nth(0).locator("li").count());
        assertTrue(card.locator(".g-hint").innerText().contains("keep the Vaadin 8 app's visible texts"), card.innerText());
        shot("compared-both-runs.png");
        // each side opens its own run
        sides.nth(0).locator("a[data-scenario]").click();
        page.waitForFunction("() => location.hash.includes('scenario=')");
        assertTrue(page.url().contains("unified-evidence-vaadin8"), page.url());
        page.goBack();
        card.locator(".g-side").first().waitFor();

        // Recheck: both Testing Tools again, the migrated app compared with Vaadin 8
        page.locator("[data-stage='3']").first().click();
        card.locator("button[data-line]").click();
        Locator line = card.locator(".g-line code");
        line.waitFor();
        assertTrue(line.innerText().contains("-Dvaadin.testing.tool=vaadin8 -Dvaadin.testing.evidence-dir=target/unified-recheck/vaadin8; "),
                line.innerText());
        assertTrue(line.innerText().endsWith("-Dvaadin.testing.user-steps.compare-dir=target/unified-recheck/vaadin8"),
                line.innerText());
        assertTrue(card.innerText().contains("target/unified-recheck/playwright/report.html"), card.innerText());
    }

    @Test
    void whatAViewportLosesIsAToDoOnItsViewWhoseCoachShowsTheWidestAndThatSize() throws Exception {
        String measured = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png", "findings": [%s], "components": [%s]}}""";
        Path desktop = run("desktop", "playwright", scenario("playwright", "passed",
                "\"viewport\": {\"name\": \"desktop\", \"width\": 1280, \"height\": 720, \"fixed\": false},", "",
                measured.formatted("", "{\"line\": \"button “Pay”\", \"reach\": \"visible\"}")));
        Path phone = run("phone", "playwright", scenario("playwright", "passed",
                "\"viewport\": {\"name\": \"phone\", \"width\": 375, \"height\": 667, \"fixed\": false},", "",
                measured.formatted("", "{\"line\": \"button “Pay”\", \"reach\": \"clipped\", \"by\": \"div.footer\"}")));
        png(desktop.resolve("unified-evidence/EditPersonTest/edits/layout/001.png"), 640, 360);
        png(phone.resolve("unified-evidence/EditPersonTest/edits/layout/001.png"), 375, 667);

        assertEquals(0, compare(desktop, phone));
        openReport("");

        Locator todo = page.locator("#todos > li");
        assertTrue(todo.locator(".g-reason").innerText().contains("button “Pay” clipped by div.footer at phone 375 × 667"), todo.innerText());
        assertEquals("1. Keep a component within reach at phone 375 × 667", todo.locator(".g-name").textContent());
        assertEquals("Lost at a Viewport", todo.locator(".g-kind").innerText());
        shot("viewport-home.png");

        todo.locator(".g-go").click();
        page.locator(".g-coach").waitFor();
        page.locator("button.pri[data-stage='1']").click();
        Locator shots = page.locator(".g-card .g-shots figure");
        assertEquals(2, shots.count());
        assertTrue(shots.nth(0).innerText().contains("desktop 1280 × 720 (widest)"), shots.nth(0).innerText());
        assertTrue(shots.nth(1).innerText().contains("phone 375 × 667"), shots.nth(1).innerText());
        shots.nth(1).locator("img").evaluate("img => img.decode()");
        assertTrue((Boolean) shots.nth(1).locator("img").evaluate("img => img.naturalWidth === 375"),
                "the phone's screenshot, read from its run's directory");
        assertTrue((Boolean) shots.nth(0).locator("img").evaluate("img => img.decode().then(() => img.naturalWidth === 640)"));
        assertTrue(page.locator(".g-card .lost").innerText().contains("button “Pay”"));
        shot("viewport-both-sizes.png");

        // the cell of the Viewport Comparison, every point at every size
        page.locator(".g-card a[href*='view=viewports-playwright']").click();
        page.locator("#vp-detail .vp-shots").waitFor();

        openReport("#todo=1&stage=3");
        page.locator(".g-card button[data-line]").click();
        Locator line = page.locator(".g-card .g-line code");
        line.waitFor();
        assertTrue(line.innerText().contains("-Dvaadin.testing.viewport=phone:375x667"), line.innerText());
        assertTrue(line.innerText().contains("CompareRuns"), line.innerText());
    }

    private void shot(String name) {
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), name)).setFullPage(true));
        }
    }
}
