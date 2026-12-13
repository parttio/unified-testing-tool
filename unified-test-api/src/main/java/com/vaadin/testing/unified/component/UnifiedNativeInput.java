package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Input;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.LabelFilter;
import com.vaadin.testing.unified.query.PlaceholderFilter;
import java.time.Duration;

/**
 * A plain {@code <input>} a user types text into: Flow's {@link Input}, or any other {@code <input>} but a checkbox,
 * radio button, file, range, color, password, hidden or button one. Found by its accessible name, its label (the
 * {@code <label>}s around it or {@code for} its id) or its placeholder. A Wrapper of its own, not
 * {@link UnifiedTextField}, which is a {@code <vaadin-text-field>} with a helper text and validation that a plain
 * input doesn't have (ADR 0050). Its User Steps read as a text field's:
 *
 * <pre>{@code
 * page.find(UnifiedNativeInput.class).withLabel("City").setValue("Turku");   // fill text field “City” with “Turku”
 * }</pre>
 *
 * A password {@code <input>} is left out, so that what is typed into it never reaches the reports in clear; so is
 * the {@code <input slot="input">} a Vaadin field renders for itself. A {@code type} is compared as written, in lower
 * case as Flow's {@code Input.setType(..)} writes it.
 */
@UnifiedComponent(value = Component.class, tag = "input", kind = "text field",
        selector = ":not([type=\"checkbox\"]):not([type=\"radio\"]):not([type=\"file\"]):not([type=\"range\"])"
                + ":not([type=\"color\"]):not([type=\"password\"]):not([type=\"hidden\"]):not([type=\"submit\"])"
                + ":not([type=\"reset\"]):not([type=\"button\"]):not([type=\"image\"])"
                // a Vaadin field's own input, in its light DOM in a browser and not on Browserless
                + ":not([slot=\"input\"])")
public interface UnifiedNativeInput extends UnifiedWrapper, CommonFilters<UnifiedNativeInput>,
        LabelFilter<UnifiedNativeInput>, PlaceholderFilter<UnifiedNativeInput> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedNativeInput withTimeout(Duration timeout);

    // actions (Auto-Wait)
    /** Types the value as a user would, replacing what the input holds: its {@code input} and {@code change} events. */
    default void setValue(String value) { element().setValueAsUser(value); }

    /** Empties the input as a user would. */
    default void clear() { element().setValueAsUser(""); }

    // getters (immediate)
    /** The text it holds, its {@code value}: the empty string when empty. */
    default String getValue() {
        String value = element().getProperty("value");
        return value == null ? "" : value;
    }

    /** Its {@code placeholder}, or null. */
    default String getPlaceholder() { return element().getAttribute("placeholder"); }

    /** Its {@code type} attribute, such as {@code "email"}, or null for a plain text input. */
    default String getType() { return element().getAttribute("type"); }
}
