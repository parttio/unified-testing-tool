package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.Viewport;
import com.vaadin.testing.unified.ViewportSize;
import com.vaadin.testing.unified.internal.console.FailedScenarios;
import com.vaadin.testing.unified.internal.console.Replay;
import com.vaadin.testing.unified.internal.steps.FindingFailure;
import com.vaadin.testing.unified.internal.steps.ReplayReport;
import com.vaadin.testing.unified.internal.report.UnifiedReport;
import com.vaadin.testing.unified.internal.steps.RunSummaryJson;
import com.vaadin.testing.unified.internal.logs.ServerLogs;
import com.vaadin.testing.unified.internal.steps.Revision;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.UserStepsReport;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.Evidence;
import com.vaadin.testing.unified.spi.TestingToolAdapter;
import java.lang.annotation.Annotation;
import java.lang.annotation.Inherited;
import java.lang.reflect.AnnotatedElement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * What {@code @UnifiedUITest} does for each test, with no Test Runner types (ADR 0008): decide whether the
 * test runs on this run's Testing Tool, open it to get its {@link UnifiedPage}, and close it, reporting its
 * User Steps and writing the failure evidence when it failed. A Test Runner integration (the JUnit extension, {@code internal.junit.UnifiedExtension})
 * only translates its own test context into these calls.
 */
public final class TestLifecycle {

    /** Whether a test runs, and why. */
    public record Decision(boolean runs, String reason) {}

    /**
     * Which test this is, as its reports name it.
     *
     * @param displayName the name the Test Runner shows, or {@code methodName}
     * @param invocation the n-th run of a parameterized or repeated test, or null
     * @param parityCheck whether the test is marked {@code @ParityCheck}: its {@code user-steps.json} says so
     * @param method whether the name is a test method's, which a build command can run; false for a scenario of a Test
     *        Runner without methods, which gets no Replay line
     */
    public record TestId(String className, String methodName, String displayName, Integer invocation,
            boolean parityCheck, boolean method) {

        /** A test method. */
        public TestId(String className, String methodName, String displayName, Integer invocation,
                boolean parityCheck) {
            this(className, methodName, displayName, invocation, parityCheck, true);
        }

        /** A test without {@code @ParityCheck}. */
        public TestId(String className, String methodName, String displayName, Integer invocation) {
            this(className, methodName, displayName, invocation, false);
        }

        /**
         * Whether the test's author wrote its name ({@code @DisplayName}, the method's name), which the reports show
         * unmasked; a parameterized or repeated invocation's name is built from its arguments (ADR 0014).
         */
        public boolean authoredName() {
            return invocation == null;
        }
    }

    /**
     * The code this JVM's tests run, asked of git once in the working directory (the module, under Surefire and
     * Gradle); empty without git.
     */
    private static final class RunRevision {
        static final Optional<Revision> VALUE = ask();

        private static Optional<Revision> ask() {
            try {
                return Revision.fromGit(Path.of("").toAbsolutePath());
            } catch (RuntimeException e) {
                return Optional.empty();
            }
        }
    }

    /** The name of a test's failure evidence files in its evidence directory: {@code failure.png}, … */
    static final String FAILURE_EVIDENCE = "failure";

    private final Settings settings;
    private final Function<TestingTool, TestingToolAdapter> adapters;
    /** This JVM's system properties: the settings passed with {@code -D}, and which plugin runs the tests. */
    private final java.util.Properties system;
    /** The environment: {@code CI} or {@code GITHUB_ACTIONS} put the commit in the Replay line. */
    private final java.util.Map<String, String> env;

    TestLifecycle(Settings settings, Function<TestingTool, TestingToolAdapter> adapters) {
        this(settings, adapters, System.getProperties(), System.getenv());
    }

    /**
     * The settings a Replay for a person changes (#778): the Testing Tool's window shown, and a Browserless run moved
     * to Playwright. Every adapter is given them through its {@link AdapterContext}. Empty for any other run.
     */
    private final java.util.Map<String, String> replaySettings;
    /** What the build says about where a Replay for a person runs, when it isn't simply where the run failed. */
    private final String replayNote;

    TestLifecycle(Settings settings, Function<TestingTool, TestingToolAdapter> adapters, java.util.Properties system,
            java.util.Map<String, String> env) {
        this.adapters = adapters;
        this.system = system;
        this.env = env;
        java.util.Map<String, String> changed = new java.util.LinkedHashMap<>();
        String note = null;
        if (settings.replaying() && !settings.replayHeadless()) {
            // ADR 0026: the Testing Tool and browser that failed, in a visible window; Browserless in Playwright's
            TestingTool tool = settings.tool();
            if (tool == TestingTool.BROWSERLESS) {
                if (available(adapters, TestingTool.PLAYWRIGHT)) {
                    tool = TestingTool.PLAYWRIGHT;
                    changed.put(Settings.TOOL, "playwright");
                    note = "Replay of a Browserless failure in a visible Playwright browser ("
                            + settings.get(PLAYWRIGHT_BROWSER).orElse("chromium") + ")";
                } else {
                    note = "Replay of a Browserless failure on Browserless, with the JVM held and the console page only:"
                            + " add org.vaadin.addons:unified-test-playwright to see it in a visible browser";
                }
            }
            if (tool.hasRealBrowser()) {
                changed.put("vaadin.testing." + tool.id() + ".headless", "false");
            }
        }
        this.replaySettings = java.util.Map.copyOf(changed);
        this.replayNote = note;
        this.settings = changed.isEmpty() ? settings : settings.with(changed);
    }

    /** Playwright's browser setting, which a Browserless Replay moved to Playwright names. */
    private static final String PLAYWRIGHT_BROWSER = "vaadin.testing.playwright.browser";

    /** Whether the run has an adapter for the Testing Tool: its module is on the classpath. */
    private static boolean available(Function<TestingTool, TestingToolAdapter> adapters, TestingTool tool) {
        try {
            return adapters.apply(tool) != null;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /** The lifecycle for a run with these settings, using the adapters registered with {@link ServiceLoader}. */
    public static TestLifecycle create(Settings settings) {
        return new TestLifecycle(settings, TestLifecycle::registeredAdapter);
    }

    public Settings settings() {
        return settings;
    }

    // ---------------------------------------------------------------- Capabilities

    /**
     * Whether the test runs on this run's Testing Tool, from its Capabilities ({@link RequiresTestingTool},
     * {@link RequiresBrowser}) on {@code element} (a test method or class) or else on {@code testClass}.
     * Throws {@link IllegalStateException} when the test's Vaadin is older than the Unified API needs: this runs
     * before anything else of the test, a Spring context included, so that failure comes first.
     */
    public Decision decide(AnnotatedElement element, Class<?> testClass) {
        return decide(element, testClass, null);
    }

    /**
     * {@link #decide(AnnotatedElement, Class)} for one run of a parameterized or repeated test, the n-th: a run
     * that replays the last run's failed scenarios (#782) skips the runs that didn't fail.
     *
     * @param invocation the n-th run; null for a test that isn't one, or for the parameterized test itself
     */
    public Decision decide(AnnotatedElement element, Class<?> testClass, Integer invocation) {
        VaadinVersionCheck.check();
        if (settings.replayFailed()) {
            Optional<String> skipped = notReplayed(element, testClass, invocation);
            if (skipped.isPresent()) {
                return new Decision(false, skipped.get());
            }
        }
        TestingTool tool = settings.tool();
        Optional<RequiresTestingTool> requiredTool = find(element, testClass, RequiresTestingTool.class);
        if (requiredTool.isPresent() && Arrays.stream(requiredTool.get().value()).noneMatch(t -> t == tool)) {
            return new Decision(false, "Requires " + Arrays.toString(requiredTool.get().value())
                    + ", this run uses " + tool);
        }
        if (find(element, testClass, RequiresBrowser.class).isPresent() && !tool.hasRealBrowser()) {
            return new Decision(false, "Requires a real browser, this run uses " + tool);
        }
        if (tool == TestingTool.VAADIN_8 && !inParityCheck(element, testClass)) {
            return new Decision(false, NOT_IN_PARITY_CHECK);
        }
        return new Decision(true, "Runs on " + tool);
    }

    /** Why a {@code vaadin8} run skips a test without {@link ParityCheck} (ADR 0033). */
    static final String NOT_IN_PARITY_CHECK = "Not part of the Parity Check: the Vaadin 8 Testing Tool"
            + " (vaadin.testing.tool=vaadin8) runs only the tests marked @ParityCheck";

    /**
     * Whether a test method is in the Parity Check, as its {@code user-steps.json} records it ({@code parityCheck},
     * ADR 0035): {@link ParityCheck} on the method, its class (a superclass, an interface) or a class it is nested in.
     */
    public static boolean marksParityCheck(java.lang.reflect.Method method, Class<?> testClass) {
        return inParityCheck(method, testClass);
    }

    /**
     * Whether the test is in the Parity Check: {@link ParityCheck} on the method, its class (a superclass, an
     * interface) or a class it is nested in. A class is, also when only some of its methods are, so that those run.
     */
    private static boolean inParityCheck(AnnotatedElement element, Class<?> testClass) {
        if (find(element, testClass, ParityCheck.class).isPresent()) {
            return true;
        }
        Class<?> owner = element instanceof Class<?> c ? c
                : element instanceof java.lang.reflect.Method m ? (testClass == null ? m.getDeclaringClass() : testClass)
                : testClass;
        for (Class<?> c = owner; c != null; c = c.getEnclosingClass()) {
            if (c != owner && findAnnotation(c, ParityCheck.class, new HashSet<>()).isPresent()) {
                return true;
            }
        }
        if (element instanceof Class<?> c) {
            for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
                for (java.lang.reflect.Method m : k.getDeclaredMethods()) {
                    if (findAnnotation(m, ParityCheck.class, new HashSet<>()).isPresent()) {
                        return true;
                    }
                }
            }
            for (Class<?> nested : c.getDeclaredClasses()) {
                if (inParityCheck(nested, nested)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Why a run that replays the last run's failed scenarios skips the test, class or invocation: none of them is
     * in it, there is nothing to replay, or {@code end all} skipped the rest. Empty when it runs.
     */
    private Optional<String> notReplayed(AnnotatedElement element, Class<?> testClass, Integer invocation) {
        FailedScenarios failed = FailedScenarios.read(settings.evidenceDir());
        failed.announce(BuildOutput.stdout());
        if (failed.nothingToReplay().isPresent()) {
            return Optional.of("Nothing to replay: " + failed.nothingToReplay().get());
        }
        if (FailedScenarios.endedAll(settings.evidenceDir(), RunStart.VALUE)) {
            return Optional.of("The Replay of the last run's failed scenarios was ended with end all");
        }
        boolean replayed;
        if (element instanceof Class<?> c) {
            replayed = failed.inClass(c.getName());
        } else if (element instanceof java.lang.reflect.Method m) {
            String className = (testClass == null ? m.getDeclaringClass() : testClass).getName();
            replayed = invocation == null ? failed.inMethod(className, m.getName())
                    : failed.step(className, m.getName(), invocation).isPresent();
        } else {
            replayed = true;
        }
        return replayed ? Optional.empty() : Optional.of("Not a failed scenario of the last run");
    }

    /** When this build run started, which tells an {@code end all} of this run from one of an earlier run. */
    private static final class RunStart {
        static final java.time.Instant VALUE = RunSummaryWriter.currentRunStart();
    }

    private static <A extends Annotation> Optional<A> find(AnnotatedElement element, Class<?> testClass, Class<A> type) {
        Optional<A> onElement = element == null ? Optional.empty() : findAnnotation(element, type, new HashSet<>());
        if (onElement.isPresent() || testClass == null) {
            return onElement;
        }
        return findAnnotation(testClass, type, new HashSet<>());
    }

    /**
     * {@code type} present on {@code element}, or meta-present through its annotations; on a class, also on its
     * interfaces, and on its superclass when {@code type} is {@link Inherited}.
     */
    static <A extends Annotation> Optional<A> findAnnotation(AnnotatedElement element, Class<A> type, Set<Object> visited) {
        if (!visited.add(element)) {
            return Optional.empty();
        }
        A direct = element.getDeclaredAnnotation(type);
        if (direct != null) {
            return Optional.of(direct);
        }
        for (Annotation annotation : element.getDeclaredAnnotations()) {
            Class<? extends Annotation> annotationType = annotation.annotationType();
            if (!annotationType.getName().startsWith("java.lang.annotation.")) {
                Optional<A> meta = findAnnotation(annotationType, type, visited);
                if (meta.isPresent()) {
                    return meta;
                }
            }
        }
        if (element instanceof Class<?> c) {
            for (Class<?> i : c.getInterfaces()) {
                Optional<A> onInterface = findAnnotation(i, type, visited);
                if (onInterface.isPresent()) {
                    return onInterface;
                }
            }
            if (type.isAnnotationPresent(Inherited.class) && c.getSuperclass() != null) {
                return findAnnotation(c.getSuperclass(), type, visited);
            }
        }
        return Optional.empty();
    }

    // ---------------------------------------------------------------- open and close

    /**
     * Opens one test on this run's Testing Tool: a fresh session and its page, recording its User Steps into
     * {@code steps} (shared by every page the test is given).
     */
    public OpenTest open(AdapterContext context, StepRecorder steps) {
        return open(context, steps, null);
    }

    /**
     * {@link #open(AdapterContext, StepRecorder)} for a known test: its failures name its scenario and evidence
     * directory from the start.
     */
    public OpenTest open(AdapterContext given, StepRecorder steps, TestId test) {
        AdapterContext context = replaySettings.isEmpty() ? given : new ReplayContext(given, replaySettings, false);
        if (test != null) {
            steps.describeTest(test.displayName(), test.authoredName(), evidenceDirName(test));
        }
        steps.applicationPackages(ApplicationPackages.of(context));
        // before the session: an invalid regex fails the test without opening a browser
        settings.userStepsIgnoredErrors().ifPresent(steps::ignoreErrors);
        // an invalid value fails the test now, not after it ran (ADR 0037)
        settings.noCheckFindings();
        settings.errorFindings();
        settings.unnamedFindings();
        settings.layoutFindings();
        TestingTool tool = settings.tool();
        if (replays(test)) {
            context = new ReplayContext(context, java.util.Map.of(), true);
            steps.recordEverything();
        }
        if (settings.video()) {
            context = new VideoContext(context, viewport(context));
        }
        AdapterSession session = adapters.apply(tool).open(context);
        if (settings.video()) {
            recordsVideo(steps, session, tool);
        }
        if (context.replay()) {
            steps.replayEvidence(new StepRecorder.ReplayEvidence(List.copyOf(ApplicationPackages.of(context)),
                    leftOutOfReplay(session)));
        }
        ViewportSize viewport = viewport(context);
        String skipReason = null;
        if (tool.hasRealBrowser()) {
            steps.viewport(viewport, find(context.testMethod().orElse(null), context.testClass().orElse(null),
                    Viewport.class).isPresent());
            try {
                session.setViewport(viewport);
            } catch (UnsupportedOperationException e) {
                if (needsItsViewport(context)) {
                    skipReason = "Can't set the Viewport " + viewport + " exactly: " + e.getMessage();
                } else {
                    steps.logged(new StepRecorder.LogLine(UNIFIED, "WARN", null,
                            "Runs at the browser's own size, not at " + viewport + ": " + e.getMessage(), null));
                }
            }
        }
        steps.session(null, session);
        if (tool.hasRealBrowser()) {
            try {
                steps.browser(session.browserName());
            } catch (RuntimeException e) {
                // the reports never fail for want of the browser's name
            }
        }
        if (test != null) {
            steps.invocation(test.invocation());
        }
        Replay replay = replay(test, steps);
        if (replay != null && !settings.replayHeadless()) {
            replay.window(new SessionWindow(session, tool.hasRealBrowser()));
        }
        if (replay != null) {
            // held, the page's notifications stay open, for a person and an AI Agent alike (#890)
            replay.notifications(new Replay.Notifications() {
                @Override
                public void keepOpen() {
                    session.keepNotificationsOpen();
                }

                @Override
                public void letClose() {
                    session.letNotificationsClose();
                }
            });
        }
        if (tool.hasRealBrowser() && settings.layoutChecks()) {
            Path layoutScreenshots = null;
            if (test != null && settings.layoutChecksScreenshots()) {
                layoutScreenshots = testEvidenceDir(test).resolve(LAYOUT_DIR);
                deleteSnapshots(layoutScreenshots);
            }
            steps.layoutChecks(settings.layoutFindings() == Settings.Findings.FAIL, layoutScreenshots);
        }
        // a Replay keeps every kind of evidence of its scenario, whatever the settings (ADR 0026)
        if (test != null && (settings.userStepsSnapshots() || replay != null)) {
            Path snapshots = testEvidenceDir(test).resolve(StepRecorder.SNAPSHOT_DIR);
            deleteSnapshots(snapshots);
            steps.snapshotsInto(snapshots);
        }
        StepRecorder.ReplayEvidence replayEvidence = steps.replayEvidence();
        ServerLogs.Listening logs = replayEvidence != null
                ? ServerLogs.start(steps, settings.userStepsServerLog().orElse(ServerLogs.Level.WARN),
                        replayEvidence.debugPackages())
                : settings.userStepsServerLog().map(level -> ServerLogs.start(steps, level)).orElse(null);
        if (tool.hasRealBrowser()) {
            // what hasNoRequestsOutside(..) lets the pages request (#1131)
            steps.baseUrl(context.baseUrl());
        }
        TestRun run = new TestRun(tool, session, settings.timeout(), steps, null, false, viewport);
        UnifiedPage page = new UnifiedPageImpl(run);
        // on by default; a Replay keeps them for its scenario whatever the setting says (ADR 0027)
        if (settings.viewDiffs() || replay != null) {
            steps.viewDiffs(com.vaadin.testing.unified.internal.steps.ViewDiff.viewer(run));
            steps.allTemplates(settings.viewDiffsAllTemplates());
        }
        if (replay != null) {
            steps.viewsInto(testEvidenceDir(test).resolve(StepRecorder.SNAPSHOT_DIR),
                    () -> FindableView.textAndRowsOfPage(run));
        }
        if (replay != null) {
            replay.page(page);
            // taken over (#937), the recorder keeps the evidence of what the person does by hand, in moments
            replay.exploration(new Replay.Exploration() {
                @Override
                public void started(String index) {
                    steps.takenOver(index);
                }

                @Override
                public boolean moment(int handActions, boolean withPage) {
                    return steps.explored(handActions, withPage);
                }
            });
            replay.viewChanges(steps::viewChangesSoFar);
            replay.viewsAfter(steps::viewAfter, steps::hasViewAfter);
            replay.ranOn(tool.displayName(),
                    tool.hasRealBrowser() ? steps.browser() : null);
        }
        return new OpenTest(context, session, steps, page, logs, skipReason, replay);
    }

    /**
     * The Viewport the test runs at: its method's {@link Viewport}, else its class's, else the run's
     * {@code vaadin.testing.viewport}, else 1280 × 720 (ADR 0011).
     */
    /** The folder of a test's evidence directory that holds the layout checks' screenshots. */
    static final String LAYOUT_DIR = "layout";

    /** Where the Unified API's own warnings come from, in the reports' log lines. */
    static final String UNIFIED = "unified";

    /**
     * Whether the test must run at its Viewport or not at all: one it declares, or the run's, which a Viewport
     * Comparison compares. Only the implicit 1280 × 720 may be missed, with a warning.
     */
    private boolean needsItsViewport(AdapterContext context) {
        return find(context.testMethod().orElse(null), context.testClass().orElse(null), Viewport.class).isPresent()
                || settings.get(Settings.VIEWPORT).isPresent();
    }

    /** Whether the session records the Video Walkthrough asked for, and why not when it doesn't (ADR 0036). */
    private static void recordsVideo(StepRecorder steps, AdapterSession session, TestingTool tool) {
        java.util.OptionalLong start;
        try {
            start = session.videoStartNanos();
        } catch (RuntimeException e) {
            start = java.util.OptionalLong.empty();
        }
        if (start.isPresent()) {
            steps.video(start.getAsLong());
        } else {
            steps.videoMissing(videoMissing(tool));
        }
    }

    /** Why a Testing Tool records no Video Walkthrough, with what to run instead. */
    static String videoMissing(TestingTool tool) {
        String why = switch (tool) {
            case BROWSERLESS -> "Browserless has no browser to record";
            case PLAYWRIGHT -> "Playwright couldn't record this test";
            default -> tool.id() + " can't record one";
        };
        return "Video Walkthrough needs Playwright: " + why + "; run with -D" + Settings.TOOL + "=playwright";
    }

    ViewportSize viewport(AdapterContext context) {
        return find(context.testMethod().orElse(null), context.testClass().orElse(null), Viewport.class)
                .map(v -> new ViewportSize(v.name(), v.width(), v.height()))
                .orElseGet(settings::viewport);
    }

    /** One open test. Close it exactly once, when the test ends. */
    public final class OpenTest {
        private final AdapterContext context;
        private final AdapterSession session;
        private final StepRecorder steps;
        private final UnifiedPage page;
        private final ServerLogs.Listening logs;
        private final String skipReason;
        private final Replay replay;

        private OpenTest(AdapterContext context, AdapterSession session, StepRecorder steps, UnifiedPage page,
                ServerLogs.Listening logs, String skipReason, Replay replay) {
            this.context = context;
            this.session = session;
            this.steps = steps;
            this.page = page;
            this.logs = logs;
            this.skipReason = skipReason;
            this.replay = replay;
        }

        /**
         * Why the test must not run although its page opened, such as a Viewport the Testing Tool can't set: the Test
         * Runner integration skips it with this reason before the test's body, and still closes it.
         */
        public java.util.Optional<String> skipReason() {
            return java.util.Optional.ofNullable(skipReason);
        }

        public UnifiedPage page() {
            return page;
        }

        private boolean returned;

        /**
         * The test method returned, before any teardown: the last action's View Diff ends here (ADR 0027). A Test
         * Runner integration calls it when the method returns without throwing; {@link #close} calls it for a test
         * that passed when the integration hasn't.
         */
        public void testReturned() {
            if (!returned) {
                returned = true;
                steps.testReturned();
            }
        }

        /**
         * Ends the test: reports its User Steps, writes the failure evidence when {@code failure} is not null,
         * and closes its session. A failed test gets its User Steps and the evidence file names on the failure
         * itself (suppressed exceptions), so they show in the test report. Problems while writing never hide
         * the test's own failure, nor fail a passing test.
         *
         * A test that passed fails here, after its reports are written as a failure's, when a Finding whose setting
         * is {@code fail} says so (ADR 0037): it throws a {@link FindingFailure}, once its session is closed.
         *
         * @param failure what the test threw, or null when it passed
         * @return the evidence files written, empty when the test passed or nothing was written
         * @throws FindingFailure when the test passed and a Finding fails it
         */
        public List<Path> close(Throwable failure, TestId test) {
            FindingFailure finding = null;
            try {
                // no view after a failure
                if (failure == null) {
                    testReturned();
                    finding = findingFailure(test);
                    failure = finding;
                }
                if (replay != null) {
                    steps.holds(null);
                    replay.testEnded(status(failure));
                    if (settings.replayFailed() && replay.endedAll()) {
                        FailedScenarios.endAll(settings.evidenceDir());
                    }
                }
                // the last console errors, then no more log lines: the reports are written from here on
                steps.errors();
                if (logs != null) {
                    logs.close();
                }
                // the failure evidence first: user-steps.json and the failure name it, and where the screenshot
                // shows the Step Target
                Path directory = testEvidenceDir(test);
                deleteFailureEvidence(directory);
                List<Path> evidence = failure == null ? List.of() : writeEvidence(failure, directory);
                String replayLine = replayLine(failure, test);
                scenarioReplayLine(failure, test);
                reportUserSteps(steps, failure, test);
                if (replayLine != null && !(failure instanceof UnifiedAssertionError)) {
                    failure.addSuppressed(new FailureEvidence("Replay: " + replayLine
                            + com.vaadin.testing.unified.internal.console.ReplayLine.note(replayLine)
                                    .map(note -> "\n  " + note).orElse("")));
                }
                keepRecording(failure, test);
                if (settings.replaying()) {
                    writeReplayReport(test, replay);
                }
                if (finding != null) {
                    throw finding;
                }
                return evidence;
            } finally {
                closeSession();
            }
        }

        /** Closes a page that no test ended with, such as a skipped test's, with no reports. */
        public void discard() {
            if (logs != null) {
                logs.close();
            }
            closeSession();
        }

        private void closeSession() {
            if (replay != null) {
                replay.close();
            }
            if (replay != null && replay.browserClosed()) {
                try {
                    session.close();
                } catch (RuntimeException e) {
                    // the person closed the browser: what is left of it can't always be closed
                }
            } else {
                session.close();
            }
        }

        /**
         * What fails a test that passed, by the Findings whose setting is {@code fail} (ADR 0037); null when none does.
         * Never fails the test for want of it.
         */
        private FindingFailure findingFailure(TestId test) {
            boolean noCheck = settings.noCheckFindings() == Settings.Findings.FAIL;
            boolean errors = settings.errorFindings() == Settings.Findings.FAIL;
            boolean unnamed = settings.unnamedFindings() == Settings.Findings.FAIL;
            if (!noCheck && !errors && !unnamed) {
                return null;
            }
            try {
                return FindingFailure.of(noCheck, errors, unnamed, steps, test == null ? null : test.className(),
                        test == null ? null : test.methodName(), test == null ? null : test.displayName(),
                        settings.tool().id()).orElse(null);
            } catch (RuntimeException e) {
                System.err.println("The Findings of " + test + " could not be read: " + e);
                return null;
            }
        }

        /**
         * The Replay line of a failed test (ADR 0026), given to the failure and to {@code user-steps.json}: holds
         * before the step {@link StepRecorder#replayIndex} names. Null when the test passed, was aborted, was ended by
         * a Replay, or recorded no step to hold before. Never fails the test for want of it.
         */
        private String replayLine(Throwable failure, TestId test) {
            if (failure == null || !status(failure).equals("failed") || test == null || !test.method()
                    || failure instanceof StepRecorder.ReplayEnded || failure instanceof FindingFailure) {
                return null;
            }
            try {
                String index = steps.replayIndex(failure);
                if (index == null) {
                    return null;
                }
                String line = replayLine(test, index, result(failure));
                steps.replayLine(line);
                if (failure instanceof UnifiedAssertionError unified) {
                    unified.parts().replay(line);
                }
                return line;
            } catch (RuntimeException e) {
                System.err.println("The Replay line of " + test + " could not be written: " + e);
                return null;
            }
        }

        /** How the test failed, as the Replay line from CI says it: {@code failed:<index>}, or {@code failed}. */
        private String result(Throwable failure) {
            StepRecorder.Step failed = steps.stepThatThrew(failure);
            return failed == null ? "failed" : "failed:" + failed.index();
        }

        /**
         * The scenario's Replay line for {@code user-steps.json}, held before its first User Step or Backend Step,
         * whether it passed or failed: {@code report.html} re-aims it at each step for that step's copy button (#781).
         * None when the test was aborted, was ended by a Replay, or recorded no step to hold before.
         */
        private void scenarioReplayLine(Throwable failure, TestId test) {
            if (test == null || !test.method() || failure instanceof StepRecorder.ReplayEnded
                    || failure != null && !status(failure).equals("failed")) {
                return;
            }
            try {
                String index = steps.firstHoldable();
                if (index != null) {
                    steps.scenarioReplayLine(replayLine(test, index, failure == null ? "passed" : result(failure)));
                }
            } catch (RuntimeException e) {
                System.err.println("The Replay line of " + test + " could not be written: " + e);
            }
        }

        /**
         * The test's Replay line, held before the step at {@code index}; {@code result} is how the test ended, which
         * a line from CI carries as {@code replay.origin}.
         */
        private String replayLine(TestId test, String index, String result) {
            TestingTool tool = settings.tool();
            String toolName = tool.id();
            ViewportSize viewport = steps.viewport();
            boolean ci = env.containsKey("CI") || env.containsKey("GITHUB_ACTIONS");
            return new com.vaadin.testing.unified.internal.console.ReplayLine(
                    com.vaadin.testing.unified.internal.console.ReplayLine.Runner.of(system, test.className()),
                    test.className(), test.methodName(), test.invocation(), index, toolName,
                    tool.hasRealBrowser() ? steps.browser() : null,
                    viewport == null || steps.viewportFixed() ? null : viewportSetting(viewport),
                    ci ? RunRevision.VALUE.map(Revision::shortCommit).orElse(null) : null,
                    junitTimeout(context), RunSummaryWriter.commandLineSettings(system), result).command();
        }

        /** What the session recorded for the test, such as Playwright's trace, into its evidence directory. */
        private void keepRecording(Throwable failure, TestId test) {
            boolean failed = failure != null
                    && !failure.getClass().getName().equals("org.opentest4j.TestAbortedException");
            try {
                List<Path> files = session.testEnded(testEvidenceDir(test), failed);
                if (failed && !files.isEmpty()) {
                    failure.addSuppressed(new FailureEvidence("Recording: " + describe(files)));
                }
            } catch (Exception | LinkageError e) {
                System.err.println("The recording of " + test + " could not be kept: " + e);
            }
        }

        /** The Testing Tool's failure evidence, or why it could not be written. */
        private record ToolEvidence(List<Path> files, String problem) {
        }

        private ToolEvidence toolEvidence(Throwable failure, Path directory) {
            try {
                Evidence evidence = session.writeFailureEvidence(directory, FAILURE_EVIDENCE,
                        steps.targetOf(failure));
                steps.failureHighlight(evidence.highlight());
                steps.maskTextFiles(evidence.files());
                return new ToolEvidence(evidence.files(), null);
            } catch (Exception | LinkageError e) {
                return new ToolEvidence(List.of(), "Failure evidence could not be written: " + e);
            }
        }

        /**
         * The Testing Tool's evidence, then the Findable View, into the test's evidence directory, each written even
         * when the other can't be; their names go to the failure and to {@code user-steps.json}.
         */
        private List<Path> writeEvidence(Throwable failure, Path directory) {
            ToolEvidence tool = toolEvidence(failure, directory);
            List<Path> files = new ArrayList<>(tool.files());
            if (tool.problem() != null) {
                failure.addSuppressed(new FailureEvidence(tool.problem()));
            }
            findableView(directory, failure).ifPresent(files::add);
            if (!files.isEmpty()) {
                failure.addSuppressed(new FailureEvidence("Failure evidence: " + describe(files)));
            }
            List<String> names = files.stream().map(f -> nameIn(directory, f)).toList();
            steps.failureEvidence(names);
            if (failure instanceof UnifiedAssertionError unified) {
                unified.parts().evidenceFiles(names);
            }
            return List.copyOf(files);
        }

        /** The file's path relative to the test's evidence directory, or its name when it lies elsewhere. */
        private static String nameIn(Path directory, Path file) {
            Path dir = directory.toAbsolutePath().normalize();
            Path path = file.toAbsolutePath().normalize();
            return (path.startsWith(dir) ? dir.relativize(path) : path.getFileName()).toString().replace('\\', '/');
        }

        /**
         * The Findable View of the test's first window, {@code failure.view.txt}; none if it can't be read. A Unified
         * failure's {@code Changed by} compares the batched view read with it, with no read of its own (#832).
         */
        private Optional<Path> findableView(Path directory, Throwable failure) {
            try {
                TestRun run = ((UnifiedPageImpl) page).run();
                // the items of the grid or message list a failed row or message step was about, after it (#590)
                String items = ItemsView.ofFailedStep(run, steps, failure);
                return Optional.of(FindableView.write(run, directory, FAILURE_EVIDENCE, items,
                        failure instanceof UnifiedAssertionError unified && steps.viewDiffs()
                                ? view -> steps.changedBy(unified, view) : null));
            } catch (Exception | LinkageError e) {
                return Optional.empty();
            }
        }
    }

    // ---------------------------------------------------------------- User Steps

    /**
     * Writes {@code user-steps.txt} and {@code user-steps.json} into the test's evidence directory, prints the
     * text to stdout (the CI log) as {@code vaadin.testing.user-steps.log} says, and adds it to a failure.
     * Problems while writing never hide the test's own failure, nor fail a passing test.
     */
    private void reportUserSteps(StepRecorder steps, Throwable failure, TestId test) {
        steps.finish();
        steps.invocation(test.invocation());
        steps.parityCheck(test.parityCheck());
        RunRevision.VALUE.ifPresent(steps::revision);
        String status = status(failure);
        UserStepsReport report = new UserStepsReport(test.className(), test.methodName(), test.displayName(),
                settings.tool().id(), status, failure, steps);
        // the test may have been opened before it was named; the reports' scenario and a failure need its name
        steps.describeTest(test.displayName(), test.authoredName(), evidenceDirName(test));
        if (failure instanceof UnifiedAssertionError unified) {
            // a failure outside any User Step gets the rest here, before it is shown
            steps.completeFailure(unified, report.codePath());
        }
        String text = report.text();
        Path directory = testEvidenceDir(test);
        String written;
        try {
            report.write(directory);
            written = directory.toAbsolutePath().toString();
        } catch (Exception | LinkageError e) {
            written = "not written: " + e;
            System.err.println("User Steps could not be written to " + directory + ": " + e);
        }
        Settings.UserStepsLog log = settings.userStepsLog();
        if (log == Settings.UserStepsLog.ALL || (log == Settings.UserStepsLog.FAILED && status.equals("failed"))) {
            // a passed test's View Changes stay in its files: the CI log is read for the failures (#801)
            BuildOutput.stdout().print(status.equals("failed") ? text : report.text(false));
            BuildOutput.stdout().flush();
        }
        if (failure != null && status.equals("failed")) {
            failure.addSuppressed(new FailureEvidence("User Steps (" + written + "):\n" + text));
        }
    }

    /**
     * {@code <evidence-dir>/<test class>/<test method>/}: the class without its package (nested classes keep
     * their {@code $}), and {@code [n]} after the method for the n-th invocation of a parameterized or repeated
     * test.
     */
    Path testEvidenceDir(TestId test) {
        String className = test.className();
        String classDir = className.substring(className.lastIndexOf('.') + 1);
        String methodDir = test.methodName() + (test.invocation() == null ? "" : "[" + test.invocation() + "]");
        Path root = settings.replaying() ? replayDir(test) : settings.evidenceDir();
        return root.resolve(classDir).resolve(methodDir);
    }

    // ---------------------------------------------------------------- Replay

    /** A Viewport as {@code vaadin.testing.viewport} takes it: {@code phone:375x667}, {@code 1280x720}. */
    static String viewportSetting(ViewportSize viewport) {
        return (viewport.name() == null || viewport.name().isBlank() ? "" : viewport.name() + ":")
                + viewport.width() + "x" + viewport.height();
    }

    /** JUnit's settings that give a test method a timeout when it has no {@code @Timeout}. */
    private static final List<String> JUNIT_DEFAULT_TIMEOUTS = List.of("junit.jupiter.execution.timeout.default",
            "junit.jupiter.execution.timeout.testable.method.default",
            "junit.jupiter.execution.timeout.test.method.default",
            "junit.jupiter.execution.timeout.testtemplate.method.default");

    /** JUnit's {@code @Timeout}, by name: the core has no JUnit types (ADR 0008). */
    private static final String JUNIT_TIMEOUT = "org.junit.jupiter.api.Timeout";

    /**
     * Whether a JUnit timeout applies to the test, which would fire while a Replay holds it (#771): {@code @Timeout}
     * on its method, its class, a superclass or an enclosing class, or one of JUnit's default timeouts.
     */
    private boolean junitTimeout(AdapterContext context) {
        if (JUNIT_DEFAULT_TIMEOUTS.stream().anyMatch(key -> settings.get(key).isPresent())) {
            return true;
        }
        if (context.testMethod().map(m -> hasJUnitTimeout(m)).orElse(false)) {
            return true;
        }
        for (Class<?> c = context.testClass().orElse(null); c != null; c = c.getEnclosingClass()) {
            for (Class<?> type = c; type != null; type = type.getSuperclass()) {
                if (hasJUnitTimeout(type)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasJUnitTimeout(AnnotatedElement element) {
        return Arrays.stream(element.getDeclaredAnnotations())
                .anyMatch(a -> a.annotationType().getName().equals(JUNIT_TIMEOUT));
    }

    /** The directory of the Replay a run makes of the test: {@code <evidence-dir>/replay/<Class>.<method>[n]/}. */
    Path replayDir(TestId test) {
        String className = test.className();
        String classDir = className.substring(className.lastIndexOf('.') + 1);
        String methodDir = test.methodName() + (test.invocation() == null ? "" : "[" + test.invocation() + "]");
        return settings.evidenceDir().resolve(REPLAY_DIR).resolve(classDir + "." + methodDir);
    }

    /** Where every Replay's evidence goes, inside the evidence directory, apart from the runs it replays. */
    public static final String REPLAY_DIR = "replay";

    /** What the Testing Tool can't record for a Replay; a Testing Tool that can't tell has left nothing out. */
    private static java.util.Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOutOfReplay(
            AdapterSession session) {
        try {
            java.util.Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOut = session.leftOutOfReplay();
            return leftOut == null ? java.util.Map.of() : new java.util.TreeMap<>(leftOut);
        } catch (RuntimeException | LinkageError e) {
            return java.util.Map.of();
        }
    }

    /** Whether this run is a Replay that holds in the test. */
    private boolean replays(TestId test) {
        return replayStep(test).isPresent();
    }

    /**
     * The step the Replay holds the test before: {@code replay.step} in the invocation asked for, or any test
     * without one; in a run that replays the last run's failed scenarios, the step each one's Replay line names
     * ({@code replay.step} overrides it). Empty when it holds no step of the test.
     */
    private Optional<String> replayStep(TestId test) {
        if (test == null) {
            return Optional.empty();
        }
        if (settings.replayFailed()) {
            Optional<String> failed = FailedScenarios.read(settings.evidenceDir())
                    .step(test.className(), test.methodName(), test.invocation());
            return failed.isPresent() ? settings.replayStep().or(() -> failed) : Optional.empty();
        }
        Optional<Integer> invocation = settings.replayInvocation();
        return settings.replayStep().filter(s -> invocation.isEmpty() || invocation.get().equals(test.invocation()));
    }


    /**
     * A Replay of the test, when this run is one (ADR 0026): its directory replaces an earlier Replay's, and it
     * holds when the test is the invocation asked for, or any test without one. Null when this run is no Replay.
     */
    private Replay replay(TestId test, StepRecorder steps) {
        if (!settings.replaying() || test == null) {
            return null;
        }
        Path directory = replayDir(test);
        deleteRecursively(directory);
        Optional<String> step = replayStep(test);
        if (step.isEmpty()) {
            return null;
        }
        String className = test.className();
        String scenario = className.substring(className.lastIndexOf('.') + 1) + "#" + test.methodName()
                + (test.invocation() == null ? "" : "[" + test.invocation() + "]");
        if (settings.replayFailed()) {
            BuildOutput.stdout().println("Replay of the failed scenario " + scenario + ", held before step " + step.get());
        }
        settings.replayCommit()
                .flatMap(commit -> com.vaadin.testing.unified.internal.console.ReplayLine.commitWarning(commit,
                        RunRevision.VALUE))
                .ifPresent(BuildOutput.stdout()::println);
        if (replayNote != null) {
            BuildOutput.stdout().println(replayNote);
        }
        Replay replay = new Replay(step.get(), scenario, directory, settings.replayIdleTimeout(), BuildOutput.stdout());
        replay.driver(settings.replayDriver());
        if (settings.replayFailed()) {
            replay.oneOfSeveral();
        }
        String original = originalUserSteps(test);
        String[] other = original == null || passed(original) ? null : laterSteps(test);
        if (other == null) {
            replay.originalRun(original);
        } else {
            replay.originalRun(original, other[0], other[1]);
        }
        steps.holds(replay);
        return replay;
    }

    /**
     * The Replay's own {@code report.html}, {@code summary.json} and {@code summary.md}, in its directory: the run's
     * are left as they are. Never into the GitHub job summary.
     */
    private void writeReplayReport(TestId test, Replay held) {
        Path directory = replayDir(test);
        java.util.Map<String, String> env = new java.util.HashMap<>(System.getenv());
        env.remove(RunSummaryWriter.GITHUB_STEP_SUMMARY);
        ReplayReport.Origin origin = replayOrigin(test);
        String window = settings.replayHeadless() ? "headless" : settings.tool().hasRealBrowser() ? "visible" : "console page only";
        try {
            java.util.Optional<ReplayReport> replay = RunSummaryWriter.of(settings.withEvidenceDir(directory),
                    Path.of("").toAbsolutePath(), java.time.Instant.EPOCH, env).writeReplay(
                            scenario -> ReplayReport.of(scenario, origin, replayStep(test).orElse(null), window,
                                    held == null ? null : held.heldBefore()));
            replay.ifPresent(r -> {
                // at the build's end: what the Replay says about itself, and where its report is
                r.header().forEach(BuildOutput.stdout()::println);
                BuildOutput.stdout().println("  Report: " + directory.resolve(UnifiedReport.FILE).toAbsolutePath());
                BuildOutput.stdout().flush();
            });
        } catch (Exception | LinkageError e) {
            System.err.println("The Replay's report could not be written to " + directory + ": " + e);
        }
    }

    /**
     * The run a Replay replays: from CI, as its Replay line tells it ({@code replay.commit}, {@code replay.origin}),
     * since none of its files is on this machine; else from the scenario's {@code user-steps.json} in the evidence
     * directory, linked from the Replay's directory two levels down.
     */
    private ReplayReport.Origin replayOrigin(TestId test) {
        Optional<String> commit = settings.replayCommit();
        if (commit.isPresent()) {
            return ReplayReport.Origin.ofCi(commit.get(), settings.replayOrigin().orElse(null),
                    replayStep(test).orElse(null));
        }
        Path root = settings.evidenceDir();
        Path scenarioDir = root.resolve(relativeEvidenceDir(test));
        Path userSteps = scenarioDir.resolve(UserStepsReport.JSON_FILE);
        if (!Files.isRegularFile(userSteps)) {
            return ReplayReport.Origin.unknown();
        }
        String up = "../../";
        try {
            return ReplayReport.Origin.ofEvidence(Files.readString(userSteps),
                    Files.isRegularFile(root.resolve(RunSummaryJson.FILE)) ? up + RunSummaryJson.FILE : null,
                    Files.isRegularFile(root.resolve(UnifiedReport.FILE)) ? up + UnifiedReport.FILE
                            : up + relativeEvidenceDir(test).toString().replace('\\', '/') + "/");
        } catch (java.io.IOException | RuntimeException e) {
            System.err.println("The run being replayed could not be read from " + userSteps + ": " + e);
            return ReplayReport.Origin.unknown();
        }
    }

    /**
     * The scenario's {@code user-steps.json} from the run a Replay replays, which tells the console the steps still
     * to come (#897); null when it isn't on this machine, or the Replay replays a run in CI.
     */
    private String originalUserSteps(TestId test) {
        if (settings.replayCommit().isPresent()) {
            return null;
        }
        Path userSteps = settings.evidenceDir().resolve(relativeEvidenceDir(test)).resolve(UserStepsReport.JSON_FILE);
        try {
            return Files.isRegularFile(userSteps) ? Files.readString(userSteps) : null;
        } catch (java.io.IOException e) {
            System.err.println("The steps of the run being replayed could not be read from " + userSteps + ": " + e);
            return null;
        }
    }

    /**
     * Another run of the scenario that passed, for the steps after the original run's failure (#922): in
     * {@code vaadin.testing.user-steps.compare-dir}, a run on another Testing Tool, else in
     * {@code vaadin.testing.user-steps.baseline-dir}, the Base Run. Its {@code user-steps.json} and the run in words;
     * null when neither has one.
     */
    private String[] laterSteps(TestId test) {
        Path relative = relativeEvidenceDir(test);
        Optional<Path> compare = settings.userStepsCompareDir();
        Optional<Path> base = settings.userStepsBaselineDir();
        for (Path dir : java.util.stream.Stream.of(compare, base).flatMap(Optional::stream).toList()) {
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (java.util.stream.Stream<Path> walk = Files.walk(dir)) {
                for (Path file : walk.filter(p -> p.getFileName().toString().equals(UserStepsReport.JSON_FILE)
                        && p.getParent().endsWith(relative)).sorted().toList()) {
                    String json = Files.readString(file);
                    if (passed(json)) {
                        return new String[] { json, compare.isPresent() && compare.get().equals(dir)
                                ? "the " + toolOf(json) + " run" : "the Base Run" };
                    }
                }
            } catch (java.io.IOException | RuntimeException e) {
                // no steps from it: the list says the later steps are unknown
            }
        }
        return null;
    }

    /** Whether a {@code user-steps.json} is of a run that passed. */
    private static boolean passed(String userSteps) {
        try {
            return com.vaadin.testing.unified.internal.steps.JsonReader.parse(userSteps) instanceof java.util.Map<?, ?> m
                    && "passed".equals(m.get("status"));
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** The Testing Tool a {@code user-steps.json} names, {@code Browserless}; {@code other} when it names none. */
    private static String toolOf(String userSteps) {
        try {
            return com.vaadin.testing.unified.internal.steps.JsonReader.parse(userSteps) instanceof java.util.Map<?, ?> m
                    && m.get("tool") instanceof String tool ? TestingTool.parse(tool).displayName() : "other";
        } catch (RuntimeException e) {
            return "other";
        }
    }

    /** {@code <Class>/<method>[n]}: a test's evidence directory inside the evidence directory, or a Replay's. */
    private static Path relativeEvidenceDir(TestId test) {
        String className = test.className();
        return Path.of(className.substring(className.lastIndexOf('.') + 1),
                test.methodName() + (test.invocation() == null ? "" : "[" + test.invocation() + "]"));
    }

    private static void deleteRecursively(Path directory) {
        if (!Files.isDirectory(directory)) {
            return;
        }
        try (java.util.stream.Stream<Path> files = Files.walk(directory)) {
            for (Path file : files.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(file);
            }
        } catch (java.io.IOException e) {
            System.err.println("An earlier Replay could not be removed from " + directory + ": " + e);
        }
    }

    /** {@code passed}, {@code failed}, or {@code aborted} when an assumption failed. */
    private static String status(Throwable failure) {
        return failure == null ? "passed"
                : failure.getClass().getName().equals("org.opentest4j.TestAbortedException") ? "aborted" : "failed";
    }

    /** Removes the failure evidence an earlier run of the test left, so a passing test has none. */
    private static void deleteFailureEvidence(Path directory) {
        if (!Files.isDirectory(directory)) {
            return;
        }
        try (java.util.stream.Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(f -> f.getFileName().toString().startsWith(FAILURE_EVIDENCE + "."))
                    .toList()) {
                Files.deleteIfExists(file);
            }
        } catch (java.io.IOException e) {
            System.err.println("Old failure evidence could not be removed from " + directory + ": " + e);
        }
    }

    /** Removes the snapshots an earlier run of the test left, so the directory holds this run's only. */
    private static void deleteSnapshots(Path directory) {
        if (!Files.isDirectory(directory)) {
            return;
        }
        try (java.util.stream.Stream<Path> files = Files.list(directory)) {
            for (Path file : files.toList()) {
                Files.deleteIfExists(file);
            }
        } catch (java.io.IOException e) {
            System.err.println("Old snapshots could not be removed from " + directory + ": " + e);
        }
    }

    /** The test's evidence directory as a failure shows it: {@code target/…/EditPersonTest/editsAPerson/}. */
    private String evidenceDirName(TestId test) {
        return testEvidenceDir(test).toString().replace('\\', '/') + "/";
    }

    /** The evidence files as the report shows them: absolute paths, comma-separated. */
    public static String describe(List<Path> files) {
        return files.stream().map(p -> p.toAbsolutePath().toString()).collect(Collectors.joining(", "));
    }

    /** Carries the evidence file names, or the User Steps, on a failed test; no stack trace of its own. */
    static final class FailureEvidence extends RuntimeException {
        FailureEvidence(String message) {
            super(message, null, false, false);
        }
    }

    /**
     * A Test Runner's context with the settings a Replay for a person changes (#778), and, for the scenario it
     * replays, {@link AdapterContext#replay()} on so that the Testing Tool records every kind of evidence (#779).
     */
    private record ReplayContext(AdapterContext context, java.util.Map<String, String> changed, boolean replayed)
            implements AdapterContext {
        @Override
        public Optional<String> configuration(String key) {
            return changed.containsKey(key) ? Optional.of(changed.get(key)) : context.configuration(key);
        }

        @Override
        public java.time.Duration timeout() {
            return context.timeout();
        }

        @Override
        public Optional<Class<?>> testClass() {
            return context.testClass();
        }

        @Override
        public Optional<java.lang.reflect.Method> testMethod() {
            return context.testMethod();
        }

        @Override
        public <T extends AutoCloseable> T runScoped(Class<T> key, java.util.function.Supplier<T> create) {
            return context.runScoped(key, create);
        }

        @Override
        public Optional<Object> springContext() {
            return context.springContext();
        }

        @Override
        public String baseUrl() {
            return context.baseUrl();
        }

        @Override
        public boolean replay() {
            return replayed || context.replay();
        }
    }

    /** A Test Runner's context that asks the Testing Tool for a Video Walkthrough at the test's Viewport (ADR 0036). */
    private record VideoContext(AdapterContext context, ViewportSize size) implements AdapterContext {
        @Override
        public Optional<String> configuration(String key) {
            return context.configuration(key);
        }

        @Override
        public java.time.Duration timeout() {
            return context.timeout();
        }

        @Override
        public Optional<Class<?>> testClass() {
            return context.testClass();
        }

        @Override
        public Optional<java.lang.reflect.Method> testMethod() {
            return context.testMethod();
        }

        @Override
        public <T extends AutoCloseable> T runScoped(Class<T> key, java.util.function.Supplier<T> create) {
            return context.runScoped(key, create);
        }

        @Override
        public Optional<Object> springContext() {
            return context.springContext();
        }

        @Override
        public String baseUrl() {
            return context.baseUrl();
        }

        @Override
        public boolean replay() {
            return context.replay();
        }

        @Override
        public Optional<ViewportSize> video() {
            return Optional.of(size);
        }
    }

    /** What a person sees of a Replay, on the session's Testing Tool: its browser window, and the console page. */
    private static final class SessionWindow implements Replay.Window {
        private final AdapterSession session;
        /** Whether it has a page to pick in (#903): not on Browserless. */
        private final boolean realBrowser;
        private java.util.function.BooleanSupplier consolePage;

        SessionWindow(AdapterSession session, boolean realBrowser) {
            this.session = session;
            this.realBrowser = realBrowser;
        }

        @Override
        public boolean openConsolePage(String url) {
            consolePage = session.openSideWindow(url);
            return consolePage != null;
        }

        @Override
        public boolean consolePageOpen() {
            return consolePage != null && consolePage.getAsBoolean();
        }

        @Override
        public boolean browserClosed() {
            return session.windowClosed();
        }

        @Override
        public boolean spotlight(com.vaadin.testing.unified.UnifiedElement target) {
            return session.spotlight(target);
        }

        @Override
        public void clearSpotlight() {
            session.clearSpotlight();
        }

        @Override
        public boolean canPick() {
            return realBrowser;
        }

        @Override
        public boolean startPick(List<com.vaadin.testing.unified.UnifiedElement> targets, List<String> labels) {
            return session.startPick(targets, labels);
        }

        @Override
        public int picked() {
            return session.picked();
        }

        @Override
        public void stopPick() {
            session.stopPick();
        }

        @Override
        public int handActions() {
            return realBrowser ? session.handActions() : -1;
        }
    }

    private static TestingToolAdapter registeredAdapter(TestingTool tool) {
        for (TestingToolAdapter adapter : ServiceLoader.load(TestingToolAdapter.class)) {
            if (adapter.tool() == tool) {
                return adapter;
            }
        }
        // the alphas' group id; it becomes com.vaadin when the Unified API ships with Vaadin (spec 10, Packaging)
        throw new IllegalStateException("No adapter for vaadin.testing.tool=" + tool.id()
                + ". Add the test dependency org.vaadin.addons:unified-test-" + tool.id()
                + " (its version is in unified-test-bom).");
    }
}
