package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Page;
import com.sun.net.httpserver.HttpServer;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.ConsoleMessage;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The evidence Playwright records for the scenario a Replay replays (ADR 0026): its trace, its network requests
 * and every console message, whatever the settings; and none of it for any other test.
 */
class PlaywrightReplayEvidenceTest {

    private static final String PAGE = """
            <!doctype html><title>Replay</title>
            <script>
              console.log('hello');
              console.warn('careful');
              console.error('broken');
              fetch('data.json').then(r => r.text()).then(() => fetch('missing.json'))
                  .then(() => { window.done = true; });
            </script>""";

    private final PlaywrightParallelRunTest.Run run = new PlaywrightParallelRunTest.Run();
    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void serve() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            byte[] body = (path.equals("/") ? PAGE : path.equals("/data.json") ? "{\"people\": 3}"
                    : "{\"error\": \"not found\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", path.equals("/") ? "text/html" : "application/json");
            exchange.sendResponseHeaders(path.equals("/") || path.equals("/data.json") ? 200 : 404, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() throws Exception {
        server.stop(0);
        run.close();
    }

    private AdapterContext context(boolean replay) {
        AdapterContext base = run.context();
        return new AdapterContext() {
            @Override public Optional<String> configuration(String key) { return base.configuration(key); }
            @Override public Duration timeout() { return base.timeout(); }
            @Override public Optional<Class<?>> testClass() { return base.testClass(); }
            @Override public Optional<Method> testMethod() { return base.testMethod(); }
            @Override public <T extends AutoCloseable> T runScoped(Class<T> key, Supplier<T> create) {
                return base.runScoped(key, create);
            }
            @Override public Optional<Object> springContext() { return Optional.empty(); }
            @Override public String baseUrl() { return baseUrl; }
            @Override public boolean replay() { return replay; }
        };
    }

    /** Opens the page and waits for its requests, as one User Step. */
    private static void openPage(AdapterSession session, String baseUrl) {
        if (session.tracesSteps()) {
            session.stepStarted("open “Replay”");
        }
        Page page = session.unwrap(Page.class).orElseThrow();
        page.navigate(baseUrl + "/");
        page.waitForFunction("() => window.done === true");
        if (session.tracesSteps()) {
            session.stepEnded();
        }
    }

    @Test
    void aReplayedScenarioKeepsItsTraceItsNetworkRequestsAndEveryConsoleMessage(@TempDir Path dir) throws Exception {
        AdapterSession session = new PlaywrightAdapter().open(context(true));
        try {
            openPage(session, baseUrl);

            List<ConsoleMessage> console = session.consoleMessages();
            assertTrue(console.contains(new ConsoleMessage("INFO", "hello")), console.toString());
            assertTrue(console.contains(new ConsoleMessage("WARN", "careful")), console.toString());
            assertTrue(console.stream().anyMatch(m -> m.level().equals("ERROR") && m.text().startsWith("broken")),
                    console.toString());
            assertTrue(session.leftOutOfReplay().isEmpty(), "Playwright records every kind of evidence");

            List<Path> files = session.testEnded(dir, false);

            assertEquals(List.of(dir.resolve("trace.zip"), dir.resolve("network.txt")), files);
            assertTrue(Files.size(dir.resolve("trace.zip")) > 0);
            List<String> network = Files.readAllLines(dir.resolve("network.txt"));
            assertTrue(network.stream().anyMatch(l -> l.matches("\\+\\d+\\.\\d{3}s +GET +200 +/ +\\(document, \\d+ ms\\)"
                    + " +during “open “Replay””")), String.join("\n", network));
            // every request that started has its line, though its last events may come after the test has ended
            assertTrue(network.stream().anyMatch(l -> l.matches(".*GET +(200|—) +/data\\.json +\\(fetch, .*")),
                    String.join("\n", network));
            assertTrue(network.stream().anyMatch(l -> l.matches(".*GET +\\S+ +/missing\\.json +\\(fetch, .*")),
                    String.join("\n", network));
        } finally {
            session.close();
        }
    }

    @Test
    void anotherTestKeepsNeitherTraceNorNetworkRequestsAndReadsOnlyTheConsolesErrors(@TempDir Path dir)
            throws Exception {
        AdapterSession session = new PlaywrightAdapter().open(context(false));
        try {
            openPage(session, baseUrl);

            List<String> errors = session.consoleErrors();
            assertTrue(errors.stream().anyMatch(e -> e.startsWith("broken")), errors.toString());
            assertTrue(errors.stream().anyMatch(e -> e.contains("404")), errors.toString());
            assertFalse(errors.stream().anyMatch(e -> e.startsWith("hello") || e.startsWith("careful")),
                    errors.toString());
            assertTrue(session.testEnded(dir, false).isEmpty());
            assertFalse(Files.exists(dir.resolve("network.txt")));
        } finally {
            session.close();
        }
    }
}
