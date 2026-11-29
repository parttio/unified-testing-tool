package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.internal.BasicUtilsKt;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.customfield.CustomField;
import java.util.Optional;

/**
 * What a browser does for the CustomFields around a field whose value the user changed (#693): the field's
 * {@code change} reaches {@code vaadin-custom-field}, which fires a {@code change} of its own, and Flow's
 * CustomField takes its value from its fields on that event. Browserless has no client to do it.
 */
final class BrowserlessCustomFields {
    private BrowserlessCustomFields() {}

    /** Fires {@code change} on each CustomField around the component, the innermost first, as it bubbles. */
    static void changed(Component component) {
        for (Optional<Component> c = component.getParent(); c.isPresent(); c = c.get().getParent()) {
            if (c.get() instanceof CustomField<?> customField) {
                BasicUtilsKt._fireDomEvent(customField, "change");
            }
        }
    }
}
