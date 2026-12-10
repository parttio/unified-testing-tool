package com.vaadin.testing.unified.gradle;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.ConfigurationContainer;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.artifacts.result.ResolvedArtifactResult;
import org.gradle.api.execution.TaskExecutionGraph;
import org.gradle.api.file.Directory;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.TaskContainer;
import org.gradle.api.tasks.UntrackedTask;
import org.gradle.api.tasks.testing.Test;

/**
 * Starts the Review Server (ADR 0040) on this project's last run: its {@code report.html}, served on
 * {@code 127.0.0.1}, whose buttons run the run's own Gradle lines here, one at a time. It prints the page's address,
 * opens it in the default browser, and keeps the terminal until Ctrl-C, or {@code unified.idleMinutes} with no page
 * open and no job running.
 *
 * <p>The last run is the newest of the project's test tasks' evidence directories ({@code vaadin.testing.evidence-dir},
 * else {@code target/surefire-reports/unified-evidence} in the task's working directory). The server is the
 * project's own {@code unified-test-api}, at the version the run used, so the evidence and the server agree; this
 * plugin's copy serves a project without one. The review keeps its files in {@code build/unified-review}.
 */
@UntrackedTask(because = "it serves a run until it ends, and its jobs write the evidence")
public abstract class ReviewTask extends DefaultTask {

    /**
     * The run to review: a GitHub Actions run's URL, an evidence artifact's zip, or a directory; the project's last
     * run without it. {@code -Dunified.from} or {@code -Punified.from}.
     */
    @Input
    @Optional
    public abstract Property<String> getFrom();

    /** Which of a run's evidence artifacts, when it has one per Testing Tool: {@code unified-evidence-selenium}. */
    @Input
    @Optional
    public abstract Property<String> getArtifact();

    /** The server's port; a free one with 0. */
    @Input
    public abstract Property<Integer> getPort();

    /** Minutes with no page open and no job running after which the review ends. */
    @Input
    public abstract Property<Integer> getIdleMinutes();

    /** Whether to open the page in the default browser. */
    @Input
    public abstract Property<Boolean> getOpen();

    /** What the review needs of its project, taken when the task is configured: a task's action has no project. */
    private Path projectDir;
    private Path rootDir;
    private Path startedIn;
    private String projectName;
    private Provider<Directory> buildDir;
    private TaskContainer tasks;
    private ConfigurationContainer configurations;
    private TaskExecutionGraph taskGraph;

    /** Takes what the review needs of its project. */
    void of(Project project) {
        projectDir = project.getProjectDir().toPath().toAbsolutePath().normalize();
        rootDir = project.getRootDir().toPath().toAbsolutePath().normalize();
        startedIn = project.getGradle().getStartParameter().getCurrentDir().toPath().toAbsolutePath().normalize();
        projectName = project.getDisplayName();
        buildDir = project.getLayout().getBuildDirectory();
        tasks = project.getTasks();
        configurations = project.getConfigurations();
        taskGraph = project.getGradle().getTaskGraph();
    }

    @TaskAction
    public void review() {
        List<Task> reviews = taskGraph.getAllTasks().stream().filter(t -> t.getName().equals(UnifiedPlugin.TASK))
                .toList();
        String from = ReviewStart.from(getFrom().getOrNull(), startedIn);
        Path module = projectDir;
        Path evidence = null;
        if (from != null) {
            if (!reviews.isEmpty() && reviews.get(0) != this) {
                // one review of the run named: the first project's
                return;
            }
            // of several projects, the run's summary.json names the one whose tests ran, as at a Maven reactor's root
            module = reviews.size() > 1 ? rootDir : projectDir;
        } else {
            List<Path> dirs = ReviewStart.evidenceDirs(projectDir, testTaskDirs());
            evidence = ReviewStart.lastRun(dirs).orElse(null);
            if (evidence == null) {
                String looked = String.join(", ", dirs.stream().map(d -> projectDir.relativize(d).toString()).toList());
                if (reviews.size() > 1) {
                    getLogger().lifecycle("No run in " + projectName + " (looked in " + looked + ").");
                    return;
                }
                throw new GradleException("No run to review in " + projectName + ": run the tests first, or name a run"
                        + " with -Dunified.from=<a GitHub Actions run's URL, an evidence artifact's zip, or a"
                        + " directory>. Looked in " + looked + ".");
            }
        }
        String reviewDir = projectDir.relativize(buildDir.get().getAsFile().toPath().toAbsolutePath().normalize())
                .resolve("unified-review").toString().replace('\\', '/');
        String[] args = ReviewStart.args(module, rootDir, evidence, from, getArtifact().getOrNull(), getPort().get(),
                getIdleMinutes().get(), getOpen().get(), reviewDir);
        int exit;
        try {
            Method run = ReviewStart.server(projectApi(), getLogger()::warn);
            getLogger().info("Review Server from " + run.getDeclaringClass().getProtectionDomain().getCodeSource());
            exit = ReviewStart.run(run, args, System.out);
        } catch (InvocationTargetException e) {
            throw new GradleException("The Review Server stopped: " + e.getCause(), e.getCause());
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new GradleException("The Review Server could not start: " + e, e);
        }
        if (exit == 2) {
            throw new GradleException("No run to review: see above. -Dunified.from takes a GitHub Actions run's URL,"
                    + " an evidence artifact's zip, or a directory.");
        }
    }

    /** Where the project's test tasks leave their evidence. */
    private List<Path> testTaskDirs() {
        List<Path> dirs = new ArrayList<>();
        for (Test test : tasks.withType(Test.class)) {
            dirs.add(ReviewStart.evidenceDir(test.getWorkingDir().toPath().toAbsolutePath(),
                    test.getSystemProperties().get("vaadin.testing.evidence-dir")));
        }
        return dirs;
    }

    /** The project's own {@code unified-test-api} jar, from its test runtime classpath; empty without one. */
    private java.util.Optional<File> projectApi() {
        Configuration classpath = configurations.findByName("testRuntimeClasspath");
        if (classpath == null) {
            return java.util.Optional.empty();
        }
        try {
            for (ResolvedArtifactResult a : classpath.getIncoming().getArtifacts().getArtifacts()) {
                if (a.getId().getComponentIdentifier() instanceof ModuleComponentIdentifier id
                        && ReviewStart.API_GROUP.equals(id.getGroup()) && ReviewStart.API_ARTIFACT.equals(id.getModule())) {
                    getLogger().info("The project's unified-test-api: " + id.getVersion());
                    return java.util.Optional.of(a.getFile());
                }
            }
        } catch (RuntimeException e) {
            getLogger().warn("The project's test classpath could not be resolved (" + e.getMessage()
                    + "); this plugin's unified-test-api serves the run.");
        }
        return java.util.Optional.empty();
    }
}
