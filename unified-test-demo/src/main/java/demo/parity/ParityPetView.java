package demo.parity;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * The migrated twin of unified-test-vaadin8-app's pet view, for the Parity Check (#969): a name, a type picked in a
 * combo box (a Vaadin 8 ComboBox without text input), and an Add Pet button right below it.
 */
@AnonymousAllowed
@Route("parity-pet")
public class ParityPetView extends VerticalLayout {

    public ParityPetView() {
        TextField name = new TextField("Name");
        ComboBox<String> type = new ComboBox<>("Type", "bird", "cat", "dog", "hamster", "lizard", "snake");
        Button add = new Button("Add Pet", e -> Notification.show("Added " + name.getValue() + " the "
                + type.getValue()));
        add.setId("add-pet");

        add(name, type, add);
        setSpacing(false);
    }
}
