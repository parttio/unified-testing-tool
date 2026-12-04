package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.TestingToolAdapter;

/**
 * The Vaadin 8 Testing Tool (ADR 0033): Unified UI Tests on a Vaadin 8 application through TestBench 5.4, in Chrome,
 * for a Parity Check. It runs only the tests marked {@code @ParityCheck}, and supports a declared subset of the
 * Unified API (ADR 0031); what it lacks fails, saying it is not supported on Vaadin 8. One browser for the run; each
 * test starts on a blank page with no cookies, so in a new Vaadin session. TestBench checks its license when it
 * loads: on CI, set the {@code VAADIN_OFFLINE_KEY} environment variable, or write the key to
 * {@code ~/.vaadin/offlineKey}.
 * <p>
 * Settings (from the Test Runner's configuration; on JUnit, configuration parameters or system properties):
 * <ul>
 * <li>{@code vaadin.testing.base-url}: the Vaadin 8 application's URL ({@code AdapterContext.baseUrl()})</li>
 * <li>{@code vaadin.testing.vaadin8.fragment-navigation}: {@code true} when the application navigates with
 * {@code #!} fragments rather than {@code @PushStateNavigation}; default {@code false} (ADR 0032)</li>
 * <li>{@code vaadin.testing.vaadin8.headless}: {@code true} (default)</li>
 * <li>{@code vaadin.testing.vaadin8.executable}: path to the Chrome binary, instead of the installed one</li>
 * <li>{@code vaadin.testing.vaadin8.name-map}: the Name Map, a resource on the test classpath or a file; default
 * {@code vaadin8-name-map.txt} on the test classpath, when there is one ({@link NameMap}, ADR 0034)</li>
 * </ul>
 * It fails at start, naming the clash, when {@code unified-test-selenium} is on the classpath too.
 */
public final class Vaadin8Adapter implements TestingToolAdapter {

    static final String HEADLESS = "vaadin.testing.vaadin8.headless";
    static final String EXECUTABLE = "vaadin.testing.vaadin8.executable";

    @Override
    public TestingTool tool() {
        return TestingTool.VAADIN_8;
    }

    @Override
    public AdapterSession open(AdapterContext context) {
        // before anything of TestBench loads
        ClasspathClash.check(Vaadin8Adapter.class.getClassLoader());
        boolean headless = !"false".equalsIgnoreCase(context.configuration(HEADLESS).orElse("true"));
        Vaadin8Browser browser = context.runScoped(Vaadin8Browser.class,
                () -> new Vaadin8Browser(headless, context.configuration(EXECUTABLE).orElse(null), context.timeout()));
        Vaadin8Paths paths = new Vaadin8Paths(context.baseUrl(),
                "true".equalsIgnoreCase(context.configuration(Vaadin8Paths.FRAGMENT_NAVIGATION).orElse("false")));
        NameMap nameMap = NameMap.load(context.configuration(NameMap.SETTING).orElse(null),
                Thread.currentThread().getContextClassLoader() != null ? Thread.currentThread().getContextClassLoader()
                        : Vaadin8Adapter.class.getClassLoader());
        return new Vaadin8Session(browser.driver(), paths, context.timeout(), nameMap, browser::clean);
    }
}
