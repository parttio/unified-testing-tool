package demo.template;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** The {@link OrderEditor} Template, alone on its page (#942). */
@AnonymousAllowed
@Route("order-editor")
public class OrderEditorView extends VerticalLayout {

    public OrderEditorView() {
        add(new OrderEditor());
    }
}
