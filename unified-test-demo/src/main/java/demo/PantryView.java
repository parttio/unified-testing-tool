package demo;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.OrderedList;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Native HTML elements (#1114, #1128): headings, lists, plain {@code <button>}s, a plain {@code <input>} with its
 * {@code <label>}, and a {@code <video>}, as a page built without Vaadin's components has them.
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

        Input note = new Input();
        note.setId("note");
        note.setPlaceholder("e.g. organic only");
        NativeLabel noteLabel = new NativeLabel("Note for the shop");
        noteLabel.setFor(note);
        Paragraph noteShown = new Paragraph("No note");
        noteShown.setId("note-shown");
        note.addValueChangeListener(e -> noteShown.setText(e.getValue().isEmpty() ? "No note" : "Note: " + e.getValue()));
        // a checkbox is an <input> too, but no text is typed into it: not a UnifiedNativeInput
        Input delivery = new Input();
        delivery.setType("checkbox");
        delivery.setId("delivery");
        NativeLabel deliveryLabel = new NativeLabel("Deliver it");
        deliveryLabel.setFor(delivery);

        // a Vaadin field renders an <input> of its own in its light DOM: not a UnifiedNativeInput
        TextField shop = new TextField("Shop");
        shop.setPlaceholder("e.g. organic only");

        Html video = new Html("<video src=\"assets/lentils.webm\" aria-label=\"How to cook lentils\" controls muted></video>");

        add(new H1("Pantry"), new H2("Shopping list"), shopping, addOats, clear, status, noteLabel, note, noteShown,
                deliveryLabel, delivery, shop, new H2("Lentil soup"), steps, video);
    }
}
