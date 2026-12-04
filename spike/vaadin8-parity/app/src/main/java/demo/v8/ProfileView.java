package demo.v8;

import com.vaadin.icons.VaadinIcons;
import com.vaadin.navigator.View;
import com.vaadin.server.UserError;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

/** Vaadin 8 copy of unified-test-demo's ProfileView: the same captions and texts. */
public class ProfileView extends VerticalLayout implements View {

    public ProfileView() {
        TextField name = new TextField("Name");
        TextField email = new TextField("Email");
        email.setRequiredIndicatorVisible(true);
        TextField nickname = new TextField();
        nickname.setPlaceholder("Nickname");
        nickname.setId("nickname"); // Vaadin 8 has no test id: the DOM id stands in for it

        Button save = new Button("Save", e -> {
            if (email.getValue().trim().isEmpty()) {
                email.setComponentError(new UserError("Email is required"));
                return;
            }
            email.setComponentError(null);
            Notification.show("Saved " + name.getValue());
        });

        Button delete = new Button(VaadinIcons.TRASH);
        delete.addClickListener(e -> Notification.show("Account deleted"));
        delete.setIconAlternateText("Delete account");
        delete.setDescription("Delete account");

        Button disabled = new Button("Archive");
        disabled.setEnabled(false);

        addComponents(name, email, nickname, new HorizontalLayout(save, delete, disabled));
    }
}
