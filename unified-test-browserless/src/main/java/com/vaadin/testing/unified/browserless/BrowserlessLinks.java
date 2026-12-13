package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouteConfiguration;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.testing.unified.spi.LinkAccess;
import com.vaadin.testing.unified.UnifiedElement;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Following a link on Browserless, which has no browser to do it: a link to a route of the application navigates to
 * that route, as Browserless Test's {@code RouterLinkTester} and {@code AnchorTester} do. A link that leaves the
 * application can't be followed, nor one that opens another window, unless the test follows it into that window
 * ({@code windowOpenedBy}, #1129). The one place the adapter follows a link: a Wrapper whose
 * component holds a link reaches it through {@link LinkAccess} on the link.
 */
record BrowserlessLinks(BrowserlessSession session, Component link) implements LinkAccess {

    /** The {@code href} as the application set it: {@code getHref()}, which a disabled Anchor still keeps. */
    private String href() {
        if (link instanceof RouterLink routerLink) {
            return routerLink.getHref();
        }
        if (link instanceof Anchor anchor) {
            return anchor.getHref();
        }
        if (link instanceof SideNavItem item) {
            return item.getPath() == null ? "" : item.getPath(); // the item's own <a> goes there in a browser
        }
        String href = link.getElement().getAttribute("href");
        return href == null ? "" : href;
    }

    /** The link's {@code target}, when it opens another window: {@code _blank}, or a window's name; else null. */
    private String newWindowTarget() {
        String target = link instanceof SideNavItem item ? item.getTarget() : link.getElement().getAttribute("target");
        return target != null && !target.isBlank() && !List.of("_self", "_top", "_parent").contains(target) ? target
                : null;
    }

    @Override
    public Optional<String> unfollowable() {
        String target = newWindowTarget();
        if (target != null && !session.opensWindows()) {
            return Optional.of("opens another window (target=“" + target + "”)");
        }
        String href = href();
        URI uri;
        try {
            uri = URI.create(href);
        } catch (IllegalArgumentException e) {
            return Optional.of("has an href that is not a URL (“" + href + "”)");
        }
        if (uri.getScheme() != null || uri.getRawAuthority() != null) {
            return Optional.of("leaves the application (“" + href + "”)");
        }
        if (RouteConfiguration.forSessionScope().getRoute(path(uri)).isEmpty()) {
            return Optional.of("goes to “" + href + "”, which is not a route of the application (a servlet path,"
                    + " a file or a download)");
        }
        return Optional.empty();
    }

    @Override
    public void follow() {
        URI uri = URI.create(href());
        if (newWindowTarget() != null) {
            // the opener stays where it is; the new window loads the route, as navigate(..) opens it (#1129)
            session.act(link, () -> {
                BrowserlessPointer.click(link); // a browser's click bubbles before it follows the link (#1168)
                session.openFromLink(path(uri) + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery()));
            });
            return;
        }
        session.act(link, () -> {
            BrowserlessPointer.click(link); // a browser's click bubbles before it follows the link (#1168)
            // what RouterLinkTester.navigate() and AnchorTester.navigate() do, with an absolute path ("/users") too
            session.window().getUI().navigate(path(uri), QueryParameters.fromString(uri.getRawQuery()));
            session.window().roundTrip();
        });
    }

    /**
     * The link {@code holder} holds, which a user's click on it lands on: its only {@code <a>} (a {@code RouterLink},
     * an {@code Anchor}), at any depth. Empty when it has none, or several.
     */
    static Optional<UnifiedElement> heldBy(BrowserlessSession session, Component holder) {
        List<Component> links = new ArrayList<>();
        collectLinks(holder, links);
        return links.size() == 1 ? Optional.of(new BrowserlessElement(session, links.get(0))) : Optional.empty();
    }

    private static void collectLinks(Component parent, List<Component> links) {
        parent.getChildren().forEach(child -> {
            if ("a".equals(child.getElement().getTag())) {
                links.add(child);
            } else {
                collectLinks(child, links);
            }
        });
    }

    /** The route path: relative to the application, as {@code UI.navigate(..)} takes it. */
    private static String path(URI uri) {
        String path = uri.getPath() == null ? "" : uri.getPath();
        return path.startsWith("/") ? path.substring(1) : path;
    }
}
