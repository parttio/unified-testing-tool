package demo.template;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * An {@link OrdersPanel} and an "Add panel" button that adds another, once (#1001): then a lookup of the panel by its
 * class matches two. "Hold applying" disables the first panel's "Apply filter" button from outside it (#1014), and
 * "Allow applying" enables it (#1000). "Replace panels" puts two new panels where the first was (#1014).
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
        OrdersPanel first = new OrdersPanel();
        Button hold = new Button("Hold applying", e -> first.apply.setEnabled(false));
        Button allow = new Button("Allow applying", e -> first.apply.setEnabled(true));
        Button replace = new Button("Replace panels", e -> {
            remove(first);
            addComponentAsFirst(new OrdersPanel());
            addComponentAsFirst(new OrdersPanel());
        });
        add(first, addPanel, hold, allow, replace);
    }
}
