package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Buttons with text in a named slot (#283): a prefix and a suffix are children like any other, so their text is
 * part of the button's text, in DOM order, on every Testing Tool.
 */
@AnonymousAllowed
@Route("slotted-text")
public class SlottedTextView extends VerticalLayout {

    public SlottedTextView() {
        Button numbered = new Button("Save");
        numbered.setPrefixComponent(new Span("1."));
        Button counted = new Button("Inbox");
        counted.setSuffixComponent(new Span("(3)"));
        add(numbered, counted);
    }
}
