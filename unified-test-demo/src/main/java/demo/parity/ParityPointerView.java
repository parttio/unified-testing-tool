package demo.parity;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.Locale;

/**
 * The migrated twin of unified-test-vaadin8-app's pointer view, for the Parity Check (#1157): a word that hears the
 * pointer rest on it, a word that hears a double-click, and fields the application moves focus to. A span,
 * {@code pointer-state}, says what the pointer did. The spans keep the class {@code v-label} of the Labels they
 * replace.
 */
@AnonymousAllowed
@Route("parity-pointer")
public class ParityPointerView extends VerticalLayout {

    public ParityPointerView() {
        Span state = label("Untouched");
        state.setId("pointer-state");

        Span hover = label("Hover me");
        hover.setId("hover-me");
        hover.getElement().addEventListener("mouseover", e -> state.setText("Hovered"));

        Span doubleClick = label("Double-click me");
        doubleClick.addSingleClickListener(e -> state.setText("Clicked once"));
        doubleClick.addDoubleClickListener(e -> state.setText("Double-clicked"));

        Button help = new Button("Help");
        Checkbox subscribe = new Checkbox("Subscribe");
        ComboBox<String> country = new ComboBox<>("Country", "Finland", "Germany", "Sweden");
        DatePicker start = new DatePicker("Start date");
        start.setLocale(Locale.US);
        Button editCountry = new Button("Edit country", e -> country.focus());
        Button editStart = new Button("Edit start date", e -> start.focus());

        add(label("Pointer and focus"), state, hover, doubleClick, help, subscribe, country, start, editCountry,
                editStart);
    }

    /** A Vaadin 8 Label as the migration turns it into a span: keeping its class. */
    private static Span label(String text) {
        Span span = new Span(text);
        span.addClassName("v-label");
        return span;
    }
}
