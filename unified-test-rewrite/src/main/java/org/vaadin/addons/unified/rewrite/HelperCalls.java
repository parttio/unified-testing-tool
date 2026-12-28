package org.vaadin.addons.unified.rewrite;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.MethodCall;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;

/**
 * Which methods of a class make a given call, and which methods each of them calls: enough to tell, over the class,
 * its superclasses and its enclosing classes, whether a test makes the call through helpers or JUnit makes it around
 * the test. Methods are keyed by name, so overloads count as one.
 *
 * @param making the methods making the call themselves
 * @param calls each method's calls to methods of its class, a superclass or an enclosing class
 * @param aroundTests the methods JUnit runs before or after the class's tests
 */
record HelperCalls(Set<String> making, Map<String, Set<String>> calls, Set<String> aroundTests) {

    private static final Set<String> AROUND_TESTS = Set.of(TestBenchSetupToUnified.BEFORE_EACH,
            "org.junit.jupiter.api.AfterEach", "org.junit.jupiter.api.BeforeAll", "org.junit.jupiter.api.AfterAll");

    static HelperCalls of(J.ClassDeclaration c, Predicate<MethodCall> call) {
        HelperCalls found = new HelperCalls(new HashSet<>(), new HashMap<>(), new HashSet<>());
        Set<String> reachable = new HashSet<>();
        classesReachedFrom(c.getType()).forEach(r -> reachable.add(r.type().getFullyQualifiedName()));
        for (Statement s : c.getBody().getStatements()) {
            if (!(s instanceof J.MethodDeclaration m) || m.getBody() == null) {
                continue;
            }
            String name = m.getSimpleName();
            if (m.getLeadingAnnotations().stream().anyMatch(a -> AROUND_TESTS.stream()
                    .anyMatch(t -> TypeUtils.isOfClassType(a.getType(), t)))) {
                found.aroundTests().add(name);
            }
            new JavaIsoVisitor<Integer>() {
                @Override
                public J.MethodInvocation visitMethodInvocation(J.MethodInvocation invocation, Integer p) {
                    if (call.test(invocation)) {
                        found.making().add(name);
                    } else if (invocation.getSelect() == null || invocation.getSelect() instanceof J.Identifier id
                            && isClassOrThis(id) && id.getType() instanceof JavaType.FullyQualified type
                            && reachable.contains(type.getFullyQualifiedName())) {
                        found.calls().computeIfAbsent(name, k -> new HashSet<>()).add(invocation.getSimpleName());
                    }
                    return super.visitMethodInvocation(invocation, p);
                }

                @Override
                public J.MemberReference visitMemberReference(J.MemberReference reference, Integer p) {
                    if (call.test(reference)) {
                        found.making().add(name);
                    }
                    return super.visitMemberReference(reference, p);
                }
            }.visit(m.getBody(), 0);
        }
        return found;
    }

    /** {@code this}, {@code super} or a class's name, not a variable. */
    private static boolean isClassOrThis(J.Identifier id) {
        return id.getFieldType() == null || id.getSimpleName().equals("this") || id.getSimpleName().equals("super");
    }

    /**
     * Whether the class's method makes the call, itself, through helpers or in a method JUnit runs around it, given the
     * calls of the classes it reaches by their names.
     */
    static boolean reaches(J.ClassDeclaration c, String method, HelperCalls own, Map<String, HelperCalls> others) {
        Set<String> making = new HashSet<>(own.making());
        Map<String, Set<String>> calls = new HashMap<>();
        own.calls().forEach((name, called) -> calls.put(name, new HashSet<>(called)));
        List<String> next = new ArrayList<>(own.aroundTests());
        next.add(method);
        for (Reached r : classesReachedFrom(c.getType())) {
            HelperCalls other = others.get(r.type().getFullyQualifiedName());
            if (other != null) {
                making.addAll(other.making());
                other.calls().forEach((name, called) -> calls.computeIfAbsent(name, k -> new HashSet<>()).addAll(called));
                if (r.aroundTests()) {
                    next.addAll(other.aroundTests());
                }
            }
        }
        Set<String> seen = new HashSet<>();
        while (!next.isEmpty()) {
            String name = next.remove(next.size() - 1);
            if (making.contains(name)) {
                return true;
            }
            if (seen.add(name)) {
                next.addAll(calls.getOrDefault(name, Set.of()));
            }
        }
        return false;
    }

    private record Reached(JavaType.FullyQualified type, boolean aroundTests) {
    }

    /** The class, its superclasses and its enclosing classes, and whether JUnit runs their lifecycle for its tests. */
    private static List<Reached> classesReachedFrom(JavaType.FullyQualified c) {
        List<Reached> classes = new ArrayList<>();
        boolean inner = true;
        for (JavaType.FullyQualified outer = c; outer != null; outer = outer.getOwningClass()) {
            for (JavaType.FullyQualified t = outer; t != null; t = t.getSupertype()) {
                classes.add(new Reached(t, inner));
            }
            // JUnit runs an outer class's @BeforeEach for its inner classes, not for its static ones
            inner &= !outer.hasFlags(Flag.Static);
        }
        return classes;
    }
}
