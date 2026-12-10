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

    @BeforeEach
    void start() throws Exception {
        Path evidence = ReviewRun.write(project.resolve("evidence"));
        Files.writeString(evidence.resolve("report.html"), "<!DOCTYPE html><title>report</title>");
        Files.writeString(project.resolve("secret.txt"), "not served");
        review = project.resolve("unified-review");
        server = ReviewServer.start(evidence, review, ReviewCommands.read(evidence, project, project, "1.2.3"), project,
                (words, dir, output) -> 0, 0, Map.of("version", "1.2.3"));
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
}
