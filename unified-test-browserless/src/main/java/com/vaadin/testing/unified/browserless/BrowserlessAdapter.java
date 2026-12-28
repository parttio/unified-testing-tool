package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessConfiguration;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.TestingToolAdapter;
import java.util.Arrays;
import java.util.Optional;

/**
 * Browserless Test adapter. The application runs in the test JVM: from the test's Spring context when
 * there is one, otherwise from the view packages.
 * <p>
 * Setting {@code vaadin.testing.browserless.view-packages}: comma-separated packages to scan for routes.
 * Default: in a Spring test, the application's packages (those of its {@code @SpringBootApplication}) and
 * the test class's package; otherwise the test class's package. A test without a test class or a Spring context,
 * opened with {@code UnifiedTest}, needs the setting.
 * <p>
 * Setting {@code vaadin.testing.browserless.route-errors-to-session}: {@code true} sends an exception thrown
 * by an app listener during a user action to the session's ErrorHandler, as in a browser, instead of into the
 * test. Default {@code false}.
 */
public final class BrowserlessAdapter implements TestingToolAdapter {

    static final String VIEW_PACKAGES = "vaadin.testing.browserless.view-packages";
    static final String ROUTE_ERRORS = "vaadin.testing.browserless.route-errors-to-session";

    @Override
    public TestingTool tool() {
        return TestingTool.BROWSERLESS;
    }

    @Override
    public AdapterSession open(AdapterContext context) {
        boolean routeErrors = "true".equalsIgnoreCase(context.configuration(ROUTE_ERRORS).orElse("false"));
        return openSession(context).routeErrorsToSession(routeErrors);
    }

    private BrowserlessSession openSession(AdapterContext context) {
        Optional<String> testPackage = context.testClass().map(Class::getPackageName);
        Optional<String[]> configured = context.configuration(VIEW_PACKAGES)
                .map(v -> Arrays.stream(v.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new));

        BrowserlessConfiguration config = TestConfig.of(context);
        Optional<Object> spring = context.springContext();
        if (spring.isPresent()) {
            if (!SpringSupport.hasBrowserlessSpring()) {
                throw new IllegalStateException("This is a Spring test, but com.vaadin:browserless-test-spring is"
                        + " not on the test classpath: without it Browserless builds the views without Spring and"
                        + " nothing is injected into them. Add the test dependency"
                        + " com.vaadin:browserless-test-spring (its version is in unified-test-bom).");
            }
            return BrowserlessSpringSupport.open(spring.get(), configured.orElse(null), testPackage, config);
        }
        String[] viewPackages = configured.or(() -> testPackage.map(p -> new String[] { p }))
                .orElseThrow(() -> new IllegalStateException("Browserless can't tell where the views are: this test has"
                        + " no test class and no Spring context. Set " + VIEW_PACKAGES + " to their packages."));
        BrowserlessApplicationContext app = BrowserlessApplicationContext.create(
                builder -> builder.withViewPackages(viewPackages).withConfiguration(config)
                        .withUIFactory(BrowserlessInternals.uiFactory(MockedUI::new)));
        return new BrowserlessSession(app, app.newUser());
    }
}
