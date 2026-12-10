package com.vaadin.testing.unified.maven;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The goal {@code unified:review} (ADR 0040): what it hands the Review Server of the project's own Unified API. */
class ReviewMojoTest {

    @TempDir
    Path project;

    @Test
    void theServerIsToldTheModuleTheRootAndTheGoalsSettings() {
        Path module = project.resolve("app");

        assertEquals(List.of("--module", module.toString(), "--root", project.toString(), "--port", "0",
                "--idle-minutes", "30"), List.of(ReviewMojo.args(module, project, null, null, 0, 30, true)));
        assertEquals(List.of("--module", module.toString(), "--root", project.toString(), "--port", "8123",
                "--idle-minutes", "5", "--from", "https://github.com/acme/app/actions/runs/42", "--artifact",
                "unified-evidence-selenium", "--no-open"), List.of(ReviewMojo.args(module, project,
                        "https://github.com/acme/app/actions/runs/42", "unified-evidence-selenium", 8123, 5, false)));
    }

    @Test
    void aModulesLastRunIsItsSurefireOrFailsafeEvidence() throws Exception {
        assertEquals(Optional.empty(), ReviewMojo.lastRun(project));

        Path failsafe = Files.createDirectories(project.resolve("target/failsafe-reports/unified-evidence"));
        Files.writeString(failsafe.resolve("summary.json"), "{}");

        assertEquals(Optional.of(failsafe), ReviewMojo.lastRun(project));
    }
}
