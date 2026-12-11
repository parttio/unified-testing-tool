package com.vaadin.testing.unified.internal.review;

import static com.vaadin.testing.unified.internal.review.ReviewRun.SIGN_UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Review Server (ADR 0040): on loopback, for the page with its token, and only the run's own actions. */
class ReviewServerTest {

    @TempDir
    Path project;
    Path review;
    ReviewServer server;
    /** What the server's builds do: nothing, unless a test says otherwise. */
    volatile ReviewJobs.Launcher build = (words, dir, output) -> 0;

    @BeforeEach
    void start() throws Exception {
        Path evidence = ReviewRun.write(project.resolve("evidence"));
        Files.writeString(evidence.resolve("report.html"), "<!DOCTYPE html><title>report</title>");
        Files.writeString(project.resolve("secret.txt"), "not served");
        review = project.resolve("unified-review");
        server = ReviewServer.start(evidence, review, ReviewCommands.read(evidence, project, project, "1.2.3"), project,
                (words, dir, output) -> build.run(words, dir, output), 0, Map.of("version", "1.2.3"));
    }

    @AfterEach
    void stop() {
        server.close();
    }

    /** A raw request, so its Host header is the test's to choose. */
    private String request(String method, String path, String host, Map<String, String> headers, String body)
            throws IOException {
        try (Socket socket = new Socket("127.0.0.1", server.port())) {
            StringBuilder sb = new StringBuilder(method + " " + path + " HTTP/1.1\r\nHost: " + host + "\r\nConnection: close\r\n");
            headers.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\r\n"));
            byte[] bytes = body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
            sb.append("Content-Length: ").append(bytes.length).append("\r\n\r\n");
            OutputStream out = socket.getOutputStream();
            out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            out.write(bytes);
            out.flush();
            InputStream in = socket.getInputStream();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String host() {
        return "127.0.0.1:" + server.port();
    }

    private String get(String path) throws IOException {
        return request("GET", path, host(), Map.of(ReviewServer.TOKEN_HEADER, server.token()), null);
    }

    private static int status(String response) {
        return Integer.parseInt(response.substring(9, 12));
    }

    @Test
    void anotherHostIsRefusedEvenWithTheToken() throws Exception {
        // a page of another site that names itself 127.0.0.1 through DNS still sends its own Host
        assertEquals(403, status(request("GET", "/api/review", "evil.example:" + server.port(),
                Map.of(ReviewServer.TOKEN_HEADER, server.token()), null)));
        assertEquals(403, status(request("GET", "/api/review", "localhost:" + server.port(),
                Map.of(ReviewServer.TOKEN_HEADER, server.token()), null)));
    }

    @Test
    void withoutTheTokenNothingIsAnswered() throws Exception {
        assertEquals(403, status(request("GET", "/report.html", host(), Map.of(), null)));
        assertEquals(403, status(request("GET", "/api/review", host(), Map.of(ReviewServer.TOKEN_HEADER, "0" + server.token()), null)));
    }

    @Test
    void theAddressWithTheTokenGivesTheCookieAndOpensTheReport() throws Exception {
        String response = request("GET", "/?token=" + server.token(), host(), Map.of(), null);

        assertEquals(303, status(response));
        assertTrue(response.contains("Location: /report.html"), response);
        assertTrue(response.toLowerCase(java.util.Locale.ROOT).contains(("Set-Cookie: unified_review_" + server.port() + "=" + server.token()
                + "; Path=/; HttpOnly; SameSite=Strict").toLowerCase(java.util.Locale.ROOT)), response);
        String page = request("GET", "/report.html", host(),
                Map.of("Cookie", "unified_review_" + server.port() + "=" + server.token()), null);
        assertEquals(200, status(page));
        assertTrue(page.contains("<title>report</title>"), page);
        assertFalse(server.jobs().busy());
    }

    @Test
    void onlyTheRunsEvidenceIsServed() throws Exception {
        assertEquals(404, status(get("/../secret.txt")));
        assertEquals(404, status(get("/%2e%2e/secret.txt")));
        assertEquals(200, status(get("/" + SIGN_UP + "user-steps.json")));
    }

    @Test
    void anActionIsJsonAndRunsTheRunsOwnLine() throws Exception {
        // a form, which a page of another site could post, is not an action
        assertEquals(415, status(request("POST", "/api/jobs", host(),
                Map.of(ReviewServer.TOKEN_HEADER, server.token(), "Content-Type", "text/plain"), "{}")));
        assertEquals(400, status(request("POST", "/api/jobs", host(),
                Map.of(ReviewServer.TOKEN_HEADER, server.token(), "Content-Type", "application/json"),
                "{\"action\": \"recheck\", \"scenario\": \"NotThere/\"}")));

        String accepted = request("POST", "/api/jobs", host(),
                Map.of(ReviewServer.TOKEN_HEADER, server.token(), "Content-Type", "application/json"),
                "{\"action\": \"recheck\", \"scenario\": \"" + SIGN_UP + "\"}");

        assertEquals(202, status(accepted));
        ReviewJobsTest.await(() -> !server.jobs().busy());
        String job = get("/api/jobs/1");
        assertTrue(job.contains("\"state\":\"passed\""), job);
        assertTrue(job.contains("-Dtest='SignUpTest#registers'"), job);
        assertEquals(404, status(get("/api/jobs/2")));
        assertTrue(get("/api/review").contains("\"actions\":[\"recheck\""));
    }

    @Test
    void theServerFileIsTheOwnersOnlyAndGoesWithTheServer() throws Exception {
        Path file = review.resolve(ReviewServer.SERVER_FILE);
        assertTrue(Files.readString(file).contains("\"token\":\"" + server.token() + "\""));
        if (file.getFileSystem().supportedFileAttributeViews().contains("posix")) {
            assertEquals(Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE),
                    Files.getPosixFilePermissions(file));
        }
        server.close();
        assertFalse(Files.exists(file));
    }

    private String post(String path, String json) throws IOException {
        return request("POST", path, host(), Map.of(ReviewServer.TOKEN_HEADER, server.token(), "Content-Type",
                "application/json"), json);
    }

    private static String body(String response) {
        return response.substring(response.indexOf("\r\n\r\n") + 4);
    }

    @Test
    void aJobsEvidenceIsServedFromTheSessionButNotTheReplaysToken() throws Exception {
        build = (words, dir, output) -> {
            Path jobDir = Path.of(words.get(words.size() - 1).substring("-Dvaadin.testing.evidence-dir=".length()));
            Files.createDirectories(jobDir.resolve(SIGN_UP));
            Files.writeString(jobDir.resolve(SIGN_UP).resolve("user-steps.json"), "{\"status\": \"passed\"}");
            Files.createDirectories(jobDir.resolve("replay/SignUpTest.registers"));
            Files.writeString(jobDir.resolve("replay/SignUpTest.registers/console.json"), "{\"token\": \"secret\"}");
            return 0;
        };
        assertEquals(202, status(post("/api/jobs", "{\"action\": \"recheck\", \"scenario\": \"" + SIGN_UP + "\"}")));
        ReviewJobsTest.await(() -> !server.jobs().busy());

        String dir = "/session/1-recheck-SignUpTest.registers/";
        String steps = get(dir + SIGN_UP + "user-steps.json");
        assertEquals(200, status(steps));
        assertTrue(body(steps).contains("passed"), steps);
        assertEquals(200, status(get(dir + "build.log")));
        assertEquals(200, status(get("/session/session.json")));
        assertEquals(404, status(get(dir + "replay/SignUpTest.registers/console.json")));
        assertEquals(404, status(get("/session/../../secret.txt")));
        assertEquals(404, status(get("/session/%2e%2e/%2e%2e/secret.txt")));
    }

    @Test
    void aHeldReplayIsReachedThroughTheServerWithItsOwnToken() throws Exception {
        assertTrue(body(get("/api/replay")).contains("\"state\":\"none\""));
        String none = get("/api/replay/status");
        assertEquals(200, status(none));
        assertTrue(body(none).contains("\"held\":false"), none);
        // Open the full console, with none held: a page that says so, no redirect
        String noConsole = get("/replay/console");
        assertEquals(409, status(noConsole));
        assertTrue(noConsole.contains("No Replay is held"), noConsole);
        // a Replay's endpoint, as ADR 0026 has it: its token in X-Replay-Token; the person's commands from the report
        // say so in X-Replay-From (#1068), so its conversation keeps them for the console page
        String token = "ab".repeat(24);
        java.util.List<String> heard = new java.util.concurrent.CopyOnWriteArrayList<>();
        java.util.concurrent.CountDownLatch ended = new java.util.concurrent.CountDownLatch(1);
        com.sun.net.httpserver.HttpServer endpoint = com.sun.net.httpserver.HttpServer.create(
                new java.net.InetSocketAddress(java.net.InetAddress.getLoopbackAddress(), 0), 0);
        endpoint.createContext("/", exchange -> {
            try (exchange) {
                String given = exchange.getRequestHeaders().getFirst("X-Replay-Token");
                String answer;
                int code = 200;
                if (!token.equals(given)) {
                    code = 403;
                    answer = "{\"error\": \"wrong token\"}";
                } else if (exchange.getRequestURI().getPath().equals("/status")) {
                    answer = "{\"held\": \"before User Step 2: click “Register”\"}";
                } else {
                    String command = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    heard.add(command + " from " + exchange.getRequestHeaders().getFirst("X-Replay-From"));
                    answer = command.equals("end") ? "{\"ended\": true}" : "{\"heldBefore\": \"3\"}";
                    if (command.equals("end")) {
                        ended.countDown();
                    }
                }
                byte[] bytes = answer.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(code, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
        endpoint.start();
        try {
            java.util.concurrent.CountDownLatch started = new java.util.concurrent.CountDownLatch(1);
            build = (words, dir, output) -> {
                assertTrue(words.contains("-Dvaadin.testing.replay.step=2"), words.toString());
                started.await();
                Path jobDir = Path.of(words.get(words.size() - 1).substring("-Dvaadin.testing.evidence-dir=".length()));
                Path replay = Files.createDirectories(jobDir.resolve("replay/SignUpTest.registers"));
                Files.writeString(replay.resolve("console.json"), "{\"port\": " + endpoint.getAddress().getPort()
                        + ", \"token\": \"" + token + "\", \"pid\": 1, \"test\": \"SignUpTest.registers\"}");
                ended.await(10, java.util.concurrent.TimeUnit.SECONDS);
                Files.delete(replay.resolve("console.json"));
                return 0;
            };
            assertEquals(202, status(post("/api/jobs", "{\"action\": \"replay\", \"scenario\": \"" + SIGN_UP
                    + "\", \"step\": \"2\"}")));
            ReviewJobsTest.await(() -> body(uncheckedGet("/api/replay")).contains("\"state\":\"starting\""));
            started.countDown();
            ReviewJobsTest.await(() -> body(uncheckedGet("/api/replay")).contains("\"state\":\"held\""));

            String status = get("/api/replay/status");
            assertEquals(200, status(status));
            assertTrue(body(status).contains("before User Step 2"), status);
            // Open the full console (#1068): to the held Replay's own console page, its port and token from its
            // console.json; a redirect for the person's browser, not a proxy, and the token never in a page's JSON
            String console = get("/replay/console");
            assertEquals(303, status(console));
            assertTrue(console.contains("Location: http://127.0.0.1:" + endpoint.getAddress().getPort() + "/?token=" + token),
                    console);
            assertFalse(get("/api/replay").contains(token));
            assertFalse(get("/api/review").contains(token));
            assertEquals(403, status(request("GET", "/replay/console", host(), Map.of(), null)), "the server's token first");
            // a form can't send a command, as it can't start a job
            assertEquals(415, status(request("POST", "/api/replay/command", host(),
                    Map.of(ReviewServer.TOKEN_HEADER, server.token(), "Content-Type", "text/plain"), "step")));
            String step = post("/api/replay/command", "{\"command\": \"step\"}");
            assertEquals(200, status(step));
            assertTrue(body(step).contains("\"heldBefore\": \"3\""), step);
            assertEquals(200, status(post("/api/replay/command", "{\"command\": \"end\"}")));

            assertEquals(java.util.List.of("step from report", "end from report"), heard);
            ReviewJobsTest.await(() -> !server.jobs().busy());
            assertTrue(body(get("/api/replay")).contains("\"state\":\"ended\""));
            assertEquals(409, status(get("/replay/console")), "the console page went with the Replay");
            assertEquals(409, status(post("/api/replay/command", "{\"command\": \"step\"}")));
        } finally {
            endpoint.stop(0);
        }
    }

    private String uncheckedGet(String path) {
        try {
            return get(path);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
