package com.vaadin.testing.unified.internal.review;

import static com.vaadin.testing.unified.internal.review.ReviewRun.PROFILE;
import static com.vaadin.testing.unified.internal.review.ReviewRun.SIGN_UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The commands the Review Server runs (ADR 0040): each built from the run's own lines, never sent by the page. */
class ReviewCommandsTest {

    @TempDir
    Path project;
    Path evidence;
    Path job;
    ReviewCommands commands;

    @BeforeEach
    void read() throws Exception {
        evidence = ReviewRun.write(project.resolve("target/surefire-reports/unified-evidence"));
        job = project.resolve("target/unified-review/session/1");
        commands = ReviewCommands.read(evidence, project, project, "1.2.3");
    }

    private String line(String action, String scenario, String step) {
        return commands.command(action, scenario, step, job).line();
    }

    @Test
    void aRecheckRunsTheScenariosReplayLineHeldNowhereIntoTheJobsEvidence() {
        ReviewCommands.Command recheck = commands.command("recheck", SIGN_UP, null, job);

        assertEquals("mvn test -Dtest='SignUpTest#registers' -Dvaadin.testing.tool=browserless"
                + " -Dvaadin.testing.evidence-dir=" + job.toAbsolutePath(), recheck.line());
        assertEquals(List.of("mvn", "test", "-Dtest=SignUpTest#registers", "-Dvaadin.testing.tool=browserless",
                "-Dvaadin.testing.evidence-dir=" + job.toAbsolutePath()), recheck.words());
        assertEquals(List.of(SIGN_UP), recheck.scenarios());
        assertTrue(recheck.test());
    }

    @Test
    void aVideoRunsTheLineTheRunOfferedForIt() {
        assertTrue(line("video", SIGN_UP, null).startsWith(
                "mvn test -Dtest='SignUpTest#registers' -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on "));
        // one is enough
        assertThrows(IllegalArgumentException.class, () -> line("video", PROFILE, null));
    }

    @Test
    void aReplayHoldsBeforeAStepTheScenarioHas() {
        assertTrue(line("replay", SIGN_UP, "2.1").contains(" -Dvaadin.testing.replay.step=2.1"));
        assertThrows(IllegalArgumentException.class, () -> line("replay", SIGN_UP, "7"));
        assertThrows(IllegalArgumentException.class, () -> line("replay", SIGN_UP, "1 -Dx=y"));
        assertThrows(IllegalArgumentException.class, () -> line("replay", SIGN_UP, null));
    }

    @Test
    void recheckEverythingRunsEveryTestOfTheModule() {
        assertEquals("mvn test -Dvaadin.testing.tool=browserless -Dvaadin.testing.evidence-dir=" + job.toAbsolutePath(),
                line("recheck-all", null, null));
    }

    @Test
    void applyRunsTheRecipeOverTheChosenFailuresOnly() throws Exception {
        ReviewCommands.Command apply = commands.command("apply", SIGN_UP, null, job);
        commands.prepare(apply, job, evidence);

        assertEquals("mvn -U " + ReviewCommands.REWRITE_PLUGIN
                + " -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:1.2.3"
                + " -Drewrite.configLocation=" + job.toAbsolutePath().resolve("rewrite.yml")
                + " -Drewrite.activeRecipes=" + ReviewCommands.CHOSEN_RECIPE, apply.line());
        assertTrue(Files.isRegularFile(job.resolve("failures").resolve(SIGN_UP).resolve("user-steps.json")));
        String recipe = Files.readString(job.resolve("rewrite.yml"));
        assertTrue(recipe.contains("- " + ReviewCommands.RECIPE + ":"), recipe);
        assertTrue(recipe.contains("evidenceDir: \"" + job.toAbsolutePath().resolve("failures") + "\""), recipe);
        // a scenario with no Did you mean has nothing to apply
        assertThrows(IllegalArgumentException.class, () -> line("apply", SIGN_UP + "," + PROFILE, null));
    }

    @Test
    void theProjectsOwnMavenWrapperRunsTheLine() throws Exception {
        Files.writeString(project.resolve("mvnw"), "#!/bin/sh\n");

        ReviewCommands withWrapper = ReviewCommands.read(evidence, project.resolve("module"), project, "1.2.3");

        assertEquals(project.resolve("mvnw").toAbsolutePath().toString(),
                withWrapper.command("recheck", SIGN_UP, null, job).words().get(0));
    }

    @Test
    void whatTheRunDoesntHaveIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> line("recheck", "NotThere/", null));
        assertThrows(IllegalArgumentException.class, () -> line("rm", SIGN_UP, null));
        assertThrows(IllegalArgumentException.class, () -> line(null, SIGN_UP, null));
        // a scenario outside the evidence directory is not read
        assertThrows(IllegalArgumentException.class, () -> line("recheck", "../outside/", null));
    }
}
