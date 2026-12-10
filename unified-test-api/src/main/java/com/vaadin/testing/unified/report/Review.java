package com.vaadin.testing.unified.report;

import com.vaadin.testing.unified.internal.review.ReviewCommands;
import com.vaadin.testing.unified.internal.review.ReviewJobs;
import com.vaadin.testing.unified.internal.review.ReviewServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * The Review Server (ADR 0040), as {@code mvn unified:review} starts it: a run's {@code report.html}, served on
 * {@code 127.0.0.1}, whose buttons run the run's own build lines in the project, one job at a time. The goal calls
 * {@link #run(String[], PrintStream)} with this jar at the version the run used, so the evidence and the server
 * always agree; it can be started by hand the same way:
 *
 * <pre>
 * java -cp unified-test-api.jar com.vaadin.testing.unified.report.Review --module &lt;dir&gt; [--root &lt;dir&gt;]
 *     [--evidence &lt;dir&gt;] [--port &lt;n&gt;] [--idle-minutes &lt;n&gt;] [--no-open]
 * </pre>
 *
 * Without {@code --evidence}, the module's last run: {@code target/surefire-reports/unified-evidence} or the Failsafe
 * one, whichever is newer. It ends on Ctrl-C, or after {@code --idle-minutes} (30) with no request from a page and no
 * job running.
 */
public final class Review {

    /** Where a module's runs leave their evidence, Surefire's and Failsafe's. */
    static final List<String> EVIDENCE_DIRS = List.of("target/surefire-reports/unified-evidence",
            "target/failsafe-reports/unified-evidence");

    private Review() {
    }

    public static void main(String[] args) throws Exception {
        System.exit(run(args, System.out));
    }

    /**
     * Starts the review and blocks until it ends.
     *
     * @return 0 when it ended, 2 when there was no evidence to review
     */
    public static int run(String[] args, PrintStream out) throws IOException, InterruptedException {
        Map<String, String> options = options(args);
        Path module = Path.of(options.getOrDefault("module", ".")).toAbsolutePath().normalize();
        Path root = Path.of(options.getOrDefault("root", module.toString())).toAbsolutePath().normalize();
        Optional<Path> evidence = options.containsKey("evidence")
                ? Optional.of(Path.of(options.get("evidence")).toAbsolutePath().normalize()) : lastRun(module);
        if (evidence.isEmpty() || !Files.isRegularFile(evidence.get().resolve("summary.json"))) {
            out.println("No run to review in " + module + ": run the tests first (mvn test), or name a run's evidence with "
                    + "-Dunified.from=<dir>. Looked in " + (evidence.isPresent() ? evidence.get() : String.join(" and ", EVIDENCE_DIRS)) + ".");
            return 2;
        }
        String version = version();
        ReviewCommands commands = ReviewCommands.read(evidence.get(), module, root, version);
        Map<String, Object> about = new LinkedHashMap<>();
        about.put("version", version);
        String inRoot = root.relativize(module).toString().replace('\\', '/');
        about.put("module", inRoot.isEmpty() ? String.valueOf(module.getFileName()) : inRoot);
        int port = Integer.parseInt(options.getOrDefault("port", "0"));
        Duration idle = Duration.ofMinutes(Long.parseLong(options.getOrDefault("idle-minutes", "30")));
        try (ReviewServer server = ReviewServer.start(evidence.get(), module.resolve("target/unified-review"), commands,
                module, ReviewJobs.PROCESS, port, about)) {
            Thread hook = new Thread(server::close, "unified-review-stop");
            Runtime.getRuntime().addShutdownHook(hook);
            out.println("Review Server: " + server.url());
            out.println("  the run: " + evidence.get());
            out.println("  Ctrl-C ends it; it also ends after " + idle.toMinutes() + " min with no page open and no job running.");
            if (!options.containsKey("no-open")) {
                open(server.url(), out);
            }
            while (true) {
                Thread.sleep(1000);
                if (!server.jobs().busy() && Duration.between(server.lastRequest(), Instant.now()).compareTo(idle) > 0) {
                    out.println("Review Server: no page asked anything for " + idle.toMinutes() + " min; it ends.");
                    break;
                }
            }
            try {
                Runtime.getRuntime().removeShutdownHook(hook);
            } catch (IllegalStateException e) {
                // already shutting down
            }
        }
        return 0;
    }

    /** The module's last run: the newer of its Surefire and Failsafe evidence. */
    static Optional<Path> lastRun(Path module) {
        Path newest = null;
        for (String dir : EVIDENCE_DIRS) {
            Path summary = module.resolve(dir).resolve("summary.json");
            try {
                if (Files.isRegularFile(summary) && (newest == null
                        || Files.getLastModifiedTime(summary).compareTo(Files.getLastModifiedTime(newest.resolve("summary.json"))) > 0)) {
                    newest = summary.getParent();
                }
            } catch (IOException e) {
                // unreadable: not a run to review
            }
        }
        return Optional.ofNullable(newest);
    }

    /** This jar's version, from its Maven metadata; {@code unknown} when run from classes. */
    static String version() {
        try (InputStream in = Review.class.getResourceAsStream("/META-INF/maven/org.vaadin.addons/unified-test-api/pom.properties")) {
            if (in != null) {
                Properties p = new Properties();
                p.load(in);
                return p.getProperty("version", "unknown");
            }
        } catch (IOException e) {
            // no metadata
        }
        return Optional.ofNullable(Review.class.getPackage().getImplementationVersion()).orElse("unknown");
    }

    private static void open(String url, PrintStream out) {
        try {
            if (!java.awt.GraphicsEnvironment.isHeadless() && java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
            }
        } catch (IOException | RuntimeException | LinkageError e) {
            out.println("  (no browser opened: " + e.getMessage() + "; open the address above)");
        }
    }

    static Map<String, String> options(String[] args) {
        Map<String, String> out = new LinkedHashMap<>();
        List<String> rest = new ArrayList<>(List.of(args));
        for (int i = 0; i < rest.size(); i++) {
            String a = rest.get(i);
            if (!a.startsWith("--")) {
                throw new IllegalArgumentException("not an option: " + a);
            }
            String key = a.substring(2);
            if (key.equals("no-open")) {
                out.put(key, "true");
            } else if (i + 1 < rest.size()) {
                out.put(key, rest.get(++i));
            } else {
                throw new IllegalArgumentException(a + " needs a value");
            }
        }
        return out;
    }
}
