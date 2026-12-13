package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.testing.unified.spi.AppLayoutAccess;
import java.util.Set;

/**
 * AppLayout on Browserless (#493): the drawer's state as the server has it. Whether the drawer is an overlay is
 * decided by the browser from the layout, so Browserless has no answer.
 */
final class BrowserlessAppLayout {
    private BrowserlessAppLayout() {}

    private static boolean isOrHoldsToggle(com.vaadin.flow.dom.Element element) {
        return element.getComponent().filter(DrawerToggle.class::isInstance).isPresent()
                || element.getChildren().anyMatch(BrowserlessAppLayout::isOrHoldsToggle);
    }

    /** The keys that press a focused button in a browser, as a click does. */
    private static final Set<String> PRESSING_KEYS = Set.of("Enter", " ", "Space");

    /**
     * A DrawerToggle pressed as a user does (#1140): in a browser its click, or Enter or Space on it, is a button's
     * click, which the server hears, and asks the AppLayout it is in to open or close its drawer, which the browser
     * then tells the server. Here the server hears the click, then is told the drawer's new state directly.
     */
    static final BrowserlessComponents.Support TOGGLE = new BrowserlessComponents.Support() {
        @Override
        public boolean click(Component component, BrowserlessSession session) {
            session.act(component, () -> {
                press(component, session.window());
                session.window().roundTrip();
            });
            return true;
        }

        @Override
        public boolean pressKey(Component component, String key, BrowserlessUIContext window) {
            if (!PRESSING_KEYS.contains(key)) {
                return false;
            }
            BrowserlessKeys.press(component, key); // the keydown bubbles, as in a browser, then presses the button
            press(component, window);
            return true;
        }
    };

    /** The toggle's click, with its tester's usability checks, then its layout's drawer opened or closed. */
    private static void press(Component toggle, BrowserlessUIContext window) {
        BrowserlessComponents.invoke(window.test(toggle), "click");
        toggle.getParent().ifPresent(BrowserlessAppLayout::toggleEnclosing);
    }

    /** The drawer of the AppLayout the component is in, opened or closed; none, nothing, as in a browser. */
    private static void toggleEnclosing(Component c) {
        if (c instanceof AppLayout layout) {
            flip(layout);
        } else {
            c.getParent().ifPresent(BrowserlessAppLayout::toggleEnclosing);
        }
    }

    record Access(BrowserlessSession session, AppLayout layout) implements AppLayoutAccess {
        @Override
        public boolean drawerOpened() {
            return layout.isDrawerOpened();
        }

        /**
         * The DrawerToggle's click is handled in the browser, which then tells the server; here the server is told
         * directly, as long as the layout has a DrawerToggle for a user to click.
         */
        @Override
        public void toggleDrawer() {
            boolean hasToggle = layout.getElement().getChildren().anyMatch(BrowserlessAppLayout::isOrHoldsToggle);
            if (!hasToggle) {
                throw new IllegalStateException("The app layout has no DrawerToggle to open or close its drawer with");
            }
            flip(layout);
        }
    }

    /** The drawer opened when closed, closed when opened. */
    private static void flip(AppLayout layout) {
        layout.setDrawerOpened(!layout.isDrawerOpened());
    }
}
