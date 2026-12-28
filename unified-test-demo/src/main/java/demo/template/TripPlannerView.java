package demo.template;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** The {@link TripPlanner} Template; the application opens its panels, and listens to them (#864). */
@AnonymousAllowed
@Route("trip-planner")
public class TripPlannerView extends VerticalLayout {

    public TripPlannerView() {
        TripPlanner planner = new TripPlanner();
        Span status = new Span();
        status.setId("status");
        Span travel = new Span("Travel is shown");
        travel.setId("travel");
        boolean[] offline = new boolean[1];
        planner.trip.addOpenedChangeListener(e -> {
            if (offline[0]) {
                throw new IllegalStateException("The hotels are offline");
            }
            status.setText("Open panel: " + e.getOpenedPanel().map(p -> p.getSummaryText()).orElse("none"));
        });
        planner.travel.addOpenedChangeListener(e -> travel.setText(e.isOpened() ? "Travel is shown" : "Travel is hidden"));
        add(planner, status, travel, new Button("Add a hotel", e -> planner.lodging.setOpened(true)),
                new Button("Go offline", e -> offline[0] = true));
    }
}
