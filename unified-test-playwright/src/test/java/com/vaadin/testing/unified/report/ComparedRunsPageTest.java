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
    private final List<String> problems = new ArrayList<>();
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
    void aParityCheckOpensFirstAndEachScenarioOpensFromItsOwnRunWithItsTexts() throws Exception {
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

        Locator side = page.locator("#side");
        assertTrue(side.locator(".runhead").innerText().contains("Runs compared"), side.innerText());
        assertTrue(side.locator(".runs").innerText().contains("Vaadin 8 (reference)"), side.innerText());
        assertTrue(side.locator(".runs").innerText().contains("Browserless"), side.innerText());
        Locator group = side.locator("#compare-group");
        assertTrue(group.innerText().contains("Compare"), group.innerText());
        assertTrue(group.locator("vaadin-side-nav-item[data-view='compare-browserless-vaadin8']").isVisible());
        assertFalse(page.locator("a[href='summary.json']").isVisible(), "a comparison has no summary.json of its own");

        // the Parity Check is the view it opens on: the scenario that fails on the migrated app only
        assertEquals("Parity Check", page.locator("main h2.view-title").innerText());
        Locator grid = page.locator("#grid");
        assertTrue(grid.innerText().contains("failed on Browserless, passed on Vaadin 8"), grid.innerText());
        assertTrue(grid.innerText().contains("Browserless"), grid.innerText());
        if (System.getProperty("shots") != null) {
            page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(System.getProperty("shots"), "parity.png")));
        }

        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Editing a person")).first()
                .click();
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
        openReport("");

        assertEquals("Viewports on Playwright", page.locator("main h2.view-title").innerText());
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
}
