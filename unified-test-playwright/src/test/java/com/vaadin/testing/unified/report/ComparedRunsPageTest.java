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
        // screenshots for a person (-Dshots=<dir>) at twice the pixels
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
        return scenario("EditPersonTest", "edits", "Editing a person", tool, status, viewport, failure, steps);
    }

    private static String scenario(String testClass, String method, String name, String tool, String status,
            String viewport, String failure, String steps) {
        return """
                {"schemaVersion": 1, "testClass": "demo.%s", "testMethod": "%s",
                 "displayName": "%s", "tool": "%s", "status": "%s", "parityCheck": true,%s%s
                 "startedAt": "2026-11-16T10:00:05Z", "durationMs": 1,
                 "steps": [%s]}
                """.formatted(testClass, method, name, tool, status, viewport, failure, steps);
    }

    /** Another test of a run, in its own directory of the run's evidence. */
    private static void test(Path run, String dir, String json) throws Exception {
        Path test = run.resolve("unified-evidence").resolve(dir);
        Files.createDirectories(test.resolve("layout"));
        Files.writeString(test.resolve("user-steps.json"), json);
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
        // the Parity Check is its To-dos (#1057), its verdict a line over them, and Compare in the main menu (#1094)
        assertEquals("[home, all, compare]", rail.locator(".menu a").evaluateAll("items => items.map(i => i.dataset.item)").toString());
        assertEquals("1 difference", page.locator("#rail a[data-item=compare] .count").innerText());
        Locator side = page.locator("#side");
        Locator verdict = page.locator("main .g-compared");
        assertTrue(verdict.innerText().startsWith("Browserless compared with Vaadin 8: Parity: 0 of 1 test pass on both apps"),
                verdict.innerText());
        assertTrue(page.locator("#todos > li").innerText().contains("Passes on Vaadin 8, fails on Browserless"),
                page.locator("#todos > li").innerText());
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "parity.png")));
        }

        // the Compare page: the old app first, Only differences on, the verdict above the table (#1094)
        page.locator("#rail a[data-item=compare]").click();
        assertEquals("Compare the old app and the migrated one", page.locator("main h2.view-title").innerText());
        assertTrue(page.locator("main .cmp-verdict").innerText().startsWith("Parity: 0 of 1 test pass on both apps"),
                page.locator("main .cmp-verdict").innerText());
        assertEquals("1 test ran on both. It ends differently.", page.locator("main .cmp-sentence").innerText());
        assertEquals(List.of("Test", "Vaadin 8\nreference · the old app", "Browserless\nthe migrated app · no browser", "Both runs"),
                page.locator("table.mx thead th").allInnerTexts().stream().map(String::strip).toList());
        Locator row = page.locator("table.mx tbody tr.diff");
        assertEquals(1, page.locator("table.mx tbody tr").count());
        assertEquals(List.of("✓ passed", "✘ failed at step 2"), row.locator("td.c").allInnerTexts().stream().map(String::strip).toList());
        assertEquals("See both →", row.locator("td.see a").innerText());
        page.locator("#rail a[data-item=all]").click();

        // every test of both runs, each with its Testing Tool and its To-do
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
    void viewportsAreTheComparePageWhoseCellsSayInWordsWhatEachSizeDidAndOpenThatRun() throws Exception {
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
        String desktop1280 = "\"viewport\": {\"name\": \"desktop\", \"width\": 1280, \"height\": 720, \"fixed\": false},";
        String phone375 = "\"viewport\": {\"name\": \"phone\", \"width\": 375, \"height\": 667, \"fixed\": false},";
        Path desktop = run("desktop", "playwright", scenario("playwright", "passed", desktop1280, "", desktopSteps));
        Path phone = run("phone", "playwright", scenario("playwright", "failed", phone375, "", phoneSteps));
        // a test that runs the same at both sizes
        test(desktop, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "playwright", "passed", desktop1280, "", OPEN));
        test(phone, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "playwright", "passed", phone375, "", OPEN));
        png(desktop.resolve("unified-evidence/EditPersonTest/edits/layout/001.png"), 640, 360);
        png(phone.resolve("unified-evidence/EditPersonTest/edits/layout/001.png"), 375, 667);

        assertEquals(0, compare(desktop, phone));
        assertFalse(Files.exists(dir.resolve("compared/viewport-comparison.html")));
        // the Viewports table of before is the Compare page now (#1094): its old link opens it
        openReport("#view=viewports-playwright");

        assertEquals("Compare 2 Viewports on Playwright", page.locator("main h2.view-title").innerText());
        // its line of what it is for and what to do next, its words underlined (#1084)
        assertTrue(page.locator("main #intro").innerText().contains("Next: pick a cell to open that test on that run"),
                page.locator("main #intro").innerText());
        assertEquals("[Test, Viewport, Layout Finding]",
                page.locator("main #intro .term").evaluateAll("ts => ts.map(t => t.dataset.term)").toString());
        // runs compared at Viewports have something to compare: Compare in the main menu, with its count in words (#1081)
        assertEquals("1 difference", page.locator("#rail a[data-item=compare] .count").innerText());
        assertEquals("page", page.locator("#rail a[data-item=compare]").getAttribute("aria-current"));
        assertEquals(List.of("Compare"), page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList());
        assertEquals("2 tests ran at both sizes. 1 ends the same; 1 ends differently.", page.locator("main .cmp-sentence").innerText());
        assertEquals(List.of("Test", "desktop 1280 × 720\nreference · the widest", "phone 375 × 667\non Playwright", "Both runs"),
                page.locator("table.mx thead th").allInnerTexts().stream().map(String::strip).toList());

        // only the test that differs, highlighted, its cells in words, with its Layout Finding beside
        Locator rows = page.locator("table.mx tbody tr");
        assertEquals(1, rows.count());
        assertEquals("diff", rows.first().getAttribute("class"));
        assertEquals("✓ passed", rows.first().locator("td.c").nth(0).innerText());
        assertEquals("✘ failed at step 2 · lost a component · 1 Layout Finding · other steps from step 2",
                rows.first().locator("td.c").nth(1).innerText());
        assertEquals("See both →", rows.first().locator("td.see a").innerText());
        shot("compare-viewports.png");

        // All: every test
        page.locator("#all-tests").click();
        page.waitForFunction("() => location.hash.includes('all=1')");
        assertEquals(2, rows.count());
        assertEquals("same", rows.nth(1).getAttribute("class"));
        assertEquals(List.of("✓ passed", "✓ passed"), rows.nth(1).locator("td.c").allInnerTexts().stream().map(String::strip).toList());

        // a cell opens that test at that Viewport, Back returns to the Compare page as it was
        rows.first().locator("td.c a").nth(1).click();
        page.waitForFunction("() => location.hash.includes('scenario=')");
        assertTrue(page.url().contains("unified-evidence-phone"), page.url());
        assertEquals(List.of("Compare", "Test details"), page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList());
        page.locator("#crumb-back").click();
        page.locator("table.mx").waitFor();
        assertEquals(2, rows.count());

        // See both: the lost button's To-do, on both sizes, from where it comes back to Compare
        rows.first().locator("td.see a").click();
        Locator shots = page.locator(".g-card .g-shots figure");
        shots.first().waitFor();
        assertEquals(2, shots.count());
        assertEquals("Both sizes", page.locator(".g-tabs [aria-selected=true]").innerText().strip());
        assertEquals("← Back to Compare", page.locator("#crumb-back").innerText());
        page.locator(".g-tabs [data-tab=both]").click();
        Locator sides = page.locator(".g-card .g-side");
        assertEquals(2, sides.count());
        assertTrue(sides.nth(0).locator("h3").innerText().contains("desktop 1280 × 720"), sides.nth(0).innerText());
        assertTrue(sides.nth(1).locator("li.part").innerText().contains("open the drawer"), sides.nth(1).innerText());
        assertTrue(sides.nth(0).locator("li.part").innerText().contains("click side nav item “Plan”"), sides.nth(0).innerText());
        page.locator("#crumb-back").click();
        page.locator("table.mx").waitFor();
    }

    @Test
    void aViewportCellAndAViewportToDoShowEveryPointAtEachSizeWithWhatIsLostExplainedAndWhereTheStepsPart() throws Exception {
        String desktopSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png", "findings": [],
                  "components": [{"line": "button “Save”", "reach": "visible"}, {"line": "button “Menu”", "reach": "visible"},
                                 {"line": "button “Export”", "reach": "visible"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Edit”", "verb": "click", "status": "passed",
                 "layout": {"point": 2, "screenshot": "layout/002.png", "findings": [],
                  "components": [{"line": "button “Pay”", "reach": "visible"}]}},
                {"type": "step", "index": "3", "number": 3, "text": "click side nav item “Plan”", "verb": "click", "status": "passed",
                 "layout": {"point": 3, "findings": [], "components": []}}""";
        String phoneSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png",
                  "findings": [{"kind": "scroll", "text": "the page scrolls sideways by 40 px", "box": [0, 0, 375, 667]}],
                  "components": [{"line": "button “Save”", "reach": "visible"},
                                 {"line": "button “Menu”", "reach": "hidden", "by": "the AppLayout drawer"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Edit”", "verb": "click", "status": "passed",
                 "layout": {"point": 2, "screenshot": "layout/002.png", "findings": [],
                  "components": [{"line": "button “Pay”", "reach": "clipped", "by": "div.footer"}]}},
                {"type": "step", "index": "3", "number": 3, "text": "open the drawer", "verb": "open", "status": "passed",
                 "layout": {"point": 3, "findings": [], "components": []}}""";
        Path desktop = run("desktop", "playwright", scenario("playwright", "passed",
                "\"viewport\": {\"name\": \"desktop\", \"width\": 1280, \"height\": 720, \"fixed\": false},", "", desktopSteps));
        Path phone = run("phone", "playwright", scenario("playwright", "passed",
                "\"viewport\": {\"name\": \"phone\", \"width\": 375, \"height\": 667, \"fixed\": false},", "", phoneSteps));
        for (String n : List.of("001", "002")) {
            png(desktop.resolve("unified-evidence/EditPersonTest/edits/layout/" + n + ".png"), 640, 360);
            png(phone.resolve("unified-evidence/EditPersonTest/edits/layout/" + n + ".png"), 375, 667);
        }
        assertEquals(0, compare(desktop, phone));

        // a Compare cell at a Viewport: Test details at that size, At each Viewport in its side panel (#1097)
        openReport("#view=compare");
        page.locator("table.mx tbody tr").first().locator("td.c a").nth(1).click();
        page.waitForFunction("() => location.hash.includes('unified-evidence-phone')");
        Locator part = page.locator("#side .vp-part");
        assertEquals("At each Viewport", part.locator("h3").innerText().strip());
        assertEquals("[Viewport, Layout Finding, Step]",
                part.locator(".term").evaluateAll("ts => ts.map(t => t.dataset.term)").toString());
        Locator points = part.locator(".vp-point");
        assertEquals(3, points.count());
        // every measuring point, with its step
        assertTrue(points.nth(0).locator("summary").innerText().startsWith("Point 1 · step 1: open People"), points.nth(0).innerText());
        assertTrue(points.nth(1).locator("summary").innerText().startsWith("Point 2 · step 2: click button “Edit”"), points.nth(1).innerText());
        assertTrue(points.nth(2).locator("summary").innerText().startsWith("Point 3 · step 3: click side nav item “Plan”"), points.nth(2).innerText());
        // point 1: its Layout Finding, the lost button and the one the AppLayout drawer hides, explained, not lost
        assertEquals("⚠ the page scrolls sideways by 40 px at phone 375 × 667", points.nth(0).locator(".finding").innerText());
        assertEquals("− button “Export” missing at phone 375 × 667, needs review", points.nth(0).locator(".lost").innerText());
        assertTrue(points.nth(0).locator(".explained").innerText().startsWith(
                "◌ button “Menu” hidden in the AppLayout drawer at phone 375 × 667: explained"), points.nth(0).locator(".explained").innerText());
        assertEquals(2, points.nth(0).locator(".vp-shots figure").count());
        assertTrue(points.nth(0).locator("figure").nth(0).innerText().contains("desktop 1280 × 720 (widest)"));
        assertTrue((Boolean) points.nth(0).locator("figure img").nth(1).evaluate("img => img.decode().then(() => img.naturalWidth === 375)"));
        assertEquals("− button “Pay” clipped by div.footer at phone 375 × 667, needs review", points.nth(1).locator(".lost").innerText());
        // the step where the sizes' steps part, and the point after it, not compared
        assertEquals("⑂ At phone 375 × 667 the steps part from the widest’s at step 3: open the drawer where the widest has "
                + "click side nav item “Plan”. The points after it aren’t compared at phone 375 × 667.", part.locator(".vp-fork").innerText());
        assertTrue(points.nth(2).innerText().contains("not compared"), points.nth(2).innerText());
        // a point's step picks it
        points.nth(1).locator("button.vp-step").click();
        assertEquals("2", page.locator("#side .sstep.sel").getAttribute("data-i"));
        shot("viewport-test-details.png");

        // See both: the Viewport's To-do, Both sizes: the same part, the point it is about open, the others folded
        page.locator("#crumb-back").click();
        page.locator("table.mx tbody tr").first().locator("td.see a").click();
        Locator sizes = page.locator(".g-card .vp-part");
        sizes.waitFor();
        assertEquals("Both sizes", page.locator(".g-tabs [aria-selected=true]").innerText().strip());
        assertEquals("At each Viewport", sizes.locator("h3").innerText().strip());
        assertEquals(3, sizes.locator(".vp-point").count());
        assertEquals(1, sizes.locator(".vp-point[open]").count());
        Locator about = sizes.locator(".vp-point[open]");
        assertTrue(about.locator(".lost").first().innerText().contains("at phone 375 × 667, needs review"), about.innerText());
        assertTrue(sizes.locator(".vp-point").nth(0).locator(".explained").innerText().contains("button “Menu”"));
        assertTrue(sizes.locator(".vp-fork").innerText().contains("at step 3: open the drawer"));
        assertTrue(sizes.locator(".vp-point").nth(2).innerText().contains("not compared"));
        shot("viewport-todo-both-sizes.png");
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
        // each in the shared steps list (#1094): Playwright fails at step 2 and stops, so they part at step 3, where
        // Vaadin 8 runs on
        assertTrue(sides.nth(0).locator("h3").innerText().contains("reference · passed"), sides.nth(0).innerText());
        assertTrue(sides.nth(1).locator("h3").innerText().contains("failed at step 2"), sides.nth(1).innerText());
        assertTrue(sides.nth(1).locator("li.fails").innerText().contains("click button “Save”"));
        assertTrue(sides.nth(1).locator("li.fails").innerText().contains("✘ failed"));
        assertTrue(sides.nth(1).locator("li.part").innerText().contains("no more steps"));
        assertTrue(sides.nth(1).locator("li.part").innerText().contains("⑂ the runs part here"));
        assertTrue(sides.nth(0).locator("li.part").innerText().contains("see notification “Saved”"));
        assertTrue(sides.nth(0).locator("li.part").innerText().contains("⑂ the runs part here"));
        assertEquals(3, sides.nth(0).locator("li").count());
        assertEquals("Step 3 didn’t run.", sides.nth(1).locator(".steps + p").innerText());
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
    void twoTestingToolsAreOneTableOfTestsAndRunsWhoseDifferenceOpensBothRunsPartingAtTheSameStep() throws Exception {
        String save = """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "passed"},
                {"type": "step", "index": "3", "number": 3, "text": "see notification “Saved”", "verb": "see", "status": "passed"}""";
        Path browserless = run("browserless", "browserless", scenario("browserless", "passed", "", "", OPEN + save));
        Path playwright = run("playwright", "playwright", scenario("playwright", "failed", "", """
                 "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "stepIndex": "3",
                             "expected": "notification “Saved”", "found": "none"},""", OPEN + """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save all”", "verb": "click", "status": "passed"},
                {"type": "step", "index": "3", "number": 3, "text": "see notification “Saved”", "verb": "see", "status": "failed"}"""));
        // a test that runs the same on both, and one that ran on Browserless only
        test(browserless, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "browserless", "passed", "", "", OPEN));
        test(playwright, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "playwright", "passed", "", "", OPEN));
        test(browserless, "PeopleTest/sorts", scenario("PeopleTest", "sorts", "Sorting people", "browserless", "passed", "", "", OPEN));

        assertEquals(0, compare(browserless, playwright));
        openReport("");

        // Compare in the main menu, its count in words, and a link to it under the To-dos
        assertEquals("1 difference", page.locator("#rail a[data-item=compare] .count").innerText());
        assertTrue(page.locator("#compare-link").innerText().contains("1 difference"), page.locator("#compare-link").innerText());
        page.locator("#rail a[data-item=compare]").click();
        assertEquals("Compare two Testing Tools", page.locator("main h2.view-title").innerText());
        assertTrue(page.locator("main #intro").innerText().contains("Every test on each of two Testing Tools, one row each, the reference first."),
                page.locator("main #intro").innerText());
        assertEquals(List.of("Compare"), page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList());
        assertEquals("2 tests ran on both. 1 ends the same; 1 ends differently. 1 test ran on Browserless only, so it can’t be compared.",
                page.locator("main .cmp-sentence").innerText());
        assertEquals(List.of("Test", "Browserless\nreference · no browser", "Playwright", "Both runs"),
                page.locator("table.mx thead th").allInnerTexts().stream().map(String::strip).toList());

        // Only differences: the one test that differs, highlighted, with what its To-do says
        assertEquals("true", page.locator("#only-differences").getAttribute("aria-pressed"));
        assertEquals("Only differences 1", page.locator("#only-differences").innerText());
        assertEquals("All 3", page.locator("#all-tests").innerText());
        Locator rows = page.locator("table.mx tbody tr");
        assertEquals(1, rows.count());
        Locator diff = rows.first();
        assertEquals("diff", diff.getAttribute("class"));
        assertTrue(diff.locator("th").innerText().startsWith("Editing a person\nEditPersonTest › edits\nPasses on Browserless, fails on Playwright at step 3"),
                diff.locator("th").innerText());
        assertEquals(List.of("✓ passed", "✘ failed at step 3"), diff.locator("td.c").allInnerTexts().stream().map(String::strip).toList());
        shot("compare-tools.png");

        // All: every test, the one that ran on Browserless only not run on Playwright
        page.locator("#all-tests").click();
        assertEquals(3, rows.count());
        assertEquals(List.of("✓ passed", "✓ passed"), rows.nth(1).locator("td.c").allInnerTexts().stream().map(String::strip).toList());
        assertEquals(List.of("✓ passed", "not run"), rows.nth(2).locator("td.c").allInnerTexts().stream().map(String::strip).toList());
        assertEquals("same", rows.nth(2).getAttribute("class"));
        shot("compare-tools-all.png");

        // a cell opens Test details for that test on that run, whose Back returns to Compare
        diff.locator("td.c a").nth(1).click();
        page.waitForFunction("() => location.hash.includes('scenario=')");
        assertTrue(page.url().contains("unified-evidence-playwright"), page.url());
        assertTrue(page.locator("#side").innerText().contains("On Playwright"), page.locator("#side").innerText());
        assertEquals(List.of("Compare", "Test details"), page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList());
        assertEquals("← Back to Compare", page.locator("#crumb-back").innerText());
        page.locator("#crumb-back").click();
        page.locator("table.mx").waitFor();
        assertEquals(3, rows.count(), "All, as it was left");
        page.locator("#only-differences").click();
        assertEquals(1, rows.count());

        // See both: the To-do's Both runs, each run a panel of its steps, parting at step 2 in both
        diff.locator("td.see a").click();
        page.locator(".g-coach").waitFor();
        assertTrue(page.url().contains("tab=both"), page.url());
        assertEquals("Both runs", page.locator(".g-tabs [aria-selected=true]").innerText().strip());
        assertEquals(List.of("Compare", "1. Make a test end the same on Browserless"),
                page.locator("#crumbs li").allInnerTexts().stream().map(String::strip).toList());
        assertEquals("page", page.locator("#rail a[data-item=compare]").getAttribute("aria-current"));
        Locator sides = page.locator(".g-card .g-side");
        assertEquals(2, sides.count());
        assertTrue(sides.nth(0).locator("h3").innerText().contains("Browserless"), sides.nth(0).innerText());
        assertTrue(sides.nth(1).locator("h3").innerText().contains("Playwright"), sides.nth(1).innerText());
        assertEquals("The runs take the same steps up to step 1, then part at step 2.", page.locator("#tab-panel > p").first().innerText());
        for (int k = 0; k < 2; k++) {
            Locator part = sides.nth(k).locator("li.part");
            assertEquals(1, part.count());
            assertEquals("2", part.locator(".num").innerText());
            assertTrue(part.innerText().contains("⑂ the runs part here"), part.innerText());
        }
        assertTrue(sides.nth(0).locator("li.part").innerText().contains("click button “Save”"));
        assertTrue(sides.nth(1).locator("li.part").innerText().contains("click button “Save all”"));
        assertTrue(sides.nth(1).locator("li.fails").innerText().contains("Expected notification “Saved”, found none."),
                sides.nth(1).locator("li.fails").innerText());
        assertEquals(List.of("This test on Browserless →", "This test on Playwright →"),
                sides.locator("a[data-scenario]").allInnerTexts().stream().map(String::strip).toList());
        shot("compare-both-runs.png");
        // each panel opens that test on that run; Back returns to the To-do, and the To-do's Back to Compare
        sides.nth(0).locator("a[data-scenario]").click();
        page.waitForFunction("() => location.hash.includes('scenario=')");
        assertTrue(page.url().contains("unified-evidence-browserless"), page.url());
        page.locator("#crumb-back").click();
        sides.first().waitFor();
        assertEquals("← Back to Compare", page.locator("#crumb-back").innerText());
        page.locator("#crumb-back").click();
        page.locator("table.mx").waitFor();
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

        // every test at every Viewport, on the Compare page
        page.locator(".g-card a[data-view-link=compare]").click();
        page.locator("table.mx").waitFor();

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
