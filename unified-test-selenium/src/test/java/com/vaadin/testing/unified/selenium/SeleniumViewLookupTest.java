package com.vaadin.testing.unified.selenium;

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
import org.junit.jupiter.api.Test;

/** The batched view's lookups, as Selenium's script runs them: what {@code find} finds, in one round trip (#872). */
class SeleniumViewLookupTest {

    private static QuerySpec spec(Class<? extends Component> type, String tag, Filter... filters) {
        return new QuerySpec(type, tag, List.of(filters), null, false);
    }

    @Test
    void aTypeIsFoundByItsTagAndTheFiltersCssExpressesOutsideClosedOverlayHosts() {
        BrowserQueries.ViewLookup lookup = SeleniumSession.viewLookup(spec(TextField.class, "vaadin-text-field",
                new Filter(Filter.Kind.THEME, null, "small", true)));

        assertEquals("vaadin-text-field[theme~=\"small\"]", lookup.selector());
        assertEquals(false, lookup.pierce());
        assertEquals(true, List.of(lookup.outsideClosedOverlays().split(",")).contains("vaadin-dialog"));
        assertEquals(BrowserQueries.Inclusion.ALL, lookup.include());
        // nothing left for the match script, which Selenium then doesn't run
        assertNull(lookup.match());
    }

    @Test
    void anOverlayHostIsIncludedWhileItIsOpenAndANotificationIsReadOnItsCard() {
        assertEquals(BrowserQueries.Inclusion.OPENED,
                SeleniumSession.viewLookup(spec(Dialog.class, "vaadin-dialog")).include());
        assertEquals(BrowserQueries.Inclusion.FORM_OR_OPENED, SeleniumSession.viewLookup(spec(AbstractLogin.class,
                "vaadin-login-overlay, vaadin-login-form")).include());
        BrowserQueries.ViewLookup notification = SeleniumSession.viewLookup(spec(Notification.class,
                "vaadin-notification"));
        assertEquals("vaadin-notification", notification.selector());
        assertEquals("_card", notification.content());
    }

    @Test
    void theFiltersCssCantExpressAreLeftToTheMatchScriptWithoutOverlayHosts() {
        BrowserQueries.ViewLookup span = SeleniumSession.viewLookup(spec(Span.class, "span",
                new Filter(Filter.Kind.ATTRIBUTE, "role", null, true)));

        assertEquals("span", span.selector());
        assertEquals(1, ((List<?>) span.match().get("filters")).size());
        assertEquals("", span.match().get("overlayHosts"));
    }
}
