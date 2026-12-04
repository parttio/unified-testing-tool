package demo.v8;

import com.vaadin.icons.VaadinIcons;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.Page;
import com.vaadin.server.UserError;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

/** Vaadin 8 copy of unified-test-demo's ProfileView: the same captions, texts and title. */
public class ProfileView extends VerticalLayout implements View {

    public ProfileView() {
        TextField name = new TextField("Name");
        TextField email = new TextField("Email");
        email.setRequiredIndicatorVisible(true);
        TextField nickname = new TextField();
        nickname.setPlaceholder("Nickname");
        nickname.setId("nickname"); // Vaadin 8 has no test id: the Vaadin 8 Testing Tool matches withTestId on the id

        Button save = new Button("Save", e -> {
            if (email.getValue().trim().isEmpty()) {
                email.setComponentError(new UserError("Email is required"));
                return;
            }
            email.setComponentError(null);
            Notification.show("Saved " + name.getValue());
        });

        // an icon-only button: Vaadin 8 renders no accessible name for it, so the Vaadin 8 Testing Tool takes its
        // tooltip as a stand-in (ADR 0034); the migrated application has an aria-label with the same text. A font
        // icon renders no alt, so setIconAlternateText doesn't name it.
        Button delete = new Button(VaadinIcons.TRASH);
        delete.addClickListener(e -> Notification.show("Account deleted"));
        delete.setDescription("Delete account");

        Button disabled = new Button("Archive");
        disabled.setEnabled(false);

        addComponents(name, email, nickname, new HorizontalLayout(save, delete, disabled));
    }

    @Override
    public void enter(ViewChangeEvent event) {
        Page.getCurrent().setTitle("Profile");
    }
}
