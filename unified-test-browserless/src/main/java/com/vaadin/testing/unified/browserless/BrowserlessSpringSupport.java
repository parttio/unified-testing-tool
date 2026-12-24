package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.SpringBrowserlessApplicationContext;
import java.util.Optional;
import org.springframework.context.ApplicationContext;

/** Loaded only when browserless-test-spring is on the classpath ({@link SpringSupport#hasBrowserlessSpring}). */
final class BrowserlessSpringSupport {
    private BrowserlessSpringSupport() {}

    /**
     * The test's page on the Browserless app built from its Spring context. With Spring Security in the
     * context the app is secured and the page belongs to the test's user ({@code @WithMockUser},
     * {@code @WithUserDetails}), or to an anonymous user.
     *
     * @param springContext the test's {@code ApplicationContext}, from {@code AdapterContext.springContext()}
     * @param viewPackages the configured view packages, or null for the application's packages
     */
    static BrowserlessSession open(Object springContext, String[] viewPackages, Optional<String> testPackage) {
        ApplicationContext spring = (ApplicationContext) springContext;
        String[] packages = viewPackages != null ? viewPackages : SpringSupport.applicationPackages(spring, testPackage);
        if (SecuritySupport.isSecured(spring)) {
            return SecuritySupport.open(spring, packages);
        }
        BrowserlessApplicationContext app = SpringBrowserlessApplicationContext.create(spring, packages);
        return new BrowserlessSession(app, app.newUser());
    }

}
