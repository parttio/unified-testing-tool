package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.Lumo;

/**
 * A combo box right above a button, in the Lumo theme as PetClinic's pet form (#983). Lumo animates the drop-down's
 * closing: for about 140 ms after the combo box reads as closed, its drop-down still covers the button below.
 */
@AnonymousAllowed
@Route("combo-box-above-button")
@StyleSheet(Lumo.STYLESHEET)
public class ComboBoxAboveButtonView extends VerticalLayout {

    public ComboBoxAboveButtonView() {
        ComboBox<String> type = new ComboBox<>("Type", "bird", "cat", "dog", "hamster", "lizard", "snake");
        Span added = new Span();
        added.setId("added");
        Button add = new Button("Add Pet", e -> added.setText("Added a " + type.getValue()));

        add(type, add, added);
        setSpacing(false);
    }
}
