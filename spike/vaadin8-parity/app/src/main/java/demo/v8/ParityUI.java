package demo.v8;

import com.vaadin.annotations.Theme;
import com.vaadin.annotations.Title;
import com.vaadin.annotations.VaadinServletConfiguration;
import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.PushStateNavigation;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinServlet;
import com.vaadin.ui.UI;
import javax.servlet.annotation.WebServlet;

/** Paths like the Flow demo's routes (/profile, /users), through push-state navigation, not #! fragments. */
@Theme("valo")
@Title("Parity demo (Vaadin 8)")
@PushStateNavigation
public class ParityUI extends UI {

    @Override
    protected void init(VaadinRequest request) {
        Navigator navigator = new Navigator(this, this);
        navigator.addView("profile", ProfileView.class);
        navigator.addView("users", UsersView.class);
        navigator.addView("", ProfileView.class);
    }

    @WebServlet(urlPatterns = "/*", name = "ParityServlet", asyncSupported = true)
    @VaadinServletConfiguration(ui = ParityUI.class, productionMode = false)
    public static class Servlet extends VaadinServlet {
    }
}
