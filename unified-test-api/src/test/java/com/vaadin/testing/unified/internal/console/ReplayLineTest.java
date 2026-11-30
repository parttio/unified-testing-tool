package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.internal.steps.Revision;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Replay line a failure prints (ADR 0026, #762): one build command that holds a Replay at the failing step. */
class ReplayLineTest {

    static final ReplayLine EDIT_PERSON = new ReplayLine(ReplayLine.Runner.FAILSAFE, "demo.EditPersonIT",
            "renamesAPerson", 2, "3", "selenium", "chrome", null, "3f2a9c1", false, Map.of());

    @Test
    void failsafeRunsTheScenarioWithMvnVerifyAndHoldsAtTheStep() {
        // no Surefire test runs first: each would get the Replay settings and be held too
        assertEquals("mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dtest=None"
                + " -Dsurefire.failIfNoSpecifiedTests=false -Dvaadin.testing.replay.step=3"
                + " -Dvaadin.testing.replay.invocation=2 -Dvaadin.testing.replay.commit=3f2a9c1"
                + " -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome", EDIT_PERSON.command());
    }

    @Test
    void surefireRunsItWithMvnTestAndALocalLineHasNoCommitNorInvocation() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "2.1",
                "browserless", null, null, null, false, Map.of());

        assertEquals("mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2.1"
                + " -Dvaadin.testing.tool=browserless", line.command());
    }

    @Test
    void gradleNamesTheTestByItsFullName() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.GRADLE, "demo.ProfileTest", "saves", null, "4",
                "playwright", "firefox", null, null, false, Map.of());

        assertEquals("./gradlew test --tests 'demo.ProfileTest.saves' -Dvaadin.testing.replay.step=4"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=firefox", line.command());
    }

    @Test
    void carriesTheViewportTheRunGaveAndSwitchesJUnitTimeoutsOff() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "1",
                "playwright", "chromium", "phone:375x667", null, true, Map.of());

        assertEquals("mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=chromium"
                + " -Dvaadin.testing.viewport=phone:375x667 -Djunit.jupiter.execution.timeout.mode=disabled",
                line.command());
    }

    @Test
    void carriesTheOtherSettingsPassedWithDashDOnceAndQuotesWhatTheShellWouldSplit() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "1",
                "selenium", "chrome", null, null, false,
                Map.of("vaadin.testing.tool", "selenium", "vaadin.testing.selenium.browser", "chrome",
                        "vaadin.testing.replay.step", "7", "vaadin.testing.timeout", "20s",
                        "vaadin.testing.user-steps.ignored-errors", "Favicon (.*) missing"));

        assertEquals("mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1"
                + " -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome"
                + " -Dvaadin.testing.timeout=20s -Dvaadin.testing.user-steps.ignored-errors='Favicon (.*) missing'",
                line.command());
    }

    @Test
    void leavesOutTheSettingsThatArePathsOnTheMachineThatRan() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.FAILSAFE, "demo.ProfileIT", "saves", null, "1",
                "playwright", "chromium", null, null, false,
                Map.of("vaadin.testing.evidence-dir", "/home/runner/work/app/target/failsafe-reports/unified-evidence",
                        "vaadin.testing.user-steps.baseline-dir", "/home/runner/base",
                        "vaadin.testing.user-steps.compare-dir", "/home/runner/other",
                        "vaadin.testing.playwright.executable", "/usr/bin/chromium",
                        "vaadin.testing.layout-checks", "on"));

        assertEquals("mvn verify -Dit.test='ProfileIT#saves' -Dtest=None -Dsurefire.failIfNoSpecifiedTests=false"
                + " -Dvaadin.testing.replay.step=1"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=chromium"
                + " -Dvaadin.testing.layout-checks=on", line.command());
    }

    @Test
    void aNestedTestClassKeepsItsDollar() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest$Editing", "saves", null, "1",
                "browserless", null, null, null, false, Map.of());

        assertEquals("mvn test -Dtest='ProfileTest$Editing#saves' -Dvaadin.testing.replay.step=1"
                + " -Dvaadin.testing.tool=browserless", line.command());
    }

    // ---------------------------------------------------------------- which plugin ran the test

    @Test
    void aGradleTestWorkerIsGradle() {
        Properties system = new Properties();
        system.setProperty("org.gradle.test.worker", "1");

        assertEquals(ReplayLine.Runner.GRADLE, ReplayLine.Runner.of(system, "demo.EditPersonIT"));
    }

    @Test
    void aForkWhoseReportsGoToFailsafeReportsIsFailsafe(@TempDir Path surefireDir) throws Exception {
        Files.writeString(surefireDir.resolve("surefire-1_1tmp"), "#surefire\nreportsDirectory=/p/target/failsafe-reports\n");
        Files.writeString(surefireDir.resolve("surefire_0-1_2tmp"), "#surefire_0\nbasedir=/p\n");
        Properties system = new Properties();
        system.setProperty("sun.java.command", "/p/target/surefire/surefirebooter-1_3.jar " + surefireDir
                + " 2026-11-30T07-44-39_268-jvmRun1 surefire-1_1tmp surefire_0-1_2tmp");

        assertEquals(ReplayLine.Runner.FAILSAFE, ReplayLine.Runner.of(system, "demo.ProfileTest"));
    }

    @Test
    void aForkWhoseReportsGoToSurefireReportsIsSurefireWhateverTheTestIsCalled(@TempDir Path surefireDir)
            throws Exception {
        Files.writeString(surefireDir.resolve("surefire-1_1tmp"), "reportsDirectory=/p/target/surefire-reports\n");
        Properties system = new Properties();
        system.setProperty("sun.java.command", "/p/target/surefire/surefirebooter-1_3.jar " + surefireDir
                + " id surefire-1_1tmp surefire_0-1_2tmp");

        assertEquals(ReplayLine.Runner.SUREFIRE, ReplayLine.Runner.of(system, "demo.EditPersonIT"));
    }

    @Test
    void elsewhereFailsafesNamingConventionDecides() {
        Properties ide = new Properties();
        ide.setProperty("sun.java.command", "com.intellij.rt.junit.JUnitStarter -ideVersion5 demo.EditPersonIT");

        assertEquals(ReplayLine.Runner.FAILSAFE, ReplayLine.Runner.of(ide, "demo.EditPersonIT"));
        assertEquals(ReplayLine.Runner.FAILSAFE, ReplayLine.Runner.of(ide, "demo.ITEditPerson"));
        assertEquals(ReplayLine.Runner.FAILSAFE, ReplayLine.Runner.of(ide, "demo.EditPersonITCase"));
        assertEquals(ReplayLine.Runner.SUREFIRE, ReplayLine.Runner.of(ide, "demo.EditPersonTest"));
        assertEquals(ReplayLine.Runner.SUREFIRE, ReplayLine.Runner.of(new Properties(), "demo.Edit"));
    }

    // ---------------------------------------------------------------- the commit CI ran

    static final String CI_COMMIT = "3f2a9c1";

    @Test
    void theSameCommitWithoutChangesNeedsNoWarning() {
        assertEquals(Optional.empty(), ReplayLine.commitWarning(CI_COMMIT,
                Optional.of(new Revision("3f2a9c1aaaabbbbccccddddeeeeffff000011112", null))));
    }

    @Test
    void anotherCommitOrUncommittedChangesWarn() {
        assertEquals(Optional.of("Replay: CI ran 3f2a9c1; you are on 8b04e77 with uncommitted changes."
                + " It may stop at another step."), ReplayLine.commitWarning(CI_COMMIT,
                        Optional.of(new Revision("8b04e77aaaabbbbccccddddeeeeffff000011112", "a1b2c3d4e5f6"))));
        assertEquals(Optional.of("Replay: CI ran 3f2a9c1; you are on 8b04e77. It may stop at another step."),
                ReplayLine.commitWarning(CI_COMMIT,
                        Optional.of(new Revision("8b04e77aaaabbbbccccddddeeeeffff000011112", null))));
        assertEquals(Optional.of("Replay: CI ran 3f2a9c1; you are on 3f2a9c1 with uncommitted changes."
                + " It may stop at another step."), ReplayLine.commitWarning(CI_COMMIT,
                        Optional.of(new Revision("3f2a9c1aaaabbbbccccddddeeeeffff000011112", "a1b2c3d4e5f6"))));
    }

    @Test
    void withoutGitTheWarningSaysTheCheckoutIsNotKnown() {
        assertEquals(Optional.of("Replay: CI ran 3f2a9c1; which commit you are on is not known."
                + " It may stop at another step."), ReplayLine.commitWarning(CI_COMMIT, Optional.empty()));
    }

    // ---------------------------------------------------------------- Gradle doesn't forward -D

    @Test
    void aReplaySettingGivenToGradleButMissingHereSaysWhatToAddToBuildGradle() {
        Optional<String> error = ReplayLine.missingFromGradle(Map.of(), Stream.of(
                List.of("/usr/bin/bash", "-c", "ls"),
                List.of("/usr/lib/jvm/bin/java", "-jar", "/opt/gradle/lib/gradle-cli-main.jar", "test", "--tests",
                        "demo.ProfileTest.saves", "-Dvaadin.testing.replay.step=3", "-Dvaadin.testing.tool=selenium")));

        assertEquals(true, error.isPresent());
        assertEquals(true, error.get().startsWith("Replay: -Dvaadin.testing.replay.step=3 was given to Gradle but"
                + " doesn't reach the test JVM, since Gradle doesn't forward -D to tests. Add this to build.gradle:"),
                error.get());
        assertEquals(true, error.get().contains("key.toString().startsWith('vaadin.testing.')"), error.get());
    }

    @Test
    void forwardedOrUnaskedReplaySettingsAreFine() {
        List<String> gradle = List.of("java", "-jar", "gradle-cli-main.jar", "test", "-Dvaadin.testing.replay.step=3");

        assertEquals(Optional.empty(), ReplayLine.missingFromGradle(Map.of("vaadin.testing.replay.step", "3"),
                Stream.of(gradle)));
        assertEquals(Optional.empty(), ReplayLine.missingFromGradle(Map.of(),
                Stream.of(List.of("java", "-jar", "gradle-cli-main.jar", "test", "-Dvaadin.testing.tool=selenium"))));
        assertEquals(Optional.empty(), ReplayLine.missingFromGradle(Map.of(),
                Stream.of(List.of("mvn", "test", "-Dvaadin.testing.replay.step=3"))), "not a Gradle build");
    }
}
