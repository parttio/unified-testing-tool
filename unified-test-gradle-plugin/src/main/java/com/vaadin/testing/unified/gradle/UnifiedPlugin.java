package com.vaadin.testing.unified.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.provider.Provider;
import org.gradle.api.provider.ProviderFactory;
import org.gradle.api.tasks.testing.Test;

/**
 * The Gradle plugin {@value #ID}: the task {@value #TASK}, which starts the Review Server (ADR 0040) on a run's
 * evidence, as {@code mvn unified:review} does on Maven; and every test task given the {@code vaadin.testing.*}
 * settings of the Gradle command line, so the lines the run wrote, and the Review Server runs, work as on Maven.
 *
 * <pre>
 * plugins {
 *     id 'org.vaadin.addons.unified' version '&lt;the Unified API's version&gt;'
 * }
 * </pre>
 */
public class UnifiedPlugin implements Plugin<Project> {

    /** The plugin's id, in {@code plugins {}}. */
    public static final String ID = "org.vaadin.addons.unified";
    /** The task that starts the Review Server. */
    public static final String TASK = "unifiedReview";

    @Override
    public void apply(Project project) {
        project.getTasks().withType(Test.class).configureEach(
                test -> test.getJvmArgumentProviders().add(new ForwardedSettings()));
        ProviderFactory providers = project.getProviders();
        project.getTasks().register(TASK, ReviewTask.class, task -> {
            task.of(project);
            task.setGroup("verification");
            task.setDescription("Starts the Review Server on this project's last run, or on the run "
                    + "-Dunified.from names: a GitHub Actions run's URL, an evidence artifact's zip, or a directory.");
            task.getFrom().convention(setting(providers, "unified.from"));
            task.getArtifact().convention(setting(providers, "unified.artifact"));
            task.getPort().convention(setting(providers, "unified.port").map(Integer::valueOf).orElse(0));
            task.getIdleMinutes().convention(setting(providers, "unified.idleMinutes").map(Integer::valueOf).orElse(30));
            task.getOpen().convention(setting(providers, "unified.open").map(Boolean::valueOf).orElse(true));
            task.notCompatibleWithConfigurationCache(
                    "the Review Server reads the project's test tasks and classpath, and runs until it ends");
        });
    }

    /** A setting of the review: {@code -Dunified.<name>} on the command line, else {@code -Punified.<name>}. */
    static Provider<String> setting(ProviderFactory providers, String name) {
        return providers.systemProperty(name).orElse(providers.gradleProperty(name));
    }
}
