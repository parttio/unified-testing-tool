package com.vaadin.testing.unified.browserless.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedTest;
import com.vaadin.testing.unified.component.UnifiedLink;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Opening an address loads that page alone, as a browser does. Browserless Test shows the home view in every new
 * window, so each {@code navigate(..)} built the application's home view before the view it opened.
 */
class HomeViewTest {

    static int homeViews;

    @Route("")
    public static class HomeView extends Div {
        public HomeView() {
            homeViews++;
            add(new Span("home"));
        }
    }

    @Route("other")
    public static class OtherView extends Div {
        public OtherView() {
            Anchor link = new Anchor("other?window", "in a new window");
            link.setTarget("_blank");
            add(new Span("other"), link);
        }
    }

    @TempDir
    Path dir;

    private UnifiedTest test;
    private UnifiedPage page;

    @BeforeEach
    void open() {
        System.setProperty("vaadin.testing.evidence-dir", dir.toString());
        System.setProperty("vaadin.testing.browserless.view-packages", getClass().getPackageName());
        test = UnifiedTest.open("home", "view");
        page = test.page();
        // the window the test starts with shows the home view
        homeViews = 0;
    }

    @AfterEach
    void close() {
        test.close(false);
        System.clearProperty("vaadin.testing.browserless.view-packages");
        System.clearProperty("vaadin.testing.evidence-dir");
    }

    private String shown() {
        return page.findComponent(Span.class).getText();
    }

    @Test
    void openingAnotherViewDoesNotBuildTheHomeView() {
        page.navigate(OtherView.class);
        assertEquals("other", shown());
        page.navigate("other?again");
        assertEquals("other", shown());

        assertEquals(0, homeViews);
    }

    @Test
    void openingTheHomeViewBuildsItOnce() {
        page.navigate(OtherView.class);
        page.navigate(HomeView.class);

        assertEquals("home", shown());
        assertEquals(1, homeViews);
    }

    @Test
    void goingBackToAnOpenedPageBuildsThatPageAlone() {
        page.navigate(OtherView.class);
        page.navigate("other?again");
        page.goBack();

        assertEquals("other", shown());
        assertEquals(0, homeViews);
    }

    @Test
    void theApplicationStillNavigatesToTheHomeView() {
        page.navigate(OtherView.class);
        UI.getCurrent().navigate("");

        assertEquals("home", shown());
        assertEquals(1, homeViews);
    }

    @Test
    void aFragmentAloneOpensTheHomeView() {
        page.navigate(OtherView.class);
        page.navigate("/#section");

        assertEquals("home", shown());
        assertEquals(1, homeViews);
    }

    @Test
    void aLinkToANewWindowBuildsThatPageAlone() {
        page.navigate(OtherView.class);
        UnifiedPage opened = page.windowOpenedBy(() -> page.find(UnifiedLink.class).click());

        assertEquals("other", opened.findComponent(Span.class).getText());
        assertEquals(0, homeViews);
    }

    @Test
    void theSessionStaysSerializable() throws IOException {
        new ObjectOutputStream(OutputStream.nullOutputStream()).writeObject(VaadinSession.getCurrent());
    }
}
