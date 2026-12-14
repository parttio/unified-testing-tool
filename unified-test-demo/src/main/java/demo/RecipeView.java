package demo;

import com.vaadin.flow.component.ClickNotifier;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.Switch;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The pointer (#1137): a word whose definition shows while the pointer rests on it, and a recipe a double-click
 * marks as a favourite, where a single click only hints at the double-click (#1155), all heard by the application's
 * own listeners. A click bubbles to its ancestors' click listeners (#1168): a step ticked off by a click on its words,
 * and a card, a Composite, that hears the click on its button once. Ticking an ingredient off the shopping list,
 * picking a stock and switching soaking on are clicks too (#1178), heard by the component and the list around it.
 * Focus and full screen (#1138): a note the application focuses when the user adds one, and a cook mode: a
 * double-click puts the method in full screen, and another leaves it. Where a component is (#1136): the ingredients
 * come before the method, and a label marks the pot on the photo of the dish, at a quarter across and halfway down,
 * whatever the photo's size.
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
        // a single click only hints at the double-click (#1155): a browser runs one listener or the other
        title.addSingleClickListener(e -> favourite.setText("Double-click to keep it as a favourite"));
        title.addDoubleClickListener(e -> favourite.setText("A favourite"));

        // a tip a click marks as read and a double-click pins: a section has no Browserless tester of its own (#1155)
        Paragraph tipState = new Paragraph("Tip unread");
        tipState.setId("tip-state");
        Section tip = new Section(new Paragraph("Tip: add a squeeze of lemon at the end."));
        tip.addSingleClickListener(e -> tipState.setText("Tip read"));
        tip.addDoubleClickListener(e -> tipState.setText("Tip pinned"));

        // a step of the method a click anywhere on it ticks off: the click bubbles from the words to the step (#1168)
        Paragraph stepState = new Paragraph("Step to do");
        stepState.setId("step-state");
        Div step = new Div(new Span("Chop the onion"));
        step.setId("step");
        step.addClickListener(e -> stepState.setText("Step done"));
        // a listener on the button and on the card around it, a Composite: each hears the click once (#1168)
        Paragraph heard = new Paragraph("Nothing heard");
        heard.setId("heard");
        Button save = new Button("Save the recipe", e -> heard.setText("Heard by the button"));
        RecipeCard card = new RecipeCard(save);
        card.addClickListener(e -> heard.setText(heard.getText() + ", then the card"));

        // the shopping list: checking an ingredient off is a click, heard by the checkbox, then by the list (#1178)
        Paragraph shopping = new Paragraph("Nothing heard");
        shopping.setId("shopping");
        List<String> heardBy = new ArrayList<>();
        Consumer<String> hear = who -> {
            heardBy.add(who);
            shopping.setText("Heard by " + String.join(", then ", heardBy));
        };
        Checkbox lentils = new Checkbox("Red lentils");
        lentils.addClickListener(e -> hear.accept("the checkbox"));
        // a single click runs no double-click listener, on a checkbox too (#1155)
        lentils.addDoubleClickListener(e -> hear.accept("a double-click"));
        RadioButtonGroup<String> stock = new RadioButtonGroup<>("Stock", "Vegetable", "Chicken");
        stock.getElement().addEventListener("click", e -> hear.accept("the stock"));
        Switch soak = new Switch("Soak overnight");
        soak.addClickListener(e -> hear.accept("the switch"));
        Div shoppingList = new Div(lentils, stock, soak);
        shoppingList.addClickListener(e -> hear.accept("the list"));

        TextField note = new TextField("Note");
        note.setVisible(false);
        Button addNote = new Button("Add a note", e -> {
            note.setVisible(true);
            note.focus();
        });

        // cook mode: a browser lets a page enter full screen only on a user's gesture, so the page's own script does
        // it, on a double-click, which every browser Testing Tool makes a real one
        method.getElement().executeJs("""
                this.addEventListener('dblclick', () => document.fullscreenElement
                    ? document.exitFullscreen() : this.requestFullscreen())""");

        Paragraph ingredients = new Paragraph("Red lentils, an onion, a litre of stock.");
        ingredients.setId("ingredients");

        // the photo of the dish, with the pot marked at fractions of it, as a box drawn over a picture is
        Span pot = new Span("the pot");
        pot.setId("pot");
        pot.getStyle().set("position", "absolute").set("left", "25%").set("top", "50%").set("width", "50%")
                .set("height", "25%").set("outline", "2px solid orange");
        Div photo = new Div(pot);
        photo.setId("photo");
        photo.getStyle().set("position", "relative").set("width", "320px").set("height", "180px")
                .set("background", "linear-gradient(#d9a066, #8a4b2a)");

        add(title, favourite, photo, ingredients, method, glossary, new Paragraph("Serves four."), tip, tipState, step, stepState,
                card, heard, shoppingList, shopping, addNote, note);
    }

    /** A card around a recipe's actions: a Composite, whose element is its content's (#1168). */
    static class RecipeCard extends Composite<Div> implements ClickNotifier<RecipeCard> {
        RecipeCard(Component... actions) {
            getContent().add(actions);
        }
    }
}
