package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.steps.Revision;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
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
    void theStepALineHoldsBeforeIsReadBackFromIt() {
        assertEquals(Optional.of("3"), ReplayLine.step(EDIT_PERSON.command()));
        assertEquals(Optional.of("2.1"), ReplayLine.step(ReplayLine.atStep(EDIT_PERSON.command(), "2.1")));
        assertEquals(Optional.empty(), ReplayLine.step("mvn test -Dtest='ProfileTest#saves'"));
    }

    @Test
    void aLineFromCiSaysWhereAndHowTheRunEndedSinceTheReplayHasNoEvidenceOfIt() {
        // a person may edit the tool and browser; the Replay still knows what CI ran on (#780)
        ReplayLine line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "2",
                "selenium", "chrome", null, "3f2a9c1", false, Map.of(), "failed:2.1");
        ReplayLine browserless = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "2",
                "browserless", null, null, "3f2a9c1", false, Map.of(), "failed");

        assertEquals("mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2"
                + " -Dvaadin.testing.replay.commit=3f2a9c1 -Dvaadin.testing.replay.origin=selenium/chrome,failed:2.1"
                + " -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome", line.command());
        assertTrue(browserless.command().contains(" -Dvaadin.testing.replay.origin=browserless,failed "),
                browserless.command());
    }

    @Test
    void aLocalLineLeavesTheOriginOutSinceTheReplayReadsItsEvidence() {
        ReplayLine line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "2",
                "selenium", "chrome", null, null, false, Map.of(), "failed:2");

        assertFalse(line.command().contains("replay.origin"), line.command());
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

    // ---------------------------------------------------------------- any step of the scenario

    @Test
    void aStoredLineHoldsBeforeAnotherStepWithEverythingElseKept() {
        String line = "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1"
                + " -Dvaadin.testing.tool=browserless -Dvaadin.testing.flow.packages='demo.replay.step=1'";

        assertEquals("mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2.1"
                + " -Dvaadin.testing.tool=browserless -Dvaadin.testing.flow.packages='demo.replay.step=1'",
                ReplayLine.atStep(line, "2.1"));
    }

    // ---------------------------------------------------------------- Gradle doesn't forward -D

    @Test
    void aGradleLineSaysItNeedsTheForwardingSnippetAndAMavenLineSaysNothing() {
        String gradle = new ReplayLine(ReplayLine.Runner.GRADLE, "demo.ProfileTest", "saves", null, "4",
                "browserless", null, null, null, false, Map.of()).command();

        assertEquals(Optional.of("needs the build.gradle snippet that forwards -D to the tests:"
                + " https://parttio.github.io/unified-testing-tool/guide/ci-setup/#replaying-a-ci-failure"),
                ReplayLine.note(gradle));
        assertEquals(Optional.empty(), ReplayLine.note(EDIT_PERSON.command()));
    }

    // ---------------------------------------------------------------- running a scenario again with evidence (#1028)

    @Test
    void aVideoLineRunsTheScenarioOnPlaywrightWithoutTheReplaySettingsOrTheOtherToolsBrowser() {
        String line = new ReplayLine(ReplayLine.Runner.FAILSAFE, "demo.EditPersonIT", "renamesAPerson", 2, "3",
                "selenium", "chrome", "phone", "3f2a9c1", true, Map.of("vaadin.testing.base-url", "http://x:8080"),
                "failed:3").command();

        assertEquals("mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dtest=None"
                + " -Dsurefire.failIfNoSpecifiedTests=false -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.viewport=phone -Dvaadin.testing.base-url=http://x:8080 -Dvaadin.testing.video=on",
                ReplayLine.withEvidence(line, ReplayLine.Evidence.VIDEO));
    }

    @Test
    void aSnapshotLineKeepsTheToolAndItsBrowser() {
        assertEquals("mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dtest=None"
                + " -Dsurefire.failIfNoSpecifiedTests=false -Dvaadin.testing.tool=selenium"
                + " -Dvaadin.testing.selenium.browser=chrome -Dvaadin.testing.user-steps.snapshots=true",
                ReplayLine.withEvidence(EDIT_PERSON.command(), ReplayLine.Evidence.SNAPSHOTS));
    }

    @Test
    void theEvidencesSettingTakesThePlaceOfOneTheLineCarried() {
        String line = new ReplayLine(ReplayLine.Runner.SUREFIRE, "demo.ProfileTest", "saves", null, "2",
                "playwright", "firefox", null, null, false,
                Map.of("vaadin.testing.playwright.trace", "on-failure", "vaadin.testing.layout-checks", "on"))
                .command();

        assertEquals("mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.playwright.browser=firefox -Dvaadin.testing.layout-checks=on"
                + " -Dvaadin.testing.playwright.trace=on",
                ReplayLine.withEvidence(line, ReplayLine.Evidence.TRACE));
    }

    @Test
    void aQuotedSettingIsKeptWhole() {
        String line = new ReplayLine(ReplayLine.Runner.GRADLE, "demo.ProfileTest", "saves", null, "2", "browserless",
                null, null, null, false, Map.of("vaadin.testing.errors.ignore", "it's (fine)")).command();

        assertEquals("./gradlew test --tests 'demo.ProfileTest.saves' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.errors.ignore='it'\\''s (fine)' -Dvaadin.testing.video=on",
                ReplayLine.withEvidence(line, ReplayLine.Evidence.VIDEO));
        assertEquals(Optional.of("browserless"), ReplayLine.tool(line));
    }
    @Test
    void aPlainLineRunsTheScenarioAgainWithoutHoldingIt() {
        // the Review Server's Recheck (ADR 0040): the same test, tool and browser, held nowhere
        assertEquals("mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dtest=None"
                + " -Dsurefire.failIfNoSpecifiedTests=false -Dvaadin.testing.tool=selenium"
                + " -Dvaadin.testing.selenium.browser=chrome", ReplayLine.plain(EDIT_PERSON.command()));
        assertEquals("mvn test -Dtest='ProfileTest#saves'", ReplayLine.plain(
                "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2 -Djunit.jupiter.execution.timeout.mode=disabled"));
    }

    @Test
    void theWholeRunKeepsTheRunsSettingsButNoTestFilter() {
        assertEquals("mvn verify -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome",
                ReplayLine.wholeRun(EDIT_PERSON.command(), true));
        assertEquals("mvn test -Dvaadin.testing.tool=playwright", ReplayLine.wholeRun(
                "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright"
                        + " -Dvaadin.testing.viewport=390x844", false));
        assertEquals("./gradlew test -Dvaadin.testing.tool=playwright", ReplayLine.wholeRun(
                "./gradlew test --tests 'demo.ProfileTest.saves' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=playwright",
                true));
    }

    @Test
    void aLinesWordsAreItsArgumentsWithoutTheShellsQuotes() {
        assertEquals(java.util.List.of("mvn", "test", "-Dtest=Outer$Inner#it's", "-Dx=a b"),
                ReplayLine.words("mvn test -Dtest='Outer$Inner#it'\\''s' '-Dx=a b'"));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> ReplayLine.words("mvn test -Dtest='open"));
    }

    @Test
    void aGradleComparisonsRecheckWritesUnderBuildAndComparesViewportsWithTheJar() {
        String line = "./gradlew test --tests 'demo.PayTest.pays' -Dvaadin.testing.replay.step=2"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.viewport=phone:375x667";
        assertEquals("./gradlew test --tests 'demo.PayTest.pays' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.viewport=desktop:1280x720 -Dvaadin.testing.evidence-dir=build/unified-recheck/viewport-desktop;"
                + " ./gradlew test --tests 'demo.PayTest.pays' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.viewport=375x667 -Dvaadin.testing.evidence-dir=build/unified-recheck/viewport-375x667;"
                + " java -cp '<the unified-test-api jar>' com.vaadin.testing.unified.report.CompareRuns"
                + " --out build/unified-recheck/viewports build/unified-recheck/viewport-desktop"
                + " build/unified-recheck/viewport-375x667",
                ReplayLine.atViewports(line, List.of(new com.vaadin.testing.unified.ViewportSize("desktop", 1280, 720),
                        com.vaadin.testing.unified.ViewportSize.of(375, 667))));
        assertEquals("./gradlew test --tests 'demo.PayTest.pays' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.viewport=phone:375x667 -Dvaadin.testing.evidence-dir=build/unified-recheck/playwright;"
                + " ./gradlew test --tests 'demo.PayTest.pays' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.viewport=phone:375x667 -Dvaadin.testing.evidence-dir=build/unified-recheck/playwright-compared"
                + " -Dvaadin.testing.user-steps.compare-dir=build/unified-recheck/playwright",
                ReplayLine.onBoth(line, line));
    }
}
