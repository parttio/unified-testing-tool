package com.vaadin.testing.unified.report;

import com.vaadin.testing.unified.internal.review.ReviewCommands;
import com.vaadin.testing.unified.internal.review.ReviewJobs;
import com.vaadin.testing.unified.internal.review.ReviewServer;
import com.vaadin.testing.unified.internal.review.ReviewLine;
import com.vaadin.testing.unified.internal.review.RunSource;
import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.Revision;
import java.nio.charset.StandardCharsets;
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
 * The Review Server (ADR 0040), as {@code mvn unified:review} and {@code ./gradlew unifiedReview} start it: a run's
 * {@code report.html}, served on {@code 127.0.0.1}, whose buttons run the run's own build lines in the project, one
 * job at a time. The goal and the task call {@link #run(String[], PrintStream)} with this jar at the version the run
 * used, so the evidence and the server always agree; it can be started by hand the same way:
 *
 * <pre>
 * java -cp unified-test-api.jar com.vaadin.testing.unified.report.Review --module &lt;dir&gt; [--root &lt;dir&gt;]
 *     [--evidence &lt;dir&gt; | --from &lt;run URL, zip or dir&gt; [--artifact &lt;name&gt;]] [--port &lt;n&gt;] [--idle-minutes &lt;n&gt;] [--no-open]
 *     [--review-dir &lt;dir in the module&gt;]
 * </pre>
 *
 * Without {@code --evidence}, the module's last run: {@code target/surefire-reports/unified-evidence} or the Failsafe
 * one, whichever is newer. It ends on Ctrl-C, or after {@code --idle-minutes} (30) with no request from a page and no
 * job running. The review's own files, a downloaded run and the Review Session, go into the module's
 * {@code --review-dir}: {@code target/unified-review}, and {@code build/unified-review} from Gradle.
 */
public final class Review {

    /** Where a module's runs leave their evidence, Surefire's and Failsafe's. */
    static final List<String> EVIDENCE_DIRS = List.of("target/surefire-reports/unified-evidence",
            "target/failsafe-reports/unified-evidence");

    /** Where, in the module, the review keeps its files, without {@code --review-dir}. */
    static final String REVIEW_DIR = "target/unified-review";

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
        String reviewDir = options.getOrDefault("review-dir", REVIEW_DIR);
        Optional<Path> evidence;
        if (options.containsKey("from")) {
            try {
                evidence = Optional.of(RunSource.of(System.getenv(), out).resolve(options.get("from"),
                        options.get("artifact"), module.resolve(reviewDir)));
            } catch (IllegalArgumentException e) {
                out.println("No run to review: " + e.getMessage());
                return 2;
            }
        } else {
            evidence = options.containsKey("evidence")
                    ? Optional.of(Path.of(options.get("evidence")).toAbsolutePath().normalize()) : lastRun(module);
        }
        if (evidence.isEmpty() || !Files.isRegularFile(evidence.get().resolve("summary.json"))) {
            out.println("No run to review in " + module + ": run the tests first, or name a run's evidence with "
                    + "-Dunified.from=<dir>. Looked in " + (evidence.isPresent() ? evidence.get() : String.join(" and ", EVIDENCE_DIRS)) + ".");
            return 2;
        }
        Map<String, Object> summary = summary(evidence.get());
        module = moduleOf(summary, module, root, out);
        String version = version();
        ReviewCommands commands = ReviewCommands.read(evidence.get(), module, root, version);
        Map<String, Object> about = new LinkedHashMap<>();
        about.put("version", version);
        String inRoot = root.relativize(module).toString().replace('\\', '/');
        about.put("module", inRoot.isEmpty() ? String.valueOf(module.getFileName()) : inRoot);
        sameCode(summary, root, out).ifPresent(warning -> about.put("commitWarning", warning));
        int port = Integer.parseInt(options.getOrDefault("port", "0"));
        Duration idle = Duration.ofMinutes(Long.parseLong(options.getOrDefault("idle-minutes", "30")));
        try (ReviewServer server = ReviewServer.start(evidence.get(), module.resolve(reviewDir), commands,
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

    @SuppressWarnings("unchecked")
    static Map<String, Object> summary(Path evidence) throws IOException {
        Object json = JsonReader.parse(Files.readString(evidence.resolve("summary.json"), StandardCharsets.UTF_8));
        return json instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    /**
     * The module the run's lines run in: the one {@code summary.json}'s {@code moduleDir} names when the review was
     * started at the project's root, as for a run from CI; else the one it was started in.
     */
    static Path moduleOf(Map<String, Object> summary, Path module, Path root, PrintStream out) {
        if (module.equals(root) && summary.get("moduleDir") instanceof String dir && !dir.isBlank()) {
            Path named = root.resolve(dir).normalize();
            if (named.startsWith(root) && Files.isDirectory(named)) {
                out.println("The run's module: " + dir);
                return named;
            }
            out.println("The run's module, " + dir + ", is not in " + root + ": its lines run here.");
        }
        return module;
    }

    /**
     * A warning when the checkout is at another commit than the run tested, as a Replay's {@code replay.commit}
     * gives one: the lines run all the same, on the code here.
     */
    static Optional<String> sameCode(Map<String, Object> summary, Path root, PrintStream out) {
        if (!(summary.get("commit") instanceof String tested)) {
            return Optional.empty();
        }
        Optional<String> here = Revision.fromGit(root).map(Revision::commit);
        if (here.isEmpty() || here.get().equals(tested)) {
            return Optional.empty();
        }
        String warning = "The run tested commit " + tested.substring(0, Math.min(7, tested.length()))
                + "; this checkout is at " + here.get().substring(0, Math.min(7, here.get().length()))
                + ". Its lines run on the code here, which may not fail as it did.";
        out.println("Warning: " + warning);
        return Optional.of(warning);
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
        return ReviewLine.version();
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
