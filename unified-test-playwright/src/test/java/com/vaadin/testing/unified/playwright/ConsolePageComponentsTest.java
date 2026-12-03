package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        CompletableFuture<Void> test = holdBeforeTheFirstStep();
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
        page.fill("#lookup", "page.find(UnifiedButton.class).withText(\"Save\")");
        page.click("#find-button");
        page.waitForCondition(() -> page.locator(".entry .cmd").first().textContent().startsWith("> find "));
        assertEquals(List.of(), elsewhere, "nothing is fetched from anywhere but the console");
        assertEquals(List.of(), errors);

        send(url, "end");
        test.get(10, TimeUnit.SECONDS);
    }

    /** A one-step scenario on a thread of its own, held before its step with a console page for a person. */
    private CompletableFuture<Void> holdBeforeTheFirstStep() {
        replay = new Replay("1", "ConsolePageComponentsTest#opensThePage", directory, Duration.ofMinutes(1),
                new PrintStream(output, true, StandardCharsets.UTF_8));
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
