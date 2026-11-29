package org.vaadin.addons.unified.rewrite;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;

/**
 * Renames the TestBench element calls a Wrapper has under another name ({@code selectByText} →
 * {@code selectItem}, {@code getDate} → {@code getValue}, ...), on elements whose lookup converts.
 */
public class TestBenchRenamesToUnified extends Recipe {

    private static final String MESSAGE_LIST = "com.vaadin.flow.component.messages.testbench.MessageListElement";

    @Override
    public String getDisplayName() {
        return "Rename TestBench element calls to their Unified names";
    }

    @Override
    public String getDescription() {
        return "Renames TestBench element calls a Wrapper has under another name, on elements whose lookup converts.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                var markers = MigrationMarkers.collect(getCursor());
                return MigrationMarkers.write(super.visitMethodDeclaration(method, ctx), markers);
            }

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);
                String filter = Wrappers.BUTTON_FILTER_RENAMES.get(m.getSimpleName());
                if (filter != null && m.getArguments().size() == 1 && onButtonLookupThatConverts()
                        && MigrationMarkers.add(getCursor(), "was " + method.printTrimmed(getCursor()).replaceFirst("^.*\\.(?=with)", "")
                                + "; use withAccessibleName(..) for a button without text")) {
                    return m.withName(m.getName().withSimpleName(filter));
                }
                if (method.getSelect() == null || getCursor().firstEnclosing(J.MethodDeclaration.class) == null
                        || !Pages.hasPageParameter(getCursor().firstEnclosing(J.MethodDeclaration.class))) {
                    return m;
                }
                // t.getSelectedTabElement().getLabel() → t.getSelectedTab()
                if (m.getSimpleName().equals("getLabel") && m.getSelect() instanceof J.MethodInvocation selected
                        && selected.getSimpleName().equals("getSelectedTabElement")
                        && method.getSelect() instanceof J.MethodInvocation original && original.getSelect() != null
                        && isTabSheet(wrapperOf(original.getSelect()))) {
                    return selected.withName(selected.getName().withSimpleName("getSelectedTab")).withPrefix(m.getPrefix());
                }
                // d.getConfirmButton().click() → d.confirm(), as getRejectButton() and getCancelButton()
                if (ConfirmDialogs.press(m) != null && m.getSelect() instanceof J.MethodInvocation button
                        && method.getSelect() instanceof J.MethodInvocation original && original.getSelect() != null
                        && wrapperOf(original.getSelect()) == Wrappers.forElement(ConfirmDialogs.TESTBENCH_ELEMENT)) {
                    return button.withName(button.getName().withSimpleName(ConfirmDialogs.press(m))).withPrefix(m.getPrefix());
                }
                // l.getMessageElements().size() → l.getMessageCount()
                if (m.getSimpleName().equals("size") && m.getSelect() instanceof J.MethodInvocation elements
                        && elements.getSimpleName().equals("getMessageElements")
                        && method.getSelect() instanceof J.MethodInvocation original && original.getSelect() != null
                        && wrapperOf(original.getSelect()) == Wrappers.forElement(MESSAGE_LIST)) {
                    return elements.withName(elements.getName().withSimpleName("getMessageCount")).withPrefix(m.getPrefix());
                }
                // l.getDrawerToggle().click() → l.toggleDrawer() (#669)
                J.MethodInvocation toggle = AppLayouts.toggleClicked(m);
                if (toggle != null && method.getSelect() instanceof J.MethodInvocation original && original.getSelect() != null
                        && wrapperOf(original.getSelect()) == Wrappers.forElement(Wrappers.APP_LAYOUT_ELEMENT)) {
                    return appLayoutAction(toggle, "toggleDrawer").withPrefix(m.getPrefix());
                }
                Wrappers.Wrapper wrapper = wrapperOf(method.getSelect());
                // l.setDrawerOpened(true) → l.openDrawer(), (false) → l.closeDrawer(), as a user does (#669)
                String drawer = AppLayouts.drawerAction(m);
                if (drawer != null && wrapper == Wrappers.forElement(Wrappers.APP_LAYOUT_ELEMENT)
                        && MigrationMarkers.add(getCursor(), AppLayouts.drawerNote(m, drawer))) {
                    return appLayoutAction(m, drawer);
                }
                // t.setSelectedTabIndex(t.getTab(label)) → t.selectTab(label)
                if (isTabSheet(wrapper) && m.getSimpleName().equals("setSelectedTabIndex") && TabSheets.tabLabel(method) != null) {
                    J label = TabSheets.tabLabel(method);
                    return m.withName(m.getName().withSimpleName("selectTab"))
                            .withArguments(java.util.List.of(((Expression) label).withPrefix(org.openrewrite.java.tree.Space.EMPTY)));
                }
                if (wrapper != null && !wrapper.has(m.getSimpleName()) && m.getSimpleName().equals("setValue")
                        && NumberFields.number(m.getArguments().get(0)) != null) {
                    return m.withArguments(java.util.List.of(NumberFields.doubleLiteral(m.getArguments().get(0))));
                }
                String renamed = wrapper == null ? null : wrapper.renames().get(m.getSimpleName());
                return renamed == null ? m : m.withName(m.getName().withSimpleName(renamed));
            }

            /** Whether this filter call is in a {@code $(ButtonElement.class)} lookup the Button Wrapper can express. */
            private boolean onButtonLookupThatConverts() {
                org.openrewrite.Cursor c = getCursor();
                while (c.getParentTreeCursor().getValue() instanceof J.MethodInvocation parent && parent.getSelect() == c.getValue()
                        && !Wrappers.TERMINALS.contains(parent.getSimpleName())) {
                    c = c.getParentTreeCursor();
                }
                Object parent = c.getParentTreeCursor().getValue();
                if (!(parent instanceof J.MethodInvocation terminal) || terminal.getSelect() != c.getValue()) {
                    return false;
                }
                Wrappers.Wrapper wrapper = Wrappers.ofLookup(terminal);
                return wrapper != null && wrapper == Wrappers.forElement(Wrappers.BUTTON_ELEMENT);
            }

            /**
             * The call as the UnifiedAppLayout action {@code name}, without arguments, of the Wrapper's method type:
             * the element's would keep the element's import.
             */
            private J.MethodInvocation appLayoutAction(J.MethodInvocation call, String name) {
                JavaType.Method type = call.getMethodType() == null ? null : call.getMethodType().withName(name)
                        .withDeclaringType(JavaType.ShallowClass.build(AppLayouts.APP_LAYOUT))
                        .withReturnType(JavaType.Primitive.Void)
                        .withParameterTypes(java.util.List.of()).withParameterNames(java.util.List.of());
                return call.withName(call.getName().withSimpleName(name).withType(type)).withMethodType(type)
                        .withArguments(java.util.List.of(new J.Empty(org.openrewrite.Tree.randomId(),
                                org.openrewrite.java.tree.Space.EMPTY, org.openrewrite.marker.Markers.EMPTY)));
            }

            private boolean isTabSheet(Wrappers.Wrapper wrapper) {
                return wrapper != null && wrapper.fqn().equals(TabSheets.TAB_SHEET);
            }

            private Wrappers.Wrapper wrapperOf(Expression element) {
                return element instanceof J.Identifier local
                        ? Locals.wrapperOf(getCursor(), local)
                        : Wrappers.ofLookup(element, this::wrapperOf);
            }
        };
    }
}
