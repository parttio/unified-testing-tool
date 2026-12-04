package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.spi.AdapterContext;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** ADR 0033: the Vaadin 8 Testing Tool fails at start, naming the clash, with unified-test-selenium on the classpath. */
class ClasspathClashTest {

    @Test
    void failsWithTheSeleniumAdapterOnTheClasspath(@TempDir Path dir) throws Exception {
        // a class path with the Selenium adapter's class, as unified-test-selenium's jar has it
        Path adapter = dir.resolve(ClasspathClash.SELENIUM_ADAPTER);
        Files.createDirectories(adapter.getParent());
        Files.write(adapter, new byte[] {(byte) 0xCA, (byte) 0xFE});
        try (URLClassLoader withSelenium = new URLClassLoader(new URL[] {dir.toUri().toURL()}, null)) {
            IllegalStateException e = assertThrows(IllegalStateException.class,
                    () -> ClasspathClash.check(withSelenium));
            assertTrue(e.getMessage().contains("unified-test-selenium"), e.getMessage());
            assertTrue(e.getMessage().contains("TestBench 5.4"), e.getMessage());
            assertTrue(e.getMessage().contains("parity-vaadin8"), e.getMessage());
        }
    }

    @Test
    void passesWithoutIt() {
        // this module's own test classpath: TestBench 5.4 and no unified-test-selenium
        assertDoesNotThrow(() -> ClasspathClash.check(ClasspathClashTest.class.getClassLoader()));
    }

    @Test
    void theAdapterChecksBeforeItOpensABrowser(@TempDir Path dir) throws Exception {
        Path adapter = dir.resolve(ClasspathClash.SELENIUM_ADAPTER);
        Files.createDirectories(adapter.getParent());
        Files.write(adapter, new byte[] {1});
        ClassLoader own = Thread.currentThread().getContextClassLoader();
        // the adapter's own class loader sees both: this module's classes and the Selenium adapter's
        try (URLClassLoader both = new URLClassLoader(new URL[] {dir.toUri().toURL(),
                Vaadin8Adapter.class.getProtectionDomain().getCodeSource().getLocation()}, own) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                // this module's classes from here, so that the adapter's class loader is this one
                if (name.startsWith("com.vaadin.testing.unified.vaadin8.")) {
                    synchronized (getClassLoadingLock(name)) {
                        Class<?> c = findLoadedClass(name);
                        return c != null ? c : findClass(name);
                    }
                }
                return super.loadClass(name, resolve);
            }
        }) {
            Class<?> type = both.loadClass(Vaadin8Adapter.class.getName());
            Object instance = type.getDeclaredConstructor().newInstance();
            assertTrue(TestingTool.VAADIN_8 == type.getMethod("tool").invoke(instance));
            Method open = type.getMethod("open", AdapterContext.class);
            Throwable e = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> open.invoke(instance, new NoContext())).getCause();
            assertTrue(e instanceof IllegalStateException && e.getMessage().contains("unified-test-selenium"),
                    String.valueOf(e));
        }
    }

    /** An adapter context that fails if the adapter reads it: the clash comes first. */
    private static final class NoContext implements AdapterContext {
        @Override public Optional<String> configuration(String key) { throw new AssertionError("read " + key); }
        @Override public Duration timeout() { throw new AssertionError("read the timeout"); }
        @Override public Optional<Class<?>> testClass() { return Optional.empty(); }
        @Override public Optional<Method> testMethod() { return Optional.empty(); }
        @Override public <T extends AutoCloseable> T runScoped(Class<T> key, Supplier<T> create) {
            throw new AssertionError("opened a browser");
        }
        @Override public Optional<Object> springContext() { return Optional.empty(); }
    }
}
