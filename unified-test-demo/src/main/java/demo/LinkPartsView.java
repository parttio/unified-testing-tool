package demo;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Links made of parts (#1134): a menu whose items are each a label and a count, two of them the same count, as a side navigation or a report's
 * menu has them. A test looks inside a link to read its count.
 */
@AnonymousAllowed
@Route("link-parts")
public class LinkPartsView extends VerticalLayout {
    public LinkPartsView() {
        Nav menu = new Nav(item("Messages", "3", ProfileView.class), item("Tasks", "3", NoteView.class),
                item("Team", "12", PeopleView.class));
        menu.getElement().setAttribute("aria-label", "Menu");
        add(menu);
    }

    private static RouterLink item(String label, String count, Class<? extends com.vaadin.flow.component.Component> to) {
        Span number = new Span(count);
        number.addClassName("count");
        RouterLink link = new RouterLink();
        link.setRoute(to);
        link.add(new Span(label), new Text(" "), number);
        return link;
    }
}
