package com.vaadin.testing.unified.spi;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * What an adapter gets when a test starts. Supplied by the Test Runner integration, and tied to none
 * (ADR 0008): the build fails on a JUnit import in this package or in an adapter.
 */
public interface AdapterContext {

    /** A setting of the Unified API, from the Test Runner's configuration (JUnit: configuration parameters or system properties). */
    Optional<String> configuration(String key);

    Duration timeout();

    /** The running test's class; for a {@code @Nested} test, the nested class. Empty for a Test Runner without test classes. */
    Optional<Class<?>> testClass();

    /** The running test's method. Empty for a Test Runner without test methods, such as a Cucumber scenario. */
    Optional<Method> testMethod();

    /**
     * One instance per test run and key, such as a browser shared by all tests: created by {@code create} on
     * first use, the same instance for every later test of the run, and closed when the run ends.
     */
    <T extends AutoCloseable> T runScoped(Class<T> key, Supplier<T> create);

    /**
     * The Spring {@code ApplicationContext} of the running test, when Spring's test support is on the
     * classpath and the test (or, for a {@code @Nested} test, an enclosing class) is a Spring test. Typed
     * {@code Object} so that the Unified API does not depend on Spring.
     */
    Optional<Object> springContext();

    /**
     * The test's Base URL, without a trailing {@code /}, for browser Testing Tools (ADR 0021): the test class's
     * {@code @BaseUrl}, else the port of its Spring web server, else {@code vaadin.testing.base-url}, else
     * {@code http://localhost:8080}.
     */
    default String baseUrl() {
        return com.vaadin.testing.unified.internal.BaseUrls.of(this);
    }

    /**
     * Whether the test is the scenario a Replay replays (ADR 0026): the Testing Tool records every kind of evidence
     * it can, whatever its settings say, such as Playwright's trace and the network requests. The core sets it; a
     * Test Runner integration leaves the default.
     */
    default boolean replay() {
        return false;
    }

    /**
     * The size to record a Video Walkthrough of the test's first window at, the test's Viewport, when
     * {@code vaadin.testing.video} is on (ADR 0036); empty otherwise. A Testing Tool that can record one does, from
     * its page's first frame; one that can't ignores it, and the core reports why. The core sets it; a Test Runner
     * integration leaves the default.
     */
    default Optional<com.vaadin.testing.unified.ViewportSize> video() {
        return Optional.empty();
    }
}
