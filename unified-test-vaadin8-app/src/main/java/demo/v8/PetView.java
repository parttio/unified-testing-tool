package demo.v8;

import com.vaadin.data.Binder;
import com.vaadin.navigator.View;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import java.time.LocalDate;
import java.util.Arrays;

/**
 * A pet form as PetClinic's: a name; a birth date up to today, in the format {@code yyyy-MM-dd} and required
 * (#970); a type picked in a combo box without text input ({@code setTextInputAllowed(false)}, #969); and an Add Pet
 * button right below it, which the type's popup covers while it is open.
 */
public class PetView extends VerticalLayout implements View {

    /** What the form edits. */
    public static final class Pet {
        private LocalDate birthDate;

        public LocalDate getBirthDate() { return birthDate; }
        public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    }

    public PetView() {
        TextField name = new TextField("Name");
        DateField birthDate = new DateField("Birth Date");
        birthDate.setDateFormat("yyyy-MM-dd");
        // a date after today shows Vaadin 8's own "Date is out of allowed range"
        birthDate.setRangeEnd(LocalDate.now());
        Binder<Pet> binder = new Binder<>();
        binder.forField(birthDate).asRequired("is required").bind(Pet::getBirthDate, Pet::setBirthDate);
        binder.setBean(new Pet());
        ComboBox<String> type = new ComboBox<>("Type",
                Arrays.asList("bird", "cat", "dog", "hamster", "lizard", "snake"));
        type.setTextInputAllowed(false);
        type.setEmptySelectionAllowed(false);
        Button add = new Button("Add Pet", e -> Notification.show("Added " + name.getValue() + " the " + type.getValue()));
        add.setId("add-pet");

        addComponents(name, birthDate, type, add);
        setSpacing(false);
    }
}
