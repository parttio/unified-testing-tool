# 12. Readable tests and reports

Decided on the map [Make Unified UI Tests read like what the user does](https://github.com/parttio/unified-testing-tool/issues/193); lookups in [ADR 0007](../adr/0007-wrappers-carry-their-filters.md). Terms: **User Step**, **User Task** and **Near Miss** in [GLOSSARY.md](../../GLOSSARY.md). Research in [`docs/research/`](../../docs/research/).

Unified UI Tests are mostly written by AI agents. They are read, in this order, by the reviewer of the diff, by whoever reads a failure (in CI or in an agent's conversation), by the developer who maintains them, and by non-developers. This chapter makes the test code read as the scenario, and lets every run report what the user did in user terms.

Three rules shape it:

- **One obvious way per intent.** Each common intent has one canonical form. A longer form exists only for what the short one can't express.
- **More API is not better.** Readability comes from the structure of the test code and from the reports, not from extra lookup forms or verbs.
- **Java only.** No Gherkin and no external DSL ([BDD research](../../docs/research/bdd-for-unified-ui-tests.md)). The guide may mention JGiven as an option.

## Lookups

[ADR 0007](../adr/0007-wrappers-carry-their-filters.md) replaces the query-and-terminal shape of [4. Locating](04-locating.md):

```java
page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");
assertThat(users.row().withCellTextContaining("Email", "user11")).hasCount(11);
```

| Rule | Detail |
|---|---|
| The Wrapper is the query | `find(UnifiedX.class)` returns the Wrapper. Filters are Wrapper methods, specific to its type (ADR 0001), declared as mixins (`LabelFilter<UnifiedTextField>`). There is no query type and no `single()`. |
| Immutable | A filter returns a new Wrapper and never changes the one it was called on. |
| Exactly one, on every use | Every action, read and assertion finds the component again and waits up to the timeout for exactly one match. 0 or several matches fail with Near Misses (see [Failures](#failures)). A Wrapper never holds a component instance. |
| Checks are assertions | `assertThat(x).exists()`, `.doesNotExist()`, `.hasCount(n)`, which retry like every assertion. There is no boolean `exists()`. |
| `all()` | Only to loop over matches. It returns lazy Wrappers by position. |
| Grid rows | `grid.row().withCellText("Name", "Alan Turing")`, `grid.row(n)`. Row actions are Wrapper actions and get Auto-Wait. |
| `findComponent(X.class)` | Returns a lazy `UnifiedGenericComponent` with the shared filters. |

## Structuring a scenario

A Unified UI Test is plain JUnit. The Unified API does not impose a structure. The guide recommends this one:

| Element | Purpose | Reaches the reports |
|---|---|---|
| `@DisplayName("…")` or `@DisplayNameGeneration` | the scenario in one sentence | yes, as the scenario name |
| `// given`, `// when`, `// then` comments | the shape of the scenario, for the reviewer of the diff | no |
| **User Task**: a method whose body is one `page.step("…", () -> …)` | one named piece of user work, named after what the user does ("Edit Alan Turing") | yes, as a heading over its User Steps |
| Lean page object (optional) | the lookups of one view, as methods returning Wrappers. No actions, no assertions | no |

Where User Tasks live: a private method in the test class, until a second test class needs it. It then moves to a `…Tasks` class of static methods that take the `UnifiedPage` (`PeopleTasks.editPerson(page, …)`). Page objects are optional and hold structure only. TestBench page objects migrated by the Migration Recipes keep working: their lookup methods are structure, and their action methods are User Tasks in all but name ([page objects research](../../docs/research/page-objects-and-tasks.md)).

```java
@Test
@DisplayName("Editing a person in the dialog updates the grid")
void editsAPersonInTheDialog(UnifiedPage page) {
    // given
    page.navigate(PeopleView.class);

    // when
    editPerson(page, "Alan Turing", "Alan M. Turing", "alan@bletchley.uk", "Admin");

    // then
    assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");
    assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Alan M. Turing"))
            .hasCellText("Email", "alan@bletchley.uk")
            .hasCellText("Role", "Admin");
}

private static void editPerson(UnifiedPage page, String name, String newName, String email, String role) {
    page.step("Edit " + name, () -> {
        page.find(UnifiedGrid.class).row().withCellText("Name", name).click();
        UnifiedDialog dialog = page.find(UnifiedDialog.class).withHeaderTitle("Edit person");
        dialog.find(UnifiedTextField.class).withLabel("Name").setValue(newName);
        dialog.find(UnifiedTextField.class).withLabel("Email").setValue(email);
        dialog.find(UnifiedComboBox.class).withLabel("Role").selectItem(role);
        dialog.find(UnifiedButton.class).withText("Save").click();
    });
}
```

## `page.step(..)`

```java
void step(String name, Runnable userSteps);   // on UnifiedPage
```

- **On the page, not static.** It needs no static import and doesn't clash with `Allure.step`. It records into the test's run, so it works across `openWindow`, `openAsUser` and `openNewSession`.
- **`Runnable` only.** Wrappers are lazy, so a test declares them before the step and uses them inside and after it.
- **Nesting:** steps nest without limit. Reports indent them, and a failure names the chain (`In step  Edit Alan Turing › …`).
- **Failure location:** a failure inside a step points first at the line that called the step, then at the line inside it.
- **Naming:** step names describe user work. They are not given/when/then keywords.

## User Steps

Every Wrapper action and every retrying assertion records one User Step, on every Testing Tool, whether or not the test uses `page.step(..)`.

**Wording:** `<verb> <component kind> “<name>” [with “<value>”] [in <scope>]`

- **Verbs** come from a fixed table. Assertions read **see** or **see no**.

  | Verb | Wrapper actions |
  |---|---|
  | open | `navigate`; the root route reads `open “/”` ([3. Navigation](03-navigation.md)) |
  | click, double-click | `click`, `doubleClick` |
  | fill, clear | `setValue`, `clear` |
  | choose | `selectItem` on single-select fields |
  | check, uncheck | `setChecked` |
  | select, deselect | selection in grids and multi-select fields |
  | sort, expand, upload, press | `sort`, `toggleDetails`/`expand`, `upload`, `pressKey` |
  | confirm, reject, cancel | a confirm dialog's answer, named without its kind: `confirm “Delete order?”`, by the dialog's header, else its message |
  | sign in | `UnifiedLogin.login(..)`: `sign in as “barista@vaadin.com” in login`, naming the user and never the password; `forgotPassword()` reads `press “Forgot password” in login` |
  | see / see no | retrying assertions, `doesNotExist` |
- **Component kind:** the Wrapper type in plain words (`UnifiedComboBox` → “combo box”).
- **Name:** the main filter (label, text or accessible name). Other filters go in brackets: `(test id “billing”)`.
- **Scope** names the container: `in dialog “Edit person”`.
- **Add-on Wrappers** get their kind from the class name and a default verb per method, and can override both.
- **Secret values:** values typed into a password field are always shown as `••••`, and so are a check's expected values for its value. Its label, error message, helper text, element text and CSS values are the application's and show as they are: `see password field “Password” with error message “need 6 or more chars”` ([#944](https://github.com/parttio/unified-testing-tool/issues/944), [#1016](https://github.com/parttio/unified-testing-tool/issues/1016)) *(unreleased)*. A key pressed on it shows as it is when it types no character, `press “Enter” on password field “Password”`, and as `••••` when it types one, `a` or `Shift+A`, in its step and its failure ([#991](https://github.com/parttio/unified-testing-tool/issues/991)) *(unreleased)*. A test can mark other values as secret with `page.secret(..)`. Values longer than 80 characters are cut with `…`. A value marked secret is masked at every occurrence, even inside a longer word, except in the name of the scenario the author wrote (`@DisplayName`, or the method's name). A parameterized or repeated invocation's name is built from the test's arguments, so it is masked ([ADR 0014](../adr/0014-secrets-are-masked-as-substrings-except-the-login-user-name-and-display-name.md)). A login's password is hidden where it would be written, like a password field's value: its User Step names the user only. It is not a secret value, so other texts are not searched for it: `login("admin", "admin")` reads `sign in as “admin” in login` ([ADR 0025](../adr/0025-a-login-password-is-hidden-where-it-is-written-not-searched-for.md)).
- **Calls the recorder can't see** (Escape Hatch, opaque `where(..)`/`waitUntil(..)`) appear as one gap line, `… 3 calls outside the Unified API (Escape Hatch)`. They are never silently left out. Plain JUnit assertions are not recorded: no User Step and no gap line.
- **Backend Steps.** `page.backendStep("order is stored", () -> ..)` runs the test's own work outside the UI (the database, a file, a mail) once, and records it as one line, `backend: order is stored`, numbered like a User Task's heading, with the User Steps called inside it under it. It is no User Step: it has no verb and doesn't count in `stepCount`. If the work throws, the Backend Step fails with the error, and its line is marked `✘` unless a User Step inside it failed ([ADR 0024](../adr/0024-a-check-outside-the-ui-is-a-backend-step.md)).

## Reports

Recording is always on (in memory). One Testing Tool per run, named in every header.

| Output | Where | When | For |
|---|---|---|---|
| CI log | stdout | failed tests by default | whoever reads CI |
| `user-steps.txt` | evidence directory, per test | every test | agents, people |
| `user-steps.json` | evidence directory, per test | every test | the later outputs and tools. Versioned: `"schemaVersion": 1` |
| `summary.md` | evidence directory, per run | every run | the reviewer |
| `report.html` | evidence directory, per run | every run | the reviewer, in a browser |
| `summary.json` | evidence directory, per run | every run | agents and CI tooling. Versioned: `"schemaVersion": 1` |
| GitHub job summary | `summary.md` appended when `GITHUB_STEP_SUMMARY` is set | every run in GitHub Actions | the reviewer |

**`summary.md`**, in order:

1. **Header:** Testing Tool and counts.
2. **Changed in this PR:** scenarios with any User Step or User Task called from a file changed against the base branch (`GITHUB_BASE_REF`, or `vaadin.testing.user-steps.changed-since`), marked new or changed. A change in a shared `…Tasks` class marks every scenario using it. A new scenario's steps are unfolded. A changed one says why it is listed (`Called from changed files: <file> (<methods>)`, each changed file it calls from with the methods calling from it, in call order), then its steps diffed against the Base Run when there is one, else unfolded. Left out outside a PR.
3. **Failed scenarios:** `@DisplayName`, the failed User Step, Near Misses, evidence path, and the Replay line in a `shell` block (GitHub gives it a copy button). See [The Replay line](#the-replay-line).
4. **Compared with `<Testing Tool>`**: with `vaadin.testing.user-steps.compare-dir` set, this run against a run of the same tests on another Testing Tool: how many scenarios ran on both, then each scenario that differs. One that passes on one Testing Tool and fails on the other comes first, with the failed side's error; then those that end alike and take different User Steps. Each says where its steps part. At most ten are listed, then a count. One section per other Testing Tool found.
5. **Scenarios without a check**: the passing scenarios that end on User Steps nothing checks, one line each: `no check`, or `no check after:` and the steps after the last check (three, then a count). At most ten are listed, then a count. Escape Hatch scenarios among them (below) are not listed: one line after the list counts them, `<n> more used the Escape Hatch and end on User Steps the report sees no check for:` and the first three display names (then `…`), and says their checks may be assertions the report can't see: checks of the UI move to `assertThat(..)`, the others are declared with `page.backendStep(..)`. It names no Migration Markers, which the run can't see. With no other scenario listed, the section is that line alone, worded `<n> passing scenarios used the Escape Hatch and end …`. Left out when there is neither.

Passing scenarios count in the header only, unless they are under "Changed in this PR" or "Scenarios without a check": a list of every passing scenario is long to scroll past on the job summary, and each one's User Steps are in its `user-steps.txt`. Skipped scenarios count in the header only too: tests that ended `aborted`, and Unified UI Tests the run skipped without running (disabled, or lacking a Capability).

How `summary.md` is made:

- **Where and when.** `<vaadin.testing.evidence-dir>/summary.md`, written when the JUnit Platform has run the test plan (a `TestExecutionListener` registered through `META-INF/services`). A run without Unified UI Tests writes none. Tests that launch other tests through the JUnit launcher don't write one.
- **Which files.** The `user-steps.json` under the evidence directory whose `startedAt` is not before the run's start: the Maven JVM that started the Surefire forks, else the test JVM. Each fork rewrites the summary when it ends, from the files of all forks, so the last one writes the whole run.
- **Changed files.** `git diff --name-status --no-renames <merge base of the ref and HEAD>` plus untracked files, run in the project's directory. In CI that equals `git diff <ref>...HEAD`; locally, uncommitted changes count too. Without git, or with an unknown ref, the section is left out and one line is logged.
- **Matching.** A call site matches a changed file whose path ends with `<package as directories>/<callSite.file>` (the outermost class's name plus `.java` when `file` is missing). A change anywhere in a file marks every scenario calling from it.
- **New or changed.** New when the test class's file was added (renamed files count as added), or when that file at the merge base has no `<test method>(`. Otherwise changed.
- **Diff against the Base Run.** With `vaadin.testing.user-steps.baseline-dir` set, every `user-steps.json` under that directory, at any depth, whose `tool` is this run's. A changed scenario matches the Base Run's scenario with the same test class and evidence directory (`<class>/<method>[n]`), else the only one of the test class with the same display name. Its steps are compared as lines without indices (an added step renumbers the ones after it): each User Step, Backend Step and gap as its window and text, each step group as its name, indented by depth. A longest-common-subsequence diff, removed lines before the added ones, shown in full as a `diff` block headed `User Steps +<added> −<removed> against the base run`. Same steps: `same User Steps as the base run`, without the block. Not matched: `not in the base run`, steps unfolded. No `user-steps.json` for the tool, or no directory: one line, `No base run found to compare their User Steps with.`, and steps unfolded. Steps' status, durations and call sites are not compared. In this project's CI the Base Run is the evidence artifact of the base branch's last finished push run of the workflow (`scripts/download-base-user-steps.sh`).
- **Compared with another Testing Tool****.** Every `user-steps.json` under `vaadin.testing.user-steps.compare-dir`, at any depth, whose `tool` is not this run's; several tools give one section each, in alphabetical order. A scenario matches as for the Base Run (test class and evidence directory, else the only one of the class with the same display name). Aborted scenarios count as not run. Two matched scenarios differ when one failed and the other didn't, or when their steps, compared as lines without indices as for the Base Run, are not the same (`open “”`, the root route as files written before it read `open “/”` have it, is the same line as `open “/”`); the steps part at the first line that differs, counted from 1, or where one side ends. Durations, call sites and reads are not compared. **Same code:** each run writes into its `summary.json` the commit it tested (`git rev-parse HEAD`) and, when tracked files have uncommitted changes, a fingerprint of them (the first 12 hex digits of the SHA-256 of `git diff HEAD`). The other run's are read from every `summary.json` under the directory whose `tool` is that Testing Tool's. The section says `Both runs are of commit <7 digits>` when commit and fingerprint are equal; `Not the same code`, with what each run is of, when they differ or when that tool's files name several; and that it is not known when either side names no commit (no git, or evidence written by an earlier version). The comparison is made all the same. Untracked files are not in the fingerprint. No run of another Testing Tool in the directory: one line is logged and the section is left out. Reported only: it fails no test.
- **Parity Check****.** When one of the runs compared, by `compare-dir` or `CompareRuns`, is a `vaadin8` run, it is the reference, ahead of Browserless, and the section is titled `Parity Check: <Testing Tool> (migrated app) compared with Vaadin 8` ([ADR 0035](../adr/0035-a-parity-check-is-reported-against-the-vaadin-8-run.md)). It counts only the scenarios whose `parityCheck` is true and opens with a verdict line, `Parity: <n> of <m> scenarios pass on both apps; <a> fail on the migrated app only; <b> fail on Vaadin 8 only`. Failures come by side: on the migrated app only (regressions), then on both, then on Vaadin 8 only, where a "not supported on Vaadin 8" failure is labelled as such; then the scenarios that take different User Steps. A failure on the migrated app only gets a Migration Constraint hint from how it failed: a name or text lookup with a Near Miss, the constraint that keeps visible texts with its "Did you mean"; `withId`, ids; `hasPath`, paths up to the conversion; `withClassName("v-label")`, Labels keep `v-label`; found under another type, the type table; `withAccessibleName` on a control that had a stand-in name on Vaadin 8, the `aria-label` constraint (ADR 0034), with the old tooltip's text, image's alt text or Name Map name: the Vaadin 8 run's User Step with the failed step's `index` and the same `text` records `nameFrom`. A failure matching none gets no hint. On Vaadin 8 the reports need at least the User Steps, the failure screenshot and its Step Target; the Findable View and Near Misses there are welcome, not required, and Replay, Viewport Comparison, Layout Findings and View Diffs are not promised.
- **Compared after the runs****.** `com.vaadin.testing.unified.report.CompareRuns <evidence dir>…` makes the same comparison from evidence directories, for runs that have ended (CI jobs side by side). It reads every `user-steps.json` and `summary.json` under them, sorts the scenarios by Testing Tool, and compares each Testing Tool with the reference: Browserless when it ran, else the first by name. It prints `### Unified UI Tests · Testing Tools compared` and a `#### <Testing Tool> compared with <reference>` section each, and appends them to `GITHUB_STEP_SUMMARY` when set. It writes the comparison into `--out <dir>` (`target/runs-compared` without it) as a Unified Report, `report.html` with its `data.js` and `report/` (#1035): every scenario of every run, keyed by its directory relative to `<dir>`, where its files stay; `summary.runs` lists each run (Testing Tool, counts, commit), each scenario carries its `tool`, each `comparedWith` entry the Testing Tool it is `of`, and `viewportComparisons` the Viewport Comparisons' JSON. There is no `summary.json` of its own. The page opens on the first Compare view and prints its `file:` URL to stderr. Exit code 0 whatever the runs say; 2 when there is nothing to compare: neither two Testing Tools nor one at two Viewports.
- **Without a check****.** Read from a passed scenario's entries in order, step groups opened. A check is a User Step whose verb is `see` or `see no`. These count as one too, since a check may be behind them: a Backend Step, after the entries inside it; a failed step (a passing test that has one expected the failure); a gap whose reason is `waitUntil` or `Escape Hatch`; and a value the test read (`readsAfter` on the entry before it, or `readsBeforeFirstEntry`), which a plain assertion in the test is taken to check. A `where(..) condition` gap doesn't. The steps after the last check are unchecked; a scenario with no check at all is unchecked as a whole, also when it has no User Step. Failed and aborted scenarios are not judged. An unchecked scenario whose entries hold an `Escape Hatch` gap anywhere, step groups opened, is an **Escape Hatch scenario**: its checks may be JUnit or AssertJ assertions on what the Escape Hatch read, which the reports can't see, so it is counted apart from the others instead of listed with them. Whether a scenario is unchecked doesn't depend on it. Reported only: it fails no test.
- **GitHub job summary.** Put in a marked block, one per evidence directory and run: a later fork replaces the block an earlier one wrote.

**`report.html`**, the Unified Report, is written with `summary.json`, from it and each scenario's `user-steps.json`, as they are ([ADR 0039](../adr/0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md)). It is one page of Vaadin components that opens from a file, with no server and nothing from the network:

- `report.html` and, in `report/`, a prebuilt bundle of the Vaadin components it uses with the Aura theme, its script and its styles, copied from the Unified API's jar;
- `data.js`: `window.unifiedReport = {summary: <summary.json>, userSteps: {"<evidence dir>/": <user-steps.json>, …}}`, since a page opened from a file can't fetch;
- per scenario, `<evidence dir>/report-texts.js`: the text files its steps and failure name (trees, Findable Views, the failure's text evidence, a Replay's `network.txt`), each up to 2 MiB, by their path there, loaded when the scenario is opened. Files outside the scenario's directory are left out. Screenshots and videos stay files the page links.

What only Java works out is in `summary.json` for it: the Replay header, each comparison's lead and commit lines, the Parity Check's groups and hints, the steps diff's lines, a failure's Changed by lines, each scenario's trace and network files. The page works out the rest from the data, in the words of `summary.md` and `user-steps.txt`.

**The run** lists the scenarios in views, each with its count: Failed, Changed in this PR (with a base ref), Needs a look, Without a check (when there is one), Compared with `<Testing Tool>` or Parity Check (one per comparison), and for runs compared by `CompareRuns` a Viewports view per Viewport Comparison, these under one Compare item; Video Walkthroughs (when a test was recorded), Passed, All scenarios. It opens on the first of Changed in this PR, Failed and Needs a look that isn't empty, else on All scenarios. A view is a grid of status, scenario (its name, class, and the step a search matched), what to look at, and duration, with a search over scenario names, classes and step texts. Aborted scenarios count in the header only.

**A scenario** has a side panel: back, previous and next in the view, its name, class, duration, Viewport and browser; why it failed (Failed at, Expected and Found or the error line, Changed by, Nearby, Did you mean, the code path) or what to look at; its files (`user-steps.txt`, `user-steps.json`, `trace.zip`, the video walkthrough); a Replay's evidence, each kind the Testing Tool left out said so; then its User Steps: User Tasks as headings, gaps dimmed, the failed step marked. It opens on the failed step, else the first; ↑ and ↓ move between steps, Esc goes back.

**A step** shows its number, text, User Task, window, duration and call site, its error when it failed, *Replay before this step*, and its evidence as sections that open and close together (*Open all*, *Close all*) and stay so from step to step: the page after it (a screenshot with the Step Target's box (`highlight`) outlined, or the tree with the component the step acted on marked; on the failed step, the failure's), what it changed, Findings (Layout Findings boxed on their screenshot, Unnamed Controls), the Findable View, logs, the run compared with, the network; and first, for a test recorded on video, the [Video Walkthrough](#video-walkthrough). The page draws the box; the PNG and the page are never changed ([ADR 0010](../adr/0010-browser-screenshots-are-highlighted-by-the-report.md)). A tree shows only what the `.tree.txt` says, so its masking holds: one foldable node per component, its type, id, flags and naming attributes first, the other attributes muted.

**The Review Server** *(unreleased, #1044)*, [ADR 0040](../adr/0040-a-review-server-started-by-a-build-goal-runs-only-the-runs-own-build-lines.md). The goal `unified:review` of `unified-test-maven-plugin` (prefix `unified`) calls `com.vaadin.testing.unified.report.Review.run` of the project's own `unified-test-api`, loaded alone in a class loader of its own, else the plugin's copy. Its settings: `unified.from` (without it, the newer of the module's Surefire and Failsafe `unified-evidence`), `unified.artifact`, `unified.port` (0, a free one), `unified.idleMinutes` (30), `unified.open` (true). In a `pom` module without a run it does nothing; elsewhere without a run it fails. *(#1052)* On Gradle, the plugin `org.vaadin.addons.unified` (the jar `org.vaadin.addons:unified-test-gradle-plugin`, found by `plugins {}` through its marker `org.vaadin.addons.unified:org.vaadin.addons.unified.gradle.plugin` in Maven Central) registers the task `unifiedReview` (group `verification`), which calls `Review.run` the same way, the project's `unified-test-api` taken from its `testRuntimeClasspath`. Its settings have the same names, read from the Gradle JVM's system properties, else the project properties (`-P`), unless set on the task. Without `unified.from` it passes `--evidence`, the newest `summary.json` of the project's `Test` tasks' evidence directories (`vaadin.testing.evidence-dir` against the task's working directory, else `target/surefire-reports/unified-evidence` there) and the two Maven defaults; with none, the task fails, or logs and does nothing when another `unifiedReview` is in the task graph. `unified.from`, a path against the directory Gradle was started in, is reviewed by the task graph's first `unifiedReview` only, with `--module` the root project's directory when there are several. It passes `--review-dir`, the project's build directory's `unified-review` (`build/unified-review`), for each `target/unified-review` below. The task is untracked and not compatible with the configuration cache. The plugin also gives every `Test` task an argument provider, an input of the task, that passes the Gradle JVM's `vaadin.testing.*` system properties and `junit.jupiter.execution.timeout.mode` as `-D`, as the snippet of [Replaying a CI failure](../guide/ci-setup.md#replaying-a-ci-failure) does. *(#1045)* `unified.from` is a GitHub Actions run's URL (`https://<host>/<owner>/<repo>/actions/runs/<id>`, anything after it ignored), a `.zip`, or a directory; with it, the goal runs only in the reactor's execution root. A run's artifacts are listed with `gh api repos/<owner>/<repo>/actions/runs/<id>/artifacts` when `gh` is on `PATH`, else `GET <api>/repos/…/artifacts?per_page=100` (`https://api.github.com`, or `https://<host>/api/v3`) with `Authorization: Bearer $GITHUB_TOKEN` (or `GH_TOKEN`) when set. The unexpired ones named `unified-evidence*` are the run's evidence: one is taken; of several, `unified.artifact`, else the one picked on the terminal, else it fails listing them. It is downloaded into `target/unified-review/run-<id>/<artifact>/` with `gh run download <id> -R <owner>/<repo> -n <artifact> -D <dir>`, else from its `archive_download_url` with the token (required), the storage it redirects to fetched without it; not again once there (`.unpacked`). A zip is unpacked into `target/unified-review/<its name>/`; an entry outside it is refused. The run is the directory of the `summary.json` nearest the top (not under a `unified-review`); several at that depth fail, listing them. Started where `summary.json`'s `moduleDir` names a module (the root), the jobs run in that module when the checkout has it. When `summary.json`'s `commit` is not the checkout's `HEAD`, it prints a warning and `/api/review` carries it as `commitWarning`; it runs all the same. The server listens on `127.0.0.1` with a random 24-byte token, written with the URL, port, evidence directory and process id into `target/unified-review/server.json`, owner-only, and deleted when it ends. A request is answered only when its `Host` is exactly `127.0.0.1:<port>` and it carries the token in `?token=`, the `X-Review-Token` header or the cookie `unified_review_<port>` (set, `HttpOnly; SameSite=Strict`, from `?token=`); else 403. No CORS headers. `GET /?token=…` redirects to `/report.html`; any other `GET` serves a file of the evidence directory, nothing outside it (404), with `Cache-Control: no-store`. The API:

| Call | Answer |
|---|---|
| `GET /api/review` | `version`, `module` (relative to the project's root), `evidenceDir`, `actions`, `jobs` |
| `POST /api/jobs`, `application/json` (else 415), `{"action", "scenario" or "scenarios", "step", "patch"}` | 202 and the job; 400 when the run has no such scenario, step or line |
| `GET /api/jobs/<n>` | the job: `id`, `action`, `scenarios`, `command`, `state` (`queued`, `running`, `passed`, `failed`, `error`), `waitingFor` while queued, `queuedAt`, `startedAt`, `endedAt`, `exitCode`, `error`, `results` (each scenario's status, from the job's `summary.json`), `dir`, and the last 200 lines of `output` |
| `GET /session/<path>` | *(#1047)* a file of a job's evidence, in `target/unified-review/session/` |
| `GET /api/replay` | *(#1047)* the latest `replay` job: `state` (`none`, `queued`, `starting`, `held`, `ended`), `job`, `scenarios`, `waitingFor`, `jobState` |
| `GET /api/replay/status`, `POST /api/replay/command` `{"command"}` | *(#1047)* the held Replay endpoint's `GET /status` and `POST /command`, passed on |

The commands: `recheck`, the scenario's Replay line without `vaadin.testing.replay.*` and the JUnit timeout setting; `video`, its `runAgain` line for `video`, else that line built, refused when it has a video; `replay`, its Replay line at a step it has; `apply`, `mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run` with the recipe artifact at the server's version and a `rewrite.yml` in the job's directory whose recipe sets `ApplyDidYouMean`'s `evidenceDir` to copies of the chosen scenarios' `user-steps.json` (each needs a `suggestion`; refused for Gradle); `recheck-all`, the first Replay line without its test filter, and without the Viewport unless every scenario ran at the same one. A test command gets `-Dvaadin.testing.evidence-dir=<the job's directory>`, nothing else. It runs in the module without a shell, `mvn` as the module's or else the root's `mvnw` (`mvnw.cmd`, else `mvn.cmd`, on Windows), `./gradlew` likewise; any other program is refused. Jobs run one at a time, in `target/unified-review/session/<n>-<action>[-<scenario>]/`, the output in `build.log` after the line `$ <command>`. *(#1046)* **The Review Session**, `target/unified-review/session/session.json`, written (to a temporary file, then moved) when a job is queued, starts and ends: `schemaVersion` 1; `base`, the run the review started from (`evidenceDir`, and from its `summary.json` `commit`, `uncommittedChanges`, `runUrl`); `jobs`, each with `id`, `action`, `command`, `scenarios`, `test`, `dir` (in the session's directory), `state`, `queuedAt`, `startedAt`, `endedAt`, `exitCode`, `error`, `results`, and `workingTree` when git answers: `commit`, `uncommittedChanges` (as `summary.json`'s), and `files`, each path in the repository that `git diff --name-only HEAD` or `git ls-files --others --exclude-standard` (run at the repository's top) names, with the first 12 hex digits of its content's SHA-256, or `deleted`; and `scenarios`, the base's then any other a job ran: `evidenceDir`, `result` (the latest job's, else the base's), `history`, `line` (the history joined with ` → `), `flaky` and `newFailure` when true. `/api/review` carries `base` and `scenarios` too. The history: the base, `<failed|passed> in CI` (with `runUrl`; else `in the run`) `on <7 digits>` (with `commit`); then each job with a result for it, `<failed|passed> here`, or `fails`/`passes` for the latest, followed by what changed since the result before: `, nothing changed` (the same commit and files; against the base, the same commit and `uncommittedChanges`), ` on <7 digits>` (another commit), or ` after a change to `A.java`, `B.java` and 2 more`; `passes now, with nothing changed` (`flaky`) for a pass after a failure with nothing changed; `fails … : a new failure` (`newFailure`) for a failure in `recheck-all` after a pass; and `the build failed here before it ran` for a `recheck`, `video` or `recheck-all` job that named it and ended `failed` or `error` without its result (a Replay's verdict is its own, and a recipe runs no test). A restarted review reads `session.json` back, numbering on from its last job; a job it records as `queued` or `running` becomes `error`, `the review ended before it did`. The base's files are only read. *(#1047)* `apply-patch` takes `patch`, a `.patch` or `.diff` file of `target/unified-review/diagnoses/` (nothing outside it, no symbolic link), and optionally `scenario`; refused when a path the patch names (`diff --git`, `---`, `+++`, `rename`/`copy from`/`to`) is absolute, holds `..`, or is in `.git`, or when the project is in no git checkout (a `.git` at the root or above). The job copies the patch, read once, to `change.patch` in its directory and runs `git -C <checkout> apply --check <copy>`, then, only when it exits 0, `git -C <checkout> apply <copy>`; else it ends `failed`, `git apply --check refused the patch: nothing was changed`. Nothing is committed, staged, stashed, reset or switched. `GET /session/<path>` serves a file of `target/unified-review/session/`, as `GET` does the evidence directory's, so a job's evidence is at `/<its dir>/…`; `console.json`, `UnifiedConsole.java` and `server.json` are never served. `GET /api/replay` says what the latest `replay` job is: `state` `none`, `queued` (with `waitingFor`), `starting` (running, no `console.json` yet), `held` (running, the newest `replay/*/console.json` of its directory read: `port`, `token`), or `ended` (with `jobState`), and its `job` and `scenarios`. While it is held, `GET /api/replay/status` answers the Replay endpoint's `GET /status`, and `POST /api/replay/command`, `application/json` (else 415) `{"command": "step"}`, its `POST /command` with the command as the body, both sent to `127.0.0.1:<port>` with `X-Replay-Token` and no `X-Replay-From`: the person's, as the console page's. Their status codes and bodies are passed on; an endpoint that doesn't answer is 502. With none held, `/api/replay/status` answers `{"held": false, …}` and a command 409. **The page, served** *(#1047)*: on `http(s)` and not under `/session/`, `report.html` reads `/api/review`; when it answers with `actions`, a run's report turns its actions into jobs (`POST /api/jobs`): See it's *Record a video* (`video`) and *Replay before step N* (`replay`), Fix's *Apply the suggested change* (`apply`, over the problem's scenarios with a `suggestion`, once its option is picked), Recheck's *Recheck now* (a `recheck` per scenario), and the problems page's *Recheck everything* (`recheck-all`). Under each button, its latest job: `Queued: <waitingFor>`, running with the last 12 lines of its output, then its result in words, with its `report.html` and `build.log`. It reads `/api/review` and each running job every second until none runs, and draws the page again when one ends. A problem that fails is *Fixed, rechecked* when each of its scenarios' `result` is `passed` with a history past the base and none is `flaky`; it leaves its views for *N problems fixed in this session* with each history line; one `flaky` stays, marked *Passes now, with nothing changed: flaky, not fixed*. A `video` job's `summary.json` and the scenario's `user-steps.json` in it are read, and its `video.webm` plays in See it as the run's own does. While a `replay` job runs, See it shows the live Replay from `/api/replay/status`, read every second: where it is held, the failure, the step's code and target, *Run step N* (`step`), *Describe the page* (`describe`), *Resume*, *End Replay* (`end`), a lookup to `find`, and the last five answers. Opened from a file, nothing is fetched: each button copies its line and shows it (*Recheck everything*: the first Replay line without its test filter and Replay settings), and the page shows the line that starts the server, `mvn unified:review` (with `-Dunified.from=<runUrl>` for a run from CI), or `./gradlew unifiedReview` when the run's lines are Gradle's.

Every value is HTML-escaped. The URL's hash holds the view, the search, the scenario and the step (`#view=failed&q=save`, `#scenario=<evidence dir>&step=3`): opening a scenario adds a history entry, the rest replaces it.

**`summary.json`** is written with `summary.md`, from the same files, the same `ChangedFiles` and the same Base Run: the run as data, so an agent or a CI tool reads the verdict without parsing Markdown or walking the evidence directory. Its fields are [below](#summaryjson-schema-version-1).

### Log lines under the User Step

On by default; `vaadin.testing.user-steps.server-log` sets which of the application's lines are kept (`warn`, `error`, `off`).

- **The application's log.** The application runs in the test's JVM on every Testing Tool, so the Unified API hears what it logs: through an appender on Logback's root logger when Logback is the SLF4J backend, else through a handler on `java.util.logging`'s root logger. An application on another backend, such as Log4j 2, that doesn't send its lines to `java.util.logging` is not heard: its tests get no server lines, and nothing else changes. Logback is an optional dependency of `unified-test-api`: a project needs none for this, its own is used. Kept: warnings and errors, with the logged exception's class and the first line of its message. Not kept: lines of the Unified API's and the Testing Tools' own loggers.
- **The browser's console.** After every User Step the step's window is asked for the errors its console got since the last time (`AdapterSession.consoleErrors()`): `console.error` and uncaught exceptions, without the browser's own request for `/favicon.ico`. Playwright has them, and Selenium on Chrome (Selenium's browser log, at `SEVERE`); Firefox on Selenium has no browser log, and Browserless no console.
- **Which entry.** A line belongs to the User Step that was running when it was logged. Between steps it belongs to the entry before, whose late effect it most likely is, and before the first entry to the test. This is by time, whatever thread logged: a background job's line shows under the step during which it ran.
- **Where.** Under the entry in `user-steps.txt` (`⚠ server ERROR PersonService: Could not save Alan (IllegalStateException: no id)`), in the entry's `logs` in `user-steps.json`, and under the step in `report.html`. Masked like the rest. The first 100 lines of a test are kept. They are not part of what the Base Run diff and the comparison with another Testing Tool compare.
- **Tests running in parallel in one JVM.** A line is given to the test whose own thread logged it, and lines of other threads are dropped while more than one test listens: they can't be told apart.
- **`assertThat(page).hasNoErrors()`** fails when the test has an `ERROR` line so far, from the application or a console, and lists them. It is a User Step, `see no errors`, checked once without waiting: a logged error doesn't go away. Nothing fails a test for a logged error by itself, unless `vaadin.testing.findings.errors=fail` ([ADR 0037](../adr/0037-a-finding-fails-a-passing-test-only-by-its-own-setting.md)).
- **Ignored errors** (`vaadin.testing.user-steps.ignored-errors`): one Java regex for the run. `hasNoErrors()` doesn't count an error line in whose text, as the reports print it (`console ERROR: Failed to load resource: net::ERR_NETWORK_CHANGED`, `server ERROR PoolMonitor: …`), the regex finds a match, from the application or a console alike. The line still shows under its entry. The regex is compiled when the test starts, before its window opens; an invalid one fails the test with a message that names the setting. There is no per-call form, and HTTP responses are not checked ([ADR 0023](../adr/0023-hasnoerrors-ignores-lines-matching-one-run-wide-regex.md)).

### Evidence per User Step

Off by default; both settings below cost time and disk on every step.

- **Snapshots** (`vaadin.testing.user-steps.snapshots=true`): after each User Step, passed or failed, the step's window writes the page into `<test evidence dir>/steps/<number>`: a viewport screenshot (`.png`) in a browser, with its Step Target's box in the step's `highlight`; the component tree with its location (`.tree.txt`) on Browserless, with the Step Target marked at the end of its line (`  ← this step`). The Step Target is the component the step singled out to act on or to check, so a check marks what it checked. At most 200 per test. The step's `snapshot` field names it. A test's run starts by removing the snapshots an earlier run left. A text snapshot is masked like the reports; a Browserless tree shows a password field's value as `••••`. A snapshot that can't be taken is left out and never fails the test.
- **Playwright's trace** (`vaadin.testing.playwright.trace`: `off`, `on`, `on-failure`): the test's browser context records a trace with screenshots and DOM snapshots, each User Task and User Step a group named in its words, so Playwright's trace viewer lists the test's steps with their actions inside. It is kept as `<test evidence dir>/trace.zip` always (`on`) or when the test failed (`on-failure`), and named on the failure (`Recording: …`). Windows from `openWindow()` share it; users from `openAsUser(..)` and `openNewSession()` have browser contexts of their own and are not traced. Open it at trace.playwright.dev, or with `mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="show-trace trace.zip"`.

### What a Replay keeps

The scenario a [Replay](14-replay.md) replays keeps every kind of evidence, whatever the settings above say, in its Replay directory (`<evidence-dir>/replay/<Class>.<method>[n]/<Class>/<method>[n]/`) ([#779](https://github.com/parttio/unified-testing-tool/issues/779)). The other tests of the same run keep what their settings say.

| Evidence | Where | Testing Tools |
|---|---|---|
| A snapshot after every User Step, with its Step Target | `steps/003.png` or `steps/003.tree.txt`, the step's `snapshot` | all |
| The Findable View after every User Step | `steps/003.view.txt`, the step's `view` | all; of the test's first window |
| Playwright's trace, grouped by User Step | `trace.zip`, whether the test passed or failed | Playwright |
| The network requests of the test's browser context | `network.txt`, one line per request | Playwright |
| The application's log lines, down to DEBUG for its own packages, and the warnings of the others | under each step, in `logs`; up to 5,000 lines | all |
| Every browser console message, with its level | under each step, in `logs` | Playwright; Selenium on Chrome, whose driver gives the browser's log: the Replay's scenario gets a browser of its own that logs every level |

- **The application's packages** are those of the Findable View and the failure messages ([ADR 0018](../adr/0018-template-class-from-the-application-packages.md)): the test class's, the `@SpringBootApplication`'s, and `vaadin.testing.browserless.view-packages`. While the Replay runs, their loggers are set to DEBUG and then set back; a logger the application configures with a level of its own keeps it. Logback and `java.util.logging` both work.
- **`network.txt`** has one line per request of the test's browser context, its windows' included, in the order they started: when (from the test's start), method, status (or `FAILED` and why), the path below the Base URL (else the URL), the resource type, how long it took (`pending` when it hadn't ended as the test ended), and the User Step it started during. `+0.412s  POST   200     /?v-r=uidl&v-uiId=0  (fetch, 31 ms)  during “click button “Save””`. It is the overview a person scans and an AI Agent greps; the trace has each request in full (headers, bodies, timings) in Playwright's trace viewer. HAR was rejected: a JSON file with every body inline is hard to read without a tool and repeats what the trace has.
- **What a Testing Tool can't give it leaves out, and says so**: `replayEvidence.leftOut` in `user-steps.json`, and the list "Evidence of this Replay" of the scenario in the Replay's `report.html`, which links each kind of evidence or says why it is missing. Selenium has no trace and doesn't see the network; Browserless runs no browser, so it has no trace, no network requests and no console.
- **View Diffs** are on for the Replay's scenario whatever `vaadin.testing.view-diffs` says ([View Diffs](#view-diffs)): its files show them, and the Unified Console's `step` answers with them as `changes` ([#829](https://github.com/parttio/unified-testing-tool/issues/829)).

### Video Walkthrough

*(unreleased)* With `vaadin.testing.video=on`, each test run on Playwright records a **Video Walkthrough** ([ADR 0036](../adr/0036-a-video-walkthrough-is-recorded-on-playwright-and-annotated-by-a-player-served-like-the-replay.md), [#768](https://github.com/parttio/unified-testing-tool/issues/768)), for a person reviewing a test without its code.

- **The recording** is Playwright's `recordVideo` of the test's first window, at its Viewport, kept as `<test evidence dir>/video.webm` whether the test passed or failed. Windows from `openWindow()` and users from `openAsUser(..)` and `openNewSession()` are not recorded. The test runs at its normal speed: nothing is slowed, paused or drawn into the page.
- **What the page needs** goes into `user-steps.json`: the test's `video`, and each User Step's `video` with its start in the recording and its Step Target's box, measured when the step singles it out, before it acts, as a snapshot's `highlight` is ([Evidence per User Step](#evidence-per-user-step)). That is one more round trip per step that singles out a component, in the test's first window only.
- **On Browserless and Selenium nothing is recorded.** The test's `video` says why, with the setting to run it on Playwright, and `report.html` shows it on the scenario.
- **Played in the Unified Report** ([#1034](https://github.com/parttio/unified-testing-tool/issues/1034), [ADR 0039](../adr/0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md)), from disk: nothing is served. The report lists the recorded scenarios under *Video Walkthroughs*, and a recorded scenario's step view opens on its **Video** section: `video.webm`, the Step Target's box drawn over it and the User Step as its caption, ending with the failure on the failed step. The scenario's User Steps are its chapters: picking one seeks the video to its start, and the video picks the step it reaches, so the step's other sections (its View Changes, Assertion Status, logs) follow it. It holds on each User Step for a time the reader picks (none, 0.8, 1.5 or 3 s), plays at 1× or 0.5×; Space plays or pauses, `h` shows or hides the box. A scenario that asked for a video and has none shows why in the section.
- **After the run**, when it ran with `vaadin.testing.video=on` and a test kept a video, the JVM that wrote the run summary prints one line, `Video Walkthroughs: file://…/report.html#view=video   (open it in a browser)`. A Replay records none.

Later outputs, built from the same `user-steps.json`: living documentation per view.

### `user-steps.json`, schema version 1

One file per test, at `<vaadin.testing.evidence-dir>/<test class>/<test method>/user-steps.json`, next to `user-steps.txt`. The test class is its binary name without the package (`EditPersonTest`, `UsersTest$AsAlice`). The n-th invocation of a parameterized or repeated test adds `[n]` to the method (`savesAll[2]`). UTF-8, written for every test that injects a `UnifiedPage`, passed or failed.

A reader checks `schemaVersion` first. Version 1 only adds fields in a compatible way: readers ignore fields they don't know. Optional fields are left out when they have no value, never written as `null`.

**Test**

| Field | Type | Meaning |
|---|---|---|
| `schemaVersion` | number | `1` |
| `testClass` | string | binary name, `demo.EditPersonTest` |
| `testMethod` | string | `editsAPersonInTheDialog` |
| `displayName` | string | the scenario: `@DisplayName`, or the method name |
| `tool` | string | `browserless`, `playwright`, `selenium` or `vaadin8` |
| `parityCheck` | boolean, optional | `true` when the test carries `@ParityCheck` |
| `browser` | string, optional | in a browser, the browser the test ran in, as a failure names it: `chromium`, `firefox`, `webkit`, `chrome` |
| `invocation` | number, optional | the n-th run of a parameterized or repeated test, the `[n]` of its evidence directory |
| `commit`, `uncommittedChanges` | string, optional | the code the test ran, as in `summary.json`; left out without git |
| `viewport` | object, optional | in a browser, the Viewport the test ran at: `name` (string, empty without one), `width`, `height` (numbers, CSS pixels), `fixed` (boolean: the test declares it with `@Viewport`) |
| `status` | string | `passed`, `failed` or `aborted` (an assumption failed) |
| `startedAt` | string | ISO-8601 instant, UTC |
| `durationMs` | number | from injecting the `UnifiedPage` to the end of the test |
| `replay` | string, optional | the scenario's [Replay line](#the-replay-line), passed or failed, held before its first User Step or Backend Step; `report.html`'s copy buttons re-aim it at each step. Left out when the test was aborted or recorded no step to hold before |
| `stepCount` | number | User Steps recorded, groups, Backend Steps and gaps not counted |
| `video` | object, optional | *(unreleased)* with `vaadin.testing.video=on`: the [Video Walkthrough](#video-walkthrough)'s `file`, relative to the test's evidence directory (`video.webm`), or why there is none, `missing` (`Video Walkthrough needs Playwright: Browserless has no browser to record; run with -Dvaadin.testing.tool=playwright`). Left out when no video was asked for |
| `failure` | object, optional | only when `status` is `failed`, see below |
| `steps` | array | the entries, in order: User Steps, step groups, Backend Steps and gaps |

**`failure`**

| Field | Type | Meaning |
|---|---|---|
| `type` | string | the exception class, `java.lang.AssertionError` |
| `message` | string, optional | its message, secrets masked |
| `stepIndex`, `stepNumber` | string, number, optional | the User Step that threw it; left out when the test failed outside any User Step (a plain JUnit assertion) |
| `codePath` | array of call sites | where it happened, outermost first: the call site of each `page.step(..)` it passed through, then the failed User Step's (or the first line of the failure's stack trace outside the Unified API and the test frameworks: JUnit, opentest4j, AssertJ, Hamcrest) |
| `expected`, `found` | string, optional | a `UnifiedAssertionError`'s `Expected` and `Found` lines (see [Failures](#failures)) |
| `changedBy` | object, optional | its [Changed by](#failures): `stepIndex` and `stepNumber` of the last action that passed before the failure, `step`, the action in words (`click button “Save”`), and `viewChanges`, every View Change up to 100 as a step's `viewChanges` has them, then `viewChangesLeftOut`; an empty `viewChanges` when the action changed nothing, or only what it states itself, which `onlyStated: true` then marks (`only what it typed`, [#888](https://github.com/parttio/unified-testing-tool/issues/888)); `statedChange` as a step has it. Left out when the message has no Changed by line ([#832](https://github.com/parttio/unified-testing-tool/issues/832)) |
| `nearMisses` | array of strings, optional | its Near Misses, closest first: `text field “E-mail”`, `dialog “Help” (hidden)`; left out when there are none |
| `suggestion` | string, optional | its `Did you mean`: `find(UnifiedTextField.class).withLabel("E-mail")` |
| `highlight` | object, optional | where the failure's screenshot shows the failed step's Step Target, as a step's `highlight`; left out when no step singled out a component, and on Browserless |
| `evidence` | array of strings, optional | the failure evidence, relative to the test's evidence directory: `failure.png` (browsers) or `failure.tree.txt` (Browserless), and `failure.view.txt`; left out when none was written |
| `cause` | string, optional | the error the last attempt threw, as in the `Cause` line: `UnsupportedOperationException: …`; left out when the last attempt threw none |
| `lookup` | string, optional | with `suggestion`: the failed lookup or call in the same form, as the test asked for it: `find(UnifiedTextField.class).withLabel("Email")`. The two differ in what to change; the `ApplyDidYouMean` recipe reads both |
| `replay` | string, optional | the [Replay line](#the-replay-line): the build command that runs the scenario again and holds it before the failed step. Left out when the test recorded no User Step or Backend Step |

**Entries** (`type` tells them apart)

| Field | In | Type | Meaning |
|---|---|---|---|
| `type` | all | string | `step`, `group`, `backend` (a Backend Step) or `gap` |
| `index` | step, group, backend | string | position in the tree, `2.1`. Gaps have none |
| `number` | step | number | 1-based among all User Steps of the test, in the order they finished |
| `text` | step, backend, gap | string | the line as in `user-steps.txt`: `fill text field “Name” with “Alan M. Turing”`, `backend: order is stored` |
| `verb` | step | string | from the verb table: `open`, `click`, `fill`, `see`, `see no`, …; for add-on Wrappers their `@UserStepVerb` or method name in words |
| `kind` | step, optional | string | component kind, `combo box`; left out for page steps (`open People`) |
| `name` | step, optional | string | the main filter's value |
| `nameFrom` | step, optional | string | where the accessible name the step's lookup matched came from, when it is a stand-in the Vaadin 8 Testing Tool gave a nameless control ([ADR 0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md)): `alt`, `tooltip` or `nameMap`. Left out when the lookup matched no accessible name or one the application renders, and on every other Testing Tool |
| `filters` | step, optional | array of strings | the other filters in words, `test id “billing”`; for grid rows the conditions, `Name is “Alan Turing”` |
| `position` | step, optional | number | 1-based position from `all()` |
| `scope` | step, optional | string | the containers, innermost first, `dialog “Edit person”` |
| `values` | step, optional | array of strings | values typed, chosen or expected; masked and cut as in the text |
| `name` | group, backend | string | the `page.step(..)` or `page.backendStep(..)` name |
| `steps` | group, backend | array | its entries |
| `reason` | gap | string | `Escape Hatch`, `waitUntil` or `where(..) condition` |
| `count` | gap | number | calls in this run of gaps. For the Escape Hatch: how often it was entered (`unwrap`, `tryUnwrap`, an Escape Hatch method), not what ran inside |
| `window` | all, optional | string | the window the entry ran in, `window 2` or `user bob`; left out for the test's first window |
| `status` | all | string | `passed` or `failed`. A test that catches a failure (`assertThrows`) keeps the failed step |
| `durationMs` | step, group, backend | number | |
| `callSite` | all, optional | call site | the first stack frame outside the Unified API, its adapters, Wrapper interfaces and the JDK; for a group, the line calling `page.step(..)`; for a Backend Step, the line calling `page.backendStep(..)` |
| `error` | all, optional | string | when `failed`: exception class and first line of the message |
| `logs` | all, optional | array | the lines logged during the entry or after it, before the next one starts: `{ "source": "server", "level": "ERROR", "logger": "demo.PersonService", "message": "Could not save Alan", "error": "IllegalStateException: no id", "text": "server ERROR PersonService: Could not save Alan (IllegalStateException: no id)" }`. `source` is `server` (the application's log) or `console` (an error in the browser's console, `logger` left out); `level` is `ERROR` or `WARN`, and in a [Replay](#what-a-replay-keeps) also `INFO` and `DEBUG`, which `user-steps.txt` marks `·` instead of `⚠`; `error` is the logged exception's class and first line; `text` is the line as `user-steps.txt` shows it |
| `readsAfter` | all, optional | number | how many values the test read after this entry and before the next one, outside any User Step: a Unified Element's getter, a Wrapper's getter, a grid row's cell. For a group: after it started and before its first entry. Left out when none. The reads are listed nowhere; the count tells a scenario that reads a value after its last action from one that checks nothing |
| `edited` | step, optional | string | *(unreleased)* in a [Replay](#what-a-replay-keeps): the code the Unified Console's `run` ran in place of the test's own ([14. Replay](14-replay.md#run-and-simulate)): the step is edited. Left out when the test's own code ran |
| `retried` | step, backend, optional | boolean | *(unreleased)* in a Replay: `true` when the step ran again after it failed while held ([14. Replay](14-replay.md#when-a-step-fails)); its failed attempts are not kept. Left out otherwise |
| `bypassed` | step, backend, optional | boolean | *(unreleased)* in a Replay: `true` when the step failed while held and the Replay moved past it without running it again; the step keeps `status` `failed` and its `error`, which no longer fail the test. Left out otherwise |
| `snapshot` | step, optional | string | with `vaadin.testing.user-steps.snapshots` on: the page right after the step, relative to the test's evidence directory: `steps/003.png` (browsers) or `steps/003.tree.txt` (Browserless) |
| `view` | step, optional | string | in a [Replay](#what-a-replay-keeps): the Findable View of the test's first window right after the step, relative to the test's evidence directory: `steps/003.view.txt` |
| `highlight` | step, optional | with a screenshot: where it shows the step's Step Target, as fractions of the image (0 to 1, clipped to it), `{ "x": 0.12, "y": 0.4, "width": 0.2, "height": 0.05 }`; or why it shows none, `{ "missing": "gone" }` (no longer on the page, or not shown) or `{ "missing": "outside" }` (outside the picture). Measured when the screenshot is taken. Left out when the step singled out no component, and on Browserless |
| `video` | step, optional | object | *(unreleased)* in a recorded [Video Walkthrough](#video-walkthrough): `startMs` (number), when the step started, in milliseconds from the start of the video; `box`, where the video shows its Step Target, measured before the step acted, as a `highlight` is, in fractions of the video's frame (or `{ "missing": "gone" }`). `box` is left out when the step singled out no component, or ran in another window than the test's first, which the video doesn't record |
| `viewChanges` | step, optional | array | an action's [View Diff](#view-diffs), in order, the first 100: `{ "change": "~", "kind": "button", "name": "Save", "states": [{ "state": "disabled", "from": "disabled", "to": "enabled" }], "text": "~ button “Save”: disabled → enabled" }`. `change` is `+` (appeared), `-` (vanished) or `~` (changed); `kind` the component's kind, or `path` for a new path; `name` its name before the action (after, for one that appeared), left out without one; `states` its changed states, empty for one that appeared or vanished; `contents` (number, optional) the components counted on a container's line, or the new view's on a path's; `text` the `user-steps.txt` line and the Unified Console's `changes`. `[]` when the action changed nothing; left out for an assertion, a failed action, an action whose View Diff never ended, and with `vaadin.testing.view-diffs=off`. Masked like the rest |
| `viewChangesLeftOut` | step, optional | number | how many View Changes beyond the first 100 were dropped |
| `statedChange` | step, optional | boolean | `true` when the action changed what it states itself, such as the value `fill` typed, which `viewChanges` leaves out: an empty `viewChanges` then lists nothing, and is no `(changed nothing)` |
| `assertionStatus` | step, optional | object | an action's [Assertion Status](#assertion-status): `status` (`asserted`, `partly-asserted`, `not-asserted` or `changed-nothing`), `asserted` and `changes` (numbers), `text` (`Partly asserted (1/3)`). Each View Change no assertion reads has `noAssertion: true` in `viewChanges`, and `suggestion` (string, optional), its [suggested assertion](#suggested-assertions): `assertThat(page.find(UnifiedTextField.class).withLabel("Total")).hasValue("35")` |
| `misplacedAssertion` | step, optional | object | a Misplaced Assertion: `afterIndex` and `afterNumber`, the action that didn't change its component, `text` (`Misplaced assertion: click button “Save” didn't change it`) and `suggestion` (`move it before step 4, or assert what click button “Save” changed`) |
| `layout` | step, optional | object | what the layout checks measured during the step (`vaadin.testing.layout-checks`, or `checkLayout()`): `point` (number, from 1), `screenshot` (string, optional: `layout/003.png`), `findings` (array of `kind`: `scroll`, `clipped` or `overlap`; `text`: what it says; `box`: x, y, width, height in CSS pixels of the Viewport) ([ADR 0011](../adr/0011-responsive-testing-viewports-layout-findings-viewport-comparison.md)) |

**Call site:** `{ "file": "EditPersonTest.java", "line": 24, "className": "demo.EditPersonTest", "method": "editPerson" }`. `file` is left out without debug information; `line` is `-1` when unknown; a lambda's method is the method that declares it.

The test itself has `readsBeforeFirstEntry` (number, optional): the values read before its first entry; `logsBeforeFirstEntry` (array, optional): the lines logged before it; and `logLinesLeftOut` (number, optional): how many lines beyond the first 100 of the test (5,000 in a Replay) were dropped. The scenario a Replay replays has `replayEvidence` (object): `debugPackages`, the application's packages whose DEBUG lines it keeps, and `leftOut`, each kind of evidence the Testing Tool couldn't record (`evidence`: `trace`, `network` or `console`; `why`: in words). A passed scenario has `findings` (array, optional) when its [Assertion Statuses](#assertion-status) found something, in the order of their User Steps: `kind` (`not-asserted`, `partly-asserted`, `changed-nothing` or `misplaced-assertion`), `stepIndex` and `stepNumber` (the action, or the Misplaced Assertion's step) and `text` (`click button “Save”: Partly asserted (1/3)`, `see text field “Name” with value “Alan”: Misplaced assertion: click button “Save” didn't change it`). They are reported, never failed on.

Values typed into a password field are written as `••••`, and so is a key typing a character into it, but not its label, error message, text, CSS values or named keys, and every value passed through `page.secret(..)` is written as `••••` in every field, at every occurrence, except in a `displayName` the author wrote. A `UnifiedLogin.login(..)` password is never written, and not searched for ([Secret values](#user-steps)). Values longer than 80 characters are cut with `…`.

### `summary.json`, schema version 1

One file per run, at `<vaadin.testing.evidence-dir>/summary.json`, next to `summary.md` and made as it is (which files, changed files, the Base Run). UTF-8. Every path in it is relative to the evidence directory, so the file reads the same in a downloaded CI artifact.

**The run**

| Field | Type | Meaning |
|---|---|---|
| `schemaVersion` | number | `1` |
| `tool` | string | the Testing Tool, lower case, as in `user-steps.json` |
| `browser` | string, optional | the browser, when every scenario that names one ran in the same |
| `status` | string | `failed` when any scenario failed, else `passed` |
| `startedAt` | string, optional | when the first scenario started (UTC, ISO-8601); left out for a run whose tests were all skipped without running |
| `durationMs` | number, optional | from `startedAt` to the end of the scenario that ended last |
| `commit` | string, optional | the commit the run tested, 40 hex digits (`git rev-parse HEAD`); left out without git |
| `uncommittedChanges` | string, optional | with `commit`, when tracked files differ from it: a fingerprint of `git diff HEAD`, 12 hex digits. Two runs of the same commit with the same fingerprint tested the same tracked files |
| `runUrl` | string, optional | *(unreleased)* in GitHub Actions (`GITHUB_SERVER_URL`, `GITHUB_REPOSITORY`, `GITHUB_RUN_ID` set), the run's URL; left out in a Replay. A failed run on Maven also ends `summary.md` with `#### Review this run in your checkout` and logs the line, `mvn org.vaadin.addons:unified-test-maven-plugin:<version>:review -Dunified.from=<runUrl>`; on Gradle *(#1052)* the line is `./gradlew unifiedReview -Dunified.from=<runUrl>`, followed in `summary.md` by the `plugins { id 'org.vaadin.addons.unified' version '<version>' }` it needs. Which one is the first Replay line's program (`mvn ` or `./gradlew `); none without a Replay line |
| `moduleDir` | string, optional | *(unreleased)* with `commit`: where the module that ran is in its repository (`git rev-parse --show-prefix`, no trailing `/`), empty at the root; left out in a Replay. The Review Server finds the module of a downloaded run by it ([ADR 0040](../adr/0040-a-review-server-started-by-a-build-goal-runs-only-the-runs-own-build-lines.md)) |
| `settings` | object, optional | the `vaadin.testing.*` settings the run's JVM got as system properties (`-D`, Surefire's `systemPropertyVariables`, Gradle's `systemProperty`), by name; a Replay line carries them |
| `replay` | object, optional | only in a Replay's own `summary.json` (`<evidence-dir>/replay/<Class>.<method>[n]/`): see [A Replay's report](#a-replays-report) |
| `passed`, `failed`, `skipped` | number | the counts of `summary.md`'s header. `skipped` is the aborted scenarios plus the Unified UI Tests skipped without running, which have no entry in `scenarios` |
| `headline` | string | *(unreleased)* the run in one sentence: what fails, and how many things to fix or look at (`3 tests fail. 5 things to fix, most important first.`); left out of a Replay's own `summary.json` ([#1049](https://github.com/parttio/unified-testing-tool/issues/1049)) |
| `problems` | array, optional | *(unreleased)* the run's scenarios by cause, most important first, for the guided report; left out when there are none, and from a Replay's own `summary.json`. See **A problem** below |
| `changedSince` | string, optional | the base ref of "Changed in this PR"; left out outside a PR |
| `comparedWith` | array, optional | with a run on another Testing Tool to compare with, one object per tool: `tool`, `both` (scenarios that ran on both), `endDifferently`, `takeDifferentSteps`, `onlyHere`, `onlyThere`, `sameCode` (boolean; left out when either run names no commit), and the other run's `commit` and `uncommittedChanges` when its files agree on one. *(unreleased)* For the Unified Report: `lead`, the section's first line; `commitLine`, whether both runs tested the same code; and `parityCheck` when it is a Parity Check ([above](#reports)): `title`, `verdict`, `passBoth`, `scenarios`, and `groups`, each a `heading` and its `scenarios` (`evidenceDir`, `sides`, `hint`) |
| `scenarios` | array | every scenario of the run, passed, failed or aborted, by test class, then start |

**A problem** *(unreleased, [#1049](https://github.com/parttio/unified-testing-tool/issues/1049))*

Written from the run's own `user-steps.json`, by fixed rules; no AI Agent writes any of it.

| Field | Type | Meaning |
|---|---|---|
| `kind` | string | `fails`, then `proves-nothing`, then `finding`, then `later`, in that order; within a kind, the problem with more scenarios first |
| `title`, `detail` | string | the problem in words: `2 tests look for “E-mail”; the page has “Email”`, and what the failure or the Finding says |
| `views` | array | the views it happens in: the view a scenario opened by its class (`open Profile`), else the path of its last `path` View Change before the step, named after the view any scenario of the run opened at that path; empty when not known |
| `everyView` | boolean, optional | `true` for Unnamed Controls seen on every view the run reached, when it reached more than one |
| `scenarios` | array | the evidence directories of its scenarios, in `scenarios`' order |
| `step` | object, optional | the failing or doubtful step of its first scenario: `index`, `number`, `text` |
| `decision` | object, optional | a choice the run itself can offer: `question`, and `options`, each `label` and `note` |

- **`fails`**: scenarios whose lookup failed with the same Did you mean are one problem. When the lookup and the suggestion differ in one string, as `ApplyDidYouMean` reads them, the title names both and the decision asks which is right: change the tests, or change the application back. Other failures at the same step, expecting and finding the same, are one problem; any other failure is its own.
- **`proves-nothing`**: passing scenarios with an action that changed nothing, or an assertion that reads what its step didn't change; the same doubt on the same step in the same view is one problem.
- **`finding`**: Unnamed Controls, one problem per view, with those seen on every view the run reached in one problem of their own. Scenarios run with View Diffs off are not read.
- **`later`**: the scenarios that end without a check, as one problem.

**A scenario**

| Field | Type | Meaning |
|---|---|---|
| `testClass`, `testMethod`, `displayName`, `browser`, `invocation`, `status`, `startedAt`, `durationMs` | | as in its `user-steps.json`; `browser` and `invocation` only when it has them |
| `evidenceDir` | string | the test's evidence directory, `EditPersonTest/editsAPerson/` |
| `userSteps` | string | its `user-steps.json`, `EditPersonTest/editsAPerson/user-steps.json`; `user-steps.txt` is next to it |
| `change` | string, optional | under "Changed in this PR": `new` or `changed` |
| `calledFromChangedFiles` | array, optional | for a changed scenario: `{ "file": "PeopleTasks.java", "methods": ["editPerson"] }` for each changed file it calls from |
| `stepsDiff` | object, optional | for a changed scenario found in the Base Run: `{ "added": 1, "removed": 2 }`, the counts of the diff's lines; both `0` for the same User Steps; *(unreleased)* with `lines`, each `kind` (`added`, `removed`, `same`) and `text` |
| `differsOn` | array, optional | for a scenario that differs on another Testing Tool, one object per tool: `tool`, `status` there, `partsAt` when the User Steps differ (`step`, counted from 1, and the line `here` and `there`; a side whose steps end before is left out), and the `failure` object from there when it failed there |
| `unchecked` | string, optional | for a passing scenario without a check: `all` when it has no check, `end` when User Steps follow its last check |
| `uncheckedSteps` | array of strings, optional | with `unchecked`: the texts of the User Steps nothing checks, in order |
| `escapeHatch` | boolean, optional | with `unchecked`: `true` for an Escape Hatch scenario, which the summary counts apart instead of listing; `false` otherwise |
| `findings` | array, optional | the scenario's `findings` as in its `user-steps.json`: what its [Assertion Statuses](#assertion-status) found (`kind`, `stepIndex`, `stepNumber`, `text`), reported, never failed on |
| `failedStep` | string, optional | for a failure in a User Step: the step's text |
| `failure` | object, optional | for a failed scenario: the `failure` object of its `user-steps.json`, unchanged |
| `evidence` | array of strings, optional | for a failed scenario: its failure evidence (`EditPersonTest/editsAPerson/failure.png`), and the Playwright trace this run kept for it |
| `changedByLines` | array of strings, optional | *(unreleased)* for a failed scenario: its Changed by lines, as the failure message has them |
| `trace`, `network` | string, optional | *(unreleased)* the Playwright trace and, in a Replay, the `network.txt` this run kept for it |
| `runAgain` | array, optional | *(unreleased)* the evidence it can be run again with ([#1028](https://github.com/parttio/unified-testing-tool/issues/1028)) and doesn't have, each `evidence` (`video`, `snapshots`, `trace`), `label`, `line` and `hint` (empty, or what to know first); left out of a Replay's own `summary.json`, without a Replay line, and when it has every kind |

The steps themselves are not repeated: they are in each scenario's `user-steps.json`. A reader ignores fields it doesn't know.

## Failures

Every Unified failure throws `UnifiedAssertionError extends AssertionError`, so JUnit reports a failure, not an error. Its message uses fixed labels in a fixed order, and lines with nothing to say are left out. The same parts are available as fields.

```
UnifiedAssertionError: Editing a person in the dialog updates the grid
  Failed at     User Step 5 of 10: fill text field “Email” with “alan@bletchley.uk”
  In step       Edit Alan Turing
  Expected      exactly one text field labelled “Email” in dialog “Edit person”
  Found         none
  Changed by    click button “Edit” (User Step 4):
                  + dialog “Edit person” (4 components)
  Nearby        text field “Name”, text field “E-mail”, combo box “Role”
  Did you mean  find(UnifiedTextField.class).withLabel("E-mail")
  Waited        10 s (vaadin.testing.timeout)
  Tool          playwright (chromium)
  Code          EditPersonTest.java:13 (editsAPersonInTheDialog) ← EditPersonTest.java:24 (editPerson)
  Evidence      target/surefire-reports/unified-evidence/EditPersonTest/editsAPersonInTheDialog/  (failure.png, failure.view.txt)
  Replay        mvn test -Dtest='EditPersonTest#editsAPersonInTheDialog' -Dvaadin.testing.replay.step=2.3 -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=chromium -Dvaadin.testing.viewport=1280x720
```

- **Near Misses** are computed on failure only:
  - components of the same Wrapper type in the same scope, showing the property the failed filter matched on: at most 5, closest first (same text ignoring case, then contains, then edit distance);
  - then up to 3 components of another kind with the exact name wanted;
  - hidden components marked `(hidden)`;
  - *(unreleased)* for a grid row no row matches, the texts of the first filter that alone matches no row, from its column or from every column for `withCellText(text)`: `row where Name is “Alan Turing”`, at most 5, ranked the same way, and none above 200 rows or when each filter matches some row. *Did you mean* is the row's lookup with that one text changed, `row().withCellText("Name", "Alan Turing")`, by the same rules ([#808](https://github.com/parttio/unified-testing-tool/issues/808));
  - if the scope itself is missing, Near Misses for the scope instead;
  - if nothing in the scope matches, the Templates there, and in them, inside which the lookup does match, each with the lookup that enters them (`text field (id “filter”) in Template <demo-search-bar> in Template <demo-orders-panel>: findTemplate(OrdersPanel.class).findTemplate(SearchBar.class).find(UnifiedTextField.class).withId("filter")`). A browser knows a Template by its tag only, so the lookup names the Wrapper or class the test has looked up for that tag. Otherwise it names the only class in the application's packages that declares that `@Tag`: the test class's package, those of the `@SpringBootApplication`, those set as `vaadin.testing.browserless.view-packages` and those of the routes the test opened, with their subpackages. The class extends `Component`, isn't abstract, and declares the tag itself. The packages are scanned the first time a tag needs a class, and only then ([#616](https://github.com/parttio/unified-testing-tool/issues/616), [ADR 0018](../adr/0018-template-class-from-the-application-packages.md)). The lookup is the same on every Testing Tool. When no class or several classes there declare the tag, it is `findTemplate(<the class with @Tag("…")>.class)`. *Did you mean* gives the lookup when it is the only match and names no placeholder.
- **Did you mean** appears only when one Near Miss is clearly best, by the first of these rules that applies: the only one of the same Wrapper type that equals the wanted name compared on letters and digits, ignoring case; else the only one of the same Wrapper type at the smallest edit distance (Levenshtein, ignoring case), if that is at most `max(2, length / 4)` of the wanted name; else the only one of another kind with the exact name. When the last two both find one, there is none. There is none either when a component of the same Wrapper type has exactly the wanted name, and none for a name that only contains the wanted one. It is written from `find(..)` on, in ADR 0007 style. `user-steps.txt`, and so the CI log, shows it as the line `Did you mean  find(..)` under the failure.
- **Other `Found` lines:**
  - several matches (`Found 2: …`, each with its scope, no suggestion); each listed match that is hidden is marked `(hidden)` after its scope, as in Near Misses: `Found 2: button “Cancel”, button “Cancel” in container (test id “confirm”) (hidden)`;
  - an assertion timeout (the distinct values seen while waiting: `Found “Saving…”, then “Saved Alan Turing”`);
  - not usable (`Found 1, but disabled`, or hidden, read-only, covered by an open dialog).

  The message is the same on every Testing Tool.
- **Changed by**, right after Found, is the [View Diff](#view-diffs) of the last action User Step that passed before the failure: from the view taken just before that action to the view the failure takes for `failure.view.txt`, so it needs no read of its own, and a change the check waited for is in it ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md), [#832](https://github.com/parttio/unified-testing-tool/issues/832)). Its header names the action and its User Step number, `click button “Save” (User Step 3):`, followed by its View Changes in the View Diff's lines, at most 5, then `… 3 more in user-steps.json`. An action that changed nothing is one line, `Changed by    click button “Save” (User Step 3): nothing`. An action whose only change is the one it states itself, which its View Diff leaves out ([#830](https://github.com/parttio/unified-testing-tool/issues/830)), is one line too, in the words of its verb, never `nothing` ([#888](https://github.com/parttio/unified-testing-tool/issues/888)): `fill text field “Name” with “Ada” (User Step 3): only what it typed`; `only what it cleared` after `clear`, `only what it chose` after `choose`, `only what it selected` after `select`, `only the tab it selected` after `select tab`, `only what it checked` and `only what it unchecked`, `only what it expanded`, `only what it collapsed`, `only what it opened` and `only what it closed`; `only what it states` after a verb without words of its own. Every `UnifiedAssertionError` gets it, from a failed assertion or a lookup that failed in an action; the last action before a failed action is the one before it, not the failed one. There is no line when `vaadin.testing.view-diffs=off`, when no action passed before the failure, or when that action was the first in its window, such as the test's first `navigate`: the view before it is of what the Testing Tool showed before the test opened a page, a root view on Browserless and a blank page in a browser. Nor when the action was in another window than the test's first, whose page `failure.view.txt` is not of. `UnifiedAssertionError.getChangedBy()` holds it: the User Step number, the action in words, every View Change line, and `onlyStated()`. It shows with the same lines wherever the failure does: under the `✘` line of `user-steps.txt`, and so the CI log, before `Did you mean`; in `user-steps.json`'s `failure.changedBy`; in `report.html`'s failure, after Found; and in `summary.md`'s failed scenario, after its error, each View Change nested under the action. The Unified Console's answer when a Replay holds after the failure has none: the failure's view isn't taken yet.
- **When the parts are known.** Expected, Found, Nearby, Did you mean, Waited and Tool are known when the failure is thrown. The failed User Step, the step chain and Code are added when its User Step ends; the scenario and the evidence directory are known from the start of the test. Changed by is added when the test ends, with `failure.view.txt`, so a test that catches the failure doesn't see it. `m` in `User Step n of m` is the number of User Steps the test recorded, read when the message is: after the test, all of them. `getMessage()` renders the message from its parts each time it is read, so the Test Runner, which reads it after the test, reports it whole. A test that catches the failure (`assertThrows`) reads it as it is then.
- **Without a scenario** (outside a Unified UI Test), the first line is the summary, `Expected …, found …`. The User Step lists, the `error` of a step in `user-steps.json` and the run summary also show the summary, since the scenario is their heading.
- **Replay**, last, is the [Replay line](#the-replay-line), added when the test ends. Any other failure of a Unified UI Test gets it as a suppressed exception, `Replay: mvn …`, after its User Steps.
- **Waited** names where the timeout came from: `vaadin.testing.timeout`, or `withTimeout` for a Wrapper's own.
- **Cause**, after Did you mean, names the error the last attempt threw: its simple class name and the first line of its message, `Cause  UnsupportedOperationException: Browserless has no CSS; use @RequiresBrowser`. It is left out when the last attempt threw none. An `UnsupportedOperationException` ends the wait at once, so its failure has no Waited line ([5. Waiting](05-waiting.md#failures), [ADR 0019](../adr/0019-only-what-a-testing-tool-cannot-do-ends-a-wait-early.md)).
- **Items a component lacks** (`selectItem`, `selectTab`) fail the same way, with the component's items as Near Misses (`item “Finland”`) and a suggestion such as `selectItem("France")`.
- **Several matches** are told apart by their nearest ancestor with a test id or an id: `in container (test id “billing”)`. Flow's own root, whose id a browser sees as `ROOT-` and a number, is never named: it holds every view and Browserless has no such element.
- **`UnifiedElement.getAccessibleName()`** reads the accessible name (4. Locating's order), for Near Misses and for tests.


### The Replay line

Every failed Unified UI Test prints one self-contained build command that runs its scenario again as a [Replay](14-replay.md), held before the failed step ([#762](https://github.com/parttio/unified-testing-tool/issues/762), [#777](https://github.com/parttio/unified-testing-tool/issues/777)). The same line is in the failure message (`Replay`), `user-steps.json` and `summary.json` (`failure.replay`), `summary.md` and the GitHub job summary. Nothing is downloaded: the line rebuilds the run from the code.

```
mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dtest=None -Dsurefire.failIfNoSpecifiedTests=false -Dvaadin.testing.replay.step=3 -Dvaadin.testing.replay.invocation=2 -Dvaadin.testing.replay.commit=3f2a9c1 -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome
```

- **The form** is the plugin's that ran the test: `mvn test -Dtest='<Class>#<method>'` under Surefire, `mvn verify -Dit.test='<Class>#<method>' -Dtest=None -Dsurefire.failIfNoSpecifiedTests=false` under Failsafe, so that no Surefire test runs first and is held too (told apart by the fork's reports directory, `failsafe-reports`; without a fork, by Failsafe's naming convention, `*IT`, `IT*`, `*ITCase`), `./gradlew test --tests '<package>.<Class>.<method>'` under Gradle, which needs the forwarding snippet in [Running in CI](../guide/ci-setup.md#replaying-a-ci-failure). Under a Gradle line, the failure message (an unlabelled line) and `summary.md` say it needs that snippet: without it the settings never reach the test JVM and the Replay never holds.
- **The step** (`vaadin.testing.replay.step`) is the index of the outermost Backend Step the failure passed through, since a Replay runs one as a unit; else the User Step that threw it; else, for a failure outside any step (a plain JUnit assertion), the last User Step or Backend Step. A test that recorded none has no line.
- **Then, in order:** `vaadin.testing.replay.invocation` for the n-th run of a parameterized or repeated test; `vaadin.testing.replay.commit`, the commit's first 7 digits, only when `CI` or `GITHUB_ACTIONS` is set; the Testing Tool and, in a browser, `vaadin.testing.<tool>.browser`; `vaadin.testing.viewport` in a browser when the test doesn't fix its Viewport with `@Viewport`; `-Djunit.jupiter.execution.timeout.mode=disabled` when a JUnit timeout applies to the test (`@Timeout` on its method, class, superclass or enclosing class, or one of `junit.jupiter.execution.timeout.default`, `.testable.method.default`, `.test.method.default`, `.testtemplate.method.default`); then every other `vaadin.testing.*` system property of the test JVM, by name. Not carried: the run's own `vaadin.testing.replay.*` settings, and the paths on the machine that ran (`vaadin.testing.evidence-dir`, often the POM's own, `vaadin.testing.user-steps.baseline-dir`, `vaadin.testing.user-steps.compare-dir`, `vaadin.testing.<tool>.executable`).
- **Quoting:** the test's name is single-quoted; a value is single-quoted when it holds anything but letters, digits and `_.,:/=@%+-`. The line is for a POSIX shell.
- **From any step, in `report.html`** ([#781](https://github.com/parttio/unified-testing-tool/issues/781)): every User Step and Backend Step, of passing scenarios too, has *Replay before this step*, which copies the scenario's line with `vaadin.testing.replay.step` set to that step and shows it, saying *Copied*. A User Task heading is not a stop, and neither is a User Step inside a Backend Step, which a Replay runs as one unit: they have none. Where the browser gives no clipboard (a report opened from `file://` can be refused it), the line shows, to copy by hand. A Gradle line's button also links the forwarding snippet. `summary.md` and the job summary keep only the failed step's line.
- **Run again with evidence, in `report.html`** ([#1028](https://github.com/parttio/unified-testing-tool/issues/1028)): under each scenario's User Steps, *Run again with*: a choice of the evidence the scenario lacks (a Video Walkthrough, a snapshot per User Step, Playwright's trace; none on the Vaadin 8 Testing Tool but the snapshots) and a copy button that copies its line made into a plain run: every `vaadin.testing.replay.*` setting and the JUnit timeout setting left out, the evidence's setting in place of any value the line carried. A video or a trace sets `vaadin.testing.tool=playwright` and drops the other tool's browser setting, and the choice says so. A parameterized test runs every invocation. A Replay's own report has none: its run records every kind.
- **Another checkout.** A Replay with `vaadin.testing.replay.commit` checks it against the checkout (`git rev-parse HEAD`, `git diff HEAD`), and on another commit, with uncommitted changes, or without git, prints a warning and carries on: `Replay: CI ran 3f2a9c1; you are on 8b04e77 with uncommitted changes. It may stop at another step.`
- **Where the CI run ended.** A line from CI also carries `vaadin.testing.replay.origin`, the run's Testing Tool and browser and how it ended: `selenium/chrome,failed:3` (failed at User Step 3), `browserless,failed` (outside a User Step), or `…,passed`. A person may edit the tool and browser to try another; the Replay's verdict still compares with where CI ran. A local line has none: the Replay reads the run's own `user-steps.json`.

### A Replay's report

A Replay writes its own `report.html`, `summary.json` and `summary.md` in `<evidence-dir>/replay/<Class>.<method>[n]/` and never changes the run it replays ([#770](https://github.com/parttio/unified-testing-tool/issues/770), [#780](https://github.com/parttio/unified-testing-tool/issues/780)). Each opens with a header, which the build also prints at the Replay's end with the path of its `report.html`:

```
Replay of EditPersonTest › renames a person, held before User Step 3 of 5
  on selenium (chrome), visible
  Original run: ../../report.html (failed at User Step 3, 2026-11-29 14:02 UTC)
  Verdict: flaky — passed on the same machine, tool and browser
```

- **Where it held**, on the first line: `held before User Step 3 of 5` (or `Backend Step`), counting the top-level steps the Replay recorded; a nested step has no count, `held before User Step 2.1`. A Replay ended where it held (`end`, `end all`, the idle timeout) never ran that step, and still says so: `held before User Step 3 of 3`, counting the steps it reached; `held before step 3` when the step's text isn't known ([#809](https://github.com/parttio/unified-testing-tool/issues/809)). Only a test that ended before the step says `set to hold before step 9, which it never reached`.
- **The run it replays.** From a local failure, the scenario's `<evidence-dir>/<Class>/<method>[n]/user-steps.json`: its status, the User Step it failed at (`failure.stepIndex`), Testing Tool, browser, commit and start. `report.html` links to the run's `report.html` (`../../report.html`), else to the scenario's evidence directory. From CI (`vaadin.testing.replay.commit` set), the line alone: `Original run: CI at 3f2a9c1 (its report is in the CI run's artifacts)`, with `vaadin.testing.replay.origin` for how it ended; a CI line without it is taken to be a failure at the step it holds before, on the Testing Tool and browser the Replay runs on. With neither, the origin is not known.
- **The verdict** depends on where the Replay ran ([#739](https://github.com/parttio/unified-testing-tool/issues/739), [#762](https://github.com/parttio/unified-testing-tool/issues/762), [#763](https://github.com/parttio/unified-testing-tool/issues/763)):

  | Verdict | When | The header says |
  |---|---|---|
  | `flaky` | the run failed; the Replay passed on the same machine, Testing Tool and browser | `passed on the same machine, tool and browser` |
  | `passes-locally` | CI failed; the Replay passed here on CI's Testing Tool and browser | `passed locally on selenium (chrome); CI failed at User Step 3. Not called flaky: CI's data, machine or timing may differ` |
  | `passed-elsewhere` | the run failed; the Replay passed on another Testing Tool or browser (CI's run too) | `passed on playwright (firefox); the run failed on selenium (chrome). Not called flaky: replay on selenium (chrome) to tell` |
  | `fails-at-same-step` | both failed at the same User Step (`failure.stepIndex`, or both outside one) | `fails at User Step 3 again`, or on another tool `fails at User Step 3 on playwright (firefox) too: not specific to selenium (chrome)` |
  | `fails-at-other-step` | both failed, at different User Steps | `fails at User Step 4; the run failed at User Step 3` |
  | `passed` | the replayed scenario had passed (a Replay of a passing test's step) | `the replayed scenario had passed; the Replay passed` (or `fails at User Step 4`) |
| `taken-over` *(unreleased)* | a person took the Replay over and explored by hand ([#937](https://github.com/parttio/unified-testing-tool/issues/937)), whatever happened before: the test has no pass or fail of its own after it | `a person took it over before step 3 and explored by hand (4 moments of evidence). The test has no pass or fail of its own after it` |
| `passed-with-changes` *(unreleased)* | the Replay passed with a step edited, retried or bypassed ([#908](https://github.com/parttio/unified-testing-tool/issues/908)), or after the held page was used by hand ([#905](https://github.com/parttio/unified-testing-tool/issues/905)), wherever it ran and however the run ended: never `flaky`, `passes-locally`, `passed-elsewhere` or `passed` | `passed only with changes the test doesn't have: User Step 3 edited and retried, User Step 4 bypassed. Not a pass of the test as it is` |

  There is none (`null`, `Verdict: none — …`) when the origin is not known, or when the test didn't run to its end: `end`, the idle timeout, or an aborted test. Ended held before a step that failed *(unreleased)*, the test fails with that step's failure, and the verdict compares it as any failure.
- **The `replay` object** of its `summary.json`:
  ```json
  "replay": {
    "of": "EditPersonTest#renamesAPerson[2]", "heldBefore": "3",
    "tool": "selenium", "browser": "chrome",
    "origin": { "report": "../../summary.json", "commit": "3f2a9c1", "ci": false },
    "verdict": "flaky",
    "edited": [], "retried": [], "bypassed": []
  }
  ```

  | Field | Type | Meaning |
  |---|---|---|
  | `of` | string | the scenario: `<Class>#<method>`, and `[n]` for the n-th run of a parameterized test |
  | `heldBefore` | string | `vaadin.testing.replay.step`, the index of the User Step or Backend Step it was set to hold before, as `index` in `user-steps.json` (`"3"`, `"2.1"`) |
  | `tool`, `browser` | string | where the Replay ran; `browser` is `null` without one |
  | `origin.report` | string or null | the run's `summary.json`, relative to the Replay's directory; `null` from CI or when it isn't on this machine |
  | `origin.commit` | string or null | the commit the run tested, 7 digits; `null` when not known |
  | `origin.ci` | boolean | whether the run was CI's |
  | `verdict` | string or null | one of the verdicts above |
  | `takenOverAt` | string or null | *(unreleased)* the index of the step a person took the Replay over before; `null` when no one did. Its moments are `replayEvidence.takenOver` in the Replay's `user-steps.json` |
  | `edited`, `retried`, `bypassed` | array of strings | *(unreleased)* the indexes of the steps the Replay edited, ran again after they failed while held, or moved past, as `index` and the marks of the same names in its `user-steps.json`; `[]` for none. Any of them makes a pass `passed-with-changes` |
  | `handActions` | array of strings | *(unreleased)* the indexes of the steps the held page was used by hand before ([#905](https://github.com/parttio/unified-testing-tool/issues/905)), as `replayEvidence.handActionsBefore` in its `user-steps.json`; `[]` for none. Any makes a pass `passed-with-changes` |
  | `header`, `reportPage` | array of strings, string | *(unreleased)* the header's lines, as the build prints them, and the run's `report.html` relative to the Replay's directory, or `null` |
  | `driver` | string or null | *(unreleased)* who drove the Replay last, `person` or `agent` ([Pairing](14-replay.md#pairing)); `null` when it never held |

## Findable View

What a Unified UI Test can find in a page or a container, one line per component: its kind, name and state in User Step words, and the lookup that singles it out ([ADR 0009](../adr/0009-findable-view-in-lookups-not-aria-yaml.md)).

```
Findable view of “/profile” on playwright (chromium): 11 components
dialog “Change email”                   page.find(UnifiedDialog.class).withHeaderTitle("Change email")
text field “Name”                       page.find(UnifiedTextField.class).withLabel("Name")
text field (no name; placeholder “Nickname”)  page.find(UnifiedTextField.class).withPlaceholder("Nickname")
button “Delete account”                 page.find(UnifiedButton.class).withAccessibleName("Delete account")
button “Archive” (disabled)             page.find(UnifiedButton.class).withText("Archive")
button “Save”                           not unique: 2 alike; one in dialog “Change email”: page.find(UnifiedDialog.class).withHeaderTitle("Change email").find(UnifiedButton.class).withText("Save")
…
```

- **Where.** `describe()` on the page or on any Scope (a dialog, a container) returns it; a container's lookups are on the container. `describe()` on a grid lists its columns and its first 20 rows (cells cut to 20 characters), each row with `row().withCellText(<first column whose text no other row has>, ..)` or else `row(i)` (always `row(i)` above 200 rows, where comparing every column costs too much); on a message list, its first 20 messages (text cut to 40 characters), each with `message().withUserName(u)` when only it is from `u`, `.last()` added for the last of several, or else `message(i)`; the rest are counted ([#534](https://github.com/parttio/unified-testing-tool/issues/534)). The rows are read through the grid access, so a lazy grid shows the same rows on every Testing Tool. On failure it is written into the test's evidence directory, as `failure.view.txt`, on every Testing Tool; when the failed User Step was about a grid row or a message, that grid's or message list's `describe()` follows the page's view ([#590](https://github.com/parttio/unified-testing-tool/issues/590)) ([09. Capabilities](09-capabilities.md#failure-evidence)).
- **What is listed.** The components `find(Type.class)` finds in the scope, hidden ones included, for the Wrappers of the Unified API that name a component (fields, buttons, checkbox, radio button group, grid, tabs, tab sheet, menu bar, details, accordion panel, dialog, notification, upload), then the custom Wrappers the test has looked up. A custom Wrapper of the same tag and selector as one listed already is left out. `UnifiedContainer` is not listed. Plain HTML Wrappers are listed for the components that say they are clickable ([#523](https://github.com/parttio/unified-testing-tool/issues/523)): a `div`, `span`, `p`, `section`, `article`, `aside`, `header`, `footer`, `main` or `nav` whose `role` is `button`, `link`, `tab`, `menuitem`, `menuitemcheckbox`, `menuitemradio`, `checkbox`, `radio`, `switch` or `option` (`(role button)` on the line), or whose `tabindex` is 0 or more (`(focusable)`); found with an `ATTRIBUTE` filter without a value, which matches an element that has the attribute. A click listener alone doesn't count: Browserless sees it on the server, a browser's page script can't, and the view reads the same on every Testing Tool. A plain HTML type the test has looked up is listed in full, as before. A component's internal parts, which it renders itself and the application did not create, are not listed: in a browser, the text area inside a message input is not, while a text area the application adds next to it is; nor are a confirm dialog's own buttons, which Browserless stands in for so that lookups find them ([#761](https://github.com/parttio/unified-testing-tool/issues/761)), on any Testing Tool. A browser tells them apart by Flow's client: an internal part has no server-side element bound to it, but an ancestor in the same DOM tree does. The UI's own element, `<body>`, doesn't count as that ancestor, so an open notification is listed on every Testing Tool: in a browser it is the card Flow's client renders in the notification container under `<body>` ([#740](https://github.com/parttio/unified-testing-tool/issues/740)). Nor are the components inside a grid row's cells or details, nested grids' included: the grid's own line sums them up with its row count and column headers, and its `describe()` shows a component column as cell text. A browser has only the rows it draws in the page, Browserless every row the grid has sent, so they can't be listed alike ([#850](https://github.com/parttio/unified-testing-tool/issues/850)). A browser tells them by the `<vaadin-grid-cell-content>` slotted into a body or details cell, Browserless by the components a Grid rendered for a row; a header's or footer's components, such as a filter field, are listed. `describe()` on a `row.cell(..)` or `row.details()` Scope, or on what is in one, lists them, but not those of a grid inside it. They are still found by lookups, and still count when the view checks that a lookup is unique. Lines come grouped by Wrapper type, at most 100 of them.
- **The name** is the first value the component has among the Wrapper's own naming filters (`withHeaderTitle`, as for the User Steps), its label, text and accessible name. An accessible name that is only the component's text doesn't count. A field, button, checkbox or dialog without one says `(no name; placeholder …)` or `(no name; test id …)`: an accessibility finding. A dialog without a header title reads `dialog (no name; id “order”)` when it has an id ([#942](https://github.com/parttio/unified-testing-tool/issues/942)).
- **The state.** The value of a text, number, date, date-time or time field (`= “Alan Turing”`), the labels of the selected items of a combo box, multi-select combo box, radio button group, select or list box, joined with `, ` (a multi-select combo box's in the order a user picked them, as its chips show them and `getSelectedItems()` reads them, `= “Olives, Cheese”` ([#839](https://github.com/parttio/unified-testing-tool/issues/839)); a list box's sorted, since Flow's multi-select list box keeps its value in a `HashSet` and a browser in the order picked), and `(checked)`. A password field's value is never read. Then, in this order: a side nav item's or app layout's own state, `(selected tab “Security”)` for tabs and a tab sheet (its Item Name), `(opened)` for a details, an accordion panel or a combo box's dropdown, `(invalid: “Enter a valid email address”)` for a field that says it is invalid, with its error message when it shows one, `(required)`, `(read-only)`, `(disabled)`, and `(hidden)`. A grid shows its row count and column headers; a message list its message count (`message list, 3 messages`). These are the states a View Diff compares ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md), [#798](https://github.com/parttio/unified-testing-tool/issues/798)). They are read by the component's tag, so a custom Wrapper of a `vaadin-select`, `vaadin-list-box` or `vaadin-time-picker` shows them too. An accordion's panels are listed as what a user sees, `accordion panel “Lodging”`, not as details, on every Testing Tool, though Flow's `AccordionPanel` extends `Details`; the open one with `(opened)`, which Browserless reads from the accordion, as a browser shows it ([#838](https://github.com/parttio/unified-testing-tool/issues/838)).
- **The lookup** uses the first filter whose value only this component has, among its naming filters, placeholder, test id and id, compared as the exact filters compare. The id is the element's own, as a browser reads it (on Browserless, also the id of an `@Id` binding). Inside a [Template](04-locating.md#templates), entered with `findTemplate` or a `TemplateScope` Wrapper, the id comes first, because `withId(..)` is the lookup that works there on every Testing Tool: `button (no name; id “save”)  find(UnifiedButton.class).withId("save")` ([#609](https://github.com/parttio/unified-testing-tool/issues/609)). It is the bare `find(Type.class)` when the component is the only one of its type and has no such value. Otherwise the line says how many are alike and gives a lookup through a container: its nearest ancestor with a test id or an id (`UnifiedContainer`), or a dialog or other Scope listed with a lookup of its own. That lookup is run first and printed only when it finds exactly one. When neither the component's own filters nor a container single it out, the line gives its name and the first of its own `data-*` attributes, by name and other than `data-testid`, whose value none of the alike components has: `find(UnifiedButton.class).withText("Pin").withAttribute("data-pin-date", "2026-11-23")`, run first like the container lookup ([#547](https://github.com/parttio/unified-testing-tool/issues/547)). When the nearest container is the only one with its test id or id but holds several alike, the line says how many: `not unique: 3 alike; 2 in container (test id “billing”)`; a container whose test id or id others share too (every row of a list) is not named ([#522](https://github.com/parttio/unified-testing-tool/issues/522)). Flow's generated root id (`ROOT-…`) is never used.
- **Templates.** A [Template](04-locating.md#templates) is one line, `Template <demo-orders-panel>`, with the lookup that enters it, named as in the Near Misses; what is inside it is listed by `describe()` on the Template. A Template the test has a Wrapper for is listed as that Wrapper.
- **Not listed**. A Wrapper kind whose lookup throws ends the view as `Not listed: link (UnsupportedOperationException: …)`, rather than being left out, so a Testing Tool error doesn't read as a page without that kind ([#611](https://github.com/parttio/unified-testing-tool/issues/611)).
- **Not a User Step.** Its reads are not recorded or counted as the test's reads. It is for people and agents, not for assertions, and its format may change between releases.
- **Cost.** Every Wrapper type's lookup is asked of the Testing Tool at once (`AdapterSession.findEach`; a View Diff's view reads facts only, in one script in a browser, see [View Diffs](#view-diffs)): Browserless finds them in one walk of the component tree; a browser asks the page in one script which types can be there, and runs only their queries. Each type's matches are then read in one round trip, with their state (`AdapterSession.facts`); in a browser that includes a grid's row count and column headers and a message list's message count, read as the Testing Tool's grid and message list access read them, but without waiting for a grid to load: the view shows what is loaded ([#840](https://github.com/parttio/unified-testing-tool/issues/840)). Where the facts don't carry them, such as a header cell not rendered yet, the access reads them. Whether a component is in a grid row's cells is read with its facts too; a Scope's view reads the Scope's own once more, only when something it found is in one. Lookups that need another query (through a container, by a `data-*` attribute) and Reach cost more. In a browser it runs only on failure or when asked.
- **The batched view.** For View Diffs, the core takes the same model without lookups, Reach or Templates: each component's kind, name, value and states, keyed by the Flow state node it is bound to, `(UI id, node id)`, or by its nearest bound host's ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md), [#796](https://github.com/parttio/unified-testing-tool/issues/796)). It lists the same components and states as the page's `describe()`, each with the key of the nearest listed component it is inside, read from the Flow state nodes around it (`ElementFacts.ancestors()`). It is internal: [View Diffs](#view-diffs) take it per action.

### Unnamed Controls

A field, button or dialog whose Findable View line says `no name` is an **Unnamed Control**: users of a screen reader can't name it either ([ADR 0038](../adr/0038-unnamed-controls-are-findings-read-from-the-view-diff-views.md)).

- **Which.** A component of a kind that should have a name (a field or button, named by its label or text, and a dialog, named by its header) that has none: only a placeholder, test id or id identifies it, or nothing. A field named only by its placeholder counts. Hidden components don't. On the Vaadin 8 Testing Tool a stand-in name (ADR 0034) counts as a name.
- **Read from the View Diff views**, at no extra cost: each view before an action, and the one when the test method returns. With `vaadin.testing.view-diffs=off` none is taken and nothing is reported; `user-steps.json` then says `"viewDiffs": false`, and the run summary says the scenario's Unnamed Controls were not looked for.
- **Once per test**, under the step the view that first showed it follows: the last action, else the last User Step, else the first one. Across views, a control is the same by its Flow node, else by its line.
- **Where.** `⚠ unnamed: text field (no name; placeholder “Nickname”)` under the step in `user-steps.txt`; the step's `unnamed` array in `user-steps.json`; an amber line under the step and a badge on the scenario in `report.html`; the scenario's `unnamed` in `summary.json`; and a section, *Unnamed controls*, in `summary.md`. Masked like the rest.
- **`assertThat(page).hasNoUnnamedComponents()`**, `see no unnamed components`, takes a view of its own, so it works with View Diffs off and on every Testing Tool, and retries until the timeout. Its failure lists them.
- **Failing** is `vaadin.testing.findings.unnamed=fail` (ADR 0037): a passing test that showed one fails when it closes.

## View Diffs

Every action User Step records its **View Diff**: the View Changes between the view of the page just before it and the view just before the next action ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md), [#827](https://github.com/parttio/unified-testing-tool/issues/827)).

```
click row where Name is “Alan Turing” in grid
    ~ text field “Name”: “” → “Alan Turing”
    ~ text field “Email”: “” → “alan@example.com”
    ~ button “Save”: disabled → enabled
    ~ grid: selected none → “Alan Turing”
fill text field “Name” with “Alan M. Turing”
click button “Save”
    + notification “Saved Alan M. Turing”
    ~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”
open Profile
    ~ path “/people” → “/profile” (7 components)
click button “Change email”
    + dialog “Change email” (3 components)
```

- **When.** One view just before each action User Step, after the assertions in between, and one when the test method returns, before any teardown. The View Diff of action N compares the view before N with the view before N+1. An assertion, a Backend Step and a step group take no view, so what a Backend Step changes belongs to the action before it. There is no quiet-period wait: a late change, such as a push update, belongs to the action before it, and a change that appears and vanishes between two actions is not seen. A failed action has no View Diff, and a failed scenario takes no view after the failure, so the last action before it has none either. Each window and user has its own views: an action's View Diff ends at the next action in the same window. A Wrapper method that returns a value and turns out to act gets no View Diff of its own; what it changed belongs to the action before it.
- **The view** is the batched view of the [Findable View](#findable-view) and the page's path: kind, name, value and states, without lookups or Reach. A Template the test has a Wrapper for is listed as that Wrapper, one line.
- **Inside Templates** *(unreleased)* ([#943](https://github.com/parttio/unified-testing-tool/issues/943)). From the view before the first User Step that acts inside a [Template](04-locating.md#templates), every view also reads inside it, and inside the Templates around it, as `describe()` on each lists them. What is inside a Template is compared only when both views read it, so that first step reports no `+` for its contents; a component in its light DOM, such as one the view slots into it, is compared once, as the page's. A Template the page no longer has has nothing inside it. A Template whose lookup matches several when a view is read, such as a second panel of the same class added by the step, is read where its lookup last singled one out, while that one is still among them: a change inside the first panel is still seen once a second is added ([#1014](https://github.com/parttio/unified-testing-tool/issues/1014)) *(unreleased)*. When none of them is that one, it is not read in that view, so nothing inside it is listed as added or removed ([#1001](https://github.com/parttio/unified-testing-tool/issues/1001)), and the action lists it after its View Changes, `? orders panel: not read (2 match)`, so that it isn't Changed nothing ([#1014](https://github.com/parttio/unified-testing-tool/issues/1014)) *(unreleased)*. Other Templates stay unread: their changes are not seen, unless `vaadin.testing.view-diffs.templates=all`, which also reads inside the page's other Templates, the first 10 that aren't inside another Template, each by its tag and, among several of a tag, its position ([#1000](https://github.com/parttio/unified-testing-tool/issues/1000)) *(unreleased)*. A step that names its component by id, `fill text field (id “filter”) … in search bar in orders panel`, is matched to it by that id, so the value it typed is the change it states even where a browser reads a label the template writes. A suggested assertion enters the Template: `assertThat(page.findTemplate(OrdersPanel.class).find(UnifiedButton.class).withId("apply")).isEnabled()`. The cost is the Testing Tool's lookups inside each such Template, outside the page's one round trip, and only for a test that acts in one.
- **Identity.** A component is the same in both views when it has the same key, `(UI id, Flow state node id)`: a new name is a `~` line, `~ button “Save” → “Saving…”`, not a `-` and a `+`. Components without a key, from an adapter that doesn't read one, are matched when nothing about them changed, then by kind and name when only one component on each side has them; any other is a `-` and a `+`. Lookups are not compared: renames change them, and the batched view has none.
- **Lines.** `+` appeared, `-` vanished, `~` changed, one line per component with all its changed states: `~ text field “Email”: valid → invalid (“Enter a valid email address”); “a@” → “a@b”`. A component that appeared shows its states as the Findable View does, `+ button “Delete” (disabled)`. Becoming hidden is `~ … visible → hidden`. A grid has more lines than one: see the next bullet.
- **Grid rows** are compared one by one, by Flow's data key ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md), [#807](https://github.com/parttio/unified-testing-tool/issues/807), [#828](https://github.com/parttio/unified-testing-tool/issues/828)):
  - **Row lines.** A row that appeared or vanished is `+ row …` or `- row …`; a row that changed lists its cells by column header and its details opening or closing: `~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”; details open`. A row is named the way User Steps name it, by the first column with a header whose text no other loaded row has, else by its index: `row at index 2`. A row that only moved, as a sort moves rows, is no change.
  - **The cap.** At most 5 row lines per grid; beyond them one line counts the rows that appeared, vanished and changed: `~ grid (test id “users”): 120 → 11 rows (+10, -49, ~0)`. A row count the row lines don't explain, rows outside the loaded range, is on the grid's own line: `~ grid: 12 → 13 rows`.
  - **Grid lines.** One each for the columns, `~ grid (test id “archived”): columns Name → Name, Archived on`; the sort, `sorted by Role descending → Role ascending`, `not sorted → sorted by Role descending`; and the selection, `selected “Admin”, “Editor”, “Viewer” → none`, naming at most 3 rows, then `…`. They are kept even when the step states them, such as `sort column “Role” descending`.
  - **Names.** A grid without a name is named by its test id when it has one, as User Steps name it: `grid (test id “users”)`, on every line about it.
  - **Only loaded rows.** The rows compared are those the Testing Tool has loaded: Browserless the DataCommunicator's active range, which is the first page whatever the test did, since no client asks for another; a browser the rows vaadin-grid holds in its cache, which follow its scroll position. So lazy grids differ between Testing Tools: a row far down a grid, selected by a test that scrolled to it, is no View Change on either, since it came into the loaded range and is compared with nothing. A row that left the loaded range or came into it while the row count stayed the same is no change. No extra scrolling is done to close the gap.
  - **Unreadable cells are skipped**: a component column of a row a browser hasn't rendered, a column drawn by a LitRenderer on Browserless. A row that vanished and one that appeared at the same index with the same cells are the same row, which Flow gave a new key: it does when a Testing Tool scrolls a lazy grid to read a whole column. So a row replaced by another with the same cells at the same index reads as no change, a stated limit. A tree grid's child rows are not compared ([#874](https://github.com/parttio/unified-testing-tool/issues/874)).
- **Containers.** A component that appears or vanishes together with the component it is inside is counted on that one's line: `+ dialog “Change email” (3 components)`. A component added to a container that was already there is a line of its own.
- **A new path** is the only line, with the new view's components counted: `~ path “/people” → “/profile” (7 components)`. A change that keeps the path, such as a query parameter, is compared component by component.
- **Left out.** A notification vanishing, whose timed close can't be told from the application's `close()`; a notification appearing is a View Change. The change the step states itself, unless the application altered it: the value `fill`, `clear`, `choose` and `select` typed, `check` and `uncheck`'s checked state, `select tab`'s tab, `expand`, `collapse`, `open` and `close`'s opened state, on the component the step names. `fill decimal field “Amount” with “1000”` that shows `“1 000”` keeps its line. Reach is not in the view: it differs by Testing Tool, and Layout Findings report it.
- **Secrets.** Both views are compared masked with the test's secrets as they are when the View Diff ends, so a value declared with `page.secret(..)` after the view before the action is no change, and a secret the action typed is the change it states ([#829](https://github.com/parttio/unified-testing-tool/issues/829)).
- **Where it is kept.** On the action's User Step, in the run's model, with each View Change's kind, name, changed states (`state`, `from`, `to`) and line. A failure shows the last action's as [Changed by](#failures) ([#832](https://github.com/parttio/unified-testing-tool/issues/832)).
- **Where it shows** ([#829](https://github.com/parttio/unified-testing-tool/issues/829)), the same lines everywhere:
  - `user-steps.txt`: indented under the action, one level deeper than it, at most 10 lines, then `… 7 more`; `(changed nothing)` when it has none, and nothing when its only change is the one it states itself. An assertion, a failed action and an action whose View Diff never ended (the test failed before the next action) get no lines. The CI log of a passing test (`vaadin.testing.user-steps.log=all`) leaves them out; a failed test's has them.
  - `user-steps.json`: the step's `viewChanges`, every one up to 100, then `viewChangesLeftOut` ([below](#user-stepsjson-schema-version-1)). Each `text` is the `user-steps.txt` line word for word.
  - `report.html`: under the step, folded behind their count, `3 changes`, opening to the same capped lines; `changed nothing` when it has none.
  - `summary.md` and the GitHub job summary: under the User Steps of a scenario listed in "Changed in this PR" when its steps are shown in full (a new one, or a changed one without a Base Run diff), as `user-steps.txt` lists them. Nowhere else: a long run's passing scenarios would bury the changes the pull request made. The Base Run diff and the comparison with another Testing Tool compare the User Steps only.
  - The Unified Console: a `step` answer's `changes`, the same capped texts ([Replay](14-replay.md#commands)).
- **Known differences between Testing Tools**, besides lazy grids' loaded rows:
  - A test's first navigation: Browserless starts on the application's root route, so its first `open` is one path line, `~ path “/” → “/people” (4 components)`; a browser starts on a blank page, with no path, and lists each component of the new page as a `+` line ([#871](https://github.com/parttio/unified-testing-tool/issues/871)).
  - A page that polls: a browser can list Vaadin's own client UI, such as `+ span “Online”`, when the test has looked up that plain HTML type; Browserless never has it ([#877](https://github.com/parttio/unified-testing-tool/issues/877)).
- **Setting.** `vaadin.testing.view-diffs`: `on` (the default, on every Testing Tool) or `off`, which takes no view at all. A Replay turns it on for its scenario.
- **Cost.** One view per action: on Browserless one walk of the component tree and a read of each type's components in the JVM; in a browser one script, which reads the page's address, runs every Wrapper type's lookup in the page and reads the facts of every match (`AdapterSession.viewFacts`, [#872](https://github.com/parttio/unified-testing-tool/issues/872)): one call per action on Playwright and Selenium ([Performance](13-performance.md)). The view's path is read from that address as the Testing Tool's current path reads it, so it is the path the path checks see, after a client-side navigation and with a query string too ([#880](https://github.com/parttio/unified-testing-tool/issues/880)). The script finds what each Testing Tool's own lookup finds, in its order. A type the view reads through its elements is found again, only when the script found one: a plain element listed as clickable (by its role and tabindex), a type named by a Wrapper getter (a dialog's header title, a details' summary, a side nav's or a side nav item's label, a login's title), a side nav item and an app layout (their own state), and a grid whose facts lack its summary or rows. `describe()` keeps its lookups, whose lines need the elements. A grid's loaded rows are read in the view's script, so they add no call: on the demo's page of 9 grids and 66 loaded rows they add about 4 ms on Playwright and 5 ms on Browserless, which reads the text of a component column through the component; on a page of one grid under 1 ms.

### Assertion Status

When the test method returns, each action User Step with a View Diff gets its **Assertion Status**: how many of its View Changes some later assertion reads ([#830](https://github.com/parttio/unified-testing-tool/issues/830)).

| Status | When | Finding |
|---|---|---|
| Asserted `✔ 3/3` | an assertion reads every View Change; also an action whose only change is the one it states itself, such as the value `fill` typed | none |
| Partly asserted (amber) | some, not all | `partly-asserted` |
| Not asserted (red) | none; also an action with no assertion after it | `not-asserted` |
| Changed nothing (red) | the action changed nothing, not even what it states itself: the click that missed | `changed-nothing` |

- **Which assertion reads a View Change.** One whose Step Target is the changed component, or a component inside it (a field in a dialog that appeared, a row of a grid whose rows changed), or, for a component that vanished, one that finds nothing and has the component's last lookup, or its kind and name. It reads it until the component changes again: after `fill “Qty” 2`, `fill “Qty” 3` and an assertion that the Total is 30, the first Total change has No assertion. A change a later action states itself ends the reading too, though it is no View Change: after `click row where Name is “Alan Turing” in grid` fills in the Name, `fill text field “Name” with “Alan M. Turing”` and an assertion that the Name is `Alan M. Turing` reads the fill, so the row click's Name change has No assertion ([#884](https://github.com/parttio/unified-testing-tool/issues/884)). An action reads the appearance of the component it acts on (`+`), not its other changes. A grid's row and grid lines are keyed by the grid ([#828](https://github.com/parttio/unified-testing-tool/issues/828)), so an assertion on the grid or on any of its rows reads them all.
- **What reads.** A check User Step that passed, and a getter read outside any User Step (`getValue()`, a grid cell), which records its target for this. `describe()`, Backend Steps and the Escape Hatch read nothing.
- **Resolving a Step Target.** In the view after the action, which is the view taken just before the next one: by its kind and name, narrowed by its scope and its position; a target that is no component of the view, such as a row, by its scope. The key then comes from the view, so a renamed component is the same component. Nothing more is read from the page, so the statuses cost no round trip.
- **No assertion.** Each View Change no assertion reads, listed with the status.
- **Misplaced Assertion** (amber, `misplaced-assertion`): a check right after a Not asserted or Changed nothing action, before the next action, on a component whose line is the same in the views before and after that action, or that is absent from both. It passes whether or not the action worked. A page-level check, such as `hasPath` or `hasNoErrors`, is never one.
- **Exempt.** A navigation (an `open` step, or a View Diff that is a new path), an action followed by a Backend Step before the next action, and a failed scenario get no status. Each window has its own actions and reads.
- **Kept** on the step (`Step.assertionStatus()`, `Step.misplacedAfter()`) and as the scenario's findings in `user-steps.json` and `summary.json`. Red never fails a test; failing on a kind is Fail by a setting's job ([#721](https://github.com/parttio/unified-testing-tool/issues/721)).
- **Where it shows**, wherever the View Diffs show:

  ```
  4  click button “Save”   ⚠ Partly asserted (1/3)
     ~ text field “Total”: “30” → “35”   No assertion
     + notification “Saved 3 × Alan”
     ~ button “Save”: enabled → disabled   No assertion
  5  see notification “Saved 3 × Alan” open
  6  click text field “Name”   ✗ Changed nothing
     (changed nothing)
  7  see text field “Name” with value “Alan”   ⚠ Misplaced assertion: click text field “Name” didn't change it
  ```

  - `user-steps.txt` and `summary.md` (for the scenarios the pull request changed): the status after the action's line, `✔ 3/3`, `⚠ Partly asserted (1/3)`, `✗ Not asserted (0/3)` or `✗ Changed nothing`, whose `✗` is not a failed step's `✘`: a scenario that passed has no `✘`; `No assertion` after each listed View Change no assertion reads; `⚠ Misplaced assertion: …` after the assertion's line. The CI log of a passing test leaves them out with the View Changes.
  - `user-steps.json`: the step's `assertionStatus`, each View Change's `noAssertion` and `misplacedAssertion` ([above](#user-stepsjson-schema-version-1)), and the scenario's `findings`.
  - `report.html`: the status on the action's line and after the count of changes, `3 changes · ⚠ Partly asserted (1/3)`, quiet, amber or red; the changes unfold by themselves when one has no assertion; a Misplaced Assertion is an amber line under its step.
  - The Unified Console shows none: a step answer comes before the assertions after it, and the statuses are judged when the test method returns.

### Suggested assertions

Each View Change with No assertion gets the assertion to paste for it, and each Misplaced Assertion a way out ([#831](https://github.com/parttio/unified-testing-tool/issues/831)). They are pasted by judgement: pasting every one would pin today's behaviour, bugs included. There is no rewrite recipe.

| View Change | Suggested assertion |
|---|---|
| `+` a notification, a dialog, a confirm dialog or a login overlay | `isOpen()` |
| `+` any other component, or a container with what is in it | `exists()` |
| `-` a dialog | `isClosed()`, on its lookup before the action |
| `-` any other component | `doesNotExist()`, on its lookup before the action |
| `~` value | `hasValue(..)` with the value as it was seen, in the type the assertion takes: `hasValue("35")`, `hasValue(3)` for an integer field, `hasValue(java.time.LocalDate.parse("2024-05-01"))` for a date picker; `hasSelectedItem(..)` and `hasSelectedItems(..)` for a selection field; `isEmpty()`, `hasNoSelectedItem()` or `hasNoSelectedItems()` for none |
| `~` enabled, visible, invalid, checked, opened | `isDisabled()` / `isEnabled()`, `isHidden()` / `isVisible()`, `isInvalid()` / `isValid()`, `isChecked()` / `isNotChecked()`, `isOpen()` / `isClosed()`; also `isRequired()`, `isCollapsed()` / `isExpanded()`, `isCurrent()` / `isNotCurrent()`, `isDrawerOpened()` / `isDrawerClosed()` |
| `~` selected tab | `hasSelectedTab("Invoices")` |
| `~` a grid's row count, a message list's message count | `hasRowCount(13)`, `hasMessageCount(4)` |
| `~` a rename alone | `exists()` on the new name's lookup |
| `~ row …` (a grid's row, [#828](https://github.com/parttio/unified-testing-tool/issues/828)) | `hasCellText("Email", "ada@lovelace.org")` for each changed cell, `hasDetailsOpen()` / `hasDetailsClosed()`, on the row named as after the action: `page.find(UnifiedGrid.class).row().withCellText("Name", "Ada")`, or `row(2)` |
| `+ row …`, `- row …` | `exists()`, `doesNotExist()` on the row |
| `~ grid: selected …` | `isSelected()` on each selected row, up to 3; `row().selected()` with `hasCount(n)` for more, `doesNotExist()` for none |
| `~ grid: … sorted by …` | `assertThat(page.find(UnifiedGrid.class).column("Name")).isSortedDescending()` for each sorted column |
| `~ grid: 120 → 11 rows (+10, -49, ~0)` (more row lines than the cap) | `hasRowCount(11)` |

- **A grid's columns** that changed get no suggestion: the grid's line names only the headers with text. Assertions on several rows or columns are one line, separated by `; `.
- **An action whose only change is the one it states itself**, such as the value `fill` typed, is Asserted with nothing to suggest.
- **One call per changed state**, chained on one line: `assertThat(page.find(UnifiedButton.class).withText("Save")).isDisabled().hasValue(..)`. A state the component's assertion has no method for, such as `read-only`, gets no call, and a line none of whose states has one gets no suggestion. A navigation is exempt from the Assertion Status, so a new path has none.
- **The lookup** is the page-level one the [Findable View](#findable-view) prints for the component, in the view after the action (before it, for one that vanished): the best filter whose value only it has among the components of its type, or the bare `page.find(UnifiedGrid.class)` when it is the only one. One that nothing of its own singles out is looked up through its nearest container that has a lookup, when no other component of its type there has its best filter's value: `page.find(UnifiedDialog.class).withHeaderTitle("Edit line").find(UnifiedTextField.class).withLabel("Total")`. Otherwise, and for a clickable plain HTML component, it gets no suggestion.
- **The value as it was seen**, clocks and counters included: the author decides whether to pin it. A Secret Value is never suggested: a value or a filter value the test declared secret gets no call, and no lookup by it.
- **Cost.** The batched view keeps what each lookup is made of, the Wrapper type and its filters' values it already read, and computes no lookup. When the test method returns, the lookups are computed only for the View Changes with No assertion, from the views their View Diffs compared: no round trip.
- **A Misplaced Assertion** suggests `move it before step 4, or assert what click button “Save” changed`.
- **Where it shows:**

  ```
  4  click button “Save”   ⚠ Partly asserted (1/3)
     ~ text field “Total”: “30” → “35”   No assertion
       suggest: assertThat(page.find(UnifiedTextField.class).withLabel("Total")).hasValue("35")   after OrderTest.java:42
     + notification “Saved 3 × Alan”
  ...
  7  see text field “Name” with value “Alan”   ⚠ Misplaced assertion: click text field “Name” didn't change it
       suggest: move it before step 6, or assert what click text field “Name” changed
  ```

  - `user-steps.txt` and `summary.md` (for the scenarios the pull request changed): an indented `suggest:` line under each listed View Change with No assertion that has one, not counted in the cap of 10, naming where to paste it: after the line of the action that made the change (its call site); under a Misplaced Assertion's line, its own. The CI log of a passing test leaves them out with the View Changes.
  - `user-steps.json`: `suggestion` on the View Change and on `misplacedAssertion` ([above](#user-stepsjson-schema-version-1)), also for the View Changes beyond the first 10.
  - `report.html`: the line under the View Change, with a copy button; the Misplaced Assertion's under its amber line.

## Style rules

An opt-in module, `unified-test-archunit` (test scope, in the BOM), checks the style in a plain `@Test`:

```java
class UnifiedStyleTest {
    @Test
    void followsTheUnifiedStyle() {
        UnifiedStyleRules.ALL.check(new ClassFileImporter().importPackages("com.example"));
    }
}
```

| Rule | Fails when |
|---|---|
| Scenario sentence | a `@Test` in a Unified UI Test has no `@DisplayName` and its class no `@DisplayNameGeneration` |
| No raw waits | `Thread.sleep(..)` or a Testing Tool's own wait API is called, except that Testing Tool's waits in code that declares it with `@RequiresTestingTool` (Escape Hatch code gets no automatic waiting) |
| Parity Check (`PARITY_CHECK`, not in `ALL`) | a class or method with `@ParityCheck` navigates by route class, calls `isAt(..)`, uses `@UnifiedSpringBootTest`, depends on Flow view classes, or calls an Escape Hatch ([3. Navigation](03-navigation.md#in-a-parity-check), [ADR 0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md)) |
| Testing Tool code needs its Capability | a Unified UI Test class calls an Escape Hatch or depends on Playwright, TestBench or Browserless packages, directly or through its own helpers, without `@RequiresTestingTool` on the class or test method |

Suites with existing violations can wrap the rules in ArchUnit's `FreezingArchRule`. Everything bytecode can't check reliably stays in the guide: `all()` only in loops, no plain JUnit assertions on what the user sees, shared User Tasks rather than copies.

## The agent skill

`write-unified-ui-tests` is the one place agents learn this chapter. It ships in a jar, matching the API version. The recipe `AddUnifiedTestingSkill` (run by every Migration Recipe, or alone) writes it to `.claude/skills/write-unified-ui-tests/SKILL.md`, replaces an older stamped copy, leaves an unstamped (hand-edited) copy alone, and adds a pointer section to `AGENTS.md` (or to `CLAUDE.md`, see below).

The skill covers:
- the canonical forms;
- reading the project's `TESTING.md`, when it has one, before anything else;
- listing the scenarios first, each with its alternative and failure paths, and showing an inferred list to the person who asked before writing tests ([#720](https://github.com/parttio/unified-testing-tool/issues/720));
- reading the view class (and its translation keys) before writing a lookup;
- `@DisplayName`, comments and User Tasks;
- proving the test on every Testing Tool it allows (Browserless then Playwright, or only a browser for a browser-only suite, under Surefire or Failsafe), plus `UnifiedStyleTest` and `user-steps.txt` in the run's evidence directory; when the Testing Tools disagree, a second run with `compare-dir` to find the step where they part; `summary.json` for a run's verdict and its scenarios without a check; and each server or console line under a User Step, with `hasNoErrors()` for a scenario that should leave no error;
- reading the [View Diffs](#view-diffs) in `user-steps.txt` after a test passes: for each action that is not `✔`, pasting the [suggested assertions](#suggested-assertions) of the View Changes the scenario is about and no others, fixing or reporting a Changed nothing, and moving or replacing a Misplaced Assertion; the statuses never fail a test ([#834](https://github.com/parttio/unified-testing-tool/issues/834));
- reading a failure, its `Changed by`, the server log line under its step and its Step Target included, applying `Did you mean` with `ApplyDidYouMean` when a label changed on purpose, and replaying it through the Unified Console when its evidence isn't enough ([14. Replay](14-replay.md));
- reviewing a test: the scenario against its User Steps and the run summary's scenarios without a check, the code against the canonical forms, the runs, and what a change made to pass took away;
- reporting what the tests don't cover;
- when the Escape Hatch is acceptable.

How the recipe decides:

- **Stamp.** The shipped skill carries `<!-- unified-test-skill: write-unified-ui-tests <version> -->`, the release it came with (Maven resource filtering). A copy with an older version is replaced; one with the same or a newer version is left as it is; one without the line counts as hand-edited, is kept, and gets an OpenRewrite warning (`Markup.Warn`) naming how to take the shipped one.
- **`AGENTS.md`, or `CLAUDE.md`.** The pointer is a section between `<!-- unified-test: write-unified-ui-tests -->` and `<!-- /unified-test -->`, added at the end or replaced where it is; the rest of the file is left as it is. It says which skill writes UI tests, since a project may also have Vaadin's `vaadin-browserless-testing`, whose Browserless Tests run on one Testing Tool and leave no User Steps ([#720](https://github.com/parttio/unified-testing-tool/issues/720)): ``UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.`` It goes in `AGENTS.md`. Claude Code reads `CLAUDE.md`, not `AGENTS.md`, so a project with a `CLAUDE.md` and no `AGENTS.md` gets it in `CLAUDE.md` instead, and no `AGENTS.md` ([#365](https://github.com/parttio/unified-testing-tool/issues/365)). A project with neither gets `AGENTS.md` with the section and a `CLAUDE.md` holding only `@AGENTS.md`, the line that makes Claude Code import `AGENTS.md` ([#700](https://github.com/parttio/unified-testing-tool/issues/700)). With both files, only `AGENTS.md` gets it; the `CLAUDE.md` is left as it is.
- **`TESTING.md`.** A project's own test rules go in `TESTING.md`, next to the `AGENTS.md` or `CLAUDE.md` that holds the pointer: which base class and test users to use, which Testing Tools to run, naming, how to start the application ([#699](https://github.com/parttio/unified-testing-tool/issues/699)). The skill's first step reads it; its rules add to the skill and win where the two differ. The recipe never creates or edits it. When it exists, the pointer section gets a line linking it, ``Project test rules: `TESTING.md`.``, and the repository root's section, when the skill is below, gets ``Project test rules for `app/`: `app/TESTING.md`.`` under that build's line. A run adds or drops the line as the file appears or goes, and changes nothing otherwise. An example is in the [guide](../guide/for-agents.md#your-projects-rules).
- **Where.** It writes where the build is, and only where there are Java sources ([#705](https://github.com/parttio/unified-testing-tool/issues/705)). It writes at the repository root when the root holds a build file (`pom.xml`, Gradle) or the skill already. Otherwise it writes at each outermost build root below: a directory with a build file and none in a directory above it. A multi-module build gets one copy, at its parent, and two builds side by side get one each. With no build file anywhere, a root `AGENTS.md` or `CLAUDE.md` makes the root the place. When the skill goes below the root and the root has an `AGENTS.md` or a `CLAUDE.md`, that file also gets the marked section, pointing down with a line per build: ``UI tests in `app/` are Unified UI Tests: to write, fix or review one, follow `app/.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.`` An agent started at the repository root reads that file first, and reads a nested one, or finds a nested skill, only after it touches files there. No root file is created for it. A root that already holds the skill, from an earlier release, keeps it there. `AddMigrationMarkersSkill` writes `resolve-migration-markers` into the same places, and at the repository root when there are none.

A second `skill-eval` suite (`unified-test-rewrite/skill-eval/writing/`, `scripts/eval-writing-skill.sh`) scores it: prose scenarios in, tests out, judged on compiling, passing on two Testing Tools, the style rules, intent share and no Escape Hatch. `resolve-migration-markers` defers to it for style.

### What an agent reads

- **The skill**, above, installed in the project.
- **The [Findable View](#findable-view)**: `page.describe()` while writing a test, and `failure.view.txt` after a failure, for lookups that match what is on the page.
- **The API reference**: `META-INF/unified/api-reference.md` in the `unified-test-api` jar, so it is of the version the project uses and needs no network. Every Wrapper with its filters, actions, reads and checks, and the page's. Generated from the Wrapper interfaces and `UnifiedAssertions`; a test of the build fails when the file is not what the code says. The docs site has the same page.
- **The docs site** for agents: `llms.txt` at its root (one link per page, to the page as Markdown with its code examples included; the specification and the ADRs under *Optional*), and `llms-full.txt` (the home page, the API reference, the developer guide and the glossary in one file). Written by the site's build from its navigation.

## Moving to this chapter

A clean break, since the API is alpha: no deprecation release and no Upgrade Recipe. The release that implements ADR 0007 also moves the Migration Recipes and their golden pairs, the demo tests, the custom Wrappers, `resolve-migration-markers`, the guide and chapters 4–9. The Migration Recipes' `first()` rule is amended in [ADR 0004](../adr/0004-test-migration-openrewrite-recipes-then-agent-skill.md).

### Earlier chapters

[4. Locating](04-locating.md), [5. Waiting](05-waiting.md), [6. Wrappers](06-wrappers.md), [7. Grid](07-grid.md), [8. Escape Hatch](08-escape-hatch.md) and [9. Capabilities](09-capabilities.md) follow this chapter: lookups without a terminal, counts and absence as retrying assertions, filter mixins, `row()`, failures as in [Failures](#failures), gap lines and the style rule for Escape Hatch calls.

## Settings

| Setting | Default |
|---|---|
| `vaadin.testing.user-steps.log` | `failed` (or `all`, `none`) |
| `vaadin.testing.user-steps.github-summary` | `true`: append `summary.md` when `GITHUB_STEP_SUMMARY` is set |
| `vaadin.testing.user-steps.changed-since` | in a PR, `origin/$GITHUB_BASE_REF`; otherwise unset |
| `vaadin.testing.user-steps.baseline-dir` | unset; the Base Run's evidence directory |
| `vaadin.testing.user-steps.compare-dir` | unset; the evidence directory of a run of the same tests on another Testing Tool: the run summary says which scenarios differ between the two |
| `vaadin.testing.user-steps.server-log` | `warn`: the application's warnings and errors under the User Step during which they were logged; `error`, or `off` |
| `vaadin.testing.user-steps.snapshots` | `false`; `true`: a snapshot of the page after every User Step |
| `vaadin.testing.findings.no-check`, `vaadin.testing.findings.errors`, `vaadin.testing.findings.unnamed` | `report`; `fail`: a passing test without a check, that logged an error `hasNoErrors()` counts, or that showed an Unnamed Control, fails when it closes, with a failure that names the Finding and the setting. A scenario that used the Escape Hatch is never failed for want of a check ([ADR 0037](../adr/0037-a-finding-fails-a-passing-test-only-by-its-own-setting.md)) |
| `vaadin.testing.view-diffs` | `on`: a view just before every action User Step and when the test method returns, for each action's [View Diff](#view-diffs); `off` takes none. A Replay turns it on |
| `vaadin.testing.playwright.trace` | `off`; `on` or `on-failure`: keep Playwright's trace, grouped by User Step |
| `vaadin.testing.video` | `off`; `on`: a [Video Walkthrough](#video-walkthrough) of every test on Playwright, served after the run |

## Requirements on Testing Tool adapters

- Let the core list Near Misses: re-run a lookup without its user-facing filters, and read `label`, text, `placeholder`, `data-testid` and the accessible name of each candidate. For the Findable View, also say whether each is an internal part of another component (`ElementFacts.internalPart()`), and its own `data-*` attributes but `data-testid` (`ElementFacts.data()`, [#547](https://github.com/parttio/unified-testing-tool/issues/547)), and its own `id` as a browser reads it, an `@Id` binding's on Browserless (`ElementFacts.id()`, [#609](https://github.com/parttio/unified-testing-tool/issues/609)). For the Findable View's states and View Diff keys, read in the same round trip each component's state (`ElementFacts.state()`) and the Flow state node it is bound to, or its nearest bound host's (`ElementFacts.node()`): Browserless from the element's `StateNode`, a browser through Flow's client (`getNodeId`, `getUIId`). An adapter that leaves the state out has the core read it through the Unified Element, one read each ([#826](https://github.com/parttio/unified-testing-tool/issues/826)). For a View Diff's containers, read with them the Flow state nodes of the bound elements around each one, nearest first, without the UI's (`ElementFacts.ancestors()`): Browserless from the component's parents, a browser through Flow's client up to `<body>`, a notification's card inside its notification. An adapter that leaves them out gets a View Diff that lists the insides of a dialog that appeared one by one ([#827](https://github.com/parttio/unified-testing-tool/issues/827)). For a View Diff's grid rows, read a grid's loaded rows, without scrolling, loading or waiting, each with Flow's data key, its index, the text of each column `columnHeaders()` lists (null for one it can't read), and whether it is selected and its details open, and the sort order: a browser in the facts script, with the grid's summary (`ElementFacts.State.rows()`, `BrowserQueries.GRID_ROWS`), Browserless through `GridAccess.loadedRows()`. An adapter that reads neither gets a View Diff that compares the grid by its summary ([#828](https://github.com/parttio/unified-testing-tool/issues/828)).
- Find many lookups at once when that is cheaper than one by one (`AdapterSession.findEach`, whose default runs `find` for each): Browserless in one walk of the component tree, a browser by first asking the page which of them can match (`BrowserQueries.PRESENT`).
- Expose the accessible name through the Unified Element.
- Give grid row and column actions the same Auto-Wait as every other action.
- Provide failure evidence for the failed User Step (`AdapterSession.writeFailureEvidence`): a screenshot in a browser, the component tree on Browserless, marking the Step Target the core passes in.
- When asked, write a snapshot after a User Step (`AdapterSession.writeStepSnapshot`): a viewport screenshot in a browser, the component tree on Browserless, marking the Step Target the core passes in.
- Both return `Evidence`: the files written and, for a screenshot, the Step Target's `Highlight` (`Highlight.of(..)` turns a box in pixels into clipped fractions of the image; `Highlight.gone()` when it is no longer shown). Measure without waiting, and never let a highlight cost the screenshot. Never change the page to mark it.
- An adapter with a trace of its own groups it by User Step (`tracesSteps`, `stepStarted`, `stepEnded`) and keeps it in the test's evidence directory when the test ends (`testEnded`). All four default to doing nothing.
- For the scenario a Replay replays (`AdapterContext.replay()`), record every kind of evidence it can, whatever the settings: a trace, the network requests, every console message with its level (`consoleMessages`, which defaults to the errors only). Say what it can't record, and why, in `leftOutOfReplay`; the default says it records none of them.
- *(unreleased)* When `AdapterContext.video()` gives a Viewport, record the test's first window at that size, and give the start of the recording as a `System.nanoTime()` (`AdapterSession.videoStartNanos()`) and the Step Target's box in fractions of its frame (`AdapterSession.videoBox`), the core asking for it when a step singles the component out. Write the recording to `video.webm` in the test's evidence directory by the time `close()` returns (Playwright writes its video only once the browser context is closed). An adapter that gives no start records none, and the report says so ([Video Walkthrough](#video-walkthrough)). Only Playwright's does.
