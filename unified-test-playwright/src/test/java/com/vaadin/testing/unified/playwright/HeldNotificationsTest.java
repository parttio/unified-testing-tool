package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.spi.HeldNotifications;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The scripts that keep a held Replay's notifications open (#890), in a real Chromium, on a stand-in
 * {@code <vaadin-notification>} whose timer works as {@code @vaadin/notification}'s {@code _durationChanged(duration,
 * opened)} does: while open, a change of either clears the timer and, for a duration above 0, starts a new one.
 */
class HeldNotificationsTest {

    static final String STAND_IN = """
            <script>
              customElements.define('vaadin-notification', class extends HTMLElement {
                constructor() { super(); this._duration = 5000; this._opened = false; }
                get duration() { return this._duration; }
                set duration(v) { this._duration = v; this._durationChanged(); }
                get opened() { return this._opened; }
                set opened(v) { this._opened = v; this._durationChanged(); }
                _durationChanged() {
                  if (this._opened) {
                    clearTimeout(this._timer);
                    if (this._duration > 0) { this._timer = setTimeout(() => this.opened = false, this._duration); }
                  }
                }
              });
            </script>
            """;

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
        page.setContent("<!doctype html><html><body>" + STAND_IN + "<vaadin-notification id='n'></vaadin-notification>"
                + "</body></html>");
    }

    @AfterEach
    void closePage() {
        page.close();
    }

    /** Opens the notification with the given duration, as Flow does: the duration first. */
    private void openWith(int duration) {
        page.evaluate("d => { const n = document.getElementById('n'); n.duration = d; n.opened = true; }", duration);
    }

    private Object read(String property) {
        return page.evaluate("p => document.getElementById('n')[p]", property);
    }

    @Test
    void keptOpenPastItsDurationThenClosesAWholeDurationAfterItIsLetGo() {
        openWith(200);
        page.evaluate(HeldNotifications.KEEP_OPEN);
        page.waitForTimeout(500);
        assertEquals(true, read("opened"), "held: still open after its duration");

        page.evaluate(HeldNotifications.LET_CLOSE);
        assertEquals(200, read("duration"));
        assertEquals(true, read("opened"), "let go: a whole duration from now");
        page.waitForTimeout(500);
        assertEquals(false, read("opened"));
    }

    @Test
    void aNotificationWithNoAutoCloseIsLeftAlone() {
        openWith(0);
        page.evaluate(HeldNotifications.KEEP_OPEN);
        page.evaluate(HeldNotifications.LET_CLOSE);
        assertEquals(0, read("duration"));
        assertEquals(true, read("opened"));

        openWith(-1);
        page.evaluate(HeldNotifications.KEEP_OPEN);
        page.evaluate(HeldNotifications.LET_CLOSE);
        assertEquals(-1, read("duration"));
        assertEquals(true, read("opened"));
    }

    @Test
    void oneClosedWhileHeldStaysClosedWithItsDurationBack() {
        openWith(200);
        page.evaluate(HeldNotifications.KEEP_OPEN);
        page.evaluate("() => document.getElementById('n').opened = false");
        page.evaluate(HeldNotifications.LET_CLOSE);
        assertEquals(false, read("opened"));
        assertEquals(200, read("duration"), "opened again by the application, it closes itself as before");
    }

    @Test
    void oneTakenOutOfThePageWhileHeldGetsItsDurationBack() {
        openWith(200);
        page.evaluate("() => window.taken = document.getElementById('n')");
        page.evaluate(HeldNotifications.KEEP_OPEN);
        page.evaluate("() => { window.taken.opened = false; window.taken.remove(); }");
        page.evaluate(HeldNotifications.LET_CLOSE);
        assertEquals(200, page.evaluate("() => window.taken.duration"));
    }

    @Test
    void aClosedNotificationIsNotTouched() {
        page.evaluate(HeldNotifications.KEEP_OPEN);
        assertEquals(5000, read("duration"));
        page.evaluate(HeldNotifications.LET_CLOSE);
        assertEquals(5000, read("duration"));
    }
}
