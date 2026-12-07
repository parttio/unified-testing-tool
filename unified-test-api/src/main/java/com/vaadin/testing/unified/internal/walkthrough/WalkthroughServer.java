package com.vaadin.testing.unified.internal.walkthrough;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Serves the run's Video Walkthroughs once it has ended, like a Replay's console (ADR 0036): the evidence directory,
 * read only, on 127.0.0.1, answering the range requests a {@code <video>} needs to seek. The run prints one link and
 * waits until the page's "Stop serving" button, the idle timeout without a request from the page, or the build
 * stopping. On CI nobody is there to watch: nothing is served, and the run says where the files are.
 */
public final class WalkthroughServer implements AutoCloseable {

    /** What the page posts to end the wait. */
    static final String STOP = "/walkthrough/stop";

    private static final Map<String, String> TYPES = Map.of("html", "text/html; charset=utf-8", "js",
            "text/javascript; charset=utf-8", "css", "text/css; charset=utf-8", "json",
            "application/json; charset=utf-8", "webm", "video/webm", "png", "image/png", "txt",
            "text/plain; charset=utf-8", "zip", "application/zip");
    private static final Pattern RANGE = Pattern.compile("bytes=(\\d*)-(\\d*)");

    private final Path root;
    private final HttpServer server;
    private final ExecutorService executor;
    private final AtomicLong lastRequest = new AtomicLong(System.nanoTime());
    private final CountDownLatch stopped = new CountDownLatch(1);

    private WalkthroughServer(Path root) throws IOException {
        this.root = root.toAbsolutePath().normalize();
        this.server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        this.executor = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "unified-walkthrough");
            t.setDaemon(true);
            return t;
        });
        server.setExecutor(executor);
        server.createContext("/", this::handle);
    }

    /** Starts serving {@code root}, the run's evidence directory. */
    static WalkthroughServer start(Path root) throws IOException {
        WalkthroughServer started = new WalkthroughServer(root);
        started.server.start();
        return started;
    }

    /** The walkthrough page's URL. */
    String pageUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + WalkthroughPage.FILE;
    }

    /**
     * After a run that recorded Video Walkthroughs: serves them and waits, or on CI says where they are.
     *
     * @param root the run's evidence directory, with the walkthrough page in it
     * @param env the test JVM's environment: {@code CI} or {@code GITHUB_ACTIONS} means nobody is there to watch
     */
    public static void serveAndWait(Path root, Duration idleTimeout, PrintStream out, Map<String, String> env) {
        Path page = root.resolve(WalkthroughPage.FILE).toAbsolutePath().normalize();
        if (env.containsKey("CI") || env.containsKey("GITHUB_ACTIONS")) {
            out.println("Video Walkthroughs: not served on CI; the videos and their steps are in " + root.toAbsolutePath()
                    .normalize() + " (" + WalkthroughPage.FILE + " lists them)");
            out.flush();
            return;
        }
        try (WalkthroughServer server = start(root)) {
            out.println("Video Walkthroughs: " + server.pageUrl() + "   (open it in a browser; served until you press "
                    + "Stop serving there, or " + minutes(idleTimeout) + " without a visit)");
            out.flush();
            boolean idle = server.awaitStop(idleTimeout);
            out.println("Video Walkthroughs: " + (idle ? "no visit for " + minutes(idleTimeout) + ", stopped serving"
                    : "stopped serving") + "; the page is " + page);
            out.flush();
        } catch (IOException | RuntimeException e) {
            out.println("Video Walkthroughs could not be served (" + e + "); the page is " + page);
            out.flush();
        }
    }

    /**
     * Waits until the page asks to stop, or until {@code idleTimeout} has passed without a request.
     *
     * @return true when it was the idle timeout
     */
    boolean awaitStop(Duration idleTimeout) {
        long idle = idleTimeout.toNanos();
        try {
            while (true) {
                long left = idle - (System.nanoTime() - lastRequest.get());
                if (left <= 0) {
                    return true;
                }
                if (stopped.await(Math.min(left, TimeUnit.SECONDS.toNanos(1)), TimeUnit.NANOSECONDS)) {
                    return false;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static String minutes(Duration d) {
        long s = d.toSeconds();
        return s > 0 && s % 60 == 0 ?(s / 60) + (s == 60 ? " minute" : " minutes") : s + " seconds";
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            lastRequest.set(System.nanoTime());
            if (!allowedHost(exchange.getRequestHeaders().getFirst("Host"))) {
                exchange.sendResponseHeaders(403, -1); // another site's page can't read the evidence (DNS rebinding)
                return;
            }
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if (path.equals(STOP) && method.equals("POST")) {
                exchange.sendResponseHeaders(204, -1);
                stopped.countDown();
                return;
            }
            if (!method.equals("GET") && !method.equals("HEAD")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            Path file = root.resolve(path.equals("/") ? WalkthroughPage.FILE : path.substring(1)).normalize();
            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            send(exchange, file, method.equals("HEAD"));
        }
    }

    private static boolean allowedHost(String host) {
        if (host == null) {
            return false;
        }
        String name = host.replaceFirst(":\\d+$", "").toLowerCase(Locale.ROOT);
        return name.equals("127.0.0.1") || name.equals("localhost");
    }

    /** The file, or the range of it asked for. */
    private static void send(HttpExchange exchange, Path file, boolean head) throws IOException {
        String name = file.getFileName().toString();
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        exchange.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(extension, "application/octet-stream"));
        exchange.getResponseHeaders().set("Accept-Ranges", "bytes");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        long length = Files.size(file);
        long from = 0;
        long to = length - 1;
        int status = 200;
        String range = exchange.getRequestHeaders().getFirst("Range");
        Matcher m = range == null ? null : RANGE.matcher(range.trim());
        if (m != null && m.matches() && !(m.group(1).isEmpty() && m.group(2).isEmpty())) {
            if (m.group(1).isEmpty()) {
                from = Math.max(0, length - Long.parseLong(m.group(2))); // the last n bytes
            } else {
                from = Long.parseLong(m.group(1));
                if (!m.group(2).isEmpty()) {
                    to = Math.min(to, Long.parseLong(m.group(2)));
                }
            }
            if (from > to) {
                exchange.getResponseHeaders().set("Content-Range", "bytes */" + length);
                exchange.sendResponseHeaders(416, -1);
                return;
            }
            status = 206;
            exchange.getResponseHeaders().set("Content-Range", "bytes " + from + "-" + to + "/" + length);
        }
        long count = to - from + 1;
        if (head) {
            exchange.getResponseHeaders().set("Content-Length", String.valueOf(count));
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, count);
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            in.seek(from);
            byte[] buffer = new byte[64 * 1024];
            long left = count;
            while (left > 0) {
                int read = in.read(buffer, 0, (int) Math.min(buffer.length, left));
                if (read < 0) {
                    break;
                }
                exchange.getResponseBody().write(buffer, 0, read);
                left -= read;
            }
        }
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }
}
