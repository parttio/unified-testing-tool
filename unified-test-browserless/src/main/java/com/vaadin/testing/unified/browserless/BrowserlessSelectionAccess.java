package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.ComponentTester;
import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxBase;
import com.vaadin.flow.component.combobox.ComboBoxTester;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBoxTester;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioButtonGroupTester;
import com.vaadin.flow.data.binder.HasItemComponents;
import com.vaadin.testing.unified.spi.SelectionAccess;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Selection on Browserless through the testers, which work with item labels. Labels come from the
 * component's item label generator.
 */
@SuppressWarnings({ "unchecked", "rawtypes" })
final class BrowserlessSelectionAccess implements SelectionAccess {

    private final BrowserlessSession session;
    private final Component component;

    BrowserlessSelectionAccess(BrowserlessSession session, Component component) {
        this.session = session;
        this.component = component;
    }

    private ComponentTester<?> tester() {
        return session.window().test(component);
    }

    private ItemLabelGenerator<Object> labels() {
        if (component instanceof ComboBoxBase<?, ?, ?> box) {
            return (ItemLabelGenerator<Object>) box.getItemLabelGenerator();
        }
        return (ItemLabelGenerator<Object>) ((RadioButtonGroup<?>) component).getItemLabelGenerator();
    }

    @Override
    public List<String> selectedItems() {
        Object value = ((AbstractField<?, ?>) component).getValue();
        if (value == null) {
            return List.of();
        }
        Collection<Object> items = value instanceof Collection<?> c ? (Collection<Object>) c : List.of(value);
        return items.stream().map(labels()::apply).toList();
    }

    @Override
    public List<String> items() {
        if (component instanceof RadioButtonGroup<?> group) {
            return group.getGenericDataView().getItems().map(i -> labels().apply(i)).toList();
        }
        return tester() instanceof ComboBoxTester t ? t.getSuggestions()
                : ((MultiSelectComboBoxTester) tester()).getSuggestions();
    }

    /** The radio button of the item with this label: Flow's own component, a child of the group. */
    private Optional<Component> radioButton(String label) {
        return component.getChildren()
                .filter(c -> c instanceof HasItemComponents.ItemComponent<?> item
                        && Objects.equals(label, labels().apply(item.getItem())))
                .findFirst();
    }

    @Override
    public void select(String label) {
        session.act(component, () -> {
            switch (tester()) {
                case ComboBoxTester t -> t.selectItem(label);
                case MultiSelectComboBoxTester<?, ?> t -> new PickingTester<>((MultiSelectComboBox<Object>) component)
                        .pick(label);
                case RadioButtonGroupTester t -> radioButton(label).ifPresentOrElse(
                        // a user picks a radio button with a click, which bubbles (#1178)
                        radio -> {
                            t.ensureComponentIsUsable(); // the group's checks (enabled, not read-only), as before
                            BrowserlessClientValues.clickToggle(radio, session.window());
                        },
                        () -> t.selectItem(label)); // none with that label: the tester says so
                default -> throw new UnsupportedOperationException(component.getClass().getName());
            }
            BrowserlessCustomFields.changed(component);
            session.window().roundTrip();
        });
    }

    /**
     * Adds an item to a multi-select combo box's selection as a user's click does: from the client, after the
     * items already selected, so the value keeps the order the user picked them in, as the chips show it in a
     * browser (#839). The tester's {@code selectItem} replaces the selection with its labels' items in the items'
     * order: picking Olives, then Cheese reads back Cheese, Olives.
     */
    private static final class PickingTester<T> extends MultiSelectComboBoxTester<MultiSelectComboBox<T>, T> {

        PickingTester(MultiSelectComboBox<T> component) {
            super(component);
        }

        void pick(String label) {
            ensureComponentIsUsable();
            ItemLabelGenerator<T> labels = getComponent().getItemLabelGenerator();
            T item = getSuggestionItems().stream().filter(i -> label.equals(labels.apply(i))).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No item with the label " + label));
            java.util.Set<T> picked = new java.util.LinkedHashSet<>(getComponent().getValue());
            picked.add(item);
            setValueAsUser(picked);
        }
    }

    /**
     * MultiSelectComboBoxTester has no deselect: removes the item on the server (the value change is not
     * marked as from the client). Gap ticket #61.
     */
    @Override
    public void deselect(String label) {
        MultiSelectComboBox<Object> multi = (MultiSelectComboBox<Object>) component;
        multi.getValue().stream().filter(i -> Objects.equals(labels().apply(i), label)).findFirst()
                .ifPresent(multi::deselect);
        BrowserlessCustomFields.changed(component);
        session.window().roundTrip();
    }

    /** The clear button when it is shown, as a user would; otherwise empties the value on the server. */
    @Override
    public void clear() {
        session.act(component, () -> {
            if (component instanceof ComboBoxBase<?, ?, ?> box && box.isClearButtonVisible()) {
                if (tester() instanceof ComboBoxTester t) {
                    t.clickClearButton();
                } else {
                    ((MultiSelectComboBoxTester) tester()).clickClearButton();
                }
            } else if (component instanceof ComboBox<?> || component instanceof MultiSelectComboBox<?>) {
                ((AbstractField<?, ?>) component).clear();
            } else {
                throw new UnsupportedOperationException("A user can't clear a " + component.getClass().getSimpleName());
            }
            BrowserlessCustomFields.changed(component);
            session.window().roundTrip();
        });
    }
}
