package demo.v8;

import com.vaadin.icons.VaadinIcons;
import com.vaadin.navigator.View;
import com.vaadin.server.ExternalResource;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.VerticalLayout;

/**
 * What only the Vaadin 8 Testing Tool's own tests look at, which the Flow demo has no copy of: the stand-in names of
 * nameless controls in their order (an image icon's alt before its tooltip, ADR 0034), a Label, a container found by
 * its id, and a component the first step of the tool doesn't support.
 */
public class StandInsView extends VerticalLayout implements View {

    /** A grey square, as an image icon: Vaadin 8 renders it as an {@code <img>} with the icon's alternate text. */
    private static final String SQUARE = "data:image/svg+xml;base64,"
            + "PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxNiIgaGVpZ2h0PSIxNiI+"
            + "PHJlY3Qgd2lkdGg9IjE2IiBoZWlnaHQ9IjE2IiBmaWxsPSIjODg4Ii8+PC9zdmc+";

    public StandInsView() {
        Label title = new Label("Stand-in names");

        // an image icon with an alt and a tooltip: the alt names it
        Button archive = new Button(new ExternalResource(SQUARE));
        archive.setIconAlternateText("Archive account");
        archive.setDescription("Move to the archive");
        archive.addClickListener(e -> Notification.show("Account archived"));

        // a font icon with only a tooltip: the tooltip names it
        Button print = new Button(VaadinIcons.PRINT);
        print.setDescription("Print profile");
        print.addClickListener(e -> Notification.show("Printing"));

        HorizontalLayout toolbar = new HorizontalLayout(archive, print, new Button("Refresh"));
        toolbar.setId("toolbar");

        Button refreshOutside = new Button("Refresh");

        // five more font icons named only by their tooltips: how long finding the last one by its tooltip takes
        // (#966)
        HorizontalLayout formatting = new HorizontalLayout();
        formatting.setId("formatting");
        VaadinIcons[] icons = {VaadinIcons.BOLD, VaadinIcons.ITALIC, VaadinIcons.UNDERLINE,
            VaadinIcons.STRIKETHROUGH, VaadinIcons.ALIGN_CENTER};
        String[] tooltips = {"Bold", "Italic", "Underline", "Strikethrough", "Center text"};
        for (int i = 0; i < icons.length; i++) {
            Button format = new Button(icons[i]);
            format.setDescription(tooltips[i]);
            String done = tooltips[i] + " applied";
            format.addClickListener(e -> Notification.show(done));
            formatting.addComponent(format);
        }

        addComponents(title, toolbar, refreshOutside, formatting, new CheckBox("Remember me"));
    }
}
