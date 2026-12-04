package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.ui.Label;
import com.vaadin.ui.LoginForm;
import com.vaadin.ui.Notification;
import com.vaadin.ui.VerticalLayout;

/**
 * Vaadin 8 copy of the demo's parity sign-in view: a LoginForm whose listener welcomes the one user it knows and
 * tells anyone else the password is wrong.
 */
public class LoginView extends VerticalLayout implements View {

    static final String USERNAME = "admin";
    static final String PASSWORD = "secret";

    public LoginView() {
        Label title = new Label("Sign in");
        LoginForm login = new LoginForm();
        login.setId("login");
        login.addLoginListener(e -> Notification.show(USERNAME.equals(e.getLoginParameter("username"))
                && PASSWORD.equals(e.getLoginParameter("password")) ? "Welcome " + USERNAME : "Wrong password"));
        addComponents(title, login);
    }
}
