package com.vaadin.testing.unified.spi;

/**
 * Optional for the elements of a Testing Tool without rendering, whose {@code getVisibleText()} needs a real browser:
 * the text a user would see in the element, as a browser's {@code innerText} leaves hidden text out, whitespace
 * collapsed and trimmed. The View Diffs read it of a plain container a User Step named (#1162), so that text a step
 * shows by un-hiding a component is a View Change there too. An element that doesn't implement it is read with
 * {@code getVisibleText()}, else {@code getText()}.
 */
public interface ShownText {

    /** The text a user would see in the element, without that of its hidden parts. */
    String shownText();
}
