package demo;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** An AppLayout whose drawer toggle the application names itself (#1140). */
@AnonymousAllowed
@Route("named-drawer-toggle")
public class NamedDrawerToggleView extends AppLayout {

    public NamedDrawerToggleView() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Show or hide the menu");
        addToNavbar(toggle);
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Dashboard", "dashboard"));
        addToDrawer(nav);
        setContent(new Paragraph("Welcome"));
    }
}
