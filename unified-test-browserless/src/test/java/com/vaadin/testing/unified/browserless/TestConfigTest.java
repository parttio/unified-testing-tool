package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.browserless.BrowserlessTestConfig;
import com.vaadin.testing.unified.spi.AdapterContext;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The same places, in the same order, as Browserless Test's own JUnit extension reads the annotation from (#1226). */
class TestConfigTest {

    @BrowserlessTestConfig(applicationProperties = { "base=base", "test=base" })
    static class Base {}

    @BrowserlessTestConfig(applicationProperties = { "test=test", "nested=test", "method=test" })
    static class OfATest extends Base {

        @BrowserlessTestConfig(applicationProperties = { "nested=nested", "method=nested" })
        class Nested {
            @BrowserlessTestConfig(applicationProperties = "method=method")
            void annotated() {}

            void plain() {}
        }

        static class NotNested {}
    }

    @Retention(RetentionPolicy.RUNTIME)
    @BrowserlessTestConfig(applicationProperties = "carried=yes")
    @interface OurConfig {}

    @OurConfig
    static class Composed {}

    @BrowserlessTestConfig(applicationProperties = "carried=by an interface")
    interface Configured {}

    static class Implements implements Configured {}

    interface ExtendsConfigured extends Configured {}

    static class ImplementsIndirectly implements ExtendsConfigured {}

    @Test
    void mergesFromTheEnclosingClassToTheMethod() throws Exception {
        assertEquals(Map.of("base", "base", "test", "test", "nested", "nested", "method", "method"),
                properties(OfATest.Nested.class, "annotated"));
        assertEquals(Map.of("base", "base", "test", "test", "nested", "nested", "method", "nested"),
                properties(OfATest.Nested.class, "plain"));
    }

    @Test
    void aStaticNestedClassIsATestClassOfItsOwn() throws Exception {
        assertEquals(Map.of(), properties(OfATest.NotNested.class, null));
    }

    @Test
    void readsAComposedAnnotationAndAnInterface() throws Exception {
        assertEquals(Map.of("carried", "yes"), properties(Composed.class, null));
        assertEquals(Map.of("carried", "by an interface"), properties(Implements.class, null));
        assertEquals(Map.of("carried", "by an interface"), properties(ImplementsIndirectly.class, null));
    }

    @Test
    void isEmptyWithoutATestClass() throws Exception {
        assertEquals(Map.of(), properties(null, null));
    }

    private static Map<String, String> properties(Class<?> testClass, String method) throws Exception {
        Optional<Method> testMethod = method == null ? Optional.empty()
                : Optional.of(testClass.getDeclaredMethod(method));
        AdapterContext context = (AdapterContext) Proxy.newProxyInstance(TestConfigTest.class.getClassLoader(),
                new Class<?>[] { AdapterContext.class }, (proxy, called, args) -> switch (called.getName()) {
                    case "testClass" -> Optional.ofNullable(testClass);
                    case "testMethod" -> testMethod;
                    default -> throw new UnsupportedOperationException(called.getName());
                });
        return TestConfig.of(context).getApplicationProperties();
    }
}
