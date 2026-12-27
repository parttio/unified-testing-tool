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

/**
 * Paths like the Flow demo's routes ({@code /profile}, {@code /users}), through push-state navigation. Its twin,
 * {@link FragmentUI}, serves the same views with {@code #!} fragments, as most Vaadin 8 applications do (ADR 0032).
 */
@Theme("valo")
@Title("Parity demo (Vaadin 8)")
@PushStateNavigation
public class ParityUI extends UI {

    @Override
    protected void init(VaadinRequest request) {
        addViews(new Navigator(this, this));
    }

    /** The views, by the paths of the migrated application's routes. */
    static void addViews(Navigator navigator) {
        navigator.addView("profile", ProfileView.class);
        navigator.addView("users", UsersView.class);
        navigator.addView("stand-ins", StandInsView.class);
        navigator.addView("fading-overlays", FadingOverlaysView.class);
        navigator.addView("parity-fields", FieldsView.class);
        navigator.addView("parity-widgets", WidgetsView.class);
        navigator.addView("parity-upload", UploadView.class);
        navigator.addView("parity-login", LoginView.class);
        navigator.addView("name-map", NameMapView.class);
        navigator.addView("parity-owners", OwnersView.class);
        navigator.addView("parity-pet", PetView.class);
        navigator.addView("parity-pointer", PointerView.class);
        navigator.addView("", ProfileView.class);
    }

    @WebServlet(urlPatterns = "/*", name = "ParityServlet", asyncSupported = true)
    @VaadinServletConfiguration(ui = ParityUI.class, productionMode = false)
    public static class Servlet extends VaadinServlet {
    }
}
