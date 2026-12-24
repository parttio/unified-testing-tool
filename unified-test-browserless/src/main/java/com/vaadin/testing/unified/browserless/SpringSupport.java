package com.vaadin.testing.unified.browserless;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.context.ApplicationContext;

/**
 * Spring-only code: {@link #applicationPackages} runs only for a test with a Spring context
 * ({@code AdapterContext.springContext()}). {@link BrowserlessSpringSupport} needs browserless-test-spring too.
 */
final class SpringSupport {
    private SpringSupport() {}

    static boolean hasBrowserlessSpring() {
        return present("com.vaadin.browserless.SpringBrowserlessApplicationContext");
    }

    private static boolean present(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /**
     * Where the application's routes are: the packages Spring Boot scans (those of its
     * {@code @SpringBootApplication}), plus the test's own package, if it has a test class, for test-only views.
     */
    static String[] applicationPackages(ApplicationContext spring, Optional<String> testPackage) {
        Set<String> packages = new LinkedHashSet<>(autoConfigurationPackages(spring));
        testPackage.ifPresent(packages::add);
        return packages.toArray(String[]::new);
    }

    @SuppressWarnings("unchecked")
    private static List<String> autoConfigurationPackages(ApplicationContext spring) {
        try {
            Class<?> type = Class.forName("org.springframework.boot.autoconfigure.AutoConfigurationPackages");
            Object beanFactory = spring.getAutowireCapableBeanFactory();
            Class<?> factoryType = org.springframework.beans.factory.BeanFactory.class;
            if (!(Boolean) type.getMethod("has", factoryType).invoke(null, beanFactory)) {
                return List.of();
            }
            return (List<String>) type.getMethod("get", factoryType).invoke(null, beanFactory);
        } catch (ReflectiveOperationException | LinkageError e) {
            return List.of(); // not a Spring Boot app: only the test's package
        }
    }
}
