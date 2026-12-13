package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;

/**
 * A plain {@code <button>}: a {@link NativeButton}, or any other {@code <button>}, found by its text or accessible
 * name. A Wrapper of its own, not {@link UnifiedButton}, which is a {@code <vaadin-button>} with a prefix, a suffix
 * and a theme that a plain button doesn't have (ADR 0043). Its User Steps read as any button's:
 *
 * <pre>{@code
 * page.find(UnifiedNativeButton.class).withText("Recheck now").click();   // click button “Recheck now”
 * }</pre>
 */
@UnifiedComponent(value = Component.class, tag = "button", kind = "button")
public interface UnifiedNativeButton extends UnifiedWrapper, CommonFilters<UnifiedNativeButton>,
        TextFilter<UnifiedNativeButton> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedNativeButton withTimeout(Duration timeout);

    /** Clicks it as a user does; Auto-Wait waits until it is visible and enabled. */
    default void click() { element().click(); }

    /** {@link com.vaadin.testing.unified.UnifiedElement#getText()}: the DOM text, the same on every tool. */
    default String getText() { return element().getText(); }
}
