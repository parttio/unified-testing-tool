package com.vaadin.testing.unified;

/** The tool a run executes on. Chosen per run with the JUnit configuration parameter {@code vaadin.testing.tool}. */
public enum TestingTool {
    /** Vaadin Browserless Test: in the test JVM, no browser. The default. */
    BROWSERLESS,
    /** Dramafinder on Playwright: real browser. */
    PLAYWRIGHT,
    /** TestBench on Selenium: real browser. */
    SELENIUM,
    /**
     * The Vaadin 8 Testing Tool: TestBench 5 driving a Vaadin 8 application in a real browser, for a Parity Check
     * only ({@code vaadin.testing.tool=vaadin8}, ADR 0033). It runs only the tests marked {@link ParityCheck} and
     * supports a declared subset of the Unified API (ADR 0031).
     */
    VAADIN_8;

    /**
     * Parses the value of {@code vaadin.testing.tool}: {@link #id()}, or the constant's name, in any case
     * ({@code vaadin8}, {@code VAADIN_8}).
     */
    public static TestingTool parse(String value) {
        String trimmed = value.trim();
        for (TestingTool tool : values()) {
            if (tool.id().equalsIgnoreCase(trimmed) || tool.name().equalsIgnoreCase(trimmed)) {
                return tool;
            }
        }
        throw new IllegalArgumentException("No Testing Tool " + trimmed + ": vaadin.testing.tool is one of"
                + " browserless, playwright, selenium or vaadin8");
    }

    /** Whether this Testing Tool runs a real browser. */
    public boolean hasRealBrowser() {
        return this != BROWSERLESS;
    }

    /**
     * The value of {@code vaadin.testing.tool} that selects it, which reports and settings name it by:
     * {@code browserless}, {@code playwright}, {@code selenium}, {@code vaadin8}.
     */
    public String id() {
        return switch (this) {
            case BROWSERLESS -> "browserless";
            case PLAYWRIGHT -> "playwright";
            case SELENIUM -> "selenium";
            case VAADIN_8 -> "vaadin8";
        };
    }

    /** Its name in a sentence of a report: {@code Browserless}, {@code Playwright}, {@code Selenium}, {@code Vaadin 8}. */
    public String displayName() {
        return switch (this) {
            case BROWSERLESS -> "Browserless";
            case PLAYWRIGHT -> "Playwright";
            case SELENIUM -> "Selenium";
            case VAADIN_8 -> "Vaadin 8";
        };
    }
}
