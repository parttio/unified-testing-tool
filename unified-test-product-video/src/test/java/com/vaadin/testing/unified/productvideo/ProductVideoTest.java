package com.vaadin.testing.unified.productvideo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.HasEscapeHatch;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.playwright.PlaywrightPace;
import com.vaadin.testing.unified.playwright.PlaywrightRecording;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A Product Video's narration and callouts, drawn into the page and kept out of the test's way (ADR 0042). */
class ProductVideoTest {

    private static Playwright playwright;
    private static Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeAll
    static void launch() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void quit() {
        if (playwright != null) {
            playwright.close();
        }
    }

    @BeforeEach
    void open() {
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(800, 600));
        page = context.newPage();
        // a button where the caption is drawn, at the bottom centre, that counts its clicks
        page.setContent("""
                <body style="margin:0;height:100vh">
                  <button id="save" style="position:absolute;left:340px;bottom:40px;width:120px;height:40px"
                          onclick="this.dataset.clicks = (+this.dataset.clicks || 0) + 1">Save</button>
                </body>""");
    }

    @AfterEach
    void close() {
        context.close();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> state() {
        return (Map<String, Object>) page.evaluate("() => window[Symbol.for('vaadin.unified.productVideo')].state()");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> callouts() {
        return (List<Map<String, Object>>) state().get("callouts");
    }

    private static double number(Object value) {
        return ((Number) value).doubleValue();
    }

    @Test
    void aNarrationLineIsTheCaptionUntilTheNext() {
        ProductVideo video = ProductVideo.drawing(page);
        video.narrate("Open a person to edit them", Duration.ZERO);
        assertEquals("Open a person to edit them", state().get("caption"));

        video.narrate("Save keeps your changes", Duration.ZERO);
        assertEquals("Save keeps your changes", state().get("caption"));

        video.endNarration();
        assertNull(state().get("caption"));
    }

    @Test
    void theCaptionGoesToTheTopWhenAsked() {
        ProductVideo video = ProductVideo.drawing(page).captionsAt(ProductVideo.CaptionPlace.TOP);
        video.narrate("Up here, away from the notifications", Duration.ZERO);
        assertEquals("TOP", state().get("captionAt"));

        video.captionsAt(ProductVideo.CaptionPlace.BOTTOM).narrate("Back down", Duration.ZERO);
        assertEquals("BOTTOM", state().get("captionAt"));
    }

    @Test
    void withCaptionsOffALineIsHeldButNotDrawn() {
        ProductVideo video = ProductVideo.drawing(page);
        video.narrate("Shown", Duration.ZERO);
        video.captions(false);
        assertNull(state().get("caption"), "turning them off takes the caption shown away");

        long start = System.nanoTime();
        video.narrate("Not drawn, still held");
        long held = (System.nanoTime() - start) / 1_000_000;
        assertNull(state().get("caption"));
        assertTrue(held >= ProductVideo.readingTime("Not drawn, still held").toMillis(), "held " + held + " ms");
    }

    @Test
    void aTitleCardCoversThePageWhileItIsHeldThenGoes() throws Exception {
        ProductVideo video = ProductVideo.drawing(page);
        video.narrate("Under the card", Duration.ZERO);
        video.annotate(page.locator("#save"), "Also under it", Duration.ZERO);
        // read the overlay from another thread while the title holds the test's
        Thread title = new Thread(() -> video.title("Editing a profile", "What's new in 25.4", Duration.ofMillis(1500)));
        title.start();
        Thread.sleep(700);
        Map<String, Object> seen = state();
        title.join();

        assertEquals(Map.of("text", "Editing a profile", "subtitle", "What's new in 25.4"), seen.get("title"));
        assertNull(state().get("title"), "taken away after its hold");
        assertEquals("Under the card", state().get("caption"), "the caption is still there");
    }

    @Test
    void anOutroStaysSoTheVideoEndsOnIt() {
        ProductVideo video = ProductVideo.drawing(page);
        long start = System.nanoTime();
        video.outro("Try it", "in 25.4");
        long held = (System.nanoTime() - start) / 1_000_000;
        assertTrue(held >= 2000, "held " + held + " ms");
        assertEquals(Map.of("text", "Try it", "subtitle", "in 25.4"), state().get("title"));
    }

    @Test
    void aTitleCardIsHeldAtLeastTwoSeconds() {
        ProductVideo video = ProductVideo.drawing(page);
        long start = System.nanoTime();
        video.title("Hi");
        long held = (System.nanoTime() - start) / 1_000_000;
        assertTrue(held >= 2000, "held " + held + " ms");
    }

    @Test
    void aSceneRunsAtItsPaceThenGoesBack() {
        PlaywrightPace pace = new PlaywrightPace();
        pace.set(Duration.ofMillis(5), Duration.ZERO);
        ProductVideo video = ProductVideo.drawing(page, pace);
        Duration[] during = new Duration[2];
        video.scene(ProductVideo.Pace.SLOW, () -> {
            during[0] = pace.beforeAction();
            during[1] = pace.perKey();
        });
        assertEquals(Duration.ofMillis(600), during[0]);
        assertEquals(Duration.ofMillis(80), during[1]);
        assertEquals(Duration.ofMillis(5), pace.beforeAction(), "the pace before, again");
        assertEquals(Duration.ZERO, pace.perKey());
    }

    @Test
    void aSceneThatFailsStillGoesBackToThePaceBefore() {
        PlaywrightPace pace = new PlaywrightPace();
        ProductVideo video = ProductVideo.drawing(page, pace);
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> video.scene(ProductVideo.Pace.SLOW, () -> { throw new IllegalStateException("a failed check"); }));
        assertEquals(Duration.ZERO, pace.beforeAction());
        assertEquals(Duration.ZERO, pace.perKey());
    }

    @Test
    void withoutARecordingASceneRunsAtTheTestsSpeed() {
        UnifiedPage unrecorded = (UnifiedPage) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { UnifiedPage.class }, (proxy, method, args) -> switch (method.getName()) {
                    case "tryUnwrap" -> args[0] == Page.class ? Optional.of(page)
                            : args[0] == PlaywrightPace.class ? Optional.of(new PlaywrightPace()) : Optional.empty();
                    case "toString" -> "an unrecorded page";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        ProductVideo video = ProductVideo.of(unrecorded);
        boolean[] ran = { false };
        video.scene(ProductVideo.Pace.SLOW, () -> ran[0] = true);
        assertTrue(ran[0]);
    }

    @Test
    void aPaceCantBeNegative() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new ProductVideo.Pace(Duration.ofMillis(-1), Duration.ZERO));
    }

    @Test
    void theOverlayKeepsOutOfTheTestsWay() {
        ProductVideo video = ProductVideo.drawing(page);
        video.narrate("Save your profile", Duration.ZERO);
        video.annotate(page.locator("#save"), "New in 25.4", Duration.ZERO);

        // lookups don't meet it: a closed shadow root outside <body>
        assertEquals(0, page.getByText("Save your profile").count());
        assertEquals(0, page.getByText("New in 25.4").count());
        assertEquals(1, page.locator("body > *").count(), "nothing added to the body");
        assertEquals("UNIFIED-PRODUCT-VIDEO", page.evaluate("() => document.documentElement.lastElementChild.tagName"));
        // a click under the caption and the callout reaches the button, as the layout checks' hit test does
        page.locator("#save").click(new Locator.ClickOptions().setTimeout(2000));
        assertEquals("1", page.locator("#save").getAttribute("data-clicks"));
        assertEquals("save", page.evaluate("() => document.elementFromPoint(400, 540).id"));
    }

    @Test
    void aCalloutOutlinesItsComponentFollowsItAndIsRemoved() {
        ProductVideo video = ProductVideo.drawing(page);
        ProductVideo.Annotation callout = video.annotate(page.locator("#save"), "New in 25.4", Duration.ZERO);

        @SuppressWarnings("unchecked")
        Map<String, Object> box = (Map<String, Object>) callouts().get(0).get("box");
        assertEquals("New in 25.4", callouts().get(0).get("text"));
        assertEquals(340 - 6, number(box.get("left")), 0.5, "around the button, with room for its border");
        assertEquals(120 + 2 * 6, number(box.get("width")), 0.5);

        // the component moves: the callout follows it on the next frames
        page.evaluate("() => document.getElementById('save').style.left = '100px'");
        page.waitForFunction("() => window[Symbol.for('vaadin.unified.productVideo')].state().callouts[0].box.left < 100");

        callout.remove();
        assertTrue(callouts().isEmpty());
        callout.remove(); // twice is nothing
    }

    @Test
    void aCalloutOutlinesThePartPickedInsideItsComponent() {
        // a legend item drawn as SVG in a chart's shadow root, and the same words elsewhere on the page
        page.evaluate("""
                () => {
                  const chart = document.createElement('x-chart');
                  chart.style.cssText = 'position:absolute;left:100px;top:100px;width:400px;height:200px';
                  chart.attachShadow({ mode: 'open' }).innerHTML = `<svg width="400" height="200">
                    <text x="50" y="175">Wind</text>
                    <text x="250" y="175">Spot price</text></svg>`;
                  document.body.append(chart, 'Wind');
                }""");
        ProductVideo video = ProductVideo.drawing(page);
        video.annotate(component(page.locator("x-chart")), chart -> chart.getByText("Wind"), "Wind, hour by hour",
                Duration.ZERO);

        assertEquals("Wind, hour by hour", callouts().get(0).get("text"));
        @SuppressWarnings("unchecked")
        Map<String, Object> box = (Map<String, Object>) callouts().get(0).get("box");
        assertEquals(100 + 50 - 6, number(box.get("left")), 2, "around the legend item, not the chart");
        assertTrue(number(box.get("top")) > 100 + 140, "at the legend, under the plot: " + box);
        assertTrue(number(box.get("width")) < 100, "as wide as its words: " + box);
    }

    /** A component whose Escape Hatch gives the locator, as the Playwright adapter's do. */
    private static HasEscapeHatch component(Locator locator) {
        return new HasEscapeHatch() {
            @Override
            public <T> T unwrap(Class<T> type) {
                return tryUnwrap(type).orElseThrow();
            }

            @Override
            public <T> Optional<T> tryUnwrap(Class<T> type) {
                return type.isInstance(locator) ? Optional.of(type.cast(locator)) : Optional.empty();
            }
        };
    }

    @Test
    void aCalloutOnAComponentThatIsGoneIsHiddenAndClearedWithTheOthers() {
        ProductVideo video = ProductVideo.drawing(page);
        video.annotate(page.locator("#save"), "", Duration.ZERO);
        video.annotate(page.locator("body"), "The whole page", Duration.ZERO);
        page.evaluate("() => document.getElementById('save').remove()");
        page.waitForFunction("() => !window[Symbol.for('vaadin.unified.productVideo')].state().callouts[0].shown");

        video.clearAnnotations();
        assertTrue(callouts().isEmpty());
    }

    @Test
    void aLineHoldsTheRunForItsReadingTime() {
        ProductVideo video = ProductVideo.drawing(page);
        long start = System.nanoTime();
        video.narrate("Five words to read here");
        long held = (System.nanoTime() - start) / 1_000_000;
        assertTrue(held >= ProductVideo.readingTime("Five words to read here").toMillis(), "held " + held + " ms");
    }

    @Test
    void aLineOfNumbersHoldsTheRunLongEnoughForAVoiceToSayIt() {
        ProductVideo video = ProductVideo.drawing(page);
        long start = System.nanoTime();
        video.narrate("Own average 12.5 cents, market 13.5: an impact of minus 1 cent per kWh.");
        long held = (System.nanoTime() - start) / 1_000_000;
        // eSpeak NG says it in 7.4 s, and the voice script speeds a line up at most 1.3 times (#1201)
        assertTrue(held >= 7380 / 1.3, "held " + held + " ms");
    }

    @Test
    void theNarrationTimeFitsAVoiceSpedUpAtMostAsTheScriptDoes() {
        // how long eSpeak NG takes to say each line, at the voice script's speed (#1201)
        Map<String, Integer> spokenMillis = Map.of(
                "Save keeps your changes", 1900,
                "Only differences: one test passes on Browserless, and fails on Playwright.", 4880,
                "In 2022 the price was 8.5 cents per kWh.", 5100,
                "Pick a year: 2022, 2023 or 2024.", 6300,
                "Your consumption: 1,254 kWh in January, 98 kWh in July.", 7700,
                "The total is $1,099.50, taxes included.", 5300,
                "The spot price rose 45% between 17:00 and 19:00.", 6000,
                "Configuration, authentication and internationalization are ready out of the box.", 4900);
        spokenMillis.forEach((line, spoken) -> {
            long held = ProductVideo.narrationTime(line).toMillis();
            assertTrue(held >= spoken / 1.3, line + " is held " + held + " ms, said in " + spoken + " ms");
            assertTrue(held <= spoken * 1.3, line + " is held " + held + " ms, far longer than " + spoken + " ms");
        });
    }

    @Test
    void theNarrationTimeIsNeverShorterThanTheReadingTime() {
        assertEquals(Duration.ZERO, ProductVideo.narrationTime("  "));
        assertEquals(Duration.ofMillis(1500), ProductVideo.narrationTime("Save"));
        assertEquals(Duration.ofMillis(800 + 250 * 10), ProductVideo.narrationTime("Click a bar to see that day, hour by hour."));
    }

    @Test
    void theReadingTimeGrowsWithTheWords() {
        assertEquals(Duration.ZERO, ProductVideo.readingTime("  "));
        assertEquals(Duration.ofMillis(1500), ProductVideo.readingTime("Save"));
        assertEquals(Duration.ofMillis(800 + 250 * 8), ProductVideo.readingTime("Open a person, then save their new name"));
    }

    @Test
    void withoutARecordingNothingIsDrawnAndNothingWaits() {
        ProductVideo video = ProductVideo.of(page);
        assertFalse(video.isRecording());
        long start = System.nanoTime();
        video.narrate("A long line that would be held for a while if it were recorded");
        video.annotate(page.locator("#save"), "Not drawn", Duration.ofSeconds(5)).close();
        video.clearAnnotations();
        video.endNarration();
        video.title("Not drawn either");
        video.outro("Nor this");
        assertTrue(System.nanoTime() - start < 1_000_000_000L, "no hold");
        assertEquals(false, page.evaluate("() => Symbol.for('vaadin.unified.productVideo') in window"));
    }

    @Test
    void onATestingToolWithoutPlaywrightEveryCallDoesNothing() {
        UnifiedPage browserless = (UnifiedPage) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { UnifiedPage.class }, (proxy, method, args) -> switch (method.getName()) {
                    case "tryUnwrap" -> Optional.empty();
                    case "toString" -> "a Browserless page";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        ProductVideo video = ProductVideo.of(browserless);
        assertFalse(video.isRecording());
        video.narrate("Nothing to draw on");
        video.annotate(browserless, "Nor here").remove();
        video.annotate(browserless, part -> fail("no part to look for without a browser"), "Nor on a part").remove();
    }

    @Test
    void aSavedVideoIsKeptAsItsFileWhenThePageCloses(@TempDir Path dir) throws Exception {
        BrowserContext recorded = browser.newContext(new Browser.NewContextOptions().setViewportSize(640, 360)
                .setRecordVideoDir(dir.resolve("raw")).setRecordVideoSize(640, 360));
        Page p = recorded.newPage();
        Path file = dir.resolve("docs/videos/edit-profile.webm");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "an older recording");
        ProductVideo video = ProductVideo.of(p).saveAs(file);
        p.setContent("<button>Save</button>");
        video.narrate("Recorded", Duration.ofMillis(300));
        assertTrue(Files.readString(file).equals("an older recording"), "kept only once the page closes");

        recorded.close();
        Path evidence = dir.resolve("video.webm");
        p.video().saveAs(evidence); // as the Playwright adapter keeps the test's own, after
        byte[] head = java.util.Arrays.copyOf(Files.readAllBytes(file), 4);
        org.junit.jupiter.api.Assertions.assertArrayEquals(new byte[] { 0x1A, 0x45, (byte) 0xDF, (byte) 0xA3 }, head,
                "a WebM file, in place of the older one");
        assertEquals(Files.size(evidence), Files.size(file), "the same video as the test's own");
    }

    @Test
    void withoutARecordingNothingIsSaved(@TempDir Path dir) {
        Path file = dir.resolve("never.webm");
        ProductVideo.of(page).saveAs(file);
        context.close();
        context = browser.newContext();
        assertFalse(Files.exists(file));
    }

    @Test
    void theNarrationIsWrittenAsCaptionsBesideEachVideoWhenThePageCloses(@TempDir Path dir) throws Exception {
        Path evidence = dir.resolve("evidence/video.webm");
        Path saved = dir.resolve("docs/profile.webm");
        ProductVideo video = ProductVideo.drawing(page, new PlaywrightRecording(System.nanoTime(), () -> evidence));
        video.saveAs(saved);
        video.narrate("Open a person", Duration.ofMillis(200));
        video.title("A title covers it", "", Duration.ofMillis(200));
        // the covered line shows again; a line shorter than the clock's 1 ms isn't a cue, and the one round trip
        // captions(false) takes can be quicker than that
        page.waitForTimeout(20);
        video.captions(false); // still in the file, not drawn
        video.narrate("Read by a voice later", Duration.ofMillis(200));
        video.endNarration();
        video.narrate("Shown until the page closes", Duration.ofMillis(100));

        List<Captions.Cue> cues = video.cues();
        assertEquals(List.of("Open a person", "Open a person", "Read by a voice later"),
                cues.stream().map(Captions.Cue::text).toList());
        assertTrue(cues.get(0).endMs() <= cues.get(1).startMs() - 150, "the title's time isn't captioned: " + cues);

        context.close();
        String vtt = Files.readString(dir.resolve("evidence/video.vtt"));
        assertTrue(vtt.startsWith("WEBVTT\n"), vtt);
        assertTrue(vtt.contains("\nRead by a voice later\n"), vtt);
        assertTrue(vtt.contains("\n4\n") && vtt.endsWith("Shown until the page closes\n"), "the last line ends with the video: " + vtt);
        assertEquals(vtt, Files.readString(dir.resolve("docs/profile.vtt")), "the same captions beside the saved copy");
        context = browser.newContext();
    }

    @Test
    void everyProductVideoOfAPageIsTheSameOne() {
        UnifiedPage unified = (UnifiedPage) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { UnifiedPage.class }, (proxy, method, args) -> switch (method.getName()) {
                    case "tryUnwrap" -> args[0] == Page.class ? Optional.of(page) : Optional.empty();
                    case "toString" -> "a page";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        assertTrue(ProductVideo.of(unified) == ProductVideo.of(unified), "its lines and settings are shared");
    }

    @Test
    void aRecordedPageIsDrawnIntoAndItsVideoCarriesTheOverlay(@TempDir Path dir) {
        BrowserContext recorded = browser.newContext(new Browser.NewContextOptions().setViewportSize(640, 360)
                .setRecordVideoDir(dir).setRecordVideoSize(640, 360));
        Page p = recorded.newPage();
        p.setContent("<button>Save</button>");
        ProductVideo video = ProductVideo.of(p);
        assertTrue(video.isRecording());
        video.narrate("Recorded", Duration.ofMillis(300));
        assertEquals("Recorded", p.evaluate("() => window[Symbol.for('vaadin.unified.productVideo')].state().caption"));
        recorded.close();
        assertTrue(Files.exists(p.video().path()));
    }
}
