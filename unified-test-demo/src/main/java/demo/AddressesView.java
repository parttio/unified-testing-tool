package demo;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.List;

/** A grid whose headers and cells hold several spaces, line breaks and blocks, which a browser lays out on lines. */
@Route("addresses")
@AnonymousAllowed
public class AddressesView extends Div {

    record Address(String street, String number, String city) {
    }

    public AddressesView() {
        Grid<Address> addresses = new Grid<>();
        addresses.setTestId("addresses");
        addresses.addColumn(Address::street).setHeader("Street  name");
        addresses.addColumn(a -> a.number() + "\n" + a.city()).setHeader("Two lines");
        addresses.addComponentColumn(a -> new Div(new Div(a.number()), new Div(a.city())))
                .setHeader(new Div(new Div("Two"), new Div("blocks")));
        addresses.addComponentColumn(a -> new Div(new Span(a.number()), new Span(a.city()))).setHeader("Inline");
        addresses.addComponentColumn(a -> new HorizontalLayout(new Span(a.number()), new Span(a.city())))
                .setHeader("Row");
        addresses.addComponentColumn(a -> new VerticalLayout(new Span(a.number()), new Span(a.city())))
                .setHeader("Column");
        addresses.addComponentColumn(a -> new Html("<div>" + a.number() + "<br><b>" + a.city().substring(0, 1)
                + "</b>" + a.city().substring(1) + "</div>")).setHeader("Markup");
        addresses.setItems(List.of(new Address("Main  street", "1", "Turku"),
                new Address(" Side street ", "2", "Oulu")));
        addresses.setAllRowsVisible(true);
        add(addresses);
    }
}
