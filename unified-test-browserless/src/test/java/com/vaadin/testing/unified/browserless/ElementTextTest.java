package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.junit.jupiter.api.Test;

/** The text a user sees leaves out the content of a closed panel, as a browser's innerText does (#864). */
class ElementTextTest {

    @Test
    void leavesOutTheContentOfAClosedDetails() {
        Details details = new Details("Advanced", new Span("CC-7"));
        assertEquals("Advanced", shown(details));

        details.setOpened(true);
        assertEquals("CC-7 Advanced", shown(details));
    }

    @Test
    void leavesOutTheContentOfADetailsInAComposite() {
        assertEquals("Advanced", shown(new AdvancedPanel()));
    }

    @Test
    void showsOnlyTheContentOfTheAccordionsOpenPanel() {
        Accordion trip = new Accordion();
        trip.add("Travel", new Span("Rome"));
        trip.add("Lodging", new Span("Grand"));
        assertEquals("Rome Travel Lodging", shown(trip));

        trip.open(1);
        assertEquals("Travel Grand Lodging", shown(trip));

        trip.close();
        assertEquals("Travel Lodging", shown(trip));
    }

    private static String shown(Component component) {
        return ElementText.shown(new Div(component).getElement()).strip().replaceAll("\\s+", " ");
    }

    static class AdvancedPanel extends Composite<Details> {
        @Override
        protected Details initContent() {
            return new Details("Advanced", new Span("CC-7"));
        }
    }
}
