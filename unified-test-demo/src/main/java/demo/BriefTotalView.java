package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Shows a total, a wrong one, in a notification that closes after half a second: in a browser it closes while a
 * check on its text waits, which still fails on the text it showed, with it under the click's View Changes (#1072).
 */
@AnonymousAllowed
@Route("brief-total")
public class BriefTotalView extends VerticalLayout {

    public BriefTotalView() {
        add(new Button("Compute total", e -> Notification.show("Total: 34.20 €", 500, Notification.Position.BOTTOM_START)));
    }
}
