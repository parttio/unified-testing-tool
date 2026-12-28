package org.vaadin.addons.unified.rewrite;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.java.tree.TypeUtils;

/**
 * Calls in migrated test code that only work on Browserless and that no other rule converted or marked: the fluent
 * locator mixin {@code com.vaadin.browserless.locator.Locators} (after the lookups recipe converted the locators a
 * Wrapper says the same as), the server's static {@code UI.getCurrent()} and {@code VaadinSession.getCurrent()}, and
 * {@code MockVaadin}, Browserless Test's own server. Each gets a Migration Marker, and a test making one, itself,
 * through a helper or in a method JUnit runs around the class's tests, requires Browserless. A class that no longer
 * calls the mixin stops implementing it; one that still does keeps it with a Migration Marker.
 *
 * <p>Helpers of a superclass or an enclosing class count for {@code MockVaadin} only. They are found before any rule
 * ran, when it isn't known yet which of the other calls a rule converts, and requiring Browserless for a converted
 * one would skip the test in a browser for nothing.
 */
public class BrowserlessOnlyCallsMarked extends ScanningRecipe<Map<String, BrowserlessOnlyCallsMarked.MockVaadinUse>> {

    /** A class's helpers that reach {@code MockVaadin}, and whether JUnit runs one of them around its tests. */
    record MockVaadinUse(Set<String> helpers, boolean aroundTests) {
    }

    private static final Predicate<TypeTree> IS_LOCATORS = t -> TypeUtils.isOfClassType(t.getType(), Browserless.LOCATORS);
    private static final MethodMatcher UI_CURRENT = new MethodMatcher("com.vaadin.flow.component.UI getCurrent()");
    private static final MethodMatcher SESSION_CURRENT =
            new MethodMatcher("com.vaadin.flow.server.VaadinSession getCurrent()");
    private static final Set<String> AROUND_TESTS = Set.of(TestBenchSetupToUnified.BEFORE_EACH,
            "org.junit.jupiter.api.AfterEach", "org.junit.jupiter.api.BeforeAll", "org.junit.jupiter.api.AfterAll");
    /** JUnit's tests besides {@code @Test}. */
    private static final Set<String> TEMPLATE_TESTS = Set.of("org.junit.jupiter.params.ParameterizedTest",
            "org.junit.jupiter.api.RepeatedTest", "org.junit.jupiter.api.TestFactory", "org.junit.jupiter.api.TestTemplate");
    private static final String CLASS_MARKER = "Browserless Locators mixin: its locators run on Browserless only; "
            + "find the components the marked calls use with page.find(..), then drop implements Locators";

    @Override
    public String getDisplayName() {
        return "Mark Browserless-only calls no rule converted";
    }

    @Override
    public String getDescription() {
        return "Marks the `Locators` mixin's calls, `UI.getCurrent()` / `VaadinSession.getCurrent()` and `MockVaadin` "
                + "calls with a Migration Marker and makes the tests making one require Browserless; "
                + "drops `implements Locators` once unused.";
    }

    @Override
    public Map<String, MockVaadinUse> getInitialValue(ExecutionContext ctx) {
        return new HashMap<>();
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getScanner(Map<String, MockVaadinUse> scanned) {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration c, ExecutionContext ctx) {
                Set<String> helpers = Helpers.usingAlsoStatic(c, Set.of(),
                        call -> Browserless.isMockVaadinCall(call) && !Browserless.isMockVaadinRoundTrip(call));
                if (c.getType() != null && !helpers.isEmpty()) {
                    scanned.put(c.getType().getFullyQualifiedName(), new MockVaadinUse(helpers, runsAroundTests(c, helpers)));
                }
                return super.visitClassDeclaration(c, ctx);
            }
        };
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor(Map<String, MockVaadinUse> scanned) {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                if (c.getImplements() == null || c.getImplements().stream().noneMatch(IS_LOCATORS)) {
                    return c;
                }
                if (callsTheMixin(c.getBody())) {
                    return marked(c);
                }
                List<TypeTree> kept = c.getImplements().stream().filter(IS_LOCATORS.negate()).toList();
                maybeRemoveImport(Browserless.LOCATORS);
                return kept.isEmpty() ? c.getPadding().withImplements(null) : c.withImplements(kept);
            }

            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.ClassDeclaration c = getCursor().firstEnclosing(J.ClassDeclaration.class);
                if (method.getBody() == null || c == null || !migrated(c)) {
                    return method;
                }
                var markers = MigrationMarkers.collect(getCursor());
                J.MethodDeclaration m = MigrationMarkers.write(super.visitMethodDeclaration(method, ctx), markers);
                boolean browserlessOnly = !markers.isEmpty() || callsABrowserlessOnlyHelper(c, m, scanned);
                return browserlessOnly && isTest(m) ? requiresBrowserless(m) : m;
            }

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);
                if (Browserless.isLocatorsMixinCall(method) && !insideAnotherMixinCall()) {
                    MigrationMarkers.add(getCursor(), "Browserless Locators mixin: " + printedChain());
                } else if (isServerSide(method)) {
                    MigrationMarkers.add(getCursor(), serverSide(printedChain()));
                }
                return m;
            }

            @Override
            public J.MemberReference visitMemberReference(J.MemberReference reference, ExecutionContext ctx) {
                if (Browserless.isMockVaadinCall(reference)) {
                    MigrationMarkers.add(getCursor(), serverSide(printedChain()));
                }
                return super.visitMemberReference(reference, ctx);
            }

            /** The call and the calls chained on it. */
            private String printedChain() {
                Cursor shown = getCursor();
                while (shown.getParentTreeCursor().getValue() instanceof J.MethodInvocation chained
                        && chained.getSelect() == shown.getValue()) {
                    shown = shown.getParentTreeCursor();
                }
                return MigrationMarkers.code(shown.getValue(), shown.getParentTreeCursor());
            }

            /** Whether a mixin call of the same statement encloses this one: it carries the statement's marker. */
            private boolean insideAnotherMixinCall() {
                for (Cursor c = getCursor().getParentTreeCursor(); c.getValue() instanceof J; c = c.getParentTreeCursor()) {
                    if (c.getValue() instanceof J.MethodInvocation call && Browserless.isLocatorsMixinCall(call)) {
                        return true;
                    }
                    if (c.getValue() instanceof J.Block || c.getValue() instanceof J.MethodDeclaration) {
                        return false;
                    }
                }
                return false;
            }

            private J.MethodDeclaration requiresBrowserless(J.MethodDeclaration m) {
                if (m.getLeadingAnnotations().stream().anyMatch(a -> TypeUtils.isOfClassType(a.getType(),
                        TestBenchLeftoversToEscapeHatch.REQUIRES_TESTING_TOOL))) {
                    return m;
                }
                maybeAddImport(TestBenchLeftoversToEscapeHatch.REQUIRES_TESTING_TOOL);
                maybeAddImport(TestBenchLeftoversToEscapeHatch.TESTING_TOOL);
                return JavaTemplate.builder("@RequiresTestingTool(TestingTool.BROWSERLESS)")
                        .imports(TestBenchLeftoversToEscapeHatch.REQUIRES_TESTING_TOOL, TestBenchLeftoversToEscapeHatch.TESTING_TOOL)
                        .javaParser(Stubs.parser())
                        .build()
                        .apply(updateCursor(m), m.getCoordinates().addAnnotation((a, b) -> 1));
            }
        };
    }

    /** The class with the mixin's Migration Marker above its first annotation, or above the class. */
    private static J.ClassDeclaration marked(J.ClassDeclaration c) {
        return MigrationMarkers.onClass(c, CLASS_MARKER);
    }

    private static boolean callsTheMixin(J tree) {
        AtomicBoolean calls = new AtomicBoolean();
        new JavaIsoVisitor<AtomicBoolean>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation call, AtomicBoolean found) {
                if (Browserless.isLocatorsMixinCall(call)) {
                    found.set(true);
                }
                return super.visitMethodInvocation(call, found);
            }
        }.visit(tree, calls);
        return calls.get();
    }

    private static String serverSide(String call) {
        return "server-side state: " + call
                + ": only Browserless runs the server in the test's JVM; check what the user sees instead";
    }

    /** A class the migration made part of a Unified test, or that keeps the mixin. Others in the file stay as they are. */
    private static boolean migrated(J.ClassDeclaration c) {
        return c.getImplements() != null && c.getImplements().stream().anyMatch(IS_LOCATORS)
                || Browserless.isMigrated(c);
    }

    private static boolean isServerSide(J.MethodInvocation call) {
        return UI_CURRENT.matches(call) || SESSION_CURRENT.matches(call) || Browserless.isMockVaadinCall(call);
    }

    private static boolean browserlessOnly(J.MethodInvocation call) {
        return Browserless.isLocatorsMixinCall(call) || isServerSide(call);
    }

    /**
     * Whether the method calls a helper making a Browserless-only call, itself or through another: one of its class, of
     * a superclass or of an enclosing class. Or whether JUnit runs such a helper around the method's test.
     */
    private static boolean callsABrowserlessOnlyHelper(J.ClassDeclaration c, J.MethodDeclaration m,
            Map<String, MockVaadinUse> scanned) {
        Set<String> classes = new HashSet<>(Set.of("this", "super"));
        Set<String> inherited = new HashSet<>();
        boolean inner = true;
        for (JavaType.FullyQualified outer = c.getType(); outer != null; outer = outer.getOwningClass()) {
            for (JavaType.FullyQualified t = outer; t != null; t = t.getSupertype()) {
                classes.add(t.getClassName().substring(t.getClassName().lastIndexOf('.') + 1));
                MockVaadinUse use = scanned.get(t.getFullyQualifiedName());
                if (use != null) {
                    inherited.addAll(use.helpers());
                    if (use.aroundTests() && inner) {
                        return true;
                    }
                }
            }
            // JUnit runs an outer class's @BeforeEach for its inner classes, not for its static ones
            inner &= !outer.hasFlags(Flag.Static);
        }
        Set<String> using = Helpers.usingAlsoStatic(c, inherited, BrowserlessOnlyCallsMarked::browserlessOnly);
        if (runsAroundTests(c, using)) {
            return true;
        }
        using.addAll(inherited);
        AtomicBoolean calls = new AtomicBoolean();
        new JavaIsoVisitor<AtomicBoolean>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation call, AtomicBoolean found) {
                boolean own = call.getSelect() == null
                        || call.getSelect() instanceof J.Identifier id && classes.contains(id.getSimpleName());
                if (own && using.contains(call.getSimpleName())) {
                    found.set(true);
                }
                return super.visitMethodInvocation(call, found);
            }
        }.visit(m.getBody(), calls);
        return calls.get();
    }

    /** Whether JUnit runs one of the class's given methods before or after its tests. */
    private static boolean runsAroundTests(J.ClassDeclaration c, Set<String> methods) {
        return c.getBody().getStatements().stream().anyMatch(s -> s instanceof J.MethodDeclaration m
                && methods.contains(m.getSimpleName()) && annotated(m, AROUND_TESTS));
    }

    private static boolean isTest(J.MethodDeclaration m) {
        return Helpers.isBrowserTest(m) || annotated(m, TEMPLATE_TESTS);
    }

    private static boolean annotated(J.MethodDeclaration m, Set<String> annotations) {
        return m.getLeadingAnnotations().stream()
                .anyMatch(a -> annotations.stream().anyMatch(t -> TypeUtils.isOfClassType(a.getType(), t)));
    }
}
