package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.dom.Element;
import com.vaadin.flow.dom.ShadowRoot;
import org.junit.jupiter.api.Test;

/** The page's order on Browserless: the server-side elements' (#1136). */
class BrowserlessOrderTest {

    private final Element filter = new Element("p");
    private final Element todo = new Element("li");
    private final Element todos = new Element("ul").appendChild(todo);
    private final Element page = new Element("main").appendChild(filter, todos);

    @Test
    void anElementEarlierInTheTreeIsBeforeOneLaterAndItsChildren() {
        assertTrue(BrowserlessOrder.isBefore(filter, todos));
        assertTrue(BrowserlessOrder.isBefore(filter, todo));
        assertFalse(BrowserlessOrder.isBefore(todos, filter));
        assertFalse(BrowserlessOrder.isBefore(todo, filter));
    }

    @Test
    void neitherIsBeforeWhenOneIsInsideTheOtherOrTheyAreTheSame() {
        assertFalse(BrowserlessOrder.isBefore(todos, todo));
        assertFalse(BrowserlessOrder.isBefore(todo, todos));
        assertFalse(BrowserlessOrder.isBefore(filter, filter));
    }

    @Test
    void elementsInDifferentTreesAreInNoOrder() {
        Element elsewhere = new Element("div");

        assertFalse(BrowserlessOrder.isBefore(filter, elsewhere));
        assertFalse(BrowserlessOrder.isBefore(elsewhere, filter));
    }

    @Test
    void aVirtualChildComesAfterItsParentsChildren() {
        Element overlay = new Element("vaadin-dialog");
        Element later = new Element("div");
        page.appendVirtualChild(overlay, later);

        assertTrue(BrowserlessOrder.isBefore(todo, overlay));
        assertFalse(BrowserlessOrder.isBefore(overlay, todos));
        // in the order they were attached
        assertTrue(BrowserlessOrder.isBefore(overlay, later));
        assertFalse(BrowserlessOrder.isBefore(later, overlay));
    }

    @Test
    void aHostsShadowRootComesBeforeItsLightChildren() {
        Element host = new Element("div");
        Element light = new Element("span");
        host.appendChild(light);
        ShadowRoot shadow = host.attachShadow();
        Element part = new Element("button");
        shadow.appendChild(part);

        assertTrue(BrowserlessOrder.isBefore(part, light));
        assertFalse(BrowserlessOrder.isBefore(light, part));
    }
}
