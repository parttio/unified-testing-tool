package demo.template;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.component.template.Id;
import com.vaadin.flow.component.textfield.TextField;

/** A Template with an accordion it binds by {@code @Id} (#864). */
@Tag("demo-trip-planner")
public class TripPlanner extends LitTemplate {

    @Id("trip")
    Accordion trip;

    final AccordionPanel travel;
    final AccordionPanel lodging;

    public TripPlanner() {
        travel = trip.add("Travel", new TextField("Destination"));
        lodging = trip.add("Lodging", new TextField("Hotel"));
    }
}
