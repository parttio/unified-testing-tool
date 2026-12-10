package com.vaadin.testing.unified.internal.review;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * The line that reviews a CI run in a checkout (ADR 0040). On Maven, with the full coordinates and the run's own
 * version, so it works where the plugin isn't in the {@code pom.xml}:
 * {@code mvn org.vaadin.addons:unified-test-maven-plugin:<version>:review -Dunified.from=<the run's URL>}. Gradle has
 * no such form: {@code ./gradlew unifiedReview -Dunified.from=<the run's URL>}, once the plugin is in {@code plugins {}}.
 */
public final class ReviewLine {

    private ReviewLine() {
    }

    /** The GitHub Actions run's URL, from its environment; empty outside GitHub Actions. */
    public static Optional<String> runUrl(Map<String, String> env) {
        String server = env.get("GITHUB_SERVER_URL");
        String repository = env.get("GITHUB_REPOSITORY");
        String run = env.get("GITHUB_RUN_ID");
        if (blank(server) || blank(repository) || blank(run)) {
            return Optional.empty();
        }
        return Optional.of(server.replaceAll("/+$", "") + "/" + repository + "/actions/runs/" + run);
    }

    /** The line, for a run at this Unified API's version. */
    public static String line(String version, String runUrl) {
        return "mvn org.vaadin.addons:unified-test-maven-plugin:" + version + ":review -Dunified.from=" + runUrl;
    }

    /** The line for a run whose tests ran with Gradle: its plugin's task, which needs the {@code plugins {}} entry. */
    public static String gradleLine(String runUrl) {
        return "./gradlew unifiedReview -Dunified.from=" + runUrl;
    }

    /** What the Gradle line needs, said under it: the plugin in {@code plugins {}}, at the run's version. */
    public static String gradleNote(String version) {
        return "It needs the Gradle plugin in `build.gradle`: `plugins { id 'org.vaadin.addons.unified' version '"
                + version + "' }`.";
    }

    /** This Unified API's version, from its jar's Maven metadata; {@code unknown} when run from classes. */
    public static String version() {
        try (InputStream in = ReviewLine.class.getResourceAsStream("/META-INF/maven/org.vaadin.addons/unified-test-api/pom.properties")) {
            if (in != null) {
                Properties p = new Properties();
                p.load(in);
                return p.getProperty("version", "unknown");
            }
        } catch (IOException e) {
            // no metadata
        }
        return Optional.ofNullable(ReviewLine.class.getPackage().getImplementationVersion()).orElse("unknown");
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
