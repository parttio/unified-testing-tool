package com.vaadin.testing.unified.spi;

import java.util.List;

/**
 * What the batched view of View Diffs reads of the page in one call ({@link AdapterSession#viewFacts}, #872, #880):
 * the page's path, and the facts of each query's matches.
 *
 * @param path  the page's path as {@link AdapterSession#currentPath} gives it at the same moment; null when it
 *              can't be read
 * @param facts each query's matches' facts, in the order of the queries
 */
public record ViewFacts(String path, List<List<ElementFacts>> facts) {
}
