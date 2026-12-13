package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.router.NavigationTrigger;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * One window's history, kept as a browser keeps it, for the browser's Back and Forward on Browserless, which has no
 * browser (#1142, ADR 0046). Each navigation of the window's UIs adds an entry, but one to the location shown, which
 * Flow doesn't push either. An entry remembers whether it began a page load: opening an address
 * ({@code navigate(..)}) does, a link or a button that navigates inside the UI doesn't. Going back from an entry that
 * began a page load, or forward to one, loads the other page anew, in a new UI; otherwise the UI stays, and its router
 * navigates as on a browser's {@code popstate}.
 */
final class BrowserlessHistory {

    private record Entry(Location location, boolean pageLoad) {
    }

    private final List<Entry> entries = new ArrayList<>();
    private int current = -1;
    /** Whether the window is opening an address: its navigation begins a page load. */
    private boolean openingAddress;
    /** Going back or forward: the navigation that brings an entry back adds none. */
    private boolean traversing;

    /** Keeps the navigations of a UI of the window. */
    void listenTo(UI ui) {
        ui.addAfterNavigationListener(e -> navigated(e.getLocation(), e.getLocationChangeEvent().getTrigger()));
    }

    /** Runs a navigation that loads a page, as opening an address does. */
    void openAddress(Runnable navigation) {
        openingAddress = true;
        try {
            navigation.run();
        } finally {
            openingAddress = false;
        }
    }

    private void navigated(Location location, NavigationTrigger trigger) {
        if (traversing || trigger == NavigationTrigger.HISTORY || trigger == NavigationTrigger.REFRESH) {
            return;
        }
        boolean pageLoad = openingAddress;
        openingAddress = false;
        if (current >= 0 && entries.get(current).location().getPathWithQueryParameters()
                .equals(location.getPathWithQueryParameters())) {
            // the location shown: a browser replaces its entry, and a page load begins with it from now on
            entries.set(current, new Entry(location, pageLoad || entries.get(current).pageLoad()));
            return;
        }
        entries.subList(current + 1, entries.size()).clear();
        entries.add(new Entry(location, pageLoad));
        current++;
    }

    /**
     * Goes one entry back and brings it back with {@code show}: its location, and whether it is on another page, to
     * load anew. Nothing when there is no entry before, as a browser does.
     */
    void back(BiConsumer<Location, Boolean> show) {
        move(-1, show);
    }

    /** Goes one entry forward, as {@link #back}. */
    void forward(BiConsumer<Location, Boolean> show) {
        move(1, show);
    }

    private void move(int by, BiConsumer<Location, Boolean> show) {
        int target = current + by;
        if (target < 0 || target >= entries.size()) {
            return;
        }
        boolean otherPage = entries.get(Math.max(current, target)).pageLoad();
        current = target;
        traversing = true;
        try {
            show.accept(entries.get(target).location(), otherPage);
        } finally {
            traversing = false;
        }
    }
}
