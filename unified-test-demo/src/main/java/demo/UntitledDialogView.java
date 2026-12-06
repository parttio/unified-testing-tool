package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** A button that opens a Dialog with no header title, only an id (#942). */
@AnonymousAllowed
@Route("untitled-dialog")
public class UntitledDialogView extends VerticalLayout {

    public UntitledDialogView() {
        add(new Button("New order", e -> {
            Dialog dialog = new Dialog();
            dialog.setId("order");
            dialog.add(new TextField("Customer"));
            dialog.open();
        }));
    }
}
