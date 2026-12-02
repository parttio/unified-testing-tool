package com.vaadin.testing.unified.spi;

import com.vaadin.flow.data.provider.SortDirection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The rows of one Grid that the Testing Tool has loaded, for a View Diff (ADR 0027, #828), read without scrolling or
 * loading anything: Browserless the DataCommunicator's active range, a browser the items vaadin-grid holds in its
 * cache. Each row is keyed by Flow's data key, the key the DataCommunicator gives its item.
 *
 * @param rows the loaded rows, in index order
 * @param sortOrder the sorted columns, the first sorted by first; empty when the grid isn't sorted
 */
public record GridRows(List<Row> rows, List<Sort> sortOrder) {

    public GridRows {
        rows = List.copyOf(rows);
        sortOrder = List.copyOf(sortOrder);
    }

    /**
     * One loaded row.
     *
     * @param key Flow's data key of its item
     * @param index its index in the grid
     * @param cells the text of each column {@link GridAccess#columnHeaders()} lists, in that order; null where the
     *        Testing Tool can't read it without drawing the row: a component column of a row a browser hasn't
     *        rendered, a LitRenderer column on Browserless
     * @param selected whether it is selected
     * @param detailsOpen whether its details are open
     */
    public record Row(String key, int index, List<String> cells, boolean selected, boolean detailsOpen) {
        public Row {
            cells = Collections.unmodifiableList(new ArrayList<>(cells));
        }
    }

    /**
     * One sorted column.
     *
     * @param column its index among the columns {@link GridAccess#columnHeaders()} lists
     */
    public record Sort(int column, SortDirection direction) {
    }
}
