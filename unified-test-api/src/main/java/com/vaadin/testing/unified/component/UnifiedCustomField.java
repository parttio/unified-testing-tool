package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.LabelFilter;
import java.time.Duration;

/**
 * A {@link CustomField}: an application's own field built from other fields. {@code withLabel(..)} matches the
 * custom field's own label or, when it has none, that of the one field inside it. A Scope:
 * {@code customField.find(..)} searches the fields inside it, which often have no label of their own:
 *
 * <pre>{@code
 * page.find(UnifiedCustomField.class).withLabel("Date of report")
 *         .find(UnifiedDatePicker.class).setValue(LocalDate.of(2026, 11, 23));
 * }</pre>
 * Its value is set through the fields inside it.
 */
@UnifiedComponent(CustomField.class)
public interface UnifiedCustomField extends UnifiedField, Scope,
        CommonFilters<UnifiedCustomField>, LabelFilter<UnifiedCustomField> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedCustomField withTimeout(Duration timeout);
}
