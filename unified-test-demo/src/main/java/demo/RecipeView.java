package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * The pointer (#1137): a word whose definition shows while the pointer rests on it, and a recipe a double-click
 * marks as a favourite, both heard by the application's own listeners. Focus and full screen (#1138): a note the
 * application focuses when the user adds one, and a cook mode that puts the method in full screen on the user's
 * click, and leaves it on a double-click.
 */
@AnonymousAllowed
@Route("recipe")
public class RecipeView extends VerticalLayout {

    public RecipeView() {
        Span simmer = new Span("simmer");
        simmer.setId("simmer");
        Paragraph definition = new Paragraph("Simmer: cook just below the boil, with small bubbles.");
        Div glossary = new Div();
        simmer.getElement().addEventListener("mouseenter", e -> glossary.add(definition));
        simmer.getElement().addEventListener("mouseleave", e -> glossary.removeAll());
        Paragraph method = new Paragraph(new Span("Rinse the lentils, then "), simmer, new Span(" them for 20 minutes."));
        method.setId("method");

        H1 title = new H1("Lentil soup");
        Paragraph favourite = new Paragraph("Not a favourite");
        favourite.setId("favourite");
        title.addDoubleClickListener(e -> favourite.setText("A favourite"));

        TextField note = new TextField("Note");
        note.setVisible(false);
        Button addNote = new Button("Add a note", e -> {
            note.setVisible(true);
            note.focus();
        });

        // a browser lets a page enter full screen only on a user's gesture, so the page's own script does it; a
        // double-click on the method leaves it
        Button cookMode = new Button("Cook mode");
        cookMode.getElement().executeJs("""
                this.addEventListener('click', () => $0.requestFullscreen());
                $0.addEventListener('dblclick', () => document.fullscreenElement && document.exitFullscreen())""",
                method.getElement());

        add(title, favourite, method, glossary, new Paragraph("Serves four."), addNote, note, cookMode);
    }
}
