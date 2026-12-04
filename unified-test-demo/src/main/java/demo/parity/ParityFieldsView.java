package demo.parity;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.Locale;

/**
 * The migrated twin of unified-test-vaadin8-app's fields view, for the Parity Check (#949): a date, a date and time,
 * a checkbox, a radio button group, a combo box, a text area and a password field, with the same captions and items,
 * and a Submit button that shows what they hold.
 */
@AnonymousAllowed
@Route("parity-fields")
public class ParityFieldsView extends VerticalLayout {

    public ParityFieldsView() {
        Span title = new Span("Fields");
        title.addClassName("v-label");

        DatePicker start = new DatePicker("Start date");
        start.setLocale(Locale.US);
        DateTimePicker meeting = new DateTimePicker("Meeting");
        meeting.setLocale(Locale.US);
        Checkbox subscribe = new Checkbox("Subscribe");
        RadioButtonGroup<String> size = new RadioButtonGroup<>("Size", "Small", "Medium", "Large");
        ComboBox<String> country = new ComboBox<>("Country", "Finland", "Germany", "Sweden");
        country.setPlaceholder("Pick a country");
        TextArea notes = new TextArea("Notes");
        PasswordField password = new PasswordField("Password");

        Button submit = new Button("Submit", e -> Notification.show("Submitted: " + start.getValue() + " / "
                + meeting.getValue() + " / " + subscribe.getValue() + " / " + size.getValue() + " / "
                + country.getValue() + " / " + notes.getValue() + " / " + password.getValue().length()));

        add(title, start, meeting, subscribe, size, country, notes, password, submit);
    }
}
