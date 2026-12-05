package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import java.util.Arrays;

/**
 * A pet form as PetClinic's (#969): a name, a type picked in a combo box without text input
 * ({@code setTextInputAllowed(false)}), and an Add Pet button right below it, which the type's popup covers while
 * it is open.
 */
public class PetView extends VerticalLayout implements View {

    public PetView() {
        TextField name = new TextField("Name");
        ComboBox<String> type = new ComboBox<>("Type",
                Arrays.asList("bird", "cat", "dog", "hamster", "lizard", "snake"));
        type.setTextInputAllowed(false);
        type.setEmptySelectionAllowed(false);
        Button add = new Button("Add Pet", e -> Notification.show("Added " + name.getValue() + " the " + type.getValue()));
        add.setId("add-pet");

        addComponents(name, type, add);
        setSpacing(false);
    }
}
