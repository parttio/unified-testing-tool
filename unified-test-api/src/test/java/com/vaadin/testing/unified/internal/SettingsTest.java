package com.vaadin.testing.unified.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ViewportSize;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SettingsTest {

    private static Settings settings(Map<String, String> values) {
        return Settings.from(ConfigurationSource.of(values));
    }

    @Test
    void aReplayStepIsAnIndexAndNoReplayWhenUnset() {
        assertEquals(Optional.empty(), settings(Map.of()).replayStep());
        assertEquals(Optional.of("3"), settings(Map.of(Settings.REPLAY_STEP, " 3 ")).replayStep());
        assertEquals(Optional.of("2.1"), settings(Map.of(Settings.REPLAY_STEP, "2.1")).replayStep());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> settings(Map.of(Settings.REPLAY_STEP, "step 3")).replayStep());
        assertEquals("vaadin.testing.replay.step: expected a step's index, such as 3 or 2.1, got step 3", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> settings(Map.of(Settings.REPLAY_STEP, "0")).replayStep());
    }

    @Test
    void theReplaySettingsHaveTheirDefaults() {
        assertEquals(Optional.empty(), settings(Map.of()).replayInvocation());
        assertEquals(Optional.of(2), settings(Map.of(Settings.REPLAY_INVOCATION, "2")).replayInvocation());
        assertThrows(IllegalArgumentException.class,
                () -> settings(Map.of(Settings.REPLAY_INVOCATION, "-1")).replayInvocation());
        assertEquals(java.time.Duration.ofMinutes(15), settings(Map.of()).replayIdleTimeout());
        assertEquals(java.time.Duration.ofMinutes(5),
                settings(Map.of(Settings.REPLAY_IDLE_TIMEOUT, "5m")).replayIdleTimeout());
        assertEquals(false, settings(Map.of()).replayHeadless());
        assertEquals(true, settings(Map.of(Settings.REPLAY_HEADLESS, "true")).replayHeadless());
    }

    @Test
    void theVideoIsOffUnlessOnAndServedFifteenMinutesByDefault() {
        assertFalse(settings(Map.of()).video());
        assertTrue(settings(Map.of(Settings.VIDEO, "on")).video());
        assertTrue(settings(Map.of(Settings.VIDEO, " ON ")).video());
        assertFalse(settings(Map.of(Settings.VIDEO, "off")).video());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> settings(Map.of(Settings.VIDEO, "always")).video());
        assertEquals("vaadin.testing.video: expected on or off, got always", e.getMessage());
        assertEquals(java.time.Duration.ofMinutes(15), settings(Map.of()).videoIdleTimeout());
        assertEquals(java.time.Duration.ofMinutes(2),
                settings(Map.of(Settings.VIDEO_IDLE_TIMEOUT, "2m")).videoIdleTimeout());
    }

    @Test
    void replayFailedIsOffUnlessTrueAndMakesTheRunAReplay() {
        assertFalse(settings(Map.of()).replayFailed());
        assertFalse(settings(Map.of()).replaying());
        assertTrue(settings(Map.of(Settings.REPLAY_FAILED, "true")).replayFailed());
        assertTrue(settings(Map.of(Settings.REPLAY_FAILED, "true")).replaying());
        assertTrue(settings(Map.of(Settings.REPLAY_STEP, "3")).replaying());
        assertThrows(IllegalArgumentException.class, () -> settings(Map.of(Settings.REPLAY_FAILED, "yes")).replayFailed());
    }

    @Test
    void withEvidenceDirChangesOnlyTheEvidenceDirectory() {
        Settings settings = settings(Map.of(Settings.TOOL, "playwright", Settings.EVIDENCE_DIR, "target/a"))
                .withEvidenceDir(java.nio.file.Path.of("target/a/replay/X.y"));
        assertEquals(java.nio.file.Path.of("target/a/replay/X.y"), settings.evidenceDir());
        assertEquals(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, settings.tool());
    }

    @Test
    void userStepsLogDefaultsToFailed() {
        assertEquals(Settings.UserStepsLog.FAILED, settings(Map.of()).userStepsLog());
        assertEquals(Settings.UserStepsLog.ALL, settings(Map.of(Settings.USER_STEPS_LOG, "all")).userStepsLog());
        assertEquals(Settings.UserStepsLog.NONE, settings(Map.of(Settings.USER_STEPS_LOG, " None ")).userStepsLog());
        assertThrows(IllegalArgumentException.class,
                () -> settings(Map.of(Settings.USER_STEPS_LOG, "some")).userStepsLog());
    }

    @Test
    void ignoredErrorsIsOneRegexAndIgnoresNothingWhenUnset() {
        assertEquals(Optional.empty(), settings(Map.of()).userStepsIgnoredErrors());
        assertEquals(Optional.empty(), settings(Map.of(Settings.USER_STEPS_IGNORED_ERRORS, "  ")).userStepsIgnoredErrors());
        java.util.regex.Pattern pattern = settings(Map.of(Settings.USER_STEPS_IGNORED_ERRORS,
                "net::ERR_NETWORK_CHANGED|^server ERROR PoolMonitor:")).userStepsIgnoredErrors().orElseThrow();
        assertEquals(true, pattern.matcher("console ERROR: Failed to load resource: net::ERR_NETWORK_CHANGED").find());
        assertEquals(true, pattern.matcher("server ERROR PoolMonitor: pool is slow").find());
        assertEquals(false, pattern.matcher("console ERROR: server ERROR PoolMonitor: echoed").find());
    }

    @Test
    void anInvalidIgnoredErrorsRegexNamesTheSetting() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> settings(Map.of(Settings.USER_STEPS_IGNORED_ERRORS, "Failed to load (")).userStepsIgnoredErrors());
        assertEquals(true, e.getMessage().startsWith(Settings.USER_STEPS_IGNORED_ERRORS
                + ": expected a Java regular expression, got Failed to load ("), e.getMessage());
    }

    @Test
    void viewportDefaultsTo1280By720AndTakesAnOptionalName() {
        assertEquals(new ViewportSize("", 1280, 720), settings(Map.of()).viewport());
        assertEquals(new ViewportSize("", 375, 667), settings(Map.of(Settings.VIEWPORT, "375x667")).viewport());
        assertEquals(new ViewportSize("phone", 375, 667),
                settings(Map.of(Settings.VIEWPORT, " phone:375x667 ")).viewport());
        assertEquals(new ViewportSize("tablet", 768, 1024),
                settings(Map.of(Settings.VIEWPORT, "tablet:768×1024")).viewport());
    }

    @Test
    void aMalformedViewportSaysWhatIsExpected() {
        for (String bad : new String[] { "375", "phone:", "0x667", "375x", "big:axb", "a:b:375x667" }) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> settings(Map.of(Settings.VIEWPORT, bad)).viewport(), bad);
            assertEquals(Settings.VIEWPORT + ": expected [name:]WIDTHxHEIGHT, such as phone:375x667, got " + bad,
                    e.getMessage());
        }
    }

    @Test
    void layoutChecksAreOffReportOnlyAndWithoutScreenshotsByDefault() {
        assertEquals(false, settings(Map.of()).layoutChecks());
        assertEquals(true, settings(Map.of(Settings.LAYOUT_CHECKS, " ON ")).layoutChecks());
        assertEquals(false, settings(Map.of(Settings.LAYOUT_CHECKS, "off")).layoutChecks());
        assertEquals(Settings.Findings.REPORT, settings(Map.of()).layoutFindings());
        assertEquals(Settings.Findings.FAIL, settings(Map.of(Settings.LAYOUT_FINDINGS, "fail")).layoutFindings());
        assertEquals(false, settings(Map.of()).layoutChecksScreenshots());
        assertEquals(true, settings(Map.of(Settings.LAYOUT_CHECKS_SCREENSHOTS, "on")).layoutChecksScreenshots());
    }

    @Test
    void everyKindOfFindingOnlyReportsByDefaultAndFailsWhenAsked() {
        assertEquals(Settings.Findings.REPORT, settings(Map.of()).noCheckFindings());
        assertEquals(Settings.Findings.REPORT, settings(Map.of()).errorFindings());
        assertEquals(Settings.Findings.FAIL, settings(Map.of(Settings.FINDINGS_NO_CHECK, " Fail ")).noCheckFindings());
        assertEquals(Settings.Findings.FAIL, settings(Map.of(Settings.FINDINGS_ERRORS, "fail")).errorFindings());
        assertEquals(Settings.Findings.REPORT, settings(Map.of()).unnamedFindings());
        assertEquals(Settings.Findings.FAIL, settings(Map.of(Settings.FINDINGS_UNNAMED, "fail")).unnamedFindings());
        assertEquals(Settings.FINDINGS_NO_CHECK + ": expected report or fail, got on", assertThrows(
                IllegalArgumentException.class, () -> settings(Map.of(Settings.FINDINGS_NO_CHECK, "on")).noCheckFindings())
                .getMessage());
    }

    @Test
    void layoutFindingsHaveANewNameAndKeepTheOld() {
        assertEquals(Settings.Findings.FAIL, settings(Map.of(Settings.FINDINGS_LAYOUT, "fail")).layoutFindings());
        assertEquals(Settings.Findings.FAIL, settings(Map.of(Settings.LAYOUT_FINDINGS, "fail")).layoutFindings());
        assertEquals(Settings.Findings.FAIL,
                settings(Map.of(Settings.FINDINGS_LAYOUT, "fail", Settings.LAYOUT_FINDINGS, "FAIL")).layoutFindings());
        assertEquals("vaadin.testing.findings.layout and its old name vaadin.testing.layout-findings differ: set only "
                + "vaadin.testing.findings.layout", assertThrows(IllegalArgumentException.class,
                        () -> settings(Map.of(Settings.FINDINGS_LAYOUT, "report", Settings.LAYOUT_FINDINGS, "fail"))
                                .layoutFindings()).getMessage());
    }

    @Test
    void viewDiffsAreOnByDefaultAndOffWhenAsked() {
        assertEquals(true, settings(Map.of()).viewDiffs());
        assertEquals(false, settings(Map.of(Settings.VIEW_DIFFS, " Off ")).viewDiffs());
        assertEquals(true, settings(Map.of(Settings.VIEW_DIFFS, "on")).viewDiffs());
        assertEquals(Settings.VIEW_DIFFS + ": expected on or off, got false", assertThrows(
                IllegalArgumentException.class, () -> settings(Map.of(Settings.VIEW_DIFFS, "false")).viewDiffs())
                .getMessage());
    }

    @Test
    void aMistypedLayoutSettingSaysWhatIsExpected() {
        assertEquals(Settings.LAYOUT_CHECKS + ": expected on or off, got yes", assertThrows(IllegalArgumentException.class,
                () -> settings(Map.of(Settings.LAYOUT_CHECKS, "yes")).layoutChecks()).getMessage());
        assertEquals(Settings.LAYOUT_FINDINGS + ": expected report or fail, got warn",
                assertThrows(IllegalArgumentException.class,
                        () -> settings(Map.of(Settings.LAYOUT_FINDINGS, "warn")).layoutFindings()).getMessage());
    }

    @Test
    void githubSummaryIsOnUnlessFalse() {
        assertEquals(true, settings(Map.of()).userStepsGithubSummary());
        assertEquals(true, settings(Map.of(Settings.USER_STEPS_GITHUB_SUMMARY, "true")).userStepsGithubSummary());
        assertEquals(false, settings(Map.of(Settings.USER_STEPS_GITHUB_SUMMARY, " FALSE ")).userStepsGithubSummary());
    }

    @Test
    void changedSinceFallsBackToThePullRequestsBase() {
        assertEquals(Optional.empty(), settings(Map.of()).userStepsChangedSince(Map.of()));
        assertEquals(Optional.empty(), settings(Map.of()).userStepsChangedSince(Map.of("GITHUB_BASE_REF", "")));
        assertEquals(Optional.of("origin/main"),
                settings(Map.of()).userStepsChangedSince(Map.of("GITHUB_BASE_REF", "main")));
        assertEquals(Optional.of("HEAD~3"), settings(Map.of(Settings.USER_STEPS_CHANGED_SINCE, " HEAD~3 "))
                .userStepsChangedSince(Map.of("GITHUB_BASE_REF", "main")));
    }
}
