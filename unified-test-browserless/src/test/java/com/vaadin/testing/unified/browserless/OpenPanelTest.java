package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.html.Span;
import org.junit.jupiter.api.Test;

/** Which panel of an accordion is open, when the application changes it, is what a browser shows (#864). */
class OpenPanelTest {

    private final Accordion trip = new Accordion();
    private final AccordionPanel travel = trip.add("Travel", new Span("Rome"));
    private final AccordionPanel lodging = trip.add("Lodging", new Span("Grand"));

    @Test
    void theAccordionsPanelIsOpenWhateverAPanelSaysWhileTheViewIsBuilt() {
        lodging.setOpened(true);

        assertSame(travel, OpenPanel.of(trip));
        assertSame(travel, OpenPanel.of(trip));
    }

    @Test
    void aPanelOpenedLaterClosesTheOther() {
        assertSame(travel, OpenPanel.of(trip));

        lodging.setOpened(true);
        assertSame(lodging, OpenPanel.of(trip));

        lodging.setOpened(false);
        assertNull(OpenPanel.of(trip));
    }

    @Test
    void theAccordionClosesAPanelTheUserOpened() {
        OpenPanel.of(trip);
        trip.open(1);
        lodging.setOpened(true); // as the browser sends both
        OpenPanel.toggled(trip);
        assertSame(lodging, OpenPanel.of(trip));

        trip.open(0);
        assertSame(travel, OpenPanel.of(trip));

        trip.close();
        assertNull(OpenPanel.of(trip));
    }

    @Test
    void theNextPanelIsOpenOnceTheFirstIsRemoved() {
        assertSame(travel, OpenPanel.of(trip));

        trip.remove(travel);
        assertSame(lodging, OpenPanel.of(trip));
    }
}
