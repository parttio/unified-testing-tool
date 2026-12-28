package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import java.util.List;
import java.util.Objects;

/**
 * The panel of an accordion that a browser shows open (#864). When the page is shown it is the accordion's opened
 * panel, whatever the panels' own {@code opened} says. After that, what the application changes wins, the accordion's
 * index or a panel's {@code opened}: in a browser each follows the other, but Browserless has no browser to do it. So
 * the last state seen is kept with the accordion, and each lookup compares it with the current one ({@link #of}).
 *
 * <p>A call that changes nothing on the server isn't seen: {@code panel.setOpened(false)} on the first panel, which only
 * a browser reports as opened.
 */
final class OpenPanel {
    /** The panel shown open; null when all are closed. */
    private AccordionPanel shown;
    private AccordionPanel byIndex;
    private List<AccordionPanel> opened;

    private OpenPanel(Accordion accordion) {
        show(accordion, accordion.getOpenedPanel().orElse(null));
    }

    /** The accordion's open panel now, or null; remembers the accordion's state for the next call. */
    static AccordionPanel of(Accordion accordion) {
        OpenPanel state = ComponentUtil.getData(accordion, OpenPanel.class);
        if (state == null) {
            state = new OpenPanel(accordion);
            ComponentUtil.setData(accordion, OpenPanel.class, state);
        } else {
            state.follow(accordion);
        }
        return state.shown;
    }

    /** Remembers the accordion's state, before the application changes it. */
    static void see(Component component) {
        if (component instanceof Accordion accordion) {
            of(accordion);
        }
    }

    /** The user opened or closed a panel: the accordion's index says which, also when a listener then changed it. */
    static void toggled(Accordion accordion) {
        ComponentUtil.setData(accordion, OpenPanel.class, new OpenPanel(accordion));
    }

    private void follow(Accordion accordion) {
        AccordionPanel index = accordion.getOpenedPanel().orElse(null);
        if (!Objects.equals(index, byIndex)) {
            show(accordion, index);
            return;
        }
        List<AccordionPanel> before = opened;
        AccordionPanel next = openedPanels(accordion).stream().filter(p -> !before.contains(p))
                .reduce((first, last) -> last).orElse(shown);
        if (next != null && next == shown && before.contains(next) && !next.isOpened()) {
            next = null;
        }
        show(accordion, next);
    }

    private void show(Accordion accordion, AccordionPanel panel) {
        shown = panel;
        byIndex = accordion.getOpenedPanel().orElse(null);
        opened = openedPanels(accordion);
    }

    private static List<AccordionPanel> openedPanels(Accordion accordion) {
        return accordion.getChildren().filter(AccordionPanel.class::isInstance).map(AccordionPanel.class::cast)
                .filter(AccordionPanel::isOpened).toList();
    }
}
