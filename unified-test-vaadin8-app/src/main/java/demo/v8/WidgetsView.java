package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.server.ExternalResource;
import com.vaadin.ui.Accordion;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.Link;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * Vaadin 8 copy of the demo's parity widgets view: a menu bar, a link, a window opened by a button, a tab sheet and
 * an accordion, with the same texts. Labels keep the class {@code v-label}, which the migrated application's spans
 * keep too.
 */
public class WidgetsView extends VerticalLayout implements View {

    public WidgetsView() {
        Label title = new Label("Widgets");

        MenuBar menu = new MenuBar();
        MenuBar.MenuItem file = menu.addItem("File", null);
        file.addItem("New", i -> Notification.show("New file"));
        MenuBar.MenuItem export = file.addItem("Export", null);
        export.addItem("PDF", i -> Notification.show("Exported PDF"));
        export.addItem("CSV", i -> Notification.show("Exported CSV"));
        MenuBar.MenuItem edit = menu.addItem("Edit", null);
        edit.addItem("Undo", i -> Notification.show("Undone")).setEnabled(false);
        edit.addItem("Redo", i -> Notification.show("Redone"));
        menu.addItem("Help", i -> Notification.show("Help opened"));

        Link vaadin = new Link("Vaadin", new ExternalResource("https://vaadin.com/"));

        Button open = new Button("Open dialog", e -> {
            Window window = new Window("Confirm order");
            Button confirm = new Button("Confirm", c -> {
                window.close();
                Notification.show("Order confirmed");
            });
            window.setContent(new VerticalLayout(new Label("Place the order?"), confirm));
            window.setModal(true);
            window.center();
            UI.getCurrent().addWindow(window);
        });

        TabSheet tabs = new TabSheet();
        tabs.setId("settings");
        tabs.addTab(new VerticalLayout(new Label("Profile settings")), "Profile");
        tabs.addTab(new VerticalLayout(new Label("Security settings")), "Security");
        tabs.addTab(new VerticalLayout(new Label("Billing settings")), "Billing").setEnabled(false);

        Accordion accordion = new Accordion();
        accordion.setId("checkout");
        accordion.addTab(new Label("Shipping address"), "Shipping");
        accordion.addTab(new Label("Payment method"), "Payment");

        addComponents(title, menu, vaadin, open, tabs, accordion);
    }
}
