package demo.parity;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * The migrated twin of unified-test-vaadin8-app's sign-in view, for the Parity Check (#949): a LoginForm whose
 * listener welcomes the one user it knows and tells anyone else the password is wrong. A Vaadin 8 LoginForm has no
 * "Forgot password" button, so this one hides it.
 */
@AnonymousAllowed
@Route("parity-login")
public class ParityLoginView extends VerticalLayout {

    static final String USERNAME = "admin";
    static final String PASSWORD = "secret";

    public ParityLoginView() {
        Span title = new Span("Sign in");
        title.addClassName("v-label");
        LoginForm login = new LoginForm();
        login.setId("login");
        login.setForgotPasswordButtonVisible(false);
        login.addLoginListener(e -> {
            Notification.show(USERNAME.equals(e.getUsername()) && PASSWORD.equals(e.getPassword())
                    ? "Welcome " + USERNAME : "Wrong password");
            login.setEnabled(true); // a LoginForm disables itself on submit, so that it is posted once
        });
        add(title, login);
    }
}
