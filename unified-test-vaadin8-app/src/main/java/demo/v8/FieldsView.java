package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.shared.ui.datefield.DateTimeResolution;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.DateTimeField;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.PasswordField;
import com.vaadin.ui.RadioButtonGroup;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.VerticalLayout;
import java.util.Arrays;
import java.util.Locale;

/**
 * Vaadin 8 copy of the demo's parity fields view: a date, a date and time, a checkbox, a radio button group, a combo
 * box, a text area and a password field, with the same captions and items, and a Submit button that shows what they
 * hold.
 */
public class FieldsView extends VerticalLayout implements View {

    public FieldsView() {
        Label title = new Label("Fields");

        DateField start = new DateField("Start date");
        start.setLocale(Locale.US);
        DateTimeField meeting = new DateTimeField("Meeting");
        meeting.setLocale(Locale.US);
        meeting.setResolution(DateTimeResolution.MINUTE);
        CheckBox subscribe = new CheckBox("Subscribe");
        RadioButtonGroup<String> size = new RadioButtonGroup<>("Size", Arrays.asList("Small", "Medium", "Large"));
        ComboBox<String> country = new ComboBox<>("Country", Arrays.asList("Finland", "Germany", "Sweden"));
        country.setPlaceholder("Pick a country");
        TextArea notes = new TextArea("Notes");
        PasswordField password = new PasswordField("Password");

        Button submit = new Button("Submit", e -> Notification.show("Submitted: " + start.getValue() + " / "
                + meeting.getValue() + " / " + subscribe.getValue() + " / " + size.getValue() + " / "
                + country.getValue() + " / " + notes.getValue() + " / " + password.getValue().length()));

        addComponents(title, start, meeting, subscribe, size, country, notes, password, submit);
    }
}
