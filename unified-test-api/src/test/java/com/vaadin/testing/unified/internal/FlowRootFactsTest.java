package com.vaadin.testing.unified.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.spi.ElementFacts;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Facts without Flow's root element as an id keep everything else the adapter read (#881). */
class FlowRootFactsTest {

    private static final String ROOT = "ROOT-2521314";

    private static ElementFacts facts(String ancestorId, String id) {
        return new ElementFacts("Name", "text", "placeholder", "test-id", "accessible name", "ancestor-test-id",
                ancestorId, true, Map.of("data-kind", "person"), id, new ElementFacts.Node(1, 7),
                new ElementFacts.State(true, true, "Alan", false, false, null, false, true, false, null), 1,
                List.of(new ElementFacts.Node(1, 5), new ElementFacts.Node(1, 3)), true);
    }

    @Test
    void onlyTheAncestorsIdIsDroppedWhenItIsFlowsRoot() {
        assertEquals(List.of(facts(null, "name")), LookupFailures.withoutFlowRoot(List.of(facts(ROOT, "name"))));
    }

    @Test
    void onlyTheElementsOwnIdIsDroppedWhenItIsFlowsRoot() {
        assertEquals(List.of(facts("form", null)), LookupFailures.withoutFlowRoot(List.of(facts("form", ROOT))));
    }
}
