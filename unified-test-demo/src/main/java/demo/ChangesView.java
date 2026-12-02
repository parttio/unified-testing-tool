package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.ArrayList;
import java.util.List;

/**
 * A page whose buttons change one component in each way a View Diff tells (#831): Fill in sets a value, checks a
 * checkbox, disables itself, hides Help, removes Skip, adds Undo, marks Email invalid, shows a notification and
 * renames Start; Next selects the next tab and counts its clicks; Receipt opens a dialog, and the dialog's Close
 * closes it. In the grid, Change rows gives Ada a new email, adds Grace and removes Alan; Select Ada selects her row;
 * Sort sorts by Name, descending. What the suggested assertions of the View Diffs are shown on.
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
            // top end, clear of the buttons under the grid, which the default bottom start covers on a short
            // window (Selenium)
            Notification.show("Filled in", 5000, Notification.Position.TOP_END);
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

        Member ada = new Member("Ada", "ada@example.com");
        Member alan = new Member("Alan", "alan@example.com");
        List<Member> members = new ArrayList<>(List.of(ada, alan));
        Grid<Member> grid = new Grid<>();
        Grid.Column<Member> name = grid.addColumn(m -> m.name).setHeader("Name").setComparator(m -> m.name);
        grid.addColumn(m -> m.email).setHeader("Email");
        grid.setItems(members);
        grid.setAllRowsVisible(true);
        Button changeRows = new Button("Change rows", e -> {
            ada.email = "ada@lovelace.org";
            members.remove(alan);
            members.add(new Member("Grace", "grace@example.com"));
            grid.getDataProvider().refreshAll();
        });
        Button selectAda = new Button("Select Ada", e -> grid.select(ada));
        Button sort = new Button("Sort", e -> grid.sort(GridSortOrder.desc(name).build()));

        add(nickname, newsletter, email, fillIn, help, skip, start, tabs, clicks, next, receipt, grid, changeRows,
                selectAda, sort);
    }

    /** A member of the grid, whose email can change. */
    static final class Member {
        final String name;
        String email;

        Member(String name, String email) {
            this.name = name;
            this.email = email;
        }
    }
}
