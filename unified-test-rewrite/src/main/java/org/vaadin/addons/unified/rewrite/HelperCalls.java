package org.vaadin.addons.unified.rewrite;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.MethodCall;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;

/**
 * Which helpers of a class make a given call, and which methods each of them calls: enough to tell, over the class, its
 * superclasses and its enclosing classes, whether a test makes the call through helpers or JUnit makes it around the
 * test. Helpers are keyed by name, so overloads count as one. Tests are left out: no helper calls them, and nested and
 * parent classes often repeat a test's name.
 *
 * @param making the helpers making the call themselves
 * @param calls each helper's calls to methods of its class, a superclass or an enclosing class. Every
 *        helper has an entry.
 * @param overriding the helpers replacing every method of their name in the superclasses
 * @param aroundTests the helpers JUnit runs before or after the class's tests
 */
record HelperCalls(Set<String> making, Map<String, Set<Call>> calls, Set<String> overriding, Set<String> aroundTests) {

    /** A call to a helper: on {@code super}, on a class by its full name, or on the test itself ({@code null}). */
    record Call(String on, String name) {
    }

    private static final String SUPER = "super";
    private static final Set<String> AROUND_TESTS = Set.of(TestBenchSetupToUnified.BEFORE_EACH,
            "org.junit.jupiter.api.AfterEach", "org.junit.jupiter.api.BeforeAll", "org.junit.jupiter.api.AfterAll");
    /** JUnit's tests besides {@code @Test}. */
    private static final Set<String> TEMPLATE_TESTS = Set.of("org.junit.jupiter.params.ParameterizedTest",
            "org.junit.jupiter.api.RepeatedTest", "org.junit.jupiter.api.TestFactory", "org.junit.jupiter.api.TestTemplate");

    private static HelperCalls none() {
        return new HelperCalls(new HashSet<>(), new HashMap<>(), new HashSet<>(), new HashSet<>());
    }

    static HelperCalls of(J.ClassDeclaration c, Predicate<MethodCall> call) {
        HelperCalls found = none();
        for (Statement s : c.getBody().getStatements()) {
            if (s instanceof J.MethodDeclaration m && !isTest(m)) {
                found.add(c, m, call);
                if (annotated(m, AROUND_TESTS)) {
                    found.aroundTests().add(m.getSimpleName());
                }
                if (TypeUtils.findOverriddenMethod(m.getMethodType()).isPresent() && !overloadedInSuperclass(c, m)) {
                    found.overriding().add(m.getSimpleName());
                }
            }
        }
        return found;
    }

    /** Whether the superclasses have several methods of the name: overriding one leaves the others. */
    private static boolean overloadedInSuperclass(J.ClassDeclaration c, J.MethodDeclaration m) {
        Set<List<String>> signatures = new HashSet<>();
        for (JavaType.FullyQualified t = c.getType().getSupertype(); t != null; t = t.getSupertype()) {
            for (JavaType.Method method : t.getMethods()) {
                if (method.getName().equals(m.getSimpleName())) {
                    signatures.add(method.getParameterTypes().stream().map(String::valueOf).toList());
                }
            }
        }
        return signatures.size() > 1;
    }

    /** Whether JUnit runs the method as a test. */
    static boolean isTest(J.MethodDeclaration m) {
        return Helpers.isBrowserTest(m) || annotated(m, TEMPLATE_TESTS);
    }

    private static boolean annotated(J.MethodDeclaration m, Set<String> annotations) {
        return m.getLeadingAnnotations().stream()
                .anyMatch(a -> annotations.stream().anyMatch(t -> TypeUtils.isOfClassType(a.getType(), t)));
    }

    private void add(J.ClassDeclaration c, J.MethodDeclaration m, Predicate<MethodCall> call) {
        String name = m.getSimpleName();
        Set<Call> called = calls.computeIfAbsent(name, k -> new HashSet<>());
        if (m.getBody() == null) {
            return;
        }
        Set<String> reachable = new HashSet<>();
        classesReachedFrom(c.getType()).forEach(r -> reachable.add(r.type().getFullyQualifiedName()));
        new JavaIsoVisitor<Integer>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation invocation, Integer p) {
                visitCall(invocation, invocation.getSelect(), invocation.getSimpleName());
                return super.visitMethodInvocation(invocation, p);
            }

            @Override
            public J.MemberReference visitMemberReference(J.MemberReference reference, Integer p) {
                visitCall(reference, reference.getContaining(), reference.getReference().getSimpleName());
                return super.visitMemberReference(reference, p);
            }

            private void visitCall(MethodCall made, Expression on, String method) {
                if (call.test(made)) {
                    making.add(name);
                } else if (on == null || on instanceof J.Identifier self && self.getSimpleName().equals("this")) {
                    called.add(new Call(null, method));
                } else if (on instanceof J.Identifier self && self.getSimpleName().equals(SUPER)) {
                    called.add(new Call(SUPER, method));
                } else if (on instanceof J.Identifier name && name.getFieldType() == null
                        && name.getType() instanceof JavaType.FullyQualified type
                        && reachable.contains(type.getFullyQualifiedName())) {
                    called.add(new Call(type.getFullyQualifiedName(), method));
                }
            }
        }.visit(m.getBody(), 0);
    }

    /**
     * Whether the class's test makes the call, itself, through helpers or in a method JUnit runs around it.
     *
     * @param scanned the helpers of the superclasses and enclosing classes, by class name, as they were before any
     *        rule changed them
     */
    static boolean reaches(J.ClassDeclaration c, J.MethodDeclaration test, Predicate<MethodCall> call,
            Map<String, HelperCalls> scanned) {
        HelperCalls own = of(c, call);
        List<Reached> classes = classesReachedFrom(c.getType());
        List<HelperCalls> helpers = new ArrayList<>();
        for (int i = 0; i < classes.size(); i++) {
            HelperCalls before = scanned.getOrDefault(classes.get(i).type().getFullyQualifiedName(), none());
            // the class's own signatures may have changed since: only the scan tells what they override
            helpers.add(i > 0 ? before
                    : new HelperCalls(own.making(), own.calls(), before.overriding(), own.aroundTests()));
        }
        HelperCalls itself = none();
        itself.add(c, test, call);
        if (!itself.making().isEmpty()) {
            return true;
        }
        List<Helper> next = new ArrayList<>();
        itself.calls().values().forEach(called -> called.forEach(made -> next.add(lookup(classes, 0, made))));
        for (int i = 0; i < classes.size(); i++) {
            if (classes.get(i).aroundTests()) {
                int first = firstOfLevel(classes, i);
                helpers.get(i).aroundTests().forEach(name -> next.add(new Helper(first, name)));
            }
        }
        Set<Helper> seen = new HashSet<>();
        while (!next.isEmpty()) {
            Helper helper = next.remove(next.size() - 1);
            if (!seen.add(helper)) {
                continue;
            }
            int foundAt = -1;
            for (int i = helper.from(); i < classes.size(); i++) {
                if (foundAt >= 0 && classes.get(i).level() != classes.get(foundAt).level()) {
                    break; // an enclosing class's method of that name is hidden
                }
                HelperCalls in = helpers.get(i);
                if (!in.calls().containsKey(helper.name())) {
                    continue;
                }
                if (in.making().contains(helper.name())) {
                    return true;
                }
                foundAt = i;
                for (Call made : in.calls().get(helper.name())) {
                    next.add(lookup(classes, i, made));
                }
                if (in.overriding().contains(helper.name())) {
                    break; // else it can be an overload, and the superclass's counts too
                }
            }
        }
        return false;
    }

    /** A helper to look up by name in the classes reached, from the given one on. */
    private record Helper(int from, String name) {
    }

    /** Where to look up a call made in the class at the index. */
    private static Helper lookup(List<Reached> classes, int index, Call made) {
        if (made.on() == null) {
            // a superclass's helper calls the test class's override
            return new Helper(firstOfLevel(classes, index), made.name());
        }
        if (made.on().equals(SUPER)) {
            return new Helper(index + 1, made.name());
        }
        int named = 0;
        while (named < classes.size() && !classes.get(named).type().getFullyQualifiedName().equals(made.on())) {
            named++;
        }
        return new Helper(named, made.name());
    }

    private static int firstOfLevel(List<Reached> classes, int index) {
        int first = index;
        while (first > 0 && classes.get(first - 1).level() == classes.get(index).level()) {
            first--;
        }
        return first;
    }

    /**
     * @param level 0 for the class and its superclasses, 1 for its enclosing class and that one's superclasses, ...
     * @param aroundTests whether JUnit runs the class's lifecycle methods for the tests
     */
    private record Reached(JavaType.FullyQualified type, int level, boolean aroundTests) {
    }

    private static List<Reached> classesReachedFrom(JavaType.FullyQualified c) {
        List<Reached> classes = new ArrayList<>();
        boolean inner = true;
        int level = 0;
        for (JavaType.FullyQualified outer = c; outer != null; outer = outer.getOwningClass()) {
            for (JavaType.FullyQualified t = outer; t != null; t = t.getSupertype()) {
                classes.add(new Reached(t, level, inner));
            }
            // JUnit runs an outer class's @BeforeEach for its inner classes, not for its static ones
            inner &= !outer.hasFlags(Flag.Static);
            level++;
        }
        return classes;
    }
}
