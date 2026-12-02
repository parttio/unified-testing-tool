package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * An order line whose Total follows its quantity at 10 each. Save adds 5 for shipping to the Total, shows a
 * notification and disables itself; Reset sets the quantity back to 1 and enables Save again. What the Assertion
 * Statuses of the View Diffs are shown on (#830).
 */
@AnonymousAllowed
@Route("order-line")
public class OrderLineView extends VerticalLayout {

    public OrderLineView() {
        TextField name = new TextField("Name");
        name.setValue("Alan");
        IntegerField qty = new IntegerField("Qty");
        qty.setValue(1);
        TextField total = new TextField("Total");
        total.setReadOnly(true);
        total.setValue("10");
        qty.addValueChangeListener(e -> total.setValue(String.valueOf(10 * (e.getValue() == null ? 0 : e.getValue()))));

        Button save = new Button("Save");
        save.addClickListener(e -> {
            int quantity = qty.getValue() == null ? 0 : qty.getValue();
            total.setValue(String.valueOf(10 * quantity + 5));
            Notification.show("Saved " + quantity + " × " + name.getValue());
            save.setEnabled(false);
        });
        Button reset = new Button("Reset", e -> {
            qty.setValue(1);
            save.setEnabled(true);
        });
        add(name, qty, total, new HorizontalLayout(save, reset));
    }
}
