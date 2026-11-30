package com.vaadin.testing.unified.spi;

import java.util.List;

/**
 * PROTOTYPE for #807, throwaway, never for main: the rows of one Grid that the Testing Tool has loaded, keyed by
 * Flow's data key (the DataCommunicator's KeyMapper key; in a browser, the item's {@code key} in vaadin-grid).
 *
 * @param name        the grid's name for the prototype's lines: its test id, aria-label or id, or null
 * @param total       the grid's row count (all rows, loaded or not)
 * @param first       the index of the first loaded row, or -1 when none is loaded
 * @param last        the index of the last loaded row, or -1
 * @param headers     the visible columns' header texts, in the Unified API's column order
 * @param rows        the loaded rows, in index order
 * @param source      where the rows came from, e.g. {@code active-range} or {@code cache}
 * @param scriptNanos time spent inside the browser script (or the in-memory read)
 */
public record PrototypeGridRows(String name, int total, int first, int last, List<String> headers, List<Row> rows,
        String source, long scriptNanos) {

    /**
     * One loaded row: its data key, its index (-1 for a tree grid's child row), its cells' texts (null where the
     * tool can't read the text) and its row state ({@code selected}, {@code details open}; empty when neither).
     */
    public record Row(String key, int index, List<String> cells, String state) {}
}
