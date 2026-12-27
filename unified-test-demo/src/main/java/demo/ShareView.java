package demo;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Asks the browser for its address, or its title, and shows the answer: on Browserless nobody answers, unless the test does (#1226). */
@AnonymousAllowed
@Route("share")
public class ShareView extends VerticalLayout {

    public ShareView() {
        Span shared = new Span();
        add(new Button("Share", e -> UI.getCurrent().getPage()
                .fetchCurrentURL(url -> shared.setText("Shared " + url.getPath()))),
                new Button("Title", e -> shared.getElement().executeJs("return this.ownerDocument.title")
                        .then(String.class, title -> shared.setText("Shared as " + title))),
                shared);
    }
}
