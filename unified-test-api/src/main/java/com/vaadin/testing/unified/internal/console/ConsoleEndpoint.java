package com.vaadin.testing.unified.internal.console;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The Unified Console's endpoint in the held JVM (ADR 0026): the JDK's HTTP server on {@code 127.0.0.1}, a random
 * port and a random token, as Surefire's own TCP fork channel does. Standard input is the build tool's channel in
 * a forked test JVM, so it is not used.
 * <p>
 * {@code POST /command} with the token in {@code X-Replay-Token} and one command as the body; the answer is one
 * JSON object. A request for another host name (DNS rebinding) or without the token is refused. Commands go to the
 * test thread, which answers them while it is held.
 * <p>
 * A Replay for a person also serves the console page (#778): {@code GET /?token=…}, which sends the same commands
 * to {@code POST /command?token=…} and reads where the Replay is held from {@code GET /status?token=…}. The token
 * is in the URL, the {@code Host} check is the same, and there are no CORS headers, so no other site's page can
 * read an answer. The page is the Unified Report in live mode (#1036): everything it loads comes from this endpoint,
 * out of the Unified API's jar, and its Content Security Policy lets it load and connect to nothing else.
 * <p>
 * Where it is goes into the Replay's directory, readable by its owner only: {@code console.json}, and
 * {@code UnifiedConsole.java}, a single-file program with the port and token inside that an AI Agent runs with
 * {@code java UnifiedConsole.java <command>}. Both are deleted when the endpoint closes, and by a shutdown hook
 * when the build is stopped.
 */
final class ConsoleEndpoint {

    static final String CONSOLE_JSON = "console.json";
    static final String CONSOLE_PROGRAM = "UnifiedConsole.java";
    static final String TOKEN_HEADER = "X-Replay-Token";
    /**
     * Sent by {@code UnifiedConsole.java} as {@code agent}: the AI Agent's commands, in a person's Replay (#905); and by
     * the Review Server as {@code report}: the person's commands from the served report's live panel (#1068).
     */
    static final String FROM_HEADER = "X-Replay-From";
    /** The most one command may be: a lookup, not a document. */
    private static final int MAX_COMMAND = 64 * 1024;

    private final HttpServer server;
    private final ExecutorService executor;
    private final String token;
    private final Path directory;
    private final Thread cleanup;
    /** Where the Replay is held, as JSON, for the console page; null: no console page (an AI Agent's Replay). */
    private final java.util.function.Supplier<String> status;
    private final String scenario;
    private final Pairing pairing;

    private ConsoleEndpoint(HttpServer server, ExecutorService executor, String token, Path directory,
            java.util.function.Supplier<String> status, String scenario, Pairing pairing) {
        this.server = server;
        this.executor = executor;
        this.token = token;
        this.directory = directory;
        this.status = status;
        this.scenario = scenario;
        this.pairing = pairing;
        this.cleanup = new Thread(this::deleteFiles, "unified-console-cleanup");
    }

    /**
     * Starts the endpoint and writes its files into {@code directory}.
     *
     * @param status where the Replay is held, as JSON, for the console page; null serves no console page
     */
    static ConsoleEndpoint start(Path directory, String scenario, BlockingQueue<Replay.Command> commands,
            java.util.function.Supplier<String> status) throws IOException {
        Pairing pairing = new Pairing();
        pairing.start(status != null, null);
        return start(directory, scenario, commands, status, pairing);
    }

    /**
     * Starts the endpoint for a Replay a person and an AI Agent may pair on (#905): {@code pairing} keeps who drives
     * and the conversation.
     */
    static ConsoleEndpoint start(Path directory, String scenario, BlockingQueue<Replay.Command> commands,
            java.util.function.Supplier<String> status, Pairing pairing) throws IOException {
        byte[] random = new byte[24];
        new SecureRandom().nextBytes(random);
        String token = HexFormat.of().formatHex(random);
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        // more than one: the console page reads the status while a command waits for the test thread
        ExecutorService executor = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "unified-console");
            t.setDaemon(true);
            return t;
        });
        server.setExecutor(executor);
        ConsoleEndpoint endpoint = new ConsoleEndpoint(server, executor, token, directory, status, scenario,
                pairing);
        server.createContext("/", exchange -> endpoint.handle(exchange, commands));
        server.start();
        try {
            endpoint.writeFiles(scenario);
        } catch (IOException | RuntimeException e) {
            endpoint.close();
            throw e;
        }
        try {
            Runtime.getRuntime().addShutdownHook(endpoint.cleanup);
        } catch (IllegalStateException e) {
            // the JVM is already shutting down
        }
        return endpoint;
    }

    int port() {
        return server.getAddress().getPort();
    }

    String token() {
        return token;
    }

    /** The console page's URL, with the token in it. */
    String pageUrl() {
        return "http://127.0.0.1:" + port() + "/?token=" + token;
    }

    /**
     * {@code UnifiedConsole.java}, as the output names it: an absolute path, since the test JVM runs in the module's
     * directory and whoever sends commands may not.
     */
    String consoleFile() {
        return directory.resolve(CONSOLE_PROGRAM).toAbsolutePath().normalize().toString();
    }

    // ---------------------------------------------------------------- requests

    private void handle(HttpExchange exchange, BlockingQueue<Replay.Command> commands) throws IOException {
        try (exchange) {
            if (!allowedHost(exchange.getRequestHeaders().getFirst("Host"))) {
                send(exchange, 403, Json.object().with("error", "this endpoint answers 127.0.0.1 and localhost only"));
                return;
            }
            String given = exchange.getRequestHeaders().getFirst(TOKEN_HEADER);
            if (given == null && status != null) {
                given = tokenInUrl(exchange.getRequestURI().getRawQuery());
            }
            if (given == null || !MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8),
                    token.getBytes(StandardCharsets.UTF_8))) {
                send(exchange, 403, Json.object().with("error", "wrong or missing token; use " + CONSOLE_PROGRAM
                        + (status == null ? "" : " or the console page's URL the build printed")));
                return;
            }
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if (status != null && "GET".equals(method) && "/".equals(path)) {
                sendPage(exchange);
                return;
            }
            if (status != null && "GET".equals(method) && path.startsWith(ConsolePage.PATH)) {
                sendPageFile(exchange, ConsolePage.file(path.substring(ConsolePage.PATH.length())), path);
                return;
            }
            if (status != null && "GET".equals(method) && path.startsWith(ConsolePage.REPORT_PATH)) {
                sendPageFile(exchange, ConsolePage.reportFile(path.substring(ConsolePage.REPORT_PATH.length())), path);
                return;
            }
            if (status != null && "GET".equals(method) && "/status".equals(path)) {
                send(exchange, 200, status.get());
                return;
            }
            if (status != null && "GET".equals(method) && "/conversation".equals(path)) {
                // the console page's Conversation tab, read while a command waits for the test thread (#905)
                send(exchange, 200, pairing.json(after(exchange.getRequestURI().getRawQuery()), pairing.mask()));
                return;
            }
            if (!"POST".equals(method) || !"/command".equals(path)) {
                send(exchange, 404, Json.object().with("error", "POST /command with one command"));
                return;
            }
            String line = body(exchange.getRequestBody());
            if (line == null || line.isBlank()) {
                send(exchange, 400, Json.object()
                        .with("error", "give a command: step, run, simulate, bypass, finish, run-to, describe, find, status, resume or end"));
                return;
            }
            String fromHeader = exchange.getRequestHeaders().getFirst(FROM_HEADER);
            Pairing.Side from = pairing.sender("agent".equalsIgnoreCase(fromHeader));
            String via = Pairing.VIA_REPORT.equalsIgnoreCase(fromHeader) ? Pairing.VIA_REPORT : null;
            String[] words = line.strip().split("\\s+", 2);
            String verb = words[0].toLowerCase(java.util.Locale.ROOT);
            String rest = words.length > 1 ? words[1].strip() : "";
            // talking and who drives are the endpoint's: they're answered at once, while a step runs too (#905)
            switch (verb) {
                case "note" -> {
                    send(exchange, 200, pairing.reply(from, pairing.note(from, unquoted(rest))));
                    return;
                }
                case "drive" -> {
                    send(exchange, 200, pairing.reply(from, pairing.drive(from, Pairing.Side.PERSON)));
                    return;
                }
                case "let-agent-drive" -> {
                    send(exchange, 200, pairing.reply(from, pairing.drive(from, Pairing.Side.AGENT)));
                    return;
                }
                case "conversation" -> {
                    send(exchange, 200, pairing.reply(from, pairing.json(0, pairing.mask())));
                    return;
                }
                default -> {
                }
            }
            CompletableFuture<String> answer = new CompletableFuture<>();
            commands.add(new Replay.Command(line, answer, from));
            String json;
            try {
                json = answer.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                json = Json.object().with("error", "the Replay ended").toString();
            } catch (java.util.concurrent.ExecutionException e) {
                json = Json.object().with("error", String.valueOf(e.getCause())).toString();
            }
            send(exchange, 200, pairing.answered(from, via, line.strip(), json));
        }
    }

    /** {@code after=N} in the query string, or 0. */
    private static int after(String query) {
        if (query != null) {
            for (String pair : query.split("&")) {
                if (pair.startsWith("after=")) {
                    try {
                        return Math.max(0, Integer.parseInt(pair.substring("after=".length())));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                }
            }
        }
        return 0;
    }

    /** A note's text without the quotes a shell leaves, if any. */
    private static String unquoted(String text) {
        String t = text.strip();
        if (t.length() >= 2 && (t.startsWith("'") && t.endsWith("'") || t.startsWith("\"") && t.endsWith("\""))) {
            return t.substring(1, t.length() - 1);
        }
        return t;
    }

    private boolean allowedHost(String host) {
        if (host == null) {
            return false;
        }
        String port = ":" + port();
        return host.equals("127.0.0.1" + port) || host.equals("localhost" + port);
    }

    /** {@code token=…} in a query string, or null. */
    private static String tokenInUrl(String query) {
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            if (pair.startsWith("token=")) {
                return java.net.URLDecoder.decode(pair.substring("token=".length()), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    /** The console page, for this Replay's test. Its URL holds the token: it is never cached nor sent on. */
    private void sendPage(HttpExchange exchange) throws IOException {
        ConsolePage.Page page = ConsolePage.page(scenario, token);
        var headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "text/html; charset=utf-8");
        headers.set("Cache-Control", "no-store");
        headers.set("Referrer-Policy", "no-referrer");
        headers.set("X-Frame-Options", "DENY");
        // every script and style from this endpoint, the import map by its hash, the theme's font and icons as data:
        // URLs (#1036): nothing from the network. The page sends its commands, and anything else it would send, to
        // this endpoint only
        headers.set("Content-Security-Policy", "default-src 'none'; script-src 'self' " + page.importMapHash()
                + "; style-src 'self' 'unsafe-inline'; font-src data:; img-src data:; "
                + "connect-src 'self'; frame-ancestors 'none'; base-uri 'none'");
        sendBytes(exchange, 200, page.html().getBytes(StandardCharsets.UTF_8));
    }

    /** One of the page's scripts or stylesheets (#933, #1036), asked for with the token like the page. */
    private static void sendPageFile(HttpExchange exchange, byte[] bytes, String name) throws IOException {
        if (bytes == null) {
            send(exchange, 404, Json.object().with("error", "no such file of the console page: " + name));
            return;
        }
        var headers = exchange.getResponseHeaders();
        headers.set("Content-Type", (name.endsWith(".css") ? "text/css" : "text/javascript") + "; charset=utf-8");
        headers.set("Cache-Control", "no-store");
        headers.set("X-Content-Type-Options", "nosniff");
        sendBytes(exchange, 200, bytes);
    }

    private static String body(InputStream in) throws IOException {
        byte[] bytes = in.readNBytes(MAX_COMMAND + 1);
        return bytes.length > MAX_COMMAND ? null : new String(bytes, StandardCharsets.UTF_8);
    }

    private static void send(HttpExchange exchange, int status, Json answer) throws IOException {
        send(exchange, status, answer.toString());
    }

    private static void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = (json + "\n").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        sendBytes(exchange, status, bytes);
    }

    /** The response, once its headers other than the length are set. */
    private static void sendBytes(HttpExchange exchange, int status, byte[] bytes) throws IOException {
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    // ---------------------------------------------------------------- files

    private void writeFiles(String scenario) throws IOException {
        Files.createDirectories(directory);
        writeOwnerOnly(directory.resolve(CONSOLE_JSON), Json.object().with("port", port()).with("token", token)
                .with("pid", ProcessHandle.current().pid()).with("test", scenario) + "\n");
        writeOwnerOnly(directory.resolve(CONSOLE_PROGRAM), program(port(), token));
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

    /** The single-file program an AI Agent runs, with only the JDK: one command, one JSON answer. */
    static String program(int port, String token) {
        return """
                // Sends one command to the Replay held in this folder, and prints its JSON answer.
                //   java UnifiedConsole.java describe
                //   java UnifiedConsole.java find 'page.find(UnifiedTextField.class).withLabel("Email")'
                //   java UnifiedConsole.java step
                //   java UnifiedConsole.java simulate
                //   java UnifiedConsole.java run 'assertThat(page.find(UnifiedTextField.class).withLabel("Email")).hasValue("a@b.c")'
                // Commands: step, run [code], simulate [code], bypass, finish, run-to <index>, describe, find <lookup>, status, resume, end.
                // Pairing with a person: note '<text>' writes to them, conversation reads all that was said and run; each
                // answer's fromPerson has what they said or did since your last command. Only the Driver may act.
                // After a step fails, the Replay stays held before it: run it again, bypass it, or end.
                // Written by the Unified API for this Replay only.
                import java.net.URI;
                import java.net.http.HttpClient;
                import java.net.http.HttpRequest;
                import java.net.http.HttpResponse;
                import java.time.Duration;

                public class UnifiedConsole {
                    public static void main(String[] args) throws InterruptedException {
                        String command = String.join(" ", args).strip();
                        if (command.isEmpty()) {
                            System.out.println("{\\"error\\": \\"give a command: step, run, simulate, bypass, finish, run-to, describe, find, status, resume or end\\"}");
                            System.exit(2);
                        }
                        HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
                                .connectTimeout(Duration.ofSeconds(5)).build();
                        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:%d/command"))
                                .header("%s", "%s").header("%s", "agent").timeout(Duration.ofHours(1))
                                .POST(HttpRequest.BodyPublishers.ofString(command, java.nio.charset.StandardCharsets.UTF_8)).build();
                        try {
                            // the answer's UTF-8 bytes as they came, whatever the console's own encoding
                            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
                            System.out.write(response.body(), 0, response.body().length);
                            System.out.flush();
                            if (new String(response.body(), java.nio.charset.StandardCharsets.UTF_8).contains("\\"held\\": true")) {
                                // a step failed, and the Replay goes on: say so where the JSON isn't
                                System.err.println("The Replay is still held before the step that failed: step or run runs it again, bypass moves past it, end ends the Replay.");
                            }
                            System.exit(response.statusCode() == 200 ? 0 : 1);
                        } catch (java.io.IOException e) {
                            System.out.println("{\\"error\\": \\"no Replay is held here (it ended or was killed)\\"}");
                            System.exit(1);
                        }
                    }
                }
                """.formatted(port, TOKEN_HEADER, token, FROM_HEADER);
    }

    // ---------------------------------------------------------------- closing

    /** Stops answering, after letting the last answers go out, and deletes the files. */
    void close() {
        deleteFiles();
        try {
            Runtime.getRuntime().removeShutdownHook(cleanup);
        } catch (IllegalStateException e) {
            // shutting down: the hook runs anyway
        }
        server.stop(1);
        executor.shutdown();
        try {
            executor.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void deleteFiles() {
        for (String name : new String[] { CONSOLE_JSON, CONSOLE_PROGRAM }) {
            try {
                Files.deleteIfExists(directory.resolve(name));
            } catch (IOException e) {
                System.err.println("Replay: " + directory.resolve(name) + " could not be deleted: " + e);
            }
        }
    }
}
