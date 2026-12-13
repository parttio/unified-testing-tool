package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Plain containers whose text an action changes, as the Unified Report's (#1162): a live panel whose Run button adds
 * an answer, a {@code div} with no role; a card whose Copy button shows its hidden line. The Findable View lists
 * neither the panel, the answer, the card nor the line.
 */
@AnonymousAllowed
@Route("plain-containers")
public class PlainContainersView extends VerticalLayout {

    public PlainContainersView() {
        Div live = new Div(new Paragraph("Live: held before step 2"));
        live.setId("live");
        live.add(new Button("Run step 2", e -> {
            Div answer = new Div("Card declined");
            answer.addClassName("answer");
            live.add(answer);
        }));

        Div line = new Div("mvn test -Dtest=CheckoutTest");
        line.addClassName("line");
        line.setVisible(false);
        Div card = new Div(new Paragraph("Recheck"), new Button("Copy the line", e -> line.setVisible(true)), line);
        card.setId("card");

        add(live, card);
    }
}
