package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.spi.HandActions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The script that counts a person's hand actions in a Replay taken over (#937), in a real Chromium: it counts presses,
 * keys, typing and scrolling, never stops the application's own listeners, and starts again after a reload.
 */
class HandActionsTest {

    static Playwright playwright;
    static Browser browser;
    Page page;

    @BeforeAll
    static void launch() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void close() {
        playwright.close();
    }

    @BeforeEach
    void open() {
        page = browser.newPage();
        // a URL, not set content: a reload loads it again
        page.navigate("data:text/html," + java.net.URLEncoder.encode("<!doctype html><html><body style='height:3000px'>"
                + "<button id='b' onclick='window.clicks = (window.clicks || 0) + 1'>Save</button>"
                + "<input id='name'></body></html>", java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20"));
    }

    @AfterEach
    void closePage() {
        page.close();
    }

    private int count() {
        return ((Number) page.evaluate(HandActions.COUNT)).intValue();
    }

    @Test
    void theFirstCountIsZeroThenEachHandActionCountsOnce() {
        assertEquals(0, count(), "nothing before it started counting");

        page.click("#b");                   // one press
        assertEquals(1, count());
        assertEquals(0, count(), "counted from zero again");

        page.click("#name");                // one press
        page.keyboard().type("Al");         // two keys, two inputs
        assertEquals(5, count());
        assertEquals(1, page.evaluate("() => window.clicks"), "the application's own listener still ran");
    }

    @Test
    void movingThePointerIsNoHandActionButScrollingIs() {
        count();
        page.mouse().move(10, 10);
        page.mouse().move(50, 60);
        assertEquals(0, count());

        page.mouse().wheel(0, 200);
        page.waitForFunction("() => window.scrollY > 0");
        assertEquals(1, count());
    }

    @Test
    void afterAReloadItCountsAgainFromTheNextLook() {
        count();
        page.reload();
        assertEquals(0, count(), "the listeners went with the page: they are put back");
        page.click("#b");
        assertEquals(1, count());
    }
}
