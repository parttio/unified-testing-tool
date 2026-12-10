package com.vaadin.testing.unified.maven;

import com.vaadin.testing.unified.report.Review;
import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;

/**
 * Starts the Review Server (ADR 0040) on this module's last run: its {@code report.html}, served on
 * {@code 127.0.0.1}, whose buttons run the run's own build lines here, one at a time. It prints the page's address,
 * opens it in the default browser, and keeps the terminal until Ctrl-C, or {@code unified.idleMinutes} with no page
 * open and no job running.
 *
 * <p>The server is the project's own {@code unified-test-api}, at the version the run used, so the evidence and the
 * server agree; this plugin's copy serves a project without one.
 */
@Mojo(name = "review", requiresDependencyResolution = ResolutionScope.TEST, threadSafe = true)
public class ReviewMojo extends AbstractMojo {

    static final String API_GROUP = "org.vaadin.addons";
    static final String API_ARTIFACT = "unified-test-api";
    static final String REVIEW = "com.vaadin.testing.unified.report.Review";

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    MavenProject project;

    @Parameter(defaultValue = "${session}", readonly = true, required = true)
    MavenSession session;

    /**
     * The run to review: a GitHub Actions run's URL, an evidence artifact's zip, or a directory; the module's last
     * run without it.
     */
    @Parameter(property = "unified.from")
    String from;

    /** Which of a run's evidence artifacts, when it has one per Testing Tool: {@code unified-evidence-selenium}. */
    @Parameter(property = "unified.artifact")
    String artifact;

    /** The server's port; a free one without it. */
    @Parameter(property = "unified.port", defaultValue = "0")
    int port;

    /** Minutes with no page open and no job running after which the review ends. */
    @Parameter(property = "unified.idleMinutes", defaultValue = "30")
    int idleMinutes;

    /** Whether to open the page in the default browser. */
    @Parameter(property = "unified.open", defaultValue = "true")
    boolean open;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        Path module = project.getBasedir().toPath().toAbsolutePath().normalize();
        if (from != null && !project.isExecutionRoot()) {
            // one review of the run named, started where the goal was: its module comes from the run
            return;
        }
        if (from == null && "pom".equals(project.getPackaging()) && lastRun(module).isEmpty()) {
            // the reactor's root of a multi-module build: the runs are in its modules
            getLog().info("No run in " + project.getArtifactId() + ": run unified:review in the module whose tests ran ("
                    + "mvn unified:review -pl <module>).");
            return;
        }
        String[] args = args(module, root(module), from(module), artifact, port, idleMinutes, open);
        int exit;
        try {
            exit = run(server(project.getArtifacts()), args, System.out);
        } catch (InvocationTargetException e) {
            throw new MojoExecutionException("The Review Server stopped: " + e.getCause(), e.getCause());
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new MojoExecutionException("The Review Server could not start: " + e, e);
        }
        if (exit == 2) {
            throw new MojoFailureException("No run to review: see above. -Dunified.from takes a GitHub Actions run's URL,"
                    + " an evidence artifact's zip, or a directory.");
        }
    }

    /** The project's root, where its Maven wrapper is: the directory with {@code .mvn}, else this module. */
    private Path root(Path module) {
        File root = session == null || session.getRequest() == null ? null
                : session.getRequest().getMultiModuleProjectDirectory();
        return root == null ? module : root.toPath().toAbsolutePath().normalize();
    }

    /** {@code unified.from}, a path made absolute against the module the goal ran in. */
    private String from(Path module) {
        if (from == null || from.isBlank()) {
            return null;
        }
        return from.matches("[a-z]+://.*") ? from.strip() : module.resolve(from.strip()).normalize().toString();
    }

    static String[] args(Path module, Path root, String from, String artifact, int port, int idleMinutes, boolean open) {
        List<String> args = new ArrayList<>(List.of("--module", module.toString(), "--root", root.toString(),
                "--port", String.valueOf(port), "--idle-minutes", String.valueOf(idleMinutes)));
        if (from != null) {
            args.add("--from");
            args.add(from);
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

    static Optional<Path> lastRun(Path module) {
        return List.of("target/surefire-reports/unified-evidence", "target/failsafe-reports/unified-evidence").stream()
                .map(module::resolve).filter(dir -> Files.isRegularFile(dir.resolve("summary.json"))).findFirst();
    }

    /**
     * Where the server comes from: the project's own {@code unified-test-api}, alone in a class loader of its own; this
     * plugin's when the project has none, or one from before the Review Server.
     */
    Method server(Iterable<Artifact> artifacts) throws ReflectiveOperationException {
        for (Artifact a : artifacts) {
            if (API_GROUP.equals(a.getGroupId()) && API_ARTIFACT.equals(a.getArtifactId()) && a.getFile() != null
                    && a.getFile().exists()) {
                try {
                    URLClassLoader loader = new URLClassLoader(new URL[] {a.getFile().toURI().toURL()},
                            ClassLoader.getPlatformClassLoader());
                    Method run = loader.loadClass(REVIEW).getMethod("run", String[].class, PrintStream.class);
                    getLog().debug("Review Server from " + a.getFile());
                    return run;
                } catch (ClassNotFoundException | NoSuchMethodException | java.net.MalformedURLException e) {
                    getLog().warn("The project's unified-test-api " + a.getVersion() + " has no Review Server; "
                            + "this plugin's serves the run.");
                }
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
