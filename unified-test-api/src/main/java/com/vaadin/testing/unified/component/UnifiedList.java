package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;
import java.util.List;

/**
 * A list, {@code <ol>} or {@code <ul>}: Flow's {@code OrderedList} or {@code UnorderedList}, or any other list,
 * found by its accessible name, id or test id. A Scope: its items are {@link UnifiedListItem}s found inside it.
 *
 * <pre>{@code
 * UnifiedList todos = page.find(UnifiedList.class).withAccessibleName("To-dos");
 * todos.find(UnifiedListItem.class).withTextContaining("Pay").click();
 * }</pre>
 */
@UnifiedComponent(value = Component.class, tag = "ol, ul", kind = "list")
public interface UnifiedList extends UnifiedWrapper, Scope, CommonFilters<UnifiedList> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedList withTimeout(Duration timeout);

    // getters (immediate)
    /** Whether it is numbered, an {@code <ol>}. */
    default boolean isOrdered() { return "ol".equalsIgnoreCase(element().getTag()); }

    /** The text of each of its own items, in order; not the items of a list inside one. */
    default List<String> getItems() {
        return element().findChildren("li").stream().map(UnifiedElement::getText).toList();
    }
}
