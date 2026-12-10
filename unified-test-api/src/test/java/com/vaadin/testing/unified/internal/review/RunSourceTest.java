package com.vaadin.testing.unified.internal.review;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Where the run to review comes from (ADR 0040): a CI run's URL, an artifact's zip, or a directory. */
class RunSourceTest {

    static final String RUN = "https://github.com/acme/app/actions/runs/42/job/7";

    @TempDir
    Path temp;
    HttpServer github;
    final List<String> requests = new ArrayList<>();
    final ByteArrayOutputStream printed = new ByteArrayOutputStream();

    @AfterEach
    void stop() {
        if (github != null) {
            github.stop(0);
        }
    }

    /** An evidence artifact's zip, as GitHub serves it: the evidence directory's files at its top. */
    static byte[] zip(Map<String, String> files) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (Map.Entry<String, String> f : files.entrySet()) {
                zip.putNextEntry(new ZipEntry(f.getKey()));
                zip.write(f.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    static final Map<String, String> EVIDENCE = Map.of("summary.json", "{\"schemaVersion\": 1, \"scenarios\": []}",
            "SignUpTest/registers/user-steps.json", "{}");

    private RunSource source(Optional<Path> gh, RunSource.Programs programs, Map<String, String> env, String api) {
        return new RunSource(gh, programs, HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build(),
                host -> api, env, new PrintStream(printed, true, StandardCharsets.UTF_8), choices -> Optional.empty());
    }

    private RunSource offline() {
        return source(Optional.empty(), (w, d) -> {
            throw new AssertionError("no program runs");
        }, Map.of(), "http://unused");
    }

    /** GitHub's API as recorded: the run's artifacts, and a download that redirects to storage. */
    private String recordedApi() throws IOException {
        github = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        String base = "http://127.0.0.1:" + github.getAddress().getPort();
        github.createContext("/", exchange -> {
            String path = exchange.getRequestURI().toString();
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            requests.add(path + " " + auth);
            byte[] body;
            int status = 200;
            if (path.equals("/repos/acme/app/actions/runs/42/artifacts?per_page=100")) {
                body = ("""
                        {"total_count": 3, "artifacts": [
                          {"name": "unified-evidence-browserless", "archive_download_url": "%1$s/download/1", "expired": false},
                          {"name": "unified-evidence-playwright", "archive_download_url": "%1$s/download/2", "expired": false},
                          {"name": "surefire-reports", "archive_download_url": "%1$s/download/3", "expired": false}]}
                        """.formatted(base)).getBytes(StandardCharsets.UTF_8);
            } else if (path.equals("/download/2")) {
                exchange.getResponseHeaders().add("Location", base + "/storage/2?sig=x");
                status = 302;
                body = new byte[0];
            } else if (path.startsWith("/storage/2")) {
                body = zip(EVIDENCE);
            } else {
                status = 404;
                body = "{\"message\": \"Not Found\"}".getBytes(StandardCharsets.UTF_8);
            }
            exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        github.start();
        return base;
    }

    @Test
    void aDirectoryIsTheRunWhoseSummaryIsNearestTheTop() throws Exception {
        Path run = Files.createDirectories(temp.resolve("artifact/unified-test-demo/target/surefire-reports/unified-evidence"));
        Files.writeString(run.resolve("summary.json"), "{}");
        Files.createDirectories(run.resolve("ProfileTest/saves/replay"));
        Files.writeString(run.resolve("ProfileTest/saves/replay/summary.json"), "{}");

        assertEquals(run, offline().resolve(temp.resolve("artifact").toString(), null, temp.resolve("review")));

        Path other = Files.createDirectories(temp.resolve("artifact/other-module/target/surefire-reports/unified-evidence"));
        Files.writeString(other.resolve("summary.json"), "{}");
        IllegalArgumentException several = assertThrows(IllegalArgumentException.class,
                () -> offline().resolve(temp.resolve("artifact").toString(), null, temp.resolve("review")));
        assertTrue(several.getMessage().startsWith("several runs in"), several.getMessage());
    }

    @Test
    void anArtifactsZipIsUnpackedIntoTheReview() throws Exception {
        Path zip = temp.resolve("unified-evidence-browserless.zip");
        Files.write(zip, zip(EVIDENCE));

        Path run = offline().resolve(zip.toString(), null, temp.resolve("target/unified-review"));

        assertEquals(temp.resolve("target/unified-review/unified-evidence-browserless"), run);
        assertTrue(Files.isRegularFile(run.resolve("SignUpTest/registers/user-steps.json")));
    }

    @Test
    void aZipEntryOutsideTheDirectoryIsRefused() throws Exception {
        Path zip = temp.resolve("evil.zip");
        Files.write(zip, zip(Map.of("../../outside.txt", "x")));

        assertThrows(IOException.class, () -> offline().resolve(zip.toString(), null, temp.resolve("review")));
        assertFalse(Files.exists(temp.resolve("outside.txt")));
    }

    @Test
    void aRunsUrlIsDownloadedWithTheApiAndTheTokenGoesToGitHubOnly() throws Exception {
        String api = recordedApi();
        RunSource source = source(Optional.empty(), (w, d) -> {
            throw new AssertionError("no gh");
        }, Map.of("GITHUB_TOKEN", "t0ken"), api);

        Path run = source.resolve(RUN, "unified-evidence-playwright", temp.resolve("review"));

        assertEquals(temp.resolve("review/run-42/unified-evidence-playwright"), run);
        assertTrue(Files.isRegularFile(run.resolve("summary.json")));
        assertEquals(List.of("/repos/acme/app/actions/runs/42/artifacts?per_page=100 Bearer t0ken",
                "/download/2 Bearer t0ken", "/storage/2?sig=x null"), requests);
        // a second review of the run reads what it downloaded
        source.resolve(RUN, "unified-evidence-playwright", temp.resolve("review"));
        assertEquals(3, requests.size());
    }

    @Test
    void aRunWithAnArtifactPerTestingToolAsksWhich() throws Exception {
        RunSource source = source(Optional.empty(), null, Map.of("GITHUB_TOKEN", "t0ken"), recordedApi());

        IllegalArgumentException which = assertThrows(IllegalArgumentException.class,
                () -> source.resolve(RUN, null, temp.resolve("review")));

        assertTrue(which.getMessage().contains("-Dunified.artifact=<name>: [unified-evidence-browserless, unified-evidence-playwright]"),
                which.getMessage());
    }

    @Test
    void withoutGhOrATokenTheDownloadSaysWhatItNeeds() throws Exception {
        RunSource source = source(Optional.empty(), null, Map.of(), recordedApi());

        IllegalArgumentException needs = assertThrows(IllegalArgumentException.class,
                () -> source.resolve(RUN, "unified-evidence-playwright", temp.resolve("review")));

        assertTrue(needs.getMessage().startsWith("downloading a run's artifact needs gh"), needs.getMessage());
    }

    @Test
    void withGhTheRunIsDownloadedByGh() throws Exception {
        List<List<String>> ran = new ArrayList<>();
        RunSource source = source(Optional.of(Path.of("/usr/bin/gh")), (words, dir) -> {
            ran.add(words);
            if (words.get(1).equals("api")) {
                return """
                        {"artifacts": [{"name": "unified-evidence", "archive_download_url": "x"},
                                       {"name": "old", "archive_download_url": "y", "expired": true}]}""";
            }
            Path into = Path.of(words.get(words.indexOf("-D") + 1));
            Files.writeString(into.resolve("summary.json"), "{}");
            return "";
        }, Map.of(), "http://unused");

        Path run = source.resolve(RUN, null, temp.resolve("review"));

        assertEquals(temp.resolve("review/run-42/unified-evidence"), run);
        assertEquals(List.of("/usr/bin/gh", "api", "repos/acme/app/actions/runs/42/artifacts?per_page=100"), ran.get(0));
        assertEquals(List.of("/usr/bin/gh", "run", "download", "42", "-R", "acme/app", "-n", "unified-evidence", "-D",
                run.toString()), ran.get(1));
    }

    @Test
    void anythingElseIsNotARun() {
        assertThrows(IllegalArgumentException.class, () -> offline().resolve("https://example.com/run/42", null, temp));
        assertThrows(IllegalArgumentException.class, () -> offline().resolve(temp.resolve("nothing").toString(), null, temp));
    }

    @Test
    void theCiRunsUrlComesFromGitHubActionsEnvironment() {
        assertEquals(Optional.of("https://github.com/acme/app/actions/runs/42"), ReviewLine.runUrl(Map.of(
                "GITHUB_SERVER_URL", "https://github.com", "GITHUB_REPOSITORY", "acme/app", "GITHUB_RUN_ID", "42")));
        assertEquals(Optional.empty(), ReviewLine.runUrl(Map.of("CI", "true")));
        assertEquals("mvn org.vaadin.addons:unified-test-maven-plugin:1.2.3:review -Dunified.from=https://github.com/acme/app/actions/runs/42",
                ReviewLine.line("1.2.3", "https://github.com/acme/app/actions/runs/42"));
        assertEquals("./gradlew unifiedReview -Dunified.from=https://github.com/acme/app/actions/runs/42",
                ReviewLine.gradleLine("https://github.com/acme/app/actions/runs/42"));
    }
}
