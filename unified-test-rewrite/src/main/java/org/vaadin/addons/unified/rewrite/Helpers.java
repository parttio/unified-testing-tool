package org.vaadin.addons.unified.rewrite;

import static java.util.Collections.emptyList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.openrewrite.Tree;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JContainer;
import org.openrewrite.java.tree.JRightPadded;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * The non-test methods of a TestBench test class that use TestBench, directly or through one another. They get
 * the Unified Page as their first parameter; a {@code @BeforeEach} among them becomes a call at the start of
 * every test (ADR 0004).
 */
final class Helpers {

    private Helpers() {
    }

    static Set<String> usingTestBench(J.ClassDeclaration c) {
        return usingTestBench(c, Set.of());
    }

    /** The class's own helpers using TestBench, counting calls to the given inherited helpers as such use. */
    static Set<String> usingTestBench(J.ClassDeclaration c, Set<String> inherited) {
        return using(c, inherited, call -> (call.getSelect() == null || isSuper(call.getSelect()))
                && TestBenchLeftoversToEscapeHatch.isTestBaseCall(call));
    }

    /** {@code super}, as in {@code super.getDriver()} in an override of a TestBench base method. */
    static boolean isSuper(Expression select) {
        return select instanceof J.Identifier id && id.getSimpleName().equals("super");
    }

    /** {@code this} or {@code ATest.this}. */
    static boolean isThis(Expression select) {
        return select instanceof J.Identifier id && id.getSimpleName().equals("this")
                || select instanceof J.FieldAccess qualified && qualified.getSimpleName().equals("this");
    }

    /** Whether a call with this receiver is on the enclosing object: {@code open()}, {@code this.open()}, {@code super.open()}. */
    static boolean isOnItself(Expression select) {
        return select == null || isThis(select) || isSuper(select);
    }

    /**
     * Whether a receiver names the given class's own object, so that a method called on it is the class's (or one it
     * inherits). In an anonymous class, {@code this} is another object.
     */
    static boolean isObjectOf(Expression select, JavaType.FullyQualified type) {
        if (select == null) {
            return true;
        }
        JavaType.FullyQualified named = isThis(select) ? type : isSuper(select) && type != null ? type.getSupertype() : null;
        return named != null && TypeUtils.isOfClassType(select.getType(), named.getFullyQualifiedName());
    }

    /**
     * The class's own helpers that make a call the predicate accepts (a call to the Testing Tool's test base),
     * directly or through one another, counting calls to the given inherited helpers as such.
     */
    static Set<String> using(J.ClassDeclaration c, Set<String> inherited,
            java.util.function.Predicate<J.MethodInvocation> testBaseCall) {
        Map<String, Set<String>> calls = new HashMap<>();
        Set<String> using = new HashSet<>();
        for (Statement s : c.getBody().getStatements()) {
            if (s instanceof J.MethodDeclaration m && m.getBody() != null && !isBrowserTest(m)
                    && !m.hasModifier(J.Modifier.Type.Static)) {
                // keyed by name, as calls are: overloads share one entry, so one doesn't drop another's calls
                calls.computeIfAbsent(m.getSimpleName(), k -> new HashSet<>());
                AtomicBoolean direct = new AtomicBoolean();
                new JavaIsoVisitor<Integer>() {
                    @Override
                    public J.MethodInvocation visitMethodInvocation(J.MethodInvocation call, Integer p) {
                        if (testBaseCall.test(call) || isObjectOf(call.getSelect(), c.getType())
                                && inherited.contains(call.getSimpleName())) {
                            direct.set(true);
                        } else if (isObjectOf(call.getSelect(), c.getType())) {
                            calls.get(m.getSimpleName()).add(call.getSimpleName());
                        }
                        return super.visitMethodInvocation(call, p);
                    }

                    @Override
                    public J.MemberReference visitMemberReference(J.MemberReference reference, Integer p) {
                        String name = reference.getReference().getSimpleName();
                        if (isObjectOf(reference.getContaining(), c.getType())) {
                            if (inherited.contains(name)) {
                                direct.set(true);
                            }
                            calls.get(m.getSimpleName()).add(name);
                        }
                        return super.visitMemberReference(reference, p);
                    }
                }.visit(m.getBody(), 0);
                if (direct.get()) {
                    using.add(m.getSimpleName());
                }
            }
        }
        boolean grew = true;
        while (grew) {
            grew = false;
            for (var e : calls.entrySet()) {
                if (!using.contains(e.getKey()) && e.getValue().stream().anyMatch(using::contains)) {
                    using.add(e.getKey());
                    grew = true;
                }
            }
        }
        return using;
    }

    /** Whether the class's method calls one of its helpers with the given names, or passes one ({@code this::open}). */
    static boolean reaches(J.MethodDeclaration m, J.ClassDeclaration c, Set<String> helpers) {
        AtomicBoolean reaches = new AtomicBoolean();
        new JavaIsoVisitor<Integer>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation call, Integer p) {
                if (isObjectOf(call.getSelect(), c.getType()) && helpers.contains(call.getSimpleName())) {
                    reaches.set(true);
                }
                return super.visitMethodInvocation(call, p);
            }

            @Override
            public J.MemberReference visitMemberReference(J.MemberReference reference, Integer p) {
                if (isObjectOf(reference.getContaining(), c.getType())
                        && helpers.contains(reference.getReference().getSimpleName())) {
                    reaches.set(true);
                }
                return super.visitMemberReference(reference, p);
            }
        }.visit(m.getBody(), 0);
        return reaches.get();
    }

    /** The class's statements with every test method starting with calls to the given methods, passing the page. */
    static List<Statement> callBeforeEachFirst(J.ClassDeclaration c, List<String> beforeEach) {
        if (beforeEach.isEmpty()) {
            return c.getBody().getStatements();
        }
        Map<String, JavaType.Method> types = new HashMap<>();
        for (JavaType.FullyQualified t = c.getType() == null ? null : c.getType().getSupertype(); t != null; t = t.getSupertype()) {
            for (JavaType.Method inherited : t.getMethods()) {
                types.putIfAbsent(inherited.getName(), inherited);
            }
        }
        for (Statement s : c.getBody().getStatements()) {
            if (s instanceof J.MethodDeclaration m) {
                types.put(m.getSimpleName(), m.getMethodType());
            }
        }
        List<Statement> result = new ArrayList<>();
        for (Statement s : c.getBody().getStatements()) {
            if (s instanceof J.MethodDeclaration m && isBrowserTest(m) && m.getBody() != null
                    && !m.getBody().getStatements().isEmpty()) {
                Space prefix = m.getBody().getStatements().get(0).getPrefix().withComments(emptyList());
                String page = Pages.parameterName(m);
                List<Statement> statements = new ArrayList<>();
                List<JavaType> thrown = new ArrayList<>();
                for (String name : beforeEach) {
                    statements.add(call(name, types.get(name), page == null ? Pages.NAME : page, prefix));
                    if (types.get(name) != null) {
                        thrown.addAll(types.get(name).getThrownExceptions());
                    }
                }
                statements.addAll(m.getBody().getStatements());
                s = withThrows(m.withBody(m.getBody().withStatements(statements)), thrown);
            }
            result.add(s);
        }
        return result;
    }

    private static J.MethodInvocation call(String name, JavaType.Method type, String page, Space prefix) {
        return new J.MethodInvocation(Tree.randomId(), prefix, Markers.EMPTY, null, null,
                new J.Identifier(Tree.randomId(), Space.EMPTY, Markers.EMPTY, emptyList(), name, null, null),
                JContainer.build(Space.EMPTY, List.of(JRightPadded.<Expression>build(Stubs.page(page))), Markers.EMPTY),
                type);
    }

    /** The checked exceptions the {@code @BeforeEach} methods a test now calls declare. */
    static List<JavaType.FullyQualified> thrownBy(J.ClassDeclaration c, List<String> beforeEach) {
        List<JavaType.FullyQualified> thrown = new ArrayList<>();
        for (JavaType.FullyQualified t = c.getType(); t != null; t = t.getSupertype()) {
            for (JavaType.Method m : t.getMethods()) {
                if (beforeEach.contains(m.getName())) {
                    m.getThrownExceptions().forEach(e -> {
                        if (TypeUtils.asFullyQualified(e) instanceof JavaType.FullyQualified fq) {
                            thrown.add(fq);
                        }
                    });
                }
            }
        }
        return thrown;
    }

    /** The test, declaring the exceptions it doesn't declare yet (itself or through a supertype). */
    private static J.MethodDeclaration withThrows(J.MethodDeclaration m, List<JavaType> thrown) {
        List<J.Identifier> added = new ArrayList<>();
        List<JavaType> declared = new ArrayList<>();
        if (m.getThrows() != null) {
            m.getThrows().forEach(t -> declared.add(t.getType()));
        }
        for (JavaType t : thrown) {
            if (!(TypeUtils.asFullyQualified(t) instanceof JavaType.FullyQualified fq)
                    || declared.stream().anyMatch(d -> TypeUtils.isAssignableTo(d, fq))) {
                continue;
            }
            declared.add(fq);
            added.add(new J.Identifier(Tree.randomId(), Space.SINGLE_SPACE, Markers.EMPTY, emptyList(),
                    fq.getClassName(), fq, null));
        }
        if (added.isEmpty()) {
            return m;
        }
        JContainer<org.openrewrite.java.tree.NameTree> existing = m.getPadding().getThrows();
        List<JRightPadded<org.openrewrite.java.tree.NameTree>> elements = existing == null ? new ArrayList<>()
                : new ArrayList<>(existing.getPadding().getElements());
        added.forEach(id -> elements.add(JRightPadded.build(id)));
        return m.getPadding().withThrows(JContainer.build(existing == null ? Space.SINGLE_SPACE : existing.getBefore(),
                elements, Markers.EMPTY));
    }

    /** A test method: TestBench's {@code @BrowserTest}, or JUnit's {@code @Test} (Jupiter, or JUnit 4). */
    static boolean isBrowserTest(J.MethodDeclaration m) {
        return m.getLeadingAnnotations().stream().anyMatch(a -> TypeUtils.isOfClassType(a.getType(), TestBenchSetupToUnified.BROWSER_TEST)
                || TypeUtils.isOfClassType(a.getType(), "org.junit.jupiter.api.Test")
                || TypeUtils.isOfClassType(a.getType(), "org.junit.Test"));
    }
}
