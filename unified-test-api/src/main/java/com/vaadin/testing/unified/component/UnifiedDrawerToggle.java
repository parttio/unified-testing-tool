package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;

/**
 * A {@link DrawerToggle}: the button an AppLayout shows to open and close its drawer, the only one on a narrow
 * Viewport, where the drawer is an overlay. A Wrapper of its own, not {@link UnifiedButton}: a
 * {@code <vaadin-drawer-toggle>} is not a {@code <vaadin-button>}. Find it to check that it is shown, named and
 * reachable, and press it as a user does; {@link UnifiedAppLayout#openDrawer()} opens the drawer whichever way it
 * can. Its accessible name is the web component's own, "Toggle navigation panel", unless the application gives it
 * an {@code aria-label}. Its User Steps:
 *
 * <pre>{@code
 * UnifiedDrawerToggle toggle = page.find(UnifiedDrawerToggle.class).withAccessibleName("Toggle navigation panel");
 * toggle.click();                       // click drawer toggle “Toggle navigation panel”
 * toggle.element().pressKey("Enter");   // press “Enter” on drawer toggle “Toggle navigation panel”
 * }</pre>
 *
 * On Browserless, as in a browser, a click, or Enter or Space pressed on it, opens or closes the drawer of the
 * AppLayout it is in.
 */
@UnifiedComponent(value = DrawerToggle.class, tag = "vaadin-drawer-toggle", kind = "drawer toggle")
public interface UnifiedDrawerToggle extends UnifiedWrapper, CommonFilters<UnifiedDrawerToggle> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedDrawerToggle withTimeout(Duration timeout);

    /**
     * Clicks it as a user does, which opens or closes its layout's drawer; Auto-Wait waits until it is visible and
     * enabled. An opened overlay drawer covers it: close the drawer as a user does, with
     * {@link UnifiedAppLayout#closeDrawer()} or a click in the drawer.
     */
    default void click() { element().click(); }
}
