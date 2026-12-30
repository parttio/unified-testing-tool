package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.FieldSet;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.dom.Style;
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

    @Test
    void linesBreakAroundBlocksOnlyAsInABrowser() {
        assertEquals("1 Turku", lines(new Div(new Div("1"), new Div("Turku"))));
        assertEquals("1 Turku", lines(new Div(new Text("1"), new Paragraph("Turku"))));
        assertEquals("1 Turku", lines(new Div(new Div("1"), new Text("Turku"))));
        assertEquals("Turku", lines(new Div(new Span("Tur"), new Span("ku"))));
    }

    @Test
    void linesBreakBetweenTheItemsOfALayout() {
        assertEquals("1 Turku", lines(new HorizontalLayout(new Span("1"), new Span("Turku"))));
        assertEquals("1 Turku", lines(new VerticalLayout(new Span("1"), new Span("Turku"))));
        Div flex = new Div(new Span("1"), new Span("Turku"));
        flex.getStyle().setDisplay(Style.Display.FLEX);
        assertEquals("1 Turku", lines(flex));
    }

    @Test
    void linesBreakAroundVaadinsBlocks() {
        assertEquals("1 T", lines(new FormLayout(new Span("1"), new Span("T"))));
        assertEquals("1 T", lines(new SplitLayout(new Span("1"), new Span("T"))));
        assertEquals("1 T", lines(new Tabs(new Tab("1"), new Tab("T"))));
        assertEquals("1 T", lines(new Div(new Span("1"), new Scroller(new Span("T")))));
        assertEquals("1 T", lines(new Tab(new Span("1"), new Span("T"))));
        FormLayout rows = new FormLayout();
        rows.addFormRow(new Span("1"), new Span("T"));
        assertEquals("1 T", lines(rows));
        Accordion trip = new Accordion();
        trip.add("1", new Span("T"));
        trip.add("2", new Span("U"));
        assertEquals("T 1 2", lines(trip));
        assertEquals("1 T", lines(new FieldSet("1", new Span("T"))));
    }

    @Test
    void linesFollowAnInlineDisplay() {
        Span block = new Span("1");
        block.getStyle().setDisplay(Style.Display.BLOCK);
        assertEquals("1 Turku", lines(new Div(block, new Span("Turku"))));
        Div inline = new Div("Tur");
        inline.getStyle().setDisplay(Style.Display.INLINE);
        assertEquals("Turku", lines(new Div(inline, new Span("ku"))));
    }

    @Test
    void linesBreakInMarkupToo() {
        assertEquals("1 Turku Finland", lines(new Html("<div><p>1</p>Tur<b>ku</b><br>Finland</div>")));
    }

    @Test
    void linesLeaveHiddenTextOut() {
        Span hidden = new Span("(away)");
        hidden.setVisible(false);
        assertEquals("Ada", lines(new Div(new Span("Ada"), hidden)));
    }

    private static String lines(Component component) {
        return ElementText.lines(component.getElement()).strip().replaceAll("\\s+", " ");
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
