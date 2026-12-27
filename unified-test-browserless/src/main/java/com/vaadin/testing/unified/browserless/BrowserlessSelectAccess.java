package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.ComponentTester;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.dom.Element;
import com.vaadin.testing.unified.internal.selection.SelectItems;
import com.vaadin.testing.unified.spi.SelectionAccess;
import java.util.ArrayList;
import java.util.List;

/**
 * A Select on Browserless (#1224): its items as Flow sends them to the browser, so an item drawn by a renderer reads
 * the text a user sees. SelectTester reads such an item by its {@code toString()}, and picks a disabled one.
 */
final class BrowserlessSelectAccess implements SelectionAccess {

    private final BrowserlessSession session;
    private final Select<?> select;

    BrowserlessSelectAccess(BrowserlessSession session, Select<?> select) {
        this.session = session;
        this.select = select;
    }

    private SelectItems read() {
        List<SelectItems.Item> items = new ArrayList<>();
        // by their elements: Select.getChildren() leaves out the items
        select.getElement().getChildren().filter(e -> "vaadin-select-list-box".equals(e.getTag()))
                .flatMap(Element::getChildren).filter(e -> "vaadin-select-item".equals(e.getTag())).forEach(
                        e -> items.add(new SelectItems.Item(items.size(), label(e), e.getProperty("value", ""),
                                e.hasAttribute("disabled"))));
        return new SelectItems(items, select.getElement().getProperty("value", ""), select.isReadOnly());
    }

    private static String label(Element item) {
        String label = item.getAttribute(Select.LABEL_ATTRIBUTE);
        return (label == null || label.isEmpty() ? ElementText.of(item) : label).replaceAll("\\s+", " ").strip();
    }

    @Override
    public List<String> selectedItems() {
        return read().selected();
    }

    @Override
    public List<String> items() {
        return read().labels();
    }

    @Override
    public void select(String label) {
        pick(read().toPick(label));
    }

    @Override
    public void clear() {
        pick(read().toClear());
    }

    /** The value as the browser sends it when a user clicks the item. */
    private void pick(SelectItems.Item item) {
        session.act(select, () -> {
            ((ComponentTester<?>) session.window().test(select)).ensureComponentIsUsable();
            if (!item.value().equals(select.getElement().getProperty("value", ""))) {
                BrowserlessClientValues.fromClient(select.getElement(), "value", item.value());
            }
            BrowserlessCustomFields.changed(select);
            session.window().roundTrip();
        });
    }

    @Override
    public void deselect(String label) {
        throw new UnsupportedOperationException("A select has one selected item: use clear()");
    }
}
