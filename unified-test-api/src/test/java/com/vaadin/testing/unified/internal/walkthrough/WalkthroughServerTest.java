package com.vaadin.testing.unified.internal.walkthrough;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The run's Video Walkthroughs, served after it like a Replay's console (ADR 0036). */
class WalkthroughServerTest {

    @TempDir
    Path root;
    private final byte[] video = new byte[1000];
    private final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();

    @BeforeEach
    void evidence() throws Exception {
        for (int i = 0; i < video.length; i++) {
            video[i] = (byte) i;
        }
        Files.createDirectories(root.resolve("CheckoutTest/pays"));
        Files.write(root.resolve("CheckoutTest/pays/video.webm"), video);
        Files.writeString(root.resolve(WalkthroughPage.FILE), "<!doctype html><title>Video Walkthrough</title>");
        Files.writeString(root.getParent().resolve("secret.txt"), "not the evidence");
    }

    private HttpResponse<byte[]> get(WalkthroughServer server, String path, String range) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(server.pageUrl().replace(WalkthroughPage.FILE,
                "") + path));
        if (range != null) {
            request.header("Range", range);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofByteArray());
    }

    @Test
    void servesTheEvidenceDirectoryAndTheRangesAVideoSeeksWith() throws Exception {
        try (WalkthroughServer server = WalkthroughServer.start(root)) {
            assertTrue(server.pageUrl().matches("http://127\\.0\\.0\\.1:\\d+/walkthrough\\.html"), server.pageUrl());
            HttpResponse<byte[]> page = get(server, "walkthrough.html", null);
            assertEquals(200, page.statusCode());
            assertEquals("text/html; charset=utf-8", page.headers().firstValue("Content-Type").orElseThrow());

            HttpResponse<byte[]> whole = get(server, "CheckoutTest/pays/video.webm", null);
            assertEquals(200, whole.statusCode());
            assertEquals("bytes", whole.headers().firstValue("Accept-Ranges").orElseThrow());
            assertArrayEquals(video, whole.body());

            HttpResponse<byte[]> part = get(server, "CheckoutTest/pays/video.webm", "bytes=100-199");
            assertEquals(206, part.statusCode());
            assertEquals("bytes 100-199/1000", part.headers().firstValue("Content-Range").orElseThrow());
            assertArrayEquals(Arrays.copyOfRange(video, 100, 200), part.body());

            HttpResponse<byte[]> rest = get(server, "CheckoutTest/pays/video.webm", "bytes=990-");
            assertEquals("bytes 990-999/1000", rest.headers().firstValue("Content-Range").orElseThrow());
            HttpResponse<byte[]> last = get(server, "CheckoutTest/pays/video.webm", "bytes=-5");
            assertArrayEquals(Arrays.copyOfRange(video, 995, 1000), last.body());
            assertEquals(416, get(server, "CheckoutTest/pays/video.webm", "bytes=2000-").statusCode());
        }
    }

    @Test
    void servesNothingOutsideTheEvidenceDirectoryAndOnlyToItsOwnHost() throws Exception {
        try (WalkthroughServer server = WalkthroughServer.start(root)) {
            assertEquals(404, get(server, "../secret.txt", null).statusCode());
            assertEquals(404, get(server, "%2E%2E/secret.txt", null).statusCode());
            assertEquals(404, get(server, "CheckoutTest/missing.webm", null).statusCode());

            int port = URI.create(server.pageUrl()).getPort();
            try (Socket socket = new Socket("127.0.0.1", port)) {
                socket.getOutputStream().write(("GET /walkthrough.html HTTP/1.1\r\nHost: attacker.example:" + port
                        + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                String answer = new String(socket.getInputStream().readAllBytes(), StandardCharsets.US_ASCII);
                assertTrue(answer.startsWith("HTTP/1.1 403"), answer);
            }
        }
    }

    @Test
    void theWaitEndsWhenThePageAsksOrAfterTheIdleTimeout() throws Exception {
        try (WalkthroughServer server = WalkthroughServer.start(root)) {
            CompletableFuture<Boolean> idle = CompletableFuture.supplyAsync(() -> server.awaitStop(Duration.ofMinutes(1)));
            Thread.sleep(100);
            assertFalse(idle.isDone());
            HttpResponse<byte[]> stop = client.send(HttpRequest.newBuilder(URI.create(server.pageUrl()
                    .replace(WalkthroughPage.FILE, "walkthrough/stop"))).POST(HttpRequest.BodyPublishers.noBody())
                    .build(), HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(204, stop.statusCode());
            assertFalse(idle.get(5, TimeUnit.SECONDS), "stopped from the page, not idle");
        }
        try (WalkthroughServer server = WalkthroughServer.start(root)) {
            assertTrue(server.awaitStop(Duration.ofMillis(200)), "no visit: the idle timeout");
        }
    }

    @Test
    void onCiNothingIsServedAndTheRunSaysWhereTheFilesAre() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);

        WalkthroughServer.serveAndWait(root, Duration.ofMinutes(15), out, Map.of("CI", "true"));

        String said = bytes.toString(StandardCharsets.UTF_8);
        assertEquals("Video Walkthroughs: not served on CI; the videos and their steps are in "
                + root.toAbsolutePath().normalize() + " (walkthrough.html lists them)\n", said);
    }

    @Test
    void elsewhereTheRunPrintsOneLinkAndSaysWhenItStopsServing() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);

        WalkthroughServer.serveAndWait(root, Duration.ofMillis(300), out, Map.of());

        String[] lines = bytes.toString(StandardCharsets.UTF_8).split("\n");
        assertTrue(lines[0].matches("Video Walkthroughs: http://127\\.0\\.0\\.1:\\d+/walkthrough\\.html   \\(open it in "
                + "a browser; served until you press Stop serving there, or 0 seconds without a visit\\)"), lines[0]);
        assertTrue(lines[1].startsWith("Video Walkthroughs: no visit for 0 seconds, stopped serving; the page is "),
                lines[1]);
    }
}
