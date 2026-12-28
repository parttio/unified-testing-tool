package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.html.Span;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** An accordion and its panels follow each other when the application changes one, as in a browser (#864). */
class BrowserlessAccordionTest {

    private final Accordion trip = new Accordion();
    private final AccordionPanel travel = trip.add("Travel", new Span("Rome"));
    private final AccordionPanel lodging = trip.add("Lodging", new Span("Grand"));

    @Test
    void theAccordionDecidesWhenThePageIsShown() {
        lodging.setOpened(true);

        sync();
        assertOpen(travel);
        assertTrue(BrowserlessAccordion.sync(trip).isEmpty(), "nothing left to do");
    }

    @Test
    void aPanelTheApplicationOpensClosesTheOther() {
        sync();

        change(() -> lodging.setOpened(true));
        assertOpen(lodging);

        change(() -> lodging.setOpened(false));
        assertOpen(null);
    }

    @Test
    void theFirstPanelCanBeClosed() {
        sync();

        change(() -> travel.setOpened(false));
        assertOpen(null);
    }

    @Test
    void aPanelOpensAgain() {
        sync();

        change(() -> lodging.setOpened(true));
        change(() -> travel.setOpened(true));
        assertOpen(travel);
        change(() -> lodging.setOpened(true));
        assertOpen(lodging);
        change(trip::close);
        assertOpen(null);
        change(() -> lodging.setOpened(true));
        assertOpen(lodging);
    }

    @Test
    void theAccordionOpensAnotherPanelAfterOneOpenedItself() {
        sync();
        change(() -> lodging.setOpened(true));

        change(() -> trip.open(0));
        assertOpen(travel);
    }

    @Test
    void theApplicationChangesAPanelTheUserOpened() {
        sync();
        BrowserlessAccordion.toggle(trip, lodging).forEach(Runnable::run);
        assertOpen(lodging);

        change(trip::close);
        assertOpen(null);
        change(() -> lodging.setOpened(true));
        assertOpen(lodging);
    }

    @Test
    void theNextPanelOpensWhenTheFirstIsRemoved() {
        sync();

        change(() -> trip.remove(travel));
        assertEquals(lodging, trip.getOpenedPanel().orElse(null));
        assertTrue(lodging.isOpened());
    }

    @Test
    void listenersSeeTheNewStateAndRunAsForAUser() {
        sync();
        List<String> events = new ArrayList<>();
        trip.addOpenedChangeListener(e -> events.add("accordion " + e.isFromClient() + " " + travel.isOpened()));
        travel.addOpenedChangeListener(e -> events.add("travel " + e.isFromClient() + " " + e.isOpened()));

        change(() -> lodging.setOpened(true));

        assertEquals(List.of("accordion true false", "travel true false"), events);
    }

    @Test
    void aListenerThatOpensAnotherPanelWins() {
        sync();
        trip.addOpenedChangeListener(e -> {
            if (lodging.isOpened()) {
                travel.setOpened(true);
            }
        });

        change(() -> lodging.setOpened(true));
        sync();

        assertOpen(travel);
    }

    @Test
    void aDisabledPanelTheApplicationOpensLeavesTheOtherOpen() {
        lodging.setEnabled(false);
        sync();

        change(() -> lodging.setOpened(true));
        assertTrue(BrowserlessAccordion.isOpen(trip, travel));
        assertTrue(BrowserlessAccordion.isOpen(trip, lodging));

        change(trip::close);
        assertFalse(BrowserlessAccordion.isOpen(trip, travel));
        assertFalse(BrowserlessAccordion.isOpen(trip, lodging));
    }

    @Test
    void aDisabledAccordionFiresOnlyWhatTheApplicationChanges() {
        trip.getElement().setEnabled(false);
        List<String> events = new ArrayList<>();
        travel.addOpenedChangeListener(e -> events.add("travel"));
        lodging.addOpenedChangeListener(e -> events.add("lodging"));
        sync();

        change(() -> trip.open(1));

        assertTrue(BrowserlessAccordion.isOpen(trip, lodging));
        assertFalse(BrowserlessAccordion.isOpen(trip, travel));
        assertEquals(List.of(), events);
    }

    @Test
    void enablingAnAccordionFiresNothing() {
        trip.getElement().setEnabled(false);
        List<String> events = new ArrayList<>();
        sync();
        change(() -> trip.open(1));
        trip.addOpenedChangeListener(e -> events.add("accordion"));
        travel.addOpenedChangeListener(e -> events.add("travel"));
        lodging.addOpenedChangeListener(e -> events.add("lodging"));

        change(() -> trip.getElement().setEnabled(true));

        assertEquals(List.of(), events);
        assertTrue(BrowserlessAccordion.isOpen(trip, lodging));
        change(() -> trip.open(0));
        assertTrue(BrowserlessAccordion.isOpen(trip, travel));
        assertEquals(List.of("accordion", "travel"), events);
    }

    private void sync() {
        BrowserlessAccordion.sync(trip).forEach(Runnable::run);
    }

    private void change(Runnable application) {
        application.run();
        sync();
    }

    private void assertOpen(AccordionPanel panel) {
        assertEquals(panel, trip.getOpenedPanel().orElse(null));
        assertEquals(panel == travel, BrowserlessAccordion.isOpen(trip, travel));
        assertEquals(panel == lodging, BrowserlessAccordion.isOpen(trip, lodging));
        assertEquals(panel == travel, travel.isOpened());
        assertEquals(panel == lodging, lodging.isOpened());
    }
}
