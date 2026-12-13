package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;

/**
 * An item of a list, {@code <li>}: Flow's {@code ListItem}, or any other {@code <li>}, found by its text. A Scope, to
 * find the link or button in it; find it in its {@link UnifiedList} when the page has several.
 */
@UnifiedComponent(value = Component.class, tag = "li", kind = "list item")
public interface UnifiedListItem extends UnifiedWrapper, Scope, CommonFilters<UnifiedListItem>,
        TextFilter<UnifiedListItem> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedListItem withTimeout(Duration timeout);

    /** Clicks it as a user does, for a click listener ({@code addClickListener}); Auto-Wait. */
    default void click() { element().click(); }

    /** {@link com.vaadin.testing.unified.UnifiedElement#getText()}: the DOM text, the same on every tool. */
    default String getText() { return element().getText(); }
}
