# Migrating from Browserless

The `unified-test-rewrite` module turns Browserless Test tests, and older TestBench UI Unit tests, into Unified UI Tests with [OpenRewrite](https://docs.openrewrite.org/). It rewrites your test sources and `pom.xml` in place, so review the result with `git diff`. Code it can't convert keeps running on Browserless through the Escape Hatch, with a Migration Marker (`// TODO unified: ...`) on each statement that needs a person, or an agent, to look at it. Decided in [ADR 0005](adr/0005-browserless-migration-recipes.md), which follows the TestBench migration ([ADR 0004](adr/0004-test-migration-openrewrite-recipes-then-agent-skill.md)).

!!! note "Alpha"
    The Migration Recipes are published to Maven Central with each alpha. A recipe migrates to the Unified API of its own version, and that API can still change between alphas, so use the recipe and the Unified API from the same release.

## Before and after

The demo's `ProfileBrowserlessTest`, and what the recipe makes of it. CI checks that the recipe still produces exactly this, and runs the result on Browserless, Playwright and Selenium. The second test stays on Browserless until its Migration Markers are resolved: `isUsable()` has no Unified form the recipe can be sure of.

=== "Before (Browserless)"

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/ProfileBrowserlessTest.java:test"
    ```

=== "After (Unified API)"

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/ProfileBrowserlessMigratedTest.java:test"
    ```

## Run it

!!! warning "Vaadin 25.3 first"
    The migrated tests need Java 21, Vaadin 25.3 and, for `@UnifiedSpringBootTest`, Spring Boot 4.1 (4.2 on Vaadin 25.4). On an older Vaadin the recipe migrates the build all the same and leaves a Migration Marker at the top of `pom.xml`; the tests fail when they run. Move the application to Vaadin 25.3 before you run the recipe.

Commit or stash your work first: the recipe changes files in place.

=== "Maven"

    ```bash
    mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run \
      -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:0.1.0-alpha13 \
      -Drewrite.activeRecipes=org.vaadin.addons.unified.rewrite.MigrateBrowserlessToUnified
    ```

    The plugin version is the one whose OpenRewrite the recipes are built and tested against.

    To set options, declare your own recipe in a `rewrite.yml` at the project root and activate it instead:

    ```yaml
    type: specs.openrewrite.org/v1beta/recipe
    name: com.example.MigrateBrowserless
    recipeList:
      - org.vaadin.addons.unified.rewrite.MigrateBrowserlessToUnified:
          addPlaywright: true
          includePageObjects: true
          addAgentSkill: true
    ```

    ```bash
    mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run \
      -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:0.1.0-alpha13 \
      -Drewrite.activeRecipes=com.example.MigrateBrowserless
    ```

=== "Gradle"

    ```kotlin
    plugins {
        id("org.openrewrite.rewrite") version "7.39.0"
    }
    rewrite {
        activeRecipe("org.vaadin.addons.unified.rewrite.MigrateBrowserlessToUnified")
    }
    dependencies {
        rewrite("org.vaadin.addons:unified-test-rewrite:0.1.0-alpha13")
    }
    ```

    ```bash
    gradle rewriteRun
    ```

    As with Maven, the plugin version is the one whose OpenRewrite the recipes are built and tested against.

    The build changes are Maven only: on Gradle, add the dependencies by hand (see **The build** below).

| Option | Default | Effect |
|---|---|---|
| `addPlaywright` | `false` | Also adds the Playwright adapter, `unified-test-playwright` |
| `addSelenium` | `false` | Also adds the Selenium adapter, `unified-test-selenium` |
| `includePageObjects` | `false` | Also converts page objects (see below) |
| `addAgentSkill` | `false` | Also writes the agent skill that resolves Migration Markers (see below) |

Releases up to alpha3 ignore the options a `rewrite.yml` sets, without a warning, and run the recipe with the defaults ([#353](https://github.com/parttio/unified-testing-tool/issues/353)); alpha4 fixed it. With those releases, add the adapter dependencies by hand, and copy the skill from `META-INF/unified/skills/resolve-migration-markers/SKILL.md` in the `unified-test-rewrite` jar to `.claude/skills/resolve-migration-markers/SKILL.md`.

Without a browser adapter the migrated suite keeps running on Browserless only, as before; adding one is the step that makes it run in a browser (see **Running in a browser**).

### Which classes it skips

The recipe leaves a test class that passes itself to a page object, or uses the context API beyond opening a window, as it is (see **What it leaves for you**). To see every such class and why in one pass, before migrating, run the search recipe `FindTestClassesToMigrate` as a dry run; it changes no file:

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:dryRun \
  -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:<version> \
  -Drewrite.activeRecipes=org.vaadin.addons.unified.rewrite.FindTestClassesToMigrate \
  -Drewrite.exportDatatables=true
```

`target/rewrite/rewrite.patch` (one per module) marks every Browserless, Dramafinder and TestBench test class: `/*~~(migrates)~~>*/`, or `/*~~(skipped: passes itself (this) to a page object or helper; ...)~~>*/`, and with `exportDatatables` the file `FindTestClassesToMigrate$TestClasses.csv`, in `target/rewrite/datatables/<date-time>/` under the directory you ran Maven in, lists them one row per class with their reasons. Fix what blocks the skipped ones, run it again until none is left, then run the migration.

On Gradle, make it the `activeRecipe` and run `gradle rewriteDryRun`: the patch is `build/reports/rewrite/rewrite.patch`.

## What it converts

| Browserless | Unified API |
|---|---|
| `extends SpringBrowserlessTest` with `@SpringBootTest` | `@UnifiedSpringBootTest`; `@MockitoBean` and `@WithMockUser` stay |
| `extends BrowserlessTest` | `@UnifiedUITest`; `@ViewPackages` stays |
| test methods, `@BeforeEach` and helper methods that use Browserless | a `UnifiedPage page` parameter; a `@BeforeEach` becomes a call at the start of each test; a project base class converts too |
| `navigate(ProfileView.class)`, `UI.getCurrent().navigate(..)` | `page.navigate(ProfileView.class)`: it opens the address in a new UI, as a browser does, so a dialog or other state the previous UI held is gone; a test that relies on it follows a link instead ([Opening a view](guide/navigation-and-users.md#opening-a-view)) |
| `$(TextField.class).withCaption("Name").single()` | `page.find(UnifiedTextField.class).withLabel("Name")`: the Wrapper, which checks on every use that exactly one component matches |
| `withClassName("a", "b")`, or one name with a space | `withClassNames("a", "b")`: the Unified `withClassName` takes one class name, as Flow's `addClassName` does |
| `test(component).setValue("x")`, `.click()`, `.check()` | `component.setValue("x")`, `.click()`, `.check()` |
| `test(view.panel.search.newOrder).click()`, a getter on such a chain: a `LitTemplate`'s `@Id` field | `page.findTemplate(OrdersPanel.class).findTemplate(SearchBar.class).find(UnifiedButton.class).withId("new").click()`: the id from the field's `@Id`, each Template bound with `@Id` entered from the one holding it ([Templates](guide/finding-components.md#templates)); `OrdersView view = navigate(..)` becomes `page.navigate(..)` when the view only starts such chains |
| component getters: `getValue()`, `getText()`, `isEnabled()`, Checkbox `getValue()`, Dialog `isOpened()` | Wrapper getters: `getValue()`, `getText()`, `isEnabled()`, `isChecked()`, `isOpen()` |
| a local `TextField name = $(..)...` | `UnifiedTextField name = page.find(..)...` |
| `first()`, `last()`, `atIndex(n)` | the same lookup, with a `was first()` Migration Marker: the lookup fails when several components match |
| Button `withCaption(..)` | `withText(..)`, with a Migration Marker suggesting `withAccessibleName(..)` for a button without text |
| `Assertions.assertEquals(x, c.getValue())`, `test(c).getText()`, `assertTrue(c.isEnabled())`, ... | retrying `assertThat(c).hasValue(x)`, `hasText(x)`, `isEnabled()`, ... |
| `assertTrue(getCurrentView() instanceof V)`, `assertInstanceOf(V.class, getCurrentView())` | `assertThat(page).isAt(V.class)` |
| `roundTrip()`, `runPendingSignalsTasks()`, `MockVaadin.clientRoundtrip()` | removed: Auto-Wait |
| `fireShortcut(Key.KEY_S, KeyModifier.CONTROL)` | `page.pressKey("Control+s")`, with a Migration Marker (see below) |
| Grid `size()`, `getCellText(row, col)`, `clickRow(row)`, `select(row)` | `getRowCount()`, `row(row).getCellText(col)`, `row(row).click()`, `row(row).select()` |
| a local `GridTester<..> grid = test(..)` or `GridLocator<..> grid = window.findGrid(..)` | `UnifiedGrid grid = page.find(UnifiedGrid.class)` |
| in a class that `implements Locators`: `findButton().withText("Save")`, `withAriaLabel(..)`, `findGrid(..).getCellText(row, col)` | `page.find(UnifiedButton.class).withText("Save")`, `withAccessibleName(..)`, `page.find(UnifiedGrid.class).row(row).getCellText(col)`; `implements Locators` goes once no mixin call is left |
| the row scan `IntStream.range(0, grid.size()).filter(i -> grid.getCellText(i, col).equals(text)).findFirst().orElseThrow()` | `grid.row().withCellText(text).getIndex()`, with a Migration Marker: `withCellText(text)` matches any column |
| ComboBox / RadioButtonGroup `selectItem`, MultiSelectComboBox `selectItem(..)`, TabSheet `select("tab")`, Details `openDetails()` | `selectItem`, `selectItems(..)`, `selectTab("tab")`, `open()` |
| MessageInput `send(s)`, MessageList `size()` | `send(s)`, `getMessageCount()` |

A lookup converts only when its Wrapper has every call the test makes on what it finds. The Wrappers the recipe knows today: TextField, TextArea, EmailField and PasswordField, NumberField, IntegerField, DatePicker, ComboBox, MultiSelectComboBox, RadioButtonGroup, Checkbox, Button, Notification, Dialog, TabSheet, Details, Grid, MessageInput and MessageList; other components stay behind the Escape Hatch. The full mapping between the Testing Tools is in [Appendix: mapping](spec/appendix-mapping.md).

A converted `setValue(..)` on a text input, number field or date picker sets the value as a browser does, through the field's `setModelValue(.., fromClient)`. Browserless Test's `setValue` skipped that method. A field of the application that overrides it, for example to tell an empty value from null, now behaves as it does in a browser ([#689](https://github.com/parttio/unified-testing-tool/issues/689)).

### Context API and extension tests

Tests written against Browserless Test's context API (a `BrowserlessUIContext` window from `BrowserlessApplicationContext`, often built in a `@TestConfiguration`) or with `@RegisterExtension BrowserlessExtension` convert the same way. Their wiring goes: the context and extension fields, the `@TestConfiguration` that builds the application, and the `@BeforeEach`/`@AfterEach` methods that only open and close the window. Calls on the window or extension convert like the base-class calls above, and its locators become lookups: `window.findTextField().withLabel("Name").setValue("x")` becomes `page.find(UnifiedTextField.class).withLabel("Name").setValue("x")`. Views the wiring named (`create(View.class)`, `withViewPackages(..)`) become `@ViewPackages` on a plain test. A test that uses the application or user context beyond opening its window (a second user, a second window) is left as it is, with a Migration Marker.

The demo's `EditPersonBrowserlessTest` and what the recipe makes of it. Nothing is left behind the Escape Hatch, so CI runs the result on Browserless, Playwright and Selenium.

=== "Before (context API)"

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/EditPersonBrowserlessTest.java:test"
    ```

=== "After (Unified API)"

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/EditPersonBrowserlessMigratedTest.java:test"
    ```

### Page objects

With `includePageObjects`, a page object that holds the Browserless test (`BrowserlessTest`, `SpringBrowserlessTest`, or your base class) takes the `UnifiedPage` instead. Its lookups and tester calls convert as in a test, its methods return Wrappers, and its tests pass `page` where they passed `this`. It converts only when every use of the test in it converts, and every caller uses what it returns through Wrapper calls; it then needs no Escape Hatch. Otherwise, and without the option, the test classes that pass `this` to it are left as they are, with a Migration Marker.

=== "Before (Browserless)"

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/ProfileBrowserlessPage.java:page"
    ```

=== "After (Unified API)"

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/ProfileBrowserlessMigratedPage.java:page"
    ```

### TestBench UI Unit tests

Tests written with TestBench UI Unit 9.x for Vaadin 24 (`UIUnitTest`, `SpringUIUnitTest`, and the JUnit 4 `UIUnit4Test`) first move to their Browserless Test equivalents, then convert as above: `com.vaadin.testbench.unit` becomes `com.vaadin.browserless`, the HTML testers move out of `com.vaadin.flow.component.html.testbench`, and JUnit 4 tests become JUnit 6. Run the migration after moving the application to Vaadin 25.3.

### The build

With Maven, the recipe imports `unified-test-bom`, adds `unified-test-browserless` as a test dependency, and `unified-test-spring` when the project has a direct Spring Boot dependency. It removes direct `browserless-test*` and `vaadin-testbench-unit*` dependencies (the Browserless adapter brings Browserless Test) and keeps `browserless-test-spring`, which Spring tests need on Browserless, without a version of its own when the project's Vaadin BOM manages it. It removes `junit:junit` and `junit-vintage-engine` only when no JUnit 4 test is left. It also gives each `maven-failsafe-plugin` its own evidence directory, `target/failsafe-reports/unified-evidence`, so Failsafe's run doesn't write over Surefire's ([Surefire and Failsafe in one build](guide/ci-setup.md#surefire-and-failsafe-in-one-build)).

## What it leaves for you

Code with no Unified equivalent keeps working on Browserless through `BrowserlessEscapeHatch`, Browserless Test's test base API on the Unified Page's window:

```java
@Test
@RequiresTestingTool(TestingTool.BROWSERLESS)
void readsTheView(UnifiedPage page) {
    BrowserlessEscapeHatch browserless = BrowserlessEscapeHatch.of(page);
    // TODO unified: Component Reference: test(name).setValue("Alice"): replace it with a locator that finds the same component
    browserless.test(name).setValue("Alice");
}
```

In a context-API test, a call on the window that doesn't convert keeps the window, under its old name, from `page.unwrap(BrowserlessUIContext.class)`. `@RequiresTestingTool(BROWSERLESS)` skips such a test on the other Testing Tools. A fully converted test has no Capability and runs everywhere.

| Migration Marker | What to do |
|---|---|
| `Browserless Escape Hatch: <call>` | Rewrite the call with the Unified API if it can express it, then drop the Escape Hatch and `@RequiresTestingTool` |
| `..., X has a Core Set Wrapper: use UnifiedX` | Find the component with that Wrapper and translate the call |
| `..., X extends Y: use UnifiedY with a filter (...)` | Find the component with the superclass's Wrapper, plus a filter (`withClassName(..)`, ...) that picks it |
| `..., no Wrapper for X: write one (ADR 0003)` | Write a [Wrapper](guide/custom-wrappers.md) for the component |
| `Component Reference: <call>: replace it with a locator ...` | The test holds a component's Java object (a view field, `view.getChildren()...`): find the component with a locator instead |
| `filter runs Java on the component: <call>: replace withCondition(..) with a locator` | `withCondition(..)` and `withPropertyValue(..)` run Java on each component: pick a label, text or test id that finds the same one |
| `was first(); the lookup fails when several components match` | Run the test. If it fails with "found 2", add the filter that picks the intended one; the failure lists both |
| `was withCaption(..); use withAccessibleName(..) for a button without text` | Check the button has visible text |
| `was a scan of column <col>; withCellText(text) matches any column ...` | If another column can hold the text, name the column: `withCellText("Header", text)` |
| `was fireShortcut(..); pressKey also reaches the focused component and an open dialog` | `fireShortcut` fired the shortcut on the UI only; `pressKey` also reaches the focused component and an open dialog (Escape closes it). Check the test still means the same |
| `Browserless Locators mixin: <call>` | The `Locators` mixin's call has no Wrapper form (`getRow(..)`, `component()`, a locator passed to a helper) and runs on Browserless only: find the component with `page.find(..)` and use its Wrapper, then drop `@RequiresTestingTool`. The class keeps `implements Locators`, with a marker, until no call is left |
| `server-side state: <call>: only Browserless runs the server in the test's JVM ...` | `UI.getCurrent()` and `VaadinSession.getCurrent()` are null on the other Testing Tools, and `MockVaadin` has no session there: check what the user sees instead (a Wrapper, `assertThat(page)`), or keep the test on Browserless |
| `Browserless-only pattern: @Transactional ...` | The test's transaction reaches the views only on Browserless ([test data](spec/02-test-setup.md)): keep it, or commit test data and clean up |
| `Browserless-only pattern: a Spring context without @SpringBootTest ...` | A narrow `@ContextConfiguration` has no web server: keep it, or switch to `@UnifiedSpringBootTest` with `@MockitoBean` |
| `not migrated: this test uses the Browserless application or user context ...` | The class is left as it is: use `page.openWindow()` or `page.openAsUser(..)` for the second window or user, then run the migration again |
| `not migrated: this class passes itself (this) to a page object or helper ...` | The class is left as Browserless Test: run with `includePageObjects`, or make the page object take a `UnifiedPage` by hand, then run the migration again |
| `the Unified API needs Vaadin 25.3 or newer`, at the top of `pom.xml` | Move the application to Vaadin 25.3, then delete the marker |
| `one Spring context per class: N test classes (...) declare their own @ServiceConnection field ...`, on the field | Move the container, `@UnifiedSpringBootTest` and the profile to one shared base class (see [One Spring context](#one-spring-context)), then delete the marker |

Once done, a marker is gone, or it reads `// Escape Hatch kept: <reason>`.

## One Spring context

`@UnifiedSpringBootTest` always starts the application on a random port, also on Browserless ([test setup](spec/02-test-setup.md)), so each Spring context the suite starts also starts an embedded server: about a second each. Spring caches a context and shares it between the test classes whose configuration is the same. Every difference starts another one: a class's own `@MockitoBean`s, `@Import`s, `properties`, profile or `@ServiceConnection` container field. Browserless suites often declare those per class, and the migration keeps them. One such suite started 9 contexts after the migration, and ran 54 % slower than before; with one shared base class it ran 7.5 % faster than before ([#331](https://github.com/parttio/unified-testing-tool/issues/331)).

Keep the suite on one context: put `@UnifiedSpringBootTest`, the profile and the container in one base class, and have the test classes extend it.

```java
@UnifiedSpringBootTest
@ActiveProfiles("test")
abstract class UiTestBase {
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");
}

class DashboardViewTest extends UiTestBase {
    @Test
    void showsTheOrders(UnifiedPage page) { ... }
}
```

Give a class setup of its own only when its tests need it, and move mocks several classes share to the base. When several migrated classes declare their own `@ServiceConnection` field, the recipe leaves a Migration Marker on each. To count the contexts a run starts, count `Tomcat started on port` in its log.

## Running in a browser

A migrated test that needs nothing Browserless-only can run in a browser too. Add a browser adapter (`addPlaywright` or `addSelenium`, or the dependency by hand) and run with `-Dvaadin.testing.tool=playwright` or `selenium`:

- **Spring Boot** (`@UnifiedSpringBootTest`): the browser Testing Tools start the application from the same Spring context on a random port. Nothing else to set up.
- **Plain servlet or other** (`@UnifiedUITest`): the Unified API never starts a server. Start the application from the build (for example Failsafe with `jetty:start`) and point the tests at it with `vaadin.testing.base-url` ([test setup](spec/02-test-setup.md)).

Expect a few tests to fail on the first browser run that passed on Browserless:

- A check on the backend right after an action (`assertEquals(1, repository.count())`) holds in a browser too, because Auto-Wait waits for the round-trip, unless the view does the work in the background (`ui.access(..)` from another thread, push). Turn such a check into a retrying assertion or `page.waitUntil(..)`.
- A locator that found one component on Browserless can find two in a browser, for example a closed dialog still in the page. Add the filter that picks the intended one.

## The agent skill

The same `resolve-migration-markers` skill works through the Browserless Migration Markers: it resolves each one into Unified API code, or keeps the Escape Hatch and replaces the marker with `// Escape Hatch kept: <reason>`, and runs the tests it changed on Browserless and Playwright. Add `addAgentSkill: true` to the recipe's options, then, in Claude Code, in the migrated project:

```text
/resolve-migration-markers
```

Only you can start it. The skill is user-invoked (`disable-model-invocation: true`), so it adds nothing to an agent's context in a session that doesn't migrate, but an agent can't start it either: one driving the migration end to end stops at this step. Type the command yourself, or tell the agent to read `.claude/skills/resolve-migration-markers/SKILL.md` and follow its steps.

Every migration, with or without `addAgentSkill`, also runs `org.vaadin.addons.unified.rewrite.AddUnifiedTestingSkill`: it writes `.claude/skills/write-unified-ui-tests/SKILL.md`, the skill agents follow to write and change Unified UI Tests (and which `resolve-migration-markers` defers to for the shape of the code it writes), and points to it from a marked section of `AGENTS.md` (of `CLAUDE.md`, when the project has that and no `AGENTS.md`; with neither file, it also creates a `CLAUDE.md` that imports `AGENTS.md`). It replaces an older copy of the skill, keeps one you edited by hand (it then warns), writes into the build's directory when the repository root has no build file (and adds a line pointing there to the root's own `AGENTS.md` or `CLAUDE.md`), as does `resolve-migration-markers`, and can run alone on a project that wasn't migrated ([spec 12, The agent skill](spec/12-readable-tests.md#the-agent-skill)). Beside it, `AddTestDiagnosisSkill` writes `.claude/skills/diagnose-unified-ui-tests/SKILL.md`, how an agent answers a [Test Diagnosis](guide/reports-and-failures.md#a-test-diagnosis) request of the Review Server, unless a copy is there.

How it is evaluated, and what it scores: [Migrating from TestBench](migrating-from-testbench.md#the-agent-skill).
