package org.vaadin.addons.unified.rewrite;

import static java.util.Collections.emptyList;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.openrewrite.Cursor;
import org.openrewrite.Tree;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JContainer;
import org.openrewrite.java.tree.JRightPadded;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.marker.Markers;

/** Lambdas the recipes write. */
final class Lambdas {

    private Lambdas() {
    }

    /**
     * The method of the test class with each reference to one of its methods that gained the page
     * ({@code this::open}) as a lambda passing it: {@code () -> this.open(page)}.
     * A reference to a TestBench method, or an override of one, stays: the Escape Hatch's method takes no page.
     */
    static J.MethodDeclaration referencesPassingThePage(J.MethodDeclaration method, Set<String> gainedThePage,
            JavaType.FullyQualified testClass, J.Identifier page, Cursor parent) {
        Set<String> names = Pages.namesIn(method);
        return (J.MethodDeclaration) new JavaVisitor<Integer>() {
            @Override
            public J visitMemberReference(J.MemberReference reference, Integer p) {
                J.MemberReference r = (J.MemberReference) super.visitMemberReference(reference, p);
                return r.getMethodType() != null && gainedThePage.contains(r.getReference().getSimpleName())
                        && !TestBenchLeftoversToEscapeHatch.isTestBaseMethod(r.getMethodType())
                        && Helpers.isObjectOf(r.getContaining(), testClass) ? passingThePage(r, names, page) : r;
            }
        }.visitNonNull(method, 0, parent);
    }

    /**
     * The lambda calling what the method reference names with the Unified Page first: {@code this::typeName} becomes
     * {@code name -> this.typeName(page, name)}. Its parameters are named after the method's, avoiding the taken
     * names. A varargs method's reference stays: it doesn't say how many arguments it gets.
     */
    private static Expression passingThePage(J.MemberReference reference, Set<String> taken, J.Identifier page) {
        JavaType.Method type = reference.getMethodType();
        if (type.hasFlags(Flag.Varargs)) {
            return reference;
        }
        Set<String> used = new HashSet<>(taken);
        used.add(page.getSimpleName());
        List<JRightPadded<J>> parameters = new ArrayList<>();
        List<JRightPadded<Expression>> arguments = new ArrayList<>();
        arguments.add(JRightPadded.build(page));
        for (int i = 0; i < type.getParameterTypes().size(); i++) {
            String name = type.getParameterNames().get(i);
            for (int n = 2; !used.add(name); n++) {
                name = type.getParameterNames().get(i) + n;
            }
            JavaType parameterType = type.getParameterTypes().get(i);
            Space before = i == 0 ? Space.EMPTY : Space.SINGLE_SPACE;
            JavaType.Variable variable = new JavaType.Variable(null, 0L, name, null, parameterType, null);
            parameters.add(JRightPadded.build(new J.VariableDeclarations(Tree.randomId(), before, Markers.EMPTY,
                    emptyList(), emptyList(), null, null, emptyList(), List.of(JRightPadded.build(
                            new J.VariableDeclarations.NamedVariable(Tree.randomId(), Space.EMPTY, Markers.EMPTY,
                                    identifier(name, Space.EMPTY, parameterType, variable), emptyList(), null, variable))))));
            arguments.add(JRightPadded.build(identifier(name, Space.SINGLE_SPACE, parameterType, variable)));
        }
        boolean parentheses = parameters.size() != 1;
        if (parameters.isEmpty()) {
            parameters.add(JRightPadded.build(new J.Empty(Tree.randomId(), Space.EMPTY, Markers.EMPTY)));
        }
        J.MethodInvocation call = new J.MethodInvocation(Tree.randomId(), Space.SINGLE_SPACE, Markers.EMPTY,
                JRightPadded.build(reference.getContaining().withPrefix(Space.EMPTY)), null,
                reference.getReference().withPrefix(Space.EMPTY).withType(type),
                JContainer.build(Space.EMPTY, arguments, Markers.EMPTY), type);
        return new J.Lambda(Tree.randomId(), reference.getPrefix(), reference.getMarkers(),
                new J.Lambda.Parameters(Tree.randomId(), Space.EMPTY, Markers.EMPTY, parentheses, parameters),
                Space.SINGLE_SPACE, call, reference.getType());
    }

    private static J.Identifier identifier(String name, Space prefix, JavaType type, JavaType.Variable variable) {
        return new J.Identifier(Tree.randomId(), prefix, Markers.EMPTY, emptyList(), name, type, variable);
    }
}
