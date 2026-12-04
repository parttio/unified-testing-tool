package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.DetailsAccess;
import org.openqa.selenium.WebElement;

/**
 * One panel of a Vaadin 8 {@code Accordion}: its caption as the summary, opened by a click on it. A Vaadin 8
 * Accordion always has one panel open, and a click on the open one's caption leaves it open: closing a panel but by
 * opening another is not supported.
 */
final class Vaadin8AccordionPanel implements DetailsAccess {

    private final Vaadin8Element panel;

    Vaadin8AccordionPanel(Vaadin8Element panel) {
        this.panel = panel;
    }

    private WebElement child(String className) {
        Object part = panel.script("return [...arguments[0].children]"
                + ".find(c => c.classList.contains(arguments[1])) || null;", className);
        if (!(part instanceof WebElement element)) {
            throw new IllegalStateException("The accordion panel has no " + className);
        }
        return element;
    }

    @Override
    public String summaryText() {
        Object text = panel.script("const c = [...arguments[0].children]"
                + ".find(c => c.classList.contains('v-accordion-item-caption'));"
                + " return c ? c.textContent.replace(/\\s+/g, ' ').trim() : '';");
        return text == null ? "" : (String) text;
    }

    @Override
    public boolean isOpen() {
        return String.valueOf(panel.element().getAttribute("class")).contains("v-accordion-item-open");
    }

    @Override
    public void toggle() {
        if (isOpen()) {
            throw new NotSupportedOnVaadin8("Closing an accordion panel", "a Vaadin 8 Accordion always has one"
                    + " panel open: a user closes it by opening another one, open() on that one");
        }
        WebElement caption = child("v-accordion-item-caption");
        panel.acting(caption::click);
    }

    @Override
    public UnifiedElement content() {
        return panel.part(child("v-accordion-item-content"));
    }
}
