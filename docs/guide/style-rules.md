# Checking the style

`unified-test-archunit` checks the rules of the Unified UI Test style in a plain test, with [ArchUnit](https://www.archunit.org/): three for every suite, and one more for the tests of a [Parity Check](#the-parity-check). Spec: [12. Readable tests, Style rules](../spec/12-readable-tests.md#style-rules).

## Opting in

Add the module at test scope. The BOM manages its version, and it brings ArchUnit's core library (not ArchUnit's JUnit engine):

```xml
<dependency>
    <groupId>org.vaadin.addons</groupId>
    <artifactId>unified-test-archunit</artifactId>
    <scope>test</scope>
</dependency>
```

Then check the rules over your test classes from an ordinary test:

```java
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.vaadin.testing.unified.archunit.UnifiedStyleRules;

class UnifiedStyleTest {

    @Test
    @DisplayName("Every Unified UI Test follows the style rules")
    void followsTheUnifiedStyle() {
        UnifiedStyleRules.ALL.check(new ClassFileImporter().importPackages("com.example"));
    }
}
```

The rules check Unified UI Tests only: classes with `@UnifiedUITest` or `@UnifiedSpringBootTest` (on the class, a superclass or an enclosing class, directly or through your own annotation), and classes with a test method that takes a `UnifiedPage`. Other tests and the application code are skipped, and a package without Unified UI Tests passes. `PARITY_CHECK` checks the classes with `@ParityCheck` instead, on the class or on a test method.

## The rules

`UnifiedStyleRules.ALL` checks the three rules below. Each one is also a constant of its own, to check or [freeze](#suites-with-existing-violations) separately. `PARITY_CHECK`, for the tests marked `@ParityCheck`, is not part of `ALL`: check it [on its own](#the-parity-check).

| Rule | Fails when | Fix |
|---|---|---|
| `SCENARIO_SENTENCE` | a test method (`@Test`, `@ParameterizedTest`, `@RepeatedTest`, `@TestTemplate`) has no `@DisplayName`, or a one-word one, and neither its class nor an enclosing class has `@DisplayNameGeneration` | `@DisplayName("<what the user does>")`: a sentence about the user, not the method name in words |
| `NO_RAW_WAITS` | the class calls `Thread.sleep(..)`, Playwright's `waitForTimeout`, `waitForSelector` or `Locator.waitFor`, TestBench's `waitUntil` or `waitForFirst` (also through `TestBenchEscapeHatch`), Selenium's `WebDriverWait` or `FluentWait`, or Awaitility, except a Testing Tool's own wait in code that declares that Testing Tool (below) | `assertThat(..)`, which retries until the timeout, or `page.waitUntil(..)` ([Assertions and waiting](assertions-and-waiting.md)) |
| `TOOL_CODE_NEEDS_CAPABILITY` | a test reaches a Testing Tool's own code without `@RequiresTestingTool` on the test method, its class or an enclosing class | `@RequiresTestingTool(..)` ([When a test needs one Testing Tool](tool-specific.md)), `tryUnwrap(..)` for a check that runs everywhere, or the Unified API |

Testing Tool code, for `TOOL_CODE_NEEDS_CAPABILITY`, is a call to `unwrap(..)` on the page, a Wrapper or a Unified Element, a call to an `…EscapeHatch.of(..)`, or any use of a class of Playwright, Dramafinder, TestBench, Selenium or Browserless Test. The rule follows the test into the methods of its own class (private helpers, lambdas, anonymous classes), so a helper that unwraps makes every test that calls it need the annotation. A `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll` or constructor runs for every test, so Testing Tool code there needs the annotation on the class. A method that calls `tryUnwrap(..)` is an optional extra check and may use the types it unwraps without the annotation, and so may the helpers it calls: a helper that takes a `Locator` from the `ifPresent(..)` lambda needs no inlining. A test that calls the same helper outside an optional check still needs the annotation, and `unwrap(..)` or an `…EscapeHatch.of(..)` needs it even inside one.

Escape Hatch code gets none of the Unified API's waiting, so `NO_RAW_WAITS` allows a Testing Tool's own wait API in code that declares `@RequiresTestingTool` for that Testing Tool: TestBench and Selenium waits under `SELENIUM`, Playwright's under `PLAYWRIGHT`. The code declares it when the annotation is on the test method, its class or an enclosing class, or when every test that reaches the helper does, followed through the class's own methods as for `TOOL_CODE_NEEDS_CAPABILITY`; a wait in a `@BeforeEach` or constructor needs the annotation on the class. A migrated TestBench test that keeps `waitForFirst()` or `TestBenchEscapeHatch.waitUntil(..)` under `@RequiresTestingTool(TestingTool.SELENIUM)` passes. `Thread.sleep(..)` and Awaitility fail anywhere, a wait fails in code that declares another Testing Tool (the message names the one it belongs to), and a helper reached from a test without the annotation fails too.

A failure names the rule, the test and its line, what it did, and the fix:

```
Scenario sentence: test com.example.ProfileTest.savesName(UnifiedPage) (ProfileTest.java:16) has no @DisplayName;
add @DisplayName("<what the user does>") to it, or @DisplayNameGeneration on the class

No raw waits: com.example.ProfileTest.savesName(UnifiedPage) waits with Thread.sleep(..) (ProfileTest.java:18);
let the Unified API wait: assertThat(..) retries until the timeout, page.waitUntil(..) waits for anything else

Testing Tool code needs its Capability: test com.example.ProfileTest.reloads(UnifiedPage) (ProfileTest.java:24)
calls the Escape Hatch UnifiedPage.unwrap(..) in com.example.ProfileTest.reload(UnifiedPage) (ProfileTest.java:53)
without @RequiresTestingTool; add @RequiresTestingTool(TestingTool.PLAYWRIGHT) on the test method or the class,
use tryUnwrap(..) for a check that runs everywhere, or stay in the Unified API
```

## The Parity Check

A test marked `@ParityCheck` runs unchanged on a Vaadin 8 application, through the Vaadin 8 Testing Tool, and on its migrated Flow application ([ADR 0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md), [ADR 0033](../adr/0033-the-vaadin-8-testing-tool-is-a-new-testing-tool-value-run-from-its-own-profile.md)). The Vaadin 8 application has no Flow views and the Vaadin 8 Testing Tool has no Escape Hatch, so such a test navigates by the migrated application's paths and stays in the Unified API. `UnifiedStyleRules.PARITY_CHECK` checks that. It is not part of `ALL`, because outside a Parity Check, tests should navigate by route class. Check it next to `ALL`:

```java
JavaClasses tests = new ClassFileImporter().importPackages("com.example");
UnifiedStyleRules.ALL.check(tests);
UnifiedStyleRules.PARITY_CHECK.check(tests);
```

| Fails when a test in the Parity Check | Fix |
|---|---|
| navigates by view class: `navigate(View.class)`, or `navigate(View.class, ..)` with a parameter, route parameters or a query | the migrated application's path: `page.navigate("profile")` |
| calls `isAt(..)` | `assertThat(page).hasPath("profile")`, or `hasPathMatching(..)` for a path it only partly knows |
| is a `@UnifiedSpringBootTest` | `@UnifiedUITest`, which reaches the running application through its [Base URL](configuration.md#base-url) |
| uses one of the application's Flow views: a class annotated `@Route` or `@RouteAlias`, such as `ProfileView.class` | the view's path, with `navigate("..")` and `hasPath(..)` |
| enters an Escape Hatch: `unwrap(..)`, `tryUnwrap(..)`, an `…EscapeHatch` class, or any class of Playwright, Dramafinder, TestBench, Selenium or Browserless Test, also with `@RequiresTestingTool` | the Unified API. A test that needs an Escape Hatch is not part of the Parity Check: leave `@ParityCheck` off it |

Other Flow types are allowed: the Unified API names them itself (`QueryParameters`, a Flow component's class in a Wrapper's signature), and they are on the classpath of both sides. Only the application's views, the classes with a route, are banned, since the Vaadin 8 application has none.

With `@ParityCheck` on the class (or a superclass or an enclosing class), every method and constructor of the class is checked, helpers included. With `@ParityCheck` on some test methods only, the rule checks those tests, the class's own methods they reach (private helpers, lambdas, anonymous classes, as for `TOOL_CODE_NEEDS_CAPABILITY`), and the class's constructors and `@BeforeEach`, `@AfterEach`, `@BeforeAll` and `@AfterAll` methods, which run for them too. The class's other tests may still name views. A failure says the test is in the Parity Check, what it did, and what to use instead:

```
Parity Check: com.example.ProfileParityTest.savesName(UnifiedPage) (ProfileParityTest.java:16) is in the Parity
Check (@ParityCheck) and navigates by view class with UnifiedPage.navigate(Class) (ProfileParityTest.java:17);
navigate by the migrated application's path instead, e.g. page.navigate("profile"): the Vaadin 8 application has
no Flow views
```

A test that checks the Vaadin 8 Testing Tool's own "not supported on Vaadin 8" failure, by calling `navigate(View.class)` or `unwrap(..)` on purpose, breaks the rule by design: list its message in `archunit_ignore_patterns.txt`, as [below](#excluding-classes).

## Suites with existing violations

To adopt the rules in a suite that breaks them today, wrap them in ArchUnit's `FreezingArchRule`. The first run records the current violations in a store; later runs fail only on new ones, and the store shrinks as you fix old ones:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:freeze"
```

The store is a directory, `archunit_store` by default; commit it. ArchUnit's [user guide](https://www.archunit.org/userguide/html/000_Index.html#_freezing_arch_rules) has the settings.

## Excluding classes

Leave classes out when you import them. The demo leaves out its golden migration outputs, which `unified-test-rewrite` compares with what the Migration Recipes write:

```java
--8<-- "unified-test-demo/src/test/java/demo/UnifiedStyleTest.java:excludingClasses"
```

For one violation that is the point of a test, list a regular expression matching its message in `archunit_ignore_patterns.txt` at the root of the test class path (`src/test/resources`). The demo's [`ProfileViewTest`](https://github.com/parttio/unified-testing-tool/blob/main/unified-test-demo/src/test/java/demo/ProfileViewTest.java) checks that `unwrap(..)` without the annotation fails, so its file has:

```
Testing Tool code needs its Capability: test demo\.ProfileViewTest\.unwrapNamesTheMissingAnnotation\(UnifiedPage\) .*
```

## What the rules don't check

The rules read bytecode, and only the test class's own code: its methods, and its anonymous and local classes. They don't follow calls into other files, such as a shared `…Tasks` class, a page object or a base class. A sleep in a helper class passes all the rules:

```java
class OrderTasks {

    static void submit(UnifiedPage page) throws InterruptedException {
        page.find(UnifiedButton.class).withText("Submit").click();
        Thread.sleep(2000); // in another class: NO_RAW_WAITS doesn't see it
    }

    static String pageText(UnifiedPage page) {
        return page.unwrap(Page.class).content(); // nor TOOL_CODE_NEEDS_CAPABILITY this
    }
}

class OrderTest {

    @Test
    @DisplayName("Customer submits an order")
    void submitsAnOrder(UnifiedPage page) throws InterruptedException {
        OrderTasks.submit(page);
        assertTrue(OrderTasks.pageText(page).contains("Thank you")); // passes all the rules
    }
}
```

The same holds for checks: a test whose checks are JUnit assertions on page text, or which has no check at all, passes the rules. The run finds those instead. The run summary lists the passing [scenarios without a check](reports-and-failures.md#scenarios-without-a-check), and a check outside the UI, such as a database query, counts once it is a [Backend Step](assertions-and-waiting.md#checking-outside-the-ui) (`page.backendStep(..)`). Following calls across classes is [out of scope](../../.out-of-scope/style-rules-across-classes.md): from bytecode, a rule can't reliably tell a project helper from library code.

The rules also don't see:

- display names set for the whole run (`junit.jupiter.displayname.generator.default`): use `@DisplayNameGeneration` on the classes, or leave `SCENARIO_SENTENCE` out of the check;
- whether the sentence is a good one: only that it has more than one word;
- whether the Testing Tool in `@RequiresTestingTool` is the one the code needs;
- the rest of the style, which stays in this guide: `all()` only in loops ([Finding components](finding-components.md#several-matches)), no plain JUnit assertions on what the user sees, shared User Tasks rather than copies ([Structuring a scenario](structuring-a-scenario.md#where-user-tasks-live)).
