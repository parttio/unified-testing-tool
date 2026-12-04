package demo.v8;

import com.vaadin.annotations.Theme;
import com.vaadin.annotations.Title;
import com.vaadin.annotations.VaadinServletConfiguration;
import com.vaadin.navigator.Navigator;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinServlet;
import com.vaadin.ui.UI;
import javax.servlet.annotation.WebServlet;

/**
 * The same views as {@link ParityUI}, under {@code /fragment/}, navigated with {@code #!} fragments
 * ({@code /fragment/#!profile}): the Vaadin 8 Testing Tool's path conversion with
 * {@code vaadin.testing.vaadin8.fragment-navigation=true} (ADR 0032).
 */
@Theme("valo")
@Title("Parity demo (Vaadin 8, #! fragments)")
public class FragmentUI extends UI {

    @Override
    protected void init(VaadinRequest request) {
        ParityUI.addViews(new Navigator(this, this));
    }

    @WebServlet(urlPatterns = "/fragment/*", name = "FragmentServlet", asyncSupported = true)
    @VaadinServletConfiguration(ui = FragmentUI.class, productionMode = false)
    public static class Servlet extends VaadinServlet {
    }
}
