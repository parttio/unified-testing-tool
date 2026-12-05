package demo.parity;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The migrated twin of unified-test-vaadin8-app's owners view, for the Parity Check (#968): a text field above a grid
 * of 14 owners that shows about 10, whose Name column holds buttons.
 */
@AnonymousAllowed
@Route("parity-owners")
public class ParityOwnersView extends VerticalLayout {

    record Owner(String name, String city) {}

    public ParityOwnersView() {
        TextField lastName = new TextField("Last name");
        lastName.setId("lastName");

        Grid<Owner> owners = new Grid<>();
        owners.setTestId("owners");
        owners.addComponentColumn(o -> {
            Button open = new Button(o.name(), e -> Notification.show("Opened " + o.name()));
            open.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            return open;
        }).setHeader("Name");
        owners.addColumn(Owner::city).setHeader("City");
        owners.setItems(IntStream.rangeClosed(1, 14).mapToObj(n -> new Owner("Owner " + n, "City " + n)).toList());
        owners.setHeight("400px");

        add(lastName, owners);
    }
}
