package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.internal.BasicUtilsKt;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.internal.JacksonUtils;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.node.ObjectNode;

/**
 * The pointer on Browserless (#1137). There is no mouse, so a hover and a double-click fire the DOM events a
 * browser's pointer would, at the application's own listeners ({@code addEventListener("mouseenter", ..)},
 * {@code addDoubleClickListener}). Only {@link #hover} moves this pointer; a click doesn't.
 */
final class BrowserlessPointer {

    /** Where the pointer rests: the component hovered last, or null. */
    private Component hovered;

    /**
     * Moves the pointer onto {@code target}, as a browser fires it: {@code mouseout} on the component it leaves
     * (bubbling) and {@code mouseleave} on each of its ancestors the pointer is no longer in, then {@code mouseover}
     * on the target (bubbling) and {@code mouseenter} on each of its ancestors the pointer wasn't in, outermost first.
     * A component that has left the page meanwhile hears nothing.
     */
    void hover(Component target) {
        Component from = hovered != null && hovered.getUI().isPresent() ? hovered : null;
        hovered = target;
        if (from == target) {
            return;
        }
        List<Component> left = from == null ? List.of() : path(from);
        List<Component> entered = path(target);
        for (Component c : left) {
            BasicUtilsKt._fireDomEvent(c, "mouseout");
        }
        for (Component c : left) {
            if (!entered.contains(c)) {
                BasicUtilsKt._fireDomEvent(c, "mouseleave");
            }
        }
        for (Component c : entered) {
            BasicUtilsKt._fireDomEvent(c, "mouseover");
        }
        for (int i = entered.size() - 1; i >= 0; i--) {
            if (!left.contains(entered.get(i))) {
                BasicUtilsKt._fireDomEvent(entered.get(i), "mouseenter");
            }
        }
    }

    /**
     * A double-click's events, bubbling, as a browser fires them: a {@code click} whose {@code detail} is 1, one
     * whose {@code detail} is 2, then a {@code dblclick}. Flow's click-count filters ({@code addSingleClickListener},
     * {@code addDoubleClickListener}) are evaluated here, as the browser would for Flow.
     */
    static void doubleClick(Component target) {
        for (Component c : path(target)) {
            BasicUtilsKt._fireDomEvent(c, "click", clickData(1));
        }
        for (Component c : path(target)) {
            BasicUtilsKt._fireDomEvent(c, "click", clickData(2));
        }
        for (Component c : path(target)) {
            BasicUtilsKt._fireDomEvent(c, "dblclick", clickData(2));
        }
    }

    private static ObjectNode clickData(int detail) {
        ObjectNode data = JacksonUtils.createObjectNode();
        data.put("event.detail", detail);
        // the filters of ClickNotifier, which a browser evaluates and sends with the event
        data.put("event.detail <= 1", detail <= 1);
        data.put("event.detail == 2", detail == 2);
        return data;
    }

    /** The component and its ancestors, innermost first: the way an event bubbles. */
    private static List<Component> path(Component target) {
        List<Component> path = new ArrayList<>();
        for (Component c = target; c != null; c = c.getParent().orElse(null)) {
            path.add(c);
        }
        return path;
    }
}
