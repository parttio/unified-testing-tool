package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.spi.AdapterContext;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The {@link AdapterContext} of a test opened with {@link com.vaadin.testing.unified.UnifiedTest}: no test class or
 * method. No Test Runner says when the run ends, so the run-scoped instances close when the JVM does.
 */
public final class ScenarioContext implements AdapterContext {

    private static final Map<Class<?>, AutoCloseable> RUN = new LinkedHashMap<>();

    private final Settings settings;
    private final Object springContext;

    /** @param springContext the test's Spring {@code ApplicationContext}, or null */
    public ScenarioContext(Settings settings, Object springContext) {
        this.settings = settings;
        this.springContext = springContext;
    }

    @Override
    public Optional<String> configuration(String key) {
        return settings.get(key);
    }

    @Override
    public Duration timeout() {
        return settings.timeout();
    }

    @Override
    public Optional<Class<?>> testClass() {
        return Optional.empty();
    }

    @Override
    public Optional<Method> testMethod() {
        return Optional.empty();
    }

    @Override
    public <T extends AutoCloseable> T runScoped(Class<T> key, Supplier<T> create) {
        synchronized (RUN) {
            AutoCloseable instance = RUN.get(key);
            if (instance == null) {
                instance = create.get();
                if (RUN.isEmpty()) {
                    Runtime.getRuntime().addShutdownHook(new Thread(ScenarioContext::endRun, "unified-test-end-run"));
                }
                RUN.put(key, instance);
            }
            return key.cast(instance);
        }
    }

    private static void endRun() {
        synchronized (RUN) {
            RUN.values().forEach(instance -> {
                try {
                    instance.close();
                } catch (Exception | LinkageError e) {
                    System.err.println("Unified UI Tests: " + instance.getClass().getSimpleName()
                            + " could not be closed: " + e);
                }
            });
            RUN.clear();
        }
    }

    @Override
    public Optional<Object> springContext() {
        return Optional.ofNullable(springContext);
    }
}
