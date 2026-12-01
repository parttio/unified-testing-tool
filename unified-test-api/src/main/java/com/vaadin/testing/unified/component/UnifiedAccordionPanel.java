package com.vaadin.testing.unified.component;

import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.internal.ElementResolver;
import com.vaadin.testing.unified.internal.LazyElement;
import com.vaadin.testing.unified.internal.LazyScope;
import com.vaadin.testing.unified.internal.Texts;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.spi.DetailsAccess;
import java.time.Duration;
import java.util.List;

/**
 * An {@link AccordionPanel}: one panel of an accordion, a summary that opens its content and closes the accordion's
 * other panels. A Flow {@code AccordionPanel} extends {@code Details}, but a user sees an accordion, and a browser
 * finds it by its own tag, so it is not a {@link UnifiedDetails} (#838). A Scope: {@code panel.find(..)} searches
 * the content.
 *
 * <pre>{@code
 * page.find(UnifiedAccordionPanel.class).withSummaryText("Lodging").open();
 * }</pre>
 */
@UnifiedComponent(AccordionPanel.class)
public interface UnifiedAccordionPanel extends UnifiedWrapper, Scope, CommonFilters<UnifiedAccordionPanel> {

    /** Returns this Wrapper with another timeout for Auto-Wait and assertions. */
    @Override
    UnifiedAccordionPanel withTimeout(Duration timeout);

    /** A panel whose summary is this text, exactly, whitespace normalised as in {@code withText(..)}. */
    default UnifiedAccordionPanel withSummaryText(String text) {
        return where(e -> Texts.reads(e.unwrap(DetailsAccess.class).summaryText(), text));
    }

    // actions (Auto-Wait); clicking the summary, as a user would: opening a panel closes the accordion's open one
    default void open() { if (!isOpen()) { toggle(); } }
    default void close() { if (isOpen()) { toggle(); } }
    default void toggle() { Wrappers.lazyElementOf(this).act("toggle", e -> e.unwrap(DetailsAccess.class).toggle()); }

    // getters (immediate)
    default String getSummaryText() { return element().unwrap(DetailsAccess.class).summaryText(); }
    default boolean isOpen() { return element().unwrap(DetailsAccess.class).isOpen(); }

    /** The content as a Scope, found again on every use. */
    default Scope content() {
        LazyElement panel = Wrappers.lazyElementOf(this);
        return new LazyScope(new LazyElement(new ElementResolver() {
            @Override
            public List<UnifiedElement> resolve() {
                return List.of(panel.concrete().unwrap(DetailsAccess.class).content());
            }

            @Override
            public String describe() {
                return panel.describe() + ".content()";
            }

            @Override
            public com.vaadin.testing.unified.internal.steps.StepTarget userTarget() {
                return com.vaadin.testing.unified.internal.steps.StepTarget.of(panel);
            }
        }, -1, panel.run()));
    }
}
