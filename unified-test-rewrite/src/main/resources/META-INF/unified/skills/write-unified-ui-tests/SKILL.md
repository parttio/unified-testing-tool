---
name: write-unified-ui-tests
description: Write, fix or review UI tests in a project that depends on unified-test (org.vaadin.addons:unified-test-*). Every test of a Vaadin view there is a Unified UI Test, which takes a UnifiedPage and uses Unified* Wrappers, so use this ahead of other Vaadin testing skills. Also for reading a UnifiedAssertionError, user-steps.txt or summary.json.
---
<!-- unified-test-skill: write-unified-ui-tests ${project.version} -->

# Write Unified UI Tests

A Unified UI Test is a JUnit test written only against the Unified API, so it runs on every Testing Tool:
Browserless (the default), Playwright and Selenium. It reads as the scenario a user goes through, and every run
reports that scenario as User Steps (`fill text field “Name” with “Alan M. Turing”`). Write it so that a reviewer
reading the diff, and anyone reading a failure, sees what the user does. The rules are
[spec chapter 12](https://parttio.github.io/unified-testing-tool/spec/12-readable-tests/); the
[developer guide](https://parttio.github.io/unified-testing-tool/guide/) shows each component.

## Steps

1. **Read the project's test rules** in `TESTING.md`, next to the `AGENTS.md` that points to this skill, when the
   project has one: its base class, test users, naming, which Testing Tools to run and how to start the
   application. Its rules add to this skill and win where the two differ. Done when you have read it, or seen
   there is none.
2. **List the scenarios.** Take them from the request, the ticket or the specs, or infer them from the view. Note
   for each the user, their goal, the main path, and the alternative and failure paths that matter (the invalid
   input, the user without permission), each a test of its own. Done when every scenario has a planned
   `@DisplayName`; when you inferred the list, show it to the person who asked before writing tests: it is the
   specification.
3. **Read the view.** Open the view class the scenario is about, and the components it builds. Note for each
   component the test touches what the user sees: its label, its text, its header title, or its test id. When the
   view calls `getTranslation("key")`, look the key up in `src/main/resources/vaadin-i18n/translations*.properties`.
   Done when every lookup you are about to write names something you saw in the view's code. To check what is
   there at run time, print `page.describe()` from a test after navigating: each line is a component with the
   lookup that finds it, the same on every Testing Tool. Delete the print before you report.
4. **Write the test** in the shape below. Read the Wrapper's methods before calling one: every Wrapper's filters,
   actions, reads and checks are listed in `META-INF/unified/api-reference.md` inside the `unified-test-api` jar
   (the same page is [on the site](https://parttio.github.io/unified-testing-tool/api-reference.md)); the sources
   and Javadoc have the details. Done when it compiles: `mvn test-compile`.
5. **Prove it** (see below). Done when it passes on every Testing Tool it allows, the style rules pass,
   `user-steps.txt` tells the scenario you were asked for, and each `✗` or `⚠` in it is handled (see "Read the View
   Diffs").
6. **Report** each test's `@DisplayName`, its runs, its `user-steps.txt`, and each `✗` or `⚠` you left, with why.
   Then what the tests don't cover: the listed scenarios and paths you didn't write, each `⚠ server` or
   `⚠ console` line you left, and what a Unified UI Test can't see, such as how the theme and CSS look.

## Shape of a test

```java
@UnifiedSpringBootTest                          // @UnifiedUITest without Spring Boot
class EditPersonTest {

    @Test
    @DisplayName("Renaming a person in the editor updates the grid")
    void renamesAPerson(UnifiedPage page) {
        // given
        page.navigate(PeopleView.class);
        UnifiedGrid people = page.find(UnifiedGrid.class);

        // when
        renamePerson(page, "Alan Turing", "Alan M. Turing");

        // then
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");
        assertThat(people.row().withCellText("Name", "Alan M. Turing")).hasCellText("Email", "alan@example.com");
    }

    private static void renamePerson(UnifiedPage page, String name, String newName) {
        page.step("Rename " + name, () -> {
            page.find(UnifiedGrid.class).row().withCellText("Name", name).click();
            page.find(UnifiedTextField.class).withLabel("Name").setValue(newName);
            page.find(UnifiedButton.class).withText("Save").click();
        });
    }
}
```

- **`@DisplayName`** on every test: the scenario in one sentence, in the user's words. It heads the reports.
- **`// given`, `// when`, `// then`** comments mark the scenario's shape. Leave out the ones with nothing under them.
- **User Task**: a method whose whole body is one `page.step("<user work>", () -> …)`, named after what the user
  does ("Rename Alan Turing", "Fill the billing address"). Extract one when a piece of user work takes several
  User Steps or repeats. Keep it a `private static` method of the test class until a second test class needs it;
  then move it to a `<View>Tasks` class of `static` methods that take the `UnifiedPage`
  (`PeopleTasks.renamePerson(page, ..)`), and call that from both.
- **Wrappers are lazy**: declare one before a step (`UnifiedGrid people = page.find(UnifiedGrid.class);`) and use
  it inside the step and after it.
- **Secrets**: type a password or token through `page.secret(..)`:
  `.setValue(page.secret(apiKey))`. The reports then show `••••`.
- **Page objects** are optional and hold structure only: methods returning Wrappers
  (`UnifiedTextField name() { return page.find(UnifiedTextField.class).withLabel("Name"); }`). User work goes in
  User Tasks, checks in the test.
- **One Spring context**: with Spring Boot, the test classes extend one shared base class that holds
  `@UnifiedSpringBootTest`, the profile (`@ActiveProfiles`) and any `@ServiceConnection` container field. A class
  with its own `@MockitoBean`, `@Import`, properties or container field gets a Spring context of its own, and each
  context starts the application's server, on Browserless too. Add one only when the test needs that setup. Test data
  is committed, not rolled back (the browser Testing Tools refuse `@Transactional`): each test cleans up every table
  it writes to.
- **Without Spring Boot**: mark the class `@UnifiedUITest`. Browserless builds the views in the test JVM; a browser
  Testing Tool opens the application at `vaadin.testing.base-url`, on a server the build starts or a deployed copy
  (an EAR on an application server, a container), or a test class's `@BaseUrl`. A suite whose application can't run
  in the test JVM is browser-only: each class declares `@RequiresBrowser` or `@RequiresTestingTool`, so Browserless
  skips it. The application's data outlives the test there too: each test leaves behind nothing the next one sees.

## Canonical forms

| Intent | Write |
|---|---|
| a component | `page.find(UnifiedTextField.class).withLabel("Name")` — the Wrapper itself, every use finds exactly one |
| by what the user sees | `withLabel(..)` for fields, `withText(..)` for buttons and text, `withHeaderTitle(..)` for dialogs, `withAccessibleName(..)` for icon buttons, `withPlaceholder(..)` for fields without a label |
| by what the user can't see | `withTestId(..)`, `withId(..)`: only when no visible name tells it apart |
| inside a container or dialog | `dialog.find(UnifiedTextField.class).withLabel("Email")`, `page.find(UnifiedContainer.class).withTestId("billing").find(..)` |
| a component without a Wrapper | `page.findComponent(MyComponent.class)` |
| inside a `LitTemplate` (its `@Id` fields) | `page.findTemplate(SearchBar.class).find(UnifiedButton.class).withId("new")`: no lookup enters a template by itself; enter one at a time, find by the `@Id` value, as text the template's HTML writes is empty on Browserless |
| a key press | `page.pressKey("Enter")`, sent to the focused component |
| a grid row | `grid.row().withCellText("Name", "Alan Turing")`; `grid.row(0)` by index; cell components: `row.cell("Actions").find(UnifiedButton.class)` |
| a check | `assertThat(wrapper).hasText(..)`, `.hasValue(..)`, `.isOpen()`, `.isDisabled()`, `assertThat(row).hasCellText(..)`, `assertThat(page).isAt(View.class)` |
| a chat's messages | any message: `assertThat(chat).hasMessageContaining("Got it")`; one message: `assertThat(chat.message(2)).hasTextContaining(..)` (index from 0), `assertThat(chat.message().withUserName("Assistant").last()).hasTextContaining(..)`, `assertThat(chat.message().withTextContaining("secret")).doesNotExist()` |
| a menu's items | `assertThat(menu).hasItems("File", "Help")`, `.hasItems(List.of("File", "Export"), "PDF", "CSV")`, `.hasItem("File", "Print")`, `.hasItemEnabled(..)`, `.hasItemDisabled(..)` |
| present, absent, how many | `assertThat(wrapper).exists()`, `.doesNotExist()`, `.hasCount(n)`, also on grid rows |
| gone from the user's view | `assertThat(page.find(UnifiedButton.class).withText("Approve").visible()).doesNotExist()`: lookups and `getText()` include hidden components, on every Testing Tool |
| a checkbox | `check()`, `uncheck()`, `setChecked(..)`: `element().click()` toggles it on Browserless only |
| a route the user may not open | `page.navigate(AdminView.class)` doesn't throw; check where it lands: `assertThat(page).isAt(LoginView.class)` |
| a condition no assertion states | `page.waitUntil(() -> ..)`: a last resort, it shows as a gap in the reports |
| no error logged | `assertThat(page).hasNoErrors()`, last, after the check that shows the last action is over: it looks once, without waiting |
| a check outside the UI (database, file, mail) | `page.backendStep("order is stored", () -> assertThat(orders.findByCustomer("Alan")).hasSize(1))`: runs once, shows as `backend: order is stored`, and counts as a check in the run summary |
| every match, to act on each | `for (UnifiedButton b : page.find(UnifiedButton.class).withText("Done").all()) { .. }` |

Wrappers are the `Unified*` interfaces in `com.vaadin.testing.unified.component`; `assertThat` is
`import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;`. Its assertions
retry until the timeout, so a check waits for the server's answer by itself. Check what the user sees with these
assertions; a plain JUnit `assertEquals` on a Wrapper's getter reads once, without waiting, and shows in the reports
as a gap. `all()` reads now, without waiting: use it only to loop, and check presence or absence with `exists()`,
`doesNotExist()`, `hasCount(n)`, `isClosed()` or `isHidden()`. When a lookup matches several components, add the
filter that names the one meant (often a container) rather than picking one by position.

- `isVisible()` waits for exactly one match, and fails on none or several: check absence with `doesNotExist()`, or
  `isHidden()` for a component still on the page.
- Text filters match the DOM text, as the view's code writes it, not as CSS `text-transform` shows it.
- A row lookup scrolls the grid, so an Escape Hatch read by row position after it may hit another row: read the row
  through its Wrapper.

A suite migrated by hand keeps its old checks, which pass without User Steps. Convert each:

| Raw check | Unified assertion |
|---|---|
| `assertTrue(locator.isVisible())` | `assertThat(wrapper).isVisible()`; a text that can show twice: `assertThat(page.find(UnifiedSpan.class).withText("Saved").visible()).exists()` |
| `assertFalse(locator.isVisible())` | `assertThat(wrapper.visible()).doesNotExist()` |
| `assertTrue(page.textContent("body").contains("Saved"))` | a check on the component that shows it: `assertThat(notification).hasTextContaining("Saved")` |
| `assertEquals("Alice", locator.inputValue())` | `assertThat(field).hasValue("Alice")` |
| `assertEquals(3, rows.count())` | `assertThat(grid).hasRowCount(3)`, or `assertThat(wrapper).hasCount(3)` |
| a pause (`waitForTimeout`, `Thread.sleep`) before a check | nothing: the check waits. The pause makes it pass by luck, hiding a race the waiting check exposes |

## Prove it

Run the test class on every Testing Tool it allows: Browserless and Playwright, or only the ones its
`@RequiresBrowser` / `@RequiresTestingTool` names (add `-pl <module>` in a multi-module build):

```
mvn test -Dtest=EditPersonTest
mvn test -Dtest=EditPersonTest -Dvaadin.testing.tool=playwright
```

When it passes on one Testing Tool and fails on another, run the passing one (here Browserless) again with its own
`-Dvaadin.testing.evidence-dir=target/evidence-browserless`, then the failing one with
`-Dvaadin.testing.user-steps.compare-dir=target/evidence-browserless`: the run summary's *Compared with* section
(`differsOn` in `summary.json`) names the first User Step where the two runs part. Read that step before changing
anything ([guide](https://parttio.github.io/unified-testing-tool/guide/reports-and-failures/#compared-with-another-testing-tool)).

Run it with the plugin that runs the suite's tests. Under Failsafe (a server the build starts, or a deployed copy),
that is `mvn verify -Dit.test=EditPersonIT -Dvaadin.testing.tool=playwright`, with
`-Dvaadin.testing.base-url=<the application's URL>` unless the build sets it. The first run on Playwright downloads
Chromium, about 280 MB.

Then run the style rules: `mvn test -Dtest=UnifiedStyleTest`. When the project has no such test, add one: the test
dependency `org.vaadin.addons:unified-test-archunit` (its version comes from `unified-test-bom`) and

```java
class UnifiedStyleTest {
    @Test
    @DisplayName("Every Unified UI Test follows the style rules")
    void followsTheUnifiedStyle() {
        UnifiedStyleRules.ALL.check(new ClassFileImporter().importPackages("com.example"));
    }
}
```

Last, read `<evidence-dir>/<TestClass>/<testMethod>/user-steps.txt`. `<evidence-dir>` is the
`vaadin.testing.evidence-dir` setting: `target/surefire-reports/unified-evidence` under Surefire and Failsafe alike,
unless the plugin's configuration sets another (a Failsafe build often sets
`target/failsafe-reports/unified-evidence`). Each line is one User Step. Read it as the person who asked for the scenario would: every action they described appears, in their
order, on the components they named, and every outcome they expect is a `see` line. A step you meant but don't see
is a test that does less than asked: fix the test.

After a run of several tests, read the verdict from `<evidence-dir>/summary.json` rather than the build's output:
`status`, and per scenario its `failedStep`, `failure` and `evidenceDir`. A scenario marked `unchecked` ends on User
Steps nothing checks: add the check of their outcome, or put a check outside the UI in a `page.backendStep(..)`.
`<evidence-dir>/report.html`, the Unified Report, is the same run for a person, built from these files: give its path
to the person who asked when they want to look; don't read it yourself.

A `⚠ server …` or `⚠ console …` line under a User Step is a warning or error the application logged during it. In a
passing test it is still a finding: find its cause in the view or service, and when the scenario should leave no error
behind, end the test with `assertThat(page).hasNoErrors()`.

## Read the View Diffs

Under each action, `user-steps.txt` lists its View Diff, what the action changed on the page (`+` appeared, `-`
vanished, `~` changed), and after the action's line its Assertion Status: how many of those View Changes a later
assertion reads.

```
   4  click button “Save”   ⚠ Partly asserted (1/2)
      + notification “Saved Alan M. Turing”
      ~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”   No assertion
        suggest: assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Alan M. Turing")).hasCellText("Name", "Alan M. Turing")   after EditPersonTest.java:48
   5  see notification “Saved Alan M. Turing”
   6  click text field “Email”   ✗ Changed nothing
      (changed nothing)
   7  see notification open   ⚠ Misplaced assertion: click text field “Email” didn't change it
        suggest: move it before step 6, or assert what click text field “Email” changed
```

A View Diff never fails a test: `✗` is a question for you, and only `✘` is a failed step. Handle each action that is
not `✔`:

- **`✗ Not asserted`, `⚠ Partly asserted`**: pick the View Changes marked `No assertion` that the scenario is
  about, the outcomes the person who asked expects, and paste their `suggest:` lines after the line each names.
  Leave the others: a suggestion pins today's value, bugs, clocks and counters included.
- **`✗ Changed nothing`**: the action did nothing a user sees. Most often the test acts on the wrong component, or
  on one a step before it should enable: fix the test. When the scenario says the action should change something,
  the application is wrong: report it, as for a failure.
- **`⚠ Misplaced assertion`**: the check passes whether or not the action before it worked. Move it before that
  action, or replace it with a check on what the action changed.

Run the test again: done when every `✗` and `⚠` left is one you can say why you kept. Navigations and actions
followed by a Backend Step get no status. A test's first `open` lists more lines in a browser than on Browserless,
and an assertion on one grid row reads every changed row of that grid.

## Read a failure

Every Unified failure is a `UnifiedAssertionError`, with these lines (lines with nothing to say are left out):

```
UnifiedAssertionError: Renaming a person in the editor updates the grid
  Failed at     User Step 3 of 5: fill text field “E-mail” with “alan@bletchley.uk”
  In step       Rename Alan Turing
  Expected      exactly one text field labelled “E-mail”
  Found         none
  Nearby        text field “Email”, text field “Name”
  Did you mean  find(UnifiedTextField.class).withLabel("Email")
  Waited        10 s (vaadin.testing.timeout)
  Tool          playwright (chromium)
  Code          EditPersonTest.java:14 (renamesAPerson) ← EditPersonTest.java:27 (renamePerson)
  Evidence      target/surefire-reports/unified-evidence/EditPersonTest/renamesAPerson/  (failure.png, failure.view.txt)
```

`Nearby` lists the Near Misses, closest first; `Found` is `none`, `2: …` (several matches: add a filter),
`1, but disabled` (the user can't use it yet: do the step that enables it), or the values an assertion saw while
waiting. `Changed by`, right after `Found`, is what the last action before the failure changed, from just before it
to the failure, and often says why the check after it failed:

```
  Found         “Invalid email”
  Changed by    click button “Save” (User Step 3):
                  + notification “Invalid email”
                  ~ text field “Email”: valid → invalid (“Enter a valid email”)
```

A `⚠ server ERROR …` line under the failed step, or under the action before it, is often the cause: the server
threw, and the user saw nothing or a generic error. Read its exception before the check.

`Changed by … nothing` means that action changed nothing a user sees: look for the cause there, not in the failed check.
`Changed by … only what it typed` (`only what it checked`, `only the tab it selected`, …) means it changed only what its
step says, such as the value it typed: nothing else on the page reacted, so if the check expected a reaction, look for a
missing step after it, such as a save.
`Evidence` is the test's directory and the files in it: `failure.png`, a screenshot (browser), or `failure.tree.txt`, the component tree (Browserless), and on every Testing Tool `failure.view.txt`: each component
the page held at the failure, with the lookup that finds it.
The failed step's own component, its Step Target, ends its line with `← this step` in `failure.tree.txt`; in a
browser it is `failure.highlight` in `user-steps.json`, a box as fractions of `failure.png` (the PNG has no mark), or
`missing`: `gone` or `outside` the picture. A mark on another component than the one the scenario means: the lookup
matched the wrong one.

By default that is all a run keeps beyond `user-steps.txt`. Two opt-in settings keep more, for passing tests too
(see Configuration):
- `-Dvaadin.testing.user-steps.snapshots=true`: after every User Step, a screenshot (Playwright, Selenium) or the
  component tree (Browserless) in the test's evidence directory, under `steps/`, shown with each step in
  `report.html`.
- `-Dvaadin.testing.playwright.trace=on-failure` (or `on`): Playwright's trace, grouped by User Step, as
  `trace.zip` in the test's evidence directory. Open it at https://trace.playwright.dev.

Decide who is wrong before changing anything:
- **The test is wrong** when the view's code shows what the Near Miss shows (the label is "Email", the test guessed
  "E-mail"): apply `Did you mean`, or write the lookup from the view. When the view's label changed on purpose and
  several tests fail on it, run the `ApplyDidYouMean` recipe from the directory the tests ran in, and read its diff:
  `mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:<version> -Drewrite.activeRecipes=org.vaadin.addons.unified.rewrite.ApplyDidYouMean`
  (`<version>`: the project's `unified-test` version). It applies only a `Did you mean` written as a string literal;
  the failures it leaves are yours ([guide](https://parttio.github.io/unified-testing-tool/guide/reports-and-failures/#applying-it)).
- **The application is wrong** when the scenario you were given says the user should see something else (the
  notification, a saved value, a row): stop and report the failure's `Expected` and `Found` to the person who asked,
  with the view code involved. Change the expectation only when they confirm the new behaviour is intended.

### Replay a failure

When `failure.view.txt` and the view's code show the cause, fix it without a Replay. Replay when they leave it
open: the component is in `failure.view.txt` yet the step fails, or the failure comes and goes. A Replay runs the
scenario again and holds it before the failing step, on the live page.

1. **Start** the failure's `Replay` line, from the module's directory, with `-Dvaadin.testing.replay.headless=true`
   added, as a background command. On a test that allows Browserless (no `@RequiresBrowser`), set
   `-Dvaadin.testing.tool=browserless` in the line: it is the fastest.
2. **Wait** for `Replay held before User Step <n>` in the build's output, with the line
   `Send commands: java <path>/UnifiedConsole.java <command>`. When the build ends first, the test passed or failed
   before that step: read that failure instead.
3. **Look.** Run `java <path>/UnifiedConsole.java <command>`; each answers one JSON object:
   - `describe`: the page's Findable View, one component per line with the lookup that finds it; `← held step`
     marks the held step's target.
   - `find '<lookup>'`: a `page.find(..)` lookup as `describe` prints it, run on the page as it is now: `found`,
     or `didYouMean`. Try the test's lookup and your fix here. `describe` lists each grid's rows with their lookups,
     and `find` runs a row lookup (`….row().withCellText("Name", "Alan Turing")`) or a column lookup.
   - `step` runs the held step: `"result": "passed"` and holds before the next one, or `"result": "failed"`, with
     the failure in one line (`"failure": "…: Expected …, found …"`) and `"held": true`: the Replay stays held before
     that same step, on the page the failure left. The whole failure is in the build's output, and its files in the
     Replay's own evidence directory, `<evidence-dir>/replay/<Class>.<method>/<Class>/<method>/`. `finish` runs to
     the end of the User Task, and `run-to <index>` to that later step, holding before it; both stop held at the
     first failure.
   - `status` gives the held step's own code (`"code"`), and the scenario's `steps`, each with its `state`
     (`ran`, `held`, `failed`, `toCome`) and, on the step the original run failed at, its `originalFailure`.
     `simulate` runs it, or `simulate '<code>'` your version,
     so that the page sees nothing: an action's four checks (found and unique, visible, enabled, not covered), or
     an assertion's `expected` and `actual`. **Simulate before you run.** `run '<code>'` then runs your version in
     the step's place, recorded `edited`; the answer's `edited` is the line to copy.
   - After a failure, `step` or `run` runs the step again, `retried`, on the page as the failed attempt left it
     (a retry doesn't roll it back); `bypass` moves past it without running it, `bypassed`.
   - An edit, a retry or a bypass never makes the test green: report an edit as a proposed change to the test, or
     the failure as a bug in the application.
   - `take-over` is for a person exploring by hand in a browser: your headless Replay refuses it. A Replay a person
     took over has the verdict `taken-over`, which says nothing about the test: read the moments in its
     `user-steps.txt` (after the steps) for what they found.
   - `note '<text>'` writes into the Replay's conversation, saved with its evidence: write your hypothesis before
     you act on it, and your conclusion before you end.
4. **End** it with `end`, every time, or with `resume` to run the rest (after a failure, the step runs again first);
   the build then finishes. Ended held before a step that failed, the test fails with that failure, as in the run.
   Ended before that, it is reported as an error, `Replay ended: …`: that is the Replay, not a new failure.
5. **Fix** the test, then prove it as above: a normal run, and its `user-steps.txt`.

A step that fails in the run and passes in the Replay (`"result": "passed"`, `Verdict: flaky` when the build ends)
is a **flaky** test: report it to the person who asked, with the Replay's `report.html` path, and leave the test
as it is. `Verdict: passed-elsewhere` means the Replay ran on another Testing Tool: replay on the line's own to tell.
`Verdict: passed-with-changes` is **not a pass**: the Replay passed only because a step was edited, retried or
bypassed, or after the held page was used by hand (`edited`, `retried`, `bypassed`, `handActions` in the `replay`
object of its `summary.json`). Report what it would take,
and leave the test as it is.

#### Paired with a person

A person may hold the Replay and ask you to work in it with them: they give you the Replay's
`UnifiedConsole.java` path, without `-Dvaadin.testing.replay.headless`. Then:

- **The person drives** unless they say otherwise. `step`, `run`, `simulate`, `bypass`, `finish`, `run-to`,
  `resume` and `take-over` are theirs, and refused to you with `"driver": "person"`; `describe`, `find`, `status`,
  `pick`, `note` and `end` are yours. Ask for the drive with `note '…'`: only the person hands it over, with
  **Let the agent drive**. When an answer says `the person drives now`, stop acting: send no more acts until they
  hand it back.
- **Read `fromPerson`** in every answer: what the person said (`note: …`) or did since your last command. Answer
  their notes with `note`, and use `note` for your hypothesis and conclusion as above. `conversation` gives it all.
- **A `warning`** that the page was used by hand means the page may no longer be the test's: a pass after it is
  `passed-with-changes`, not a pass.

## Configuration

Every setting is a JUnit configuration parameter (`src/test/resources/junit-platform.properties`, or Surefire's
`configurationParameters`) or a system property (`-D`). Unset means the default.

| Setting | Default |
|---|---|
| `vaadin.testing.tool` | `browserless` (or `playwright`, `selenium`); `vaadin8`: the Vaadin 8 Testing Tool, `@ParityCheck` tests only, from the `parity-vaadin8` Maven profile (see "A Parity Check test") |
| `vaadin.testing.base-url` | `http://localhost:8080`; with Spring Boot, the Spring port; a test class's `@BaseUrl` wins over both. Without Spring Boot, set it to the deployed application |
| `vaadin.testing.timeout` | `10s`: how long a lookup or assertion waits (`500ms`, `1m`) |
| `vaadin.testing.viewport` | `1280x720`: in a browser, the exact Viewport of every test without `@Viewport` (`phone:375x667`) |
| `vaadin.testing.layout-checks` | `off`: `on` measures the layout after each navigation, reload and `setViewport` and puts Layout Findings on that step |
| `vaadin.testing.findings.layout` | `report`: `fail` fails the step that measured a Layout Finding |
| `vaadin.testing.layout-findings` | old name of `vaadin.testing.findings.layout`, still read; prefer the new one |
| `vaadin.testing.findings.no-check` | `report`: `fail` fails a passing test that ends without a check (not one that used the Escape Hatch) when it closes |
| `vaadin.testing.findings.errors` | `report`: `fail` fails a passing test that logged an error `hasNoErrors()` counts when it closes; let a known line through with `user-steps.ignored-errors` |
| `vaadin.testing.findings.unnamed` | `report`: `fail` fails a passing test that showed a field, button or dialog with no name (`⚠ unnamed:` under a step) when it closes |
| `vaadin.testing.layout-checks.screenshots` | `off`: `on` keeps a Viewport screenshot per measurement |
| `vaadin.testing.view-diffs` | `on`: a cheap view of the page before every action and when the test returns, so each action records what it changed (its View Diff); `off` takes none |
| `vaadin.testing.view-diffs.templates` | `acted-in`: View Diffs read inside the Templates a User Step acted in; `all` also inside the page's other Templates (at most 10), so a change only inside one is seen, at a few round trips each per action in a browser |
| `vaadin.testing.evidence-dir` | `target/surefire-reports/unified-evidence`, also under Failsafe; read the build's value before looking for evidence |
| `vaadin.testing.user-steps.snapshots` | `false`; `true`: a screenshot or component tree after every User Step, in `steps/` |
| `vaadin.testing.user-steps.log` | `failed`: print the User Steps of failed tests to the CI log; `all` or `none` |
| `vaadin.testing.user-steps.server-log` | `warn`: the application's warnings and errors under the User Step that logged them; `error` or `off` |
| `vaadin.testing.user-steps.ignored-errors` | unset; one Java regex: `hasNoErrors()` doesn't count an error line it finds (a known console or server line); the line still shows |
| `vaadin.testing.user-steps.github-summary` | `true`: append `summary.md` to the GitHub job summary when `GITHUB_STEP_SUMMARY` is set |
| `vaadin.testing.user-steps.changed-since` | in a GitHub pull request, `origin/$GITHUB_BASE_REF`; else unset. The git ref "Changed in this PR" compares with |
| `vaadin.testing.user-steps.baseline-dir` | unset; the base branch's evidence directory: changed scenarios show a diff of their User Steps against it |
| `vaadin.testing.user-steps.compare-dir` | unset; the evidence directory of a run on another Testing Tool: the run summary says which scenarios differ |
| `vaadin.testing.replay.step` | unset; a step's index (`3`, `2.1`): a Replay holds each test before that User Step or Backend Step (see Replay a failure). On Gradle, a Replay that runs to the end without `Replay held` means `build.gradle` lacks the snippet that forwards `-D` to the tests (CI guide, *Replaying a CI failure*) |
| `vaadin.testing.replay.invocation` | unset; with `replay.step`, hold only in run `[n]` of a parameterized test |
| `vaadin.testing.replay.commit` | unset; in a failure's Replay line from CI: the commit CI ran. On another checkout the Replay warns and carries on, and may stop at another step |
| `vaadin.testing.replay.origin` | unset; in a Replay line from CI: where CI ran and how it ended (`selenium/chrome,failed:3`). Keep it when you edit the tool or browser: the Replay's verdict (`flaky`, `passes-locally`, `passed-elsewhere`, `fails-at-same-step`, `fails-at-other-step`, `passed`, `passed-with-changes`, `taken-over`, in the `replay` object of its `summary.json`) compares with it |
| `vaadin.testing.replay.headless` | `false`; `true` when you (an AI Agent) replay: no window, commands through `UnifiedConsole.java` only |
| `vaadin.testing.replay.driver` | `person`; `agent`: in a person's Replay, you drive from the start (see Paired with a person) |
| `vaadin.testing.replay.idle-timeout` | `15m`: with no command for this long, the Replay ends as `end` does |
| `vaadin.testing.replay.failed` | `false`; `true` replays the last run's failed scenarios (its `summary.json`) one after another, each held before its Replay line's step, every other test skipped; `end` or `resume` goes on to the next, `end all` skips the rest. Rerun with the run's own settings |
| `vaadin.testing.video` | `off`; `on` records a Video Walkthrough of each test on Playwright for a person to watch in the run's `report.html`: turn it on only when a person asks to watch a test |
| `vaadin.testing.browserless.view-packages` | with Spring, the `@SpringBootApplication`'s packages and the test's; else the test's package |
| `vaadin.testing.browserless.route-errors-to-session` | `false`; `true` sends a listener's exception to the session's `ErrorHandler`, as in a browser |
| `vaadin.testing.playwright.browser` | `chromium` (or `firefox`, `webkit`) |
| `vaadin.testing.playwright.headless` | `true` |
| `vaadin.testing.playwright.executable` | Playwright's own browser; a path to a browser skips its download |
| `vaadin.testing.playwright.trace` | `off`; `on` or `on-failure`: keep Playwright's trace as `trace.zip` |
| `vaadin.testing.selenium.browser` | `chrome` (or `firefox`) |
| `vaadin.testing.selenium.headless` | `true` |
| `vaadin.testing.selenium.executable` | the installed browser |
| `vaadin.testing.selenium.reuse-browser` | `true`: one browser per run, a fresh tab without cookies or storage per test |
| `vaadin.testing.vaadin8.fragment-navigation` | `false`; `true` when the Vaadin 8 application navigates with `#!`: `navigate("profile")` opens `#!profile` |
| `vaadin.testing.vaadin8.name-map` | `vaadin8-name-map.txt` on the test classpath; another resource or a file: names for Vaadin 8 controls that render none |
| `vaadin.testing.vaadin8.headless` | `true` |
| `vaadin.testing.vaadin8.executable` | the installed Chrome |

## Review a test

When asked to review a Unified UI Test that you didn't write, or the tests of a pull request, report what you find;
change nothing unless asked. A test you wrote yourself gets the same review before you report it.

1. **The scenario.** Read what the test was written for: the request, the ticket, or else its `@DisplayName`. Then
   read its `user-steps.txt`; when there is none, run the test first, on Browserless when it allows it. Compare them as in "Prove it":
   every action, in order, on the component named, and every outcome a `see` line after the action that causes it.
   Flag a `@DisplayName` that says something the steps don't do, each `✗ Changed nothing` and
   `⚠ Misplaced assertion`, each View Change with `No assertion` that is an outcome the scenario names (see "Read
   the View Diffs"), and each `⚠ server` or `⚠ console` line the test leaves unexplained. The run summary's
   *Scenarios without a check* lists the tests that end on an action with no check (`unchecked` in
   `summary.json`): flag each one it lists, and each Escape Hatch scenario it counts.
2. **The code**, against the canonical forms and the project's `TESTING.md` (step 1 of "Steps"). Flag:
   - a lookup by test id, id, class name or CSS where the user reads a label, a text or a name;
   - `all().get(..)`, or any pick by position;
   - a getter with `assertEquals`, `assertTrue` or AssertJ where `assertThat(wrapper)` has the check;
   - `Thread.sleep(..)`, a Testing Tool's own wait outside code that declares that Testing Tool, or a
     `withTimeout(..)` or run timeout raised without a comment that says what is slow;
   - an Escape Hatch without `@RequiresTestingTool` and a comment saying why, including one in a `…Tasks` class or
     a page object, which the style rules don't follow;
   - the same user work copied into several tests instead of one User Task.
3. **The runs.** Run it on every Testing Tool it allows, and the style rules, as in "Prove it". Run it a second
   time before trusting a test that passed once.
4. **A test changed to make it pass.** Read what it checked before: `git diff`, or the run summary's User Steps
   diff against the base run. Flag a removed `see` line, a weaker check (`hasText` to `hasTextContaining`, a value
   check dropped), an added sleep or longer timeout, and a change to the view or service that makes the application
   fit the test. A changed lookup is right only when the view changed on purpose in the same change.

Report each finding with its file and line, what is wrong, and the canonical form to use instead; then the
scenario's actions and outcomes that have no User Step, and the scenarios and paths the request names that no test
covers. The same checklist, for people, is in the
[guide](https://parttio.github.io/unified-testing-tool/guide/reviewing-tests/).

## A Parity Check test

A test marked `@ParityCheck` (`com.vaadin.testing.unified.ParityCheck`) runs unchanged on a Vaadin 8 application,
through the Vaadin 8 Testing Tool (`vaadin.testing.tool=vaadin8`, the `parity-vaadin8` Maven profile), and on the
Flow application it is migrated to. Write it against the migrated application, with these differences:

- **`@UnifiedUITest`**, never `@UnifiedSpringBootTest`: both applications run outside the test, at the Base URL.
- **Paths, not route classes**: `page.navigate("profile")`, then `assertThat(page).hasPath("profile")`,
  `hasPathMatching(..)` or `hasTitle(..)`. No `navigate(View.class)`, no `isAt(..)`, no view class at all. The paths
  are the migrated application's; the Vaadin 8 side converts them (`vaadin.testing.vaadin8.fragment-navigation`).
- **The migrated application's names and types**: its texts, ids (`withId`), `aria-label`s
  (`withAccessibleName(..)`) and component types (`UnifiedIntegerField` finds a Vaadin 8 `TextField`). A Vaadin 8
  `Label` is found as `page.find(UnifiedSpan.class).withClassName("v-label")` (or `UnifiedDiv`); without that filter
  a Span or Div lookup fails on Vaadin 8.
- **No Escape Hatch**, no `openWindow()`, `openAsUser(..)`, `openNewSession()` or `@WithMockUser`. Sign in through
  the login form in a User Task (`page.find(UnifiedLogin.class).login(user, password)`, or the form's fields), at the
  start of each test that needs it.
- **Only what both sides have.** What the Vaadin 8 Testing Tool lacks fails with "… is not supported on Vaadin 8":
  change the test to what both have, or leave `@ParityCheck` off it. Never make the test pass by changing the Vaadin
  8 application. A nameless Vaadin 8 control with no tooltip needs a line in `vaadin8-name-map.txt`
  (`Settings = in: actions 2`, `Share = css: .v-button.share`); the failure names the line to add.

Prove it on both sides, each run with its own `vaadin.testing.evidence-dir`: `mvn test -Pparity-vaadin8` against the
Vaadin 8 application, and `mvn test -Pparity-flow -Dparity` against the migrated one (a plain `mvn test` leaves the
`parity-check` tag out, as the guide's profiles do); `UnifiedStyleRules.PARITY_CHECK` passes. The migrated
application, started outside the tests in development mode, needs `vaadin.devmode.devTools.enabled=false`: the
dev-mode notice covers controls. A test
that fails on the migrated application only is a regression of the migration: report it, don't change the test to
pass. The fix is in the application, and the guide's "Migrating what the table doesn't cover" maps what the type
table doesn't (a captioned Label goes in a `FormLayout` form item, an HTML Label becomes a Span with child elements,
`owner/6`-style view parameters become a wildcard route). The rules are in the
[Parity Check guide](https://parttio.github.io/unified-testing-tool/guide/parity-check/).

## The Escape Hatch

`unwrap(..)` leaves the Unified API for one Testing Tool's own object (Playwright `Page`, Browserless
`BrowserlessUIContext`, a Flow component). Use it only for what the Unified API cannot say (network mocking,
arbitrary JavaScript, server-side state). The test then declares the Testing Tool, and a one-line comment says why:

```java
@Test
@DisplayName("Offline users see the retry banner")
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
void showsTheRetryBanner(UnifiedPage page) {
    // Escape Hatch: the Unified API can't take the browser offline
    page.unwrap(Page.class).context().setOffline(true);
    ...
}
```

Escape Hatch code gets none of the Unified API's waiting, so it waits with its Testing Tool's own API: TestBench's
`waitForFirst()` and `waitUntil(..)`; on Playwright, Dramafinder's `AutoWait.waitForVaadinIdle(Page)` for the server
and `Locator.waitFor()` for an element. The style rules accept that wait where the test, its class, or every test
reaching the helper declares that Testing Tool; `Thread.sleep(..)` and another Testing Tool's waits still fail.

An Escape Hatch action that reaches the server (a Playwright `Locator.click()`) returns before the server answers.
The next Unified action waits for that answer before acting, on every Testing Tool (on Playwright for at most 5 s,
then it acts anyway). Escape Hatch code that comes next gets no such wait, nor does an action after a longer answer:
make it wait, in this order of preference:

1. **Check the state the server produces**, on every Testing Tool: `assertThat(name).hasValue("Alan Turing");`
   before reading the page through the Escape Hatch. The assertion retries until the answer is there.
2. **Wait for the server in the Escape Hatch** when the answer has nothing to check, in a test with
   `@RequiresTestingTool(TestingTool.PLAYWRIGHT)`:
   `AutoWait.waitForVaadinIdle(page.unwrap(Page.class));` (`org.vaadin.addons.dramafinder.AutoWait`).

For an extra check that only some Testing Tools can make, use `tryUnwrap(..)`; the test keeps running everywhere:
`name.tryUnwrap(TextField.class).ifPresent(field -> assertEquals("Name", field.getLabel()));`.
