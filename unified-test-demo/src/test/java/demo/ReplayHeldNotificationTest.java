package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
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
 * A held Replay keeps open notifications open (ADR 0026, #890): held longer than a notification's duration before an
 * assertion on it, the notification is still there for {@code find}, {@code describe} and the assertion, and closes
 * on its own again once the Replay lets the test go. An AI Agent's Replay, driven through its endpoint. Browserless
 * has no client timer, so its notifications stay open until the server closes them: nothing to keep open there.
 */
class ReplayHeldNotificationTest {

    /** Replayed by the test below; tagged so Surefire doesn't run it on its own. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class Replayed {
        @Test
        @DisplayName("The user saves a name and the confirmation goes away")
        void savesAName(UnifiedPage page) {
            page.navigate(ProfileView.class);
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
            page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com");
            page.find(UnifiedButton.class).withText("Save").click();
            assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alice");
            assertThat(page.find(UnifiedNotification.class)).isClosed();
        }
    }

    /** {@code Notification.show}'s duration, 5 s, and a little more. */
    static final long LONGER_THAN_THE_NOTIFICATION = 6_500;

    final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
    Path console;

    @Test
    @Timeout(300)
    void heldLongerThanItsDurationTheNotificationStaysOpen(@TempDir Path dir) throws Exception {
        TestingTool tool = TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless"));
        assumeTrue(tool.hasRealBrowser(), "Browserless has no client timer: a notification stays open until the "
                + "server closes it");
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(Replayed.class))
                .configurationParameter("vaadin.testing.tool", tool.name().toLowerCase())
                .configurationParameter("vaadin.testing.evidence-dir", dir.toString())
                .configurationParameter("vaadin.testing.replay.step", "5")
                .configurationParameter("vaadin.testing.replay.headless", "true")
                .configurationParameter("vaadin.testing.playwright.trace", "off")
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        CompletableFuture<Void> run = CompletableFuture.runAsync(() -> LauncherFactory.create().execute(request, listener));
        Path replay = dir.resolve("replay").resolve("ReplayHeldNotificationTest$Replayed.savesAName");
        originalRun(dir, tool);
        console = replay.resolve("console.json");
        try {
            awaitHeld(run);
            assertTrue(send("status").startsWith("{\"held\": \"before User Step 5"));

            // held longer than the notification's duration: it is still open
            Thread.sleep(LONGER_THAN_THE_NOTIFICATION);
            String found = send("find page.find(UnifiedNotification.class)");
            assertTrue(found.startsWith("{\"matches\": 1"), found);
            String described = send("describe");
            assertTrue(described.contains("Saved Alice"), described);

            // the assertion passes as it does without holding; held before the next step, it is kept open again
            String stepped = send("step");
            assertTrue(stepped.startsWith("{\"ran\": \"5\", \"result\": \"passed\""), stepped);
            assertTrue(stepped.contains("\"heldBefore\": \"6\""), stepped);
            Thread.sleep(LONGER_THAN_THE_NOTIFICATION);
            assertTrue(send("find page.find(UnifiedNotification.class)").startsWith("{\"matches\": 1"));

            // let go, it closes on its own again: step 6 waits for that
            assertTrue(send("resume").startsWith("{\"resumed\": true"));
        } finally {
            if (Files.exists(console)) {
                send("end");
            }
            run.get(120, TimeUnit.SECONDS);
        }
        assertEquals(1, listener.getSummary().getTestsSucceededCount(), listener.getSummary().getFailures().toString());
        String summary = Files.readString(replay.resolve("summary.json"));
        // the original run failed at step 5; holding no longer fails it there
        assertTrue(summary.contains("\"verdict\": \"") && !summary.contains("\"verdict\": \"fails-at-"), summary);
    }

    /**
     * The run being replayed: failed at the assertion on the notification, as one held past the notification's
     * duration did before #890.
     */
    private static void originalRun(Path dir, TestingTool tool) throws Exception {
        Path original = dir.resolve("ReplayHeldNotificationTest$Replayed").resolve("savesAName");
        Files.createDirectories(original);
        Files.writeString(original.resolve("user-steps.json"), "{\"schemaVersion\": 1, \"testClass\": "
                + "\"demo.ReplayHeldNotificationTest$Replayed\", \"testMethod\": \"savesAName\", \"tool\": \""
                + tool.name().toLowerCase() + "\", \"status\": \"failed\", \"failure\": {\"type\": "
                + "\"com.vaadin.testing.unified.UnifiedAssertionError\", \"stepIndex\": \"5\"}, \"steps\": []}");
    }

    /** Until the endpoint has written where it listens: the file can be there a moment before. */
    private void awaitHeld(CompletableFuture<Void> run) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(180);
        while (!Files.exists(console) || !Files.readString(console).contains("\"token\"")) {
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
