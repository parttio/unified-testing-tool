# The Parity Check: one suite on the Vaadin 8 application and its migration

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

A **Parity Check** runs the same Unified UI Tests, unchanged, on a Vaadin 8 application and on the Vaadin Flow application it is migrated to. A test that passes on both shows that the user can still do that, with the same results. The Vaadin 8 side runs on the **Vaadin 8 Testing Tool** (`vaadin.testing.tool=vaadin8`, module `unified-test-vaadin8`, TestBench 5.4); the migrated side on Playwright or Selenium, as any Unified UI Test.

This page is enough to set one up. The decisions behind it: [ADR 0031](../adr/0031-the-vaadin-8-testing-tool-supports-a-declared-subset-mapped-many-to-one.md) (what the Vaadin 8 Testing Tool supports), [0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md) (paths), [0033](../adr/0033-the-vaadin-8-testing-tool-is-a-new-testing-tool-value-run-from-its-own-profile.md) (the tool value and the profile), [0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md) (nameless controls), [0035](../adr/0035-a-parity-check-is-reported-against-the-vaadin-8-run.md) (the report). Spec: [3. Navigation](../spec/03-navigation.md#in-a-parity-check), [6. Wrappers](../spec/06-wrappers.md#on-the-vaadin-8-testing-tool), [9. Capabilities](../spec/09-capabilities.md#parity-check), [10. Packaging](../spec/10-packaging.md#the-vaadin-8-testing-tool). `unified-test-parity` in this repository is the worked example: its tests run on `unified-test-vaadin8-app`, a Vaadin 8 application, and on the demo, its migrated twin.

## What it checks, and what it doesn't

| A Parity Check shows | It doesn't show |
|---|---|
| **feature parity**: the same scenarios end the same way on both applications: the same texts, values, rows, notifications, paths | that the two look alike: no screenshots are compared, nor layouts, themes, styles or sizes |
| a regression of the migration, test by test, in the [report](#reading-the-parity-check-report) | that the Vaadin 8 application is well tested: the Vaadin 8 Testing Tool supports only [what both sides have](#what-the-vaadin-8-testing-tool-finds), and exists only to gate the migration |
| | what the tests don't cover: a scenario with no test, or a test without `@ParityCheck`, is not checked |

A test left out of the Parity Check is a test without `@ParityCheck`. Nothing is skipped quietly: what the Vaadin 8 Testing Tool lacks fails, saying so.

## The Parity Migration

A **Parity Migration** is the first phase of the migration: the migrated application stays as close to the Vaadin 8 one as it can, so that its Parity Check passes. Improving it (new texts, new layouts, other components) comes after.

1. **Write the suite against the migrated application**, in its project, with `@ParityCheck` on the tests that both applications must pass. For a migration in place, the project is the Vaadin 8 application's, and the suite comes first ([Before the migration](#before-the-migration-the-suite-in-the-vaadin-8-pom)). The suite names the migrated application's paths, component types and names, so it lives on after Vaadin 8 is gone.
2. **Migrate within the [Migration Constraints](#migration-constraints)**, and run the suite on both sides until it passes on both ([Running both sides](#running-both-sides)).
3. **Then improve.** The Vaadin 8 side stops running; `@ParityCheck` and the `withClassName("v-label")` filters can go, and the tests may use route classes again.

The old application is never changed to fit the suite. What differs on its side (`#!` paths, nameless buttons) is set in the Vaadin 8 Testing Tool's configuration, not in the tests.

## Migration Constraints

The suite finds components the way the migrated application presents them, and the Vaadin 8 application must present them the same way. So, during the Parity Migration, the migrated application keeps:

- **The same visible texts**: captions, labels, button texts, headers, items, notifications, dialog titles, and the login screen's.
- **The same ids**: `setId` in Vaadin 8 stays `setId`, or becomes `setTestId`. Find them with `withId`; on Vaadin 8, `withTestId` matches the id too.
- **The same paths, up to the conversion**: a Vaadin 8 view's name becomes the route's path. The Vaadin 8 Testing Tool turns `profile` into `#!profile` for an application with fragment navigation ([Paths](#paths-and-fragment-navigation)). A path renamed beyond that can't be converted.
- **A Label keeps its class**: a Vaadin 8 `Label` becomes a `Span` or a `Div` with the class `v-label` (`addClassName("v-label")`), and the test finds it with `withClassName("v-label")`. On Vaadin 8 nearly every widget is a `div`, so a `UnifiedSpan` or `UnifiedDiv` lookup without that filter fails there.
- **A type changes only along the table**: a component may become a Flow component whose Wrapper finds the same Vaadin 8 widget, below. A `TextField` may become an `IntegerField`; a `Label` can't become a `Button`. What the table doesn't say (captions, HTML content, view parameters, error handling) is in [Migrating what the table doesn't cover](#migrating-what-the-table-doesnt-cover).
- **A nameless control gets an `aria-label`**: a control that had no accessible name on Vaadin 8, such as an icon-only button, gets `setAriaLabel(..)` with the text its tooltip showed. This is the one improvement the Parity Migration asks for. The Vaadin 8 side takes a stand-in name instead ([The Name Map](#the-name-map)).

Nothing checks the constraints up front: a test that breaks one fails on the migrated application, and the [report](#reading-the-parity-check-report) says which constraint the failure points at.

## What the Vaadin 8 Testing Tool finds

The suite names the migrated application's types. The Vaadin 8 Testing Tool finds the widget a migration turns into them, many to one:

| Wrapper in the suite | Vaadin 8 component it finds |
|---|---|
| `UnifiedTextField`, `UnifiedEmailField`, `UnifiedNumberField`, `UnifiedIntegerField`, `UnifiedBigDecimalField` | `TextField` |
| `UnifiedTextArea`, `UnifiedPasswordField` | `TextArea`, `PasswordField` |
| `UnifiedDatePicker`, `UnifiedDateTimePicker` | `DateField`, `DateTimeField` |
| `UnifiedCheckbox` | `CheckBox` |
| `UnifiedRadioButtonGroup` | `RadioButtonGroup` |
| `UnifiedComboBox` | `ComboBox` |
| `UnifiedButton` | `Button` |
| `UnifiedMenuBar` | `MenuBar` |
| `UnifiedLink` | `Link` |
| `UnifiedDialog` | `Window` |
| `UnifiedTabSheet` | `TabSheet` |
| `UnifiedAccordionPanel` | a tab of an `Accordion` |
| `UnifiedUpload` | `Upload` |
| `UnifiedLogin` | `LoginForm` |
| `UnifiedNotification` | `Notification` |
| `UnifiedGrid` | `Grid`: rows, cells, headers, lazy rows, selection, row clicks, sorting, row details |
| `UnifiedContainer` | a layout or any component, found `withId` |
| `UnifiedSpan`, `UnifiedDiv` | `Label`, found `withClassName("v-label")` |

What has no Vaadin 8 counterpart fails at once with "… is not supported on Vaadin 8", saying why. It is never skipped, and never finds nothing:

- every other Wrapper, a Template, theme-variant filters (`withTheme`) and the Escape Hatch;
- `navigate(View.class)` and `isAt(..)`: the Vaadin 8 application has no Flow views;
- `openWindow()`, `openAsUser(..)` and `openNewSession()`: one window per test, and no Spring Security sign-in;
- a column found by its id (`columnWithId`): a Vaadin 8 Grid doesn't put it in the page;
- removing a column's sort (`sort(null)`): a click on a sorted header only turns its order;
- closing an accordion panel: one is always open. Open another one;
- deselecting one item of a single-select field, clearing a radio button group;
- a menu bar's overflow items, a login form's "Forgot password";
- typing a `LocalDate` into a date-time field: its format is the server's. Type the text, or `setValue`.

A test that needs one of these is not part of the Parity Check: leave `@ParityCheck` off it.

## Migrating what the table doesn't cover

The table says which Flow component a Vaadin 8 component may become. What comes with the component is migrated so that the suite reads the same text and reaches the same screen on both sides. PetClinic's migration ([below](#a-real-application-petclinic)) did it this way:

| Vaadin 8 | Flow, during the Parity Migration | Why |
|---|---|---|
| a `Label` with a caption in a `FormLayout` | the `Span` (class `v-label`) in a form item: `formLayout.addFormItem(span, "Name")` | Vaadin 8 renders the caption outside the label, so the label's text is the value alone. The form item's label keeps it out of the span's text too |
| a `Label` in `ContentMode.HTML` (`"<b>George Franklin</b>"`) | a `Span` with child elements: a `<b>` element holding the text | the text matches: the markup's text, without the tags. `new Span("<b>…</b>")` would show the tags as text |
| `@Title` on the UI | `HasDynamicTitle` on every view, the error views included, through one base class | Flow has no application-wide title, and `hasTitle(..)` reads the title on every screen |
| the UI's error handler (`setErrorHandler`) | a view implementing `HasErrorParameter<Exception>` | it covers only errors while navigating (`beforeEnter`, a route's constructor). On Vaadin 8 the UI's handler also caught a listener's exception; on Flow that one no longer shows the error view. If a scenario needs it, show the error from a session error handler (`VaadinSession.setErrorHandler(..)`) |
| `Notification.Type.TRAY_NOTIFICATION` | `Notification.show(text, 3000, Notification.Position.BOTTOM_END)` | Vaadin 8's tray notification: bottom right, closes by itself after 3 seconds |
| `Grid.setHeightByRows(n)` | `setAllRowsVisible(true)` when the grid shows all its items; a fixed height of n rows otherwise | the same rows are in view on both sides |
| `setComponentError(new UserError("has not been found"))` | `setErrorMessage("has not been found")` and `setInvalid(true)`, on a field with `setManualValidation(true)` | without manual validation, the field's own validation clears the error at its next check |
| `DateField.setDateFormat("yyyy-MM-dd")` | a `DatePicker` with `DatePickerI18n.setDateFormat("yyyy-MM-dd")` | the suite types and reads a date as text, in the field's format, on both sides |

A Vaadin 8 `value("Name", "<b>" + owner.getFullName() + "</b>", "owner-name")`, an HTML label with a caption, becomes:

```java
Span name = new Span();
name.addClassName("v-label");
name.setId("owner-name");
name.getElement().appendChild(new Element("b").setText(owner.getFullName()));   // com.vaadin.flow.dom.Element
info.addFormItem(name, "Name");                                                 // the caption: the form item's label
```

The same test reads it on both sides: `assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withId("owner-name")).hasText("George Franklin")`.

### Navigator view parameters

A Vaadin 8 view's name becomes its route's path ([Migration Constraints](#migration-constraints)); its parameters come after it. `owner/6` is the view `owner` with the parameters `6`, and `pet-edit/6/new` the view `pet-edit` with `6/new`. Keep both in the path, and pick the route by what a bad parameter must show:

- **A wildcard route** keeps Vaadin 8's behaviour. The view reads the parameters as one string, as `enter(ViewChangeEvent)` read `event.getParameters()`, and parses them with the same code. A bad parameter (`owner/abc`) throws in `beforeEnter`, and the error view shows, as Vaadin 8's error handler did:

  ```java
  @Route(value = "owner/:params*", layout = MainLayout.class)
  public class OwnerDetailsView extends VerticalLayout implements BeforeEnterObserver {

      @Override
      public void beforeEnter(BeforeEnterEvent event) {
          String parameters = event.getRouteParameters().get("params").orElse("");   // "6" for owner/6
          Owner owner = ViewParams.intAt(parameters, 0).flatMap(owners::findById)      // the Vaadin 8 view's own parsing
                  .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + parameters));
          // ...
      }
  }
  ```

- **A typed template** (`owner/:ownerId(\\d+)`, or `HasUrlParameter<Integer>`) is the usual Flow route, but `owner/abc` matches no route and shows the not-found view instead of the error view. Use it where no scenario checks a bad parameter, or after the Parity Migration.

The suite navigates with the full path either way: `navigate("owner/6")`, `hasPath("owner/6")`. With `#!` navigation, the Vaadin 8 Testing Tool opens `#!owner/6`.

## Setting up

### The `parity-vaadin8` profile

TestBench 5.4, which drives Vaadin 8, can't share a classpath with TestBench 25, which `unified-test-selenium` brings. So the Vaadin 8 side runs from a Maven profile of its own, `parity-vaadin8`, the one place the Unified API uses a profile ([10. Packaging](../spec/10-packaging.md#the-vaadin-8-testing-tool)). It goes in the migrated application's `pom.xml`, next to the suite:

- `unified-test-playwright` doesn't clash, so it is a plain dependency, and Playwright is the migrated side's default Testing Tool, as in the [CI example](#in-ci).
- `unified-test-selenium` moves into a profile that is active by default, `parity-flow`. `-Pparity-vaadin8` turns it off, as Maven turns off an `activeByDefault` profile whenever another profile of the pom is active.
- `parity-vaadin8` adds `unified-test-vaadin8`, sets `vaadin.testing.tool=vaadin8`, and points the [Base URL](configuration.md#base-url) at the Vaadin 8 application.
- The Vaadin 25 BOM manages TestBench 25 and a newer Selenium, so the profile pins TestBench 5.4's versions, and adds the Vaadin add-on repository TestBench 5.4 comes from.
- **A plain `mvn test` leaves the suite out.** The suite needs both applications running, so Surefire excludes the `parity-check` tag by default. A profile activated by `-Dparity` selects the tag, and `parity-vaadin8` selects it too. Activating `parity` turns `parity-flow` off as well, so the migrated side names both: `mvn test -Pparity-flow -Dparity`.

```xml
<properties>
    <!-- the migrated application's run; parity-vaadin8 changes them -->
    <vaadin.testing.tool>playwright</vaadin.testing.tool>
    <vaadin.testing.base-url>http://localhost:8080</vaadin.testing.base-url>
    <!-- a plain "mvn test" leaves the Parity Check out; -Dparity and -Pparity-vaadin8 select it -->
    <parity.groups></parity.groups>
    <parity.excludedGroups>parity-check</parity.excludedGroups>
</properties>

<dependencies>
    <!-- ... the application's own, unified-test-api ... -->
    <dependency>
        <groupId>org.vaadin.addons</groupId>
        <artifactId>unified-test-playwright</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <artifactId>maven-surefire-plugin</artifactId>
            <configuration>
                <groups>${parity.groups}</groups>
                <excludedGroups>${parity.excludedGroups}</excludedGroups>
                <systemPropertyVariables>
                    <vaadin.testing.tool>${vaadin.testing.tool}</vaadin.testing.tool>
                    <vaadin.testing.base-url>${vaadin.testing.base-url}</vaadin.testing.base-url>
                </systemPropertyVariables>
            </configuration>
        </plugin>
    </plugins>
</build>

<profiles>
    <!-- the migrated application on Selenium (TestBench 25), off with -Pparity-vaadin8 or -Dparity:
         mvn test -Pparity-flow -Dparity -Dvaadin.testing.tool=selenium -->
    <profile>
        <id>parity-flow</id>
        <activation>
            <activeByDefault>true</activeByDefault>
        </activation>
        <dependencies>
            <dependency>
                <groupId>org.vaadin.addons</groupId>
                <artifactId>unified-test-selenium</artifactId>
                <scope>test</scope>
            </dependency>
        </dependencies>
    </profile>

    <!-- selects the suite for the migrated application's run: mvn test -Pparity-flow -Dparity -->
    <profile>
        <id>parity</id>
        <activation>
            <property>
                <name>parity</name>
            </property>
        </activation>
        <properties>
            <parity.groups>parity-check</parity.groups>
            <parity.excludedGroups></parity.excludedGroups>
        </properties>
    </profile>

    <!-- the Vaadin 8 application: the Vaadin 8 Testing Tool (TestBench 5.4). mvn test -Pparity-vaadin8 -->
    <profile>
        <id>parity-vaadin8</id>
        <properties>
            <vaadin.testing.tool>vaadin8</vaadin.testing.tool>
            <vaadin.testing.base-url>http://localhost:8088</vaadin.testing.base-url>
            <parity.groups>parity-check</parity.groups>
            <parity.excludedGroups></parity.excludedGroups>
        </properties>
        <repositories>
            <repository>
                <id>vaadin-addons</id>
                <url>https://maven.vaadin.com/vaadin-addons</url>
                <snapshots>
                    <enabled>false</enabled>
                </snapshots>
            </repository>
        </repositories>
        <dependencyManagement>
            <dependencies>
                <dependency>
                    <groupId>com.vaadin</groupId>
                    <artifactId>vaadin-testbench</artifactId>
                    <version>5.4.1</version>
                </dependency>
                <dependency>
                    <groupId>com.vaadin</groupId>
                    <artifactId>vaadin-testbench-core</artifactId>
                    <version>5.4.1</version>
                </dependency>
                <dependency>
                    <groupId>com.vaadin</groupId>
                    <artifactId>vaadin-testbench-api</artifactId>
                    <version>8.29.0</version>
                </dependency>
                <dependency>
                    <groupId>org.seleniumhq.selenium</groupId>
                    <artifactId>selenium-bom</artifactId>
                    <version>4.13.0</version>
                    <type>pom</type>
                    <scope>import</scope>
                </dependency>
            </dependencies>
        </dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.vaadin.addons</groupId>
                <artifactId>unified-test-vaadin8</artifactId>
                <scope>test</scope>
            </dependency>
        </dependencies>
    </profile>
</profiles>
```

The versions of the `unified-test-*` modules come from `unified-test-bom` ([Getting started](getting-started.md)). Surefire passes `vaadin.testing.tool` and `vaadin.testing.base-url` on to the tests, and `-D` overrides either. With `unified-test-selenium` on the classpath too, the Vaadin 8 Testing Tool fails at start, naming the clash. [`unified-test-parity/pom.xml`](../../unified-test-parity/pom.xml) has no tag selection: it is a module of nothing but the suite.

**When the pom imports a BOM that manages Selenium**, such as the Vaadin 25 BOM, before the profile's `selenium-bom`, the profile's import loses: of two imports managing the same artifact, the one declared first wins, and the profile's comes last. The build then puts Selenium 4.5x under TestBench 5.4. So list each `selenium-*` artifact in the profile's `dependencyManagement` too, which wins over every import:

```xml
<!-- in parity-vaadin8's dependencyManagement, after the selenium-bom import -->
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-api</artifactId>
    <version>4.13.0</version>
</dependency>
<!-- ... the same for selenium-chrome-driver, -chromium-driver, -edge-driver, -firefox-driver, -http,
     -ie-driver, -java, -json, -manager, -os, -remote-driver, -safari-driver and -support -->
```

`mvn dependency:tree -Pparity-vaadin8` shows which Selenium the profile gets. With Spring Boot's parent, also set the property `selenium.version` to `4.13.0` in the profile: Boot manages Selenium by it.

### Before the migration: the suite in the Vaadin 8 pom

When the migration happens in place, in the Vaadin 8 application's own project, the suite comes first, on the application as it is: commit it before the migration, and the Parity Check of the old application gates every commit after it. The Vaadin 8 pom then needs what the Unified API needs, next to the profiles above. PetClinic's, on Spring Boot 2.7 with the Vaadin 8 BOM, needed:

- **Java 21 and JUnit 6 for the tests only**: `maven.compiler.testRelease=21`, and versions Boot 2.7 doesn't manage, such as `junit-jupiter.version` 6.0.3 and `maven-surefire-plugin.version` 3.5.4. The application keeps its own Java release.
- **The Flow classes the Wrappers name**, on the test classpath: `vaadin-core` 25, without `flow-push`. Atmosphere 3, which `flow-push` brings, made the application's own `@SpringBootTest` start Atmosphere and fail on `jakarta.servlet`.
- **TestBench 25 in `parity-flow`**: the Vaadin 8 BOM manages TestBench 5, so pin `vaadin-testbench-core` 25 there, and Selenium to the version TestBench 25 needs (`selenium.version` with Boot's parent).
- **`selenium.version` 4.13.0 in `parity-vaadin8`**: Boot manages Selenium by that property, over the profile's `selenium-bom` import.

```xml
<properties>
    <!-- the Unified API is built for Java 21, JUnit 6 and Vaadin 25: the suite needs them on the test classpath -->
    <maven.compiler.testRelease>21</maven.compiler.testRelease>
    <junit-jupiter.version>6.0.3</junit-jupiter.version>
    <maven-surefire-plugin.version>3.5.4</maven-surefire-plugin.version>
</properties>

<dependencies>
    <dependency>
        <groupId>com.vaadin</groupId>
        <artifactId>vaadin-core</artifactId>
        <version>25.3.5</version>
        <scope>test</scope>
        <exclusions>
            <!-- Flow's push (Atmosphere 3) would make the Vaadin 8 application's tests start Atmosphere -->
            <exclusion>
                <groupId>com.vaadin</groupId>
                <artifactId>flow-push</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
</dependencies>

<profiles>
    <profile>
        <id>parity-flow</id>
        <!-- activation and unified-test-selenium as above -->
        <properties>
            <selenium.version>4.52.0</selenium.version>
        </properties>
        <dependencyManagement>
            <dependencies>
                <!-- the Vaadin 8 BOM manages TestBench 5 -->
                <dependency>
                    <groupId>com.vaadin</groupId>
                    <artifactId>vaadin-testbench-core</artifactId>
                    <version>25.3.2</version>
                </dependency>
            </dependencies>
        </dependencyManagement>
    </profile>
    <profile>
        <id>parity-vaadin8</id>
        <!-- as above, plus: -->
        <properties>
            <selenium.version>4.13.0</selenium.version>
        </properties>
    </profile>
</profiles>
```

The migration then drops what the Vaadin 25 BOM and Boot 4 manage: `vaadin-core` becomes the application's own Vaadin, and the `parity-flow` pins go. It adds the `selenium-*` entries to `parity-vaadin8`, as the Vaadin 25 BOM now comes first.

TestBench 5.4 needs a TestBench licence (Vaadin Commercial License), and reads the key from the file `~/.vaadin/offlineKey`. On CI, keep the key in a secret, `VAADIN_OFFLINE_KEY`, and write it to that file before the tests ([In CI](#in-ci)).

### `@ParityCheck`

Mark the classes, or single test methods, that both applications must pass:

```java
--8<-- "unified-test-parity/src/test/java/parity/NavigationParityTest.java"
```

- **`@UnifiedUITest`**, never `@UnifiedSpringBootTest`: the test reaches an application that runs outside it, through its Base URL. How each application is started is up to the project, and the two need not match.
- **Paths, not route classes**: `navigate("profile")`, then `hasPath`, `hasPathMatching` and `hasTitle`. No `navigate(View.class)`, no `isAt(..)`, no view class at all.
- **The migrated application's names and types**: its paths, its component types, its texts and its `aria-label`s, as in any Unified UI Test. Labels with `withClassName("v-label")`.
- **No Escape Hatch.** A test that needs one is not part of the Parity Check.

On the Vaadin 8 Testing Tool, every test without `@ParityCheck` is skipped with `Not part of the Parity Check`. The other Testing Tools run marked and unmarked tests alike. `@ParityCheck` is `@Inherited`, and tags the tests `parity-check`, so a build can also select them by tag (`-Dgroups=parity-check`). [`UnifiedStyleRules.PARITY_CHECK`](#the-parity_check-style-rule) checks these rules in the build.

### Paths and fragment navigation

The suite's paths are the migrated application's. The Vaadin 8 Testing Tool converts each one to the old application's URL:

| The Vaadin 8 application navigates with | Set | `navigate("profile")` opens | `hasPath("profile")` reads |
|---|---|---|---|
| `@PushStateNavigation` | nothing (default) | `<base URL>/profile` | the path |
| `#!` fragments, Vaadin 8's default | `vaadin.testing.vaadin8.fragment-navigation=true` | `<base URL>/#!profile` | the view name after `#!` |

The setting belongs to the run, not to the tests: put it in the `parity-vaadin8` profile's properties, or pass it with `-D`. A path the migration renamed beyond this conversion has no setting yet ([ADR 0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md)): keep the path during the Parity Migration.

### The Name Map

Vaadin 8 renders no name for an icon-only button. On Vaadin 8, a control with no name takes a stand-in name, in this order:

1. the `alt` of its image icon (`setIconAlternateText`);
2. its tooltip (`setDescription`), read without hovering, in one script for all the nameless controls;
3. the Name Map.

The **Name Map** is a text file on the test classpath, `src/test/resources/vaadin8-name-map.txt`, or the resource or file named by `vaadin.testing.vaadin8.name-map`. One entry per line:

```text
--8<-- "unified-test-parity/src/test/resources/vaadin8-name-map.txt"
```

- `css:` names the control the selector matches, or the one control of the asked type inside what it matches.
- `in:` names the control at that position among the controls of the asked type inside the container with that id, in page order.
- The name is everything before the first `=`. Lines starting with `#` are comments. The first entry for a name wins.

The stand-ins apply only on the Vaadin 8 Testing Tool. The suite still finds the control as the migrated application names it, through its `aria-label`: `withAccessibleName("Settings")`. A name with no stand-in fails, naming the Name Map and the entry to add:

```text
No button named “Help” on Vaadin 8: 3 buttons render no name, no image alt and no tooltip, and the Name Map
(vaadin8-name-map.txt) has no entry “Help”. Add one to it: "Help = css: <CSS selector>", or "Help = in: <container id> <position>".
```

The Findable View and Near Misses say where a stand-in name came from: `name from its tooltip`, `name from its image's alt`, `name from the Name Map`. An unlabelled field with a placeholder needs no stand-in: find it `withPlaceholder(..)` on both sides.

### Signing in

The Vaadin 8 application has no Spring Security test support for the Unified API to use, and on the Vaadin 8 Testing Tool every test starts on a blank page, with no cookies, in a new Vaadin session. So a test signs in through the application's own login form, the same way on both sides. Make it a [User Task](structuring-a-scenario.md#user-tasks), and keep the login screen's texts as a Migration Constraint like any other screen's:

```java
@UnifiedUITest
@ParityCheck
class OrdersParityTest {

    @Test
    @DisplayName("A clerk sees today's orders")
    void seesTodaysOrders(UnifiedPage page) {
        // given
        signIn(page, "clerk", "clerk");
        // when
        page.navigate("orders");
        // then
        assertThat(page.find(UnifiedGrid.class).withId("orders")).hasRowCount(3);
    }

    private static void signIn(UnifiedPage page, String user, String password) {
        page.step("Sign in as " + user, () -> {
            page.navigate("login");
            page.find(UnifiedLogin.class).withId("login").login(user, password);
        });
    }
}
```

`UnifiedLogin` finds a Vaadin 8 `LoginForm` and the migrated `LoginForm`; [`UploadAndLoginParityTest`](../../unified-test-parity/src/test/java/parity/UploadAndLoginParityTest.java) signs in that way. A login screen built from a text field, a password field and a button is signed into with those Wrappers, by their labels and text. Not `@WithMockUser`, `openAsUser(..)` or `openNewSession()`: the Vaadin 8 Testing Tool doesn't support them. Move the task to a `…Tasks` class once a second test class needs it ([Where User Tasks live](structuring-a-scenario.md#where-user-tasks-live)).

## Running both sides

Both applications run outside the tests; each run points its Base URL at one of them. Give each run an evidence directory of its own (`vaadin.testing.evidence-dir`), so that the second doesn't overwrite the first and the [report](#reading-the-parity-check-report) can compare them.

**Turn Vaadin's development tools off in the migrated application** when it runs in development mode (`mvn spring-boot:run`, say): set `vaadin.devmode.devTools.enabled=false` in its `application.properties`. Their "App is running in development mode" notice covers controls the suite clicks, and a click fails with *found behind* the overlay. A `@UnifiedSpringBootTest` turns them off by itself ([Running it in a browser](index.md#running-it-in-a-browser)); a Parity Check reaches an application started outside the tests, so the application has to.

### Locally

In your project, with the Vaadin 8 application on 8088 and the migrated one on 8080:

```bash
mvn test -Pparity-vaadin8 -Dvaadin.testing.evidence-dir=target/evidence-vaadin8      # the Vaadin 8 application
mvn test -Pparity-flow -Dparity -Dvaadin.testing.evidence-dir=target/evidence-flow   # the migrated one, on Playwright
java -cp "<the unified-test-api jar>" com.vaadin.testing.unified.report.CompareRuns target/evidence-vaadin8 target/evidence-flow
```

In this repository, with `unified-test-vaadin8-app` as the Vaadin 8 application and `unified-test-demo` as its migrated twin:

```bash
mvn install -DskipTests
mvn -f unified-test-vaadin8-app/pom.xml jetty:run &       # http://localhost:8088, and http://localhost:8088/fragment with #! paths
(cd unified-test-demo \
  && mvn -q dependency:build-classpath -Dmdep.includeScope=runtime -Dmdep.outputFile=cp.txt \
  && java -cp "target/classes:$(cat cp.txt)" demo.Application --server.port=8080) &

mvn -f unified-test-parity/pom.xml test -Pparity-vaadin8 -Dvaadin.testing.evidence-dir=target/evidence-vaadin8
mvn -f unified-test-parity/pom.xml test -Pparity-vaadin8 -Dtest=NavigationParityTest \
  -Dvaadin.testing.base-url=http://localhost:8088/fragment -Dvaadin.testing.vaadin8.fragment-navigation=true
mvn -f unified-test-parity/pom.xml test -Dvaadin.testing.evidence-dir=target/evidence-playwright
java -cp unified-test-api/target/classes com.vaadin.testing.unified.report.CompareRuns \
  unified-test-parity/target/evidence-vaadin8 unified-test-parity/target/evidence-playwright
```

`CompareRuns` prints the [Parity Check report](#reading-the-parity-check-report), and writes it as a Unified Report into `target/runs-compared` (or `--out <dir>`): open its `report.html`, which opens on the scenarios that differ, as To-dos by view *(unreleased, [#1057](https://github.com/parttio/unified-testing-tool/issues/1057))*: `Passes on Vaadin 8, fails on Playwright at step 3`, each opening on both runs' steps side by side, parting where they differ, with the hint. Its verdict is the line under the headline, and *Browse all tests* lists every scenario of both runs, each with its To-do. Its **Compare** page is a table of the tests against both apps, the Vaadin 8 app first, each cell how the test ended there (`✓ passed`, `✘ failed at step 3`), the tests that differ highlighted, each with *See both →* *(unreleased, [#1094](https://github.com/parttio/unified-testing-tool/issues/1094), [more](reports-and-failures.md#the-compare-page))*. Instead of it, the second run can compare itself with the first: `-Dvaadin.testing.user-steps.compare-dir=target/evidence-vaadin8` puts the same section in its own `summary.md` and `report.html`.

### In CI

One job starts both applications, runs the suite on each, and reports. This is the `parity-vaadin8` job of this repository's [`tests.yml`](../../.github/workflows/tests.yml), shortened to one project; start your applications however your project starts them. Its `parity-petclinic` job does the same for two projects, with `mvn spring-boot:run` on each side ([A real application: PetClinic](#a-real-application-petclinic)):

```yaml
  parity:
    name: Parity Check
    runs-on: ubuntu-latest
    env:
      VAADIN_OFFLINE_KEY: ${{ secrets.VAADIN_OFFLINE_KEY }}   # TestBench's licence key
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      # TestBench 5.4 reads the key from a file, not from the environment
      - name: Write the licence key where TestBench 5.4 reads it
        run: |
          mkdir -p ~/.vaadin
          printf '%s' "$VAADIN_OFFLINE_KEY" > ~/.vaadin/offlineKey
      - name: Start the Vaadin 8 application on 8088
        run: |
          nohup ./start-vaadin8-app.sh > v8-app.log 2>&1 &
          for i in $(seq 1 90); do curl -sf -o /dev/null http://localhost:8088/ && exit 0; sleep 2; done
          cat v8-app.log; exit 1
      - name: Start the migrated application on 8080
        run: |
          nohup ./start-migrated-app.sh > app.log 2>&1 &
          for i in $(seq 1 120); do curl -sf -o /dev/null http://localhost:8080/ && exit 0; sleep 3; done
          cat app.log; exit 1
      - name: Parity Check on Vaadin 8
        run: mvn -B -ntp test -Pparity-vaadin8 -Dvaadin.testing.evidence-dir=target/evidence-vaadin8
      - name: Parity Check on the migrated application
        if: ${{ !cancelled() }}
        run: mvn -B -ntp test -Pparity-flow -Dparity -Dvaadin.testing.tool=playwright -Dvaadin.testing.evidence-dir=target/evidence-playwright
      # also when a run failed: that is when the report says most
      - name: Report the Parity Check
        if: ${{ !cancelled() }}
        run: |
          mvn -B -ntp -q dependency:copy -Dartifact=org.vaadin.addons:unified-test-api:<version> -DoutputDirectory=tools
          java -cp "tools/*" com.vaadin.testing.unified.report.CompareRuns --out target/parity-report target/evidence-vaadin8 target/evidence-playwright || [ $? -eq 2 ]
      - name: Upload the Unified evidence
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: unified-evidence-parity
          path: |
            target/evidence-*/
            target/parity-report/
          if-no-files-found: ignore
```

- `<version>` is the Unified API's version. `CompareRuns` writes the report to the job's summary page, and as a Unified Report into `target/parity-report`: download the artifact, unzip it and open `target/parity-report/report.html`; exit code 2 means fewer than two runs left evidence, which the steps before it already show as failed.
- On Playwright the browser is downloaded on the first test; on a bare runner, install its system libraries first, as [Running in CI](ci-setup.md) shows. The Vaadin 8 Testing Tool uses the runner's installed Chrome.
- `-Pparity-flow -Dparity` selects the suite, which the [profiles](#the-parity-vaadin8-profile) leave out of a plain `mvn test`; `-Dvaadin.testing.tool=playwright` repeats their default, so that the step says which tool it runs. To check the migrated application on Selenium too, add a third run with `-Dvaadin.testing.tool=selenium` and its own evidence directory, and give it to `CompareRuns`.

### The `PARITY_CHECK` style rule

`UnifiedStyleRules.PARITY_CHECK`, in `unified-test-archunit`, fails the build when a test marked `@ParityCheck` navigates by view class, calls `isAt(..)`, is a `@UnifiedSpringBootTest`, uses one of the application's views or enters an Escape Hatch. It isn't part of `ALL`; check it next to it, in the plain test that checks the style:

```java
JavaClasses tests = new ClassFileImporter().importPackages("com.example");
UnifiedStyleRules.ALL.check(tests);
UnifiedStyleRules.PARITY_CHECK.check(tests);
```

It runs in an ordinary build, without the Vaadin 8 application, so a test that would only fail on Vaadin 8 fails before the Parity Check runs. Each failure and its fix: [Checking the style](style-rules.md#the-parity-check).

## Reading the Parity Check report

When one of the runs compared is a `vaadin8` run, the comparison is a Parity Check, with the Vaadin 8 run as the reference. Only the tests marked `@ParityCheck` count. The section opens with a verdict line:

```text
Parity: 41 of 44 tests pass on both apps; 2 fail on the migrated app only; 1 fails on Vaadin 8 only
```

Then the failures, by side. Read them in this order:

| Fails | What it means | What to do |
|---|---|---|
| **on the migrated app only** | a regression of the migration, what the Parity Check exists to find | fix the migrated application. The hint names the Migration Constraint the failure points at: visible texts (with the failure's *Did you mean*), ids, paths, `v-label`, the type table |
| **on both** | the test or the scenario is wrong | fix the test, as for any failure ([Reading reports and failures](reports-and-failures.md)) |
| **on Vaadin 8 only** | the Vaadin 8 application, the test, or a lookup the Vaadin 8 Testing Tool doesn't support (labelled `not supported on Vaadin 8`) | read the Vaadin 8 run's report. For `not supported on Vaadin 8`, change the test to what both sides have, or leave `@ParityCheck` off it |

Then come the scenarios that pass on both but take different User Steps. A hint is not a verdict, and a failure that matches no constraint gets none. On Vaadin 8, the report keeps each test's User Steps, the failure screenshot and the Step Target highlight. The full section, with an example: [Reading reports and failures: Parity Check](reports-and-failures.md#parity-check).

## A real application: PetClinic

[Spring PetClinic on Vaadin 8](https://github.com/jcgueriaud1/spring-petclinic-framework) went through a Parity Migration to Vaadin 25 (Flow), Spring Boot 4 and Java 21, with this guide as its only instructions ([#964](https://github.com/parttio/unified-testing-tool/issues/964)). Its `main` branch is the Vaadin 8 application, served on 8088 with `#!` navigation; its `vaadin25` branch holds the suite, 29 scenarios in seven `@ParityCheck` classes, and the migrated application, served on 8080. All 29 pass on both applications.

This repository's CI runs it on every code change: the `parity-petclinic` job of [`tests.yml`](../../.github/workflows/tests.yml) checks out both branches at commits pinned in the job, builds the Unified API from the pull request (`mvn install -DskipTests`, so the suite finds `0.1.0-SNAPSHOT`), starts each application with `mvn spring-boot:run`, runs the suite on Vaadin 8, then on the migrated application on Playwright and on Selenium, and ends with `CompareRuns`. The job fails unless every scenario passes on both apps, on both Testing Tools. A pull request here moves the pinned commits forward, so a push to PetClinic can't turn this repository's runs red.

### What PetClinic needed

- **No Name Map.** No control the suite finds is without a text, a label or a tooltip on Vaadin 8.
- **`vaadin.testing.vaadin8.fragment-navigation=true`** in the `parity-vaadin8` profile, next to the Base URL `http://localhost:8088`: the Vaadin 8 application navigates with `#!` fragments.
- **The suite first, in the Vaadin 8 pom**, then the migration in the same project: [Before the migration](#before-the-migration-the-suite-in-the-vaadin-8-pom) shows its pom.
- **The profiles as in [the template](#the-parity-vaadin8-profile)**: the suite out of a plain `mvn test`, Playwright as the migrated side's default, and Selenium 4.13 pinned twice for TestBench 5.4, by `selenium.version` and by the `selenium-*` entries.
- **Dev tools off in the migrated application** ([Running both sides](#running-both-sides)): its notice covered the menu.
- **The mappings the type table doesn't give**, from the HTML labels to the view parameters: [Migrating what the table doesn't cover](#migrating-what-the-table-doesnt-cover).

### Running against applications that share data

Each application keeps one in-memory database for the whole run, and the suite can't restart them or reset their data. Both applications stay as they are for the suite: neither gets a reset endpoint, which would change the old application. So:

- **No test order.** A scenario doesn't depend on another having run first, or not run.
- **No reset.** A scenario that creates data uses names unique to its run. PetClinic's tests add their owners with a last name of `Parity` and five random letters, which no seeded owner starts with and no other test searches for.
- **Seed data by content, not by count.** "George Franklin is listed", and at least the ten seeded owners, not exactly ten: other tests, and earlier runs on the same application, add owners.
