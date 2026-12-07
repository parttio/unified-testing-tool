package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.console.NeedsConsoleCdn;
import com.vaadin.testing.unified.internal.console.Replay;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * The console page's held step card (#899), in a real browser, on a fake page held by a real Replay: the step's own
 * code and the live Found line; Simulate on a click (its four checks, nothing clicked) and on a failing assertion
 * (expected and actual, still held); a misspelt label's Did you mean swapped in and simulated with one click; an
 * edited expected value that runs, passes, moves on and is tagged {@code edited}; a Backend Step, read-only; Copy
 * prompt; and {@code end} asking first while the edit isn't copied. Skipped where the CDN can't be reached.
 */
@NeedsConsoleCdn
@Timeout(90)
class ConsolePageHeldStepCardTest {

    static final String NAME = "page.find(UnifiedTextField.class).withLabel(\"Name\")";
    static final String SAVE = "page.find(UnifiedButton.class).withText(\"Save\")";

    @TempDir
    Path directory;

    final FakePage fake = new FakePage();
    final ByteArrayOutputStream output = new ByteArrayOutputStream();
    Replay replay;
    Playwright playwright;
    volatile String consoleUrl;
    /** Whether the held page is in a browser a person can explore in (#937): Take over is offered. */
    volatile boolean inBrowser;
    /** The person's hand actions in the held page not yet asked for. */
    final java.util.concurrent.atomic.AtomicInteger hands = new java.util.concurrent.atomic.AtomicInteger();

    @AfterEach
    void close() {
        if (playwright != null) {
            playwright.close();
        }
        if (replay != null) {
            replay.close();
        }
    }

    /**
     * <pre>
     * 1  type “Ada” into text field “Name”
     * 2  click button “Save”
     * 3  see text field “Name” with value “Alan”     fails: it is “Ada”
     * 4  backend: person is stored
     * </pre>
     */
    private void scenario() {
        fake.page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        fake.page.find(UnifiedButton.class).withText("Save").click();
        assertThat(fake.page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alan");
        fake.steps.backend("person is stored", null, () -> { });
    }

    @Test
    void theCardSimulatesRunsAnEditAndAsksBeforeEndingWithItUncopied() throws Exception {
        CompletableFuture<Void> test = holdBefore("2");
        playwright = Playwright.create();
        Browser browser = playwright.chromium().launch();
        BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1300, 900));
        context.grantPermissions(List.of("clipboard-read", "clipboard-write"));
        Page page = context.newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        open(page, consoleUrl);

        // held before the click: its own code, and what its lookup finds
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 2"));
        assertEquals(SAVE + ".click()", code(page));
        awaitFound(page, "Found: 1 · button “Save”");
        assertTrue(page.locator("#edited").isHidden(), "not edited");

        // Simulate on the click: its four checks, and nothing clicked
        page.locator("#simulate").click();
        assertEquals("Simulate", page.locator("#step").textContent().strip());
        page.click("#step");
        page.waitForCondition(() -> page.locator("#held-result .checks vaadin-badge").count() == 4);
        assertEquals(List.of("✓ found and unique", "✓ visible", "✓ enabled", "✓ not covered"),
                page.locator("#held-result .checks vaadin-badge").allTextContents());
        assertFalse(clicked(), fake.actions.toString());
        assertTrue(page.locator("#where").textContent().startsWith("Held before step 2"), "still held");

        // a misspelt label: no match as it is typed, then Did you mean, swapped in and simulated with one click
        page.fill("#code textarea", "page.find(UnifiedButton.class).withText(\"Sav\").click()");
        awaitFound(page, "No match on the page");
        assertTrue(page.locator("#edited").isVisible(), "an edit differs from the test");
        page.click("#step");
        page.waitForCondition(() -> page.locator("#held-result .dym vaadin-button").count() > 0);
        assertEquals(SAVE, page.locator("#held-result .dym vaadin-button").first().textContent().strip());
        assertEquals(SAVE.replace("Save", "Sav") + ".click()", code(page), "never put in the code by itself");
        page.locator("#held-result .dym vaadin-button").first().click();
        page.waitForCondition(() -> page.locator("#held-result .checks vaadin-badge").count() == 4);
        assertEquals(SAVE + ".click()", code(page), "the candidate is in the code");
        assertTrue(page.locator("#edited").isHidden(), "back to the test's own code");
        assertFalse(clicked(), fake.actions.toString());

        // Run step: the click runs, and the Replay holds before the assertion
        page.locator("#simulate").click();
        assertEquals("Run step", page.locator("#step").textContent().strip());
        page.click("#step");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 3"));
        assertTrue(clicked(), fake.actions.toString());
        assertEquals("assertThat(" + NAME + ").hasValue(\"Alan\")", code(page));

        // Simulate on the assertion: it fails, with expected and actual, and the Replay stays held
        page.locator("#simulate").click();
        page.click("#step");
        page.waitForCondition(() -> page.locator("#held-result dl").count() == 1);
        assertEquals("The check fails", page.locator("#held-result strong").textContent());
        assertEquals("“Ada”", page.locator("#held-result dd").nth(1).textContent());
        assertTrue(page.locator("#where").textContent().startsWith("Held before step 3"), "still held");

        // the expected value edited and run: it passes, moves on, and the step is tagged edited
        String edited = "assertThat(" + NAME + ").hasValue(\"Ada\")";
        page.fill("#code textarea", edited);
        assertTrue(page.locator("#edited").isVisible());
        page.locator("#simulate").click();
        page.click("#step");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 4"));
        assertEquals("The step passed with your edit", page.locator("#held-result strong").textContent());
        assertEquals("edited", page.locator("#steps li.st[data-index='3'] vaadin-badge").last().textContent());

        // a Backend Step: read-only, and no Simulate
        assertEquals(Boolean.TRUE, page.evaluate("() => document.getElementById('code').readonly"));
        assertTrue(page.locator("#simulate").isHidden(), "Simulate isn't offered for a Backend Step");

        // Copy prompt: the step, its code and the page view
        page.click("#copy-prompt");
        page.waitForCondition(() -> clipboard(page).contains("The page now"));
        String prompt = clipboard(page);
        assertTrue(prompt.contains("Step: person is stored"), prompt);
        assertTrue(prompt.contains("text field “Name”"), prompt);

        // end, with the edit not copied: asked first, and nothing ends until confirmed
        page.click("vaadin-button[data-cmd='end']");
        page.waitForCondition(() -> Boolean.TRUE.equals(page.evaluate("() => document.getElementById('unsaved').opened")));
        assertEquals(edited + ";", page.locator("#unsaved .unsaved-edit").textContent(), "it names the edit");
        assertTrue(replay.held(), "not ended yet");
        page.evaluate("() => { const d = document.getElementById('unsaved'); d.opened = false;"
                + " d.dispatchEvent(new CustomEvent('confirm')); }");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("The Replay has ended"));
        test.get(10, TimeUnit.SECONDS);
        assertEquals(List.of(), errors);
    }

    @Test
    void copyLineCountsTheEditAsCopiedAndEndAsksNoMore() throws Exception {
        CompletableFuture<Void> test = holdBefore("3");
        playwright = Playwright.create();
        BrowserContext context = playwright.chromium().launch().newContext();
        context.grantPermissions(List.of("clipboard-read", "clipboard-write"));
        Page page = context.newPage();
        open(page, consoleUrl);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 3"));

        String edited = "assertThat(" + NAME + ").hasValue(\"Ada\")";
        page.fill("#code textarea", edited);
        page.click("#copy-line");
        page.waitForCondition(() -> clipboard(page).equals(edited + ";"));
        // Reset puts the test's code back
        page.click("#reset-code");
        assertEquals("assertThat(" + NAME + ").hasValue(\"Alan\")", code(page));
        assertTrue(page.locator("#edited").isHidden());

        page.fill("#code textarea", edited);
        page.click("vaadin-button[data-cmd='end']");
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("The Replay has ended"));
        assertEquals(Boolean.FALSE, page.evaluate("() => document.getElementById('unsaved').opened"));
        test.get(10, TimeUnit.SECONDS);
    }

    // ---------------------------------------------------------------- the Replay

    private CompletableFuture<Void> holdBefore(String target) throws Exception {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan").add("vaadin-button", "text", "Save");
        replay = new Replay(target, "EditPersonTest#renamesAPerson", directory, Duration.ofMinutes(1),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        replay.page(fake.page);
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
            public boolean spotlight(UnifiedElement element) {
                return false;
            }

            @Override
            public void clearSpotlight() {
            }

            @Override
            public boolean canPick() {
                return inBrowser;
            }

            @Override
            public int handActions() {
                return inBrowser ? hands.getAndSet(0) : -1;
            }
        });
        replay.exploration(new Replay.Exploration() {
            @Override
            public void started(String index) {
                fake.steps.takenOver(index);
            }

            @Override
            public boolean moment(int handActions, boolean withPage) {
                return fake.steps.explored(handActions, withPage);
            }
        });
        fake.steps.holds(replay);
        CompletableFuture<Void> test = CompletableFuture.runAsync(() -> {
            String status = "passed";
            try {
                scenario();
            } catch (Replay.Ended e) {
                status = "ended";
            } catch (Throwable t) {
                status = "failed";
            } finally {
                fake.steps.holds(null);
                replay.testEnded(status);
            }
        }, r -> {
            // a thread of its own: a test that fails while held leaves it held
            Thread thread = new Thread(r, "held test");
            thread.setDaemon(true);
            thread.start();
        });
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (consoleUrl == null || !replay.held()) {
            if (System.nanoTime() > deadline || test.isDone()) {
                throw new AssertionError("not held; output:\n" + output.toString(StandardCharsets.UTF_8));
            }
            Thread.sleep(10);
        }
        return test;
    }

    @Test
    void takeOverAsksFirstThenShowsTheExplorationWithOnlyEndLeft() throws Exception {
        inBrowser = true;
        CompletableFuture<Void> test = holdBefore("2");
        playwright = Playwright.create();
        Page page = playwright.chromium().launch().newPage();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        page.onPageError(errors::add);
        open(page, consoleUrl);
        page.waitForCondition(() -> page.locator("#where").textContent().startsWith("Held before step 2"));

        // asked first: nothing is taken over until confirmed
        page.click("#take-over");
        page.locator("#take-over-dialog vaadin-button[slot='confirm-button']").waitFor();
        assertTrue(replay.takenOverAt() == null, "not before it is confirmed");
        page.locator("#take-over-dialog vaadin-button[slot='confirm-button']").click();

        page.waitForCondition(() -> page.locator("#held-kind").textContent().equals("Taken over before step 2"));
        assertEquals("2", replay.takenOverAt());
        assertTrue(page.locator("#where").textContent().startsWith("Taken over before step 2 · 0 moments"),
                page.locator("#where").textContent());
        assertTrue(page.locator("#take-over").isHidden());
        assertTrue(page.locator("[data-cmd='finish']").isHidden());
        assertTrue(page.locator("[data-cmd='resume']").isHidden());
        assertTrue(page.locator("[data-cmd='end']").isVisible(), "end is left");
        assertTrue(page.locator("#code").count() == 0, "no code to run any more");

        // the person acts by hand: once the page settled, a moment is recorded, and the page says so
        fake.add("vaadin-button", "text", "Delete");
        hands.addAndGet(2);
        page.waitForCondition(() -> page.locator("#explored").textContent().equals("1 moment recorded."),
                new Page.WaitForConditionOptions().setTimeout(15_000));

        page.click("[data-cmd='end']");
        page.waitForCondition(() -> !page.locator("#ended").isHidden());
        test.get(10, TimeUnit.SECONDS);
        assertFalse(clicked(), "no step ran after the take-over: " + fake.actions);
        assertEquals(1, fake.steps.moments().size());
        assertEquals(2, fake.steps.moments().get(0).handActions());
        assertEquals(List.of(), errors);
    }

    private boolean clicked() {
        return fake.actions.stream().anyMatch(a -> a.startsWith("click"));
    }

    private static String code(Page page) {
        return (String) page.evaluate("() => document.getElementById('code').value");
    }

    private static void awaitFound(Page page, String line) {
        page.waitForCondition(() -> line.equals(page.evaluate("() => document.getElementById('code').helperText")));
    }

    private static String clipboard(Page page) {
        return (String) page.evaluate("() => navigator.clipboard.readText()");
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
