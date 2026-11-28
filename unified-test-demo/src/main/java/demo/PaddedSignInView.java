package demo;

import com.vaadin.flow.component.login.LoginOverlay;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * A LoginOverlay, open when the view opens, whose title the application set with stray whitespace: the user reads
 * "Bakery staff" (#707).
 */
@AnonymousAllowed
@Route("padded-sign-in")
public class PaddedSignInView extends VerticalLayout {

    public PaddedSignInView() {
        LoginOverlay login = new LoginOverlay();
        login.setTitle(" Bakery  staff ");
        add(login);
        login.setOpened(true);
    }
}
