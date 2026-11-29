package demo;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * {@link ViewportView} on a late page, as on a slow CI runner (#760): every timer of 300 ms or more fires 400 ms
 * late, so Flow sends a window resize to the server well after its 300 ms debounce.
 */
@AnonymousAllowed
@Route("viewport-late")
public class LateViewportView extends ViewportView {

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        getElement().executeJs("""
                const setTimeout = window.setTimeout;
                window.setTimeout = (f, ms, ...rest) => setTimeout(f, ms >= 300 ? ms + 400 : ms, ...rest);""");
    }
}
