package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.AbstractLogin;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The batched view's lookups, as Playwright's script runs them: what {@code find} finds, in one round trip (#872). */
class PlaywrightViewLookupTest {

    private static QuerySpec spec(Class<? extends Component> type, String tag, Filter... filters) {
        return new QuerySpec(type, tag, List.of(filters), null, false);
    }

    @Test
    void aDramafinderTypeIsFoundInTheLightDomByItsElementsSelectorWithTheFiltersCssExpresses() {
        BrowserQueries.ViewLookup lookup = PlaywrightSession.viewLookup(spec(TextField.class, "vaadin-text-field",
                new Filter(Filter.Kind.THEME, null, "small", true)));

        assertEquals(":is(vaadin-text-field)[theme~=\"small\"]", lookup.selector());
        assertEquals(false, lookup.pierce());
        assertEquals(BrowserQueries.Inclusion.ALL, lookup.include());
        assertEquals(List.of(), lookup.match().get("filters"));
    }

    @Test
    void anOverlayHostIsIncludedWhileItIsOpenAndANotificationIsFoundByItsOpenCards() {
        BrowserQueries.ViewLookup dialog = PlaywrightSession.viewLookup(spec(Dialog.class, "vaadin-dialog"));
        BrowserQueries.ViewLookup notification = PlaywrightSession.viewLookup(spec(Notification.class,
                "vaadin-notification"));

        assertEquals("vaadin-dialog[opened]", dialog.selector());
        assertEquals(BrowserQueries.Inclusion.OPENED, dialog.include());
        assertEquals("vaadin-notification-card[slot]", notification.selector());
    }

    @Test
    void aTypeOfSeveralTagsIsFoundInEveryShadowRootAsPlaywrightsCssFindsIt() {
        BrowserQueries.ViewLookup login = PlaywrightSession.viewLookup(spec(AbstractLogin.class,
                "vaadin-login-overlay, vaadin-login-form"));

        assertEquals(":is(vaadin-login-overlay,vaadin-login-form)", login.selector());
        assertEquals(true, login.pierce());
        assertEquals(BrowserQueries.Inclusion.FORM_OR_OPENED, login.include());
    }

    @Test
    void aPlainTagLeavesTheFiltersCssCantExpressToTheMatchScript() {
        BrowserQueries.ViewLookup span = PlaywrightSession.viewLookup(spec(Span.class, "span",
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
        assertNull(PlaywrightSession.viewLookup(new QuerySpec(Span.class, "span", List.of(), scope, false)));
        assertNull(PlaywrightSession.viewLookup(new QuerySpec(Span.class, "span", List.of(), scope, true)));
        assertNull(PlaywrightSession.viewLookup(spec(Span.class, "*")));
    }
}
