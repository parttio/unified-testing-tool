package demo.template;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.component.template.Id;

/**
 * A Template holding another ({@link SearchBar}), a button with the same id as the search bar's, a status line,
 * an "Apply filter" button enabled once the search bar's filter has a value (#943), and a slot for what the view
 * adds to it.
 */
@Tag("demo-orders-panel")
public class OrdersPanel extends LitTemplate {

    @Id("search")
    SearchBar search;

    @Id("new")
    Button newCustomer;

    @Id("status")
    Span status;

    @Id("apply")
    Button apply;

    public OrdersPanel() {
        newCustomer.setText("New customer");
        newCustomer.addClickListener(e -> status.setText("New customer"));
        apply.setText("Apply filter");
        apply.setEnabled(false);
        search.filter.addValueChangeListener(e -> {
            status.setText("Filtered by " + e.getValue());
            apply.setEnabled(!e.getValue().isEmpty());
        });
        search.newOrder.addClickListener(e -> {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("New order");
            dialog.add(new Button("Create", c -> {
                status.setText("Order created");
                dialog.close();
            }));
            dialog.open();
        });
    }
}
