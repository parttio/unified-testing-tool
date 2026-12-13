package demo;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Decorations a screen reader skips, as the Unified Report draws them (#1132): Help's “?” marker, an empty span
 * drawn by CSS and hidden from assistive technology; a named button's icon, an empty span of its own; a badge
 * inside a box hidden from assistive technology; a screenshot link named by its image's alt, with a target box
 * inside it (#1146); and, beside them, one button with no name at all, the only Unnamed
 * Control here.
 */
@AnonymousAllowed
@Route("decorations")
public class DecorationsView extends VerticalLayout {

    /** A transparent pixel, so an image names a link without a request for a file. */
    private static final String PIXEL = "data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7";

    public DecorationsView() {
        NativeButton help = new NativeButton();
        help.add(marker("help-marker", true), new Span("Help"));

        NativeButton save = new NativeButton();
        save.add(marker("save-icon", false), new Span("Save"));

        Div hidden = new Div(marker("hidden-badge", false));
        hidden.getElement().setAttribute("aria-hidden", "true");

        NativeButton close = new NativeButton();
        close.getElement().setAttribute("data-testid", "close");
        close.getStyle().set("min-width", "2em").set("min-height", "2em");

        // a screenshot link, named by its image's alt, with the step's target boxed over it (#1146)
        Anchor shot = new Anchor("#shot", new Image(PIXEL, "The page after step 2"), marker("shot-target", false));
        shot.getStyle().set("display", "inline-block").set("min-width", "2em").set("min-height", "2em");

        add(help, save, hidden, shot, close);
    }

    /** An empty span drawn as a box, so a browser sees it: a marker or an icon. */
    private static Span marker(String id, boolean ariaHidden) {
        Span marker = new Span();
        marker.setId(id);
        marker.getStyle().set("display", "inline-block").set("width", "1em").set("height", "1em");
        if (ariaHidden) {
            marker.getElement().setAttribute("aria-hidden", "true");
        }
        return marker;
    }
}
