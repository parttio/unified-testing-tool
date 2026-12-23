package com.vaadin.testing.unified.browserless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.internal.report.UnifiedReport;
import org.junit.jupiter.api.Test;

/** The component tree Browserless evidence writes: Karibu's, with the step's component marked. */
class BrowserlessTreeTest {

    private final TextField name = new TextField("Name");
    private final Button save = new Button("Save");
    private final VerticalLayout root = new VerticalLayout(new H1("People"), new HorizontalLayout(name), save);

    @Test
    void isKaribusTreeWhenTheStepActedOnNothing() {
        assertEquals(karibusTree(root), BrowserlessSession.tree(root, null).print());
    }

    @Test
    void marksTheLineOfTheComponentTheStepActedOn() {
        String tree = BrowserlessSession.tree(root, name).print();

        assertTrue(tree.contains("TextField[label='Name', value='', manualValidation='true']" + UnifiedReport.TREE_TARGET_MARK
                + "\n"), tree);
        assertEquals(1, tree.split(UnifiedReport.TREE_TARGET_MARK, -1).length - 1, tree);
        // the rest as Karibu writes it
        assertEquals(karibusTree(root), tree.replace(UnifiedReport.TREE_TARGET_MARK, ""));
    }

    /** Browserless Test's own tree, whose class has another name in 25.3 than in 25.4 (#1205). */
    private static String karibusTree(Component root) {
        for (String name : new String[] { "PrettyPrintTreeKt", "PrettyPrintTree" }) {
            try {
                return (String) Class.forName("com.vaadin.browserless.internal." + name)
                        .getMethod("toPrettyTree", Component.class).invoke(null, root);
            } catch (ClassNotFoundException | NoSuchMethodException e) {
                // the other version's name
            } catch (ReflectiveOperationException e) {
                throw new AssertionError(e);
            }
        }
        throw new AssertionError("no toPrettyTree in this Browserless Test");
    }
}
