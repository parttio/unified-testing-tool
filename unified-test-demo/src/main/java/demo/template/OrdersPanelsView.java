package demo.template;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * An {@link OrdersPanel} and an "Add panel" button that adds another, once (#1001): then a lookup of the panel by its
 * class matches two.
 */
@AnonymousAllowed
@Route("orders-panels")
public class OrdersPanelsView extends VerticalLayout {

    public OrdersPanelsView() {
        Button addPanel = new Button("Add panel");
        addPanel.addClickListener(e -> {
            add(new OrdersPanel());
            addPanel.setEnabled(false);
        });
        add(new OrdersPanel(), addPanel);
    }
}
