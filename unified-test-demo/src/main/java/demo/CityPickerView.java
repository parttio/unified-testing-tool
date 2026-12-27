package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.PartialMatchMode;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.stream.Stream;

/**
 * Combo boxes a user types into (#1225): one that takes a city it doesn't list, one that takes its items only, one
 * that asks the server for streets from the fourth character on, and one that picks the first item matching the text.
 */
@AnonymousAllowed
@Route("city-picker")
public class CityPickerView extends VerticalLayout {

    public CityPickerView() {
        Span chosen = new Span("Nothing chosen");
        chosen.setId("chosen");
        Span added = new Span("Nothing added");
        added.setId("added");
        ComboBox<String> city = new ComboBox<>("City");
        city.setItems("Paris", "Turku", "Tampere");
        city.addCustomValueSetListener(e -> added.setText("New city " + e.getDetail()));
        city.addValueChangeListener(e -> chosen.setText("City " + e.getValue()));

        ComboBox<String> country = new ComboBox<>("Country");
        country.setItems("Finland", "France", "Germany");
        country.addValueChangeListener(e -> chosen.setText("Country " + e.getValue()));

        ComboBox<String> street = new ComboBox<>("Street");
        street.setItems(query -> {
            String typed = query.getFilter().orElse("").toLowerCase();
            Stream<String> streets = typed.length() < 4 ? Stream.empty()
                    : Stream.of("Linnankatu", "Linnanpuisto", "Yliopistonkatu")
                            .filter(s -> s.toLowerCase().contains(typed));
            return streets.skip(query.getOffset()).limit(query.getLimit());
        });
        street.addValueChangeListener(e -> chosen.setText("Street " + e.getValue()));

        ComboBox<String> region = new ComboBox<>("Region");
        region.setItems("Uusimaa", "Lapland", "Åland");
        region.setPartialMatchMode(PartialMatchMode.FIRST_MATCH);
        region.addValueChangeListener(e -> chosen.setText("Region " + e.getValue()));

        ComboBox<String> closedRegion = new ComboBox<>("Region without auto-open");
        closedRegion.setItems("Uusimaa", "Lapland", "Åland");
        closedRegion.setPartialMatchMode(PartialMatchMode.FIRST_MATCH);
        closedRegion.setAutoOpen(false);

        ComboBox<String> postcode = new ComboBox<>("Postcode");
        postcode.setItems("20100", "33100");
        postcode.setAllowedCharPattern("[0-9]");
        postcode.addCustomValueSetListener(e -> added.setText("New postcode " + e.getDetail()));

        ComboBox<Integer> namesake = new ComboBox<>("Namesake");
        namesake.setItems(1, 2, 3);
        namesake.setItemLabelGenerator(i -> i < 3 ? "Springfield" : "Shelbyville");
        namesake.addValueChangeListener(e -> chosen.setText("Namesake " + e.getValue()));

        ComboBox<String> tag = new ComboBox<>("Tag");
        tag.setItems("Red");
        int[] tags = new int[1];
        tag.addCustomValueSetListener(e -> {
            tag.setValue(e.getDetail());
            added.setText("Tag " + ++tags[0] + ": " + e.getDetail());
        });

        ComboBox<String> planet = new ComboBox<>("Planet");
        planet.setItems("Earth", "Mars");
        planet.setValue("Earth");
        planet.setReadOnly(true);

        Span saved = new Span();
        saved.setId("saved");
        Button save = new Button("Save", e -> saved.setText("Saved with: " + added.getText()));

        add(city, country, street, region, closedRegion, postcode, namesake, tag, planet, save, chosen, added, saved);
    }
}
