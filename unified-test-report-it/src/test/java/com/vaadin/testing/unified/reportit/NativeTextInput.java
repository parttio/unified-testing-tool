package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.html.Input;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.PlaceholderFilter;
import java.time.Duration;

/**
 * A plain {@code <input>}, such as the report's lookup field in a held Replay. A stopgap: the Unified API has no
 * Wrapper for a native input yet (#1128). Replace it with the library's once that lands.
 */
@UnifiedComponent(value = Input.class, tag = "input", kind = "text input")
public interface NativeTextInput extends UnifiedWrapper, CommonFilters<NativeTextInput>,
        PlaceholderFilter<NativeTextInput> {

    @Override
    NativeTextInput withTimeout(Duration timeout);

    default void setValue(String value) {
        element().setValueAsUser(value);
    }
}
