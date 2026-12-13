package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.List;

/**
 * States a page marks with ARIA, as the Unified Report marks them (#1135): video chapters, the picked one
 * {@code aria-pressed}; a list of steps ({@code role="option"}), the picked one {@code aria-selected} and the
 * current one {@code aria-current="step"}, moved by Next; Help, {@code aria-expanded} once it shows its tip, a
 * {@code role="tooltip"} div added then.
 */
@AnonymousAllowed
@Route("aria-states")
public class AriaStatesView extends VerticalLayout {

    public AriaStatesView() {
        List<Button> chapters = List.of(new Button("Open"), new Button("Pay"));
        chapters.forEach(chapter -> chapter.addClickListener(e -> chapters
                .forEach(c -> c.getElement().setAttribute("aria-pressed", String.valueOf(c == chapter)))));
        chapters.get(0).getElement().setAttribute("aria-pressed", "true");
        chapters.get(1).getElement().setAttribute("aria-pressed", "false");

        List<ListItem> steps = List.of(new ListItem("Step 1"), new ListItem("Step 2"));
        steps.forEach(step -> step.getElement().setAttribute("role", "option"));
        UnorderedList list = new UnorderedList(steps.toArray(ListItem[]::new));
        list.getElement().setAttribute("role", "listbox");
        list.getElement().setAttribute("aria-label", "Steps");
        pick(steps, 0);
        Button next = new Button("Next", e -> pick(steps, 1));

        // added when shown: Flow sends a component it hides to a browser without its role and text
        Div tip = new Div("A View Change: what an action changed");
        tip.getElement().setAttribute("role", "tooltip");
        Button help = new Button("Help", e -> {
            add(tip);
            e.getSource().getElement().setAttribute("aria-expanded", "true");
        });
        help.getElement().setAttribute("aria-expanded", "false");

        add(chapters.get(0), chapters.get(1), list, next, help);
    }

    private static void pick(List<ListItem> steps, int picked) {
        for (int i = 0; i < steps.size(); i++) {
            steps.get(i).getElement().setAttribute("aria-selected", String.valueOf(i == picked));
            if (i == picked) {
                steps.get(i).getElement().setAttribute("aria-current", "step");
            } else {
                steps.get(i).getElement().removeAttribute("aria-current");
            }
        }
    }
}
