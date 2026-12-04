package demo.v8;

import com.vaadin.icons.VaadinIcons;
import com.vaadin.navigator.View;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.VerticalLayout;

/**
 * Font icon buttons with neither an image alt nor a tooltip, which only the Name Map names (ADR 0034): the parity
 * tests' {@code vaadin8-name-map.txt} names one by a container and a position, one by a CSS selector, and leaves the
 * third out. Only the Vaadin 8 Testing Tool's own tests look at it.
 */
public class NameMapView extends VerticalLayout implements View {

    public NameMapView() {
        Label title = new Label("Name Map");

        Button settings = new Button(VaadinIcons.COG);
        settings.addClickListener(e -> Notification.show("Settings opened"));
        HorizontalLayout actions = new HorizontalLayout(new Button("Refresh"), settings);
        actions.setId("actions");

        Button share = new Button(VaadinIcons.SHARE);
        share.addStyleName("share");
        share.addClickListener(e -> Notification.show("Shared"));

        Button help = new Button(VaadinIcons.QUESTION);
        help.addClickListener(e -> Notification.show("Help opened"));

        addComponents(title, actions, share, help);
    }
}
