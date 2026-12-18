package com.vaadin.testing.unified.spi;

import com.vaadin.testing.unified.UnifiedElement;
import java.util.List;

/**
 * Adapter access to a SideNavItem, reached by the core with {@code element.unwrap(SideNavItemAccess.class)}. Its
 * path is its {@code path} attribute, which the core reads itself.
 */
public interface SideNavItemAccess {

    /** The item's own text ({@code new SideNavItem("Users", ..)}), whitespace collapsed: not its child items'. */
    String label();

    /** The labels of its child items, in order. */
    List<String> items();

    /**
     * Whether it is the page the user is on: its path, or one of its path aliases, matches the page's location, as
     * the web component's {@code current} says in a browser.
     */
    boolean isCurrent();

    /** Whether its child items are shown. */
    boolean isExpanded();

    /**
     * What a user sees of it, as the Findable View and View Diffs print it: whether it is current, whether it has
     * child items, and whether they are shown. One read where the Testing Tool reads all of it at once; by default,
     * {@link #isCurrent()}, {@link #items()} and {@link #isExpanded()}.
     */
    default Shown shown() {
        return new Shown(isCurrent(), !items().isEmpty(), isExpanded());
    }

    /** {@link #shown()}: whether the item is current, has child items, and shows them. */
    record Shown(boolean current, boolean hasItems, boolean expanded) {}

    /** Whether it is inside an item whose child items aren't shown, so a user expands that item first. */
    boolean inCollapsedItem();

    /** Expands the collapsed items it is inside, outermost first, as a user does by clicking their toggles. */
    void expandParents();

    /**
     * Clicks its toggle button, as a user would: shows or hides its child items. The web component stops the toggle
     * button's click, so no listener on the item or its ancestors hears it.
     */
    void toggle();

    /**
     * What a user's click on the item lands on: the item's own {@code <a>} in a browser. The core follows it as a
     * link for an item with a path; a Testing Tool without a browser gives an element that follows the item's path
     * through {@link LinkAccess}. An item without a path isn't followed: the core clicks this element, and the click
     * bubbles to the item's ancestors, then toggles the item, as the web component does (#1177).
     */
    UnifiedElement link();
}
