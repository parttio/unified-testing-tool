package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Route;
import com.vaadin.testing.unified.UnifiedTest;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A test opened with {@link UnifiedTest} has no test class to find the views next to (#1206). */
class BrowserlessWithoutATestClassTest {

    @Route("without-a-test-class")
    public static class FoundView extends Div {
        public FoundView() {
            add(new Span("found"));
        }
    }

    @TempDir
    Path dir;

    @AfterEach
    void clear() {
        System.clearProperty(BrowserlessAdapter.VIEW_PACKAGES);
        System.clearProperty("vaadin.testing.evidence-dir");
    }

    @Test
    void findsTheViewsInTheConfiguredPackages() {
        System.setProperty("vaadin.testing.evidence-dir", dir.toString());
        System.setProperty(BrowserlessAdapter.VIEW_PACKAGES, getClass().getPackageName());
        UnifiedTest test = UnifiedTest.open("views", "in the configured packages");
        try {
            test.page().navigate("without-a-test-class");
            assertEquals("found", test.page().findComponent(Span.class).getText());
        } finally {
            test.close(false);
        }
    }

    @Test
    void saysWhichSettingTellsWhereTheViewsAre() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> UnifiedTest.open("views", "nowhere"));
        assertTrue(e.getMessage().contains(BrowserlessAdapter.VIEW_PACKAGES), e.getMessage());
    }
}
