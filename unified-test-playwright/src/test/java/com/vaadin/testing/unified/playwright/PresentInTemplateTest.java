package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.internal.BrowserQueries;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link BrowserQueries#PRESENT_IN_TEMPLATE} in a real Chromium: which lookups inside a Template the View Diffs'
 * view runs at all. It may say yes for a lookup that then finds nothing, never no for one that finds something
 * where {@link BrowserQueries#IN_TEMPLATE} searches: the Template's own shadow root and its light DOM.
 */
class PresentInTemplateTest {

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
        // a Template with a button in its shadow root, a span in its light DOM, and a nested Template whose own
        // shadow root holds an input: the outer Template's lookups don't enter it
        page.setContent("""
                <my-view id="view"><span>light</span><my-inner></my-inner></my-view>
                <vaadin-text-field></vaadin-text-field>
                <script>
                  customElements.define('my-inner', class extends HTMLElement {
                    constructor() { super(); this.attachShadow({mode: 'open'}).innerHTML = '<input id="deep">'; }
                  });
                  customElements.define('my-view', class extends HTMLElement {
                    constructor() {
                      super();
                      this.attachShadow({mode: 'open'}).innerHTML =
                          '<div id="form"><button>Save</button></div><slot></slot>';
                    }
                  });
                </script>""");
    }

    @AfterEach
    void closePage() {
        page.close();
    }

    private Object present(String template, String... selectors) {
        return page.locator(template).evaluateAll(BrowserQueries.PRESENT_IN_TEMPLATE, List.of(selectors));
    }

    @Test
    void whatTheTemplatesShadowRootOrLightDomHoldsIsPresent() {
        assertEquals(List.of(true, true, true), present("my-view", "button", "span", "my-inner"));
    }

    @Test
    void whatIsOutsideTheTemplateOrInsideANestedOneIsNot() {
        assertEquals(List.of(false, false, false), present("my-view", "vaadin-text-field", "input", "vaadin-grid"));
    }

    @Test
    void anAttributeTheLookupWantsIsAskedWithItsTag() {
        assertEquals(List.of(true, false), present("my-view", "div[id]", "button[role]"));
    }

    @Test
    void aSelectorThePageCantParseIsPresentSoItsLookupRunsAndSaysWhy() {
        assertEquals(List.of(true), present("my-view", "button[["));
    }

    @Test
    void noAnswerUnlessTheTemplateIsOneElement() {
        assertNull(present("no-such-template", "button"));
    }
}
