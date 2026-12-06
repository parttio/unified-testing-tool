package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.WaitUntilState;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.console.NeedsConsoleCdn;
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
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * The console page of a Replay, in a real browser: it loads the Vaadin components and the Aura theme from the CDN
 * (ADR 0030), and asks nothing of any other site but the console's own loopback endpoint. The tests that render it
 * are skipped where the CDN can't be reached ({@link NeedsConsoleCdn}); the two that block the CDN themselves aren't.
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
    /** The views of the page after each step, for the snapshots (#902); null: none kept. */
    private java.util.Map<String, FindableView.Rows> viewsAfter;
    /** Whether the replayed page can be picked in (#903): not on Browserless. */
    private volatile boolean canPick;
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

    @NeedsConsoleCdn
    @Test
    void theConsolePageLoadsItsComponentsFromTheCdnAndNothingFromElsewhere() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", null);
        String url = awaitConsoleUrl(test);

        playwright = Playwright.create();
        Browser browser = playwright.chromium().launch();
        BrowserContext context = browser.newContext();
        // every request the page makes, to tell where they go
        List<String> requests = Collections.synchronizedList(new ArrayList<>());
        context.onRequest(request -> requests.add(request.url()));
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        List<String> otherMessages = Collections.synchronizedList(new ArrayList<>());
        Page page = context.newPage();
        page.onConsoleMessage(m -> {
            if ("error".equals(m.type())) {
                errors.add(m.text());
            } else {
                otherMessages.add(m.text());
            }
        });
        page.onPageError(errors::add);

        open(page, url);
        page.waitForFunction("() => customElements.get('vaadin-button') !== undefined");

        String button = (String) page.evaluate("""
                () => { const b = document.getElementById('step');
                        return b.shadowRoot ? b.textContent.trim() : null; }""");
        assertEquals("Run step", button, "the Run step button is a rendered vaadin-button");
        // the page's own style keeps its font; the theme is there all the same
        String theme = (String) page.evaluate(
                "() => getComputedStyle(document.getElementById('step')).getPropertyValue('--aura-font-family')");
        assertTrue(theme.contains("Instrument Sans"), "the Aura theme is loaded: " + theme);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held"));
        assertTrue(page.locator("#no-cdn").isHidden(), "the CDN was reached");
        // it sends step, as the button it replaces did
        page.click("#step");
        page.waitForCondition(() -> page.locator("#history .h-entry .h-cmd").first().textContent().equals("step"));

        String console = URI.create(url).resolve("/").toString();
        List<String> elsewhere = requests.stream()
                .filter(r -> !r.startsWith(console) && !r.startsWith("https://cdn.jsdelivr.net/npm/"))
                .toList();
        assertEquals(List.of(), elsewhere, "nothing is asked of anywhere but the console and the CDN");
        assertTrue(requests.stream().noneMatch(r -> r.contains("vaadin.com")), "no usage statistics");
        assertTrue(requests.stream().anyMatch(r -> r.contains("/npm/@vaadin/button@")), requests.toString());
        assertTrue(requests.stream().anyMatch(r -> r.endsWith("/InstrumentSans.woff2")), "the theme's font");
        assertEquals(List.of(), errors, "no custom element defined twice, nothing refused by the page's policy");
        assertEquals(List.of(), otherMessages.stream().filter(w -> w.contains("defined")).toList());

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void withoutTheCdnThePageSaysItNeedsIt() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", null);
        String url = awaitConsoleUrl(test);

        playwright = Playwright.create();
        BrowserContext context = playwright.chromium().launch().newContext();
        context.route("https://cdn.jsdelivr.net/**", Route::abort);
        Page page = context.newPage();

        page.navigate(url);
        page.locator("#no-cdn").waitFor();

        String message = page.locator("#no-cdn").textContent().replaceAll("\\s+", " ");
        assertTrue(message.contains("The console page needs cdn.jsdelivr.net to load its components"), message);
        assertTrue(message.contains("AI Agents' UnifiedConsole.java is unaffected"), message);
        assertTrue(page.locator("#top").isHidden(), "nothing of the page that would render broken");
        assertTrue(page.locator("#step").isHidden(), "nothing of the page that would render broken");

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void aCdnThatNeverAnswersGetsTheSameMessageAfterAWhile() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", null);
        String url = awaitConsoleUrl(test);

        playwright = Playwright.create();
        BrowserContext context = playwright.chromium().launch().newContext();
        // blackholed: the requests are neither answered nor refused
        context.route("https://cdn.jsdelivr.net/**", route -> { });
        Page page = context.newPage();

        page.navigate(url, new Page.NavigateOptions().setWaitUntil(WaitUntilState.COMMIT));
        assertTrue(page.locator("#no-cdn").isHidden(), "not before it has had its time");
        page.locator("#no-cdn").waitFor(new Locator.WaitForOptions().setTimeout(30_000));

        assertTrue(page.locator("#no-cdn").textContent().contains("needs cdn.jsdelivr.net"));
        assertTrue(page.locator("#top").isHidden());

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @NeedsConsoleCdn
    @Test
    void theScenarioSidebarListsTheStepsAndFollowsStepWithoutAReload() throws Exception {
        CompletableFuture<Void> test = holdBefore("2.1", ORIGINAL);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);

        open(page, url);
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

    @NeedsConsoleCdn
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

        open(page, url);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 1"));
        assertEquals("0", page.locator("#history-count").textContent().trim(), "nothing yet");
        page.click("#step");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 2"));
        // simulate, with code this fake page can't run
        page.fill("#code textarea", "page.find(UnifiedButton.class).withText(\"Nope\").click()");
        page.click("#simulate");
        page.click("#step");
        page.waitForCondition(() -> page.locator("#history .h-entry").count() == 2
                && !page.locator("#history .h-entry").first().getAttribute("class").contains("pending"));

        // newest first, one line each, none open
        assertEquals(List.of("✗ simulate · step 2 · page.find(UnifiedButton.class).withText(\"Nope\").click()", "✓ step · step 1"), summaries(page));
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

    @NeedsConsoleCdn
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

        open(page, url);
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

    @NeedsConsoleCdn
    @Test
    void runToHereOnAStepStillToComeRunsToItAfterConfirmingAndHoldsBeforeIt() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", ORIGINAL_PASSED);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        page.setViewportSize(1300, 900);

        open(page, url);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 1 of 4"));
        assertEquals(List.of("2", "3", "4"), offeredRunTo(page), "only the steps still to come");
        assertTrue(page.locator("#run-to-hint").isVisible());

        page.locator("#steps .st").nth(2).click();
        page.waitForCondition(() -> Boolean.TRUE.equals(page.evaluate("() => document.getElementById('run-to').opened")));
        assertEquals("Run to step 3?", page.evaluate("() => document.getElementById('run-to').header"));
        assertEquals("Runs every step up to step 3 and holds before it. It stops at the first failure.",
                page.evaluate("() => document.getElementById('run-to').message"));
        screenshot(page, "run-to-confirm-1300");
        page.locator("#run-to vaadin-button[slot='confirm-button']").click();

        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 3 of 4"));
        assertEquals(List.of("ran", "ran", "held", "toCome"), states(page));
        assertEquals(List.of("4"), offeredRunTo(page), "the steps that ran, and the held one, are not offered");
        page.waitForCondition(() -> !page.locator("#history .h-entry").first().getAttribute("class").contains("pending"));
        assertEquals(List.of("✓ run-to · step 1 → step 3"), summaries(page));
        screenshot(page, "run-to-held-1300");
        page.setViewportSize(700, 900);
        assertEquals("stacked", layout(page));
        screenshot(page, "run-to-held-700");

        // from the keyboard: the focused step keeps its focus while the status is read again, and Enter asks
        page.locator("#steps .st.run-to").first().focus();
        page.waitForTimeout(2500);
        assertEquals("3", page.evaluate("() => document.activeElement.dataset.index"), "still focused after a redraw");
        page.keyboard().press("Enter");
        page.waitForCondition(() -> Boolean.TRUE.equals(page.evaluate("() => document.getElementById('run-to').opened")));
        assertEquals("Run to step 4?", page.evaluate("() => document.getElementById('run-to').header"));
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @NeedsConsoleCdn
    @Test
    void runToHereStopsHeldAtTheFirstFailure() throws Exception {
        saveFailuresLeft.set(1);
        CompletableFuture<Void> test = holdBefore("1", ORIGINAL_PASSED);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        page.setViewportSize(1300, 900);

        open(page, url);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 1 of 4"));
        page.locator("#steps .st").nth(3).click();
        page.locator("#run-to vaadin-button[slot='confirm-button']").click();

        page.waitForCondition(() -> page.locator("#held-failed").isVisible());
        assertTrue(page.locator("#where").textContent().startsWith("Held before step 3 of 4"), "stopped at the failure");
        assertEquals("Failed now: AssertionError: Expected one button “Save”, found none",
                page.locator("#held-failure").textContent());
        assertEquals(List.of("ran", "ran", "held", "toCome"), states(page));
        page.waitForCondition(() -> !page.locator("#history .h-entry").first().getAttribute("class").contains("pending"));
        assertEquals(List.of("✗ run-to · step 1 → step 4"), summaries(page));
        screenshot(page, "run-to-failed-1300");
        assertEquals(List.of(), errors);

        send(url, "end");
        ExecutionException ended = assertThrows(ExecutionException.class, () -> test.get(10, TimeUnit.SECONDS));
        assertTrue(ended.getCause() instanceof AssertionError, "ended held after a failure: the test fails with it");
    }

    /** The numbers of the sidebar's rows that offer Run to here. */
    @SuppressWarnings("unchecked")
    private static List<String> offeredRunTo(Page page) {
        return (List<String>) page.evaluate(
                "() => [...document.querySelectorAll('#steps .st.run-to')].map(li => li.dataset.number)");
    }

    /** An original run that passed: every step is known. */
    private static final String ORIGINAL_PASSED = """
            {"schemaVersion": 1, "status": "passed",
             "steps": [
               {"type": "step", "index": "1", "text": "open PeopleView", "verb": "open"},
               {"type": "group", "index": "2", "name": "Edit Alan Turing's name", "steps": [
                 {"type": "step", "index": "2.1", "text": "click row “Alan Turing”", "verb": "click"},
                 {"type": "step", "index": "2.2", "text": "click button “Save”", "verb": "click"}]},
               {"type": "step", "index": "3", "text": "see notification “Saved”", "verb": "see"}]}
            """;

    @NeedsConsoleCdn
    @Test
    void pageNowListsThePagesComponentsInAGridThatFiltersAndFollowsStep() throws Exception {
        CompletableFuture<Void> test = holdBefore("2.1", ORIGINAL);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        // the rows of a page as describe rows answers them; this test's page has no Findable View of its own
        AtomicInteger described = new AtomicInteger();
        page.route("**/command?*", route -> {
            if ("describe rows".equals(route.request().postData())) {
                route.fulfill(new Route.FulfillOptions().setContentType("application/json")
                        .setBody(described.incrementAndGet() == 1 ? ROWS : ROWS_AFTER_STEP));
            } else {
                route.resume();
            }
        });
        page.setViewportSize(1300, 900);

        open(page, url);
        page.waitForCondition(() -> page.locator("#page-count").textContent().startsWith("8 of 8 components"));
        assertEquals(List.of("dialog", "text field", "text field", "button", "button", "grid", "span", "notification"),
                shown(page, "kind"));
        assertEquals(List.of(0, 1, 1, 1, 1, 0, 0, 0), shown(page, "depth"));
        // the held step's target: highlighted, with a badge
        page.waitForCondition(() -> page.locator("#page-grid vaadin-badge").count() == 1);
        assertEquals("held step’s target", page.locator("#page-grid vaadin-badge").textContent());
        assertEquals(4, ((Number) page.evaluate("() => document.getElementById('page-grid').shadowRoot"
                + ".querySelectorAll('[part~=\"held-target\"]').length")).intValue(), "its row's four cells");
        assertEquals(List.of("button", "dialog", "grid", "notification", "span", "text field"),
                page.evaluate("() => [...document.getElementById('page-kinds').items].sort()"),
                "the kinds on the page");

        // the Button kind, then "Save"
        page.evaluate("() => document.getElementById('page-kinds').selectedItems = ['button']");
        assertEquals(List.of("Save", "Cancel"), shown(page, "name"));
        page.fill("#page-filter input", "save");
        assertEquals(List.of("Save"), shown(page, "name"));
        assertEquals("1 of 8 components · refreshed after every step", page.locator("#page-count").textContent());
        page.evaluate("() => document.getElementById('page-kinds').selectedItems = []");
        page.fill("#page-filter input", "");

        // interactive only: no dialog, span or notification
        page.click("#page-interactive");
        assertEquals(List.of("text field", "text field", "button", "button", "grid"), shown(page, "kind"));
        page.click("#page-interactive");

        // a row's lookup goes into the held step's code, and is simulated (#899)
        page.locator("#page-grid vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Cancel")).first().click();
        page.waitForCondition(() -> page.locator("#history .h-entry .h-cmd").count() == 1);
        assertEquals("page.find(UnifiedButton.class).withText(\"Cancel\")", page.inputValue("#code textarea"));
        assertEquals("simulate", page.locator("#history .h-entry .h-cmd").first().textContent());
        // a lookup that singles out nothing is not offered
        page.locator("#page-grid vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Last saved")).first().click();
        assertEquals("page.find(UnifiedButton.class).withText(\"Cancel\")", page.inputValue("#code textarea"));
        // back to the test's own code, and Run step
        page.click("#reset-code");
        page.click("#simulate");

        // after step, the grid shows the page as it is now, with no Refresh
        page.click("#step");
        page.waitForCondition(() -> page.locator("#page-count").textContent().startsWith("2 of 2"));
        assertEquals(List.of("Persons", "Saved"), shown(page, "name"));
        assertEquals(2, described.get());
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @NeedsConsoleCdn
    @Test
    void pickInBrowserSelectsThePickedRowAndOffersItsLookup() throws Exception {
        canPick = true;
        CompletableFuture<Void> test = holdBefore("2.1", ORIGINAL);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        // at twice the pixels when screenshots are taken, for a pull request
        Page page = playwright.chromium().launch().newPage(new Browser.NewPageOptions()
                .setDeviceScaleFactor(System.getProperty("console.screenshots") == null ? 1 : 2));
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        // the rows as describe rows answers them, and a pick that waits for the person until the test answers it
        List<Route> picks = new ArrayList<>();
        page.route("**/command?*", route -> {
            String command = route.request().postData();
            if ("describe rows".equals(command)) {
                route.fulfill(json(ROWS));
            } else if ("pick".equals(command)) {
                picks.add(route);
            } else if ("pick cancel".equals(command)) {
                picks.remove(0).fulfill(json("{\"pick\": \"cancelled\"}"));
                route.fulfill(json("{\"pick\": \"cancelled\"}"));
            } else {
                route.resume();
            }
        });
        page.setViewportSize(1300, 900);
        open(page, url);
        page.waitForCondition(() -> page.locator("#page-count").textContent().startsWith("8 of 8 components"));
        page.waitForCondition(() -> page.locator("#pick").isVisible());

        // armed: the button says how to cancel, and nothing else can be sent meanwhile
        page.click("#pick");
        page.waitForCondition(() -> picks.size() == 1);
        assertEquals("Picking… (Esc cancels)", page.locator("#pick-label").textContent());
        assertEquals("true", page.locator("#pick").getAttribute("aria-pressed"));
        assertTrue(page.locator("#step").isDisabled());
        assertFalse(page.locator("#pick").isDisabled(), "a second press cancels");
        screenshot(page, "pick-picking-1300");

        // a second press cancels
        page.click("#pick");
        page.waitForCondition(() -> "Pick in browser".equals(page.locator("#pick-label").textContent()));
        assertEquals("Pick cancelled.", page.locator("#pick-note").textContent());
        assertFalse(page.locator("#step").isDisabled());

        // Esc in the console page cancels too
        page.click("#pick");
        page.waitForCondition(() -> picks.size() == 1);
        page.keyboard().press("Escape");
        page.waitForCondition(() -> "Pick in browser".equals(page.locator("#pick-label").textContent()));

        // a picked component the filters hide: they are cleared, its row selected, and its lookup offered
        page.click("#page-interactive");
        page.evaluate("() => document.getElementById('page-kinds').selectedItems = ['button']");
        page.click("#pick");
        page.waitForCondition(() -> picks.size() == 1);
        picks.remove(0).fulfill(json("{\"picked\": {\"kind\": \"text field\", \"name\": \"Email\", \"state\": \"\", "
                + "\"lookup\": \"page.find(UnifiedTextField.class).withLabel(\\\"Email\\\")\", \"depth\": 1, "
                + "\"interactive\": true, \"held\": false}, \"row\": 2}"));
        page.waitForCondition(() -> page.locator("#pick-note").textContent().startsWith("Picked"));
        assertEquals("Picked text field “Email”: its lookup is offered to the held step.",
                page.locator("#pick-note").textContent());
        assertEquals(8, shown(page, "kind").size(), "the filters no longer hide it");
        assertEquals(List.of("Email"),
                page.evaluate("() => document.getElementById('page-grid').selectedItems.map(r => r.name)"));
        assertEquals(4, ((Number) page.evaluate("() => document.getElementById('page-grid').shadowRoot"
                + ".querySelectorAll('[part~=\"picked-row\"]').length")).intValue(), "its row's four cells");
        // offered as a row click offers it: into the held step's code, and simulated (#899)
        page.waitForCondition(() -> page.inputValue("#code textarea").contains("withLabel(\"Email\")"));
        page.waitForCondition(() -> summaries(page).get(0).startsWith("✓ simulate")
                || summaries(page).get(0).startsWith("✗ simulate"));
        assertTrue(summaries(page).get(1).startsWith("✓ pick"), summaries(page).toString());
        screenshot(page, "pick-picked-1300");
        page.setViewportSize(700, 900);
        screenshot(page, "pick-picked-700");

        // a component whose lookup singles out nothing: selected, not offered
        page.click("#pick");
        page.waitForCondition(() -> picks.size() == 1);
        picks.remove(0).fulfill(json("{\"picked\": {\"kind\": \"span\", \"name\": \"Last saved 12:04\", \"state\": \"\", "
                + "\"lookup\": \"not unique: 2 alike\", \"depth\": 0, \"interactive\": false, \"held\": false}, \"row\": 6}"));
        page.waitForCondition(() -> page.locator("#pick-note").textContent().contains("Last saved"));
        assertEquals("Picked span “Last saved 12:04”. Its lookup is not offered: not unique: 2 alike.",
                page.locator("#pick-note").textContent());
        assertTrue(page.inputValue("#code textarea").contains("withLabel(\"Email\")"), "not offered");
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    @NeedsConsoleCdn
    @Test
    void pickInBrowserIsHiddenWithoutABrowserToPickIn() throws Exception {
        CompletableFuture<Void> test = holdBefore("1", null);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        open(page, url);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held"));

        assertFalse(page.locator("#pick").isVisible());

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    private static Route.FulfillOptions json(String body) {
        return new Route.FulfillOptions().setContentType("application/json").setBody(body);
    }

    @NeedsConsoleCdn
    @Test
    void aStepThatRanShowsThePageRightAfterItUntilBackToTheLivePage() throws Exception {
        // the views this Replay kept after steps 1 and 2.1 (#902)
        java.util.Map<String, FindableView.Rows> kept = new java.util.concurrent.ConcurrentHashMap<>();
        kept.put("1", new FindableView.Rows("Findable view of “/people” on playwright", List.of(
                new FindableView.Row("grid", "Persons", "24 rows: Name, Email",
                        "page.find(UnifiedGrid.class).withLabel(\"Persons\")", 0, true, false),
                new FindableView.Row("button", "Edit", "", "page.find(UnifiedButton.class).withText(\"Edit\")", 0,
                        true, false)), List.of()));
        kept.put("2.1", new FindableView.Rows("Findable view of “/people” on playwright", List.of(
                new FindableView.Row("dialog", "Edit person", "opened",
                        "page.find(UnifiedDialog.class).withHeaderTitle(\"Edit person\")", 0, false, false),
                new FindableView.Row("text field", "Name", "value “Alan”",
                        "page.find(UnifiedTextField.class).withLabel(\"Name\")", 1, true, false)), List.of()));
        viewsAfter = kept;
        CompletableFuture<Void> test = holdBefore("2.2", ORIGINAL);
        String url = awaitConsoleUrl(test);
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        // the live page as describe rows answers it; every command the page sends, in order
        List<String> sent = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger described = new AtomicInteger();
        page.route("**/command?*", route -> {
            String command = route.request().postData();
            sent.add(command);
            if ("describe rows".equals(command)) {
                route.fulfill(new Route.FulfillOptions().setContentType("application/json")
                        .setBody(described.incrementAndGet() == 1 ? ROWS : ROWS_AFTER_STEP));
            } else {
                route.resume();
            }
        });
        page.setViewportSize(1300, 900);

        open(page, url);
        page.waitForCondition(() -> page.locator("#page-count").textContent().startsWith("8 of 8 components"));
        // the steps that ran are offered; the held step is not
        assertEquals(List.of(true, true, false), page.evaluate(
                "() => [...document.querySelectorAll('#steps .st')].map(li => li.classList.contains('viewable'))"));
        assertFalse(page.locator("#snapshot").isVisible());

        // step 1, clicked: the page right after it, labelled, the step outlined
        page.locator("#steps .st").first().click();
        page.waitForCondition(() -> page.locator("#snapshot").isVisible());
        assertEquals("The page after step 1 in this Replay, not the live page.",
                page.locator("#snapshot-title").textContent());
        assertEquals(List.of("Persons", "Edit"), shown(page, "name"));
        assertEquals("2 of 2 components · right after step 1 in this Replay", page.locator("#page-count").textContent());
        assertEquals(List.of(true, false), page.evaluate(
                "() => [...document.querySelectorAll('#steps .st.viewable')].map(li => li.classList.contains('viewing'))"));
        screenshot(page, "snapshot-1300");

        // step 2, by the keyboard: its own snapshot; the filters work on it
        page.locator("#steps .st").nth(1).focus();
        page.keyboard().press("Enter");
        page.waitForCondition(() -> page.locator("#snapshot-title").textContent().contains("after step 2 "));
        assertEquals(List.of("Edit person", "Name"), shown(page, "name"));
        assertEquals(List.of(false, true), page.evaluate(
                "() => [...document.querySelectorAll('#steps .st.viewable')].map(li => li.classList.contains('viewing'))"));
        // the step keeps the keyboard's focus when the 2 s status draws the list again
        page.waitForTimeout(2500);
        assertEquals("2.1", page.evaluate("() => document.activeElement.dataset.index"));
        page.fill("#page-filter input", "alan");
        assertEquals(List.of("Name"), shown(page, "name"));
        page.fill("#page-filter input", "");
        // a row of a snapshot is not offered to the held step: its lookup is the past page's
        String code = page.inputValue("#code textarea");
        page.locator("#page-grid vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Edit person")).first().click();
        assertEquals(code, page.inputValue("#code textarea"));
        assertEquals(List.of("describe rows", "describe rows after 1", "describe rows after 2.1"),
                sent.stream().filter(c -> c.startsWith("describe")).toList());
        assertFalse(sent.stream().anyMatch(c -> c.startsWith("simulate")), sent.toString());

        // Simulate while the snapshot is shown goes to the live page: the plain command, and the snapshot stays
        page.click("#simulate");
        page.click("#step");
        page.waitForCondition(() -> page.locator("#history .h-entry:not(.pending) .h-cmd").count() == 1);
        assertEquals("simulate", page.locator("#history .h-entry .h-cmd").first().textContent());
        assertTrue(sent.contains("simulate"), sent.toString());
        assertTrue(page.locator("#where").textContent().startsWith("Held before step 3"), "still held");
        assertEquals(List.of("Edit person", "Name"), shown(page, "name"), "still the snapshot");
        page.click("#simulate");

        // a command while the snapshot is shown acts on the live page, and the snapshot stays until Back
        page.setViewportSize(700, 900);
        screenshot(page, "snapshot-700");
        page.click("#step");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 4"));
        assertTrue(sent.contains("step"), "run as the test has it, on the live page: " + sent);
        page.waitForCondition(() -> described.get() == 2);
        assertEquals(List.of("Edit person", "Name"), shown(page, "name"), "still the snapshot");
        page.click("#snapshot-back");
        page.waitForCondition(() -> page.locator("#page-count").textContent().startsWith("2 of 2 components · refreshed"));
        assertFalse(page.locator("#snapshot").isVisible());
        assertEquals(List.of("Persons", "Saved"), shown(page, "name"), "the live page after the step");
        assertEquals(0, page.locator("#steps .st.viewing").count());
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    /** The field {@code key} of each row the Page now grid shows, in its order. */
    @SuppressWarnings("unchecked")
    private static <T> List<T> shown(Page page, String key) {
        return (List<T>) page.evaluate("key => document.getElementById('page-grid').items.map(r => r[key])", key);
    }

    private static final String ROWS = """
            {"header": "Findable view of “/people” on playwright at Viewport desktop 1280 × 800", "rows": [
             {"kind": "dialog", "name": "Edit person", "state": "opened", "lookup": "page.find(UnifiedDialog.class).withHeaderTitle(\\"Edit person\\")", "depth": 0, "interactive": false, "held": false},
             {"kind": "text field", "name": "Name", "state": "value “Alan Turing”; required", "lookup": "page.find(UnifiedTextField.class).withLabel(\\"Name\\")", "depth": 1, "interactive": true, "held": false},
             {"kind": "text field", "name": "Email", "state": "", "lookup": "page.find(UnifiedTextField.class).withLabel(\\"Email\\")", "depth": 1, "interactive": true, "held": false},
             {"kind": "button", "name": "Save", "state": "", "lookup": "page.find(UnifiedButton.class).withText(\\"Save\\")", "depth": 1, "interactive": true, "held": true},
             {"kind": "button", "name": "Cancel", "state": "", "lookup": "page.find(UnifiedButton.class).withText(\\"Cancel\\")", "depth": 1, "interactive": true, "held": false},
             {"kind": "grid", "name": "Persons", "state": "24 rows: Name, Email", "lookup": "page.find(UnifiedGrid.class).withLabel(\\"Persons\\")", "depth": 0, "interactive": true, "held": false},
             {"kind": "span", "name": "Last saved 12:04", "state": "", "lookup": "not unique: 2 alike", "depth": 0, "interactive": false, "held": false},
             {"kind": "notification", "name": "Welcome", "state": "opened", "lookup": "page.find(UnifiedNotification.class)", "depth": 0, "interactive": false, "held": false}],
             "notListed": []}
            """;

    private static final String ROWS_AFTER_STEP = """
            {"header": "Findable view of “/people” on playwright", "rows": [
             {"kind": "grid", "name": "Persons", "state": "24 rows: Name, Email", "lookup": "page.find(UnifiedGrid.class).withLabel(\\"Persons\\")", "depth": 0, "interactive": true, "held": false},
             {"kind": "notification", "name": "Saved", "state": "opened", "lookup": "page.find(UnifiedNotification.class)", "depth": 0, "interactive": false, "held": false}],
             "notListed": []}
            """;

    /** With {@code -Dconsole.screenshots=<dir>}: a screenshot of the page there, for a pull request. */
    private static void screenshot(Page page, String name) {
        String dir = System.getProperty("console.screenshots");
        if (dir != null) {
            // past any opening animation, such as a dialog's
            page.waitForTimeout(500);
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
        if (viewsAfter != null) {
            replay.viewsAfter(viewsAfter::get, viewsAfter::containsKey);
        }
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

            @Override
            public boolean canPick() {
                return canPick;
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

    /**
     * Opens the console page and waits until it shows: it stays hidden until its components, from the CDN, are
     * defined (ADR 0030).
     */
    static void open(Page page, String url) {
        page.navigate(url);
        page.locator("#top").waitFor();
    }
}
