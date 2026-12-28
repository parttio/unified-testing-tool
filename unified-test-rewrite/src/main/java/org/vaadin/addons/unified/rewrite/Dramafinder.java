package org.vaadin.addons.unified.rewrite;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.openrewrite.ExecutionContext;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JLeftPadded;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/** What the Dramafinder recipes know about Dramafinder's test base classes and API (ADR 0006). */
final class Dramafinder {

    static final String BASE = "org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT";
    static final String SPRING_BASE = "org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT";
    static final String HAS_TEST_VIEW = "org.vaadin.addons.dramafinder.HasTestView";
    static final String PAGE = "com.microsoft.playwright.Page";
    /** The local the Escape Hatch declares for the Playwright page. */
    static final String VARIABLE = "playwright";
    private static final Set<String> BASE_TYPES = Set.of(BASE, SPRING_BASE, HAS_TEST_VIEW);
    /** Base class methods the setup recipe converts; any other base class member keeps a test from migrating. */
    static final Set<String> CONVERTED_CALLS = Set.of("navigate", "assertAt", "assertPath", "assertQueryParameter",
            "getPage");
    /** Base class methods a test may override: the base URL and the view each test starts at. */
    static final Set<String> CONVERTED_OVERRIDES = Set.of("getUrl", "getView");

    static final String PROJECT_BASE = "a project base class the recipe doesn't migrate";

    private Dramafinder() {
    }

    /**
     * A test class extending Dramafinder's {@code AbstractBasePlaywrightIT} or {@code SpringPlaywrightIT} directly,
     * or a copy of {@code SpringPlaywrightIT} in the project, as Dramafinder 1.x projects have.
     */
    static boolean isDramafinderClass(J.ClassDeclaration c) {
        if (c.getExtends() == null || c.hasModifier(J.Modifier.Type.Abstract)) {
            return false;
        }
        JavaType.FullyQualified parent = TypeUtils.asFullyQualified(c.getExtends().getType());
        return parent != null && (parent.getFullyQualifiedName().equals(BASE)
                || parent.getFullyQualifiedName().equals(SPRING_BASE) || isCopiedSpringBase(parent));
    }

    /**
     * Why the recipes skip a class that reaches a Dramafinder base class only through the project's own classes, or
     * is such a project base class itself; {@code null} for any other class, a copy of {@code SpringPlaywrightIT}
     * included.
     */
    static String projectBaseReason(J.ClassDeclaration c) {
        if (c.getExtends() == null || isDramafinderClass(c) || isCopiedSpringBase(c.getType())) {
            return null;
        }
        JavaType.FullyQualified parent = TypeUtils.asFullyQualified(c.getExtends().getType());
        if (isBaseType(parent)) {
            return PROJECT_BASE; // abstract: a concrete one is a Dramafinder class
        }
        for (JavaType.FullyQualified t = parent; t != null; t = t.getSupertype()) {
            if (isBaseType(t)) {
                return "extends " + parent.getClassName() + (parent.hasFlags(org.openrewrite.java.tree.Flag.Abstract)
                        ? ", " + PROJECT_BASE : ", a project test class; the recipe only migrates tests that extend "
                                + "Dramafinder's base class directly");
            }
        }
        return null;
    }

    static boolean isSpringClass(J.ClassDeclaration c) {
        JavaType.FullyQualified parent = c.getExtends() == null ? null : TypeUtils.asFullyQualified(c.getExtends().getType());
        return parent != null && (parent.getFullyQualifiedName().equals(SPRING_BASE) || isCopiedSpringBase(parent));
    }

    /**
     * A project's copy of {@code SpringPlaywrightIT}, from the template Dramafinder 1.x projects started with: an
     * abstract class extending {@code AbstractBasePlaywrightIT} with {@code @SpringBootTest}.
     */
    static boolean isCopiedSpringBase(JavaType.FullyQualified type) {
        return type != null && !BASE_TYPES.contains(type.getFullyQualifiedName())
                && type.hasFlags(org.openrewrite.java.tree.Flag.Abstract) && type.getSupertype() != null
                && type.getSupertype().getFullyQualifiedName().equals(BASE)
                && type.getAnnotations().stream().anyMatch(a -> a.getFullyQualifiedName()
                        .equals("org.springframework.boot.test.context.SpringBootTest"));
    }

    /** One of Dramafinder's base types, or a project's copy of {@code SpringPlaywrightIT}. */
    static boolean isBaseType(JavaType type) {
        JavaType.FullyQualified fq = TypeUtils.asFullyQualified(type);
        return fq != null && (BASE_TYPES.contains(fq.getFullyQualifiedName()) || isCopiedSpringBase(fq));
    }

    /** The base class's {@code page} field. */
    static boolean isPageField(Expression e) {
        if (e instanceof J.FieldAccess f && f.getTarget() instanceof J.Identifier t && t.getSimpleName().equals("this")) {
            e = f.getName();
        }
        return e instanceof J.Identifier id && id.getSimpleName().equals("page") && id.getFieldType() != null
                && isBaseType(id.getFieldType().getOwner());
    }

    /** A call to a base class method, on this test. */
    static boolean isBaseCall(J.MethodInvocation m) {
        if (m.getSelect() != null && !(m.getSelect() instanceof J.Identifier s
                && (s.getSimpleName().equals("this") || s.getSimpleName().equals("super")))) {
            return false;
        }
        return m.getMethodType() != null && isBaseType(m.getMethodType().getDeclaringType());
    }

    /** {@code getPage()} on this test: the base class's page. */
    static boolean isGetPage(J.MethodInvocation m) {
        return isBaseCall(m) && m.getSimpleName().equals("getPage") && m.getArguments().stream().allMatch(a -> a instanceof J.Empty);
    }

    /**
     * {@code page.navigate(getUrl() + "/path")} on the base class's page: the path, after the base URL, to navigate
     * to on the Unified Page, without its leading slash ({@code "plan?week=" + monday}); {@code null} for any other
     * call.
     */
    static Expression baseUrlNavigationPath(J.MethodInvocation m) {
        List<Expression> operands = baseUrlNavigation(m);
        if (operands == null) {
            return null;
        }
        List<Expression> tail = new ArrayList<>(operands.subList(1, operands.size()));
        if (!tail.isEmpty() && tail.get(0) instanceof J.Literal l && l.getValue() instanceof String s && s.startsWith("/")) {
            if (s.length() == 1 && tail.size() > 1) {
                tail.remove(0);
            } else {
                tail.set(0, Stubs.literal(s.substring(1)));
            }
        }
        if (tail.isEmpty()) {
            return Stubs.literal("");
        }
        Expression path = tail.get(0).withPrefix(Space.EMPTY);
        for (Expression next : tail.subList(1, tail.size())) {
            path = new J.Binary(java.util.UUID.randomUUID(), Space.EMPTY, Markers.EMPTY, path,
                    JLeftPadded.build(J.Binary.Type.Addition).withBefore(Space.SINGLE_SPACE),
                    next.withPrefix(Space.SINGLE_SPACE), JavaType.Primitive.String);
        }
        return path;
    }

    /**
     * The view a {@code page.navigate(getUrl() + ..)} opens, when its path is a literal exactly one {@code @Route}
     * has, as for {@code getView()}: {@code queryName} and {@code queryValue} are {@code null} for a URL without a
     * query, else its one parameter, whose value is an expression ({@code "/plan?week=" + monday}).
     */
    record RouteNavigation(String viewClass, String queryName, Expression queryValue) {
    }

    /**
     * {@code page.navigate(getUrl() + "/plan")} or {@code page.navigate(getUrl() + "/plan?week=" + monday)} on the
     * base class's page, where one {@code @Route} has the path; {@code null} for any other call, which keeps its
     * string path.
     */
    static RouteNavigation routeNavigation(J.MethodInvocation m, ExecutionContext ctx) {
        List<Expression> operands = baseUrlNavigation(m);
        if (operands == null) {
            return null;
        }
        StringBuilder literal = new StringBuilder();
        int rest = 1;
        while (rest < operands.size() && operands.get(rest) instanceof J.Literal l && l.getValue() instanceof String s) {
            literal.append(s);
            rest++;
        }
        List<Expression> values = operands.subList(rest, operands.size());
        int query = literal.indexOf("?");
        String path = query < 0 ? literal.toString() : literal.substring(0, query);
        if (path.contains("#")) {
            return null;
        }
        String view = Routes.viewAt(path, ctx);
        if (view == null) {
            return null;
        }
        if (query < 0) {
            return values.isEmpty() ? new RouteNavigation(view, null, null) : null;
        }
        String name = literal.substring(query + 1);
        if (values.size() != 1 || !name.endsWith("=")) {
            return null;
        }
        name = name.substring(0, name.length() - 1);
        return name.isEmpty() || name.matches(".*[=&#?].*") ? null
                : new RouteNavigation(view, name, values.get(0).withPrefix(Space.EMPTY));
    }

    /**
     * The operands of the URL in {@code page.navigate(getUrl() + ..)} on the base class's page, the first of them
     * the {@code getUrl()} call; {@code null} for any other call.
     */
    static List<Expression> baseUrlNavigation(J.MethodInvocation m) {
        if (!m.getSimpleName().equals("navigate") || m.getArguments().size() != 1 || m.getSelect() == null
                || !(isPageField(m.getSelect()) || m.getSelect() instanceof J.MethodInvocation s && isGetPage(s))) {
            return null;
        }
        List<Expression> operands = new ArrayList<>();
        // without getUrl(), the rest must still be a string: getUrl() + id + "/edit" isn't id + "/edit"
        return concatenation(m.getArguments().get(0), operands) && operands.get(0) instanceof J.MethodInvocation first
                && isGetUrl(first) && (operands.size() == 1 || TypeUtils.isString(operands.get(1).getType()))
                ? operands : null;
    }

    /** {@code getUrl()} on this test: the base URL, which is configuration in a Unified UI Test. */
    static boolean isGetUrl(J.MethodInvocation m) {
        return isBaseCall(m) && m.getSimpleName().equals("getUrl") && m.getArguments().stream().allMatch(a -> a instanceof J.Empty);
    }

    /** The operands of a string concatenation {@code a + b + c}, left to right; false if it isn't one. */
    private static boolean concatenation(Expression e, List<Expression> operands) {
        if (e instanceof J.Binary b && b.getOperator() == J.Binary.Type.Addition) {
            if (!TypeUtils.isString(b.getType())) {
                return false;
            }
            return concatenation(b.getLeft(), operands) && operands.add(b.getRight());
        }
        operands.add(e);
        return true;
    }

    /** A call that needs the test base: a base class method, or a call handed or made on the base class's page. */
    static boolean usesTestBase(J.MethodInvocation m) {
        return isBaseCall(m) || m.getSelect() != null && isPageField(m.getSelect())
                || m.getArguments().stream().anyMatch(Dramafinder::isPageField);
    }

    /** A Dramafinder or Playwright method or constructor: code that runs on Playwright only. */
    static boolean isToolType(JavaType.FullyQualified type) {
        if (type == null) {
            return false;
        }
        String name = type.getFullyQualifiedName();
        return name.startsWith("org.vaadin.addons.dramafinder.") || name.startsWith("com.microsoft.playwright.");
    }

    static boolean isToolCall(J j) {
        if (j instanceof J.MethodInvocation m) {
            return m.getMethodType() != null && !isBaseCall(m) && (isToolType(m.getMethodType().getDeclaringType())
                    || isCustomElement(m.getMethodType().getDeclaringType()));
        }
        return j instanceof J.NewClass n && (isToolType(TypeUtils.asFullyQualified(n.getType()))
                || isCustomElement(TypeUtils.asFullyQualified(n.getType())));
    }

    /** A project's own Dramafinder element: a class extending Dramafinder's {@code VaadinElement}. */
    static boolean isCustomElement(JavaType.FullyQualified type) {
        if (type == null || isToolType(type)) {
            return false;
        }
        for (JavaType.FullyQualified t = type.getSupertype(); t != null; t = t.getSupertype()) {
            if (t.getFullyQualifiedName().equals("org.vaadin.addons.dramafinder.element.VaadinElement")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the recipes can migrate the class: it uses no base class member they don't convert. A test that
     * calls {@code loginAs(..)}, overrides {@code prepareBrowserContext(..)} or computes its view is left as it is.
     * Members of a project's copy of {@code SpringPlaywrightIT} count as the test's own when the copy is among
     * {@code copies} ({@link DramafinderCopies}).
     */
    static boolean migratable(J.ClassDeclaration c, Map<String, J.ClassDeclaration> copies) {
        return blockers(c, copies).isEmpty();
    }

    /**
     * What keeps the recipes from migrating the class, one phrase per base class member they don't convert
     * ({@code calls loginAs(..) of SpringPlaywrightIT}); empty when they can migrate it.
     */
    static List<String> blockers(J.ClassDeclaration c, Map<String, J.ClassDeclaration> copies) {
        DramafinderCopies.Merged merged = DramafinderCopies.merge(c, copies);
        Set<String> blockers = new LinkedHashSet<>(merged.blockers());
        blockers.addAll(ownBlockers(merged.c(), merged.inlined()));
        return new ArrayList<>(blockers);
    }

    /** The blockers of a class whose given members came from its copied base class, each saying where. */
    private static List<String> ownBlockers(J.ClassDeclaration c, Map<java.util.UUID, String> inlined) {
        Set<String> blockers = new LinkedHashSet<>();
        Set<java.util.UUID> seedingSuperCalls = new HashSet<>();
        Set<String> overridden = new HashSet<>(); // super.x() in an override of x(): the override says it
        for (Statement s : c.getBody().getStatements()) {
            if (!(s instanceof J.MethodDeclaration m)) {
                continue;
            }
            overridden.add(m.getSimpleName());
            if (isSeedingSetup(m)) {
                List<Statement> body = m.getBody().getStatements();
                seedingSuperCalls.add(body.get(body.size() - 1).getId());
                continue;
            }
            String owner = inlined.containsKey(m.getId()) ? null : overriddenBaseOf(c, m);
            if (owner == null || m.getSimpleName().equals("getUrl")
                    || m.getSimpleName().equals("getView") && viewOf(c) != null) {
                continue;
            }
            blockers.add(m.getSimpleName().equals("getView") ? "getView() returns no string literal"
                    : "overrides " + m.getSimpleName() + (m.getParameters().stream().allMatch(p -> p instanceof J.Empty)
                            ? "()" : "(..)") + " of " + owner);
        }
        for (Statement s : c.getBody().getStatements()) {
            String where = inlined.containsKey(s.getId()) ? " in " + inlined.get(s.getId()) : "";
            Set<java.util.UUID> navigationBaseUrls = new HashSet<>(); // page.navigate(getUrl() + ..): the setup converts it
            new JavaIsoVisitor<Integer>() {
                @Override
                public J.MethodInvocation visitMethodInvocation(J.MethodInvocation m, Integer p) {
                    List<Expression> navigation = baseUrlNavigation(m);
                    if (navigation != null) {
                        navigationBaseUrls.add(navigation.get(0).getId());
                    }
                    boolean superOfOverride = m.getSelect() instanceof J.Identifier sel && sel.getSimpleName().equals("super")
                            && overridden.contains(m.getSimpleName());
                    if (isBaseCall(m) && !CONVERTED_CALLS.contains(m.getSimpleName()) && !seedingSuperCalls.contains(m.getId())
                            && !superOfOverride && !navigationBaseUrls.contains(m.getId())) {
                        blockers.add("calls " + m.getSimpleName() + (m.getMethodType().getParameterTypes().isEmpty() ? "()" : "(..)")
                                + " of " + m.getMethodType().getDeclaringType().getClassName() + where);
                    }
                    return super.visitMethodInvocation(m, p);
                }

                @Override
                public J.Identifier visitIdentifier(J.Identifier id, Integer p) {
                    // a base class field other than page (the page itself the Escape Hatch replaces)
                    if (id.getFieldType() != null && isBaseType(id.getFieldType().getOwner()) && !id.getSimpleName().equals("page")) {
                        blockers.add("uses " + id.getSimpleName() + " of "
                                + TypeUtils.asFullyQualified(id.getFieldType().getOwner()).getClassName() + where);
                    }
                    return id;
                }
            }.visit(s, 0);
        }
        return new ArrayList<>(blockers);
    }

    /**
     * An override of the base class's {@code setupTest()} that prepares the test, typically seeding data, and then
     * calls {@code super.setupTest()}, which opens the browser page and navigates: a plain {@code @BeforeEach}
     * once the test navigates itself.
     */
    static boolean isSeedingSetup(J.MethodDeclaration m) {
        if (!m.getSimpleName().equals("setupTest") || m.getBody() == null || m.getBody().getStatements().isEmpty()
                || !m.getParameters().stream().allMatch(p -> p instanceof J.Empty)) {
            return false;
        }
        List<Statement> body = m.getBody().getStatements();
        if (!isSuperSetupTest(body.get(body.size() - 1))) {
            return false;
        }
        AtomicBoolean earlier = new AtomicBoolean();
        new JavaIsoVisitor<Integer>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation call, Integer p) {
                if (isSuperSetupTest(call)) {
                    earlier.set(true);
                }
                return super.visitMethodInvocation(call, p);
            }
        }.visit(m.getBody().withStatements(body.subList(0, body.size() - 1)), 0);
        return !earlier.get();
    }

    /** {@code super.setupTest()}: the base class's per-test setup. */
    static boolean isSuperSetupTest(J j) {
        return j instanceof J.MethodInvocation call && call.getSimpleName().equals("setupTest")
                && call.getSelect() instanceof J.Identifier s && s.getSimpleName().equals("super")
                && call.getArguments().stream().allMatch(a -> a instanceof J.Empty) && isBaseCall(call);
    }

    /** The simple name of the base class whose method {@code m} overrides, or {@code null}. */
    static String overriddenBaseOf(J.ClassDeclaration c, J.MethodDeclaration m) {
        if (m.getMethodType() == null || m.hasModifier(J.Modifier.Type.Static)) {
            return null;
        }
        for (JavaType.FullyQualified t = c.getType() == null ? null : c.getType().getSupertype(); t != null; t = t.getSupertype()) {
            if (isBaseType(t) && t.getMethods().stream()
                    .anyMatch(b -> b.getName().equals(m.getSimpleName()) && b.getParameterTypes().size() == m.getMethodType().getParameterTypes().size())) {
                return t.getClassName();
            }
        }
        // HasTestView, the interface the base class implements
        return CONVERTED_OVERRIDES.contains(m.getSimpleName()) && m.getParameters().stream().allMatch(p -> p instanceof J.Empty)
                ? "HasTestView" : null;
    }

    /**
     * The path each test starts at: what the class's {@code getView()} returns, {@code ""} when it doesn't
     * override it, {@code null} when it returns anything but a string literal.
     */
    static String viewOf(J.ClassDeclaration c) {
        for (Statement s : c.getBody().getStatements()) {
            if (s instanceof J.MethodDeclaration m && m.getSimpleName().equals("getView")
                    && m.getParameters().stream().allMatch(p -> p instanceof J.Empty)) {
                if (m.getBody() != null && m.getBody().getStatements().size() == 1
                        && m.getBody().getStatements().get(0) instanceof J.Return r
                        && r.getExpression() instanceof J.Literal l && l.getValue() instanceof String view) {
                    return view;
                }
                return null;
            }
        }
        return "";
    }
}
