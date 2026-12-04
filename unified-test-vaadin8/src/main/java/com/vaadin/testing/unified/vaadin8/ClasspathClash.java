package com.vaadin.testing.unified.vaadin8;

/**
 * TestBench 5.4, which drives Vaadin 8, and TestBench 25, which {@code unified-test-selenium} brings, can't share a
 * classpath: their classes have the same names (ADR 0033). The Vaadin 8 Testing Tool checks before it loads
 * anything of TestBench, and fails naming the clash, rather than with whatever error the mixed classes would give.
 */
final class ClasspathClash {

    /** The Selenium adapter's class, which only {@code unified-test-selenium} has. */
    static final String SELENIUM_ADAPTER = "com/vaadin/testing/unified/selenium/SeleniumAdapter.class";

    private ClasspathClash() {}

    /** Fails when {@code unified-test-selenium} is on the class path {@code loader} sees. */
    static void check(ClassLoader loader) {
        if (loader != null && loader.getResource(SELENIUM_ADAPTER) != null) {
            throw new IllegalStateException("The Vaadin 8 Testing Tool (vaadin.testing.tool=vaadin8) can't run with"
                    + " org.vaadin.addons:unified-test-selenium on the classpath: TestBench 5.4, which drives Vaadin 8,"
                    + " and TestBench 25, which unified-test-selenium brings, can't share one. Run the Vaadin 8 side of"
                    + " the Parity Check from its own Maven profile (parity-vaadin8) that has unified-test-vaadin8"
                    + " without unified-test-selenium; unified-test-playwright can stay.");
        }
    }
}
