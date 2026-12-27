package com.vaadin.testing.unified.internal.junit;

import com.vaadin.testing.unified.internal.Settings;
import com.vaadin.testing.unified.internal.TestLifecycle;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.UnifiedPage;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.opentest4j.TestAbortedException;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * JUnit 6 extension behind {@code @UnifiedUITest}: translates JUnit's test context into calls to
 * {@link TestLifecycle}, which skips tests whose Capabilities the run lacks, opens the test's
 * {@link UnifiedPage} for injection, and after the test reports its User Steps and closes it.
 */
public final class UnifiedExtension implements ExecutionCondition, ParameterResolver, AfterEachCallback,
        InvocationInterceptor {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UnifiedExtension.class);
    private static final Pattern INVOCATION = Pattern.compile("-invocation:#(\\d+)\\]$");

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        if (context.getElement().isEmpty()) {
            return ConditionEvaluationResult.enabled("no element");
        }
        // one run of a parameterized or repeated test: a Replay of the failed scenarios skips the runs that passed
        Matcher invocation = INVOCATION.matcher(context.getUniqueId());
        TestLifecycle.Decision decision = lifecycle(context).decide(context.getElement().get(),
                context.getTestClass().orElse(null), invocation.find() ? Integer.valueOf(invocation.group(1)) : null);
        return decision.runs()
                ? ConditionEvaluationResult.enabled(decision.reason())
                : ConditionEvaluationResult.disabled(decision.reason());
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == UnifiedPage.class;
    }

    /** A constructor's page is its test's: resolved with the test's own context, not its class's. */
    @Override
    public ExtensionContextScope getTestInstantiationExtensionContextScope(ExtensionContext root) {
        return ExtensionContextScope.TEST_METHOD;
    }

    /** The one page of the test: its constructor, lifecycle methods and test method are given the same. */
    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return context.getStore(NAMESPACE)
                .computeIfAbsent(key(context), key -> new TestPage(open(context)), TestPage.class).test().page();
    }

    private static TestLifecycle.OpenTest open(ExtensionContext context) {
        TestLifecycle lifecycle = lifecycle(context);
        return lifecycle.open(new JUnitAdapterContext(context, lifecycle.settings()), new StepRecorder(),
                context.getTestMethod().isPresent() && context.getTestClass().isPresent() ? testId(context) : null);
    }

    /**
     * What a context's store holds: its open test. JUnit closes it with the context, which matters only when no
     * {@link #afterEach} did: a skipped test whose constructor was given a page, or a page given to a whole class
     * ({@code @BeforeAll}, the constructor of a {@code PER_CLASS} instance).
     */
    private record TestPage(TestLifecycle.OpenTest test) implements AutoCloseable {
        @Override
        public void close() {
            test.discard();
        }
    }

    /** Names the context itself: a store also finds what its parents hold, and a class's page is not its tests'. */
    private static String key(ExtensionContext context) {
        return "test-page:" + context.getUniqueId();
    }

    /** The context's open test; null when it was given no page. */
    private static TestLifecycle.OpenTest openTest(ExtensionContext context) {
        TestPage page = context.getStore(NAMESPACE).get(key(context), TestPage.class);
        return page == null ? null : page.test();
    }

    /**
     * A test whose page opened but which must not run, such as one whose Viewport the Testing Tool can't set, is
     * skipped here, before its {@code @BeforeEach} or its body uses the page: JUnit reports it aborted with the core's
     * reason, and {@link #afterEach} closes it.
     */
    @Override
    public void interceptBeforeEachMethod(Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext, ExtensionContext context) throws Throwable {
        // the test may still open a page of its own, so its class's page doesn't decide yet
        skipIfAsked(invocation, openTest(context));
        invocation.proceed();
    }

    @Override
    public void interceptTestMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext,
            ExtensionContext context) throws Throwable {
        skipIfAsked(invocation, nearestOpenTest(context));
        invocation.proceed();
        returned(context);
    }

    @Override
    public void interceptTestTemplateMethod(Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext, ExtensionContext context) throws Throwable {
        skipIfAsked(invocation, nearestOpenTest(context));
        invocation.proceed();
        returned(context);
    }

    /** The test method returned, before any {@code @AfterEach}: the last action's View Diff ends (ADR 0027). */
    private static void returned(ExtensionContext context) {
        TestLifecycle.OpenTest test = openTest(context);
        if (test != null) {
            test.testReturned();
        }
    }

    /** The page the test runs on: its own, else its class's, which it may use from a field. */
    private static TestLifecycle.OpenTest nearestOpenTest(ExtensionContext context) {
        for (ExtensionContext c = context; c != null; c = c.getParent().orElse(null)) {
            TestLifecycle.OpenTest test = openTest(c);
            if (test != null) {
                return test;
            }
        }
        return null;
    }

    private static void skipIfAsked(Invocation<Void> invocation, TestLifecycle.OpenTest test) {
        if (test != null && test.skipReason().isPresent()) {
            invocation.skip();
            throw new TestAbortedException(test.skipReason().get());
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        TestPage page = context.getStore(NAMESPACE).remove(key(context), TestPage.class);
        if (page == null) {
            return;
        }
        List<Path> evidence = page.test().close(context.getExecutionException().orElse(null), testId(context));
        if (!evidence.isEmpty()) {
            context.publishReportEntry("unified.failure-evidence", TestLifecycle.describe(evidence));
        }
    }

    /** The test as its reports name it, with the invocation number of a parameterized or repeated test. */
    static TestLifecycle.TestId testId(ExtensionContext context) {
        Matcher invocation = INVOCATION.matcher(context.getUniqueId());
        return new TestLifecycle.TestId(context.getRequiredTestClass().getName(),
                context.getRequiredTestMethod().getName(), displayName(context),
                invocation.find() ? Integer.valueOf(invocation.group(1)) : null,
                TestLifecycle.marksParityCheck(context.getRequiredTestMethod(), context.getRequiredTestClass()));
    }

    /** {@code @DisplayName}, or the method's name when JUnit's default ({@code name(UnifiedPage)}) is used. */
    private static String displayName(ExtensionContext context) {
        String name = context.getDisplayName();
        String method = context.getRequiredTestMethod().getName();
        return name.startsWith(method + "(") && name.endsWith(")") ? method : name;
    }

    /** The JUnit integration's settings: JUnit configuration parameters, which fall back to system properties. */
    private static TestLifecycle lifecycle(ExtensionContext context) {
        return TestLifecycle.create(Settings.from(context::getConfigurationParameter));
    }
}
