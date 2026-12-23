package demo;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Images as a page has them (#1200): a logo named by its alt, a decorative one with an empty alt, and one inside a
 * link, which it names.
 */
@AnonymousAllowed
@Route("images")
public class ImagesView extends VerticalLayout {

    /** A transparent pixel, so an image is shown without a request for a file. */
    private static final String PIXEL = "data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7";

    public ImagesView() {
        add(new Image(PIXEL, "Liukuri"), new Image(PIXEL, ""),
                new Anchor("#prices", new Image(PIXEL, "Prices this week")));
    }
}
