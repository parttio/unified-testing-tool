package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.data.provider.DataKeyMapper;
import com.vaadin.flow.data.renderer.NumberRenderer;
import com.vaadin.flow.data.renderer.Renderer;
import com.vaadin.flow.data.renderer.Rendering;
import com.vaadin.flow.dom.Element;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Which grid columns Browserless can read the text of: GridTester reads null for the others (#692). */
class BrowserlessGridAccessTest {

    /** An application's own renderer, as the one in #692: neither a component renderer nor a value column. */
    static class ValueRenderer extends Renderer<String> {
        @Override
        public Rendering<String> render(Element container, DataKeyMapper<String> keyMapper, String rendererName) {
            return Optional::empty; // draws nothing: only its class matters here
        }
    }

    @Test
    void anApplicationsOwnRendererFailsNamingItAndRequiresBrowser() {
        Grid<String> grid = new Grid<>();
        Grid.Column<String> column = grid.addColumn(new ValueRenderer());

        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> BrowserlessGridAccess.checkTextReadable(column, "column “Status”"));

        assertEquals("Browserless can't read the text of column “Status”: its renderer, ValueRenderer, draws the"
                + " cells in the browser. Annotate the test with @RequiresBrowser to skip it here; on Browserless,"
                + " check the row's item through the Escape Hatch: Grid.getGenericDataView().", e.getMessage());
    }

    @Test
    void valueComponentAndBasicRendererColumnsAreRead() {
        Grid<String> grid = new Grid<>();

        assertDoesNotThrow(() -> BrowserlessGridAccess.checkTextReadable(grid.addColumn(s -> s), "a"));
        assertDoesNotThrow(() -> BrowserlessGridAccess.checkTextReadable(grid.addComponentColumn(Span::new), "b"));
        assertDoesNotThrow(() -> BrowserlessGridAccess.checkTextReadable(
                grid.addColumn(new NumberRenderer<>(String::length, "%d")), "c"));
    }
}
