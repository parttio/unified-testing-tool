package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The Replay a review runs, reached through the Review Server (ADR 0040): the server starts the Replay line as a job,
 * reads the {@code console.json} the held Replay writes into the job's evidence ({@code replay/<Class>.<method>/}),
 * and passes the page's commands to the Replay's endpoint, so the page talks to one origin only. The endpoint, its
 * commands and its pairing are ADR 0026's, as they are: the server is one more sender of the person's commands.
 */
final class ReviewReplay {

    /** Where a held Replay's endpoint is, as its {@code console.json} says. */
    record Endpoint(int port, String token) {
    }

    /** The endpoint's answer, passed on as it is. */
    record Answer(int status, String json) {
    }

    /** ADR 0026's header for the token. */
    static final String TOKEN_HEADER = "X-Replay-Token";
    /**
     * ADR 0026's header for who sent a command: {@code report}, the person's command from the served report's live
     * panel (#1068), which the Replay keeps in its conversation, so the console page's Conversation shows it.
     */
    static final String FROM_HEADER = "X-Replay-From";
    static final String FROM_REPORT = "report";

    private final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
            .connectTimeout(Duration.ofSeconds(5)).build();

    /** The latest Replay job, if the review ran one. */
    static ReviewJobs.Job latest(ReviewJobs jobs) {
        ReviewJobs.Job out = null;
        for (ReviewJobs.Job job : jobs.jobs()) {
            if (job.command.action().equals("replay")) {
                out = job;
            }
        }
        return out;
    }

    /** The held Replay's endpoint in a job's evidence: the newest {@code replay/*}{@code /console.json}. */
    static Optional<Endpoint> endpoint(ReviewJobs.Job job) {
        Path replays = job.dir.resolve(com.vaadin.testing.unified.internal.TestLifecycle.REPLAY_DIR);
        if (!Files.isDirectory(replays)) {
            return Optional.empty();
        }
        Path newest = null;
        FileTime newestTime = null;
        try (DirectoryStream<Path> dirs = Files.newDirectoryStream(replays)) {
            for (Path dir : dirs) {
                Path file = dir.resolve("console.json");
                if (Files.isRegularFile(file) && !Files.isSymbolicLink(file)) {
                    FileTime time = Files.getLastModifiedTime(file);
                    if (newestTime == null || time.compareTo(newestTime) > 0) {
                        newest = file;
                        newestTime = time;
                    }
                }
            }
            if (newest == null) {
                return Optional.empty();
            }
            if (JsonReader.parse(Files.readString(newest, StandardCharsets.UTF_8)) instanceof Map<?, ?> m
                    && m.get("port") instanceof Number port && port.intValue() > 0 && port.intValue() < 65536
                    && m.get("token") instanceof String token && token.matches("[0-9a-fA-F]{16,128}")) {
                return Optional.of(new Endpoint(port.intValue(), token));
            }
        } catch (IOException | RuntimeException e) {
            // written while read, or gone with the Replay: none yet
        }
        return Optional.empty();
    }

    /** What {@code GET /api/replay} says: the latest Replay job, and whether its Replay is held. */
    static Map<String, Object> about(ReviewJobs jobs) {
        Map<String, Object> m = new LinkedHashMap<>();
        ReviewJobs.Job job = latest(jobs);
        if (job == null) {
            m.put("state", "none");
            return m;
        }
        m.put("job", job.id);
        m.put("scenarios", job.command.scenarios());
        String state = job.state;
        if (state.equals("queued")) {
            m.put("state", "queued");
            String waiting = jobs.waitingFor(job);
            if (waiting != null) {
                m.put("waitingFor", waiting);
            }
        } else if (state.equals("running")) {
            m.put("state", endpoint(job).isPresent() ? "held" : "starting");
        } else {
            m.put("state", "ended");
            m.put("jobState", state);
        }
        return m;
    }

    /** The Replay's {@code status}, as its console page reads it. */
    Optional<Answer> status(ReviewJobs jobs) throws InterruptedException {
        Optional<Endpoint> endpoint = held(jobs);
        if (endpoint.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(send(HttpRequest.newBuilder(uri(endpoint.get(), "/status")).timeout(Duration.ofSeconds(10))
                .header(TOKEN_HEADER, endpoint.get().token()).GET().build()));
    }

    /** One command, sent as the person's; its answer comes when the test thread has run it. */
    Optional<Answer> command(ReviewJobs jobs, String command) throws InterruptedException {
        Optional<Endpoint> endpoint = held(jobs);
        if (endpoint.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(send(HttpRequest.newBuilder(uri(endpoint.get(), "/command")).timeout(Duration.ofHours(1))
                .header(TOKEN_HEADER, endpoint.get().token()).header(FROM_HEADER, FROM_REPORT)
                .POST(HttpRequest.BodyPublishers.ofString(command, StandardCharsets.UTF_8)).build()));
    }

    /**
     * The held Replay's own console page (ADR 0026), with its token: where Open the full console sends the person, in
     * a window of its own (#1068). The page isn't proxied: it talks to its own endpoint, as it does when the Replay
     * opens it; the server only reads where it is from the Replay's {@code console.json}.
     */
    static Optional<String> consolePage(ReviewJobs jobs) {
        return held(jobs).map(e -> "http://127.0.0.1:" + e.port() + "/?token=" + e.token());
    }

    private static Optional<Endpoint> held(ReviewJobs jobs) {
        ReviewJobs.Job job = latest(jobs);
        return job == null || !job.state.equals("running") ? Optional.empty() : endpoint(job);
    }

    private static URI uri(Endpoint endpoint, String path) {
        return URI.create("http://127.0.0.1:" + endpoint.port() + path);
    }

    private Answer send(HttpRequest request) throws InterruptedException {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new Answer(response.statusCode(), response.body().strip());
        } catch (IOException e) {
            return new Answer(502, ReviewServer.json(Map.of("error", "no Replay answers: it ended or was killed")));
        }
    }
}
