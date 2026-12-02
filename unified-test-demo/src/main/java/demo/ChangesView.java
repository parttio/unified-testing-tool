package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * A page whose buttons change one component in each way a View Diff tells (#831): Fill in sets a value, checks a
 * checkbox, disables itself, hides Help, removes Skip, adds Undo, marks Email invalid, shows a notification and
 * renames Start; Next selects the next tab and counts its clicks; Receipt opens a dialog, and the dialog's Close
 * closes it. What the suggested assertions of the View Diffs are shown on.
 */
@AnonymousAllowed
@Route("changes")
public class ChangesView extends VerticalLayout {

    public ChangesView() {
        TextField nickname = new TextField("Nickname");
        Checkbox newsletter = new Checkbox("Newsletter");
        TextField email = new TextField("Email");
        email.setManualValidation(true);
        Button help = new Button("Help");
        Button skip = new Button("Skip");
        Button start = new Button("Start");
        Button fillIn = new Button("Fill in");
        fillIn.addClickListener(e -> {
            nickname.setValue("Ada");
            newsletter.setValue(true);
            fillIn.setEnabled(false);
            help.setVisible(false);
            remove(skip);
            addComponentAtIndex(indexOf(fillIn) + 1, new Button("Undo"));
            email.setErrorMessage("Enter an email");
            email.setInvalid(true);
            start.setText("Restart");
            Notification.show("Filled in");
        });

        TabSheet tabs = new TabSheet();
        tabs.add("Orders", new VerticalLayout());
        tabs.add("Invoices", new VerticalLayout());
        IntegerField clicks = new IntegerField("Clicks");
        clicks.setValue(0);
        clicks.setReadOnly(true);
        Button next = new Button("Next", e -> {
            tabs.setSelectedIndex(1);
            clicks.setValue(clicks.getValue() + 1);
        });

        Button receipt = new Button("Receipt", e -> {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Receipt");
            dialog.add(new TextField("Number", "42", ""));
            dialog.getFooter().add(new Button("Close", c -> dialog.close()));
            dialog.open();
        });

        add(nickname, newsletter, email, fillIn, help, skip, start, tabs, clicks, next, receipt);
    }
}
