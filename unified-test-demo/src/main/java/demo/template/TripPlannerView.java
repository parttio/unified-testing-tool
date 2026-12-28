package demo.template;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** The {@link TripPlanner} Template; the application opens its panels, and listens to them (#864). */
@AnonymousAllowed
@Route("trip-planner")
public class TripPlannerView extends VerticalLayout {

    private static final String OFFLINE = "trip-planner-offline";

    public TripPlannerView() {
        TripPlanner planner = new TripPlanner();
        Span status = new Span();
        status.setId("status");
        Span travel = new Span("Travel is shown");
        travel.setId("travel");
        VaadinSession session = VaadinSession.getCurrent(); // still offline when the page is loaded again
        planner.trip.addOpenedChangeListener(e -> {
            failWhenOffline(session);
            status.setText("Open panel: " + e.getOpenedPanel().map(p -> p.getSummaryText()).orElse("none"));
        });
        planner.travel.addOpenedChangeListener(e -> {
            if (e.isOpened()) {
                failWhenOffline(session);
            }
            travel.setText(e.isOpened() ? "Travel is shown" : "Travel is hidden");
        });
        add(planner, status, travel, new Button("Add a hotel", e -> planner.lodging.setOpened(true)),
                new Button("Go offline", e -> session.setAttribute(OFFLINE, true)));
    }

    private static void failWhenOffline(VaadinSession session) {
        if (session.getAttribute(OFFLINE) != null) {
            throw new IllegalStateException("The hotels are offline");
        }
    }
}
