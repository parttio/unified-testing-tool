package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.internal.nodefeature.ElementPropertyMap;
import com.vaadin.flow.internal.nodefeature.PropertyChangeDeniedException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps an accordion's index and its panels' {@code opened} the same, as {@code <vaadin-accordion>} does in a browser
 * (#864): the accordion opens the panel of its index and closes the others, and a panel the application opens or closes
 * moves the index. What changed is written as the browser sends it, so the application's opened-change listeners run.
 */
final class OpenPanel {
    /** The panel open after the last {@link #sync}, or null: what differs from it is what the application changed. */
    private final AccordionPanel panel;

    private OpenPanel(AccordionPanel panel) {
        this.panel = panel;
    }

    /**
     * Does what the browser does after a response that changed the accordion or its panels.
     *
     * @return whether it wrote anything, so that listeners may have run
     */
    static boolean sync(Accordion accordion) {
        AccordionPanel index = accordion.getOpenedPanel().orElse(null);
        OpenPanel last = ComponentUtil.getData(accordion, OpenPanel.class);
        if (last == null || index != last.panel) {
            return show(accordion, index); // new in the page, or the application moved the index: the index decides
        }
        AccordionPanel open = panels(accordion).stream()
                .filter(p -> p != index && p.isOpened() && p.getElement().isEnabled()) // it ignores a disabled one
                .reduce((first, second) -> second)
                .orElse(index == null || index.isOpened() ? index : null);
        return open != index && show(accordion, open);
    }

    /**
     * Opens the panel, or closes all for null. As with a browser's request, every value is set before a listener runs.
     *
     * @return whether anything changed
     */
    static boolean show(Accordion accordion, AccordionPanel panel) {
        ComponentUtil.setData(accordion, OpenPanel.class, new OpenPanel(panel));
        List<Runnable> listeners = new ArrayList<>();
        Element host = accordion.getElement();
        if (accordion.getOpenedPanel().orElse(null) != panel) {
            listeners.add(fromClient(host, "opened",
                    panel == null ? null : Double.valueOf(host.indexOfChild(panel.getElement()))));
        }
        panels(accordion).stream().filter(p -> p.isOpened() != (p == panel))
                .forEach(p -> listeners.add(fromClient(p.getElement(), "opened", p == panel)));
        listeners.forEach(Runnable::run);
        return !listeners.isEmpty();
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
