package demo.parity;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.time.LocalDate;

/**
 * The migrated twin of unified-test-vaadin8-app's pet view, for the Parity Check: a name; a birth date up to today,
 * required, which keeps the Vaadin 8 DateField's own "Date is out of allowed range" (#970); a type picked in a combo
 * box (a Vaadin 8 ComboBox without text input, #969); and an Add Pet button right below it.
 */
@AnonymousAllowed
@Route("parity-pet")
public class ParityPetView extends VerticalLayout {

    /** What the form edits. */
    public static final class Pet {
        private LocalDate birthDate;

        public LocalDate getBirthDate() {
            return birthDate;
        }

        public void setBirthDate(LocalDate birthDate) {
            this.birthDate = birthDate;
        }
    }

    public ParityPetView() {
        TextField name = new TextField("Name");
        DatePicker birthDate = new DatePicker("Birth Date");
        birthDate.setI18n(new DatePicker.DatePickerI18n().setDateFormat("yyyy-MM-dd")
                .setMaxErrorMessage("Date is out of allowed range"));
        birthDate.setMax(LocalDate.now());
        Binder<Pet> binder = new Binder<>();
        binder.forField(birthDate).asRequired("is required").bind(Pet::getBirthDate, Pet::setBirthDate);
        binder.setBean(new Pet());
        ComboBox<String> type = new ComboBox<>("Type", "bird", "cat", "dog", "hamster", "lizard", "snake");
        Button add = new Button("Add Pet", e -> Notification.show("Added " + name.getValue() + " the "
                + type.getValue()));
        add.setId("add-pet");

        add(name, birthDate, type, add);
        setSpacing(false);
    }
}
