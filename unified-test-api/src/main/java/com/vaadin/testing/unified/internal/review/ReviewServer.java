package com.vaadin.testing.unified.internal.review;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The Review Server (ADR 0040): serves a run's {@code report.html} from its evidence directory, and runs the run's own
 * build lines when the page asks, one job at a time ({@link ReviewJobs}).
 * <p>
 * It listens on {@code 127.0.0.1} at a random port, as the Replay's endpoint does. Every request needs its
 * {@code Host} to be {@code 127.0.0.1:<port>}, which a page of another site reaching it by DNS rebinding can't send,
 * and the token: in the URL the goal prints ({@code ?token=…}, which sets a {@code SameSite=Strict} cookie for the
 * page's own files and calls), in the cookie, or in {@value #TOKEN_HEADER}. It sends no CORS headers. The token is
 * also in {@value #SERVER_FILE}, owner-only, for a program on the same machine.
 *
 * <pre>
 * GET  /                       report.html, with the token: sets the cookie
 * GET  /&lt;file&gt;                 a file of the evidence directory
 * GET  /api/review             the review: its run, its jobs, the actions
 * POST /api/jobs               {"action": "recheck", "scenario": "ProfileViewTest/savesName/", "step": "3"}
 * GET  /api/jobs/&lt;n&gt;           a job: its command, its state, each scenario's result, its output's last lines
 * GET  /session/&lt;job&gt;/&lt;file&gt;    a file of a job's evidence, in the Review Session
 * GET  /api/replay             the review's Replay: queued, starting, held or ended
 * GET  /api/replay/status      the held Replay's status, from its endpoint; {"held": false, …} when none is
 * POST /api/replay/command     {"command": "step"}: one command to the held Replay, as the person's
 * GET  /replay/console         to the held Replay's own console page, in a window of its own: a redirect
 * POST /api/jobs               {"action": "apply-patch", "patch": "SignUpTest.registers.patch", "scenario": …}
 * POST /api/jobs               {"action": "apply-patch", "diagnosis": "SignUpTest.registers.json", "option": 0}
 * POST /api/diagnoses          {"scenario": "CheckoutTest/pays/"}: a Test Diagnosis request, and the line to paste
 * GET  /api/diagnoses          the latest request of each scenario, with its answer; ?scenario=… for one
 * </pre>
 *
 * A job's evidence is served from the session, as the run's is from its evidence directory, so the page shows a
 * recheck's result and a recorded video beside the run's own. A held Replay's endpoint is reached through the server
 * ({@link ReviewReplay}): the page talks to one origin, and the Replay's token stays with the server.
 */
public final class ReviewServer implements AutoCloseable {

    public static final String TOKEN_HEADER = "X-Review-Token";
    /** The cookie's name, with the port: cookies are not kept apart by port, and two reviews may run at once. */
    private String cookieName() {
        return "unified_review_" + port();
    }
    /** The server's address and token, in the review's directory, readable by its owner only. */
    public static final String SERVER_FILE = "server.json";

    private final HttpServer server;
    private final ExecutorService executor;
    private final String token;
    private final Path evidence;
    private final Path reviewDir;
    private final ReviewJobs jobs;
    private final Map<String, Object> about;
    private final ReviewReplay replay = new ReviewReplay();
    private final ReviewDiagnoses diagnoses;
    private volatile Instant lastRequest = Instant.now();

    private ReviewServer(HttpServer server, ExecutorService executor, String token, Path evidence, Path reviewDir,
            ReviewJobs jobs, Map<String, Object> about, ReviewDiagnoses diagnoses) {
        this.server = server;
        this.diagnoses = diagnoses;
        this.executor = executor;
        this.token = token;
        this.evidence = evidence;
        this.reviewDir = reviewDir;
        this.jobs = jobs;
        this.about = about;
    }

    /**
     * Starts the server on a run's evidence.
     *
     * @param port the port, or 0 for a random one
     * @param reviewDir the review's own directory ({@code target/unified-review}): {@value #SERVER_FILE}, and each
     *        job's directory under {@code session/}
     * @param about what {@code /api/review} says of the run: its module, its version
     */
    public static ReviewServer start(Path evidence, Path reviewDir, ReviewCommands commands, Path workingDir,
            ReviewJobs.Launcher launcher, int port, Map<String, Object> about) throws IOException {
        byte[] random = new byte[24];
        new SecureRandom().nextBytes(random);
        String token = HexFormat.of().formatHex(random);
        HttpServer http = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        ExecutorService executor = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "unified-review");
            t.setDaemon(true);
            return t;
        });
        http.setExecutor(executor);
        ReviewJobs jobs = new ReviewJobs(reviewDir.resolve("session"), workingDir, commands, evidence, launcher);
        ReviewDiagnoses diagnoses = ReviewDiagnoses.start(reviewDir, evidence, commands, jobs, workingDir);
        ReviewServer server = new ReviewServer(http, executor, token, evidence.toAbsolutePath().normalize(), reviewDir,
                jobs, about, diagnoses);
        http.createContext("/", server::handle);
        http.start();
        try {
            Files.createDirectories(reviewDir);
            writeOwnerOnly(reviewDir.resolve(SERVER_FILE), json(Map.of("url", server.url(), "port", server.port(),
                    "token", token, "evidenceDir", server.evidence.toString(),
                    "pid", ProcessHandle.current().pid())) + "\n");
        } catch (IOException | RuntimeException e) {
            server.close();
            throw e;
        }
        return server;
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public String token() {
        return token;
    }

    /** The page's address, with the token: what the goal prints and opens. */
    public String url() {
        return "http://127.0.0.1:" + port() + "/?token=" + token;
    }

    public ReviewJobs jobs() {
        return jobs;
    }

    public ReviewDiagnoses diagnoses() {
        return diagnoses;
    }

    /** When the last request came: the goal ends the review after a while with none and no job running. */
    public Instant lastRequest() {
        return lastRequest;
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
        jobs.shutdown();
        diagnoses.close();
        try {
            Files.deleteIfExists(reviewDir.resolve(SERVER_FILE));
        } catch (IOException e) {
            // a stale server.json names a port nothing listens on
        }
    }

    // ---------------------------------------------------------------- requests

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!("127.0.0.1:" + port()).equals(exchange.getRequestHeaders().getFirst("Host"))) {
                send(exchange, 403, Map.of("error", "the Review Server answers 127.0.0.1:" + port() + " only"));
                return;
            }
            String inUrl = query(exchange.getRequestURI().getRawQuery()).get("token");
            String given = first(inUrl, exchange.getRequestHeaders().getFirst(TOKEN_HEADER), cookie(exchange));
            if (given == null || !MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
                send(exchange, 403, Map.of("error", "wrong or missing token: open the address the review printed"));
                return;
            }
            lastRequest = Instant.now();
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if (inUrl != null) {
                // the token leaves the address once the cookie has it
                exchange.getResponseHeaders().add("Set-Cookie", cookieName() + "=" + token + "; Path=/; HttpOnly; SameSite=Strict");
            }
            if (path.equals("/api/review") && method.equals("GET")) {
                send(exchange, 200, review());
            } else if (path.equals("/api/jobs") && method.equals("POST")) {
                submit(exchange);
            } else if (path.startsWith("/api/jobs/") && method.equals("GET")) {
                Integer id = number(path.substring("/api/jobs/".length()));
                ReviewJobs.Job job = id == null ? null : jobs.job(id);
                if (job == null) {
                    send(exchange, 404, Map.of("error", "no job " + path.substring("/api/jobs/".length())));
                } else {
                    send(exchange, 200, job(job, true));
                }
            } else if (path.equals("/api/diagnoses") && method.equals("POST")) {
                ask(exchange);
            } else if (path.equals("/api/diagnoses") && method.equals("GET")) {
                diagnoses.check();
                String scenario = query(exchange.getRequestURI().getRawQuery()).get("scenario");
                if (scenario == null) {
                    send(exchange, 200, Map.of("diagnoses", diagnoses.list()));
                } else {
                    java.util.Optional<Map<String, Object>> one = diagnoses.of(scenario);
                    if (one.isPresent()) {
                        send(exchange, 200, one.get());
                    } else {
                        send(exchange, 404, Map.of("error", "no Test Diagnosis asked for " + scenario));
                    }
                }
            } else if (path.equals("/api/replay") && method.equals("GET")) {
                send(exchange, 200, ReviewReplay.about(jobs));
            } else if (path.equals("/api/replay/status") && method.equals("GET")) {
                // none held is an answer, not an error: the page reads it while a Replay ends
                java.util.Optional<ReviewReplay.Answer> status = replay.status(jobs);
                if (status.isPresent()) {
                    answer(exchange, status);
                } else {
                    Map<String, Object> none = new LinkedHashMap<>(ReviewReplay.about(jobs));
                    none.put("held", false);
                    send(exchange, 200, none);
                }
            } else if (path.equals("/api/replay/command") && method.equals("POST")) {
                replayCommand(exchange);
            } else if (path.equals(CONSOLE_PATH) && method.equals("GET")) {
                console(exchange);
            } else if (path.startsWith("/api/")) {
                send(exchange, 404, Map.of("error", "no such call: " + method + " " + path));
            } else if (method.equals("GET") || method.equals("HEAD")) {
                if (inUrl != null && path.equals("/")) {
                    exchange.getResponseHeaders().add("Location", "/report.html");
                    exchange.sendResponseHeaders(303, -1);
                    return;
                }
                if (path.startsWith(SESSION_PATH)) {
                    file(exchange, jobs.session().dir().toAbsolutePath().normalize(), path.substring(SESSION_PATH.length() - 1),
                            "not in the Review Session: ");
                } else {
                    file(exchange, evidence, path.equals("/") ? "/report.html" : path, "not in the run's evidence: ");
                }
            } else {
                send(exchange, 405, Map.of("error", method + " " + path));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            // the exchange is closed: nothing more to send
        }
    }

    /** Open the full console (#1068): a redirect to the held Replay's own console page. */
    static final String CONSOLE_PATH = "/replay/console";

    /**
     * Open the full console: the held Replay's console page, at its own endpoint, its port and token from the Replay's
     * {@code console.json}. A redirect, not a proxy: the page talks to its endpoint as when the Replay opens it, and
     * its address with the token goes only to the person's browser, in the {@code Location} of a page of their own.
     */
    private void console(HttpExchange exchange) throws IOException {
        java.util.Optional<String> url = ReviewReplay.consolePage(jobs);
        if (url.isEmpty()) {
            byte[] bytes = ("<!DOCTYPE html><meta charset=utf-8><title>No Replay is held</title>"
                    + "<p>No Replay is held now: it ended, or it hasn't reached its step yet. Close this window, and "
                    + "start one with Replay before step … in the report.</p>").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-store");
            exchange.sendResponseHeaders(409, bytes.length);
            exchange.getResponseBody().write(bytes);
            return;
        }
        exchange.getResponseHeaders().add("Location", url.get());
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.getResponseHeaders().add("Referrer-Policy", "no-referrer");
        exchange.sendResponseHeaders(303, -1);
    }

    /** Where a job's evidence is served: its directory in the session, as a job's {@code dir} names it. */
    static final String SESSION_PATH = "/session/";

    /** Files of a held Replay's endpoint, with its token: the server's to read, never the page's. */
    private static final Set<String> NOT_SERVED = Set.of("console.json", "UnifiedConsole.java", SERVER_FILE);

    private void replayCommand(HttpExchange exchange) throws IOException, InterruptedException {
        Map<?, ?> m = jsonBody(exchange);
        if (m == null) {
            return;
        }
        if (!(m.get("command") instanceof String command) || command.isBlank()) {
            send(exchange, 400, Map.of("error", "send {\"command\": \"step\"}"));
            return;
        }
        answer(exchange, replay.command(jobs, command.strip()));
    }

    private void answer(HttpExchange exchange, java.util.Optional<ReviewReplay.Answer> answer) throws IOException {
        if (answer.isEmpty()) {
            send(exchange, 409, Map.of("error", "no Replay is held: start one with Replay before step …"));
            return;
        }
        byte[] bytes = answer.get().json().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.sendResponseHeaders(answer.get().status(), bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            exchange.getResponseBody().write(bytes);
        }
    }

    /** The request's JSON object; null, with the refusal sent, when it isn't one. */
    private Map<?, ?> jsonBody(HttpExchange exchange) throws IOException {
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.toLowerCase(Locale.ROOT).startsWith("application/json")) {
            send(exchange, 415, Map.of("error", "send it as application/json"));
            return null;
        }
        byte[] body;
        try (InputStream in = exchange.getRequestBody()) {
            body = in.readNBytes(64 * 1024);
        }
        try {
            if (JsonReader.parse(new String(body, StandardCharsets.UTF_8)) instanceof Map<?, ?> m) {
                return m;
            }
        } catch (RuntimeException e) {
            send(exchange, 400, Map.of("error", "not JSON: " + e.getMessage()));
            return null;
        }
        send(exchange, 400, Map.of("error", "send a JSON object"));
        return null;
    }

    private void submit(HttpExchange exchange) throws IOException {
        Map<?, ?> m = jsonBody(exchange);
        if (m == null) {
            return;
        }
        if (!(m.get("action") instanceof String action)) {
            send(exchange, 400, Map.of("error", "send {\"action\": …, \"scenario\": …}"));
            return;
        }
        String scenario = m.get("scenario") instanceof String s ? s
                : m.get("scenarios") instanceof List<?> l ? String.join(",", l.stream().map(String::valueOf).toList()) : null;
        String step = m.get("step") instanceof String s ? s : m.get("step") instanceof Number n ? String.valueOf(n) : null;
        try {
            ReviewJobs.Job job;
            if (action.equals("apply-patch") && m.get("diagnosis") instanceof String name) {
                // an option of a Test Diagnosis, on the person's click: its patch read and checked now
                diagnoses.check();
                String patch = diagnoses.patch(name, m.get("option"));
                job = jobs.submitPatch(patch, scenario != null ? scenario : diagnoses.scenarioOf(name).orElse(null));
            } else {
                job = jobs.submit(action, scenario, step, m.get("patch") instanceof String p ? p : null,
                        m.get("todo") instanceof Number n ? Integer.valueOf(n.intValue()) : null);
            }
            send(exchange, 202, job(job, false));
        } catch (IllegalArgumentException e) {
            send(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    /** Asks for a Test Diagnosis: the request is written, and the page shows the line to paste. */
    private void ask(HttpExchange exchange) throws IOException {
        Map<?, ?> m = jsonBody(exchange);
        if (m == null) {
            return;
        }
        if (!(m.get("scenario") instanceof String scenario)) {
            send(exchange, 400, Map.of("error", "send {\"scenario\": …}"));
            return;
        }
        try {
            send(exchange, 201, diagnoses.request(scenario));
        } catch (IllegalArgumentException e) {
            send(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    private Map<String, Object> review() {
        Map<String, Object> m = new LinkedHashMap<>(about);
        m.put("evidenceDir", evidence.toString());
        m.put("actions", ReviewCommands.ACTIONS);
        List<Object> list = new ArrayList<>();
        for (ReviewJobs.Job job : jobs.jobs()) {
            list.add(job(job, false));
        }
        m.put("jobs", list);
        m.put("base", jobs.session().base());
        List<Object> scenarios = new ArrayList<>();
        for (ReviewSession.Scenario s : jobs.session().scenarios(jobs.jobs())) {
            scenarios.add(ReviewSession.json(s));
        }
        m.put("scenarios", scenarios);
        m.put("todos", jobs.session().todos(jobs.jobs()));
        m.put("diagnoses", diagnoses.list());
        return m;
    }

    private Map<String, Object> job(ReviewJobs.Job job, boolean output) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", job.id);
        m.put("action", job.command.action());
        m.put("scenarios", job.command.scenarios());
        m.put("command", job.command.line());
        // read once: the job may start between two reads
        String state = job.state;
        m.put("state", state);
        String waiting = state.equals("queued") ? jobs.waitingFor(job) : null;
        if (waiting != null) {
            m.put("waitingFor", waiting);
        }
        m.put("queuedAt", job.queued.toString());
        if (job.started != null) {
            m.put("startedAt", job.started.toString());
        }
        if (job.ended != null) {
            m.put("endedAt", job.ended.toString());
        }
        if (job.exitCode != null) {
            m.put("exitCode", job.exitCode);
        }
        if (job.error != null) {
            m.put("error", job.error);
        }
        m.put("results", job.results);
        m.put("dir", reviewDir.relativize(job.dir).toString().replace('\\', '/'));
        ReviewSession.page(job, m);
        if (output) {
            m.put("output", job.tail());
        }
        return m;
    }

    /** A file of a directory, the run's evidence or the session; nothing outside it, and no token file. */
    private void file(HttpExchange exchange, Path root, String path, String refusal) throws IOException {
        String relative = URLDecoder.decode(path.substring(1), StandardCharsets.UTF_8);
        Path file = root.resolve(relative).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file) || file.getFileName() == null
                || NOT_SERVED.contains(file.getFileName().toString())) {
            send(exchange, 404, Map.of("error", refusal + path));
            return;
        }
        exchange.getResponseHeaders().add("Content-Type", type(file.getFileName().toString()));
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.getResponseHeaders().add("Referrer-Policy", "no-referrer");
        long size = Files.size(file);
        if (exchange.getRequestMethod().equals("HEAD")) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }
        exchange.sendResponseHeaders(200, size == 0 ? -1 : size);
        if (size > 0) {
            Files.copy(file, exchange.getResponseBody());
        }
    }

    static String type(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.endsWith(".html")) return "text/html; charset=utf-8";
        if (n.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (n.endsWith(".css")) return "text/css; charset=utf-8";
        if (n.endsWith(".json")) return "application/json; charset=utf-8";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".webm")) return "video/webm";
        if (n.endsWith(".svg")) return "image/svg+xml";
        if (n.endsWith(".zip")) return "application/zip";
        if (n.endsWith(".txt") || n.endsWith(".md") || n.endsWith(".log")) return "text/plain; charset=utf-8";
        return "application/octet-stream";
    }

    private static void send(HttpExchange exchange, int status, Map<String, ?> body) throws IOException {
        byte[] bytes = json(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    private String cookie(HttpExchange exchange) {
        for (String header : exchange.getRequestHeaders().getOrDefault("Cookie", List.of())) {
            for (String part : header.split(";")) {
                String p = part.strip();
                if (p.startsWith(cookieName() + "=")) {
                    return p.substring(cookieName().length() + 1);
                }
            }
        }
        return null;
    }

    private static String first(String... values) {
        for (String v : values) {
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null) {
            return out;
        }
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                out.putIfAbsent(pair.substring(0, eq), URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
            }
        }
        return out;
    }

    private static Integer number(String s) {
        return s.matches("[0-9]{1,9}") ? Integer.valueOf(s) : null;
    }

    private static void writeOwnerOnly(Path file, String content) throws IOException {
        Files.deleteIfExists(file);
        try {
            Set<PosixFilePermission> ownerOnly = PosixFilePermissions.fromString("rw-------");
            Files.createFile(file, PosixFilePermissions.asFileAttribute(ownerOnly));
        } catch (UnsupportedOperationException e) {
            // not POSIX (Windows): the user's own profile directory already keeps others out
            Files.createFile(file);
        }
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------- JSON

    static String json(Object value) {
        StringBuilder sb = new StringBuilder();
        write(sb, value);
        return sb.toString();
    }

    private static void write(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            sb.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (c < 0x20 || c == '<' || c == '>' || c == '&' || c == ' ' || c == ' ') {
                            sb.append(String.format("\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                    }
                }
            }
            sb.append('"');
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Map<?, ?> m) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                write(sb, String.valueOf(e.getKey()));
                sb.append(':');
                write(sb, e.getValue());
            }
            sb.append('}');
        } else if (value instanceof Iterable<?> list) {
            sb.append('[');
            boolean first = true;
            for (Object o : list) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                write(sb, o);
            }
            sb.append(']');
        } else {
            write(sb, String.valueOf(value));
        }
    }
}
