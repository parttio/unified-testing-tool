package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.TestingTool;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Unified API's settings, read from the {@link ConfigurationSource} the Test Runner integration supplies.
 * A blank value counts as unset.
 */
public final class Settings {

    public static final String TOOL = "vaadin.testing.tool";
    public static final String BASE_URL = "vaadin.testing.base-url";
    public static final String TIMEOUT = "vaadin.testing.timeout";
    public static final String EVIDENCE_DIR = "vaadin.testing.evidence-dir";
    public static final String USER_STEPS_LOG = "vaadin.testing.user-steps.log";
    public static final String USER_STEPS_GITHUB_SUMMARY = "vaadin.testing.user-steps.github-summary";
    public static final String USER_STEPS_CHANGED_SINCE = "vaadin.testing.user-steps.changed-since";
    public static final String USER_STEPS_BASELINE_DIR = "vaadin.testing.user-steps.baseline-dir";
    public static final String USER_STEPS_COMPARE_DIR = "vaadin.testing.user-steps.compare-dir";
    public static final String USER_STEPS_SERVER_LOG = "vaadin.testing.user-steps.server-log";
    public static final String USER_STEPS_IGNORED_ERRORS = "vaadin.testing.user-steps.ignored-errors";
    public static final String USER_STEPS_SNAPSHOTS = "vaadin.testing.user-steps.snapshots";
    public static final String VIEWPORT = "vaadin.testing.viewport";
    public static final String LAYOUT_CHECKS = "vaadin.testing.layout-checks";
    /** The old name of {@link #FINDINGS_LAYOUT}, still read (ADR 0037). */
    public static final String LAYOUT_FINDINGS = "vaadin.testing.layout-findings";
    public static final String FINDINGS_LAYOUT = "vaadin.testing.findings.layout";
    public static final String FINDINGS_NO_CHECK = "vaadin.testing.findings.no-check";
    public static final String FINDINGS_ERRORS = "vaadin.testing.findings.errors";
    public static final String FINDINGS_UNNAMED = "vaadin.testing.findings.unnamed";
    public static final String LAYOUT_CHECKS_SCREENSHOTS = "vaadin.testing.layout-checks.screenshots";
    public static final String VIEW_DIFFS = "vaadin.testing.view-diffs";
    public static final String VIEW_DIFFS_TEMPLATES = "vaadin.testing.view-diffs.templates";
    public static final String REPLAY_STEP = "vaadin.testing.replay.step";
    public static final String REPLAY_INVOCATION = "vaadin.testing.replay.invocation";
    public static final String REPLAY_COMMIT = "vaadin.testing.replay.commit";
    public static final String REPLAY_ORIGIN = "vaadin.testing.replay.origin";
    public static final String REPLAY_HEADLESS = "vaadin.testing.replay.headless";
    public static final String REPLAY_IDLE_TIMEOUT = "vaadin.testing.replay.idle-timeout";
    public static final String REPLAY_DRIVER = "vaadin.testing.replay.driver";
    public static final String REPLAY_FAILED = "vaadin.testing.replay.failed";
    public static final String VIDEO = "vaadin.testing.video";

    /**
     * What a kind of Finding does (ADR 0037): shows in the reports, or fails the test. A Layout Finding fails the User
     * Step that measured it; the others fail a test that passed when it closes.
     */
    public enum Findings { REPORT, FAIL }

    /** Which tests print their User Steps to stdout, the CI log. */
    public enum UserStepsLog { ALL, FAILED, NONE }

    private static final Pattern VIEWPORT_VALUE = Pattern.compile("(?:([^:]+):)?(\\d+)\\s*[xX×]\\s*(\\d+)");
    private static final Pattern DURATION = Pattern.compile("(\\d+)\\s*(ms|s|m)?");

    private final ConfigurationSource source;

    private Settings(ConfigurationSource source) {
        this.source = source;
    }

    public static Settings from(ConfigurationSource source) {
        return new Settings(source);
    }

    public Optional<String> get(String key) {
        return source.get(key).filter(v -> !v.isBlank());
    }

    public TestingTool tool() {
        return get(TOOL).map(TestingTool::parse).orElse(TestingTool.BROWSERLESS);
    }

    public Duration timeout() {
        return get(TIMEOUT).map(Settings::parseDuration).orElse(Duration.ofSeconds(10));
    }

    /**
     * {@code vaadin.testing.viewport}: the Viewport of every test that declares none, {@code [name:]WIDTHxHEIGHT}
     * such as {@code phone:375x667}; 1280 × 720 when unset (ADR 0011).
     */
    public com.vaadin.testing.unified.ViewportSize viewport() {
        return get(VIEWPORT).map(String::trim).map(v -> {
            Matcher m = VIEWPORT_VALUE.matcher(v);
            int width = m.matches() ? Integer.parseInt(m.group(2)) : 0;
            int height = m.matches() ? Integer.parseInt(m.group(3)) : 0;
            if (width < 1 || height < 1) {
                throw new IllegalArgumentException(
                        VIEWPORT + ": expected [name:]WIDTHxHEIGHT, such as phone:375x667, got " + v);
            }
            return new com.vaadin.testing.unified.ViewportSize(m.group(1) == null ? "" : m.group(1).trim(), width, height);
        }).orElse(DEFAULT_VIEWPORT);
    }

    /** The Viewport when neither the test nor the run sets one: the same on every browser Testing Tool. */
    public static final com.vaadin.testing.unified.ViewportSize DEFAULT_VIEWPORT = com.vaadin.testing.unified.ViewportSize.of(1280, 720);

    /**
     * {@code vaadin.testing.layout-checks}: {@code on} measures the layout after every navigation, Viewport change and
     * {@code checkLayout()} in a browser (ADR 0011); {@code off} (the default) measures nothing.
     */
    public boolean layoutChecks() {
        return onOff(LAYOUT_CHECKS);
    }

    /**
     * {@code vaadin.testing.findings.layout}, or its old name {@code vaadin.testing.layout-findings}: {@code report}
     * (the default) or {@code fail}, which fails the User Step that measured a Layout Finding. Both set to different
     * values is an error.
     */
    public Findings layoutFindings() {
        Optional<Findings> current = findings(FINDINGS_LAYOUT);
        Optional<Findings> old = findings(LAYOUT_FINDINGS);
        if (current.isPresent() && old.isPresent() && current.get() != old.get()) {
            throw new IllegalArgumentException(FINDINGS_LAYOUT + " and its old name " + LAYOUT_FINDINGS
                    + " differ: set only " + FINDINGS_LAYOUT);
        }
        return current.or(() -> old).orElse(Findings.REPORT);
    }

    /**
     * {@code vaadin.testing.findings.no-check}: {@code report} (the default) or {@code fail}, which fails a test that
     * passed and ends without a check, unless it used the Escape Hatch (ADR 0037).
     */
    public Findings noCheckFindings() {
        return findings(FINDINGS_NO_CHECK).orElse(Findings.REPORT);
    }

    /**
     * {@code vaadin.testing.findings.errors}: {@code report} (the default) or {@code fail}, which fails a test that
     * passed and logged an error line {@code hasNoErrors()} counts (ADR 0037).
     */
    public Findings errorFindings() {
        return findings(FINDINGS_ERRORS).orElse(Findings.REPORT);
    }

    /**
     * {@code vaadin.testing.findings.unnamed}: {@code report} (the default) or {@code fail}, which fails a test that
     * passed and showed an Unnamed Control (ADR 0038).
     */
    public Findings unnamedFindings() {
        return findings(FINDINGS_UNNAMED).orElse(Findings.REPORT);
    }

    private Optional<Findings> findings(String key) {
        return get(key).map(v -> switch (v.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "report" -> Findings.REPORT;
            case "fail" -> Findings.FAIL;
            default -> throw new IllegalArgumentException(key + ": expected report or fail, got " + v);
        });
    }

    /** {@code vaadin.testing.layout-checks.screenshots}: {@code on} keeps a screenshot per measurement; {@code off}. */
    public boolean layoutChecksScreenshots() {
        return onOff(LAYOUT_CHECKS_SCREENSHOTS);
    }

    /**
     * {@code vaadin.testing.view-diffs}: {@code on} (the default) takes a view just before every action User Step
     * and when the test method returns, for each action's View Diff, on every Testing Tool; {@code off} takes no
     * view at all (ADR 0027). A Replay turns them on for its scenario.
     */
    public boolean viewDiffs() {
        return onOff(VIEW_DIFFS, true);
    }

    /**
     * {@code vaadin.testing.view-diffs.templates}: {@code acted-in} (the default) reads inside the Templates a User
     * Step acted in; {@code all} also inside every other Template on the page, at most
     * {@value com.vaadin.testing.unified.internal.steps.StepRecorder#MAX_OTHER_TEMPLATES} (#1000), at a few round
     * trips each per view in a browser.
     */
    public boolean viewDiffsAllTemplates() {
        return get(VIEW_DIFFS_TEMPLATES).map(v -> switch (v.strip().toLowerCase(java.util.Locale.ROOT)) {
            case "all" -> true;
            case "acted-in" -> false;
            default -> throw new IllegalArgumentException(VIEW_DIFFS_TEMPLATES + " must be acted-in or all, not " + v);
        }).orElse(false);
    }

    private boolean onOff(String key) {
        return onOff(key, false);
    }

    private boolean onOff(String key, boolean byDefault) {
        return get(key).map(v -> switch (v.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "on" -> true;
            case "off" -> false;
            default -> throw new IllegalArgumentException(key + ": expected on or off, got " + v);
        }).orElse(byDefault);
    }

    /**
     * {@code vaadin.testing.replay.step}: the index of the User Step or Backend Step a Replay holds before,
     * {@code 3} or {@code 2.1} (ADR 0026); empty when this run is no Replay.
     */
    public Optional<String> replayStep() {
        return get(REPLAY_STEP).map(String::trim).map(v -> {
            if (!v.matches("[1-9]\\d*(\\.[1-9]\\d*)*")) {
                throw new IllegalArgumentException(REPLAY_STEP + ": expected a step's index, such as 3 or 2.1, got " + v);
            }
            return v;
        });
    }

    /**
     * {@code vaadin.testing.replay.invocation}: the run of a parameterized or repeated test a Replay holds in, the
     * {@code [n]} of its evidence directory; empty: every test the run runs.
     */
    public Optional<Integer> replayInvocation() {
        return get(REPLAY_INVOCATION).map(String::trim).map(v -> {
            try {
                int n = Integer.parseInt(v);
                if (n > 0) {
                    return n;
                }
            } catch (NumberFormatException e) {
                // said below
            }
            throw new IllegalArgumentException(REPLAY_INVOCATION + ": expected a number from 1, got " + v);
        });
    }

    /**
     * {@code vaadin.testing.replay.commit}: the commit CI ran, which only a Replay line from CI carries; a Replay on
     * another checkout warns and carries on (#762). Empty: no check.
     */
    public Optional<String> replayCommit() {
        return get(REPLAY_COMMIT).map(String::trim);
    }

    /**
     * {@code vaadin.testing.replay.origin}: where and how the CI run being replayed ended, which only a Replay line
     * from CI carries, {@code selenium/chrome,failed:3}; the Replay's verdict compares with it.
     */
    public Optional<String> replayOrigin() {
        return get(REPLAY_ORIGIN).map(String::trim);
    }

    /** {@code vaadin.testing.replay.headless}: {@code true} for an AI Agent, no window and no console page. */
    public boolean replayHeadless() {
        return get(REPLAY_HEADLESS).map(v -> v.trim().equalsIgnoreCase("true")).orElse(false);
    }

    /**
     * {@code vaadin.testing.replay.failed}: {@code true} replays the last run's failed scenarios one after another,
     * each held before the step its Replay line names (#782); {@code false}, the default, replays none.
     */
    public boolean replayFailed() {
        return get(REPLAY_FAILED).map(v -> switch (v.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(REPLAY_FAILED + ": expected true or false, got " + v);
        }).orElse(false);
    }

    /** Whether this run is a Replay: of one scenario ({@code replay.step}), or of the last run's failed ones. */
    public boolean replaying() {
        return replayStep().isPresent() || replayFailed();
    }

    /**
     * {@code vaadin.testing.replay.driver}: who drives a person's Replay first, {@code person} (the default) or
     * {@code agent}, for an AI Agent that starts a Replay a person watches (#905). Null when not set.
     */
    public String replayDriver() {
        return get(REPLAY_DRIVER).map(String::trim).filter(v -> !v.isEmpty()).orElse(null);
    }

    /** {@code vaadin.testing.replay.idle-timeout}: how long a held Replay waits for a command; 15 minutes. */
    public Duration replayIdleTimeout() {
        return get(REPLAY_IDLE_TIMEOUT).map(v -> parseDuration(REPLAY_IDLE_TIMEOUT, v)).orElse(Duration.ofMinutes(15));
    }

    /**
     * {@code vaadin.testing.video}: whether each test records a Video Walkthrough, on a Testing Tool that can
     * (ADR 0036). {@code on} or {@code off}; off by default.
     */
    public boolean video() {
        return get(VIDEO).map(v -> switch (v.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "on", "true" -> true;
            case "off", "false", "" -> false;
            default -> throw new IllegalArgumentException(VIDEO + ": expected on or off, got " + v);
        }).orElse(false);
    }

    /** These settings with some values replaced: a Replay for a person changes the Testing Tool's window. */
    public Settings with(java.util.Map<String, String> values) {
        java.util.Map<String, String> copy = java.util.Map.copyOf(values);
        return new Settings(key -> copy.containsKey(key) ? Optional.of(copy.get(key)) : source.get(key));
    }

    /** These settings with another evidence directory: a Replay writes its own. */
    public Settings withEvidenceDir(Path directory) {
        return new Settings(key -> key.equals(EVIDENCE_DIR) ? Optional.of(directory.toString()) : source.get(key));
    }

    /** Where failure evidence goes: next to the Surefire reports, so CI uploads it with them. */
    public Path evidenceDir() {
        return Path.of(get(EVIDENCE_DIR).orElse("target/surefire-reports/unified-evidence"));
    }

    /** {@code vaadin.testing.user-steps.log}: {@code failed} (default), {@code all} or {@code none}. */
    public UserStepsLog userStepsLog() {
        return get(USER_STEPS_LOG).map(v -> {
            try {
                return UserStepsLog.valueOf(v.trim().toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(USER_STEPS_LOG + ": expected all, failed or none, got " + v);
            }
        }).orElse(UserStepsLog.FAILED);
    }

    /**
     * {@code vaadin.testing.user-steps.github-summary}: whether {@code summary.md} goes into the GitHub job summary
     * when {@code GITHUB_STEP_SUMMARY} is set. Anything but {@code false} means yes.
     */
    public boolean userStepsGithubSummary() {
        return get(USER_STEPS_GITHUB_SUMMARY).map(v -> !v.trim().equalsIgnoreCase("false")).orElse(true);
    }

    /**
     * {@code vaadin.testing.user-steps.snapshots}: whether every User Step leaves a snapshot of the page in the
     * test's evidence directory ({@code steps/}). Off unless {@code true}.
     */
    public boolean userStepsSnapshots() {
        return get(USER_STEPS_SNAPSHOTS).map(v -> v.trim().equalsIgnoreCase("true")).orElse(false);
    }

    /**
     * The base ref of "Changed in this PR": {@code vaadin.testing.user-steps.changed-since}, else
     * {@code origin/$GITHUB_BASE_REF} when GitHub Actions builds a pull request, else none.
     */
    public Optional<String> userStepsChangedSince(java.util.Map<String, String> env) {
        return get(USER_STEPS_CHANGED_SINCE).map(String::trim).or(() -> Optional
                .ofNullable(env.get("GITHUB_BASE_REF")).filter(v -> !v.isBlank()).map(v -> "origin/" + v.trim()));
    }

    /**
     * {@code vaadin.testing.user-steps.baseline-dir}: the evidence of the base branch's last run, such as its
     * downloaded CI artifact. "Changed in this PR" compares each changed scenario's User Steps with it.
     */
    public Optional<Path> userStepsBaselineDir() {
        return get(USER_STEPS_BASELINE_DIR).map(v -> Path.of(v.trim()));
    }

    /**
     * {@code vaadin.testing.user-steps.compare-dir}: the evidence of a run of the same tests on another Testing
     * Tool. The run summary says which scenarios differ between the two.
     */
    public Optional<Path> userStepsCompareDir() {
        return get(USER_STEPS_COMPARE_DIR).map(v -> Path.of(v.trim()));
    }

    /**
     * {@code vaadin.testing.user-steps.server-log}: which of the application's log lines go under the User Step
     * during which they were logged: {@code warn} (the default: warnings and errors), {@code error} or
     * {@code off}. Empty when off.
     */
    public Optional<com.vaadin.testing.unified.internal.logs.ServerLogs.Level> userStepsServerLog() {
        String value = get(USER_STEPS_SERVER_LOG).map(v -> v.trim().toLowerCase(java.util.Locale.ROOT)).orElse("warn");
        return switch (value) {
            case "warn" -> Optional.of(com.vaadin.testing.unified.internal.logs.ServerLogs.Level.WARN);
            case "error" -> Optional.of(com.vaadin.testing.unified.internal.logs.ServerLogs.Level.ERROR);
            case "off" -> Optional.empty();
            default -> throw new IllegalArgumentException(USER_STEPS_SERVER_LOG + ": expected warn, error or off, got "
                    + value);
        };
    }

    /**
     * {@code vaadin.testing.user-steps.ignored-errors}: one Java regex; {@code hasNoErrors()} doesn't count a logged
     * error line whose text, as the reports print it ({@code console ERROR: …}), it finds. The line still shows
     * under its User Step (ADR 0023). Empty when unset.
     */
    public Optional<Pattern> userStepsIgnoredErrors() {
        return get(USER_STEPS_IGNORED_ERRORS).map(value -> {
            try {
                return Pattern.compile(value.strip());
            } catch (java.util.regex.PatternSyntaxException e) {
                throw new IllegalArgumentException(USER_STEPS_IGNORED_ERRORS
                        + ": expected a Java regular expression, got " + value + " (" + e.getDescription() + ")", e);
            }
        });
    }

    static Duration parseDuration(String value) {
        return parseDuration(TIMEOUT, value);
    }

    static Duration parseDuration(String key, String value) {
        Matcher m = DURATION.matcher(value.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException(key + ": expected e.g. 10s, 500ms or 1m, got " + value);
        }
        long amount = Long.parseLong(m.group(1));
        String unit = m.group(2) == null ? "s" : m.group(2);
        return switch (unit) {
            case "ms" -> Duration.ofMillis(amount);
            case "m" -> Duration.ofMinutes(amount);
            default -> Duration.ofSeconds(amount);
        };
    }
}
