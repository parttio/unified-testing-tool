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
 * Where it is goes into the Replay's directory, readable by its owner only: {@code console.json}, and
 * {@code UnifiedConsole.java}, a single-file program with the port and token inside that an AI Agent runs with
 * {@code java UnifiedConsole.java <command>}. Both are deleted when the endpoint closes, and by a shutdown hook
 * when the build is stopped.
 */
final class ConsoleEndpoint {

    static final String CONSOLE_JSON = "console.json";
    static final String CONSOLE_PROGRAM = "UnifiedConsole.java";
    static final String TOKEN_HEADER = "X-Replay-Token";
    /** The most one command may be: a lookup, not a document. */
    private static final int MAX_COMMAND = 64 * 1024;

    private final HttpServer server;
    private final ExecutorService executor;
    private final String token;
    private final Path directory;
    private final Thread cleanup;

    private ConsoleEndpoint(HttpServer server, ExecutorService executor, String token, Path directory) {
        this.server = server;
        this.executor = executor;
        this.token = token;
        this.directory = directory;
        this.cleanup = new Thread(this::deleteFiles, "unified-console-cleanup");
    }

    /** Starts the endpoint and writes its files into {@code directory}. */
    static ConsoleEndpoint start(Path directory, String scenario, BlockingQueue<Replay.Command> commands)
            throws IOException {
        byte[] random = new byte[24];
        new SecureRandom().nextBytes(random);
        String token = HexFormat.of().formatHex(random);
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "unified-console");
            t.setDaemon(true);
            return t;
        });
        server.setExecutor(executor);
        ConsoleEndpoint endpoint = new ConsoleEndpoint(server, executor, token, directory);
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
            if (given == null || !MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8),
                    token.getBytes(StandardCharsets.UTF_8))) {
                send(exchange, 403, Json.object().with("error", "wrong or missing token; use " + CONSOLE_PROGRAM));
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod()) || !"/command".equals(exchange.getRequestURI().getPath())) {
                send(exchange, 404, Json.object().with("error", "POST /command with one command"));
                return;
            }
            String line = body(exchange.getRequestBody());
            if (line == null || line.isBlank()) {
                send(exchange, 400, Json.object()
                        .with("error", "give a command: step, finish, describe, find, resume or end"));
                return;
            }
            CompletableFuture<String> answer = new CompletableFuture<>();
            commands.add(new Replay.Command(line, answer));
            String json;
            try {
                json = answer.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                json = Json.object().with("error", "the Replay ended").toString();
            } catch (java.util.concurrent.ExecutionException e) {
                json = Json.object().with("error", String.valueOf(e.getCause())).toString();
            }
            send(exchange, 200, json);
        }
    }

    private boolean allowedHost(String host) {
        if (host == null) {
            return false;
        }
        String port = ":" + port();
        return host.equals("127.0.0.1" + port) || host.equals("localhost" + port);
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
                // Commands: step, finish, describe, find <lookup>, resume, end. Written by the Unified API for this Replay only.
                import java.net.URI;
                import java.net.http.HttpClient;
                import java.net.http.HttpRequest;
                import java.net.http.HttpResponse;
                import java.time.Duration;

                public class UnifiedConsole {
                    public static void main(String[] args) throws InterruptedException {
                        String command = String.join(" ", args).strip();
                        if (command.isEmpty()) {
                            System.out.println("{\\"error\\": \\"give a command: step, finish, describe, find, resume or end\\"}");
                            System.exit(2);
                        }
                        HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
                                .connectTimeout(Duration.ofSeconds(5)).build();
                        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:%d/command"))
                                .header("%s", "%s").timeout(Duration.ofHours(1))
                                .POST(HttpRequest.BodyPublishers.ofString(command, java.nio.charset.StandardCharsets.UTF_8)).build();
                        try {
                            // the answer's UTF-8 bytes as they came, whatever the console's own encoding
                            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
                            System.out.write(response.body(), 0, response.body().length);
                            System.out.flush();
                            System.exit(response.statusCode() == 200 ? 0 : 1);
                        } catch (java.io.IOException e) {
                            System.out.println("{\\"error\\": \\"no Replay is held here (it ended or was killed)\\"}");
                            System.exit(1);
                        }
                    }
                }
                """.formatted(port, TOKEN_HEADER, token);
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
