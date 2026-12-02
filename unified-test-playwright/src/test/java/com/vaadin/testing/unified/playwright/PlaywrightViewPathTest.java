package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.microsoft.playwright.Page;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import org.vaadin.addons.dramafinder.RouteNavigation;

/**
 * The path the batched view reads from the page's address in its one script (#880) is the one
 * {@code currentPath} reads through Dramafinder from the same address.
 */
class PlaywrightViewPathTest {

    @Test
    void thePathFromThePagesAddressIsDramafindersCurrentPath() {
        String[] bases = { "http://localhost:8080", "http://localhost:8080/", "http://localhost:8080/app",
                "http://localhost:8080/app/" };
        String[] addresses = { "http://localhost:8080/", "http://localhost:8080", "http://localhost:8080/people",
                "http://localhost:8080/people/", "http://localhost:8080/people?filter=a%20b&x",
                "http://localhost:8080/people#top",
                "http://localhost:8080/orders/42/edit", "http://localhost:8080/caf%C3%A9", "http://localhost:8080/app",
                "http://localhost:8080/app/", "http://localhost:8080/app/people?q=1", "http://localhost:8080/apples",
                "http://localhost:9090/people", "https://localhost:8080/people", "http://example.com/people",
                "about:blank", "data:text/html,hi" };
        for (String base : bases) {
            for (String address : addresses) {
                assertEquals(dramafinders(address, base), ours(address, base), address + " on " + base);
            }
        }
    }

    private static String ours(String href, String base) {
        try {
            return PlaywrightSession.pathOf(href, base);
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }

    /** Dramafinder's {@code currentPath} on a page whose address is {@code href}, or the exception's type. */
    private static String dramafinders(String href, String base) {
        Page page = (Page) Proxy.newProxyInstance(Page.class.getClassLoader(), new Class<?>[] { Page.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("evaluate") && "() => location.href".equals(args[0])) {
                        return href;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        try {
            return RouteNavigation.currentPath(page, base);
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }
}
