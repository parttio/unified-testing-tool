package demo;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.OrderedList;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Native HTML elements (#1114): headings, lists and plain {@code <button>}s, as a page built without Vaadin's
 * components has them.
 */
@AnonymousAllowed
@Route("pantry")
public class PantryView extends VerticalLayout {

    public PantryView() {
        UnorderedList shopping = new UnorderedList(new ListItem("Rice"), new ListItem("Lentils"));
        shopping.getElement().setAttribute("aria-label", "Shopping list");

        Paragraph status = new Paragraph("2 to buy");
        status.setId("status");

        NativeButton addOats = new NativeButton("Add oats");
        NativeButton clear = new NativeButton("Clear the list");
        addOats.addClickListener(e -> {
            shopping.add(new ListItem("Oats"));
            status.setText(shopping.getChildren().count() + " to buy");
            addOats.setEnabled(false);
        });
        clear.addClickListener(e -> {
            shopping.removeAll();
            status.setText("Nothing to buy");
        });

        OrderedList steps = new OrderedList(new ListItem("Rinse the lentils"), new ListItem("Simmer for 20 minutes"));
        steps.getElement().setAttribute("aria-label", "Steps");

        add(new H1("Pantry"), new H2("Shopping list"), shopping, addOats, clear, status, new H2("Lentil soup"), steps);
    }
}
