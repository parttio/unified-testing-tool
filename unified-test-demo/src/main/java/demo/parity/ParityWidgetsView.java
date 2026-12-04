package demo.parity;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * The migrated twin of unified-test-vaadin8-app's widgets view, for the Parity Check (#949): a menu bar, a link, a
 * dialog (a Vaadin 8 Window) opened by a button, a tab sheet and an accordion, with the same texts. The spans keep
 * the class {@code v-label} of the Labels they replace.
 */
@AnonymousAllowed
@Route("parity-widgets")
public class ParityWidgetsView extends VerticalLayout {

    public ParityWidgetsView() {
        MenuBar menu = new MenuBar();
        MenuItem file = menu.addItem("File");
        file.getSubMenu().addItem("New", e -> Notification.show("New file"));
        MenuItem export = file.getSubMenu().addItem("Export");
        export.getSubMenu().addItem("PDF", e -> Notification.show("Exported PDF"));
        export.getSubMenu().addItem("CSV", e -> Notification.show("Exported CSV"));
        MenuItem edit = menu.addItem("Edit");
        edit.getSubMenu().addItem("Undo", e -> Notification.show("Undone")).setEnabled(false);
        edit.getSubMenu().addItem("Redo", e -> Notification.show("Redone"));
        menu.addItem("Help", e -> Notification.show("Help opened"));

        Anchor vaadin = new Anchor("https://vaadin.com/", "Vaadin");

        Button open = new Button("Open dialog", e -> {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Confirm order");
            Button confirm = new Button("Confirm", c -> {
                dialog.close();
                Notification.show("Order confirmed");
            });
            dialog.add(new VerticalLayout(label("Place the order?"), confirm));
            dialog.open();
        });

        TabSheet tabs = new TabSheet();
        tabs.setId("settings");
        tabs.add("Profile", new VerticalLayout(label("Profile settings")));
        tabs.add("Security", new VerticalLayout(label("Security settings")));
        tabs.add("Billing", new VerticalLayout(label("Billing settings"))).setEnabled(false);

        Accordion accordion = new Accordion();
        accordion.setId("checkout");
        accordion.add("Shipping", label("Shipping address"));
        accordion.add("Payment", label("Payment method"));

        add(label("Widgets"), menu, vaadin, open, tabs, accordion);
    }

    /** A Vaadin 8 Label as the migration turns it into a span: keeping its class. */
    private static Span label(String text) {
        Span span = new Span(text);
        span.addClassName("v-label");
        return span;
    }
}
