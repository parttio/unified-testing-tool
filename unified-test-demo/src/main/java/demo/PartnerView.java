package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * A page that asks for nothing outside the application, until the user shows the partner's logo, which comes from
 * the partner's CDN (#1131).
 */
@AnonymousAllowed
@Route("partner")
public class PartnerView extends VerticalLayout {

    /** Where the partner's logo comes from: outside the application. */
    static final String LOGO = "https://cdn.example.com/partner-logo.png";

    public PartnerView() {
        Paragraph about = new Paragraph("We work with a partner.");
        Button show = new Button("Show the partner logo");
        show.addClickListener(e -> {
            add(new Image(LOGO, "Partner logo"));
            about.setText("Our partner's logo is shown.");
        });
        add(about, show);
    }
}
