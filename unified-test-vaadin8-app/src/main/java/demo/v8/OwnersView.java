package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.ui.Button;
import com.vaadin.ui.Grid;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * A list of owners as PetClinic's (#968): a text field above a grid of 14 rows that shows 10, whose Name column holds
 * link-style buttons. Read to its last row, the grid scrolls down, and its first rows are still drawn but out of view.
 */
public class OwnersView extends VerticalLayout implements View {

    public static final class Owner {
        private final String name;
        private final String city;

        Owner(String name, String city) {
            this.name = name;
            this.city = city;
        }

        public String getName() { return name; }
        public String getCity() { return city; }
    }

    static final int OWNER_COUNT = 14;

    public OwnersView() {
        TextField lastName = new TextField("Last name");
        lastName.setId("lastName");

        Grid<Owner> owners = new Grid<>();
        owners.setId("owners");
        owners.addComponentColumn(o -> {
            Button open = new Button(o.getName(), e -> Notification.show("Opened " + o.getName()));
            open.addStyleName(ValoTheme.BUTTON_LINK);
            return open;
        }).setCaption("Name");
        owners.addColumn(Owner::getCity).setCaption("City");
        owners.setItems(all());
        owners.setHeightByRows(10);
        owners.setWidth("100%");

        addComponents(lastName, owners);
    }

    static List<Owner> all() {
        return IntStream.rangeClosed(1, OWNER_COUNT).mapToObj(n -> new Owner("Owner " + n, "City " + n))
                .collect(Collectors.toList());
    }
}
