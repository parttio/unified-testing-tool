package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.JavaScript;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;
import java.util.Arrays;
import java.util.Locale;

/**
 * Vaadin 8 copy of the demo's parity pointer view (#1157): a word that hears the pointer rest on it, a word that hears
 * a double-click, and fields the application moves focus to. A Label, {@code pointer-state}, says what the pointer
 * did. Vaadin 8 has no hover listener: the page tells the server through a JavaScript function, as an application
 * would.
 */
public class PointerView extends VerticalLayout implements View {

    public PointerView() {
        Label title = new Label("Pointer and focus");
        Label state = new Label("Untouched");
        state.setId("pointer-state");

        Label hover = new Label("Hover me");
        hover.setId("hover-me");
        String hovered = "parityHovered";
        JavaScript.getCurrent().addFunction(hovered, args -> state.setValue("Hovered"));
        // on the document, so that it doesn't matter whether the Label is in the page yet
        JavaScript.getCurrent().execute("if (!window." + hovered + "Listener) { window." + hovered + "Listener = true;"
                + " document.addEventListener('mouseover', e => { if (e.target.closest && e.target.closest('#"
                + hover.getId() + "')) " + hovered + "(); }); }");

        Label doubleClick = new Label("Double-click me");
        addLayoutClickListener(e -> {
            if (e.getClickedComponent() == doubleClick) {
                state.setValue(e.isDoubleClick() ? "Double-clicked" : "Clicked once");
            }
        });

        Button help = new Button("Help");
        CheckBox subscribe = new CheckBox("Subscribe");
        ComboBox<String> country = new ComboBox<>("Country", Arrays.asList("Finland", "Germany", "Sweden"));
        DateField start = new DateField("Start date");
        start.setLocale(Locale.US);
        Button editCountry = new Button("Edit country", e -> country.focus());
        Button editStart = new Button("Edit start date", e -> start.focus());

        addComponents(title, state, hover, doubleClick, help, subscribe, country, start, editCountry, editStart);
    }
}
