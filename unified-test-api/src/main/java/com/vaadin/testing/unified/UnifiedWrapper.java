package com.vaadin.testing.unified;

import java.time.Duration;

/**
 * Base of every wrapper. A wrapper is an interface with default methods over {@link #element()}; the
 * Unified API implements it at runtime. Wrappers are lazy: each call finds the component again.
 */
public interface UnifiedWrapper extends HasEscapeHatch {
    UnifiedElement element();

    /** Returns a view of this wrapper with another timeout for Auto-Wait and assertions. */
    UnifiedWrapper withTimeout(Duration timeout);

    /**
     * Moves the pointer over the component, as a user rests the mouse on it; Auto-Wait. The User Step reads
     * "hover span “Test”". See {@link UnifiedElement#hover()} for what each Testing Tool does.
     */
    default void hover() { element().hover(); }

    /**
     * Double-clicks the component as a user does; Auto-Wait. The User Step reads "double-click …". See
     * {@link UnifiedElement#doubleClick()} for what each Testing Tool does.
     */
    default void doubleClick() { element().doubleClick(); }

    /**
     * Moves focus to the component, as a user does by tabbing to it; Auto-Wait. The User Step reads
     * "focus button “Help”". A Vaadin field takes it on its own input. Check where focus is with
     * {@code assertThat(wrapper).hasFocus()}.
     */
    default void focus() { element().focus(); }

    // getters: immediate, no retry
    default boolean isVisible() { return element().isVisible(); }
    default boolean isEnabled() { return element().isEnabled(); }
}
