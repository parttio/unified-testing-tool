package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.AbstractLogin;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The batched view's lookups, as Playwright's script runs them: what {@code find} finds, in one round trip (#872). */
class PlaywrightViewLookupTest {

    /**
     * A page that only roots Dramafinder's queries: building one and reading its CSS selector makes locators,
     * never a call to the browser.
     */
    private static final Page PAGE = (Page) Proxy.newProxyInstance(Page.class.getClassLoader(),
            new Class<?>[] { Page.class }, (proxy, m, args) -> {
                if (m.getReturnType() == Locator.class) {
                    return inertLocator(proxy);
                }
                throw new UnsupportedOperationException(m.getName());
            });

    private static Locator inertLocator(Object page) {
        return (Locator) Proxy.newProxyInstance(Locator.class.getClassLoader(), new Class<?>[] { Locator.class },
                (proxy, m, args) -> {
                    if (m.getReturnType() == Locator.class) {
                        return proxy;
                    }
                    return switch (m.getName()) {
                        case "page" -> page;
                        case "description" -> null;
                        default -> throw new UnsupportedOperationException(m.getName());
                    };
                });
    }

    private static BrowserQueries.ViewLookup viewLookup(QuerySpec spec) {
        return PlaywrightSession.viewLookup(spec, PAGE);
    }

    private static QuerySpec spec(Class<? extends Component> type, String tag, Filter... filters) {
        return new QuerySpec(type, tag, List.of(filters), null, false);
    }

    @Test
    void aDramafinderTypeIsFoundInTheLightDomByItsElementsSelectorWithTheFiltersCssExpresses() {
        BrowserQueries.ViewLookup lookup = viewLookup(spec(TextField.class, "vaadin-text-field",
                new Filter(Filter.Kind.THEME, null, "small", true)));

        assertEquals("vaadin-text-field[theme~=\"small\"]", lookup.selector());
        assertEquals(false, lookup.pierce());
        assertEquals(BrowserQueries.Inclusion.ALL, lookup.include());
        assertEquals(List.of(), lookup.match().get("filters"));
    }

    @Test
    void anOverlayHostIsIncludedWhileItIsOpenAndANotificationIsFoundByItsOpenCards() {
        BrowserQueries.ViewLookup dialog = viewLookup(spec(Dialog.class, "vaadin-dialog"));
        BrowserQueries.ViewLookup notification = viewLookup(spec(Notification.class,
                "vaadin-notification"));

        assertEquals("vaadin-dialog[opened]", dialog.selector());
        assertEquals(BrowserQueries.Inclusion.OPENED, dialog.include());
        assertEquals("vaadin-notification-card[slot]", notification.selector());
    }

    @Test
    void aTypeOfSeveralTagsIsFoundInEveryShadowRootAsPlaywrightsCssFindsIt() {
        BrowserQueries.ViewLookup login = viewLookup(spec(AbstractLogin.class,
                "vaadin-login-overlay, vaadin-login-form"));

        assertEquals(":is(vaadin-login-overlay,vaadin-login-form)", login.selector());
        assertEquals(true, login.pierce());
        assertEquals(BrowserQueries.Inclusion.FORM_OR_OPENED, login.include());
    }

    @Test
    void aPlainTagLeavesTheFiltersCssCantExpressToTheMatchScript() {
        BrowserQueries.ViewLookup span = viewLookup(spec(Span.class, "span",
                new Filter(Filter.Kind.ATTRIBUTE, "role", null, true)));

        assertEquals("span", span.selector());
        assertEquals(List.of(Map.of("kind", "ATTRIBUTE", "name", "role", "exact", true)),
                ((List<?>) span.match().get("filters")).stream().map(f -> {
                    Map<?, ?> m = new java.util.HashMap<>((Map<?, ?>) f);
                    m.remove("value");
                    return m;
                }).toList());
    }

    @Test
    void aLookupInAScopeOrATemplateOrOfAnyTagIsLeftToFind() {
        com.vaadin.testing.unified.UnifiedElement scope = (com.vaadin.testing.unified.UnifiedElement)
                java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                        new Class<?>[] { com.vaadin.testing.unified.UnifiedElement.class }, (proxy, m, args) -> null);
        assertNull(viewLookup(new QuerySpec(Span.class, "span", List.of(), scope, false)));
        assertNull(viewLookup(new QuerySpec(Span.class, "span", List.of(), scope, true)));
        assertNull(viewLookup(spec(Span.class, "*")));
    }

    @Test
    void aTestIdIsAddedToDramafindersSelectorAsDataTestid() {
        BrowserQueries.ViewLookup lookup = viewLookup(spec(TextField.class, "vaadin-text-field",
                new Filter(Filter.Kind.TEST_ID, null, "name", true), new Filter(Filter.Kind.ID, null, "n", true)));

        assertEquals(":is(vaadin-text-field[id=\"n\"])[data-testid=\"name\"]", lookup.selector());
    }

    @Test
    void aDramafinderTypeWithAFilterDramafinderDoesntWriteInCssIsLeftToFind() {
        assertNull(viewLookup(spec(TextField.class, "vaadin-text-field",
                new Filter(Filter.Kind.ID, null, "n", false))));
    }

    @Test
    void aDramafinderTypesTextIsCheckedByTheMatchScriptAsGetTextReadsIt() {
        // Dramafinder's withText leaves out a prefix or suffix, which getText() reads (#283)
        BrowserQueries.ViewLookup exact = viewLookup(spec(Button.class, "vaadin-button",
                new Filter(Filter.Kind.TEXT, null, "Save1.", true)));
        BrowserQueries.ViewLookup containing = viewLookup(spec(Button.class, "vaadin-button",
                new Filter(Filter.Kind.TEXT, null, "Save", false)));

        assertEquals("vaadin-button", exact.selector());
        assertEquals(List.of(Map.of("kind", "TEXT", "name", "", "value", "Save1.", "exact", true)),
                exact.match().get("filters"));
        assertEquals("vaadin-button", containing.selector());
        assertEquals(List.of(Map.of("kind", "TEXT", "name", "", "value", "Save", "exact", false)),
                containing.match().get("filters"));
    }
}
