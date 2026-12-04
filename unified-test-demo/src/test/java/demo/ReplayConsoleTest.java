package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

/**
 * The Unified Console's {@code simulate} and {@code run} on a real held page, on every Testing Tool (ADR 0026, #907):
 * an AI Agent's Replay, driven through its endpoint as {@code UnifiedConsole.java} drives it. A click is simulated
 * without clicking, a failing assertion is evaluated and stays held, a misspelt label answers Did you mean, code
 * the console can't read is refused, and an edited assertion that passes moves on and is recorded {@code edited}.
 * A step that fails stays held before it (#908): {@code bypass} is refused until then, and the edited retry that
 * passes makes the Replay's verdict {@code passed-with-changes}. The page as it was right after an earlier step is
 * answered from the view this Replay kept then (#902).
 */
class ReplayConsoleTest {

    /** Replayed by the test below; tagged so Surefire doesn't run it on its own. Step 5 expects the wrong name. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class Replayed {
        @Test
        @DisplayName("The user saves a name and sees it confirmed")
        void savesAName(UnifiedPage page) {
            page.navigate(ProfileView.class);
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
            page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com");
            page.find(UnifiedButton.class).withText("Save").click();
            assertThat(page.find(UnifiedNotification.class)).hasText("Saved Bob");
        }
    }

    static final String SAVE = "page.find(UnifiedButton.class).withText(\\\"Save\\\")";
    static final String NOTIFICATION = "page.find(UnifiedNotification.class)";

    final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
    Path console;

    @Test
    @Timeout(300)
    void simulateAndRunAnswerOnTheHeldPage(@TempDir Path dir) throws Exception {
        TestingTool tool = TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless"));
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(Replayed.class))
                .configurationParameter("vaadin.testing.tool", tool.name().toLowerCase())
                .configurationParameter("vaadin.testing.evidence-dir", dir.toString())
                .configurationParameter("vaadin.testing.replay.step", "4")
                .configurationParameter("vaadin.testing.replay.headless", "true")
                // the failed attempt at step 5 waits this long: well within the notification's 5 s. Held, the
                // notification stays open (#890), but not while a step runs, and a failing assertion waits it out
                .configurationParameter("vaadin.testing.timeout", "1s")
                .configurationParameter("vaadin.testing.playwright.trace", "off")
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        CompletableFuture<Void> run = CompletableFuture.runAsync(() -> LauncherFactory.create().execute(request, listener));
        Path replay = dir.resolve("replay").resolve("ReplayConsoleTest$Replayed.savesAName");
        originalRun(dir, tool);
        console = replay.resolve("console.json");
        try {
            awaitHeld(run);

            // held before the click: its own code
            String status = send("status");
            assertTrue(status.startsWith("{\"held\": \"before User Step 4: click button “Save”\", \"code\": \"" + SAVE
                    + ".click()\""), status);

            // the page as rows for the console page's grid (#898): the held step's target marked
            String rows = send("describe rows");
            assertTrue(rows.startsWith("{\"header\": \"Findable view of "), rows);
            assertTrue(rows.contains("{\"kind\": \"button\", \"name\": \"Save\", \"state\": \"\", \"lookup\": \""
                    + SAVE + "\", \"depth\": "), rows);
            assertTrue(Pattern.compile("\"name\": \"Save\", [^}]*\"interactive\": true, \"held\": true}").matcher(rows)
                    .find(), rows);
            assertTrue(Pattern.compile("\"name\": \"Name\", \"state\": \"value “Alice”\", [^}]*\"held\": false}")
                    .matcher(rows).find(), rows);

            // the page right after step 2, as this Replay kept it (#902): the name typed, the email not yet
            assertTrue(status.contains("{\"index\": \"2\", \"words\": "), status);
            assertTrue(Pattern.compile("\"index\": \"2\", [^}]*\"state\": \"ran\", \"view\": true}").matcher(status)
                    .find(), status);
            String afterTwo = send("describe rows after 2");
            assertTrue(afterTwo.startsWith("{\"after\": \"2\", \"header\": \"Findable view of "), afterTwo);
            assertTrue(Pattern.compile("\"name\": \"Name\", \"state\": \"value “Alice”\"").matcher(afterTwo).find(),
                    afterTwo);
            assertTrue(afterTwo.contains("\"name\": \"Email\"") && !afterTwo.contains("alice@example.com"), afterTwo);
            assertTrue(!afterTwo.contains("\"held\": true"), "a snapshot marks no held target: " + afterTwo);
            assertTrue(send("describe rows after 3").contains("value “alice@example.com”"));
            assertTrue(rows.contains("value “alice@example.com”"), "the live page: " + rows);

            // simulated: four checks, and nothing clicked
            String simulated = send("simulate");
            assertTrue(simulated.contains("\"kind\": \"action\", \"lookup\": {\"matches\": 1, \"found\": [\"button “Save”"),
                    simulated);
            assertTrue(simulated.contains("\"checks\": [{\"check\": \"found and unique\", \"result\": \"passed\"}, "
                    + "{\"check\": \"visible\", \"result\": \"passed\"}, {\"check\": \"enabled\", \"result\": \"passed\"}, "
                    + "{\"check\": \"not covered\", \"result\": \"passed\""), simulated);
            assertTrue(simulated.contains(tool.hasRealBrowser()
                    ? "\"spotlight\": \"not shown: the Replay has no window to draw in\""
                    : "\"spotlight\": \"skipped: Browserless has no page to draw on\""), simulated);
            String notification = send("find " + NOTIFICATION);
            assertTrue(notification.startsWith("{\"matches\": 0"), notification);

            // a misspelt label: Did you mean, never put in its place
            String misspelt = send("simulate page.find(UnifiedButton.class).withText(\"Sve\").click()");
            assertTrue(misspelt.contains("\"lookup\": {\"matches\": 0, \"didYouMean\": [\"" + SAVE), misspelt);

            // code it can't read: refused, still held
            assertTrue(send("run saveButton.click()").startsWith("{\"error\": \"can't read this code at character 1"));
            assertTrue(send("status").startsWith("{\"held\": \"before User Step 4"));

            // the click, then held before the assertion, which fails as the test has it
            String stepped = send("step");
            assertTrue(stepped.contains("\"heldBefore\": \"5\""), stepped);
            assertTrue(stepped.contains("\"code\": \"assertThat(" + NOTIFICATION + ").hasText(\\\"Saved Bob\\\")\""),
                    stepped);
            String failing = send("simulate");
            assertTrue(failing.contains("\"result\": \"failed\", \"expected\": \""), failing);
            assertTrue(failing.contains("to have text “Saved Bob”\", \"actual\": \"“Saved Alice”\"}"), failing);
            assertTrue(send("status").startsWith("{\"held\": \"before User Step 5"));
            assertTrue(send("bypass").startsWith("{\"error\": \"bypass moves past a step only after it failed"));

            // the assertion as the test has it fails: still held before it, on the same page
            String failed = send("step");
            assertTrue(failed.startsWith("{\"ran\": \"5\", \"result\": \"failed\", \"failure\": \"UnifiedAssertionError: "),
                    failed);
            assertTrue(failed.contains("\"heldBefore\": \"5\", \"held\": true"), failed);
            assertTrue(send("describe").startsWith("{\"view\": "), "describe still answers");

            // an edited expected value that passes moves on: here, to the test's end
            String edited = send("run assertThat(" + NOTIFICATION + ").hasText(\"Saved Alice\")");
            assertTrue(edited.startsWith("{\"ran\": \"5\", \"result\": \"passed\", \"edited\": \"assertThat("
                    + NOTIFICATION + ").hasText(\\\"Saved Alice\\\")\", \"retried\": true, \"note\": \"the page is as "
                    + "the failed attempt left it: a retry doesn't roll it back\", \"ended\": \"passed\"}"), edited);
        } finally {
            if (Files.exists(console)) {
                send("end");
            }
            run.get(120, TimeUnit.SECONDS);
        }
        assertEquals(1, listener.getSummary().getTestsSucceededCount(), listener.getSummary().getFailures().toString());
        String json = Files.readString(replay.resolve("ReplayConsoleTest$Replayed").resolve("savesAName")
                .resolve("user-steps.json"));
        assertTrue(json.contains("\"edited\": \"assertThat(" + NOTIFICATION + ").hasText(\\\"Saved Alice\\\")\""),
                json);
        assertTrue(json.contains("\"retried\": true"), json);
        String summary = Files.readString(replay.resolve("summary.json"));
        assertTrue(Pattern.compile("\"edited\": \\[\\s*\"5\"\\s*]").matcher(summary).find(), summary);
        assertTrue(Pattern.compile("\"retried\": \\[\\s*\"5\"\\s*]").matcher(summary).find(), summary);
        assertTrue(summary.contains("\"verdict\": \"passed-with-changes\""), "never flaky: " + summary);
    }

    /** The run being replayed, failed at the assertion, as its evidence on this machine tells it. */
    private static void originalRun(Path dir, TestingTool tool) throws Exception {
        Path original = dir.resolve("ReplayConsoleTest$Replayed").resolve("savesAName");
        Files.createDirectories(original);
        Files.writeString(original.resolve("user-steps.json"), "{\"schemaVersion\": 1, \"testClass\": "
                + "\"demo.ReplayConsoleTest$Replayed\", \"testMethod\": \"savesAName\", \"tool\": \""
                + tool.name().toLowerCase() + "\", \"status\": \"failed\", \"failure\": {\"type\": "
                + "\"com.vaadin.testing.unified.UnifiedAssertionError\", \"stepIndex\": \"5\"}, \"steps\": []}");
    }

    private void awaitHeld(CompletableFuture<Void> run) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(180);
        while (!Files.exists(console)) {
            if (System.nanoTime() > deadline || run.isDone()) {
                run.get(1, TimeUnit.SECONDS);
                throw new AssertionError("the Replay never held");
            }
            Thread.sleep(50);
        }
    }

    private String send(String command) throws Exception {
        String json = Files.readString(console);
        Matcher port = Pattern.compile("\"port\": (\\d+)").matcher(json);
        Matcher token = Pattern.compile("\"token\": \"([0-9a-f]+)\"").matcher(json);
        assertTrue(port.find() && token.find(), json);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port.group(1) + "/command"))
                .header("X-Replay-Token", token.group(1)).POST(HttpRequest.BodyPublishers.ofString(command)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body().strip();
    }
}
