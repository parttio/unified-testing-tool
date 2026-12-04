package com.vaadin.testing.unified.testbench8;

import com.vaadin.testbench.elements.ButtonElement;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testbench.elements.TextFieldElement;
import com.vaadin.testbench.elementsbase.AbstractElement;

/**
 * The Vaadin 8 counterpart of a Flow component, by the Flow tag a Wrapper asks for. Only what the spike's tests use:
 * the reduced set the map talks about. A Flow tag with no Vaadin 8 counterpart finds nothing.
 */
enum Kind {
    TEXT_FIELD("vaadin-text-field", TextFieldElement.class),
    BUTTON("vaadin-button", ButtonElement.class),
    GRID("vaadin-grid", GridElement.class),
    /** Not a component in Vaadin 8: found by its CSS class, not through TestBench's component query. */
    NOTIFICATION("vaadin-notification", null);

    final String flowTag;
    final Class<? extends AbstractElement> element;

    Kind(String flowTag, Class<? extends AbstractElement> element) {
        this.flowTag = flowTag;
        this.element = element;
    }

    static Kind of(String flowTag) {
        for (Kind kind : values()) {
            if (kind.flowTag.equals(flowTag)) {
                return kind;
            }
        }
        return null;
    }
}
