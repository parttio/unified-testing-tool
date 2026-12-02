package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * A newsletter sign-up whose save turns an invalid email down with an error notification that stays open, and
 * marks the field invalid: a failure after the save says what it changed instead ({@code Changed by}, #832).
 */
@AnonymousAllowed
@Route("newsletter")
public class NewsletterView extends VerticalLayout {

    public NewsletterView() {
        TextField email = new TextField("Email");
        email.setManualValidation(true);
        Button save = new Button("Save", e -> {
            if (email.getValue().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                email.setInvalid(false);
                Notification.show("Saved " + email.getValue());
            } else {
                email.setErrorMessage("Enter a valid email");
                email.setInvalid(true);
                Notification error = new Notification("Invalid email");
                error.addThemeVariants(NotificationVariant.LUMO_ERROR);
                error.setDuration(0);
                error.open();
            }
        });
        add(email, save);
    }
}
