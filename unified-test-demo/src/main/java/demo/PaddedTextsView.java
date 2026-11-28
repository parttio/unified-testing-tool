package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Texts the application set with stray whitespace (a leading space, a doubled space inside), as the user still reads
 * them: "Edit customer". The Wrappers' own text filters and checks match them with whitespace normalised (#707).
 */
@AnonymousAllowed
@Route("padded-texts")
public class PaddedTextsView extends VerticalLayout {

    public PaddedTextsView() {
        Button edit = new Button("Edit customer", e -> {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle(" Edit  customer ");
            dialog.add(new Button("Close", c -> dialog.close()));
            dialog.open();
        });
        Details shipping = new Details(" Shipping  address ", new Button("Change address"));
        SideNav admin = new SideNav(" Admin  tools ");
        admin.addItem(new SideNavItem("Users"));
        TextField company = new TextField(" Company  name ");
        Checkbox invoice = new Checkbox(" Send  invoice ");
        add(edit, shipping, admin, company, invoice);
    }
}
