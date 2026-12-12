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

    @Test
    void aMavenRunWithoutVideosLogsTheLinkToTheReportThisGoalServes() throws Exception {
        Path evidence = project.resolve("target/surefire-reports/unified-evidence");
        failedTest(evidence, "mvn test -Dtest='CheckoutTest#pays' -Dvaadin.testing.replay.step=2");

        List<String> log = logOfARun(project, evidence);

        String report = ReviewMojo.lastRun(project).orElseThrow().resolve("report.html").toAbsolutePath().normalize()
                .toUri().toString();
        assertEquals(List.of("Unified Report: " + report + "   (open it in a browser)",
                "Next to do: 1. Fix a failing test — CheckoutTest › pays: Step 2 fails: click button “Pay” → " + report
                        + "#todo=1"), log);
    }

    /** A failed test's {@code user-steps.json} in the evidence directory, as the test JVM leaves it. */
    private static void failedTest(Path evidence, String replay) throws Exception {
        Path file = evidence.resolve("CheckoutTest/pays/user-steps.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, """
                {"schemaVersion": 1, "testClass": "demo.CheckoutTest", "testMethod": "pays", "displayName": "pays",
                 "tool": "browserless", "status": "failed", "startedAt": "2026-12-01T10:00:00Z", "durationMs": 1,
                 "failure": {"type": "AssertionError", "message": "m", "stepIndex": "2", "replay": "%s"},
                 "steps": [{"type": "step", "index": "1", "number": 1, "text": "open Checkout", "verb": "open",
                   "status": "passed"},
                  {"type": "step", "index": "2", "number": 2, "text": "click button “Pay”", "verb": "click",
                   "status": "failed"}]}
                """.formatted(replay));
    }

    /** What the test JVM prints at the end of a run with this evidence directory, without videos. */
    private static List<String> logOfARun(Path module, Path evidence) throws Exception {
        com.vaadin.testing.unified.internal.Settings settings = com.vaadin.testing.unified.internal.Settings.from(
                com.vaadin.testing.unified.internal.ConfigurationSource.of(java.util.Map.of(
                        com.vaadin.testing.unified.internal.Settings.EVIDENCE_DIR, evidence.toString(),
                        com.vaadin.testing.unified.internal.Settings.TOOL, "browserless")));
        return new com.vaadin.testing.unified.internal.RunSummaryWriter(settings, module,
                java.time.Instant.parse("2020-01-01T00:00:00Z"), java.util.Map.of(), ref -> Optional.empty(),
                Optional::empty, line -> { }, java.util.Map.of()).writeForTheLog(List.of(), "1");
    }
}
