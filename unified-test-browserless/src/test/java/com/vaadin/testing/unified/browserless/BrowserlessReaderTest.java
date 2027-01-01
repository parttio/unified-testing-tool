package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.spi.ElementFacts;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** What Browserless reads as a component's label and name, and which labels {@code withLabel(..)} finds it by. */
class BrowserlessReaderTest {

    /** Every label a case uses: each is looked up, so a label that finds too much fails as one that finds nothing. */
    private static final List<String> LABELS = List.of("Own", "Item", "Around", "For", "Around For", "Inner", "Other");

    /**
     * One component and what is read of it.
     *
     * @param label the label a failure shows
     * @param name its accessible name
     * @param foundBy the {@link #LABELS} that find it
     */
    private record Case(String what, Component page, Component read, String label, String name, List<String> foundBy) {
        @Override
        public String toString() {
            return what;
        }
    }

    static Stream<Case> cases() {
        List<Case> cases = new ArrayList<>();
        TextField own = new TextField("Own");
        cases.add(new Case("own label", own, own, "Own", "Own", List.of("Own")));

        TextField none = new TextField();
        cases.add(new Case("no label", none, none, null, null, List.of()));

        TextField inItem = new TextField();
        cases.add(new Case("form item", item(inItem, "Item"), inItem, "Item", null, List.of("Item")));

        TextField blank = new TextField(" ");
        cases.add(new Case("blank label in a form item", item(blank, " Item "), blank, "Item", null, List.of("Item")));

        TextField both = new TextField("Own");
        cases.add(new Case("own label in a form item", item(both, "Item"), both, "Own", "Own", List.of("Own", "Item")));

        Input around = new Input();
        NativeLabel label = new NativeLabel("Around");
        label.add(around);
        cases.add(new Case("<label> around", label, around, "Around", "Around", List.of("Around")));

        Input target = new Input();
        cases.add(new Case("<label for>", new Div(labelFor(target), target), target, "For", "For", List.of("For")));

        Input twice = new Input();
        NativeLabel first = new NativeLabel("Around");
        first.add(twice);
        cases.add(new Case("two <label>s", new Div(first, labelFor(twice)), twice, "Around For", "Around For",
                List.of("For", "Around For")));

        Input nativeInItem = new Input();
        cases.add(new Case("<label for> and a form item", new Div(item(nativeInItem, "Item"), labelFor(nativeInItem)),
                nativeInItem, "Item", "For", List.of("Item", "For")));

        Input emptyItem = new Input();
        cases.add(new Case("<label for> and an empty form item", new Div(item(emptyItem, ""), labelFor(emptyItem)),
                emptyItem, "", "For", List.of("For")));

        Span text = new Span("Own");
        cases.add(new Case("a text is no label", text, text, null, null, List.of()));

        Wrapping one = new Wrapping(null, new Div(new TextField("Inner")));
        cases.add(new Case("custom field, one field inside", one, one, null, null, List.of("Inner")));

        Wrapping nested = new Wrapping(null, new Wrapping(null, new TextField("Inner")));
        cases.add(new Case("custom field in a custom field", nested, nested, null, null, List.of("Inner")));

        Wrapping several = new Wrapping(null, new TextField("Inner"), new TextField("Other"));
        cases.add(new Case("custom field, two fields inside", several, several, null, null, List.of()));

        TextField hidden = new TextField("Other");
        hidden.setVisible(false);
        Wrapping oneVisible = new Wrapping(null, new TextField("Inner"), hidden);
        cases.add(new Case("custom field, one of two visible", oneVisible, oneVisible, null, null, List.of("Inner")));

        Wrapping labelled = new Wrapping("Own", new TextField("Inner"));
        cases.add(new Case("custom field with its own label", labelled, labelled, "Own", "Own", List.of("Own")));
        return cases.stream();
    }

    private BrowserlessSession session;

    @BeforeEach
    void open() {
        BrowserlessApplicationContext app = BrowserlessApplicationContext.create(builder -> builder
                .withViewPackages(getClass().getPackageName())
                .withUIFactory(BrowserlessInternals.uiFactory(MockedUI::new)));
        session = new BrowserlessSession(app, app.newUser());
    }

    @AfterEach
    void close() {
        session.close();
    }

    @ParameterizedTest
    @MethodSource("cases")
    void readsTheLabelAndTheName(Case c) {
        session.window().getUI().add(c.page());

        ElementFacts facts = session.facts(List.of(BrowserlessElement.found(session, c.read()))).get(0);

        assertEquals(c.label(), facts.label());
        assertEquals(c.name(), facts.accessibleName());
    }

    @ParameterizedTest
    @MethodSource("cases")
    void findsItByItsLabels(Case c) {
        session.window().getUI().add(c.page());

        assertEquals(c.foundBy(), LABELS.stream().filter(label -> finds(c.read(), label)).toList());
    }

    /** One lookup of several types, as the Findable View's: each gets its own components, in the page's order. */
    @Test
    void findsEachTypeInOneLookup() {
        TextField first = new TextField("First");
        TextField second = new TextField("Second");
        Input input = new Input();
        session.window().getUI().add(first, new Div(input, second));

        List<List<Component>> found = session.findEach(List.of(
                new QuerySpec(TextField.class, null, List.of(), null), new QuerySpec(Input.class, null, List.of(), null)))
                .stream().map(f -> f.stream().map(e -> ((BrowserlessElement) e).component()).toList()).toList();

        assertEquals(List.of(List.of(first, second), List.of(input)), found);
    }

    private boolean finds(Component component, String label) {
        QuerySpec spec = new QuerySpec(component.getClass(), null,
                List.of(new Filter(Filter.Kind.LABEL, null, label, true)), null);
        return session.find(spec).stream().anyMatch(e -> ((BrowserlessElement) e).component() == component);
    }

    private static Component item(Component field, String label) {
        FormLayout form = new FormLayout();
        form.addFormItem(field, label);
        return form;
    }

    private static NativeLabel labelFor(Component field) {
        field.setId("target");
        NativeLabel label = new NativeLabel("For");
        label.setFor(field);
        return label;
    }

    /** A custom field around its content. */
    private static class Wrapping extends CustomField<String> {
        Wrapping(String label, Component... content) {
            if (label != null) {
                setLabel(label);
            }
            add(content);
        }

        @Override
        protected String generateModelValue() {
            return null;
        }

        @Override
        protected void setPresentationValue(String value) {}
    }
}
