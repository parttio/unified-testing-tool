package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;

/**
 * Vaadin's drawer toggle, the button an AppLayout shows to open its drawer on a narrow page. A stopgap: the Unified
 * API has no Wrapper for it (#1140), and {@link com.vaadin.testing.unified.component.UnifiedAppLayout#openDrawer()} opens the
 * drawer without the keyboard. Replace it with the library's once that lands.
 */
@UnifiedComponent(value = com.vaadin.flow.component.applayout.DrawerToggle.class, tag = "vaadin-drawer-toggle", kind = "drawer toggle")
public interface DrawerToggle extends UnifiedWrapper, CommonFilters<DrawerToggle> {

    @Override
    DrawerToggle withTimeout(Duration timeout);

    /** Reaches it with the keyboard and presses Enter, as a keyboard user opens the drawer. */
    default void pressEnter() {
        element().focus();
        element().pressKey("Enter");
    }
}
