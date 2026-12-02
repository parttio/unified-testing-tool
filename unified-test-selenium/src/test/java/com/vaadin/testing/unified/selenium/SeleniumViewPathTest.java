package com.vaadin.testing.unified.selenium;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * The path {@code currentPath} reads from the browser's current URL, which the batched view reads from the
 * {@code location.href} its one script returns (#880).
 */
class SeleniumViewPathTest {

    @Test
    void thePathIsTheAddresssPathBelowTheBaseUrlWithoutSlashesOrQuery() {
        assertEquals("", SeleniumSession.pathOf("http://localhost:8080/", "http://localhost:8080"));
        assertEquals("people", SeleniumSession.pathOf("http://localhost:8080/people", "http://localhost:8080/"));
        assertEquals("people", SeleniumSession.pathOf("http://localhost:8080/people/?q=a%20b#top",
                "http://localhost:8080"));
        assertEquals("orders/42/edit", SeleniumSession.pathOf("http://localhost:8080/orders/42/edit",
                "http://localhost:8080"));
        assertEquals("café", SeleniumSession.pathOf("http://localhost:8080/caf%C3%A9", "http://localhost:8080"));
    }

    @Test
    void underAContextPathThePathIsBelowIt() {
        assertEquals("people", SeleniumSession.pathOf("http://localhost:8080/app/people?q=1",
                "http://localhost:8080/app"));
        assertEquals("", SeleniumSession.pathOf("http://localhost:8080/app/", "http://localhost:8080/app"));
        assertEquals("people", SeleniumSession.pathOf("http://localhost:8080/app/people",
                "http://localhost:8080/app/"));
    }

    @Test
    void anAddressWithoutAPathCantBeRead() {
        assertThrows(RuntimeException.class, () -> SeleniumSession.pathOf("about:blank", "http://localhost:8080"));
    }
}
