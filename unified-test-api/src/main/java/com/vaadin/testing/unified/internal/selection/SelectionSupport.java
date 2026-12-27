package com.vaadin.testing.unified.internal.selection;

import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.internal.LazyElement;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.internal.failures.ItemFailures;
import com.vaadin.testing.unified.internal.steps.StepTarget;
import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.internal.failures.FailureParts;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.util.List;
import java.util.stream.Collectors;

/** Selection field behaviour shared by the selection wrappers: Auto-Wait, then verify the result. */
public final class SelectionSupport {
    private SelectionSupport() {}

    public static SelectionAccess access(UnifiedWrapper field) {
        return field.element().unwrap(SelectionAccess.class);
    }

    public static void select(UnifiedWrapper field, String label) {
        LazyElement element = Wrappers.lazyElementOf(field);
        element.act("select \"" + label + "\" in", e -> {
            SelectionAccess access = e.unwrap(SelectionAccess.class);
            // the quick way first (a combo box filtered by the label); every item only when it doesn't find it
            if (!access.trySelect(label)) {
                List<String> items = access.items();
                if (!items.contains(label)) {
                    throw ItemFailures.missing(element.run(), "item", label, StepTarget.of(element).renderWithScope(),
                            items, "selectItem");
                }
                access.select(label);
            }
            // the app may replace the field as it takes the value (#377): when the check can't confirm the pick,
            // a field the lookup no longer finds has nothing to check. Asked only then, to keep a pick's round trips.
            List<String> selected;
            try {
                selected = access.selectedItems();
            } catch (RuntimeException readFailed) {
                if (!element.stillFound()) {
                    return;
                }
                if (readFailed instanceof StaleElementException stale) {
                    throw stale;
                }
                // e.g. Playwright's own timeout: the Unified failure, with it as the cause
                throw notSelected(element, label, null, readFailed);
            }
            if (!selected.contains(label) && element.stillFound()) {
                throw notSelected(element, label, selected, null);
            }
        });
    }

    public static void deselect(UnifiedWrapper field, String label) {
        LazyElement element = Wrappers.lazyElementOf(field);
        element.act("deselect \"" + label + "\" in", e -> {
            SelectionAccess access = e.unwrap(SelectionAccess.class);
            if (!access.selectedItems().contains(label)) {
                return;
            }
            access.deselect(label);
            List<String> selected;
            try {
                selected = access.selectedItems();
            } catch (RuntimeException readFailed) {
                if (!element.stillFound()) {
                    return; // replaced as it took the change (#377)
                }
                throw readFailed;
            }
            if (selected.contains(label) && element.stillFound()) {
                throw new IllegalStateException("\"" + label + "\" could not be deselected in " + element.describe());
            }
        });
    }

    public static void clear(UnifiedWrapper field) {
        LazyElement element = Wrappers.lazyElementOf(field);
        element.act("clear", e -> {
            SelectionAccess access = e.unwrap(SelectionAccess.class);
            access.clear();
            if (!access.selectedItems().isEmpty()) {
                throw new IllegalStateException("Selection could not be cleared in " + element.describe());
            }
        });
    }

    /** Types a text into a combo box and leaves it; fails when the combo box drops the text (#1225). */
    public static void typeText(UnifiedWrapper field, String text) {
        LazyElement element = Wrappers.lazyElementOf(field);
        element.act("type \"" + text + "\" in", e -> {
            requireEditable(element, e);
            if (!e.unwrap(SelectionAccess.class).typeText(text)) {
                throw element.run().failure(FailureParts.of("“" + text + "” accepted by "
                        + StepTarget.of(element).renderWithScope(),
                        "no such item, and the combo box doesn't allow custom values"), null);
            }
        });
    }

    /** Types a filter into a combo box, its drop-down left open (#1225). */
    public static void typeFilter(UnifiedWrapper field, String text) {
        LazyElement element = Wrappers.lazyElementOf(field);
        element.act("type the filter \"" + text + "\" in", e -> {
            requireEditable(element, e);
            e.unwrap(SelectionAccess.class).typeFilter(text);
        });
    }

    /** A user can't type into a read-only field; a Testing Tool may drop the keys without a word. */
    private static void requireEditable(LazyElement element, UnifiedElement e) {
        if (Boolean.TRUE.equals(e.getPropertyBoolean("readonly"))) {
            throw element.run().failure(FailureParts.of(StepTarget.of(element).renderWithScope()
                    + " to type into", "it is read-only"), null);
        }
    }

    /** {@code Expected  item “Large” selected in combo box “Size”}, {@code Found  “Small”}. */
    private static UnifiedAssertionError notSelected(LazyElement element, String label, List<String> selected,
            Throwable cause) {
        String found = selected == null ? null : selected.isEmpty() ? "none"
                : selected.stream().map(s -> "“" + s + "”").collect(Collectors.joining(", "));
        return element.run().failure(FailureParts.of("item “" + label + "” selected in "
                + StepTarget.of(element).renderWithScope(), found), cause);
    }

    /** The single selected label, or null. */
    public static String selected(UnifiedWrapper field) {
        List<String> selected = access(field).selectedItems();
        return selected.isEmpty() ? null : selected.get(0);
    }
}
