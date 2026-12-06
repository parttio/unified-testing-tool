package demo.template;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.component.template.Id;
import com.vaadin.flow.component.textfield.TextField;

/** A Template whose "New order" button opens the dialog it binds by {@code @Id}, which has no header title (#942). */
@Tag("demo-order-editor")
public class OrderEditor extends LitTemplate {

    @Id("open")
    Button open;

    @Id("dialog")
    Dialog dialog;

    public OrderEditor() {
        open.setText("New order");
        dialog.add(new TextField("Customer"));
        open.addClickListener(e -> dialog.open());
    }
}
