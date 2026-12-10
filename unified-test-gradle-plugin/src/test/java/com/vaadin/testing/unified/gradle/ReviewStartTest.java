package com.vaadin.testing.unified.gradle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.report.Review;
import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The task {@code unifiedReview} (ADR 0040): what it hands the Review Server of the project's own Unified API. */
class ReviewStartTest {

    @TempDir
    Path project;

    @Test
    void theServerIsToldTheModuleTheRootTheRunAndTheTasksSettings() {
        Path module = project.resolve("app");
        Path evidence = module.resolve("target/surefire-reports/unified-evidence");

        assertEquals(List.of("--module", module.toString(), "--root", project.toString(), "--port", "0",
                "--idle-minutes", "30", "--review-dir", "build/unified-review", "--evidence", evidence.toString()),
                List.of(ReviewStart.args(module, project, evidence, null, null, 0, 30, true, "build/unified-review")));
        assertEquals(List.of("--module", project.toString(), "--root", project.toString(), "--port", "8123",
                "--idle-minutes", "5", "--review-dir", "build/unified-review", "--from",
                "https://github.com/acme/app/actions/runs/42", "--artifact", "unified-evidence-selenium", "--no-open"),
                List.of(ReviewStart.args(project, project, null, "https://github.com/acme/app/actions/runs/42",
                        "unified-evidence-selenium", 8123, 5, false, "build/unified-review")));
    }

    @Test
    void aRunNamedByPathIsFoundFromWhereGradleWasStartedAndAUrlIsKeptAsItIs() {
        assertEquals(project.resolve("evidence.zip").toString(), ReviewStart.from(" evidence.zip ", project));
        assertEquals("https://github.com/acme/app/actions/runs/42",
                ReviewStart.from("https://github.com/acme/app/actions/runs/42", project));
        assertEquals(null, ReviewStart.from("  ", project));
        assertEquals(null, ReviewStart.from(null, project));
    }

    @Test
    void aTestTasksEvidenceIsItsEvidenceDirSettingElseTheDefaultInItsWorkingDirectory() {
        assertEquals(project.resolve("target/surefire-reports/unified-evidence"), ReviewStart.evidenceDir(project, null));
        assertEquals(project.resolve("build/integration-test-reports/unified-evidence"),
                ReviewStart.evidenceDir(project, "build/integration-test-reports/unified-evidence"));
        assertEquals(Path.of("/elsewhere/evidence"), ReviewStart.evidenceDir(project, "/elsewhere/evidence"));
    }

    @Test
    void theLastRunIsTheNewestSummaryOfTheTestTasksAndTheDefaults() throws Exception {
        Path it = project.resolve("build/integration-test-reports/unified-evidence");
        List<Path> dirs = ReviewStart.evidenceDirs(project, List.of(project.resolve(ReviewStart.DEFAULT_EVIDENCE), it));
        assertEquals(List.of(project.resolve(ReviewStart.DEFAULT_EVIDENCE), it,
                project.resolve(ReviewStart.FAILSAFE_EVIDENCE)), dirs);
        assertEquals(Optional.empty(), ReviewStart.lastRun(dirs));

        Path test = summary(project.resolve(ReviewStart.DEFAULT_EVIDENCE), "2026-12-01T10:00:00Z");
        assertEquals(Optional.of(test), ReviewStart.lastRun(dirs));
        summary(it, "2026-12-01T11:00:00Z");
        assertEquals(Optional.of(it), ReviewStart.lastRun(dirs));
    }

    @Test
    void theProjectsOwnUnifiedApiServesTheRunInAClassLoaderOfItsOwn() throws Exception {
        List<String> warnings = new ArrayList<>();

        Method run = ReviewStart.server(Optional.of(apiJar()), warnings::add);

        assertNotSame(Review.class, run.getDeclaringClass());
        assertEquals(Review.class.getName(), run.getDeclaringClass().getName());
        assertEquals(List.of(), warnings);
    }

    @Test
    void aProjectWithoutAUnifiedApiOrWithOneFromBeforeTheReviewServerIsServedByThePlugins() throws Exception {
        List<String> warnings = new ArrayList<>();
        assertSame(Review.class, ReviewStart.server(Optional.empty(), warnings::add).getDeclaringClass());
        assertEquals(List.of(), warnings);

        Path old = project.resolve("unified-test-api-0.1.0-alpha1.jar");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(old))) {
            zip.putNextEntry(new ZipEntry("META-INF/MANIFEST.MF"));
            zip.write("Manifest-Version: 1.0\n".getBytes());
        }

        assertSame(Review.class, ReviewStart.server(Optional.of(old.toFile()), warnings::add).getDeclaringClass());
        assertEquals(List.of("The project's unified-test-api (unified-test-api-0.1.0-alpha1.jar) has no Review Server; "
                + "this plugin's serves the run."), warnings);
    }

    @Test
    void theSettingsOfTheGradleCommandLineAreGivenToTheTests() {
        java.util.Properties properties = new java.util.Properties();
        properties.setProperty("vaadin.testing.replay.step", "3");
        properties.setProperty("vaadin.testing.evidence-dir", "/tmp/job");
        properties.setProperty("junit.jupiter.execution.timeout.mode", "disabled");
        properties.setProperty("unified.from", "https://github.com/acme/app/actions/runs/42");
        properties.setProperty("user.home", "/home/me");

        assertEquals(List.of("-Djunit.jupiter.execution.timeout.mode=disabled", "-Dvaadin.testing.evidence-dir=/tmp/job",
                "-Dvaadin.testing.replay.step=3"), ForwardedSettings.arguments(properties));
    }

    private static Path summary(Path dir, String at) throws Exception {
        Files.createDirectories(dir);
        Path file = Files.writeString(dir.resolve("summary.json"), "{}");
        Files.setLastModifiedTime(file, FileTime.from(Instant.parse(at)));
        return dir;
    }

    /** The Unified API this module is built with, as a jar: the reactor gives its classes as a directory. */
    private File apiJar() throws Exception {
        Path location = Path.of(Review.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if (Files.isRegularFile(location)) {
            return location.toFile();
        }
        Path jar = project.resolve("unified-test-api.jar");
        try (OutputStream out = Files.newOutputStream(jar); ZipOutputStream zip = new ZipOutputStream(out);
                Stream<Path> files = Files.walk(location)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                zip.putNextEntry(new ZipEntry(location.relativize(file).toString().replace('\\', '/')));
                zip.write(Files.readAllBytes(file));
            }
        }
        assertTrue(Files.size(jar) > 0);
        return jar.toFile();
    }
}
