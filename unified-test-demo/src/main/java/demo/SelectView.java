package demo;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Selects above a product list (#1224); a pick shows what the server heard. */
@AnonymousAllowed
@Route("select")
public class SelectView extends VerticalLayout {

    public enum Sort { NAME, PRICE, PRICE_DOWN }

    public SelectView() {
        Span heard = new Span();
        heard.setId("heard");

        Select<Sort> sort = new Select<>();
        sort.setLabel("Sort by");
        sort.setPlaceholder("Pick an order");
        sort.setItems(Sort.values());
        sort.setItemLabelGenerator(s -> switch (s) {
            case NAME -> "Name";
            case PRICE -> "Price";
            case PRICE_DOWN -> "Price, highest first";
        });

        Select<Integer> perPage = new Select<>();
        perPage.setLabel("Items per page");
        perPage.setItems(10, 20, 50);
        perPage.setValue(20);

        // the empty selection item, with a caption: what a user picks to empty the select
        Select<String> category = new Select<>();
        category.setLabel("Category");
        category.setEmptySelectionAllowed(true);
        category.setEmptySelectionCaption("Any category");
        category.setItems("Books", "Games");
        category.setValue("Books");

        // items drawn by a renderer, without an item label generator: a user reads the component's text
        NativeButton hideNew = new NativeButton("Seen");
        Select<String> delivery = new Select<>();
        delivery.setLabel("Delivery");
        delivery.setRenderer(new ComponentRenderer<>(d -> {
            Span internal = new Span(" (internal)");
            internal.setVisible(false);
            Span fresh = new Span(" new");
            hideNew.addClickListener(e -> fresh.setVisible(false));
            return new Div(new Span(d), new Span(" delivery"), internal, fresh);
        }));
        delivery.setItems("Standard", "Express", "Drone");
        delivery.setItemEnabledProvider(d -> !"Drone".equals(d));

        Select<String> currency = new Select<>();
        currency.setLabel("Currency");
        currency.setItems("EUR", "USD");
        currency.setValue("EUR");
        currency.setReadOnly(true);

        // as Java formats a price in many locales: a no-break space before the euro sign
        Select<String> budget = new Select<>("Budget", "10,00\u00a0€", "20,00\u00a0€");

        sort.addValueChangeListener(e -> heard.setText("Sort " + e.getValue() + ", by the user: " + e.isFromClient()));
        category.addValueChangeListener(
                e -> heard.setText("Category " + e.getValue() + ", by the user: " + e.isFromClient()));
        delivery.addValueChangeListener(
                e -> heard.setText("Delivery " + e.getValue() + ", by the user: " + e.isFromClient()));

        add(sort, perPage, category, delivery, currency, budget, hideNew, heard);
    }
}
