package com.vaadin.testing.unified;

import com.vaadin.testing.unified.internal.ScenarioContext;
import com.vaadin.testing.unified.internal.ScenarioNames;
import com.vaadin.testing.unified.internal.ConfigurationSource;
import com.vaadin.testing.unified.internal.Settings;
import com.vaadin.testing.unified.internal.TestLifecycle;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * One test opened and closed by hand, for a Test Runner the Unified API has no integration for, such as Cucumber: open
 * it before the scenario, use its {@link #page()} in the steps, and close it after the scenario, whatever its result.
 * On JUnit, use {@link UnifiedUITest} instead, which does this for each test.
 *
 * <pre>{@code
 * @Before
 * public void open(Scenario scenario) {
 *     test = UnifiedTest.open(spring, "profile", scenario.getName());
 * }
 *
 * @After
 * public void close(Scenario scenario) {
 *     test.close(scenario.isFailed());
 * }
 * }</pre>
 *
 * The settings ({@code vaadin.testing.*}) are read from the system properties. A browser shared by the run's tests is
 * closed when the JVM ends. A test has no class or method, so the annotations read from them ({@link Viewport},
 * {@link BaseUrl}, {@link RequiresBrowser}, ...) don't apply, and its reports have no Replay line.
 */
public final class UnifiedTest {

    private final TestLifecycle.OpenTest test;
    private final TestLifecycle.TestId id;
    private final StepRecorder steps;
    private boolean closed;

    private UnifiedTest(TestLifecycle.OpenTest test, TestLifecycle.TestId id, StepRecorder steps) {
        this.test = test;
        this.id = id;
        this.steps = steps;
    }

    /**
     * Opens a test of an application without Spring, on this run's Testing Tool.
     * <p>
     * On Browserless, {@code vaadin.testing.browserless.view-packages} says where the views are.
     *
     * @param group what the reports show the test under, such as the feature
     * @param name the test's name in the reports, such as the scenario's. Tests of the same group and name, such as the
     *        examples of a scenario outline, are numbered in the order they open
     * @throws IllegalStateException when a test can't run with this run's settings
     */
    public static UnifiedTest open(String group, String name) {
        return start(null, group, name);
    }

    /**
     * Opens a test of a Spring application, on this run's Testing Tool: Browserless builds the views from the context,
     * and a browser opens its web server's port.
     *
     * @param springContext the test's Spring {@code ApplicationContext}; typed {@code Object} because the Unified API
     *        does not depend on Spring
     * @param group see {@link #open(String, String)}
     * @param name see {@link #open(String, String)}
     * @throws IllegalStateException when a test can't run with this run's settings
     */
    public static UnifiedTest open(Object springContext, String group, String name) {
        return start(Objects.requireNonNull(springContext, "springContext"), group, name);
    }

    private static UnifiedTest start(Object springContext, String group, String name) {
        TestLifecycle lifecycle = TestLifecycle.create(Settings.from(ConfigurationSource.systemProperties()));
        TestLifecycle.Decision decision = lifecycle.decide(UnifiedTest.class, null);
        if (!decision.runs()) {
            throw new IllegalStateException(decision.reason());
        }
        TestLifecycle.TestId id = ScenarioNames.id(group, name);
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest open = lifecycle.open(new ScenarioContext(lifecycle.settings(), springContext), steps, id);
        if (open.skipReason().isPresent()) {
            IllegalStateException cannotRun = new IllegalStateException(open.skipReason().get());
            open.close(cannotRun, id);
            throw cannotRun;
        }
        return new UnifiedTest(open, id, steps);
    }

    /** The test's page, the same one until the test is closed. */
    public UnifiedPage page() {
        return test.page();
    }

    /**
     * {@link #close(Throwable)} for a Test Runner that tells whether the test failed but not why, such as Cucumber's
     * {@code Scenario.isFailed()}. When the test's last User Step failed, that is the failure reported.
     */
    public List<Path> close(boolean failed) {
        if (!failed) {
            return close(null);
        }
        Throwable known = steps.lastFailure();
        return close(known != null ? known : new OutsideTheUserSteps());
    }

    /**
     * Ends the test: writes its User Steps and, when it failed, its failure evidence, then closes its page. A second
     * call does nothing.
     *
     * @param failure what the test threw, which gets the User Steps and the evidence's file names as suppressed
     *        exceptions; null when it passed
     * @return the evidence files written; empty for a test that passed
     * @throws AssertionError when the test passed but a {@code vaadin.testing.findings.*} setting fails it
     */
    public List<Path> close(Throwable failure) {
        if (closed) {
            return List.of();
        }
        closed = true;
        return test.close(failure, id);
    }

    /** Stands in for a failure the Test Runner didn't pass on; its stack trace would only show the closing hook. */
    private static final class OutsideTheUserSteps extends AssertionError {
        OutsideTheUserSteps() {
            super("The Test Runner reported a failure outside the User Steps: see its own report");
            setStackTrace(new StackTraceElement[0]);
        }
    }
}
