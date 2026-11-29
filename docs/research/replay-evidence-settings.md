# Which settings does a Replay read back from the evidence to rebuild the failed run?

Research for [#738](https://github.com/parttio/unified-testing-tool/issues/738), on the map [#734 Replay](https://github.com/parttio/unified-testing-tool/issues/734). It also feeds [#762](https://github.com/parttio/unified-testing-tool/issues/762) (start a Replay from a failure in CI) and [#763](https://github.com/parttio/unified-testing-tool/issues/763) (stop before any User Step chosen in the report).

Researched 2026-11-29 against `origin/main` at `44dc8b3`. Local sources only. `api/…` stands for `unified-test-api/src/main/java/com/vaadin/testing/unified/…`, and `spec 12` for `docs/spec/12-readable-tests.md`.

## Answer in short

- **The evidence names the scenario and the Testing Tool well.** `user-steps.json` has `testClass` (binary name), `testMethod`, `displayName`, `tool` and, in a browser, `viewport` with `fixed`. `summary.json` has the run's `tool`, `commit` and `uncommittedChanges`, and per scenario `evidenceDir`, which is the only place that carries a parameterized test's invocation number (`savesAll[2]`).
- **The evidence names no settings.** No `vaadin.testing.*` value is written as a field. The browser appears only inside the failure message's `Tool` line (`playwright (chromium)`), and the timeout only inside its `Waited` line. The Base URL, Spring profiles, test arguments, seeds and tool versions are not recorded anywhere.
- **Most settings don't need to be read back.** A Replay sets the reporting and evidence settings itself (decided on #734: every kind of evidence on, timeouts off, a visible browser). What it must match are the few settings that change what the application or the test does: the browser, the Base URL when it is not Spring's random port, `browserless.view-packages`, `browserless.route-errors-to-session`, `layout-findings`, `user-steps.ignored-errors` and `selenium.reuse-browser`. These are in the project's own files at the tested commit, unless the CI job passed them with `-D`. The evidence can't tell which.
- **Some things can never be rebuilt from evidence:** what earlier tests left in the database or the session (the Replay runs one scenario alone), external services, the clock, the test's own randomness, the uncommitted diff itself (only its fingerprint is kept), untracked files, and the CI machine (browser build, JDK, fonts, CPU speed).
- **A step can be named by its `index`**, such as `2.1`, which the report already shows. It is stable across runs of the same code when the scenario's control flow is the same. It is not stable when the test branches (on the Testing Tool, on data, on time) or when the code changes. So a stop point should carry the step's `index` and its `text`, and the Replay should check that the step it stops before has the same text.

## 1. What the evidence records today

### `user-steps.json` (one per test, schema version 1)

Written by `UserStepsReport.json()` (`api/internal/steps/UserStepsReport.java` L229–285), schema in spec 12 § "`user-steps.json`, schema version 1".

| Field | What a Replay gets from it | Source |
|---|---|---|
| `testClass` | binary name, `demo.EditPersonTest`, `UsersTest$AsAlice` for a nested class | L230; `UnifiedExtension.testId` uses `getRequiredTestClass().getName()` (`api/internal/junit/UnifiedExtension.java` L104–108) |
| `testMethod` | the method's name, **without** parameter types and **without** the invocation number | L231; `getRequiredTestMethod().getName()` |
| `displayName` | `@DisplayName` or the method name; for a parameterized or repeated invocation, JUnit's invocation name, masked (ADR 0014) | L232; `UnifiedExtension.displayName` L112–116 |
| `tool` | `browserless`, `playwright` or `selenium` | L233 |
| `viewport` | `name`, `width`, `height`, `fixed` (declared with `@Viewport`); browsers only. It is the Viewport the test started at; a later `setViewport` is a User Step | L234–240; `StepRecorder.viewport()` L821 |
| `startedAt`, `durationMs`, `status`, `stepCount` | when and how it ended | L242–245 |
| `failure.stepIndex`, `failure.stepNumber` | the failed User Step, left out when the test failed outside one | L258–260 |
| `failure.message` | the whole failure message, masked. For a `UnifiedAssertionError` it holds the `Tool` line with the browser and the `Waited` line with the timeout and where it came from | L256; `TestRun.toolName()` (`api/internal/TestRun.java` L177–186); `FailureMessage` L51, L54 |
| `steps[].index`, `.number`, `.text`, `.window`, `.callSite` | each entry's tree position, order, words, window (`window 2`, `user bob`) and call site | L298–345 |

### `summary.json` (one per run, schema version 1)

Written by `RunSummaryJson` (`api/internal/steps/RunSummaryJson.java` L31–169), schema in spec 12 § "`summary.json`, schema version 1".

| Field | What a Replay gets from it | Source |
|---|---|---|
| `tool` | the run's Testing Tool | L32 |
| `commit` | `git rev-parse HEAD`, 40 hex digits; left out without git | L44; `Revision.fromGit` (`api/internal/steps/Revision.java` L22–30) |
| `uncommittedChanges` | first 12 hex digits of the SHA-256 of `git diff HEAD`; left out when clean. Untracked files are not in it | L45; `Revision.fingerprint` L33–40 |
| `startedAt`, `durationMs`, counts | the run's time and verdict | L33–49 |
| `scenarios[].testClass`, `testMethod`, `displayName`, `status` | as in `user-steps.json` | L82–87 |
| `scenarios[].evidenceDir` | `EditPersonTest/savesAll[2]/`: the simple binary class name, the method and, for the n-th invocation, `[n]` | L89; `TestLifecycle.evidenceDirName` (`api/internal/TestLifecycle.java` L399–405) |
| `scenarios[].failedStep`, `failure`, `evidence` | the failed step's text, the `failure` object, and the files (screenshot, tree, trace) | L163–169 |

`user-steps.json` has no commit, and `summary.json` has no browser and no Viewport. Neither file has a settings object.

### Outside the evidence directory

- **The CI log** prints `✘ <simple class> › <display name>   <tool> · <seconds>` and the steps (`UserStepsReport.text()` L67–71; `docs/guide/reports-and-failures.md` § The CI log). No method name, no browser, no commit.
- **The job summary** is `summary.md`, headed `### Unified UI Tests · <Tool> · n passed, …` (`RunSummary` L69; `docs/guide/ci-setup.md` L125).
- **The CI artifact** is the evidence directory, named `unified-evidence-<tool>` in the guide's workflow (`docs/guide/ci-setup.md` L64–69, L112–117, L128). Surefire's own XML reports are not in it.

## 2. Each fact a Replay needs

"Replay sets it" means the Replay doesn't read it back: #734 decision 3 and 5 turn timeouts off and every kind of evidence on, and decision 2 shows a visible browser.

| Fact | Recorded today? | Where (file, field) | Missing / gap | Can it be rebuilt? |
|---|---|---|---|---|
| Testing Tool | yes | `user-steps.json` `tool`; `summary.json` `tool` | — | yes. #739 decides whether the Replay uses it |
| Browser | partly | only in `failure.message`'s `Tool` line, `playwright (chromium)`, for a `UnifiedAssertionError` (`TestRun.toolName()` L177–186) | no field; absent for a plain `AssertionError`, for a passed test (#763), and in `summary.json` | yes, if added as a field (`AdapterSession.browserName()`, `api/spi/AdapterSession.java` L178) |
| Browser version, Playwright/Selenium/JDK/Vaadin versions | no | — | missing | only approximately: the local machine has its own |
| Viewport | yes, browsers | `user-steps.json` `viewport` (`name`, `width`, `height`, `fixed`) | not in `summary.json`; `fixed: false` with a size other than 1280×720 shows the run set `vaadin.testing.viewport` | yes |
| Test class | yes | `user-steps.json` `testClass` (binary name); `summary.json` `scenarios[].testClass` | — | yes |
| Test method | yes | `testMethod` | no parameter types; overloaded test methods can't be told apart (rare in JUnit) | yes |
| Display name | yes | `displayName` | masked for parameterized invocations (ADR 0014) | yes, but it is a label, not a selector |
| Invocation number of a parameterized or repeated test | partly | only in the directory name: `summary.json` `scenarios[].evidenceDir` (`savesAll[2]/`), and the `user-steps.json` path | no field in `user-steps.json` | yes, if the argument source gives the same order. Running only invocation n needs a JUnit unique-id selector, which Surefire's `-Dtest` can't express |
| Parameterized test arguments | no (only inside a default invocation display name, masked) | `displayName` | missing | only by re-running the same invocation at the same commit; arguments from a database, a file or time can differ |
| Signed-in user: `@WithMockUser`, `@WithUserDetails` | no | — | missing, but it is in the test's code | yes, from the code at the commit (`unified-test-spring/.../TestLogin.java` L42) |
| Signed-in user: through the login form, `openAsUser(..)` | yes, as steps | step `text` `sign in as “admin” in login`; entry `window` `user bob` | the password is never written (ADR 0025) | yes, the test's code signs in again |
| `vaadin.testing.tool` | yes | `tool` | — | yes |
| `vaadin.testing.timeout` | partly | `failure.message` `Waited  10 s (vaadin.testing.timeout)`, only for a failure that waited | no field | Replay sets it (off). Matters only to reproduce a timing failure |
| `vaadin.testing.base-url` and `@BaseUrl` / `BaseUrlProvider` | no | — | missing | Spring's random port: rebuilt by starting the app again. A fixed external URL: only if the same server is still there. `@BaseUrl` is in the code (ADR 0021) |
| `vaadin.testing.viewport` | indirectly | `viewport` with `fixed: false` | no field | yes |
| `vaadin.testing.browserless.view-packages` | no | — | missing; changes which routes and `@Tag` classes are found | from the project's config at the commit, unless passed with `-D` in CI |
| `vaadin.testing.browserless.route-errors-to-session` | no | — | missing; changes what a listener's exception does | same |
| `vaadin.testing.layout-checks`, `layout-checks.screenshots` | indirectly | a step's `layout` object shows checks ran | no field | Replay sets them (evidence) |
| `vaadin.testing.layout-findings` (`report`/`fail`) | no | — | missing; `fail` changes whether a step fails | from the project's config, unless `-D` |
| `vaadin.testing.user-steps.ignored-errors` | no | — | missing; changes whether `hasNoErrors()` passes | same |
| `vaadin.testing.user-steps.server-log` | no | — | missing | Replay sets it (#734 decision 5: DEBUG lines on) |
| `vaadin.testing.user-steps.snapshots`, `playwright.trace` | indirectly (`snapshot` fields, `trace.zip`) | — | — | Replay sets them (on) |
| `vaadin.testing.playwright.headless`, `selenium.headless` | no | — | — | Replay sets them (visible) |
| `vaadin.testing.playwright.executable`, `selenium.executable` | no | — | a path on the CI machine | not portable; the Replay uses the local browser |
| `vaadin.testing.selenium.reuse-browser` | no | — | missing; `true` shares one browser across tests | a Replay of one scenario starts a fresh browser either way |
| `vaadin.testing.evidence-dir` | implicitly | where the files are | — | Replay writes to its own `replay/` folder (#734) |
| `vaadin.testing.user-steps.log`, `github-summary`, `changed-since`, `baseline-dir`, `compare-dir` | no | — | — | not needed: reporting only |
| Commit | yes | `summary.json` `commit` | not in `user-steps.json`, so a lone `user-steps.json` doesn't say what code it is of | yes: check out the commit |
| Uncommitted changes | fingerprint only | `summary.json` `uncommittedChanges` | the diff itself is not kept; untracked files not covered | detectable (compare fingerprints), not rebuildable |
| Spring profiles, application properties, environment variables | no | — | missing; `@ActiveProfiles` is in the code, `SPRING_PROFILES_ACTIVE` in CI is not | partly: code yes, CI environment no |
| Random seeds | no | — | the Unified API has no randomness that changes a test's behaviour (the only `UUID.randomUUID()` is `TestLogin`'s token, `unified-test-spring/.../TestLogin.java` L68); a test's own `Random`, Faker data or a random JUnit method order is not recorded | no, unless the test fixes its seed |
| Step to stop before | yes | `failure.stepIndex`, `failure.stepNumber`; every entry's `index`, step `number` | — | yes, with the stability limits in § 4 |

## 3. What can never be rebuilt from evidence

- **State left by earlier tests.** Rows in a shared database, a Spring context cached across test classes, a Selenium browser reused across tests (`selenium.reuse-browser=true`), files. A Replay runs one scenario on its own, so a failure that depends on test order won't reproduce. The evidence records neither the order nor the other tests' effects.
- **External systems.** A server behind a fixed Base URL, mail, payment, third-party APIs. They answer differently later.
- **Time.** `startedAt` is recorded, but nothing sets the clock to it. Dates, time zones and anything "today" differ.
- **The uncommitted diff and untracked files.** Only a 12-digit fingerprint of `git diff HEAD` is kept (`Revision.java` L22–40); untracked files are not seen at all.
- **The test's own randomness**, unless the test seeds it.
- **The CI machine**: the exact browser build, OS, fonts, screen scale, CPU speed and network. Timing failures depend on them.

A Replay that doesn't fail at the same step can't tell these apart. #734 decision 2 already says it reports that, and decision 6 calls a passing Replay flaky.

## 4. Is a step's index stable across runs?

- `index` is the entry's position in the tree (`2.1`), given when the entry is added: a group when it starts, a User Step when it ends (`StepRecorder.nextIndex()` L147–149, `add(..)` L682). `number` counts User Steps only, in the order they finished (spec 12, Entries table).
- Run the same code with the same data and the same Testing Tool, and a deterministic scenario gets the same indices: retries inside a step don't add steps, and gaps (Escape Hatch, `waitUntil`) take no index.
- The indices **change** when:
  - the scenario's control flow changes: a test that branches on `page.hasRealBrowser()`, on data, or on what the page shows (`docs/guide/reports-and-failures.md` L371 says such tests take different User Steps on another Testing Tool);
  - the code changes: an added step renumbers the ones after it, which is why the Base Run diff compares steps "as lines without indices" (spec 12, Reports, Diff against the Base Run);
  - a failure ends the scenario early: steps after it never got an index, so a passing run has more steps than the failed one, but the same indices up to the failure.
- Steps in several windows are numbered in the order they finish, so concurrent windows could swap `number` values. `index` follows the tree, so prefer it.

So a stop point is the scenario plus `index`, with the step's `text` as a check: the Replay stops before the first step with that index, and says so if its text differs.

## 5. What #762 needs: one line pasted from CI

Minimum the line must carry to rebuild the run locally, without the artifact:

1. Test class (binary name) and method, plus the invocation number for a parameterized test (`EditPersonTest#savesAll[2]`, the form `evidenceDir` already uses, but with the full class name).
2. Testing Tool and browser (`playwright:chromium`). The browser is the gap: no field records it.
3. The Viewport, only when it is not `fixed` (the test's `@Viewport` gives it otherwise).
4. The step to stop before: `index` and, for the check, its text.
5. The commit and the uncommitted-changes fingerprint, so the Replay can warn when local code differs. Today these are only in `summary.json`, not per scenario.

What the line can leave out: the signed-in user, `@BaseUrl`, Spring profiles from `@ActiveProfiles` and the settings in the project's own files, because they come from the code at that commit. What it can't carry: settings the CI job passed with `-D` (`view-packages`, `route-errors-to-session`, `layout-findings`, `ignored-errors`, a fixed `base-url`). Either the evidence records them (a settings object in `summary.json`), or the line includes the ones that differ from defaults, or the Replay downloads the artifact. Data the CI database held can't be carried at all (§ 3).

The CI log and the job summary today carry the simple class name, display name and Testing Tool only (`UserStepsReport.text()` L67–71; `RunSummary` L69), so neither is enough on its own: the line has to be written for the purpose.

## 6. What #763 needs: a copy button per User Step

- **The scenario:** `testClass`, `testMethod` and the invocation number. `report.html` is written from the `user-steps.json` files and `summary.json` (spec 12, Reports), so it has class and method; the invocation number is only in `evidenceDir`.
- **The step:** its `index` (every entry has one except gaps), with its `text` as the check (§ 4). `number` alone fails for groups and Backend Steps, which have none.
- **Testing Tool, browser, Viewport:** as for #762. For a passed scenario there is no failure message, so the browser is recorded nowhere: the button can't name it until it is a field.
- **The commit:** in `summary.json` only; the button repeats it per scenario.

## 7. What a Replay would have to add to the evidence

Schema version 1 only adds fields compatibly (spec 12), so all of these fit in version 1:

- `user-steps.json`: `browser`; `invocation` (number); the run's `commit` and `uncommittedChanges`, so one file stands alone; optionally JUnit's `uniqueId`, which selects one invocation exactly.
- `summary.json`: `browser`; a `settings` object with the resolved `vaadin.testing.*` values that change behaviour (`timeout`, `base-url` when set, `viewport`, `browserless.view-packages`, `browserless.route-errors-to-session`, `layout-findings`, `user-steps.ignored-errors`, `selenium.reuse-browser`); and per scenario the `Replay` line #734 decision 1 asks for.
- Optionally the versions (Unified API, Vaadin, Testing Tool library, browser), so a Replay that passes can say what else differed.

## Not verified

- No test was run to look at real `user-steps.json`/`summary.json` files; the fields are from the writer code and spec 12.
- Whether JUnit's default invocation display name keeps the arguments after masking, and how a Surefire command line can run only invocation n.
- Whether `vaadin.testing.user-steps.server-log` changes what `hasNoErrors()` counts, or only what is shown.
- Whether a mid-test `setViewport` changes the recorded `viewport` field (the code keeps the start Viewport separately from `currentViewports`, `StepRecorder.java` L811–823, which suggests not).
