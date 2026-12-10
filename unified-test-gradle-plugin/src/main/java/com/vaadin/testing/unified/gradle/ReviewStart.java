package com.vaadin.testing.unified.gradle;

import com.vaadin.testing.unified.report.Review;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * How {@code unifiedReview} starts the Review Server, apart from Gradle: where a project's last run is, the
 * arguments of {@code Review.run}, and which {@code unified-test-api} serves it.
 */
final class ReviewStart {

    static final String API_GROUP = "org.vaadin.addons";
    static final String API_ARTIFACT = "unified-test-api";
    static final String REVIEW = "com.vaadin.testing.unified.report.Review";
    /** Where a test run leaves its evidence without {@code vaadin.testing.evidence-dir}, in its working directory. */
    static final String DEFAULT_EVIDENCE = "target/surefire-reports/unified-evidence";
    /** Where Maven's Failsafe runs leave theirs, as the CI guide sets it: the Review Server's own second default. */
    static final String FAILSAFE_EVIDENCE = "target/failsafe-reports/unified-evidence";

    private ReviewStart() {
    }

    /**
     * Where a test task leaves its evidence: its {@code vaadin.testing.evidence-dir}, against its working
     * directory, else the Unified API's default there.
     */
    static Path evidenceDir(Path workingDir, Object evidenceDirSetting) {
        String dir = evidenceDirSetting == null ? "" : String.valueOf(evidenceDirSetting).strip();
        return workingDir.resolve(dir.isEmpty() ? DEFAULT_EVIDENCE : dir).normalize();
    }

    /** The directories a project's runs may be in: its test tasks', then the Review Server's defaults. */
    static List<Path> evidenceDirs(Path projectDir, Collection<Path> testTaskDirs) {
        LinkedHashSet<Path> dirs = new LinkedHashSet<>(testTaskDirs);
        dirs.add(projectDir.resolve(DEFAULT_EVIDENCE).normalize());
        dirs.add(projectDir.resolve(FAILSAFE_EVIDENCE).normalize());
        return List.copyOf(dirs);
    }

    /** The last run: of these directories, the one whose {@code summary.json} is newest. */
    static Optional<Path> lastRun(List<Path> dirs) {
        Path newest = null;
        FileTime newestTime = null;
        for (Path dir : dirs) {
            Path summary = dir.resolve("summary.json");
            try {
                if (Files.isRegularFile(summary)) {
                    FileTime time = Files.getLastModifiedTime(summary);
                    if (newestTime == null || time.compareTo(newestTime) > 0) {
                        newest = dir;
                        newestTime = time;
                    }
                }
            } catch (IOException e) {
                // unreadable: not a run to review
            }
        }
        return Optional.ofNullable(newest);
    }

    /**
     * {@code Review.run}'s arguments.
     *
     * @param evidence the run to review; null with {@code from}
     * @param from the run named on the command line, a path already made absolute; null for the last run
     * @param reviewDir where, in the module, the review keeps its files: {@code build/unified-review}
     */
    static String[] args(Path module, Path root, Path evidence, String from, String artifact, int port,
            int idleMinutes, boolean open, String reviewDir) {
        List<String> args = new ArrayList<>(List.of("--module", module.toString(), "--root", root.toString(),
                "--port", String.valueOf(port), "--idle-minutes", String.valueOf(idleMinutes),
                "--review-dir", reviewDir));
        if (from != null) {
            args.add("--from");
            args.add(from);
        } else if (evidence != null) {
            args.add("--evidence");
            args.add(evidence.toString());
        }
        if (artifact != null && !artifact.isBlank()) {
            args.add("--artifact");
            args.add(artifact.strip());
        }
        if (!open) {
            args.add("--no-open");
        }
        return args.toArray(String[]::new);
    }

    /** {@code unified.from}: a run's URL as it is, a path made absolute against where Gradle was started. */
    static String from(String from, Path startedIn) {
        if (from == null || from.isBlank()) {
            return null;
        }
        return from.matches("[a-z]+://.*") ? from.strip() : startedIn.resolve(from.strip()).normalize().toString();
    }

    /**
     * Where the server comes from: the project's own {@code unified-test-api}, alone in a class loader of its own;
     * this plugin's when the project has none, or one from before the Review Server.
     *
     * @param projectApi the project's {@code unified-test-api} jar, from its test runtime classpath
     */
    static Method server(Optional<File> projectApi, Consumer<String> warn) throws NoSuchMethodException {
        if (projectApi.isPresent() && projectApi.get().isFile()) {
            try {
                URLClassLoader loader = new URLClassLoader(new URL[] {projectApi.get().toURI().toURL()},
                        ClassLoader.getPlatformClassLoader());
                return loader.loadClass(REVIEW).getMethod("run", String[].class, PrintStream.class);
            } catch (ClassNotFoundException | NoSuchMethodException | MalformedURLException e) {
                warn.accept("The project's unified-test-api (" + projectApi.get().getName() + ") has no Review Server; "
                        + "this plugin's serves the run.");
            }
        }
        return Review.class.getMethod("run", String[].class, PrintStream.class);
    }

    static int run(Method run, String[] args, PrintStream out) throws ReflectiveOperationException {
        ClassLoader before = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(run.getDeclaringClass().getClassLoader());
        try {
            return (Integer) run.invoke(null, args, out);
        } finally {
            Thread.currentThread().setContextClassLoader(before);
        }
    }
}
