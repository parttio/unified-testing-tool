package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The last run's failed scenarios (#782), read from its {@code summary.json}: what
 * {@code vaadin.testing.replay.failed} replays one after another, each held before the step its Replay line names.
 */
class FailedScenariosTest {

    @TempDir
    Path evidenceDir;

    private static final String SUMMARY = """
            {
              "schemaVersion": 1,
              "tool": "browserless",
              "status": "failed",
              "scenarios": [
                {"testClass": "demo.ProfileTest", "testMethod": "saves", "status": "passed",
                 "replay": "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1"},
                {"testClass": "demo.EditPersonTest", "testMethod": "renames", "status": "failed",
                 "failure": {"stepIndex": "3.2",
                  "replay": "mvn test -Dtest='EditPersonTest#renames' -Dvaadin.testing.replay.step=3.2 -Dvaadin.testing.tool=browserless"}},
                {"testClass": "demo.GridTest", "testMethod": "sorts", "invocation": 2, "status": "failed",
                 "failure": {"replay": "mvn test -Dtest='GridTest#sorts' -Dvaadin.testing.replay.step=4 -Dvaadin.testing.replay.invocation=2"}},
                {"testClass": "demo.Outer$Inner", "testMethod": "opens", "status": "failed",
                 "failure": {"message": "failed before its first step: nothing to hold before"}},
                {"testClass": "demo.LoginTest", "testMethod": "aborts", "status": "aborted"}
              ]
            }
            """;

    private FailedScenarios read() throws Exception {
        Files.writeString(evidenceDir.resolve("summary.json"), SUMMARY);
        return FailedScenarios.read(evidenceDir);
    }

    @Test
    void holdsEachFailedScenarioBeforeTheStepItsReplayLineNames() throws Exception {
        FailedScenarios failed = read();

        assertEquals(Optional.of("3.2"), failed.step("demo.EditPersonTest", "renames", null));
        assertEquals(Optional.of("4"), failed.step("demo.GridTest", "sorts", 2));
        assertEquals(List.of("EditPersonTest#renames before step 3.2", "GridTest#sorts[2] before step 4"),
                failed.scenarios().stream().map(FailedScenarios.Scenario::toString).toList());
    }

    @Test
    void aPassedOrAbortedScenarioOrOneWithoutAReplayLineIsNotReplayed() throws Exception {
        FailedScenarios failed = read();

        assertEquals(Optional.empty(), failed.step("demo.ProfileTest", "saves", null));
        assertEquals(Optional.empty(), failed.step("demo.LoginTest", "aborts", null));
        assertEquals(Optional.empty(), failed.step("demo.Outer$Inner", "opens", null));
        assertEquals(Optional.empty(), failed.step("demo.GridTest", "sorts", 1), "only the invocation that failed");
    }

    @Test
    void aTestClassOrMethodRunsOnlyWhenAFailedScenarioIsInIt() throws Exception {
        FailedScenarios failed = read();

        assertTrue(failed.inClass("demo.EditPersonTest"));
        assertFalse(failed.inClass("demo.ProfileTest"));
        assertTrue(failed.inMethod("demo.GridTest", "sorts"), "a parameterized test with a failed invocation");
        assertFalse(failed.inMethod("demo.EditPersonTest", "saves"));
    }

    @Test
    void anEnclosingClassRunsWhenAFailedScenarioIsInOneOfItsNestedClasses() throws Exception {
        Files.writeString(evidenceDir.resolve("summary.json"), """
                {"schemaVersion": 1, "scenarios": [
                  {"testClass": "demo.Outer$Inner", "testMethod": "opens", "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='Outer$Inner#opens' -Dvaadin.testing.replay.step=1"}}]}
                """);
        FailedScenarios failed = FailedScenarios.read(evidenceDir);

        assertTrue(failed.inClass("demo.Outer"));
        assertTrue(failed.inClass("demo.Outer$Inner"));
        assertFalse(failed.inClass("demo.OuterTest"));
    }

    @Test
    void withoutASummaryThereIsNothingToReplayAndItSaysWhy() {
        FailedScenarios failed = FailedScenarios.read(evidenceDir);

        assertTrue(failed.scenarios().isEmpty());
        assertEquals("no summary.json in " + evidenceDir.toAbsolutePath() + ": run the tests first",
                failed.nothingToReplay().orElseThrow());
    }

    @Test
    void aRunWithoutFailuresHasNothingToReplay() throws Exception {
        Files.writeString(evidenceDir.resolve("summary.json"), """
                {"schemaVersion": 1, "scenarios": [{"testClass": "demo.ProfileTest", "testMethod": "saves",
                  "status": "passed"}]}
                """);

        assertEquals("the last run has no failed scenario with a Replay line",
                FailedScenarios.read(evidenceDir).nothingToReplay().orElseThrow());
    }

    @Test
    void endAllSkipsTheRemainingScenariosOfThisRunOnly() throws Exception {
        Instant runStart = Instant.now().minusSeconds(5);
        assertFalse(FailedScenarios.endedAll(evidenceDir, runStart));

        FailedScenarios.endAll(evidenceDir);

        assertTrue(FailedScenarios.endedAll(evidenceDir, runStart), "every test JVM of this build run sees it");
        assertFalse(FailedScenarios.endedAll(evidenceDir, Instant.now().plusSeconds(5)), "the next build run doesn't");
    }
}
