package com.vaadin.testing.unified.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.domain.JavaEnumConstant;
import com.tngtech.archunit.core.domain.JavaFieldAccess;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.PackageMatcher;
import com.tngtech.archunit.core.domain.properties.CanBeAnnotated;
import com.tngtech.archunit.core.domain.properties.HasAnnotations;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.vaadin.testing.unified.HasEscapeHatch;
import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * The Unified UI Test style as ArchUnit rules (spec 12, "Style rules"). Opt-in: add {@code unified-test-archunit}
 * at test scope and check the rules from a plain test:
 *
 * <pre>{@code
 * @Test
 * void followsTheUnifiedStyle() {
 *     UnifiedStyleRules.ALL.check(new ClassFileImporter().importPackages("com.example"));
 * }
 * }</pre>
 *
 * A Unified UI Test is a class annotated, directly or through a meta-annotation, with {@code @UnifiedUITest} or
 * {@code @UnifiedSpringBootTest} (on itself, a superclass or an enclosing class), or a class with a test method
 * that takes a {@link UnifiedPage}. Other classes are not checked, except by the opt-in {@link #PARITY_CHECK},
 * which checks the classes that carry {@code @ParityCheck}, on themselves or on a method. The rules know JUnit,
 * Spring, Flow's routes and the Testing Tools by class name only, so none of them has to be on the class path.
 * <p>
 * Each rule allows an empty selection: a code base without Unified UI Tests passes. Wrap a rule in ArchUnit's
 * {@code FreezingArchRule} to adopt it in a suite with existing violations.
 */
public final class UnifiedStyleRules {

    private static final String JUPITER = "org.junit.jupiter.api.";
    private static final String TEST = JUPITER + "Test";
    private static final String TEST_TEMPLATE = JUPITER + "TestTemplate";
    private static final Set<String> TEST_ANNOTATIONS = Set.of(TEST, TEST_TEMPLATE, JUPITER + "RepeatedTest",
            "org.junit.jupiter.params.ParameterizedTest");
    private static final Set<String> LIFECYCLE_ANNOTATIONS = Set.of(JUPITER + "BeforeEach", JUPITER + "AfterEach",
            JUPITER + "BeforeAll", JUPITER + "AfterAll");
    private static final String DISPLAY_NAME = JUPITER + "DisplayName";
    private static final String DISPLAY_NAME_GENERATION = JUPITER + "DisplayNameGeneration";

    private static final String UNIFIED_UI_TEST = UnifiedUITest.class.getName();
    private static final String UNIFIED_SPRING_BOOT_TEST = "com.vaadin.testing.unified.spring.UnifiedSpringBootTest";
    private static final String UNIFIED_PAGE = UnifiedPage.class.getName();
    private static final String HAS_ESCAPE_HATCH = HasEscapeHatch.class.getName();
    private static final String REQUIRES_TESTING_TOOL = RequiresTestingTool.class.getName();
    private static final String PARITY_CHECK_ANNOTATION = ParityCheck.class.getName();
    /** What makes a class one of the application's Flow views: a route annotation. */
    private static final Set<String> ROUTE_ANNOTATIONS = Set.of("com.vaadin.flow.router.Route",
            "com.vaadin.flow.router.RouteAlias");
    private static final PackageMatcher UNIFIED_API = PackageMatcher.of("com.vaadin.testing.unified..");

    /** Wait APIs of the Testing Tools: owner class name to the method names that wait. */
    private static final Map<String, Predicate<String>> TOOL_WAITS = Map.of(
            "java.lang.Thread", "sleep"::equals,
            "com.microsoft.playwright.Page", Set.of("waitForTimeout", "waitForSelector")::contains,
            "com.microsoft.playwright.Frame", Set.of("waitForTimeout", "waitForSelector")::contains,
            "com.microsoft.playwright.Locator", "waitFor"::equals,
            "com.vaadin.testbench.TestBenchTestCase", "waitUntil"::equals,
            "com.vaadin.testbench.BrowserTestBase", "waitUntil"::equals,
            "com.vaadin.testbench.ElementQuery", "waitForFirst"::equals,
            "com.vaadin.testing.unified.selenium.TestBenchEscapeHatch",
            name -> name.startsWith("waitUntil") || name.startsWith("waitFor"));
    /** Classes and packages that are a wait whatever is called on them. */
    private static final Set<String> WAIT_CLASSES = Set.of("org.openqa.selenium.support.ui.WebDriverWait",
            "org.openqa.selenium.support.ui.FluentWait");
    private static final PackageMatcher AWAITILITY = PackageMatcher.of("org.awaitility..");

    /** The Testing Tools' own packages, in matching order, with the Testing Tool that has them. */
    private static final List<Map.Entry<PackageMatcher, String>> TOOL_PACKAGES = List.of(
            Map.entry(PackageMatcher.of("com.microsoft.playwright.."), "PLAYWRIGHT"),
            Map.entry(PackageMatcher.of("org.vaadin.addons.dramafinder.."), "PLAYWRIGHT"),
            Map.entry(PackageMatcher.of("com.vaadin.browserless.."), "BROWSERLESS"),
            Map.entry(PackageMatcher.of("com.vaadin.testbench.unit.."), "BROWSERLESS"),
            Map.entry(PackageMatcher.of("com.vaadin.testbench.."), "SELENIUM"),
            Map.entry(PackageMatcher.of("com.vaadin.flow.component..testbench.."), "SELENIUM"),
            Map.entry(PackageMatcher.of("org.openqa.selenium.."), "SELENIUM"));
    /** Flow components: unwrapped on Browserless only. */
    private static final PackageMatcher FLOW_COMPONENTS = PackageMatcher.of("com.vaadin.flow.component..");

    /** Unified UI Tests: the classes the rules check. */
    static final DescribedPredicate<JavaClass> UNIFIED_UI_TESTS =
            DescribedPredicate.describe("are Unified UI Tests", UnifiedStyleRules::isUnifiedUITest);

    /**
     * Every test method of a Unified UI Test reads as a sentence: it has a {@code @DisplayName} with at least two
     * words, or its class (or an enclosing class, for {@code @Nested}) has {@code @DisplayNameGeneration}.
     */
    public static final ArchRule SCENARIO_SENTENCE = classes().that(UNIFIED_UI_TESTS)
            .should(new ArchCondition<JavaClass>("name every test with a scenario sentence") {
                @Override
                public void check(JavaClass testClass, ConditionEvents events) {
                    checkScenarioSentences(testClass, events);
                }
            })
            .as("Scenario sentence: every test in a Unified UI Test reads as a sentence")
            .allowEmptyShould(true);

    /**
     * Unified UI Tests don't wait on their own: no {@code Thread.sleep(..)}, no Testing Tool wait API (Playwright's
     * {@code waitForTimeout}, {@code waitForSelector}, {@code Locator.waitFor}; TestBench's {@code waitUntil},
     * {@code waitForFirst}; Selenium's {@code WebDriverWait} and {@code FluentWait}), no Awaitility. The Unified
     * API waits by itself, and {@code page.waitUntil(..)} covers the rest.
     * <p>
     * Except in Escape Hatch code, which gets none of the Unified API's waiting: a Testing Tool's own wait API is
     * allowed in code that declares {@code @RequiresTestingTool} for that Testing Tool (TestBench and Selenium:
     * {@code SELENIUM}; Playwright: {@code PLAYWRIGHT}). That is a test method with the annotation, or on its class
     * or an enclosing class, and a method of the class that only such tests reach, directly or through the class's
     * own methods, as for {@link #TOOL_CODE_NEEDS_CAPABILITY}. Lifecycle methods and constructors run for every
     * test, so they need the annotation on the class. {@code Thread.sleep(..)} and Awaitility fail anywhere, and
     * so does a wait in a helper that a test without the annotation also reaches.
     */
    public static final ArchRule NO_RAW_WAITS = classes().that(UNIFIED_UI_TESTS)
            .should(new ArchCondition<JavaClass>("not wait with Thread.sleep or a Testing Tool's wait API") {
                @Override
                public void check(JavaClass testClass, ConditionEvents events) {
                    checkRawWaits(testClass, events);
                }
            })
            .as("No raw waits: Unified UI Tests wait through the Unified API only")
            .allowEmptyShould(true);

    /**
     * A test that reaches a Testing Tool's own code, directly or through its class's own methods, says so with
     * {@code @RequiresTestingTool} on the test method or its class (or an enclosing class), so other Testing Tools
     * skip it. Testing Tool code is a call to {@code unwrap(..)} or to an {@code ...EscapeHatch.of(..)}, or any use
     * of the Playwright, Dramafinder, TestBench, Selenium or Browserless Test packages. A code unit that calls
     * {@code tryUnwrap(..)} is an optional extra check (spec 08) and may use the Testing Tool types it unwraps, and
     * so may the class's own methods it calls; an {@code unwrap(..)} or Escape Hatch there still counts.
     * Lifecycle methods ({@code @BeforeEach}, ...) and constructors run for every test, so they need the
     * annotation on the class.
     */
    public static final ArchRule TOOL_CODE_NEEDS_CAPABILITY = classes().that(UNIFIED_UI_TESTS)
            .and().areNotAnonymousClasses().and().areNotLocalClasses()
            .should(new ArchCondition<JavaClass>("declare @RequiresTestingTool where a test reaches Testing Tool code") {
                @Override
                public void check(JavaClass testClass, ConditionEvents events) {
                    checkToolCode(testClass, events);
                }
            })
            .as("Testing Tool code needs its Capability: a test that leaves the Unified API has @RequiresTestingTool")
            .allowEmptyShould(true);

    /** The classes {@link #PARITY_CHECK} checks: they, or some of their methods, carry {@code @ParityCheck}. */
    static final DescribedPredicate<JavaClass> IN_PARITY_CHECK =
            DescribedPredicate.describe("are in the Parity Check", UnifiedStyleRules::isInParityCheck);

    /**
     * A test in the Parity Check ({@code @ParityCheck}, ADRs 0032 and 0033) runs unchanged on a Vaadin 8
     * application, which has no Flow views and no Escape Hatch. The rule rejects, in such a test:
     * <ul>
     * <li>navigating by view class: {@code navigate(Class)} and the {@code navigate(Class, ..)} overloads;</li>
     * <li>{@code isAt(..)};</li>
     * <li>{@code @UnifiedSpringBootTest} on its class;</li>
     * <li>the application's Flow views: any use of a class annotated {@code @Route} or {@code @RouteAlias}. Other
     * Flow types, which the Unified API itself names, are allowed;</li>
     * <li>Escape Hatches: {@code unwrap(..)} and {@code tryUnwrap(..)}, any use of an {@code ...EscapeHatch} class,
     * and any use of the Playwright, Dramafinder, TestBench, Selenium or Browserless Test packages.</li>
     * </ul>
     * With {@code @ParityCheck} on the class (a superclass, an interface or an enclosing class), every method and
     * constructor of the class is checked. With it on test methods only, those methods are, with the class's own
     * methods they reach (as for {@link #TOOL_CODE_NEEDS_CAPABILITY}), and the constructors and lifecycle methods,
     * which run for every test. Not part of {@link #ALL}: outside a Parity Check, tests should navigate by route
     * class.
     */
    public static final ArchRule PARITY_CHECK = classes().that(IN_PARITY_CHECK)
            .should(new ArchCondition<JavaClass>("run unchanged on Vaadin 8: by path, no views, no Escape Hatch") {
                @Override
                public void check(JavaClass testClass, ConditionEvents events) {
                    checkParity(testClass, events);
                }
            })
            .as("Parity Check: a test marked @ParityCheck runs unchanged on the Vaadin 8 application")
            .allowEmptyShould(true);

    /** {@link #SCENARIO_SENTENCE}, {@link #NO_RAW_WAITS} and {@link #TOOL_CODE_NEEDS_CAPABILITY}. */
    public static final ArchRule ALL = CompositeArchRule.of(SCENARIO_SENTENCE)
            .and(NO_RAW_WAITS)
            .and(TOOL_CODE_NEEDS_CAPABILITY);

    private UnifiedStyleRules() {}

    // ---------------------------------------------------------------- Unified UI Tests

    static boolean isUnifiedUITest(JavaClass javaClass) {
        return carries(javaClass, UNIFIED_UI_TEST) || carries(javaClass, UNIFIED_SPRING_BOOT_TEST)
                || selfAndEnclosing(javaClass).stream().anyMatch(UnifiedStyleRules::hasUnifiedPageTest);
    }

    private static boolean hasUnifiedPageTest(JavaClass javaClass) {
        return javaClass.getMethods().stream()
                .filter(UnifiedStyleRules::isTestMethod)
                .anyMatch(method -> method.getRawParameterTypes().stream()
                        .anyMatch(type -> type.getName().equals(UNIFIED_PAGE)));
    }

    private static boolean isTestMethod(JavaMethod method) {
        return method.getAnnotations().stream().anyMatch(a -> TEST_ANNOTATIONS.contains(a.getRawType().getName()))
                || method.isMetaAnnotatedWith(TEST) || method.isMetaAnnotatedWith(TEST_TEMPLATE);
    }

    private static boolean isLifecycleMethod(JavaMethod method) {
        return method.getAnnotations().stream()
                .anyMatch(a -> LIFECYCLE_ANNOTATIONS.contains(a.getRawType().getName()));
    }

    /** The annotation is on the class, a superclass or interface, or an enclosing class, directly or as meta. */
    private static boolean carries(JavaClass javaClass, String annotation) {
        return selfAndEnclosing(javaClass).stream()
                .flatMap(c -> Stream.concat(Stream.concat(Stream.of(c), c.getAllRawSuperclasses().stream()),
                        c.getAllRawInterfaces().stream()))
                .anyMatch(c -> annotated(c, annotation));
    }

    private static boolean annotated(CanBeAnnotated element, String annotation) {
        return element.isAnnotatedWith(annotation) || element.isMetaAnnotatedWith(annotation);
    }

    private static List<JavaClass> selfAndEnclosing(JavaClass javaClass) {
        List<JavaClass> classes = new ArrayList<>();
        for (Optional<JavaClass> c = Optional.of(javaClass); c.isPresent(); c = c.get().getEnclosingClass()) {
            classes.add(c.get());
        }
        return classes;
    }

    // ---------------------------------------------------------------- Scenario sentence

    private static void checkScenarioSentences(JavaClass testClass, ConditionEvents events) {
        boolean generated = carries(testClass, DISPLAY_NAME_GENERATION);
        for (JavaMethod method : testClass.getMethods()) {
            if (!isTestMethod(method) || generated) {
                continue;
            }
            Optional<String> displayName = method.tryGetAnnotationOfType(DISPLAY_NAME)
                    .flatMap(a -> a.get("value")).map(String::valueOf);
            if (displayName.isEmpty()) {
                events.add(SimpleConditionEvent.violated(method, "Scenario sentence: test " + describe(method)
                        + " has no @DisplayName; add @DisplayName(\"<what the user does>\") to it, "
                        + "or @DisplayNameGeneration on the class"));
            } else if (!displayName.get().strip().contains(" ")) {
                events.add(SimpleConditionEvent.violated(method, "Scenario sentence: test " + describe(method)
                        + " has @DisplayName(\"" + displayName.get() + "\"), which is no sentence; "
                        + "say what the user does, e.g. @DisplayName(\"Saving a name shows a notification\")"));
            }
        }
    }

    // ---------------------------------------------------------------- No raw waits

    /** A raw wait, and the Testing Tool whose wait API it is ({@code null} for a sleep or Awaitility). */
    private record Wait(String what, String tool) {}

    private static void checkRawWaits(JavaClass testClass, ConditionEvents events) {
        Map<JavaCodeUnit, List<Set<String>>> declared = null;
        Set<String> reported = new HashSet<>();
        for (JavaAccess<?> access : testClass.getAccessesFromSelf()) {
            Optional<Wait> wait = rawWait(access);
            if (wait.isEmpty()) {
                continue;
            }
            String tool = wait.get().tool();
            List<Set<String>> reachedFrom = List.of();
            if (tool != null) {
                if (declared == null) {
                    declared = declaredTools(testClass);
                }
                reachedFrom = declared.getOrDefault(access.getOrigin(), List.of());
                if (!reachedFrom.isEmpty() && reachedFrom.stream().allMatch(tools -> tools.contains(tool))) {
                    continue; // Escape Hatch code that declares its Testing Tool
                }
            }
            Set<String> others = new TreeSet<>();
            reachedFrom.stream().filter(tools -> !tools.contains(tool)).forEach(others::addAll);
            String another = others.isEmpty() ? ""
                    : ", a " + tool + " wait in code that declares @RequiresTestingTool(" + String.join(", ", others)
                            + ")";
            String message = "No raw waits: " + name(access.getOrigin()) + " waits with " + wait.get().what() + " "
                    + access.getSourceCodeLocation() + another + "; let the Unified API wait: assertThat(..) retries "
                    + "until the timeout, page.waitUntil(..) waits for anything else";
            // new WebDriverWait(..).until(..) is one wait
            if (reported.add(message)) {
                events.add(SimpleConditionEvent.violated(access, message));
            }
        }
    }

    private static Optional<Wait> rawWait(JavaAccess<?> access) {
        JavaClass owner = access.getTargetOwner();
        String name = access.getTarget().getName();
        if (AWAITILITY.matches(owner.getPackageName())) {
            return Optional.of(new Wait("Awaitility (" + owner.getSimpleName() + "." + name + ")", null));
        }
        for (JavaClass type : typeHierarchy(owner)) {
            if (WAIT_CLASSES.contains(type.getName())) {
                return Optional.of(new Wait(type.getSimpleName(), toolOf(type)));
            }
            Predicate<String> waits = TOOL_WAITS.get(type.getName());
            if (access instanceof JavaCall<?> && waits != null && waits.test(name)) {
                return Optional.of(new Wait(type.getSimpleName() + "." + name + "(..)", toolOf(type)));
            }
        }
        return Optional.empty();
    }

    /** The Testing Tool that has {@code type}: from its package, or from the name of an Escape Hatch. */
    private static String toolOf(JavaClass type) {
        return toolType(type, "", null, "").map(ToolUse::tool)
                .orElseGet(() -> type.getSimpleName().endsWith("EscapeHatch")
                        ? toolOfEscapeHatch(type.getSimpleName())
                        : null);
    }

    /**
     * For each code unit of the test class (or, for an anonymous or local class, of the class it is in), the
     * Testing Tools declared by each test, lifecycle method or constructor that reaches it, directly or through the
     * class's own code units. A code unit no test reaches has no entry.
     */
    private static Map<JavaCodeUnit, List<Set<String>>> declaredTools(JavaClass testClass) {
        JavaClass home = testClass;
        while ((home.isAnonymousClass() || home.isLocalClass()) && home.getEnclosingClass().isPresent()) {
            home = home.getEnclosingClass().get();
        }
        Set<String> classTools = classTools(home);
        Map<JavaCodeUnit, Set<String>> starts = new HashMap<>();
        home.getConstructors().forEach(constructor -> starts.put(constructor, classTools));
        home.getStaticInitializer().ifPresent(initializer -> starts.put(initializer, classTools));
        for (JavaMethod method : home.getMethods()) {
            if (isTestMethod(method)) {
                Set<String> tools = new HashSet<>(classTools);
                tools.addAll(tools(method));
                starts.put(method, tools);
            } else if (isLifecycleMethod(method)) {
                starts.put(method, classTools);
            }
        }
        Map<JavaCodeUnit, List<Set<String>>> declared = new HashMap<>();
        for (Map.Entry<JavaCodeUnit, Set<String>> start : starts.entrySet()) {
            for (Reach reach : reachable(start.getKey(), home)) {
                declared.computeIfAbsent(reach.codeUnit(), codeUnit -> new ArrayList<>()).add(start.getValue());
            }
        }
        return declared;
    }

    /** The Testing Tools in {@code @RequiresTestingTool} on the class, as {@link #carries} finds it. */
    private static Set<String> classTools(JavaClass javaClass) {
        Set<String> tools = new HashSet<>();
        selfAndEnclosing(javaClass).stream()
                .flatMap(c -> Stream.concat(Stream.concat(Stream.of(c), c.getAllRawSuperclasses().stream()),
                        c.getAllRawInterfaces().stream()))
                .forEach(c -> tools.addAll(tools(c)));
        return tools;
    }

    /** The Testing Tools in {@code @RequiresTestingTool} on {@code element}, directly or as meta-annotation. */
    private static Set<String> tools(HasAnnotations<?> element) {
        Set<String> tools = new HashSet<>();
        Deque<JavaAnnotation<?>> annotations = new ArrayDeque<>(element.getAnnotations());
        Set<String> seen = new HashSet<>();
        while (!annotations.isEmpty()) {
            JavaAnnotation<?> annotation = annotations.removeFirst();
            JavaClass type = annotation.getRawType();
            if (type.getName().equals(REQUIRES_TESTING_TOOL)) {
                annotation.get("value").filter(Object[].class::isInstance).map(Object[].class::cast).stream()
                        .flatMap(Stream::of)
                        .filter(JavaEnumConstant.class::isInstance)
                        .forEach(tool -> tools.add(((JavaEnumConstant) tool).name()));
            } else if (seen.add(type.getName())) {
                annotations.addAll(type.getAnnotations());
            }
        }
        return tools;
    }

    private static List<JavaClass> typeHierarchy(JavaClass javaClass) {
        List<JavaClass> types = new ArrayList<>();
        types.add(javaClass);
        types.addAll(javaClass.getAllRawSuperclasses());
        types.addAll(javaClass.getAllRawInterfaces());
        return types;
    }

    // ---------------------------------------------------------------- Testing Tool code needs its Capability

    /** Where a code unit leaves the Unified API, and the Testing Tool that has the code, if known. */
    private record ToolUse(String what, String tool, JavaCodeUnit where, String location) {}

    private static void checkToolCode(JavaClass testClass, ConditionEvents events) {
        boolean classDeclares = carries(testClass, REQUIRES_TESTING_TOOL);
        if (classDeclares) {
            return;
        }
        List<JavaCodeUnit> classWide = new ArrayList<>(testClass.getConstructors());
        testClass.getStaticInitializer().ifPresent(classWide::add);
        for (JavaMethod method : testClass.getMethods()) {
            if (isTestMethod(method)) {
                if (!annotated(method, REQUIRES_TESTING_TOOL)) {
                    reachedToolUse(method, testClass).ifPresent(use -> events.add(SimpleConditionEvent.violated(
                            method, "Testing Tool code needs its Capability: test " + describe(method) + " "
                                    + reached(method, use) + " without @RequiresTestingTool; add "
                                    + annotation(use) + " on the test method or the class, use tryUnwrap(..) "
                                    + "for a check that runs everywhere, or stay in the Unified API")));
                }
            } else if (isLifecycleMethod(method)) {
                classWide.add(method);
            }
        }
        for (JavaCodeUnit codeUnit : classWide) {
            reachedToolUse(codeUnit, testClass).ifPresent(use -> events.add(SimpleConditionEvent.violated(
                    codeUnit, "Testing Tool code needs its Capability: " + describe(codeUnit) + " runs for every "
                            + "test and " + reached(codeUnit, use) + " without @RequiresTestingTool; add "
                            + annotation(use) + " on the class, or stay in the Unified API")));
        }
    }

    private static String reached(JavaCodeUnit start, ToolUse use) {
        String where = use.where().equals(start) ? "" : " in " + name(use.where());
        return use.what() + where + " " + use.location();
    }

    private static String annotation(ToolUse use) {
        return "@RequiresTestingTool(TestingTool." + (use.tool() == null ? "<the one you unwrap for>" : use.tool())
                + ")";
    }

    /** The first Testing Tool code {@code start} reaches through the test class's own code units. */
    private static Optional<ToolUse> reachedToolUse(JavaCodeUnit start, JavaClass testClass) {
        return reachable(start, testClass).stream()
                .map(reach -> toolUse(reach.codeUnit(), reach.inOptionalCheck()))
                .flatMap(Optional::stream)
                .findFirst();
    }

    /** What {@code start} reaches through the test class's own code units, {@code start} first, nearest first. */
    private static Set<Reach> reachable(JavaCodeUnit start, JavaClass testClass) {
        Set<Reach> seen = new LinkedHashSet<>();
        Deque<Reach> queue = new ArrayDeque<>(List.of(new Reach(start, false)));
        while (!queue.isEmpty()) {
            Reach reach = queue.removeFirst();
            if (!seen.add(reach)) {
                continue;
            }
            JavaCodeUnit codeUnit = reach.codeUnit();
            // what an optional check calls is part of it
            boolean inOptionalCheck = reach.inOptionalCheck() || callsTryUnwrap(codeUnit);
            Set<JavaAccess<?>> calls = new LinkedHashSet<>(codeUnit.getCallsFromSelf());
            calls.addAll(codeUnit.getCodeUnitReferencesFromSelf());
            for (JavaAccess<?> call : calls) {
                JavaClass owner = call.getTargetOwner();
                if (owner.equals(testClass)) {
                    call.getTarget().resolveMember()
                            .filter(JavaCodeUnit.class::isInstance)
                            .map(JavaCodeUnit.class::cast)
                            .ifPresent(callee -> queue.addLast(new Reach(callee, inOptionalCheck)));
                } else if ((owner.isAnonymousClass() || owner.isLocalClass())
                        && selfAndEnclosing(owner).contains(testClass)) {
                    // an anonymous or local class of the test: whatever it declares may run
                    owner.getCodeUnits().forEach(declared -> queue.addLast(new Reach(declared, inOptionalCheck)));
                }
            }
        }
        return seen;
    }

    /** A code unit the walk reached, and whether it got there through an optional check ({@code tryUnwrap}). */
    private record Reach(JavaCodeUnit codeUnit, boolean inOptionalCheck) {}

    private static boolean callsTryUnwrap(JavaCodeUnit codeUnit) {
        return codeUnit.getMethodCallsFromSelf().stream().anyMatch(call ->
                call.getTargetOwner().isAssignableTo(HAS_ESCAPE_HATCH) && call.getTarget().getName().equals("tryUnwrap"));
    }

    /**
     * Testing Tool code used directly in {@code codeUnit} (including its lambdas). Inside an optional check, only
     * entering an Escape Hatch counts.
     */
    private static Optional<ToolUse> toolUse(JavaCodeUnit codeUnit, boolean inOptionalCheck) {
        boolean optionalCheck = inOptionalCheck;
        for (JavaMethodCall call : codeUnit.getMethodCallsFromSelf()) {
            JavaClass owner = call.getTargetOwner();
            String name = call.getTarget().getName();
            if (owner.isAssignableTo(HAS_ESCAPE_HATCH) && name.equals("tryUnwrap")) {
                optionalCheck = true;
            } else if (owner.isAssignableTo(HAS_ESCAPE_HATCH) && name.equals("unwrap")) {
                return Optional.of(new ToolUse("calls the Escape Hatch " + owner.getSimpleName() + ".unwrap(..)",
                        unwrappedTool(codeUnit), codeUnit, call.getSourceCodeLocation().toString()));
            } else if (name.equals("of") && owner.getSimpleName().endsWith("EscapeHatch")) {
                return Optional.of(new ToolUse("enters the Escape Hatch " + owner.getSimpleName() + ".of(..)",
                        toolOfEscapeHatch(owner.getSimpleName()), codeUnit, call.getSourceCodeLocation().toString()));
            }
        }
        if (optionalCheck) {
            return Optional.empty();
        }
        for (JavaClass type : codeUnit.getAllInvolvedRawTypes()) {
            Optional<ToolUse> use = toolType(type, "has", codeUnit, codeUnit.getSourceCodeLocation().toString());
            if (use.isPresent()) {
                return use;
            }
        }
        for (JavaAccess<?> access : codeUnit.getAccessesFromSelf()) {
            String location = access.getSourceCodeLocation().toString();
            Optional<ToolUse> use = toolType(access.getTargetOwner(), "uses", codeUnit, location);
            if (use.isEmpty() && access instanceof JavaFieldAccess fieldAccess) {
                use = toolType(fieldAccess.getTarget().getRawType(), "uses", codeUnit, location);
            }
            if (use.isPresent()) {
                return use;
            }
        }
        for (var classObject : codeUnit.getReferencedClassObjects()) {
            Optional<ToolUse> use = toolType(classObject.getRawType(), "uses", codeUnit,
                    classObject.getSourceCodeLocation().toString());
            if (use.isPresent()) {
                return use;
            }
        }
        for (var check : codeUnit.getInstanceofChecks()) {
            Optional<ToolUse> use = toolType(check.getRawType(), "uses", codeUnit,
                    check.getSourceCodeLocation().toString());
            if (use.isPresent()) {
                return use;
            }
        }
        return Optional.empty();
    }

    private static Optional<ToolUse> toolType(JavaClass type, String verb, JavaCodeUnit codeUnit, String location) {
        JavaClass base = type.isArray() ? type.getBaseComponentType() : type;
        return TOOL_PACKAGES.stream()
                .filter(entry -> entry.getKey().matches(base.getPackageName()))
                .findFirst()
                .map(entry -> new ToolUse(verb + " " + base.getName(), entry.getValue(), codeUnit, location));
    }

    /**
     * The Testing Tool an {@code unwrap(Type.class)} in {@code codeUnit} is for, from the class literals there: a
     * Testing Tool's own type, or a Flow component, which only Browserless has.
     */
    private static String unwrappedTool(JavaCodeUnit codeUnit) {
        String tool = null;
        for (var classObject : codeUnit.getReferencedClassObjects()) {
            JavaClass type = classObject.getRawType();
            Optional<String> own = toolType(type, "", codeUnit, "").map(ToolUse::tool);
            if (own.isPresent()) {
                return own.get();
            }
            if (FLOW_COMPONENTS.matches(type.getPackageName())) {
                tool = "BROWSERLESS";
            }
        }
        return tool;
    }

    private static String toolOfEscapeHatch(String simpleName) {
        if (simpleName.startsWith("Browserless")) {
            return "BROWSERLESS";
        }
        if (simpleName.startsWith("TestBench") || simpleName.startsWith("Selenium")) {
            return "SELENIUM";
        }
        if (simpleName.startsWith("Playwright") || simpleName.startsWith("Dramafinder")) {
            return "PLAYWRIGHT";
        }
        return null;
    }

    // ---------------------------------------------------------------- Parity Check

    private static final String FIX_NAVIGATE = "navigate by the migrated application's path instead, e.g. "
            + "page.navigate(\"profile\"): the Vaadin 8 application has no Flow views";
    private static final String FIX_IS_AT = "check the path instead, with assertThat(page).hasPath(\"profile\") "
            + "or hasPathMatching(..)";
    private static final String FIX_VIEW = "name the view by its path, with navigate(\"..\") and hasPath(..) or "
            + "hasPathMatching(..): the Vaadin 8 application has no Flow views";
    private static final String FIX_ESCAPE_HATCH = "stay in the Unified API: the Vaadin 8 Testing Tool has no "
            + "Escape Hatch, so a test that needs one is not part of the Parity Check";
    private static final String FIX_SPRING = "use @UnifiedUITest, which reaches the running application through "
            + "its Base URL (vaadin.testing.base-url)";

    /** What a test in the Parity Check must not do, where, and what to do instead. */
    private record ParityUse(String what, String location, String fix) {}

    static boolean isInParityCheck(JavaClass javaClass) {
        return carries(javaClass, PARITY_CHECK_ANNOTATION) || javaClass.getMethods().stream()
                .anyMatch(method -> annotated(method, PARITY_CHECK_ANNOTATION));
    }

    private static void checkParity(JavaClass testClass, ConditionEvents events) {
        Set<String> reported = new HashSet<>();
        // a nested or anonymous class is told about @UnifiedSpringBootTest where its enclosing class is
        Optional<JavaClass> enclosing = testClass.getEnclosingClass();
        boolean springReportedOutside = enclosing.isPresent() && isInParityCheck(enclosing.get())
                && carries(enclosing.get(), UNIFIED_SPRING_BOOT_TEST);
        if (carries(testClass, UNIFIED_SPRING_BOOT_TEST) && !springReportedOutside) {
            report(events, reported, testClass, "Parity Check: " + testClass.getName() + " "
                    + testClass.getSourceCodeLocation() + " is in the Parity Check (@ParityCheck) and is a "
                    + "@UnifiedSpringBootTest, which starts the Flow application itself; " + FIX_SPRING);
        }
        if (carries(testClass, PARITY_CHECK_ANNOTATION)) {
            for (var field : testClass.getFields()) {
                parityType(field.getRawType(), "has", field.getSourceCodeLocation().toString())
                        .ifPresent(use -> report(events, reported, field, "Parity Check: field "
                                + field.getFullName() + " is in the Parity Check (@ParityCheck) and " + use.what()
                                + " " + use.location() + "; " + use.fix()));
            }
            for (JavaCodeUnit codeUnit : testClass.getCodeUnits()) {
                for (ParityUse use : parityUses(codeUnit)) {
                    report(events, reported, codeUnit, "Parity Check: " + describe(codeUnit)
                            + " is in the Parity Check (@ParityCheck) and " + use.what() + " " + use.location()
                            + "; " + use.fix());
                }
            }
            return;
        }
        List<JavaCodeUnit> classWide = new ArrayList<>(testClass.getConstructors());
        testClass.getStaticInitializer().ifPresent(classWide::add);
        for (JavaMethod method : testClass.getMethods()) {
            if (annotated(method, PARITY_CHECK_ANNOTATION)) {
                checkParityReach(method, testClass, "test " + describe(method) + " is in the Parity Check "
                        + "(@ParityCheck)", events, reported);
            } else if (isLifecycleMethod(method)) {
                classWide.add(method);
            }
        }
        for (JavaCodeUnit codeUnit : classWide) {
            checkParityReach(codeUnit, testClass, describe(codeUnit) + " runs for every test, also those in the "
                    + "Parity Check (@ParityCheck),", events, reported);
        }
    }

    /** Reports what {@code start} does, directly or through the test class's own code units. */
    private static void checkParityReach(JavaCodeUnit start, JavaClass testClass, String subject,
            ConditionEvents events, Set<String> reported) {
        for (Reach reach : reachable(start, testClass)) {
            JavaCodeUnit codeUnit = reach.codeUnit();
            String where = codeUnit.equals(start) ? "" : " in " + name(codeUnit);
            for (ParityUse use : parityUses(codeUnit)) {
                report(events, reported, start, "Parity Check: " + subject + " and " + use.what() + where + " "
                        + use.location() + "; " + use.fix());
            }
        }
    }

    private static void report(ConditionEvents events, Set<String> reported, Object where, String message) {
        if (reported.add(message)) {
            events.add(SimpleConditionEvent.violated(where, message));
        }
    }

    /**
     * What {@code codeUnit} (with its lambdas) does that a test in the Parity Check must not: the first finding per
     * source line, so {@code navigate(ProfileView.class)} is one navigation, not also a view class.
     */
    private static List<ParityUse> parityUses(JavaCodeUnit codeUnit) {
        Map<String, ParityUse> uses = new LinkedHashMap<>();
        for (JavaMethodCall call : codeUnit.getMethodCallsFromSelf()) {
            JavaClass owner = call.getTargetOwner();
            String name = call.getTarget().getName();
            String location = call.getSourceCodeLocation().toString();
            List<JavaClass> parameters = call.getTarget().getRawParameterTypes();
            if (name.equals("navigate") && owner.isAssignableTo(UNIFIED_PAGE) && !parameters.isEmpty()
                    && parameters.get(0).isEquivalentTo(Class.class)) {
                uses.putIfAbsent(location, new ParityUse("navigates by view class with " + owner.getSimpleName()
                        + ".navigate(Class" + (parameters.size() > 1 ? ", .." : "") + ")", location, FIX_NAVIGATE));
            } else if (name.equals("isAt") && UNIFIED_API.matches(owner.getPackageName())) {
                uses.putIfAbsent(location, new ParityUse("checks the view with isAt(..)", location, FIX_IS_AT));
            } else if ((name.equals("unwrap") || name.equals("tryUnwrap")) && owner.isAssignableTo(HAS_ESCAPE_HATCH)) {
                uses.putIfAbsent(location, new ParityUse("calls the Escape Hatch " + owner.getSimpleName() + "."
                        + name + "(..)", location, FIX_ESCAPE_HATCH));
            }
        }
        for (JavaAccess<?> access : codeUnit.getAccessesFromSelf()) {
            String location = access.getSourceCodeLocation().toString();
            parityType(access.getTargetOwner(), "uses", location).ifPresent(use -> uses.putIfAbsent(location, use));
            if (access instanceof JavaFieldAccess fieldAccess) {
                parityType(fieldAccess.getTarget().getRawType(), "uses", location)
                        .ifPresent(use -> uses.putIfAbsent(location, use));
            }
        }
        for (var classObject : codeUnit.getReferencedClassObjects()) {
            String location = classObject.getSourceCodeLocation().toString();
            parityType(classObject.getRawType(), "uses", location).ifPresent(use -> uses.putIfAbsent(location, use));
        }
        for (var check : codeUnit.getInstanceofChecks()) {
            String location = check.getSourceCodeLocation().toString();
            parityType(check.getRawType(), "uses", location).ifPresent(use -> uses.putIfAbsent(location, use));
        }
        String location = codeUnit.getSourceCodeLocation().toString();
        for (JavaClass type : codeUnit.getAllInvolvedRawTypes()) {
            parityType(type, "has", location).ifPresent(use -> uses.putIfAbsent(location, use));
        }
        return new ArrayList<>(uses.values());
    }

    /** A Flow view, an Escape Hatch or a Testing Tool's own type: none of them is in a Parity Check test. */
    private static Optional<ParityUse> parityType(JavaClass type, String verb, String location) {
        JavaClass base = type.isArray() ? type.getBaseComponentType() : type;
        if (ROUTE_ANNOTATIONS.stream().anyMatch(route -> annotated(base, route))) {
            return Optional.of(new ParityUse(verb + " the view class " + base.getName(), location, FIX_VIEW));
        }
        if (base.getSimpleName().endsWith("EscapeHatch")) {
            return Optional.of(new ParityUse(verb + " the Escape Hatch " + base.getSimpleName(), location,
                    FIX_ESCAPE_HATCH));
        }
        return toolType(base, verb, null, location).map(use -> new ParityUse(use.what(), location, FIX_ESCAPE_HATCH));
    }

    // ---------------------------------------------------------------- messages

    /** {@code demo.ProfileViewTest.savesName(UnifiedPage) (ProfileViewTest.java:29)} */
    private static String describe(JavaCodeUnit codeUnit) {
        return name(codeUnit) + " " + codeUnit.getSourceCodeLocation();
    }

    /** {@code demo.ProfileViewTest.savesName(UnifiedPage)} */
    private static String name(JavaCodeUnit codeUnit) {
        StringBuilder parameters = new StringBuilder();
        for (JavaClass type : codeUnit.getRawParameterTypes()) {
            parameters.append(parameters.isEmpty() ? "" : ", ").append(type.getSimpleName());
        }
        String name = codeUnit.isConstructor() ? "<init>" : codeUnit.getName();
        return codeUnit.getOwner().getName() + "." + name + "(" + parameters + ")";
    }
}
