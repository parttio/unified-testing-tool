# Reading reports and failures

Every Wrapper action and every retrying assertion is recorded as a **User Step**, worded the way a user would say it: `fill text field “Name” with “Alan M. Turing”`. `page.step(..)` groups User Steps under a **User Task** ([Structuring a scenario](structuring-a-scenario.md)). Recording is always on, on every Testing Tool, and the same steps reach every output below. To review a test with these outputs, see [Reviewing a test](reviewing-tests.md). For a failure's likely cause and fix, see [Troubleshooting](troubleshooting.md). Spec: [12. Readable tests, Reports](../spec/12-readable-tests.md#reports) and [Failures](../spec/12-readable-tests.md#failures).

| Output | Where | When | For |
|---|---|---|---|
| [The CI log](#the-ci-log) | stdout and the test report | failed tests, by default | whoever reads CI |
| [`user-steps.txt`, `user-steps.json`](#the-user-steps-of-a-test) | the evidence directory, per test | every test | people, agents and tools |
| [`summary.md`](#the-run-summary) | the evidence directory, per run | every run | the reviewer |
| [`report.html`](#the-html-report) | the evidence directory, per run | every run | the reviewer, in a browser |
| [`summary.json`](#the-run-as-data) | the evidence directory, per run | every run | agents and CI tooling |
| [GitHub job summary](#the-github-job-summary) | the job's summary page | every run in GitHub Actions | the reviewer |

The examples on this page are real output of the demo's tests on Browserless, with one test added that looks for a field labelled *E-mail* in a view that labels it *Email*:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:changesTheEmail"
```

## The failure message

Every Unified failure throws `UnifiedAssertionError`, an `AssertionError`, so JUnit reports a failure, not an error. Its message has fixed labels in a fixed order, and leaves out the lines with nothing to say. It reads the same on every Testing Tool:

```
com.vaadin.testing.unified.UnifiedAssertionError:
Changing a person's email updates the grid
  Failed at     User Step 3 of 3: fill text field “E-mail” with “alan@bletchley.uk”
  In step       Change the email of Alan Turing
  Expected      exactly one text field labelled “E-mail”
  Found         none
  Nearby        text field “Email”, text field “Name”
  Did you mean  find(UnifiedTextField.class).withLabel("Email")
  Waited        10 s (vaadin.testing.timeout)
  Tool          browserless
  Code          EditEmailTest.java:31 (changeEmail) ← EditEmailTest.java:33 (changeEmail)
  Evidence      target/surefire-reports/unified-evidence/EditEmailTest/changesTheEmail/  (failure.tree.txt, failure.view.txt)
  Replay        mvn test -Dtest='EditEmailTest#changesTheEmail' -Dvaadin.testing.replay.step=2.2 -Dvaadin.testing.tool=browserless
```

| Line | Says |
|---|---|
| first line | the scenario: the test's `@DisplayName`, or its method name |
| `Failed at` | the User Step that failed, and how many the test recorded |
| `In step` | the `page.step(..)` names it was in, outermost first |
| `Expected` | what the lookup or assertion wanted, in words |
| `Found` | `none`; several matches (`2: …`, each with where it is); `1, but disabled` (or hidden, read-only, covered by an open dialog); or, for an assertion, the values it saw while waiting |
| `Changed by` | what the last action before the failure changed on the page, its View Changes, `only what it typed` when its only change is the value it typed, or `nothing` |
| `Nearby` | the Near Misses: components the lookup almost matched |
| `Did you mean` | the lookup you probably meant, when one Near Miss is clearly best |
| `Cause` | the error the step's last attempt threw, such as what this Testing Tool can't do: `UnsupportedOperationException: …` |
| `Waited` | how long, and where the timeout came from: `vaadin.testing.timeout`, or `withTimeout` |
| `Tool` | the Testing Tool, and its browser |
| `Code` | where it happened: the line that called the step, then the line inside it |
| `Evidence` | the test's evidence directory: its User Steps, and the screenshot or component tree |
| `Replay` | the build command that runs the scenario again and holds it before the failed step, to look at the live page ([Replaying a failure](replay.md)). Any other failure gets the same line after its User Steps, as `Replay: mvn …` |

### Near Misses

When a lookup finds nothing, the failure lists what is there instead, so you can see what the test should have asked for:

- components of the same kind in the same scope, with the property the filter matched on: at most 5, closest first (the same text ignoring case, then containing it, then by spelling);
- then up to 3 components of another kind with the exact name the test wanted (`combo box “Email”`);
- hidden components, marked `(hidden)`;
- when the scope itself is missing (a dialog that isn't open), the Near Misses of the scope;
- *(unreleased)* for a grid row no row matches, the grid's texts in the column the test named, `row where Name is “Alan Turing”`, with `Did you mean  row().withCellText("Name", "Alan Turing")` when one is clearly best ([#808](https://github.com/parttio/unified-testing-tool/issues/808)). Not for a grid of more than 200 rows.

### Did you mean

`Did you mean` appears only when one Near Miss is clearly what the test meant. The rules are tried in this order, and the first that applies decides:

1. **Same letters and digits.** Exactly one component of the same kind has the wanted name when case, spaces and punctuation are ignored: `Previous week` and `Previous Week`, `Email` and `E-mail`. If two do, there is no suggestion.
2. **A few edits away.** Otherwise, exactly one component of the same kind is the fewest edits (characters added, removed or changed, ignoring case) from the wanted name, and that is at most a quarter of the wanted name's length, rounded down, or 2 for a short name. `Previous week` has 13 characters, so up to 3 edits: `Previus week` gets a suggestion, `Go to previous week` (6 edits) does not. Two components equally close get none.
3. **Another kind, the exact name.** Otherwise, exactly one component of another kind has the exact name: a combo box labelled `Role` when the test looked for a text field. When rule 2 and rule 3 both find one, neither is clearly best, and there is no suggestion.

A component of the same kind with exactly the wanted name rules out every suggestion: it is there, and another filter or the scope left it out. A name that only contains the wanted one, or is contained in it, moves up in `Nearby` but is never suggested. So no `Did you mean` means that no Near Miss was close enough by these rules, not that one was missed, and [`ApplyDidYouMean`](#applying-it) has nothing to apply to that failure: read `Nearby`, or the [Findable View](#the-findable-view), and write the lookup yourself.

It is written as the lookup to paste, from `find(..)` on. A dialog whose title the test misspelled:

```
  Failed at     User Step 3 of 3: click button “Close” in dialog “Export Report”
  Expected      exactly one dialog with header title “Export Report”
  Found         none
  Nearby        dialog “Export report”
  Did you mean  find(UnifiedDialog.class).withHeaderTitle("Export report")
```

### Applying it

When a label changed in the application and the tests that used it fail, each failure already says what to write instead. The `ApplyDidYouMean` recipe writes it for you. Run the tests, then, in the same directory:

```
mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run \
    -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:<version> \
    -Drewrite.activeRecipes=org.vaadin.addons.unified.rewrite.ApplyDidYouMean
```

```diff
-        page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com");
+        page.find(UnifiedTextField.class).withLabel("E-mail").setValue("alice@example.com");
```

It reads the failures the run left in the evidence directories (`user-steps.json`, every one under the directory the build runs in) and changes the string in the test's code. No model is involved, and nothing runs when the tests do: the result is a diff to read and commit, or to revert.

- **What it changes:** the one string in which the failed lookup and its `Did you mean` differ, where the code has it as a string literal: a filter's value after `find(..)` of the same Wrapper, or the item of a `selectItem(..)` or `selectTab(..)`. Every such call in the files the failure's code path names, and in the scenario's test class.
- **What it leaves:** a suggestion of another kind of component, a value kept in a constant or passed as a parameter, and a lookup written in a file the failure doesn't name. Those failures stay for you, or for an agent.
- **It fixes the test, not the application.** If the label was changed by mistake, the test was right: revert the diff and fix the view. With `-Drewrite.exportDatatables=true` the recipe lists every value it replaced, with the scenario that asked for it, in `target/rewrite/datatables/`, so "Email → E-mail in forty lookups" reads as one decision.

To read another directory, declare the recipe with its `evidenceDir` option in a `rewrite.yml`, as for the [Migration Recipes](../migrating-from-testbench.md).

### Other failures

Two components match where the test meant one. They are told apart by their nearest container with a test id or an id, and there is no suggestion:

```
  Failed at     User Step 2 of 2: fill text field “City” with “Turku”
  Expected      exactly one text field labelled “City”
  Found         2: text field “City” in container (test id “billing”), text field “City” in container (id “shipping”)
```

An assertion that times out lists the values it saw while it waited:

```
  Failed at     User Step 4 of 4: see span “Saved Alan M. Turing” (id “status”)
  Expected      span (id “status”) to have text “Saved Alan M. Turing”
  Found         “Saving…”, then “Saved Alan Turing”
```

### What the last action changed

`Changed by` says what the last action before the failure changed, from just before that action to when the test failed. It often says why the step after it failed: here, the save turned the email down instead of saving it.

```
--8<-- "unified-test-demo/src/test/resources/demo/view-diffs/changed-by.txt"
```

`+` appeared, `-` vanished and `~` changed, one line per component, at most 5, then `… 3 more in user-steps.json`. A click that missed says so on one line:

```
  Changed by    click text field “Email” (User Step 2): nothing
```

A fill whose only change is the value it typed changed something, which its line already says, so the View Changes leave it out and `Changed by` says so instead of `nothing`:

```
  Changed by    fill text field “Email” with “alan@bletchley.uk” (User Step 2): only what it typed
```

Other actions say it in their own words: `only what it checked`, `only the tab it selected`, `only what it opened`.

The CI log and `user-steps.txt` show it under the failed step's `✘` line, `report.html` and the job summary with the failure, and `user-steps.json` keeps every View Change in `failure.changedBy`.

There is no `Changed by` when `vaadin.testing.view-diffs` is `off`, or when the last action was the test's first, such as the `navigate` it starts with ([Configuration](configuration.md)). It reuses the view of the page the failure takes for `failure.view.txt`, so it costs nothing more.

A component that is there but can't be used:

```
  Failed at     User Step 2 of 2: click button “Save”
  Expected      a visible and enabled button with text “Save”
  Found         1, but disabled
```

What the Testing Tool can't do. It fails at the first attempt, since waiting won't change it, and its `Cause` line says why. Here it's a lookup inside a cell that a LitRenderer draws, on Browserless:

```
  Failed at     User Step 2 of 2: click edit pencil in cell at index 1 in row where Name is “Bob” in grid (test id “editable”)
  Expected      exactly one cell at index 1 in row where Name is “Bob” in grid (test id “editable”)
  Found         none
  Cause         UnsupportedOperationException: The cell at index 1 is drawn by a LitRenderer, whose markup exists only in a browser, so Browserless can't search inside it. Annotate the test with @RequiresBrowser to skip it here; to run a renderer function on Browserless, use the Escape Hatch: GridTester.invokeLitRendererFunction.
  Tool          browserless
```

Any other error a step's attempts throw is retried until the timeout, and `Cause` names the last one.

### The Findable View

Next to the screenshot or the component tree, a failed test writes `failure.view.txt`, on every Testing Tool: what the page held when the test failed, as lookups. The failure's `Evidence` line names it. When the failed step was about a grid row or a chat message, the grid's columns and first rows, or the list's first messages, follow, each with the lookup that finds it, as `grid.describe()` lists them.

```
Findable view of “/checkout” on playwright (chromium) at Viewport 1280 × 720: 6 components
text field “Street”  page.find(UnifiedContainer.class).withTestId("billing").find(UnifiedTextField.class).withLabel("Street")
text field “City”    page.find(UnifiedContainer.class).withTestId("billing").find(UnifiedTextField.class).withLabel("City")
text field “Street”  page.find(UnifiedContainer.class).withId("shipping").find(UnifiedTextField.class).withLabel("Street")
text field “City”    page.find(UnifiedContainer.class).withId("shipping").find(UnifiedTextField.class).withLabel("City")
button “Save”        page.find(UnifiedButton.class).withText("Save")
button “Cancel”      page.find(UnifiedButton.class).withText("Cancel")
```

In a browser, the header names the Viewport, and a line says when a user can't get to its component as it shows: `(clipped)` when a box with hidden overflow cuts it off, `(behind the AppLayout drawer)` or `(behind button “Menu”)` when something covers it, `(hidden in the AppLayout drawer)` or `(hidden in the MenuBar overflow)` when Vaadin tucked it away. A component a user scrolls to says nothing. A container's `describe()` doesn't say this, only the page's. An action on a component something covers or clips fails with that in `Found`, the same on Playwright and Selenium: `Expected a reachable button with text “Save”`, `Found behind the AppLayout drawer`.

Each line says the state a user sees, as `describe()` prints it: a value, `(disabled)`, and a field that failed validation with its message, `(invalid: “Enter a valid email address”)`, which often says why the step after it failed ([Finding components](finding-components.md#what-is-there-to-find)).

A kind of component whose lookup threw is not left out: the view ends with `Not listed: link (UnsupportedOperationException: …)`.

When `Did you mean` has nothing to say, look for the component here. The same view is `page.describe()` in a test ([Finding components](finding-components.md#what-is-there-to-find)).

### In code

The parts are getters on `UnifiedAssertionError`, for a test that checks a failure with `assertThrows`: `getSummary()`, `getScenario()`, `getFailedStep()`, `getStepChain()`, `getExpected()`, `getFound()`, `getNearMisses()`, `getSuggestion()`, `getWaited()`, `getTool()`, `getCodePath()`, `getEvidenceDir()`. `getChangedBy()` is filled when the test ends, with `failure.view.txt`, so a test that catches the failure gets it empty.

## The CI log

A failed test prints its User Steps to stdout, so the CI log shows them next to the failure. The failed step is marked `✘`, followed by the failure in one line, its `Did you mean` when it has one, and where it happened:

```
✘ EditEmailTest › Changing a person's email updates the grid   browserless · 11.4 s
   1  open People
   2  Change the email of Alan Turing
      2.1  click row where Name is “Alan Turing” in grid
      2.2  fill text field “E-mail” with “alan@bletchley.uk”   ✘
   ✘ UnifiedAssertionError: Expected exactly one text field labelled “E-mail”, found none
     Did you mean  find(UnifiedTextField.class).withLabel("Email")
     at EditEmailTest.java:31 (changeEmail) ← EditEmailTest.java:33 (changeEmail)
```

The same text is attached to the failure, so Surefire's report (`target/surefire-reports/<test class>.txt`) and the IDE show it under the stack trace. Set `vaadin.testing.user-steps.log` to `all` to print the steps of passing tests too, or to `none`.

When the run ends, the log gives the report's link and the next To-do, on every run ([The report's link in the build log](#the-reports-link-in-the-build-log)).

Everything the Unified API prints is UTF-8, whatever the test JVM's locale *(unreleased)*. A console or a build tool that isn't UTF-8 shows its `“ ”`, `✔` and `✘` as `?` or garbled. With Maven, Maven itself writes the test output to the CI log, in the encoding of the shell it runs in: a container or a minimal CI image often has the POSIX locale. Run Maven with `LANG=C.UTF-8`, or with `MAVEN_OPTS=-Dstdout.encoding=UTF-8`. Setting `stdout.encoding` in Surefire's `argLine` doesn't help, since the test JVM isn't what writes the log. Surefire's report files are UTF-8 either way.

## The User Steps of a test

Every test that injects a `UnifiedPage` writes two files to `<evidence dir>/<test class>/<test method>/`, passed or failed:

- **`user-steps.txt`**, the text above: for people, and for an agent reading why a test failed.
- **`user-steps.json`**, the same steps as data (`"schemaVersion": 1`), for tools. Each entry has its verb, component kind, name, filters, scope, values, status, duration and the line of code that called it ([schema](../spec/12-readable-tests.md#user-stepsjson-schema-version-1)). A failed test has a `failure` with the same parts as the message:

```
"failure": {
  "type": "com.vaadin.testing.unified.UnifiedAssertionError",
  "stepIndex": "2.2",
  "stepNumber": 3,
  "expected": "exactly one text field labelled “E-mail”",
  "found": "none",
  "nearMisses": [ "text field “Email”", "text field “Name”" ],
  "suggestion": "find(UnifiedTextField.class).withLabel(\"Email\")",
  …
}
```

Next to them, a failed test leaves its failure evidence: `failure.png`, a screenshot, on Playwright and Selenium, or `failure.tree.txt`, the component tree as text, on Browserless; and `failure.view.txt` on every Testing Tool. The failure's `Evidence` line names the directory and these files, and `user-steps.json` lists them as `failure.evidence`. The evidence directory is `target/surefire-reports/unified-evidence` by default, so CI can upload it with the test reports.

### Reading a User Step

`<verb> <component kind> “<name>” [with “<value>”] [in <scope>]`

| Part | Comes from |
|---|---|
| verb | the action: *open*, *click*, *fill*, *choose*, *check*, *select*, …; *see* or *see no* for an assertion |
| component kind | the Wrapper in words: `UnifiedComboBox` → *combo box*. An add-on Wrapper can name its own ([Wrappers for your own components](custom-wrappers.md#its-words-in-the-reports)) |
| name | the main filter: label, text or accessible name. Other filters follow in brackets: `(test id “billing”)` |
| value | what was typed, chosen or expected. A password field's value and `page.secret(..)` values show as `••••`, a password field's label, error message, text, CSS values and named keys (`Enter`) as they are *(unreleased)*; values over 80 characters are cut with `…` |
| scope | the container: `in dialog “Edit person”`, `in grid` |

What the recorder can't see is never left out silently. Escape Hatch calls, `page.waitUntil(..)` and a `where(..)` written in the test show as one gap line, such as `… 1 call outside the Unified API (waitUntil)`.

An Escape Hatch gap counts each `unwrap(..)`, not each use of what it returned. Work done later through a kept `Page` or `WebDriver` isn't seen, so the User Steps after it may look empty, though the test did work there, and the run summary may count the scenario as [without a check](#tests-without-a-check):

```java
Page playwright = page.unwrap(Page.class);    // … 1 call outside the Unified API (Escape Hatch)
playwright.getByText("Alan Turing").click();  // not seen
playwright.getByText("Save").click();         // not seen
```

To have each use show, unwrap where the code uses it:

```java
page.unwrap(Page.class).getByText("Alan Turing").click();   // … 2 calls outside the Unified API (Escape Hatch)
page.unwrap(Page.class).getByText("Save").click();
```

A test migrated by the [Dramafinder recipe](../migrating-from-dramafinder.md#what-it-leaves-for-you) keeps one `Page`, like the first example; that is fine as a first step ([Keeping an unwrapped object](tool-specific.md#keeping-an-unwrapped-object)).

### What the application logged

A click that makes the server throw often shows the user nothing, or a generic error. The reason is in the application's log, and the Unified API puts it where the click is:

```
✘ EditPersonTest › Saving a person shows a confirmation   browserless · 0.4 s
   1  open People
   2  click row where Name is “Alan Turing” in grid
   3  click button “Save” in dialog “Edit person”
      ⚠ server ERROR PersonService: Could not save Alan Turing (IllegalStateException: no id)
   4  see notification “Saved Alan Turing”   ✘
```

- **The application's warnings and errors** show under the User Step during which they were logged, with the exception that was logged with them. It works on every Testing Tool, since the application runs in the test's JVM. `-Dvaadin.testing.user-steps.server-log=error` keeps errors only, `off` none. There is nothing to add to your build: the lines are heard through Logback when your application logs with it, as a Spring Boot application does by default, and through `java.util.logging` otherwise. An application that logs through another backend, such as Log4j 2, gets no server lines; everything else works the same.
- **The browser's console errors** show the same way on Playwright, and on Selenium with Chrome: `⚠ console ERROR: Failed to load resource: the server responded with a status of 404 () (http://localhost:8080/missing.css)`. A missing `/favicon.ico`, which every browser asks for by itself, is left out.
- **By time, not by cause:** a line a background thread logs shows under the step that was running then. A line logged between two steps shows under the first.
- **`assertThat(page).hasNoErrors()`** makes a scenario fail when anything was logged as an error so far, and lists what. Put it at the end of a scenario that should leave no error behind, after the check that shows the last action is over: it looks once and doesn't wait. Without it, a logged error is shown and fails nothing, unless the run sets `vaadin.testing.findings.errors=fail` ([Failing on a Finding](#failing-on-a-finding)).
- **Errors that are not your application's**, such as Chromium's `Failed to load resource: net::ERR_NETWORK_CHANGED` when Docker creates a network during a parallel run, can be set aside for the whole run with one Java regex: `-Dvaadin.testing.user-steps.ignored-errors='net::ERR_NETWORK_CHANGED|ResizeObserver loop'`. `hasNoErrors()` doesn't count a line in which the regex finds a match. The regex is matched against the line as it is printed, source and level first, so `^server ERROR PoolMonitor:` matches only that logger's server lines. The line still shows under its User Step: the reports stay a record of what was logged ([ADR 0023](../adr/0023-hasnoerrors-ignores-lines-matching-one-run-wide-regex.md)). An invalid regex fails every test and names the setting.

The lines are also in `user-steps.json` (`logs`) and under each step in the HTML report.

### Requests outside the application

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

An application that must work offline, or keep what its users do to itself, loads nothing from elsewhere: no CDN, no web font, no analytics. `assertThat(page).hasNoRequestsOutside()` fails when the browser requested a URL outside the Base URL since the test started, from any of the test's windows, and lists those URLs. Like `hasNoErrors()`, it looks once: put it after the check that shows the page is done. It needs `@RequiresBrowser`:

```java
--8<-- "unified-test-demo/src/test/java/demo/RequestsTest.java:noRequestOutsideTheApplication"
```

Name what else the page may ask for by the start of its URLs, such as a CDN of your own, or `"file:"` for a page opened from disk. End a host with its `/`:

```java
--8<-- "unified-test-demo/src/test/java/demo/RequestsTest.java:noRequestOutsideTheApplicationAndItsCdn"
```

A request counts whether or not it was answered; a `data:`, `blob:` or `about:` URL never leaves the browser and doesn't. Selenium needs a browser with WebDriver BiDi, which its local Chrome and Firefox have ([ADR 0048](../adr/0048-a-test-checks-that-no-request-leaves-the-application.md)).

### What each action changed

Under each action, `user-steps.txt` lists its **View Diff**: what the action changed on the page a user sees, from just before it to just before the next action ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md)). An assertion gets no lines. The demo's `ViewDiffsFilesTest`, from its second step, the same on Browserless and Playwright:

```
--8<-- "unified-test-demo/src/test/resources/demo/view-diffs/user-steps.txt"
```

- **`+` appeared, `-` vanished, `~` changed**, one line per component with all its changed states. A dialog that appears is one line with the components in it counted, and a new path is one line.
- **`(changed nothing)`** under an action means the page looks the same after it: often a click that missed. The value a step types itself is left out, so `fill … with “Alan M. Turing”` lists nothing unless the application changed something else, or shows the value differently from how it was typed.
- **The Assertion Status** after a passing test's action says how many of its changes a later assertion reads: `✔ 1/1`, `⚠ Partly asserted (1/3)`, `✗ Not asserted (0/3)` or `✗ Changed nothing`. Each change nothing reads says `No assertion`, and an assertion right after a Not asserted or Changed nothing action, on a component that action didn't change, says `⚠ Misplaced assertion`: it passes whether or not the action worked. Navigations and actions followed by a Backend Step have none. They never fail a test; they are the scenario's `findings` in `user-steps.json` and `summary.json` ([Assertion Status](../spec/12-readable-tests.md#assertion-status)).
- **`suggest:`** under a change with `No assertion` is the assertion to paste for it, with the value as it was seen, on the lookup `describe()` prints, and where to paste it: after the action's line. A Misplaced Assertion's says `move it before step 6, or assert what click text field “Email” changed`. Paste the ones the scenario is about, not every one: a suggestion pins what the application does today, bugs included. A secret value is never suggested ([Suggested assertions](../spec/12-readable-tests.md#suggested-assertions)).
- **At most 10 lines** per action, then `… 7 more`; `user-steps.json` keeps them all, up to 100. The `suggest:` lines don't count.
- **A failed action** and the last action before a failure have none: no view is taken after a failure.
- **`vaadin.testing.view-diffs=off`** takes no views, and the lines are gone ([Settings](configuration.md)).

`user-steps.json` gives each action a `viewChanges` array, each line as data with its text word for word ([schema](../spec/12-readable-tests.md#user-stepsjson-schema-version-1)):

```json
"viewChanges": [
  { "change": "~", "kind": "button", "name": "Save",
    "states": [ { "state": "disabled", "from": "disabled", "to": "enabled" } ],
    "text": "~ button “Save”: disabled → enabled",
    "noAssertion": true,
    "suggestion": "assertThat(page.find(UnifiedButton.class).withText(\"Save\")).isEnabled()" }
]
```

Each action has its `assertionStatus` there, and the scenario its `findings`. The HTML report shows each action's status on its line, and folds its lines behind their count and status, `3 changes · ⚠ Partly asserted (1/3)`, unfolded when one has no assertion, each suggestion with a copy button, and says `changed nothing` where there are none. `summary.md` lists them only under the scenarios the pull request changed. A passing test's User Steps printed to the CI log (`vaadin.testing.user-steps.log=all`) leave them out. A [Replay](replay.md)'s `step` answers with the released action's lines as `changes`.

**What to do with them.** A View Diff never fails a test; a red status is a question for whoever wrote it. For each action that is not `✔`:

- **`✗ Not asserted` or `⚠ Partly asserted`:** decide which of its View Changes the scenario is about, and paste their `suggest:` lines after the line they name. Leave the rest: an action may change things the scenario doesn't care about, such as a Save button turning enabled.
- **`✗ Changed nothing`:** the action did nothing a user sees. Most often the test clicks the wrong component, or one that needs a step before it; else the application ignored the action. Fix the test, or report the bug.
- **`⚠ Misplaced assertion`:** the check passes whether or not the action before it worked. Move it before that action, or replace it with a check on what the action changed.

Failing a build on a status is [#721](https://github.com/parttio/unified-testing-tool/issues/721)'s job, not yet built.

**Cost.** One view of the page before every action and one when the test method returns: on Browserless a walk of the component tree, in a browser one script, so one round trip per action on Playwright and Selenium. On the demo's longest form, 30 fields, a view took about 26 ms on Playwright. The [Performance benchmark](performance-benchmark.md#view-diffs-cost) checks that a pull request doesn't make it cost more. `off` takes no views.

**Limits:**

- **A change that comes and goes between two actions** is not seen, such as a "Saving…" text: the views are taken just before each action, not while it runs. A late change, such as a push update, belongs to the action before it.
- **A notification closing** is no change: its timed close can't be told from the application's `close()`. A notification opening is a View Change.
- **Only loaded grid rows** are compared, so lazy grids differ between Testing Tools: Browserless keeps a lazy grid's first page whatever the test did ([#873](https://github.com/parttio/unified-testing-tool/issues/873)), a browser the rows around where it scrolled. A tree grid's child rows are not compared ([#874](https://github.com/parttio/unified-testing-tool/issues/874)), and a row replaced by another with the same cells at the same index reads as no change.
- **Grid reads are coarse.** An assertion on a grid or on any of its rows reads all that grid's row and grid lines, so one row checked marks every changed row asserted.
- **A test's first navigation differs by Testing Tool.** Browserless starts a test on the application's root route, so its first `open` is one path line; a browser starts on a blank page and lists each component of the new page ([#871](https://github.com/parttio/unified-testing-tool/issues/871)). The example above starts at step 2 for this reason.
- **A page that polls** can differ too: a browser can list Vaadin's own client UI, such as a `span “Online”`, which Browserless never has ([#877](https://github.com/parttio/unified-testing-tool/issues/877)).

## The run summary

When the tests have run, the Unified API writes `<evidence dir>/summary.md`: the run in the words of the reports, for the reviewer of a pull request. It says what the [Unified Report](#the-html-report)'s To do list says, in the same order, then the run in detail *(unreleased, [#1086](https://github.com/parttio/unified-testing-tool/issues/1086))*:

1. a header with the Testing Tool and the counts;
2. **the sentence** the To do list opens with, what the run found: `1 test fails and 2 tests may not check what they should. 3 things to do, in this order.`;
3. **the To-dos, in order**, one line each: `N. <what to do>: <test> — <why>`. What to do is in the report's words (`Fix a failing test`, `Make a test check something`, `Name 2 controls`), and links to the To-do's page in the report, `report.html#todo=N`, which sits next to `summary.md`;
4. **Later**, in one line, when tests end without a check: they are listed under *Tests without a check*;
5. **Changed in this PR**: the tests that call code changed against the base branch, marked *new* or *changed*. A change in a shared `…Tasks` class marks every test that uses it. A new test shows its User Steps, each action's [View Changes](#what-each-action-changed) under it; a changed one shows how its User Steps differ from the base branch's last run, when the build gives it that run ([below](#how-a-changed-scenarios-steps-changed)). Left out when the run has no base to compare against;
6. **Failed tests**: the failed User Step, the failure, the Near Misses and the evidence directory;
7. **Compared with another Testing Tool**: the tests that end differently, or take different User Steps, on another Testing Tool, when the build gives it that run ([below](#compared-with-another-testing-tool));
8. **Tests without a check**: the passing tests that end on User Steps nothing checks ([below](#tests-without-a-check));
9. **Unnamed controls**: the tests that showed an [Unnamed Control](#unnamed-controls).

Passing tests count in the header only, unless a To-do, the pull request or a section names them: the summary stays short to read on the job summary page. Every test's User Steps are in its own `user-steps.txt`, in the evidence directory and the CI artifact. A run with nothing to do says so in its sentence, `No test fails, and there is nothing to do.`

The demo's run, with the base set to the commit before `UserStepsTest` was added (shortened):

````markdown
### Unified UI Tests · Browserless · 2 passed, 1 failed, 0 skipped

1 test fails. 1 thing to do.

1. [Fix a failing test](report.html#todo=1): EditEmailTest › changesTheEmail — The test looks for “E-mail”; the page has “Email”

#### Changed in this PR

3 tests call code changed since `5951757~1`.

**✘ Changing a person's email updates the grid (EditEmailTest)** · new

```text
1  open People
2  Change the email of Alan Turing
   2.1  click row where Name is “Alan Turing” in grid
   2.2  fill text field “E-mail” with “alan@bletchley.uk”   ✘
```

**✔ The user picks a person in the grid, renames them and saves (EditPersonUnifiedTest)** · changed

```text
1  open People
2  click row where Name is “Alan Turing” in grid
3  fill text field “Name” with “Alan M. Turing”
4  click button “Save”
5  see notification “Saved Alan M. Turing”
6  see row where Name is “Alan M. Turing” with Email “alan@example.com” in grid
```

**✔ Editing a person in nested steps updates the grid (UserStepsTest)** · new

…

#### Failed tests

**✘ Changing a person's email updates the grid (EditEmailTest)**

- Failed at: User Step 3: `fill text field “E-mail” with “alan@bletchley.uk”`
- Error: `UnifiedAssertionError: Expected exactly one text field labelled “E-mail”, found none`
- Nearby: text field “Email”, text field “Name”
- Did you mean: `find(UnifiedTextField.class).withLabel("Email")`
- Evidence: `target/surefire-reports/unified-evidence/EditEmailTest/changesTheEmail/`
````

The To-do's links work where `report.html` is next to `summary.md`: in the evidence directory and its downloaded artifact. On the job summary page, which has no `report.html`, the words are the same and the link leads nowhere; the build log prints the report's full path ([below](#the-reports-link-in-the-build-log)).

### The report's link in the build log

*(unreleased, [#1086](https://github.com/parttio/unified-testing-tool/issues/1086))* After every run, the JVM that wrote the summary prints the report's link and the next To-do, one line each:

```
Unified Report: file:///home/me/app/target/surefire-reports/unified-evidence/report.html   (open it in a browser)
Next to do: 1. Fix a failing test — EditEmailTest › changesTheEmail: The test looks for “E-mail”; the page has “Email” → file:///home/me/app/target/surefire-reports/unified-evidence/report.html#todo=1
```

With nothing to do, the second line is `Nothing to do.`, or `Nothing to do now. Later: 2 tests end without a check.` A run with [videos](video-walkthrough.md) adds `Videos: file://…/report.html#view=video`. It is the same on Maven and Gradle: the test JVM prints it. A Replay prints its own lines instead.

A scenario is *changed* when any of its User Steps or User Tasks is called from a file changed against the base: `git diff` from the merge base of the base ref and `HEAD`, plus uncommitted and untracked files. It is *new* when its test class's file was added, or when its test method wasn't in that file at the base. Without git, or with a base ref git doesn't know, the section is left out and one line is logged.

Skipped scenarios (disabled, aborted, or lacking a Capability) count in the header only, as passing ones do.

### How a changed scenario's steps changed

A scenario marked *changed* calls changed code, but that alone doesn't say what the test does differently. Did it gain a step? Did an agent drop the check that was failing? Give the run the evidence of the base branch's last run, the Base Run, with `-Dvaadin.testing.user-steps.baseline-dir=<directory>`, and each changed scenario shows its User Steps against the Base Run's:

````markdown
**✔ Editing a person in the dialog updates the grid (EditPersonTest)** · changed · User Steps +1 −2 against the base run

```diff
  open People
  click row where Name is “Alan Turing” in grid
- fill text field “Email” with “alan@bletchley.uk”
+ fill text field “E-mail” with “alan@bletchley.uk”
  click button “Save”
- see row where Name is “Alan Turing” in grid
```
````

- Under its title, a changed scenario says why it is listed: `Called from changed files: PeopleTasks.java (editPerson)`, each changed file one of its steps is called from, with the methods calling from it. A file counts as changed as a whole, so a method named there may itself be unchanged; the pull request's diff shows what changed in it. This line is there with or without a Base Run.
- Steps are compared by their words, without their numbers, so an added step doesn't make every later one differ. User Tasks are lines too, and their steps are indented under them.
- A scenario whose steps didn't change takes one line, `same User Steps as the base run`: the change is in code the steps don't show, such as a locator in a shared `…Tasks` class.
- A scenario is matched by its test class and method (and invocation, `[2]`), or by its display name when the method was renamed. One the Base Run doesn't have says `not in the base run` and shows its steps.
- Only the Base Run's tests on the same Testing Tool count. When the directory has none, the summary says `No base run found to compare their User Steps with.` and shows the steps.

The directory is any copy of the base branch's evidence directory, such as its downloaded CI artifact; `user-steps.json` files are found at any depth. [Running in CI](ci-setup.md#github-actions) downloads it in a pull request.

### Compared with another Testing Tool

A Unified UI Test runs on Browserless in milliseconds, and the fast run is the one a developer or an agent repeats. When the same test then fails in a browser, the first question is where the two runs part. Give a run the evidence directory of a run on another Testing Tool, and its summary answers that:

```
mvn test -Dvaadin.testing.evidence-dir=target/evidence-browserless
mvn test -Dvaadin.testing.tool=playwright \
    -Dvaadin.testing.user-steps.compare-dir=target/evidence-browserless
```

```markdown
#### Compared with Browserless

118 tests ran on both Testing Tools: 1 ends differently, 1 takes different User Steps. 13 ran on Playwright only, 12 on Browserless only.

Both runs are of commit `3e74f89`.

**Saving a person shows a confirmation (EditPersonTest)** · failed on Playwright, passed on Browserless

- On Playwright: `UnifiedAssertionError: Expected notification to have text “Saved Alan”, found “Saved”`

**The profile is shown after login (ProfileTest)** · passed on both, different User Steps

- Parts at step 3: `click button “Log in”` on Playwright, `see text field “Name”` on Browserless
```

- **Ends differently:** the scenario passed on one Testing Tool and failed on the other. These come first, with the error of the side that failed.
- **Different User Steps:** both ended alike, but didn't do the same. *Parts at step* is the first line the two runs don't share, counted over the scenario's steps, User Tasks and gap lines from the top. A test that branches on `page.hasRealBrowser()` shows up here, and so does a Wrapper that words a step differently on one Testing Tool.
- **Ran on one only:** tests a Capability skipped on the other Testing Tool (`@RequiresBrowser`, `@RequiresTestingTool`). They are counted, not listed.

- **The same code?** A difference only says something about the Testing Tools when both runs tested the same code. Each run records its commit, and a fingerprint of the uncommitted changes to tracked files, and the section says whether they match: `Both runs are of commit …`, or **Not the same code** with what each run is of. Change a file between the two runs and the second one tells you. Without git, or with evidence from an earlier version of the Unified API, it says that it can't tell. Untracked files are not seen.

In CI, where each Testing Tool has its own job, a job after them does the same from their uploaded evidence ([Running in CI](ci-setup.md#comparing-the-testing-tools-runs)).

The first run needs an evidence directory of its own (`vaadin.testing.evidence-dir`), or the second run overwrites it. The section reports; it fails no test. It doesn't say whether a difference is one of the documented ones ([Tool-specific code](tool-specific.md)): read the step it names. `report.html` has the same section, and `summary.json` marks each such scenario with `differsOn`.

#### Parity Check

When one of the runs compared is a Vaadin 8 run (`vaadin.testing.tool=vaadin8`), the comparison is a Parity Check: the migrated application compared with the old one ([ADR 0035](../adr/0035-a-parity-check-is-reported-against-the-vaadin-8-run.md)). The Vaadin 8 run is the reference, ahead of Browserless, with `compare-dir` and with `CompareRuns`, and only the tests marked `@ParityCheck` count: each one's `user-steps.json` says so with `"parityCheck": true`.

```markdown
#### Parity Check: Playwright (migrated app) compared with Vaadin 8

Parity: 41 of 44 tests pass on both apps; 2 fail on the migrated app only; 1 fails on Vaadin 8 only

##### Fails on the migrated app only

**Saving a person (EditPersonTest)** · failed on Playwright, passed on Vaadin 8

- On Playwright: `UnifiedAssertionError: Expected exactly one button with text “Save”, found none`
- Hint: keep the Vaadin 8 app's visible texts (Migration Constraint). Did you mean `find(UnifiedButton.class).withText("Store")`?
```

- **By side:** first the failures on the migrated app only, the regressions the Parity Check exists to find; then those on both, where the test or the scenario is wrong; then those on Vaadin 8 only. A failure because the Vaadin 8 Testing Tool lacks what the test asked for is labelled `not supported on Vaadin 8`. Then come the scenarios that pass on both and take different User Steps.
- **Hints:** a failure on the migrated app only gets a Migration Constraint hint when how it failed points at one: a label or text lookup with Near Misses, keep the visible texts (with the failure's *Did you mean*); a lookup `withId` the migrated app lacks, keep the ids; `hasPath`, keep the paths up to the path conversion; `withClassName("v-label")`, a Label becomes a Span or Div that keeps `v-label`; a component found under another type, the type table; a lookup `withAccessibleName` that Vaadin 8 matched through a stand-in name, give the control an `aria-label` with the old tooltip's text (or image's alt text, or Name Map name; [ADR 0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md)). The Vaadin 8 run records the stand-in on its User Step as `nameFrom`; the hint reads it from the Vaadin 8 step at the same index with the same text as the failed one. A hint is not a verdict, and a failure matching none gets none.

### Tests without a check

A test that fills a form, clicks *Save* and stops there passes whether or not the save works. The run summary lists the passing tests that end this way, and the To do list puts them under *Later*, so the author, or the reviewer of a test an agent wrote, sees them without reading each test:

```markdown
#### Tests without a check

2 passing tests end on User Steps that nothing checks: no `see` step follows them, and the test reads no value after them.

- **Opening the dashboard shows the charts (DashboardTest)** · no check
- **Saving a person closes the dialog (EditPersonTest)** · no check after: `click button “Save”`
```

- **A check** is a retrying assertion, `assertThat(..)` from `UnifiedAssertions`, which shows as a `see` or `see no` User Step. The steps after a scenario's last check are the ones listed.
- **Reading a value counts too.** `assertEquals("Alan", name.getValue())` records no User Step, but the Unified API counts that the test read a value after its last action, and takes the test to assert on it. Such a scenario is not listed. The retrying form, `assertThat(name).hasValue("Alan")`, is still the better one: it waits for the value on every Testing Tool, and its failure names the User Step ([Assertions and waiting](assertions-and-waiting.md)).
- **A check outside the UI counts when it is a Backend Step.** A test that ends by checking the database, a file or a mail in plain Java looks unchecked, since the Unified API sees none of it. Put that check in `page.backendStep("order is stored", () -> ..)`: it shows as `backend: order is stored` and counts as a check ([Checking outside the UI](assertions-and-waiting.md#checking-outside-the-ui)).
- **Not listed either:** a scenario that ends on `page.waitUntil(..)` or an Escape Hatch call, since the check may be in there, and a passing scenario with a failed User Step, since the test expected that failure (`assertThrows`).
- **Escape Hatch scenarios are counted, not listed.** After the Escape Hatch call the Unified API sees nothing: a migrated test that reads TestBench elements and checks them with `assertEquals` or AssertJ looks unchecked. So a scenario without a check that used an Escape Hatch anywhere is counted on one line after the list, with the first three names:

    ```markdown
    13 more used the Escape Hatch and end on User Steps the report sees no check for: Edit an order, Add a product, Log out, … Their checks may be assertions the report can't see: move checks of the UI to `assertThat(..)`, and declare the others with `page.backendStep(..)`.
    ```

    The list keeps the scenarios that really check nothing, and the count shrinks as their checks move to `assertThat(..)` or into Backend Steps. In a migrated suite, resolving the Migration Markers does the same ([Migrating from TestBench](../migrating-from-testbench.md#what-it-leaves-for-you)). When only Escape Hatch scenarios are unchecked, the section is that line alone.

The section reports; it fails no test. It can't tell whether a check is the right one, only that the last steps have none. In `report.html` these scenarios have a section of their own and a *no check* badge, the Escape Hatch ones after their count line with an *Escape Hatch* badge, and `summary.json` marks them with `unchecked`, and `escapeHatch` true for the Escape Hatch ones.


### Failing on a Finding

*(unreleased)* The reports list Findings about passing scenarios: a scenario without a check, an error logged under a User Step, an [Unnamed Control](#unnamed-controls), a Layout Finding. By default they only report. Each kind has a setting that makes it fail the test instead, with the same two values, `report` and `fail` ([ADR 0037](../adr/0037-a-finding-fails-a-passing-test-only-by-its-own-setting.md)):

| Setting | With `fail` |
|---|---|
| `vaadin.testing.findings.no-check` | a passing scenario that ends without a check fails, unless it used the Escape Hatch: those stay counted apart, as [above](#tests-without-a-check) |
| `vaadin.testing.findings.errors` | a passing scenario that logged an error line `hasNoErrors()` would count fails: the level follows `vaadin.testing.user-steps.server-log`, and a line `vaadin.testing.user-steps.ignored-errors` finds doesn't count |
| `vaadin.testing.findings.unnamed` | a passing scenario that showed an [Unnamed Control](#unnamed-controls) fails |
| `vaadin.testing.findings.layout` | a Layout Finding fails the User Step that measured it ([Layout](assertions-and-waiting.md#layout)); `vaadin.testing.layout-findings` is its old name |

- **When.** `no-check`, `errors` and `unnamed` fail the test when it closes, after its last step and its `@AfterEach` methods: only then is it known how the scenario ends. JUnit reports the test as failed. A test that already failed keeps its own failure, and a skipped one is never failed by a Finding.
- **What it says.** The failure names the Finding, the setting and what to do:

    ```text
    The test passed, but a Finding fails it: No check after: click button “Save” (vaadin.testing.findings.no-check=fail). Add a check of what the last steps did, such as assertThat(..).isVisible().
    ```

- **A failure like any other.** The scenario is failed in every report, with its failure evidence and its User Steps. No step failed, so there is no Replay line held before a failing step; the scenario's own Replay line, from its first step, stays.
- **A test that logs an error on purpose** names the line in `vaadin.testing.user-steps.ignored-errors`. There is no per-test opt-out.
- **Turn them on one at a time**, such as `errors` first, and `no-check` once the list under *Tests without a check* is empty. A value other than `report` or `fail` fails every test and names the setting.

### Unnamed controls

*(unreleased)* A field, button or dialog with no label, text or accessible name is one that users of a screen reader can't name either. The Findable View already prints it as `(no name)`; the reports now list it too, on every Testing Tool, so a project that tests only on Browserless gets this accessibility check as well ([ADR 0038](../adr/0038-unnamed-controls-are-findings-read-from-the-view-diff-views.md)):

```text
   1  open Profile
      ⚠ unnamed: text field (no name; placeholder “Nickname”)
   2  fill text field “Name” with “Alan”
```

- **Which.** A field or button with no label or text, and a dialog with no header. A field named only by its placeholder counts: the placeholder is gone once the user types. Hidden ones don't count.
- **Once per test**, under the step after which it was first seen, in the Findable View's words.
- **No extra cost.** They are read from the views [View Diffs](#what-each-action-changed) already take before every action. With `vaadin.testing.view-diffs=off` they are not looked for, and the run summary says so.
- **Everywhere the steps are:** `user-steps.txt`, `user-steps.json` (`unnamed` on the step), amber under the step and a badge on the scenario in `report.html`, `summary.json`, and a section in the run summary:

    ```markdown
    #### Unnamed controls

    1 test shows fields, buttons or dialogs with no label, text or accessible name, which users of a screen reader can't name either.

    - **Edits the profile (ProfileTest)** · `text field (no name; placeholder “Nickname”)`
    ```

- **Check one page** with `assertThat(page).hasNoUnnamedComponents()`: it works with View Diffs off, and its failure lists them.
- **Fail the run on them** with `vaadin.testing.findings.unnamed=fail` ([Failing on a Finding](#failing-on-a-finding)). Fix one by giving it a label, text, or `aria-label` (`setAriaLabel(..)`).

## The HTML report

Next to `summary.md`, the Unified API writes `<evidence dir>/report.html`, the **Unified Report**: the same run in a browser *(unreleased: one page with a list and a scenario view, [#1033](https://github.com/parttio/unified-testing-tool/issues/1033))*. Open it after a local run (`target/surefire-reports/unified-evidence/report.html`), or from the evidence artifact a CI run uploaded. It loads nothing from the network: it reads the run's own files next to it (`summary.json` and each `user-steps.json`, copied into `data.js`, and the page's own files in `report/`), so keep the evidence directory together when you download or move it.

*(unreleased, [#1110](https://github.com/parttio/unified-testing-tool/issues/1110): published with the next release)* **Fix a failing test**, in under a minute: the report opens on its To-dos, the first is followed through its four stages, and a recheck from the Review Server turns it green.

<figure>
<video controls preload="metadata" width="640" src="https://parttio.github.io/unified-testing-tool/videos/fix-a-failing-test.webm">
<track kind="captions" src="https://parttio.github.io/unified-testing-tool/videos/fix-a-failing-test.vtt" srclang="en" label="English">
</video>
<figcaption>Fix a failing test: Understand, See it, Fix, Recheck. Recorded from the release's own report.</figcaption>
</figure>

**The To do list** *(unreleased, [#1050](https://github.com/parttio/unified-testing-tool/issues/1050), [#1082](https://github.com/parttio/unified-testing-tool/issues/1082))*. A run's report opens on what to do, in the order to do it, from `summary.json`'s [`headline` and `todos`](../spec/12-readable-tests.md#reports):

- **A sentence of what the run found:** `1 test fails and 2 tests may not check what they should. 3 things to do, in this order.`
- **How many are done:** `0 of 3 done in this session`. Opened from a file, the page can't tell what you fixed, and says so; the [Review Server](#the-review-server) keeps track.
- **The To-dos, in order.** Each is a row: its number in grey, what to do (`Fix a failing test`, `Make a test check something`, `Name 2 controls`), its kind as a word (*Failing test*, *Proves nothing*, *Unnamed controls*, *Differs on another Testing Tool*, *Lost at a Viewport*), its test and the view it shows in, and one line of why (`Step 2 fails: click button “Pay”`). The next To-do has **Start**, the others **Open**; both open its coach (`report.html#todo=N`).
- **Below the To-dos:** *Done in this session*, served, with the To-dos a recheck fixed; *Later*, folded, with the tests that end without a check; and in a pull request the *Changed in this PR* filter (below).
- **See where they are in the app** opens the map of views, a page of its own (`To do › Where they are in the app`): a tile per view of the application with its To-dos, those seen in every view first, and the views whose tests all pass folded into one tile. A To-do opened from there goes back to it.
- **Browse all tests** opens every test, each with its To-do.

No number or colour stands alone: a To-do's kind is a word as well as a colour, and every count says what it counts. A run with nothing to do says so: `No test fails, and there is nothing to do.` No AI Agent writes any of it: the run's own steps and failures do.

**The shell** *(unreleased, [#1081](https://github.com/parttio/unified-testing-tool/issues/1081))*. Every page of a run's report, opened from disk or served, sits in the same frame:

- **A top bar** names the run in words: `Playwright run · 3 Dec 17:25 · commit f8cbcb2 · 25 of 28 tests passed, 1 failed, 2 skipped`. It leaves out what `summary.json` doesn't say, such as the commit outside git.
- **A main menu** on the left says what each item counts: **To do** (`3 left`), **All tests** (`28 tests`, as many as the top bar counts), **Videos** when tests were recorded on video, **Compare** when the run has something to compare (*Changed in this PR* against a base, or runs compared: Testing Tools, a Parity Check or Viewports, counted in words, `1 difference`, [below](#the-compare-page)), and **Help** at the bottom. Below about 50rem it folds into a drawer that a button in the top bar opens.
- **A breadcrumb** under the top bar says where you are, `To do › 2. Fix a failing test › Test details`, with the way back: `← Back to the to-do` returns to the stage you opened the test from, `← Back to All tests` to the list. Back goes where you came from, never to the To do list by default, and so do Esc and the address (`report.html#scenario=…&todo=2&stage=1`).
- **The Experimental notice:** the guided report is new and may change, with a link to the project's issues for feedback *(unreleased, [#1077](https://github.com/parttio/unified-testing-tool/issues/1077))*.

**Help in place** *(unreleased, [#1084](https://github.com/parttio/unified-testing-tool/issues/1084))*. The report explains itself where you read it, with no tour to sit through:

- **Each page opens with one line** of what it is for and what to do next: the To do list (`What this run asks of you, in the order to do it. Next: press Start on the first To-do`), each stage of a To-do, Test details, All tests, Videos, the map of views, the Compare page, Changed in this PR and the *Later* list.
- **Words of the report's glossary are underlined** (dotted) where the report's own text uses them, never in a step's text: *Test*, *Step*, *Testing Tool*, *What the test could find* (the Findable View), *Step Target*, *Replay*, *Recheck*, *To-do*, *Later*, *Proves nothing*, *Unnamed controls*, *Layout Finding*, *Viewport*, *Reference*, *Parity Check*, *Review Server* and *Video*. Point at one, or reach it with Tab, and its definition shows; a screen reader reads it as the word's description. Esc hides it.
- **Help**, at the bottom of the main menu, opens a panel beside the page: *How to use this report* in four lines, every word of the glossary with its definition, and a link to this page. Close or Esc closes it.

The definitions are in one file the report ships, `report/glossary.js`, in plain words for its readers; the underlined words and the Help panel both read it.

**A To-do** *(unreleased, [#1051](https://github.com/parttio/unified-testing-tool/issues/1051))* opens on one test, in four stages, its failing step at the top through all of them. The stages are arrows across the top, each with what it is for; the current one is filled, and the ones before it are marked seen, not done *(unreleased, [#1077](https://github.com/parttio/unified-testing-tool/issues/1077))*:

The test is the one you came from: *Continue this to-do* on a test's page opens the coach on that test, even when it is the second of the To-do's tests (`report.html#todo=2&test=…`); opened from the To do list, it is the To-do's first test. Its name at the top says which of the To-do's tests it is (`test 2 of 3`), and *Open the full test details* opens its page *(unreleased, [#1083](https://github.com/parttio/unified-testing-tool/issues/1083))*.

1. **Understand:** which test, what it checks, how it ended, the failing step and what the run says about it, and the other tests that fail the same way, each a link to the coach on it.
2. **See it:** the failure, then the test's parts at the failing step as tabs, the same parts Test details shows for that step, with the same names and in the same order *(unreleased, [#1083](https://github.com/parttio/unified-testing-tool/issues/1083))*: **Steps**, the failing one marked with why; **The page at step N: screenshot** (on Browserless, *component tree*); **What the test could find at step N**, the [Findable View](#the-findable-view) with the lines `Did you mean` and `Nearby` name marked; **What step N changed**; and the **Video**, its steps as chapters in their own words beside it, the failing one red and marked on the timeline; picking a chapter pauses the video there, and *Full screen* keeps the Step Target, the caption and the chapters ([Video Walkthrough](video-walkthrough.md)). A part the run kept nothing of isn't a tab. ← and → move between the tabs. Without a video, the Video tab gives the line that records one, and marks itself as the next thing to look at when the steps and the page don't explain the failure. *Replay before step N* is underneath.
3. **Fix:** the decision the run offers, as for a renamed label: change the tests with [`ApplyDidYouMean`](#applying-it), or change the application back. Otherwise, *Ask your AI Agent* for a [Test Diagnosis](#a-test-diagnosis): the cause and the choices, with nothing changed yet.
4. **Recheck:** the line that runs the To-do's tests again; then the next To-do.

**Runs compared, as To-dos** *(unreleased, [#1057](https://github.com/parttio/unified-testing-tool/issues/1057))*. A run [compared with another Testing Tool](#compared-with-another-testing-tool), and the runs `CompareRuns` compares (below), add To-dos of their own, in the same To do list, each with its kind:

- **A scenario that differs on another Testing Tool**, or in a [Parity Check](parity-check.md): `Passes on Browserless, fails on Playwright at step 3`, or `Passes on both, but Playwright takes other User Steps from step 3`, the tests that differ the same way together. See it opens on **Both runs** *(changed in [#1094](https://github.com/parttio/unified-testing-tool/issues/1094))*: each run a panel with how it ended (`Browserless reference · passed`, `Playwright failed at step 3`), its steps in the same steps list as Test details, the step where the runs part marked `⑂ the runs part here` in both, the failed step with its failure, `Steps 4–8 didn’t run` when it stopped before the other, and *This test on Playwright →* to that test on that run. The Parity Check's hint follows when it has one.
- **What a Viewport loses** (runs compared at several Viewports): `button “Pay” clipped by div.footer at phone 375 × 667`, for each component the widest reaches and a size loses that needs review, then each Layout Finding at a size. See it opens on **Both sizes**: **At each Viewport** for that test, the point the To-do is about open and the others folded *(unreleased, [#1097](https://github.com/parttio/unified-testing-tool/issues/1097))*. Each point where the run measured the layout shows the widest's screenshot and that size's side by side, then its Layout Findings (`⚠ the page scrolls sideways by 40 px at phone 375 × 667`), the components the widest reaches and that size doesn't (`− button “Pay” clipped by div.footer at phone 375 × 667, needs review`), and those Vaadin tucks away on purpose, such as in the AppLayout drawer or the MenuBar overflow, as explained, not lost (`◌ button “Menu” hidden in the AppLayout drawer at phone 375 × 667: explained, …`). Above the points, `⑂ At phone 375 × 667 the steps part from the widest’s at step 3: …` says where the sizes take other steps; the points after it say *not compared*. **Both runs** shows the two sizes' steps as panels, as above.
- **Recheck** gives the line that runs the tests again on both Testing Tools (the reference first, then the other compared with it through `vaadin.testing.user-steps.compare-dir`), or at both Viewports and then `CompareRuns`, into `target/unified-recheck/`, and names the report to open after it. The Review Server runs one Testing Tool and one Viewport at a time, so this one stays a line to run, served or not ([ADR 0040](../adr/0040-a-review-server-started-by-a-build-goal-runs-only-the-runs-own-build-lines.md)).

*(unreleased, [#1110](https://github.com/parttio/unified-testing-tool/issues/1110): published with the next release)* **Compare runs**: the same tests on Browserless and Playwright, compared in one report, down to the step where the runs part.

<figure>
<video controls preload="metadata" width="640" src="https://parttio.github.io/unified-testing-tool/videos/compare-runs.webm">
<track kind="captions" src="https://parttio.github.io/unified-testing-tool/videos/compare-runs.vtt" srclang="en" label="English">
</video>
<figcaption>Compare runs: the one test that ends differently, and where its two runs part.</figcaption>
</figure>

<a id="the-compare-page"></a>**The Compare page** *(unreleased, [#1094](https://github.com/parttio/unified-testing-tool/issues/1094))*. Runs compared, whether two Testing Tools, a [Parity Check](parity-check.md) or one Testing Tool at several Viewports, have one **Compare** page in the main menu (`report.html#view=compare`), counted in words: `1 difference`. Each comparison is the same table of tests × runs:

- **One row per test, one column per run, the reference first.** Each column header says what the run is: `Browserless` *reference · no browser*, `Vaadin 8` *reference · the old app*, `desktop 1280 × 720` *reference · the widest*, `phone 375 × 667`.
- **Each cell says in words how the test ended on that run:** `✓ passed`, `✘ failed at step 3`, `⚠ passed but lost a component`, or `not run`, with its Layout Findings, a component lost and where it takes other steps beside it (`· 1 Layout Finding · other steps from step 2`). A cell opens that test on that run, in Test details, whose *← Back to Compare* returns to the table. At a Viewport, Test details has **At each Viewport** in its side panel *(unreleased, [#1097](https://github.com/parttio/unified-testing-tool/issues/1097))*: the same part as a Viewport To-do's *Both sizes*, that size against the widest (at the widest, every size), every point open that found or lost something, each point's step a link that picks the step.
- **Only differences** is on by default; **All 42** shows every test. A row that differs is highlighted, with its To-do's words under the test (`Passes on Browserless, fails on Playwright at step 3`) and **See both →**, which opens that To-do's *Both runs* (a Viewport's *Both sizes*); its breadcrumb is `Compare › 1. Make a test end the same on Browserless`, and its Back returns to Compare.
- **Above the table**, a sentence says what was found: `8 tests ran on both. 7 end the same; 1 ends differently. 33 tests ran on Browserless only and 1 on Playwright only, so they can’t be compared.` A Parity Check's verdict (`Parity: 8 of 9 tests pass on both apps`) comes first, and **Not the same code**, with what each run is of, when the runs tested different code.

The Testing Tools are compared at their widest Viewport, as `CompareRuns` compares them. The tests that declare a `@Viewport`, which run at one size every time, are named under the Viewports' table. An old `report.html#view=viewports-playwright` link opens the Compare page.

In a pull request, **Changed in this PR** is a filter, not a To-do: the To do list opens with `2 of these To-dos are in tests this PR changed`, and pressing it shows only those, each with its number (`report.html#changed=1`).

Opened from disk, each action copies its command and shows it, to run in the project, and the page shows the line that starts the [Review Server](#the-review-server). Served by it, the same buttons run their lines and show the result on the page *(unreleased, [#1047](https://github.com/parttio/unified-testing-tool/issues/1047))*. The address names the To-do and the stage (`report.html#todo=2&stage=1`; an old `#problem=2` link opens the same To-do).

**The lists.** The main menu's items other than To do are lists of tests *(unreleased, [#1056](https://github.com/parttio/unified-testing-tool/issues/1056))*:

- **All tests**, which *Browse all tests* opens too. Tests the run skipped without starting left no evidence to list: a line above the list counts them, so that its count is the top bar's.
- **Videos**: the tests recorded on [video](video-walkthrough.md).
- **Compare › Changed in this PR** (when the run has a base to compare against): each test marked *new* or *changed*, with the diff's counts against the Base Run.

Each is the list itself, each test with its To-do as the To do list numbers it, and a search over test names, test classes and step texts: a match in a step says which one. Click a test to open it. A run compared with another Testing Tool says how the comparison went, or the Parity Check's verdict, under the headline, with whether both runs are of the same code; its differences are To-dos.

A report written before reports had a To do list (its `summary.json` has no `headline`) opens in the same shell on **All tests**, each test with how it ended, *Failed at* its step, in place of its To-do *(unreleased, [#1085](https://github.com/parttio/unified-testing-tool/issues/1085))*. A [Replay's report](#a-replays-report) and a [recheck's](#a-rechecks-report) are pages of their To-do, in the shell of the run they were run on.

**A scenario.** In a run's report it is a page of the shell, *Test details*, which opens with its left column, the test's side panel, showing. The column names the To-dos the test is in, each with *Continue this to-do*, which opens that To-do's coach on this test, at the stage you left it if you came from it *(unreleased, [#1083](https://github.com/parttio/unified-testing-tool/issues/1083))*; then the failure, the same card the coach shows (where, what was expected and found, Changed by, Nearby, Did you mean, the code path); and under **Worth knowing** what no To-do says: why it is in *Changed in this PR* with its steps' diff, and the steps nothing checks. It links its files (`user-steps.txt`, `user-steps.json`, the trace, the video walkthrough), and lists its User Steps in the coach's steps list: User Tasks as headings, calls outside the Unified API as dimmed gap lines, the failed step marked with why. It opens on the failed step, or the first; pick another, or move with ↑ and ↓. Esc goes back to where you opened it from. From a [Replay's](#a-replays-report) or a [recheck's](#a-rechecks-report) page, *Open the full test details* opens its own test the same way, and Back returns to that page.

The step's evidence is on the right, one section per kind, each with a line that says what it holds; they open and close together with *Open all* and *Close all*, and stay as you left them from step to step. The first are the coach's See it tabs, the same parts with the same names, in the same order *(unreleased, [#1083](https://github.com/parttio/unified-testing-tool/issues/1083))*:

- **The page at step N: screenshot**, with the step's component outlined, or on Browserless **The page at step N: component tree**, with it marked, foldable, with its location. On the failed step, the page when it failed. A step a video shows has none.
- **What the test could find at step N:** the Findable View, when the step kept one; on the failed step, the failure's, the names the failure is about marked.
- **What step N changed:** its [View Changes](#what-each-action-changed), ten at most, then how many more, with its status (`⚠ Partly asserted (1/3)`), the changes no assertion reads marked, each with the suggested assertion, a copy button and the line to put it after.
- **Video:** the [Video Walkthrough](video-walkthrough.md), the coach's player, which follows the step picked and picks the step it plays; without one, the line that records it.

Then what only Test details has, when the step has them: **Findings**, **Logs**, **On `<Testing Tool>`** (how the same step went in the run compared with) and **Network requests**.

*Replay before step N*, under the step's heading, is the coach's: opened from disk, it copies the [Replay line](../spec/12-readable-tests.md#the-replay-line), the build command that runs the scenario again and holds it before that step; served by the [Review Server](#the-review-server), it starts the Replay and holds it live under it, as See it does *(unreleased, [#1083](https://github.com/parttio/unified-testing-tool/issues/1083))*. Passing scenarios have one too; Backend Steps have one as well, User Task headings and the User Steps inside a Backend Step don't.

The address says where you are (`report.html#scenario=EditEmailTest/changesTheEmail/&step=3`), so the browser's back button works and a link to a step can be shared along with the evidence.

**Runs compared** *(unreleased, [#1035](https://github.com/parttio/unified-testing-tool/issues/1035))*. `CompareRuns`, which compares runs after they ended ([in CI](ci-setup.md#comparing-the-testing-tools-runs), or a [Parity Check](parity-check.md)), writes the same page into its `--out` directory, for all the runs at once. The left side lists each run with its counts and commit, the reference first; the lists hold every scenario of every run, each marked with its Testing Tool (and its Viewport). *(#1057)* It opens on the runs' To-dos, as a run's report does (above), with the comparison's own `summary.json` beside it: each Testing Tool's differences with the reference, or its Parity Check's, are To-dos, and each comparison's counts, or the Parity Check's verdict, a line under the headline. Under **Compare**, the Viewports of a Testing Tool run at several Viewports are a table of tests × Viewports ([above](#the-compare-page)), whose cell opens the test at that size with **At each Viewport**: that size against the widest, point by point, with both screenshots, the components a size hides on purpose, and links to the run at each size. A scenario opens as in a run's report, its files read from its run's directory, so keep the runs' evidence next to the comparison.

*(unreleased)* Under a scenario's steps, on the left, **Run again with** copies the build command that runs the scenario again with evidence it doesn't have yet: a [Video Walkthrough](video-walkthrough.md), a [snapshot per User Step](#what-the-page-looked-like-at-each-step) or Playwright's trace. Pick one and press its copy button. The line is the scenario's Replay line without its Replay settings, so it holds nothing, with the evidence's setting added. A video or a trace runs on Playwright, so a scenario that ran on Selenium or Browserless gets `-Dvaadin.testing.tool=playwright` and loses its browser setting, and the report says what happened there may not happen again. A parameterized test runs every invocation: only a Replay picks one.

## The Review Server

*(unreleased, [#1044](https://github.com/parttio/unified-testing-tool/issues/1044))* `report.html` opened from disk can run nothing. Run in the module whose tests ran, the goal `unified:review` serves the same page from the **Review Server** on `127.0.0.1`, and runs the run's own build lines in the project ([ADR 0040](../adr/0040-a-review-server-started-by-a-build-goal-runs-only-the-runs-own-build-lines.md)):

```bash
mvn org.vaadin.addons:unified-test-maven-plugin:<version>:review
```

Once the plugin is in your `pom.xml`, `mvn unified:review` is enough:

```xml
<plugin>
    <groupId>org.vaadin.addons</groupId>
    <artifactId>unified-test-maven-plugin</artifactId>
    <version><!-- the Unified API's version --></version>
</plugin>
```

**On Gradle** *(unreleased, [#1052](https://github.com/parttio/unified-testing-tool/issues/1052))*, the task `unifiedReview` does the same, from the plugin `org.vaadin.addons.unified`. Gradle has no form that works without declaring the plugin, so add it to `build.gradle` first, in the project whose tests ran, and Maven Central to `settings.gradle`:

```groovy
// build.gradle
plugins {
    id 'org.vaadin.addons.unified' version '<the Unified API's version>'
}

// settings.gradle
pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}
```

```bash
./gradlew unifiedReview
```

The plugin also gives every test task the `vaadin.testing.*` settings of the Gradle command line, so the Replay lines, and the jobs below, work without the [`build.gradle` snippet](ci-setup.md#replaying-a-ci-failure). The task takes the same settings as `-D` or `-P` (`-Dunified.from=…`, `-Punified.port=8123`), and keeps its files in `build/unified-review/` instead of `target/unified-review/`. The last run is the newest of the project's test tasks' evidence directories: each task's `vaadin.testing.evidence-dir`, else `target/surefire-reports/unified-evidence`, where the Unified API writes it on Gradle too. Run `./gradlew :app:unifiedReview` in a build of several projects; at the root, each project with the plugin and a run is reviewed in turn.

It reviews the module's last run, `target/surefire-reports/unified-evidence` or the Failsafe one, whichever is newer. `-Dunified.from` names another run: a GitHub Actions run's URL, an evidence artifact's zip, or a directory *(unreleased, [#1045](https://github.com/parttio/unified-testing-tool/issues/1045))*. That is how you fix a CI failure locally: run the line the failed run printed at your project's root, as [Reviewing a CI run in your checkout](ci-setup.md#reviewing-a-ci-run-in-your-checkout) says. It prints the page's address, opens it in your browser (`-Dunified.open=false` doesn't), and keeps the terminal until Ctrl-C, or 30 minutes with no page open and no job running (`-Dunified.idleMinutes`). The server is your project's own `unified-test-api`, at the version the run used.

Each action is built from the run's own data, never from a command the page sends:

| Action | What it runs |
|---|---|
| `recheck` | the scenario's [Replay line](../spec/12-readable-tests.md#the-replay-line), held nowhere |
| `video` | its line for a [Video Walkthrough](video-walkthrough.md), on Playwright, when it has none |
| `replay` | its Replay line, held before the step chosen |
| `apply` | [`ApplyDidYouMean`](#applying-it), over the chosen scenarios' failures only |
| `recheck-all` | every test of the module, with the run's settings |
| `apply-patch` | a patch from `target/unified-review/diagnoses/`, or the option of a [Test Diagnosis](#a-test-diagnosis) you picked, `git apply --check` first, then `git apply` *(unreleased, [#1047](https://github.com/parttio/unified-testing-tool/issues/1047))* |

The server adds only `-Dvaadin.testing.evidence-dir`, and runs `mvn` as your project's `mvnw` when it has one, and `./gradlew` as its `gradlew` (else the `gradle` on your `PATH`). `apply` runs the OpenRewrite recipe with Maven, so it is refused for a Gradle run. One job runs at a time, since two builds in one module write the same `target/`; another waits, and says what for. Each job writes into its own directory, `target/unified-review/session/<n>-<action>-<test>/`: its evidence, its report, and the build's output in `build.log`.

**The page, served** *(unreleased, [#1047](https://github.com/parttio/unified-testing-tool/issues/1047))*. Each button of a To-do runs its line as a job, and its progress and result show under it: *Queued*, and what for; then the build's last lines while it runs; then what it did, with its report and `build.log`.

- **See it:** *Record a video* runs the test again with a video, and it plays in the Video tab, its steps as chapters. *Replay before step N* starts the Replay, and See it holds it live: where the test is held, the step's code, *Run step N*, *Describe the page*, a lookup to try, *Resume* and *End Replay*, each answer under them. The application waits in its own browser window, as in any [Replay](../spec/12-readable-tests.md#the-replay-line), and the console page opens beside it. *Open the full console* opens that Replay's own console page in a new window of your browser, for what the panel doesn't have: editing and running the held step, Simulate, Did you mean, Page now with Pick in browser, Run to here, Take over and the Conversation. It isn't embedded or passed through the server: the server reads the Replay's port and token from its `console.json` and sends your browser there. What you send from the panel shows in the console page's Conversation as your own lines, marked *from the report*, so both tell one story *(unreleased, [#1068](https://github.com/parttio/unified-testing-tool/issues/1068))*.
- **Fix:** *Apply the suggested change* runs `ApplyDidYouMean` for this To-do's tests, once you pick that option. Nothing is applied before your click, and nothing is committed: review it with `git diff`. Where the run offers no decision, *Ask your AI Agent* asks for a [Test Diagnosis](#a-test-diagnosis).
- **Recheck:** *Recheck now* runs the To-do's tests again. A test that passes after a change turns the To-do green, and the To do list moves it under *Done in this session*, with its history. One that passes with nothing changed is marked flaky, not fixed, and stays.
  - A test that already passes can't be fixed by passing *(unreleased, [#1068](https://github.com/parttio/unified-testing-tool/issues/1068))*. A test that may prove nothing (*A step changes nothing: click button “Save”*) or Unnamed Controls (*2 controls have no name, on Checkout*) is fixed when each of its tests passes and the recheck's own evidence no longer has the To-do, after a change: add the assertion on what Save changed, or name the icon buttons, then Recheck. A recheck whose evidence still has it says so, and one where it is gone with nothing changed says *not fixed*: neither moves.
  - A *change* is any change to the working tree since the evidence that last had the To-do, or since the failure: a file the test doesn't use counts too. So a flaky test rechecked after an unrelated edit counts as fixed; its history names the file that changed (*passes after a change to `README.md`*), so read it before you commit.
  - A comparison's To-do (another Testing Tool) or a Viewport's never moves: its recheck runs both, which the server doesn't yet, and the coach says so.
- **Recheck everything**, on the To do list, runs every test of the module, and says how many pass and which fail anew.

A change you make in your IDE counts as any other: Recheck sees it. The server also applies a patch on a click (`apply-patch`), after `git apply --check`: a Test Diagnosis's option. A job's evidence is served from the session, under `/session/`, and a held Replay's endpoint is reached through the server, so the page talks to one address.

<a id="a-rechecks-report"></a>**A recheck's report** *(unreleased, [#1085](https://github.com/parttio/unified-testing-tool/issues/1085))*, *its report* under a recheck's result, is a page of the To-do it rechecked, in the shell of the run the review started from: `To do › 1. Fix a failing test › Recheck 2, 18:03`, with **← Back to the to-do** to its coach at Recheck. Its verdict says **✓ Passes. To-do 1 is done.** with **Next to-do →**, or *✘ Still fails at step 3*, or that it passes with nothing changed (flaky, not fixed); with its Testing Tool, when, its steps and the code it ran on: the commit and the files changed. **Tried on this to-do** lists every Replay and recheck of that To-do in the session, in the order they ran, each opening its own page. Then its steps, each with how it ended against the run, and **What changed since the run** (its history line, and step by step), **The page at step N: screenshot** and **Video**. A Replay run from a To-do is the same kind of page, its report under the Replay's result. Both read `session.js`, which the server writes beside `session.json`, so they work opened from disk too.

**The Review Session** *(unreleased, [#1046](https://github.com/parttio/unified-testing-tool/issues/1046))*. The run the review started from is never written to; each job's evidence is layered over it. A test's result is its latest job's, and its history says how it got there:

```
failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to `ProfileViewTest.java`
```

Each job records the working tree when it started: the commit, and each file that differs from it, tracked or not, with a fingerprint of its content. That is how the history knows what changed between two jobs. A recheck that passes with nothing changed since the failure says *passes now, with nothing changed*: the test is flaky, not fixed. A test that passed and fails in *Recheck everything* after your change is *a new failure*: the fix broke it. Recheck everything last; it is the run you commit with.

The session is `target/unified-review/session/session.json`, written after every change: the run it started from, each job (its command, tests, results, the To-dos its own evidence has, and working tree), each test's result and history, and what the rechecks tell of each of the run's To-dos (`todos`: its place, kind, title and `state`, `fixed`, `flaky` or `still`). An AI Agent reads it as it reads `summary.json`. Stop the review and start it again, and it carries on where it was; a job it left running is marked as an error. `mvn clean` ends it.

Only a page with the server's token is answered: the address the goal prints carries it, and `target/unified-review/server.json` (`build/unified-review/server.json` on Gradle), readable by you only, holds it for an AI Agent. A request whose `Host` isn't `127.0.0.1:<port>` is refused.

### A Test Diagnosis

*(unreleased, [#1048](https://github.com/parttio/unified-testing-tool/issues/1048))* The run shows *what* happened, not *what to change*. Where it offers no decision of its own, Fix has *Ask your AI Agent*: a **Test Diagnosis** is your AI Agent's account of why the test fails or proves nothing, read from the test's code, the application's and this evidence, ending in a question for you. The server never starts an AI Agent: you hand the request to the session you already have open, in your IDE or your terminal, and nothing is billed beyond what that session uses ([ADR 0040](../adr/0040-a-review-server-started-by-a-build-goal-runs-only-the-runs-own-build-lines.md)).

1. *Ask your AI Agent* writes a request, `target/unified-review/requests/<n>.md`: the test, its evidence files, its history in this session, and the task: find the cause, change no file, and write the answer in a fixed format. The page shows one line to paste, and copies it:
   ```
   Run the Test Diagnosis in target/unified-review/requests/1.md
   ```
2. Your AI Agent answers in `target/unified-review/diagnoses/<test>.json`. The page shows it as soon as the file is written, marked as the AI Agent's, never as the run's: the finding, the files it read, its question, and the options. Pick one to read its note. An option with a change shows the change, and *Apply this change* applies it to the working tree, after `git apply --check`; nothing before your click, and nothing committed. Then Recheck.
3. The request asks the AI Agent to change nothing. The server records the working tree when the request is written and again when the answer arrives; a file changed in between is listed beside the answer, with its diff.

An answer not in the format is shown as its text, with no options: ask again, or read it as you would any reply. The skill `diagnose-unified-ui-tests`, which every Migration Recipe installs beside `write-unified-ui-tests` ([For agents](for-agents.md#a-test-diagnosis)), tells an AI Agent how to answer one, but the request is enough on its own, for any AI Agent that reads files. Opened from disk, *Ask your AI Agent* copies a request to paste instead, and the answer stays in your AI Agent's session. The format is in [spec 12](../spec/12-readable-tests.md#reports).

## The run as data

Next to `summary.md`, the Unified API writes `<evidence dir>/summary.json`: the same run for a program to read. An agent that has run the tests, or a CI step that posts a comment, reads the verdict from one file instead of parsing Markdown or walking the evidence directory.

```json
{
  "schemaVersion": 1,
  "tool": "browserless",
  "status": "failed",
  "startedAt": "2026-11-16T10:00:01Z",
  "durationMs": 4120,
  "passed": 2,
  "failed": 1,
  "skipped": 0,
  "changedSince": "origin/main",
  "scenarios": [
    {
      "testClass": "com.vaadin.testing.unified.demo.EditEmailTest",
      "testMethod": "changesTheEmail",
      "displayName": "Changing a person's email updates the grid",
      "status": "failed",
      "startedAt": "2026-11-16T10:00:01Z",
      "durationMs": 310,
      "evidenceDir": "EditEmailTest/changesTheEmail/",
      "userSteps": "EditEmailTest/changesTheEmail/user-steps.json",
      "change": "new",
      "failedStep": "fill text field “E-mail” with “alan@bletchley.uk”",
      "failure": { "type": "com.vaadin.testing.unified.UnifiedAssertionError", "…": "…" },
      "evidence": ["EditEmailTest/changesTheEmail/failure.tree.txt", "EditEmailTest/changesTheEmail/failure.view.txt"]
    }
  ]
}
```

- **The verdict:** `status` is `failed` when any scenario failed. The counts are those of the summary's header.
- **The code:** `commit` is the commit the run tested, and `uncommittedChanges` a fingerprint of the uncommitted changes to tracked files, when there are any. Both are left out without git.
- **What a Replay needs to rebuild the run:** `browser` (on the run when every scenario ran in the same one, and on each scenario), `invocation` for the n-th run of a parameterized test, and `settings`, the `vaadin.testing.*` settings the run got on the command line (`-D`), which the project's own files don't show. Each `user-steps.json` has `browser`, `invocation` and `commit` too.
- **Every scenario** is listed, passed or failed, with the directory of its files. Paths are relative to the evidence directory, so they work in a downloaded CI artifact too.
- **A failed scenario** carries the text of the failed User Step, the `failure` object of its `user-steps.json` unchanged (expected, found, Near Misses, *Did you mean*, the code path, and `replay`, the Replay line), and its failure evidence.
- **A scenario that differs on another Testing Tool** says `differsOn`: the tool, its status there, where the User Steps part, and the failure from there.
- **A passing scenario without a check** says `unchecked` (`all` or `end`) and lists the User Steps nothing checks; `escapeHatch` says whether it used an Escape Hatch, so the summary counts it apart.
- **A scenario the pull request changed** says `new` or `changed`, the changed files it calls from, and how many User Steps were added and removed against the Base Run.

- **A Replay's own `summary.json`** (in `replay/<Class>.<method>[n]/`) has a `replay` object: the scenario (`of`), the step it was set to hold before (`heldBefore`), where it ran (`tool`, `browser`), the run it replays (`origin`: its `report`, `commit`, and `ci`), and the `verdict`. See [A Replay's report](#a-replays-report).

The User Steps themselves stay in each test's `user-steps.json`. The file is versioned (`schemaVersion`); the fields are in the spec, [`summary.json`, schema version 1](../spec/12-readable-tests.md#summaryjson-schema-version-1).

## A Replay's report

A [Replay](replay.md) writes its own report in `<evidence dir>/replay/<Class>.<method>[n]/` and never changes the run it replays. Its `report.html` opens with what it replayed, where it ran, a link back to the run, and a verdict; the build prints the same lines at its end, with the report's path:

```
Replay of EditPersonTest › renames a person, held before User Step 3 of 5
  on selenium (chrome), visible
  Original run: ../../report.html (failed at User Step 3, 2026-11-29 14:02 UTC)
  Verdict: flaky — passed on the same machine, tool and browser
  Report: /home/me/app/target/surefire-reports/unified-evidence/replay/EditPersonTest.renamesAPerson/report.html
```

A Replay of a CI failure has nothing local to link to: `Original run: CI at 3f2a9c1 (its report is in the CI run's artifacts)`.

**Its `report.html` is a page of its To-do** *(unreleased, [#1085](https://github.com/parttio/unified-testing-tool/issues/1085))*, in the shell of the run it replayed: the top bar names that run, the main menu is that run's, and the breadcrumb says where you are, `To do › 1. Fix a failing test › Replay before step 3, 14:20`, with **← Back to the to-do**, which opens the run's report on that To-do (from disk, `../../report.html`). A Replay of a test in no To-do goes back to the test; one whose run isn't on this machine (from CI) has only its own crumb. The page, top to bottom:

- **The verdict**: where it held and how it ended (*Held before step 3, then ended by you*, *…then failed at step 3*, *…then passed*, *…then taken over by you before step 4*, or *Never reached step 3*), its Testing Tool and browser, from when to when, the code it ran on (in a review, the commit and the changed files), the verdict line, and **Replay again**: served, it starts a Replay before the same step; from disk, it copies the line.
- **Steps**: the run's steps, each marked *ran*, *held before*, *held before, then ran*, *not run*, or where it failed. *Open the full test details* opens the Replay's own test.
- **What you tried on the page**: the commands, in order, with who sent them and when, and each answer when `conversation.json` kept it. Only what the Replay keeps is there: the commands that act on the test, those sent from the served report, and the AI Agent's; a lookup tried on the console page itself isn't. A Replay where nothing was tried has no such section.
- **The page when the Replay ended: screenshot** (or *component tree* on Browserless): the last moment of a Replay taken over, else its failure's screenshot, else the page after the last step it ran.
- **Video**, when it recorded one.

| Verdict | Means |
|---|---|
| `flaky` | the run failed, and the Replay passed on the same machine, Testing Tool and browser. Report it; don't patch the test |
| `passes-locally` | CI failed, and the Replay passed here. Not called flaky: CI's data, machine or timing may differ |
| `passed-elsewhere` | the run failed, and the Replay passed on another Testing Tool or browser. Not called flaky: replay on the run's own to tell |
| `fails-at-same-step` | it fails where the run failed: on another Testing Tool too, the failure is not specific to the first |
| `fails-at-other-step` | it fails, at another User Step than the run |
| `passed` | the replayed scenario had passed: the header just says how the Replay ended |
| `taken-over` *(unreleased)* | a person [took it over](replay.md#taking-over-to-explore-by-hand) and explored by hand: its report lists what they did after the steps. The test has no pass or fail of its own after it |
| `passed-with-changes` *(unreleased)* | the Replay passed only because a step was edited, retried or bypassed, or after the held page was used by hand (`the page used by hand before step 2`): `passed only with changes the test doesn't have: User Step 3 edited and retried. Not a pass of the test as it is` |

There is no verdict when the Replay was ended before the test's end (`end`, the idle timeout), or when the run it replays left no evidence here and the line names no CI run. The fields of the `replay` object are in the spec, [A Replay's report](../spec/12-readable-tests.md#a-replays-report).

## What the page looked like at each step

Two settings, both off by default, record more than the failure:

- **A snapshot per User Step**: `-Dvaadin.testing.user-steps.snapshots=true`. After every User Step the page is saved into the test's evidence directory, under `steps/`: a screenshot of the browser window (Playwright, Selenium), or the component tree (Browserless). In the HTML report each step shows it as *The page after this step*: the screenshot with the step's component outlined, or the tree with the component marked. A check marks the component it checked. On Selenium each screenshot is a round trip to the browser, so expect slower tests.
- **Playwright's trace**: `-Dvaadin.testing.playwright.trace=on-failure` (or `on`). Playwright records its trace, with a screenshot and the DOM before and after each of its actions, and the Unified API names a group in it after each User Task and User Step. The trace is kept as `trace.zip` in the test's evidence directory, for every test (`on`) or for failed ones (`on-failure`), and the HTML report links it. Open it at [trace.playwright.dev](https://trace.playwright.dev) (the file stays in your browser) or with Playwright's own viewer:

```
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.classpathScope=test \
    -Dexec.args="show-trace target/surefire-reports/unified-evidence/EditPersonTest/editsAPerson/trace.zip"
```

A trace is about 1 MB per test, a screenshot about 130 KB per step. With snapshots on, the demo's tests on Playwright took 7 minutes instead of 4 and wrote 542 screenshots (74 MB), so turn them on to look into a test rather than on every CI run. In CI, `trace=on-failure` keeps what you need to see why a test failed, but it records the trace of every test and only drops it when the test passes: on this project's demo it made the Playwright run about a fifth slower. To pay only when a test fails, run without the trace and, if tests failed, run those again with it, as this repository's CI does (`.github/workflows/tests.yml`). Values passed through `page.secret(..)` are masked in text snapshots, and Browserless trees show a password field's value as `••••`; screenshots and traces show the page as the browser drew it, where password fields show dots.

**A Replay turns all of it on for the one scenario it replays**, whatever these settings say, and adds more: the Findable View after every step (*What the test could find at step N* on each step), the network requests (`network.txt`, Playwright), the application's own log lines down to DEBUG, and every browser console message, not only the errors. It all goes into the Replay's own directory, `replay/<Class>.<method>[n]/`, and its `report.html` lists it under "Evidence of this Replay", saying what the Testing Tool couldn't record: Selenium has no trace and doesn't see the network, Browserless has no browser at all. See [What a Replay keeps](../spec/12-readable-tests.md#what-a-replay-keeps).

**To watch a test rather than read it**, record a [Video Walkthrough](video-walkthrough.md) on Playwright: `-Dvaadin.testing.video=on`. Its page plays the recording with the User Steps beside it as chapters.

## The GitHub job summary

A complete workflow, and the setup for other CI servers, is in [Running in CI](ci-setup.md).

In GitHub Actions (`GITHUB_STEP_SUMMARY` is set), `summary.md` is also appended to the job's summary page, so the reviewer reads it on the pull request's checks without downloading anything. In a pull request (`GITHUB_BASE_REF` is set) the base is `origin/<base branch>`, so the checkout needs that branch and its history:

```yaml
- uses: actions/checkout@v4
  with:
    fetch-depth: 0                 # history, to find the merge base
- name: Fetch the pull request's base branch
  if: github.event_name == 'pull_request'
  run: git fetch --no-tags origin "+refs/heads/${GITHUB_BASE_REF}:refs/remotes/origin/${GITHUB_BASE_REF}"
```

To keep every test's User Steps and failure evidence, upload the evidence directory as an artifact, also when the build passes:

```yaml
- name: Upload Unified evidence
  if: always()
  uses: actions/upload-artifact@v4
  with:
    name: unified-evidence
    path: '**/target/*-reports/unified-evidence/'
    if-no-files-found: ignore
```

## Settings

JUnit configuration parameters (`junit-platform.properties`) or system properties:

| Setting | Default |
|---|---|
| `vaadin.testing.user-steps.log` | `failed`: print the User Steps of failed tests to the CI log; `all` or `none` |
| `vaadin.testing.user-steps.github-summary` | `true`: append `summary.md` to the GitHub job summary when `GITHUB_STEP_SUMMARY` is set |
| `vaadin.testing.user-steps.changed-since` | in a pull request, `origin/$GITHUB_BASE_REF`; otherwise unset. Any git ref, such as `origin/main`, gives **Changed in this PR** locally |
| `vaadin.testing.user-steps.server-log` | `warn`: the application's warnings and errors under the User Step during which they were logged ([above](#what-the-application-logged)); `error`, or `off` |
| `vaadin.testing.user-steps.ignored-errors` | unset; one Java regex: `hasNoErrors()` doesn't count an error line it finds; the line still shows ([above](#what-the-application-logged)) |
| `vaadin.testing.findings.no-check` | *(unreleased)* `report`; `fail`: a passing scenario without a check fails ([above](#failing-on-a-finding)) |
| `vaadin.testing.findings.errors` | *(unreleased)* `report`; `fail`: a passing scenario that logged an error fails ([above](#failing-on-a-finding)) |
| `vaadin.testing.findings.unnamed` | *(unreleased)* `report`; `fail`: a passing scenario that showed an Unnamed Control fails ([below](#unnamed-controls)) |
| `vaadin.testing.user-steps.baseline-dir` | unset; the base branch's evidence directory, such as its downloaded CI artifact: **Changed in this PR** shows how each changed scenario's User Steps differ from it |
| `vaadin.testing.user-steps.compare-dir` | unset; the evidence directory of a run of the same tests on another Testing Tool: the run summary says which scenarios differ ([above](#compared-with-another-testing-tool)) |
| `vaadin.testing.user-steps.snapshots` | `false`; `true`: a snapshot of the page after every User Step, in `steps/` |
| `vaadin.testing.playwright.trace` | `off`; `on` or `on-failure`: keep Playwright's trace, grouped by User Step, as `trace.zip` |
| `vaadin.testing.evidence-dir` | `target/surefire-reports/unified-evidence` |
| `vaadin.testing.timeout` | `10s`: how long a lookup or assertion waits, the `Waited` of a failure |

To see the summary for your branch before you push:

```
mvn test -Dvaadin.testing.user-steps.changed-since=origin/main
```
