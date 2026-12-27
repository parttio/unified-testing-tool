package com.vaadin.testing.unified.internal.selection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A Select's items as read once by a Testing Tool, and which of them a user can pick (#1224), so that every Testing
 * Tool picks and refuses the same ones.
 *
 * @param all the items in the drop-down's order, the empty selection item included
 * @param value the select's value: the selected item's; empty when none is selected
 * @param readOnly whether the drop-down stays closed for a user
 */
public record SelectItems(List<Item> all, String value, boolean readOnly) {

    /**
     * An item.
     *
     * @param index its place among the drop-down's {@code vaadin-select-item}s
     * @param label what the select shows once it is picked: Flow's item label, else the item's own text
     * @param value its value; empty for the empty selection item
     */
    public record Item(int index, String label, String value, boolean disabled) {

        boolean isEmptySelection() {
            return value.isEmpty();
        }
    }

    /** The CSS selector of the items, from the select: Flow keeps them there while the drop-down is closed too. */
    public static final String ITEMS = ":scope > vaadin-select-list-box vaadin-select-item";

    /** A JavaScript function that reads the {@code vaadin-select} it is given, for {@link #of}. */
    public static final String READ = """
            select => {
              // without what the hidden attribute (Flow's setVisible(false)) or an inline style hides, as Browserless
              const text = n => n.nodeType === 3 ? n.data : n.nodeType !== 1 || n.hidden
                  || (n.style && n.style.display === 'none') ? '' : [...n.childNodes].map(text).join('');
              return ({
              value: select.value == null ? '' : String(select.value),
              readOnly: !!select.readonly,
              items: [...select.querySelectorAll('%s')].map(i => ({
                label: i.getAttribute('label'),
                text: [...i.childNodes].map(text).join(''),
                value: i.value == null ? '' : String(i.value),
                disabled: !!i.disabled }))
            }); }""".formatted(ITEMS);

    /** What {@link #READ} returned. */
    public static SelectItems of(Object read) {
        Map<?, ?> select = (Map<?, ?>) read;
        List<Item> items = new ArrayList<>();
        for (Object o : (List<?>) select.get("items")) {
            Map<?, ?> item = (Map<?, ?>) o;
            items.add(new Item(items.size(), label((String) item.get("label"), (String) item.get("text")),
                    (String) item.get("value"),
                    Boolean.TRUE.equals(item.get("disabled"))));
        }
        return new SelectItems(items, (String) select.get("value"), Boolean.TRUE.equals(select.get("readOnly")));
    }

    /**
     * An item's label: its {@code label} attribute as it is, else its text, with the white space of its markup
     * collapsed. A no-break space stays, as in a combo box's label: {@code 10,00 €} as Java formats it is picked by the
     * same string on every Testing Tool.
     */
    public static String label(String attribute, String text) {
        return attribute != null && !attribute.isEmpty() ? attribute
                : text.replaceAll("[ \\t\\n\\r\\f]+", " ").replaceAll("^ | $", "");
    }

    /** The labels to pick from: every item's but the empty selection item's. */
    public List<String> labels() {
        return all.stream().filter(i -> !i.isEmptySelection()).map(Item::label).toList();
    }

    /** The selected item's label; none when the empty selection item is selected, whatever its caption. */
    public List<String> selected() {
        return all.stream().filter(i -> !i.isEmptySelection() && Objects.equals(i.value(), value)).map(Item::label)
                .limit(1).toList();
    }

    /** The item to pick for this label; fails when a user can't pick it. */
    public Item toPick(String label) {
        return pickable(all.stream().filter(i -> !i.isEmptySelection() && i.label().equals(label)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No item “" + label + "”; there are " + labels())));
    }

    /** The empty selection item, which empties the select; fails when a user can't pick it. */
    public Item toClear() {
        return pickable(all.stream().filter(Item::isEmptySelection).findFirst()
                .orElseThrow(() -> new IllegalStateException("The select has no empty selection item"
                        + " (setEmptySelectionAllowed(true)): a user can't clear it")));
    }

    private Item pickable(Item item) {
        if (readOnly) {
            throw new IllegalStateException("The select is read-only: a user can't open it");
        }
        if (item.disabled()) {
            throw new IllegalStateException("The item “" + item.label() + "” is disabled: a user can't pick it");
        }
        return item;
    }
}
