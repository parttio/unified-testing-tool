package com.vaadin.testing.unified.spi;

import java.util.Optional;

/**
 * A Unified Element whose accessible name may be a stand-in its Testing Tool gave it, because the application renders
 * none: the Vaadin 8 Testing Tool's nameless controls, named by their image's alt, their tooltip or the Name Map
 * (ADR 0034). The Findable View and the Near Misses say where such a name came from, and {@code user-steps.json}
 * records it on a User Step whose lookup matched the element by it ({@code nameFrom}). Read without a round trip:
 * the Testing Tool knows it from the facts or the lookup it read the name with.
 */
public interface StandInNameSource {

    /**
     * Where the element's stand-in name came from, in words that complete "name from …": {@code its image's alt},
     * {@code its tooltip}, {@code the Name Map}; empty when the application renders its name, or it has none.
     */
    Optional<String> standInNameSource();

    /**
     * Where the name a lookup matched the element by came from, when that name is a stand-in: {@code alt},
     * {@code tooltip} or {@code nameMap}, as {@code user-steps.json} records it on the Step Target
     * ({@code nameFrom}). Empty when no lookup matched the element by its accessible name, or the name it matched is
     * one the application renders.
     */
    default Optional<String> matchedNameFrom() {
        return Optional.empty();
    }

    /** {@link #matchedNameFrom()} of an element, or empty: what the User Step's Step Target records. */
    static Optional<String> matchedNameFrom(Object element) {
        if (!(element instanceof StandInNameSource source)) {
            return Optional.empty();
        }
        try {
            return source.matchedNameFrom();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    /** {@code name from the Name Map}, or empty: what the Findable View and the Near Misses add to the element. */
    static Optional<String> describe(Object element) {
        if (!(element instanceof StandInNameSource source)) {
            return Optional.empty();
        }
        try {
            return source.standInNameSource().map(from -> "name from " + from);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
