package demo;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** An accordion in a dialog opened again and again, and one moved to another place in the page (#864). */
@AnonymousAllowed
@Route("reused-accordion")
public class ReusedAccordionView extends Div {

    public ReusedAccordionView() {
        Accordion trip = new Accordion();
        trip.add("Travel", new TextField("Destination"));
        AccordionPanel lodging = trip.add("Lodging", new TextField("Hotel"));
        Dialog dialog = new Dialog(trip);
        dialog.setHeaderTitle("Trip");
        dialog.add(new Button("Close", e -> dialog.close()));

        Accordion guests = new Accordion();
        guests.add("Adults", new TextField("Adult"));
        AccordionPanel children = guests.add("Children", new TextField("Child"));
        Div left = new Div(guests);
        Div right = new Div();

        add(new Button("Plan a trip", e -> {
            lodging.setOpened(true);
            dialog.open();
        }), new Button("Move the guests", e -> {
            right.add(guests);
            children.setOpened(true);
        }), left, right);
    }
}
