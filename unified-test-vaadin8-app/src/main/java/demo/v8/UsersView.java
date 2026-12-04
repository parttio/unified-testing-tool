package demo.v8;

import com.vaadin.data.provider.DataProvider;
import com.vaadin.navigator.View;
import com.vaadin.ui.Button;
import com.vaadin.ui.Grid;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.VerticalLayout;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Vaadin 8 copy of the parts of unified-test-demo's UsersView that the parity tests read: the same headers, texts
 * and ids (the demo's test ids are ids here).
 */
public class UsersView extends VerticalLayout implements View {

    static final int USER_COUNT = 120;

    public static final class User {
        private final String name;
        private final String email;
        private final String role;

        User(String name, String email, String role) {
            this.name = name;
            this.email = email;
            this.role = role;
        }

        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
    }

    public UsersView() {
        // lazy: more rows than one page, so reading far rows needs scrolling and loading
        Grid<User> users = new Grid<>();
        users.setId("users");
        users.addColumn(User::getName).setCaption("Name").setId("name");
        users.addColumn(User::getEmail).setCaption("Email").setId("email");
        users.addColumn(User::getRole).setCaption("Role").setId("role");
        users.addComponentColumn(u -> new Button("Edit", e -> Notification.show("Editing " + u.getName())))
                .setCaption("Actions");
        users.setDataProvider(DataProvider.fromCallbacks(
                query -> all().skip(query.getOffset()).limit(query.getLimit()),
                query -> (int) all().count()));
        users.setWidth("100%");
        // row details, as the demo's: a click on the row opens them, the next closes them
        users.setDetailsGenerator(u -> new HorizontalLayout(new Label("Details of " + u.getName()),
                new Button("Reset password", e -> Notification.show("Password reset for " + u.getName()))));
        // as the demo's: a click on a row, a double click
        users.addItemClickListener(e -> {
            if (e.getMouseEventDetails().isDoubleClick()) {
                Notification.show("Opened " + e.getItem().getName());
                return;
            }
            users.setDetailsVisible(e.getItem(), !users.isDetailsVisible(e.getItem()));
            Notification.show("Clicked " + e.getItem().getName());
        });

        // small, multi-select; the last column has no header text, only an id
        Grid<User> roles = new Grid<>();
        roles.setId("roles");
        roles.setSelectionMode(Grid.SelectionMode.MULTI);
        roles.addColumn(User::getRole).setCaption("Role").setId("role");
        // as the demo's: Role sorts, the column without header text doesn't
        roles.addColumn(User::getName).setCaption("").setId("owner").setSortable(false);
        roles.setItems(Arrays.asList(new User("Ada", "", "Admin"), new User("Bob", "", "Editor"),
                new User("Cy", "", "Viewer")));
        roles.setHeightByRows(3);

        Grid<User> archived = new Grid<>();
        archived.setId("archived");
        archived.addColumn(User::getName).setCaption("Name");
        archived.setItems(Collections.emptyList());
        // reshaping a grid from the server: a column comes and goes after a round trip
        Button archivedOn = new Button("Show archive date");
        archivedOn.addClickListener(e -> {
            if (archived.getColumn("archivedOn") == null) {
                archived.addColumn(User::getRole).setCaption("Archived on").setId("archivedOn");
                archivedOn.setCaption("Hide archive date");
            } else {
                archived.removeColumn("archivedOn");
                archivedOn.setCaption("Show archive date");
            }
        });

        addComponents(users, roles, archivedOn, archived);
    }

    private static Stream<User> all() {
        return IntStream.range(0, USER_COUNT).mapToObj(UsersView::user);
    }

    static User user(int i) {
        int n = i + 1;
        return new User("User " + n, "user" + n + "@example.com", n % 10 == 0 ? "Admin" : "Member");
    }
}
