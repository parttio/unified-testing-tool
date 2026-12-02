package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.internal.TestRun;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The path a View Diff's view reads, in a browser in the same call as its components (#880), is the page's current
 * path, as the path checks read it, on every Testing Tool.
 */
@UnifiedSpringBootTest
class ViewPathTest {

    @Test
    @DisplayName("The view's path is the current path after opening a path with a query string")
    void afterOpeningAPathWithAQueryString(UnifiedPage page) {
        page.navigate("profile?tab=2");

        assertViewPathIsCurrentPath(page, "profile");
    }

    @Test
    @DisplayName("The view's path is the current path after the client-side router follows a link")
    void afterARouterLink(UnifiedPage page) {
        page.navigate(LinksView.class);
        assertViewPathIsCurrentPath(page, "links");

        page.find(UnifiedLink.class).withText("Profile").click();

        assertViewPathIsCurrentPath(page, "profile");
    }

    @Test
    @DisplayName("The view's path is the current path after the server navigates the page")
    void afterAServerSideNavigation(UnifiedPage page) {
        page.navigate(HomeView.class);

        page.find(UnifiedButton.class).withText("Go to profile").click();

        assertViewPathIsCurrentPath(page, "profile");
    }

    private static void assertViewPathIsCurrentPath(UnifiedPage page, String expected) {
        TestRun run = ((UnifiedPageImpl) page).run();
        String viewPath = ViewDiff.View.of(run).path();
        assertEquals(run.session().currentPath(), viewPath);
        assertEquals(expected, viewPath);
    }
}
