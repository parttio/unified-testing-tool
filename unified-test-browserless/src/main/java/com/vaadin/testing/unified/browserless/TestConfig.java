package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessConfiguration;
import com.vaadin.browserless.BrowserlessTestConfig;
import com.vaadin.testing.unified.spi.AdapterContext;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

/**
 * The {@link BrowserlessTestConfig} annotations of a test, merged as Browserless Test's own JUnit extension merges
 * them (#1226): the enclosing classes of a nested test from the outermost in, the test class, then the test method,
 * each class after its superclasses. The later one wins; lookup services and JavaScript handlers add up. That
 * extension resolves them with JUnit, which an adapter doesn't use (ADR 0008).
 * <p>
 * One difference: for a {@code @Nested} class a test class inherits, the enclosing class is the one that declares it, as
 * for {@code @BaseUrl} and {@code @Viewport}. {@link AdapterContext} doesn't tell the inheriting class.
 */
final class TestConfig {
    private TestConfig() {}

    /** What the test's annotations configure; empty for a test without them, or without a test class. */
    static BrowserlessConfiguration of(AdapterContext context) {
        BrowserlessConfiguration ofClass = context.testClass().map(TestConfig::ofNested)
                .orElseGet(BrowserlessConfiguration::empty);
        return context.testMethod().map(m -> ofClass.merge(declaredOn(m))).orElse(ofClass);
    }

    private static BrowserlessConfiguration ofNested(Class<?> testClass) {
        // an inner class is a @Nested test's; a static one is a test class of its own, as for JUnit
        Class<?> enclosing = Modifier.isStatic(testClass.getModifiers()) ? null : testClass.getEnclosingClass();
        BrowserlessConfiguration ofHierarchy = ofHierarchy(testClass);
        return enclosing == null ? ofHierarchy : ofNested(enclosing).merge(ofHierarchy);
    }

    private static BrowserlessConfiguration ofHierarchy(Class<?> type) {
        if (type == null || type == Object.class) {
            return BrowserlessConfiguration.empty();
        }
        return ofHierarchy(type.getSuperclass()).merge(declaredOn(type));
    }

    private static BrowserlessConfiguration declaredOn(AnnotatedElement element) {
        return BrowserlessConfiguration.from(find(element, new HashSet<>()));
    }

    /**
     * The element's own annotation, or the one an annotation of the project's on it carries, or for a class or an
     * interface, the first its interfaces and theirs have.
     */
    private static BrowserlessTestConfig find(AnnotatedElement element, Set<Class<?>> seen) {
        BrowserlessTestConfig own = element.getDeclaredAnnotation(BrowserlessTestConfig.class);
        if (own != null) {
            return own;
        }
        for (Annotation annotation : element.getDeclaredAnnotations()) {
            Class<? extends Annotation> type = annotation.annotationType();
            if (seen.add(type)) {
                BrowserlessTestConfig carried = find(type, seen);
                if (carried != null) {
                    return carried;
                }
            }
        }
        if (element instanceof Class<?> type && !type.isAnnotation()) {
            for (Class<?> extended : type.getInterfaces()) {
                BrowserlessTestConfig inherited = find(extended, seen);
                if (inherited != null) {
                    return inherited;
                }
            }
        }
        return null;
    }
}
