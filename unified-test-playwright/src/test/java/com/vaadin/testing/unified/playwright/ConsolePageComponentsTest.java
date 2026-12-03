package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.console.Replay;
import com.vaadin.testing.unified.internal.steps.Phrase;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * The console page of a Replay, in a real browser with no network beyond the console's own loopback endpoint: it
 * loads the Vaadin components and the Aura theme bundled in the Unified API's jar (ADR 0029), and nothing else.
 */
@Timeout(60)
class ConsolePageComponentsTest {

    @TempDir
    Path directory;

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final StepRecorder steps = new StepRecorder();
    private Replay replay;
    private Playwright playwright;
    private volatile String consoleUrl;
    /** How many more times “click button “Save”” fails. */
    private final AtomicInteger saveFailuresLeft = new AtomicInteger();

    @AfterEach
    void close() {
        if (playwright != null) {
            playwright.close();
        }
        if (replay != null) {
            replay.close();
        }
    }

    @Test
    void theConsolePageShowsAVaadinButtonFromTheJarWithTheNetworkOff() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", null);
        String url = awaitConsoleUrl(test);

        playwright = Playwright.create();
        Browser browser = playwright.chromium().launch();
        BrowserContext context = browser.newContext();
        // the network is off: only the console's own endpoint answers
        List<String> elsewhere = Collections.synchronizedList(new ArrayList<>());
        context.route("**/*", route -> {
            if (route.request().url().startsWith("http://127.0.0.1:")) {
                route.resume();
            } else {
                elsewhere.add(route.request().url());
                route.abort();
            }
        });
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        Page page = context.newPage();
        page.onConsoleMessage(m -> {
            if ("error".equals(m.type())) {
                errors.add(m.text());
            }
        });
        page.onPageError(errors::add);

        page.navigate(url);
        page.waitForFunction("() => customElements.get('vaadin-button') !== undefined");

        String button = (String) page.evaluate("""
                () => { const b = document.getElementById('find-button');
                        return b.shadowRoot ? b.textContent.trim() : null; }""");
        assertEquals("find", button, "the find button is a rendered vaadin-button");
        // the page's own style keeps its font; the theme is there all the same
        String theme = (String) page.evaluate(
                "() => getComputedStyle(document.getElementById('find-button')).getPropertyValue('--aura-font-family')");
        assertTrue(theme.contains("Instrument Sans"), "the Aura theme is loaded: " + theme);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held"));
        // it still sends find, as the button it replaces did
        page.fill("#lookup input", "page.find(UnifiedButton.class).withText(\"Save\")");
        page.click("#find-button");
        page.waitForCondition(() -> page.locator("#history .h-entry .h-cmd").first().textContent().equals("find"));
        assertEquals(List.of(), elsewhere, "nothing is fetched from anywhere but the console");
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void theScenarioSidebarListsTheStepsAndFollowsStepWithoutAReload() throws Exception {
        CompletableFuture<Void> test = holdBefore("2.1", ORIGINAL);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);

        page.navigate(url);
        page.waitForCondition(() -> page.locator("#steps .st").count() == 3);
        assertEquals(List.of("ran", "held", "toCome"), states(page));
        assertEquals("User Task · Edit Alan Turing's name", page.locator("#steps .task").textContent());
        assertEquals("Held before step 2 · Playwright · chromium", page.locator("#where").textContent());
        assertEquals("click row “Alan Turing”", page.locator("#held-words").textContent());
        assertEquals("AssertionError: Expected one button “Save”, found none", page.locator("#steps .st.toCome .of").textContent(),
                "the step that failed before is marked with its failure");
        assertTrue(page.locator("#steps-note").isVisible(), "it says the steps after the failure are unknown");

        // beside the browser: the sidebar beside the rest at 1300 px, above it at 700 px; no sideways scroll at either
        page.setViewportSize(1300, 900);
        assertEquals("beside", layout(page));
        page.setViewportSize(700, 900);
        assertEquals("stacked", layout(page));
        page.evaluate("() => window.marker = 'not reloaded'");

        page.click("#step");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 3"));
        assertEquals(List.of("ran", "ran", "held"), states(page));
        assertEquals("Failed here before: AssertionError: Expected one button “Save”, found none",
                page.locator("#held-of").textContent());
        assertEquals("not reloaded", page.evaluate("() => window.marker"));
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void theHistoryKeepsOneCollapsedLinePerCommandUntilItIsCleared() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", null);
        replay.viewChanges(index -> List.of("+ notification “Saved”", "- button “Save”",
                "~ text field “Name”: value “Ada” → “Alan”"));
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);

        page.navigate(url);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 1"));
        assertEquals("0", page.locator("#history-count").textContent().trim(), "nothing yet");
        page.click("#step");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 2"));
        page.fill("#lookup input", "page.find(UnifiedButton.class).withText(\"Nope\")");
        page.click("#find-button");
        page.waitForCondition(() -> page.locator("#history .h-entry").count() == 2
                && !page.locator("#history .h-entry").first().getAttribute("class").contains("pending"));

        // newest first, one line each, none open
        assertEquals(List.of("✗ find · page.find(UnifiedButton.class).withText(\"Nope\")", "✓ step · step 1"), summaries(page));
        assertEquals(0, page.locator("#history vaadin-details[opened]").count(), "nothing is open by default");
        assertEquals("2", page.locator("#history-count").textContent().trim());

        // the step's View Changes, once expanded
        page.click("#history-tab");
        page.locator("#history vaadin-details-summary").nth(1).click();
        page.waitForCondition(() -> page.locator("#history vaadin-details[opened] .change").count() == 3);
        assertEquals(List.of("added", "removed", "changed"), page.locator("#history vaadin-details[opened] .change")
                .evaluateAll("lines => lines.map(l => l.classList[2])"));

        page.click("#clear-history");
        assertEquals(0, page.locator("#history .h-entry").count());
        assertEquals("0", page.locator("#history-count").textContent().trim());
        assertTrue(page.locator("#clear-history").isDisabled(), "nothing left to clear");
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void aFailedStepIsShownHeldWithBypassAndTheStepListMarksItBypassed() throws Exception {
        saveFailuresLeft.set(2);
        CompletableFuture<Void> test = holdBefore("2.2", null);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        page.setViewportSize(1300, 900);

        page.navigate(url);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 3"));
        assertFalse(page.locator("#held-failed").isVisible(), "no failure yet");
        assertFalse(page.locator("#bypass").isVisible(), "no Bypass before a failure");

        page.click("#step");
        page.waitForCondition(() -> page.locator("#held-failed").isVisible());
        assertEquals("Held before step 3 · Playwright · chromium", page.locator("#where").textContent(),
                "held before the same step");
        assertEquals("Failed now: AssertionError: Expected one button “Save”, found none",
                page.locator("#held-failure").textContent());
        assertEquals("The Replay stays held before step 3. Edit and run again until it is green, or bypass it.",
                page.locator("#held-failed-hint").textContent());
        assertTrue(page.locator("#held-failed-page").textContent().contains("as the failed attempt left it"));
        assertTrue(page.locator("#bypass").isVisible(), "Bypass after a failure");
        assertEquals("Bypass step 3", page.locator("#bypass").textContent().strip());
        assertEquals(List.of("ran", "ran", "held"), states(page));
        screenshot(page, "held-failure-1300");
        page.setViewportSize(700, 900);
        assertEquals("stacked", layout(page));
        screenshot(page, "held-failure-700");
        page.setViewportSize(1300, 900);

        // run again: it fails again and stays held
        page.click("#step");
        page.waitForCondition(() -> page.locator("#history .h-entry").count() == 2
                && !page.locator("#history .h-entry").first().getAttribute("class").contains("pending"));
        page.waitForCondition(() -> page.locator("#bypass").isVisible());
        assertTrue(page.locator("#where").textContent().startsWith("Held before step 3 "));

        page.click("#bypass");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 4"));
        assertFalse(page.locator("#held-failed").isVisible(), "the next step hasn't failed");
        assertFalse(page.locator("#bypass").isVisible());
        assertEquals("↷", page.locator("#steps .st").nth(2).locator(".ic").textContent(), "bypassed, not ran");
        assertEquals("bypassed", page.locator("#steps .st").nth(2).locator("vaadin-badge").textContent());
        screenshot(page, "bypassed-1300");
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    /** With {@code -Dconsole.screenshots=<dir>}: a screenshot of the page there, for a pull request. */
    private static void screenshot(Page page, String name) {
        String dir = System.getProperty("console.screenshots");
        if (dir != null) {
            page.screenshot(new Page.ScreenshotOptions().setFullPage(true).setPath(Path.of(dir, name + ".png")));
        }
    }

    private static List<String> summaries(Page page) {
        @SuppressWarnings("unchecked")
        List<String> lines = (List<String>) page.evaluate(
                "() => [...document.querySelectorAll('#history vaadin-details-summary')].map(s => [...s.querySelectorAll('.h-line > *')].map(x => x.textContent).join(' '))");
        return lines;
    }

    /** The original run: it failed at the second step of its User Task, and recorded nothing after it. */
    private static final String ORIGINAL = """
            {"schemaVersion": 1, "status": "failed",
             "failure": {"type": "java.lang.AssertionError", "message": "Expected one button “Save”, found none",
                         "stepIndex": "2.2"},
             "steps": [
               {"type": "step", "index": "1", "text": "open PeopleView", "verb": "open"},
               {"type": "group", "index": "2", "name": "Edit Alan Turing's name", "steps": [
                 {"type": "step", "index": "2.1", "text": "click row “Alan Turing”", "verb": "click"},
                 {"type": "step", "index": "2.2", "text": "click button “Save”", "verb": "click"}]}]}
            """;

    /** {@code beside} or {@code stacked}: where the sidebar is; fails on a sideways scroll. */
    private static String layout(Page page) {
        assertEquals(0, ((Number) page.evaluate(
                "() => document.documentElement.scrollWidth - document.documentElement.clientWidth")).intValue(),
                "no sideways scroll");
        return (String) page.evaluate("""
                () => { const aside = document.getElementById('scenario').getBoundingClientRect();
                        const main = document.getElementById('main').getBoundingClientRect();
                        return main.left >= aside.right ? 'beside' : main.top >= aside.bottom ? 'stacked' : 'overlap'; }""");
    }

    private static List<String> states(Page page) {
        @SuppressWarnings("unchecked")
        List<String> states = (List<String>) page.evaluate(
                "() => [...document.querySelectorAll('#steps .st')].map(li => li.classList[1])");
        return states;
    }

    /**
     * A scenario on a thread of its own, held before {@code target} with a console page for a person: step 1, then
     * a User Task with steps 2.1 and 2.2, then step 3.
     *
     * @param original the original run's {@code user-steps.json}; null without one
     */
    private CompletableFuture<Void> holdBefore(String target, String original) {
        replay = new Replay(target, "PeopleTest#opensPeople", directory, Duration.ofMinutes(1),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        replay.originalRun(original);
        replay.ranOn("Playwright", "chromium");
        replay.page(page());
        replay.window(new Replay.Window() {
            @Override
            public boolean openConsolePage(String url) {
                consoleUrl = url;
                return true;
            }

            @Override
            public boolean consolePageOpen() {
                return true;
            }

            @Override
            public boolean browserClosed() {
                return false;
            }

            @Override
            public boolean spotlight(UnifiedElement target) {
                return false;
            }

            @Override
            public void clearSpotlight() {
            }
        });
        steps.holds(replay);
        return CompletableFuture.runAsync(() -> {
            String status = "passed";
            try {
                steps.action(() -> Phrase.of("open PeopleView", null), null, () -> {
                });
                steps.group("Edit Alan Turing's name", null, () -> {
                    steps.action(() -> Phrase.of("click row “Alan Turing”", null), null, () -> {
                    });
                    steps.action(() -> Phrase.of("click button “Save”", null), null, () -> {
                        if (saveFailuresLeft.getAndDecrement() > 0) {
                            throw new AssertionError("Expected one button “Save”, found none");
                        }
                    });
                });
                steps.action(() -> Phrase.of("see notification “Saved”", null), null, () -> {
                });
            } catch (Replay.Ended e) {
                status = "ended";
            } finally {
                steps.holds(null);
                replay.testEnded(status);
            }
        });
    }

    private String awaitConsoleUrl(CompletableFuture<Void> test) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (consoleUrl == null || !replay.held()) {
            if (System.nanoTime() > deadline || test.isDone()) {
                throw new AssertionError("not held; output:\n" + output.toString(StandardCharsets.UTF_8));
            }
            Thread.sleep(10);
        }
        assertNotNull(consoleUrl);
        return consoleUrl;
    }

    private static UnifiedPage page() {
        return (UnifiedPage) Proxy.newProxyInstance(ConsolePageComponentsTest.class.getClassLoader(),
                new Class<?>[] { UnifiedPage.class }, (proxy, method, args) -> switch (method.getName()) {
                    case "describe" -> "Findable view of “/people”: 1 component\n"
                            + "button “Save”  page.find(UnifiedButton.class).withText(\"Save\")\n";
                    case "toString" -> "page";
                    default -> null;
                });
    }

    private static void send(String consoleUrl, String command) throws Exception {
        URI page = URI.create(consoleUrl);
        HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
        client.send(HttpRequest.newBuilder(page.resolve("/command?" + page.getRawQuery()))
                .POST(HttpRequest.BodyPublishers.ofString(command)).build(), HttpResponse.BodyHandlers.ofString());
    }
}
