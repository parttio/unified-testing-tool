package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.internal.nodefeature.ElementPropertyMap;
import com.vaadin.flow.internal.nodefeature.PropertyChangeDeniedException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An accordion as {@code <vaadin-accordion>} keeps it in a browser (#864): it opens the panel of its index and closes
 * the others, and a panel the application opens or closes moves the index. {@link #sync} does what the browser does
 * after a response, and writes it to the server as the browser sends it, so the application's opened-change listeners
 * run. Flow ignores what a browser sends for a disabled component, and a browser doesn't send it again once it is
 * enabled, so the server can keep other values than the browser shows.
 */
final class BrowserlessAccordion {
    /** The panel of the browser's index, or null. */
    private AccordionPanel index;
    /** The panels open in the browser: the index's, and a disabled one the application opened. */
    private final Set<AccordionPanel> open = new HashSet<>();
    /** The server's values the browser has: what differs from them is what the application changed since. */
    private AccordionPanel sentIndex;
    private Set<AccordionPanel> sentOpen = Set.of();
    /** What the browser showed after the last {@link #send}: it sends only what changed since. */
    private AccordionPanel lastIndex;
    private Set<AccordionPanel> lastOpen = Set.of();

    private BrowserlessAccordion() {
    }

    /** Whether a browser shows the panel open. */
    static boolean isOpen(Accordion accordion, AccordionPanel panel) {
        BrowserlessAccordion browser = ComponentUtil.getData(accordion, BrowserlessAccordion.class);
        return browser == null ? indexPanel(accordion) == panel : browser.open.contains(panel);
    }

    /** The accordion left the page: when it comes back, a browser makes a new element for it. */
    static void forget(Accordion accordion) {
        ComponentUtil.setData(accordion, BrowserlessAccordion.class, null);
    }

    /**
     * Does what the browser does after a response that changed the accordion or its panels. Every value is set when
     * it returns, as with a browser's request.
     *
     * @return the application's listeners to run, one for each value that changed
     */
    static List<Runnable> sync(Accordion accordion) {
        BrowserlessAccordion browser = ComponentUtil.getData(accordion, BrowserlessAccordion.class);
        AccordionPanel serverIndex = indexPanel(accordion);
        if (browser == null) {
            browser = new BrowserlessAccordion();
            ComponentUtil.setData(accordion, BrowserlessAccordion.class, browser);
            browser.openOnly(serverIndex);
        } else if (serverIndex != browser.sentIndex) {
            browser.openOnly(serverIndex);
        } else {
            for (AccordionPanel panel : panels(accordion)) {
                if (panel.isOpened() != browser.sentOpen.contains(panel)) {
                    browser.set(panel, panel.isOpened());
                }
            }
        }
        return browser.send(accordion);
    }

    /** Opens or closes the panel, as a click on its summary does; returns the listeners to run, as {@link #sync}. */
    static List<Runnable> toggle(Accordion accordion, AccordionPanel panel) {
        List<Runnable> listeners = new ArrayList<>(sync(accordion));
        BrowserlessAccordion browser = ComponentUtil.getData(accordion, BrowserlessAccordion.class);
        browser.set(panel, !browser.open.contains(panel));
        listeners.addAll(browser.send(accordion));
        return listeners;
    }

    private void openOnly(AccordionPanel panel) {
        index = panel;
        open.clear();
        if (panel != null) {
            open.add(panel);
        }
    }

    /** One panel opened or closed: the accordion follows it, except to a disabled one it opened. */
    private void set(AccordionPanel panel, boolean opened) {
        if (!opened) {
            open.remove(panel);
            if (open.isEmpty()) {
                index = null;
            }
        } else if (panel.getElement().isEnabled()) {
            openOnly(panel);
        } else {
            open.add(panel);
        }
    }

    private List<Runnable> send(Accordion accordion) {
        List<Runnable> listeners = new ArrayList<>();
        Element host = accordion.getElement();
        AccordionPanel serverIndex = indexPanel(accordion);
        boolean indexChanged = index != lastIndex || serverIndex != sentIndex;
        if (serverIndex != index && indexChanged && host.isEnabled()) {
            listeners.add(fromClient(host, "opened",
                    index == null ? null : Double.valueOf(host.indexOfChild(index.getElement()))));
        }
        for (AccordionPanel panel : panels(accordion)) {
            boolean shown = open.contains(panel);
            boolean changed = shown != lastOpen.contains(panel) || panel.isOpened() != sentOpen.contains(panel);
            if (panel.isOpened() != shown && changed && panel.getElement().isEnabled()) {
                listeners.add(fromClient(panel.getElement(), "opened", shown));
            }
        }
        lastIndex = index;
        lastOpen = Set.copyOf(open);
        sentIndex = indexPanel(accordion);
        sentOpen = new HashSet<>(panels(accordion).stream().filter(AccordionPanel::isOpened).toList());
        return listeners;
    }

    private static AccordionPanel indexPanel(Accordion accordion) {
        return accordion.getOpenedPanel().orElse(null);
    }

    private static List<AccordionPanel> panels(Accordion accordion) {
        return accordion.getChildren().filter(AccordionPanel.class::isInstance).map(AccordionPanel.class::cast)
                .toList();
    }

    /**
     * Sets a property as the browser sends it, or on the server when the element doesn't take it from a browser.
     *
     * @return runs the property's listeners
     */
    private static Runnable fromClient(Element element, String property, Serializable value) {
        try {
            return element.getNode().getFeature(ElementPropertyMap.class).deferredUpdateFromClient(property, value);
        } catch (PropertyChangeDeniedException e) {
            if (value instanceof Boolean b) {
                element.setProperty(property, b);
            } else if (value instanceof Double d) {
                element.setProperty(property, d);
            } else {
                element.removeProperty(property);
            }
            return () -> { };
        }
    }
}
