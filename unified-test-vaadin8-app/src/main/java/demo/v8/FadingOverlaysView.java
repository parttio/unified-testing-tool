package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.Page;
import com.vaadin.ui.Button;
import com.vaadin.ui.Notification;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * Valo's fades of a window and a notification, held long enough for a test to read them midway: Valo's own take 100 to
 * 400 ms. {@code fading-overlays} holds the fade in, {@code fading-overlays/out} the fade out. Only the Vaadin 8
 * Testing Tool's own tests look at it; the Flow demo has no copy.
 */
public class FadingOverlaysView extends VerticalLayout implements View {

    /** Transparent for 5 s, then Valo's fade in. */
    private static final String SLOW_IN = ".valo .v-window[class*='animate-in'],"
            + " .valo .v-Notification[class*='animate-in'] { animation-delay: 5s; animation-fill-mode: backwards; }";

    /** A minute to fade out. No fade in: a window closed during it is removed at once, without fading out. */
    private static final String SLOW_OUT = ".valo .v-window[class*='animate-in'] { animation: none; }"
            + " .valo .v-window[class*='animate-out'] { animation-duration: 60s; }";

    public FadingOverlaysView() {
        addComponents(new Button("Open dialog", e -> openDialog()),
                new Button("Notify", e -> Notification.show("Order confirmed")));
    }

    @Override
    public void enter(ViewChangeEvent event) {
        Page.getCurrent().getStyles().add("out".equals(event.getParameters()) ? SLOW_OUT : SLOW_IN);
    }

    private static void openDialog() {
        Window window = new Window("Confirm order");
        window.setContent(new VerticalLayout(new Button("Confirm", e -> window.close())));
        window.center();
        UI.getCurrent().addWindow(window);
    }
}
