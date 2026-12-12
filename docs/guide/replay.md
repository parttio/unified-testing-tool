# Replaying a failure

A failure message and its evidence usually say why a step failed. When they don't, a **Replay** runs the scenario again, with every kind of evidence on, and holds it just before the step you choose: the failing one by default. You stand on the live page, look around, try lookups, and run the steps one at a time. A person drives it from a console page next to the browser; an AI Agent from the command line. Both are the **Unified Console**, with the same commands and the same answers ([ADR 0026](../adr/0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md)).

A Replay never starts by itself and never runs in CI. It starts from a **Replay line**, a build command printed with every failure.

## From a failure

[Getting started](getting-started.md#4-break-it) breaks `ProfileViewTest` by giving the Email field a label the view doesn't have. Its failure ends with the Replay line:

```
com.vaadin.testing.unified.UnifiedAssertionError:
  Failed at     User Step 3 of 3: fill text field “E-mail” with “alice@example.com”
  Expected      exactly one text field labelled “E-mail”
  Found         none
  Nearby        text field “Email”, text field “Name”
  Did you mean  find(UnifiedTextField.class).withLabel("Email")
  …
  Evidence      target/surefire-reports/unified-evidence/ProfileViewTest/savesName/  (failure.tree.txt, failure.view.txt)
  Replay        mvn test -Dtest='ProfileViewTest#savesName' -Dvaadin.testing.replay.step=3 -Dvaadin.testing.tool=browserless
```

Here `Did you mean` already gives the fix, and a Replay adds nothing. Replay when the evidence leaves the question open: the component is there in `failure.view.txt` but the step still fails, the failure happens only sometimes, or you want to see what the page did in the steps before.

Paste the line in the module's directory (the line has no `-pl`). The build runs the scenario up to User Step 3 and holds there:

```
Replay of a Browserless failure in a visible Playwright browser (chromium)
Replay held before User Step 3: fill text field “E-mail” with “alice@example.com”
  held step's lookup finds no match
  The held step's code: page.find(UnifiedTextField.class).withLabel("E-mail").setValue("alice@example.com")
  Send commands: java …/replay/ProfileViewTest.savesName/UnifiedConsole.java <command>   (step, run ['<code>'], simulate ['<code>'], bypass, finish, run-to <index>, describe, find '<lookup>', status, resume, end)
  Console page: http://127.0.0.1:42459/?token=1f18…
```

The line has the scenario's Testing Tool, browser and Viewport, the run's own `-D` settings, and `-Djunit.jupiter.execution.timeout.mode=disabled` when a JUnit timeout applies to the test. The fields of the line are in the spec, [The Replay line](../spec/12-readable-tests.md#the-replay-line).

## Where the line is

- **In the failure message**, as above, and in the CI log.
- **In `summary.md`** and the GitHub job summary, in a code block with a copy button, and in `summary.json` (`failure.replay`). See [Reading reports and failures](reports-and-failures.md).
- **On every step in `report.html`**, passing scenarios too: *Replay before this step* copies the scenario's line set to hold before that step. Use it to stand on the page a few steps before the failure, or to see a passing scenario's page.
- **From CI.** A line printed in CI also carries the commit CI ran (`vaadin.testing.replay.commit`) and where and how CI's run ended (`vaadin.testing.replay.origin`). Run it in a checkout of that commit; nothing is downloaded from CI. On another commit the Replay says so, and carries on:

  ```
  Replay: CI ran 3f2a9c1; you are on 8b04e77 with uncommitted changes. It may stop at another step.
  ```

  More in [Running in CI](ci-setup.md#replaying-a-ci-failure).
- **Every failure of the last run**, one after another: see [The last run's failed scenarios](#the-last-runs-failed-scenarios).

**On Gradle**, the line is `./gradlew test --tests '…' -Dvaadin.testing.replay.step=3 …`, and it works only once `build.gradle` forwards `-D` to the tests: add the snippet in [Running in CI](ci-setup.md#replaying-a-ci-failure). A Gradle Replay that runs to the end without printing `Replay held` means the snippet is missing.

## Another step, Testing Tool or browser

The line is plain text: edit it.

- **Another step:** change `-Dvaadin.testing.replay.step=3` to the index of any User Step or Backend Step, `2` or `2.1`, as `user-steps.txt` numbers them. A Backend Step runs as one unit: a Replay never holds inside one.
- **Another Testing Tool or browser:** change `-Dvaadin.testing.tool` and `-Dvaadin.testing.<tool>.browser`. A Selenium failure on Chrome, replayed on Firefox:

  ```
  mvn test -Dtest='EditPersonTest#renames' -Dvaadin.testing.replay.step=3 -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=firefox
  ```

  When it passes there, the verdict is `passed-elsewhere`, not `flaky`: only a pass on the same Testing Tool and browser says the test is flaky. Keep `vaadin.testing.replay.origin` when you edit a line from CI; the verdict compares with it.
- **One run of a parameterized test:** the line has `-Dvaadin.testing.replay.invocation=2` for its `[2]`.

## What a person sees

Without `vaadin.testing.replay.headless`, a Replay is a person's:

- **The page** opens in a visible window of the Testing Tool and browser that failed, held before the step. The step's target is **spotlighted** on the page, as in the report's screenshots. When the step's lookup finds no match or several, the build says so instead (`held step's lookup finds no match`, `… finds 3 matches`).
- **The console page** opens as a second window of the same browser: the held step, a button per command, a field for `find`, and the answers. *(unreleased)* It is the [Unified Report](reports-and-failures.md#the-html-report) in **live mode**, served by the Replay: the report's layout and components, with the console's controls on the held step. It needs no network: everything it loads comes from the Replay's own endpoint, and it sends nothing anywhere else ([#1036](https://github.com/parttio/unified-testing-tool/issues/1036)).
- **The console page's layout** *(unreleased)*: a top bar with the scenario, `Held before step 6 of 9 · Playwright · chromium`, and `finish`, `resume` and `end`; the **Scenario** steps in the report's side panel, one row per User Step and Backend Step under its User Task, ✓ for the steps that ran, ▶ for the held step and greyed for those to come, with the original run's failure on the step it failed at; the held step's card with **Run step** (below); and the tabs **Page now**, the Findable View after every step, and **Conversation**. The steps to come are the original run's, from its `user-steps.json` on this machine. A run that failed recorded nothing after its failure, so the steps after it, and the `of 9`, show once the Replay reaches them; without an earlier run, the sidebar lists the steps run so far, and says so. Beside the browser, below 830 px wide, the steps go above the rest instead.
- **The held step's card** *(unreleased)*: the step's own Java code in an editable box (read-only for a Backend Step), with a live line under it as you type, `Found: 1 · button “Save”`, `No match on the page` or `Can't read this lookup yet`. **Run step** runs the code as it stands, edited or not ([`run`](#trying-the-held-step-simulate-and-run)); with the **Simulate** switch on, the button simulates it instead: an action's four checks as badges, its target spotlighted and nothing done to it, or an assertion's result with expected and actual, the Replay still held. A lookup that finds no match or several lists its Near Misses from the Findable View under **Did you mean**: one click puts one in the code and simulates it. An edit shows *edited, differs from the test*, with **Copy line** and **Reset to the test's code**; once it ran and passed, the sidebar tags the step *edited*. Nothing is written to the test: `end` and `resume` ask first while an edit isn't copied. **Copy prompt** in the top bar copies the step, its failures, its code and your edit, and the page's Findable View, as one prompt for an AI Agent.
- **Page now** *(unreleased)*: the page's components in a grid, read from the Findable View after every step: kind (indented under the dialog or other listed component it is in), name, state and lookup. Filter it by text over kind, name and state, by the kinds on the page, and to **Interactive only**, which leaves out dialogs, notifications, message lists, layouts and plain text. A count says `5 of 8 components`. The held step's target's row is highlighted, with a *held step's target* badge. Click a row to put its lookup in the held step's code and simulate it *(unreleased)*. **Pick in browser** *(unreleased)*, beside the filters on Playwright and Selenium, finds a row from the page instead: hover the replayed browser, which outlines the component under the pointer, and click it. Its row is selected and scrolled to, and its lookup goes into the held step's code as a row click puts it. The click never reaches the application. Esc or a second press cancels.
- **The page after a step that ran** *(unreleased)*: click a step that ran in the **Scenario** sidebar, or press Enter on it, and **Page now** shows the page as it was right after that step in this Replay, under `The page after step 4 in this Replay, not the live page.`, with the step outlined. The filters work on it. Lookups, `step`, Simulate and Run still act on the live page, and **Back to the live page** returns to it. It is the Findable View the Replay kept right after that User Step (its `steps/004.view.txt`), not the original run's: it works for a CI failure too. A Backend Step has none of its own, so it can't be clicked ([#902](https://github.com/parttio/unified-testing-tool/issues/902)).
- **A failed step on the console page** *(unreleased)*: the held step's card shows the failure, `The Replay stays held before step 6. Edit and run again until it is green, or bypass it.`, and that the page is as the failed attempt left it, not rolled back. A **Bypass step 6** button shows only then ([When a step fails](#when-a-step-fails)); a step that returns a value the test uses can't be bypassed, and the card says so instead. The sidebar tags a step `edited` or `bypassed`, with ↷ for one bypassed ([#900](https://github.com/parttio/unified-testing-tool/issues/900)).
- **Run to here** *(unreleased)*: click a step still to come in the sidebar; the console asks `Run to step 9?`, and **Run** sends `run-to` for it: every step before it runs, and the Replay holds before it, or stops held at the first one that fails. The steps that ran and the held one aren't offered: going back to them is a new Replay. Steps after a failed original run's failure are listed, and offered, once the Replay reaches them ([#904](https://github.com/parttio/unified-testing-tool/issues/904)).
- **Conversation** *(unreleased)*: one collapsed line per command you send, newest first: ✓ or ✗, the command, the step it was sent at and the code, such as `✓ step · step 6`. Expand a line for the whole answer; a step's View Changes show as `+` (appeared), `-` (vanished) and `~` (changed) lines. With an AI Agent on the same Replay, its commands and notes come in between, marked *AI agent*, with your notes, who drives and the hand actions the Replay noticed ([Pairing with an AI Agent](#pairing-with-an-ai-agent)). A field at the bottom sends a note. The tab counts the lines. **Clear history** clears your own command lines (and keeps a command still waiting for its answer); the AI Agent's lines and the notes stay, and the Replay saves them. Your own lines are kept for as long as the console page is open, nowhere else.
- **Take over** *(unreleased)*: explore the application by hand from where the Replay is held ([below](#taking-over-to-explore-by-hand)).
- **Who drives** *(unreleased)*: once an AI Agent speaks on the Replay, the top bar says *You are driving* or *AI agent is driving*, with **Let the agent drive** or **Drive** ([Pairing with an AI Agent](#pairing-with-an-ai-agent)).
- **A Browserless failure** moves to a visible Playwright browser when `unified-test-playwright` is on the test classpath. Without it, the JVM is held on Browserless, the build prints the console page's URL to open in any browser, and `describe` marks the target's line with `← held step`.

Closing the console page doesn't end the Replay: the build prints its URL again. When the Replay ends, the page says so and names its report, the Unified Report of what the Replay recorded, which the test writes as it finishes: copy its path into the browser (a page served by the Replay can't open a file). That report is a page of the run's To-do: where it held and how it ended, its steps, what you tried on the page, the page when it ended and its video, with a way back to the To-do *(unreleased, [#1085](https://github.com/parttio/unified-testing-tool/issues/1085))*; see [A Replay's report](reports-and-failures.md#a-replays-report). Closing the browser ends it (`Replay of ProfileViewTest#savesName ended: the browser was closed`).

## The commands

The console page has a button for each. From a terminal, run the `Send commands` line the build printed, with one command:

| Command | Does | Answer |
|---|---|---|
| `describe` | the Findable View of the page as it is now, each component with the lookup that finds it; the held step's target marked `← held step` when it isn't spotlighted | `{"view": [lines]}` |
| `describe rows` *(unreleased)* | the same view as rows, for the console page's grid: every component, not cut at 100, each after the listed component it is in | `{"header": "…", "rows": [{"kind", "name", "state", "lookup", "depth", "interactive", "held"}], "notListed": […]}` |
| `describe rows after <index>` *(unreleased)* | the page as it was right after the User Step with that index ran in this Replay, as rows, from the view the Replay kept then, not the live page | as `describe rows`, with `"after": "2.1"`; for a step with no view kept, such as a Backend Step or one still to come, an `error` |
| `find '<lookup>'` | runs a lookup as the Findable View prints it (`page.find(UnifiedTextField.class).withLabel("Email")`) on the page as it is now: no action, no waiting, no User Step. Given a step's code, it runs the code's lookup only *(unreleased)* | `{"matches": 1, "found": [lines]}`, or `{"matches": 0, "didYouMean": [lookups]}` |
| `step` | runs the held step, and holds before the next one; when it fails, the Replay stays held before that same step, on the page as the failure left it *(unreleased)* ([below](#when-a-step-fails)) | `{"ran": "3", "result": "passed", "changes": ["+ notification “Saved Alan M. Turing”"], "heldBefore": "4", "next": …}`, or `"result": "failed"` with `failure`, `"heldBefore": "3"` and `"held": true`. `changes` is what an action changed, as `user-steps.txt` lists it under the step ([What each action changed](reports-and-failures.md#what-each-action-changed)): `[]` when it changed nothing, left out after an assertion or a Backend Step |
| `run ['<code>']` *(unreleased)* | without code, as `step`. With code, runs it in the held step's place, as the test would, and records it as that step, marked `edited` when it differs from the step's own code (below) | as `step`, with `edited`: the line to copy into the test |
| `simulate ['<code>']` *(unreleased)* | runs the held step's code, or the given code, so that the page sees nothing, and stays held (below) | `{"simulated": "…", "kind": "action", "lookup": {…}, "checks": […]}`, or for an assertion `"result": "passed"`, or `"failed"` with `expected` and `actual` |
| `bypass` *(unreleased)* | only after the held step failed: moves past it without running it again, and holds before the next one; the step is recorded `bypassed` ([below](#when-a-step-fails)) | `{"bypassed": "3", "heldBefore": "4", "next": …}`; before a failure, an `error` |
| `status` *(unreleased)* | where the Replay is held, with the held step's own code, and the scenario's steps, as the console page's sidebar shows them: each User Step and Backend Step with its `index`, `words`, `kind` (`action`, `assertion`, `backend`), User Task (`taskIndex`, `task`) and `state` (`ran`, `held`, `failed`, `toCome`), `originalFailure` on the step the original run failed at, and `marks` (`edited`, `retried`, `bypassed`) on a step the Replay changed; after a failure, `failure` and `bypassable` | `{"held": "before User Step 2.5: …", "code": "…", "steps": [{"index": "2.5", "words": "see text field “Total” with value “35”", "kind": "assertion", "state": "held", "taskIndex": "2", "task": "Order three"}, …], "stepsKnown": true, "heldStep": 6, "stepCount": 9}`; `stepsKnown` is false, with `stepsNote` saying why, when the steps to come aren't all known. After a failed run, the steps after its failure come from a run that passed under `vaadin.testing.user-steps.compare-dir` or `baseline-dir`, when there is one, each with `from` naming it *(unreleased)* |
| `finish` | runs to the end of the User Task the held step is in; stops held at the first failure *(unreleased)* | as `step`, without `changes` |
| `run-to <index>` *(unreleased)* | runs every step before the one with that index (`run-to 9`, `run-to 2.3`) and holds before it; stops held at the first failure. Only forward: a step that ran, or the held one, is refused, since going back is a new Replay | as `finish`; `ran` is the first step it ran |
| `take-over` *(unreleased)* | only in a person's Replay with a browser: the test runs no more steps, and you explore the application by hand while the Replay records the evidence ([below](#taking-over-to-explore-by-hand)). Afterwards only `describe`, `find`, `pick`, `status` and `end` are left | `{"takenOver": "3", "note": "…"}` |
| `resume` | runs the rest of the test without holding | `{"resumed": true}` |
| `end` | stops the test now | `{"ended": true}` |
| `end all` | only for [the last run's failed scenarios](#the-last-runs-failed-scenarios): stops this one and skips the rest | `{"ended": true, "endedAll": true}` |
| `note '<text>'` *(unreleased)* | adds a note to the Replay's conversation, from whoever sends it ([below](#pairing-with-an-ai-agent)); answered at once, while a step runs too | `{"noted": 4}`: its number in the conversation |
| `drive`, `let-agent-drive` *(unreleased)* | the person takes the drive, or hands it to the AI Agent; refused from the AI Agent and in a headless Replay | `{"driver": "person"}` |
| `conversation` *(unreleased)* | the whole conversation so far: each entry's `number`, `at`, `from` (`person`, `agent`), `kind` (`command`, `note`, `driver`, `hands`), `text`, and a command's `answer` | `{"driver": "person", "entries": […]}` |

`find` takes the lookups a test contains: strings in quotes, numbers, `true`, `false` and class literals, chained from `page.` (which may be left out, so a failure's `Did you mean` pastes as it is). It runs no other Java. *(unreleased)* It runs a grid's row and column lookups too, as the grid's view prints them: `page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing")` answers the row as `row 1: Alan Turing | alan@example.com`, and a miss answers the grid's texts in that column as lookups, closest first. `describe` adds a section per grid on the page, at most 3, with its columns and first 20 rows and the lookup that finds each, from `page.` ([#808](https://github.com/parttio/unified-testing-tool/issues/808)). There are no commands that act on the page by hand: the page stays the test's, until you [take over](#taking-over-to-explore-by-hand) *(unreleased)*.

The `ProfileViewTest` Replay above, from a terminal:

```
$ java …/UnifiedConsole.java describe
{"view": ["Findable view of “/profile” on browserless: 7 components", "text field “Name” = “Alice”             page.find(UnifiedTextField.class).withLabel(\"Name\")", "text field “Email” (required)           page.find(UnifiedTextField.class).withLabel(\"Email\")", "text field (no name; placeholder “Nickname”)  page.find(UnifiedTextField.class).withPlaceholder(\"Nickname\")", "button “Save”                           page.find(UnifiedButton.class).withText(\"Save\")", …]}
$ java …/UnifiedConsole.java find 'page.find(UnifiedTextField.class).withLabel("E-mail")'
{"matches": 0, "didYouMean": ["page.find(UnifiedTextField.class).withLabel(\"Email\")", "page.find(UnifiedTextField.class).withLabel(\"Name\")"]}
$ java …/UnifiedConsole.java find 'page.find(UnifiedTextField.class).withLabel("Email")'
{"matches": 1, "found": ["text field “Email” (required)  page.find(UnifiedTextField.class).withLabel(\"Email\")"]}
$ java …/UnifiedConsole.java step
{"ran": "3", "result": "failed", "failure": "UnifiedAssertionError: Expected exactly one text field labelled “E-mail”, found none", "heldBefore": "3", "held": true, "next": "User Step 3: fill text field “E-mail” with “alice@example.com”", …}
$ java …/UnifiedConsole.java end
{"ended": true}
```

### Trying the held step: `simulate` and `run`

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

The held step's own code is in `status` and in the build's output: `page.find(UnifiedTextField.class).withLabel("E-mail").setValue("alice@example.com")`, or `assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alice")` for an assertion. `simulate` and `run` take that code, or your edit of it: a lookup as the Findable View prints it, an action on it (`click()`, `setValue("…")`), or one assertion, `assertThat(<lookup>).has…(…)` or `is…()`. Anything else is answered `can't read this code`, and the Replay stays held. A step whose code the console can't write (a `where(..)` condition, a Wrapper from `all()`, an argument that is no string, number or boolean) has none: give the code yourself.

- **`simulate`** acts on nothing and records nothing. For an action, it runs the lookup on the page as it is now, checks its target is found and unique, visible, enabled and not covered, and spotlights it on the page; on Browserless, which has no layout and no page to draw on, `not covered` passes and the spotlight is skipped. For an assertion, it checks once, without waiting. A Backend Step can't be simulated: it runs as one unit.
- **`run`** runs the code on the test thread, as the test would, with Auto-Wait. On a pass, the Replay holds before the next step. Code that differs from the step's own is recorded as the step, with `"edited"` in the Replay's `user-steps.json`; the edit is never written to the test, so copy it from the answer.
- **A lookup that finds no match or several** answers with `didYouMean`, lookups from the Findable View. A candidate is offered, never put in the code's place.

```
$ java …/UnifiedConsole.java simulate 'page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com")'
{"simulated": "page.find(UnifiedTextField.class).withLabel(\"Email\").setValue(\"alice@example.com\")", "kind": "action", "lookup": {"matches": 1, "found": ["text field “Email” (required)  page.find(UnifiedTextField.class).withLabel(\"Email\")"]}, "checks": [{"check": "found and unique", "result": "passed"}, {"check": "visible", "result": "passed"}, {"check": "enabled", "result": "passed"}, {"check": "not covered", "result": "passed", "why": "Browserless has no layout: nothing covers a component"}], "spotlighted": false, "spotlight": "skipped: Browserless has no page to draw on"}
$ java …/UnifiedConsole.java run 'page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com")'
{"ran": "3", "result": "passed", "edited": "page.find(UnifiedTextField.class).withLabel(\"Email\").setValue(\"alice@example.com\")", "heldBefore": "4", …}
```

An edit that passes says what the test would need, not what it does: change the test, then run it as usual.

### When a step fails

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

A step that fails during a Replay, by `step`, `run` or `finish`, doesn't end it: the Replay stays held before that same step, on the page as the failed attempt left it ([#908](https://github.com/parttio/unified-testing-tool/issues/908)). The answer has the failure and `"held": true`, and the build prints `Replay held before User Step 3: …, which failed: …`. `describe`, `find` and `simulate` still answer. Then:

- **Run it again**, as it is (`step`, `run`) or edited (`run '<code>'`). The page isn't rolled back first, so the answer says `"retried": true` and that the page is as the failed attempt left it. A retry that passes moves on; one that fails stays held before the step again. The step is recorded once, marked `retried` (and `edited` when its code changed).
- **`bypass`** moves past it without running it again, and marks it `bypassed`. It is refused until the held step has failed.
- **`end`** reports the test as it was: it fails with that step's failure. `resume` runs the step again and the rest without holding.

None of these makes the test pass: a Replay with an edited, retried or bypassed step has the verdict `passed-with-changes`, never `flaky` or `passes-locally` ([The evidence and the verdict](#the-evidence-and-the-verdict)).

A mistake gets an `error` answer and leaves the Replay held:

```
$ java …/UnifiedConsole.java find 'withLabel(Email)'
{"error": "the lookup can't be read at character 11, “Email)”: “Email” in the arguments of withLabel is Java the console can't run: give strings in quotes, numbers, true, false or X.class"}
$ java …/UnifiedConsole.java finish
{"error": "the held step is in no User Task; use step or resume"}
```

## Taking over to explore by hand

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

A test's first steps are good set-up: sign in, open a view, fill two steps. From there you may want to click around to find a new use case or a bug. Hold the Replay where you want to start (`-Dvaadin.testing.replay.step=3`, or **Run to here**), then press **Take over** in the console page's top bar and confirm ([#937](https://github.com/parttio/unified-testing-tool/issues/937)).

- **The test runs no more steps.** The browser window is yours: click, type and navigate in the application as you like. The held step never runs, and `step`, `run`, `simulate`, `bypass`, `finish`, `run-to` and `resume` are refused. **Page now**, `describe`, `find` and **Pick in browser** still read the page as it is, and `end` ends the Replay. Taking over can't be undone.
- **The evidence keeps recording.** Each time the page settles, a second after your last hand action, the Replay records a moment: the time, how many hand actions there were, a screenshot, what changed on the page since the moment before (as View Changes), and the server log lines and browser console messages since then. The console page counts them: `Taken over before step 3 · 4 moments recorded`. The last moment, when the Replay ends, takes what was logged since.
- **In the Replay's report**, the moments follow the steps under *Taken over before step 3*, in the order they happened; `user-steps.txt` lists them after the steps, and `user-steps.json` has them as `replayEvidence.takenOver`. The steps before it, with the Replay line and the step you took over at, are how a bug you found is reproduced.
- **It needs a browser a person sees**: Playwright or Selenium, or Browserless when `unified-test-playwright` is on the classpath. A headless Replay, an AI Agent's `UnifiedConsole.java`, and the [last run's failed scenarios](#the-last-runs-failed-scenarios) don't offer it.
- **The verdict is `taken-over`**: the test has no pass or fail of its own after it. Your hand actions aren't recorded as User Steps, and no test is written from them.

## Pairing with an AI Agent

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

A person's Replay can be shared with an AI Agent: the agent sends commands through the Replay's `UnifiedConsole.java` while the person watches the console page ([#905](https://github.com/parttio/unified-testing-tool/issues/905)).

- **One drives at a time.** The Driver alone runs the commands that act: `step`, `run`, `simulate`, `bypass`, `finish`, `run-to`, `resume` and `take-over`. Both read and talk (`describe`, `find`, `status`, `pick`, `note`) and either can `end`. The person drives first, unless the line says `-Dvaadin.testing.replay.driver=agent`; a headless Replay has no person, so the AI Agent drives it.
- **Only the person changes who drives**, with **Let the agent drive** and **Drive** in the top bar (or `let-agent-drive` and `drive`). While the AI Agent drives, the console page's acting buttons are off and `end` stays. A command the other side sends is refused with who drives and what to do: the AI Agent is told to ask with a `note`. A change of Driver applies to the next command: one already running finishes.
- **The conversation** is the AI Agent's commands, the notes of both sides, every change of Driver and the hand actions below, in order. A command the person sends from the live panel of the [served report](reports-and-failures.md#the-review-server) is in it too, marked *from the report*, reads included, since the console page has no line of its own for it *(unreleased, [#1068](https://github.com/parttio/unified-testing-tool/issues/1068))*. The console page shows it in its **Conversation** tab and sends notes from it. The AI Agent hears the person in its next answer: under `fromPerson`, what the person said or did since its last one, such as `"note: try the Name field first"`.
- **The page isn't locked.** The person may click in the held page while it is held; the Replay counts those hand actions before each command that runs. Both sides get a `warning` (`the page was used by hand before step 3: it may no longer be the test's`), the step is marked in the sidebar, and a pass after it is `passed-with-changes`.
- **Saved with the evidence**: `conversation.json` in the Replay's directory, the answers included, with the test's secrets masked; *What you tried on the page* in its `report.html`, each command with its answer *(unreleased, [#1085](https://github.com/parttio/unified-testing-tool/issues/1085))*, and a *Conversation* section after the steps of its test details; `replayEvidence.driver`, `handActionsBefore` and `conversation` in its `user-steps.json`; `driver` and `handActions` in the `replay` object of its `summary.json`.

## For an AI Agent

An AI Agent sees no screen. Alone, it adds `-Dvaadin.testing.replay.headless=true` to the line, runs the build in the background, and waits for `Replay held` in its output:

```
mvn test -Dtest='ProfileViewTest#savesName' -Dvaadin.testing.replay.step=3 -Dvaadin.testing.tool=browserless -Dvaadin.testing.replay.headless=true
```

No window opens, there is no console page, and a Browserless test stays on Browserless, the fastest. Commands go through `UnifiedConsole.java`, a single-file Java program the Replay writes into its own directory with the port and token inside: it needs only the project's JDK. The [`write-unified-ui-tests` skill](for-agents.md#the-skill) teaches the whole recipe: evidence first, then a Replay, always ended, and a flaky test reported rather than patched.

## How the console reaches the browser

The console never touches the browser. The console page and `UnifiedConsole.java` send text commands over HTTP to the test JVM. The test thread, held inside the Replay, runs each one and drives the browser through **the same Testing Tool connection the test itself uses**:

```mermaid
flowchart LR
    subgraph you["You"]
        page["Console page<br/>(a window of the same browser)"]
        cli["UnifiedConsole.java<br/>(an AI Agent)"]
    end
    subgraph jvm["Test JVM (mvn test, gradle test)"]
        endpoint["Console endpoint<br/>JDK HttpServer, 127.0.0.1"]
        held["Test thread,<br/>held before the step"]
        tool["The test's Testing Tool session"]
    end
    subgraph browser["Browser"]
        app["The application's page"]
    end
    page -- "POST /command + token" --> endpoint
    cli -- "POST /command + token" --> endpoint
    endpoint -- "queue, wait for the answer" --> held
    held -- "the test's own calls" --> tool
    tool -- "Playwright protocol / WebDriver HTTP" --> app
```

- **The endpoint** is the JDK's own HTTP server, on `127.0.0.1` and a random port, with a token per Replay. It answers only a `Host` of `127.0.0.1` or `localhost`, and sends no CORS headers, so a site in another tab can't drive it.
- **The console page** opens in the same browser only so you see it beside the application: a separate context on Playwright, sharing no cookies with the test, or a new window of the same driver on Selenium. It is a web page loaded from the endpoint; clicking **Step** in it moves the other window because the request goes round through the test JVM.
- **On Browserless** there is no browser: the test thread calls Browserless in the JVM, and the console page opens in any browser you like.

Going to the next step means letting the held test thread run until the next User Step starts, and holding it again there. **Step**, held before User Step 3:

```mermaid
sequenceDiagram
    participant C as Console page
    participant E as Console endpoint
    participant T as Test thread (held)
    participant B as Browser
    C->>E: POST /command "step"
    E->>T: queue the command, wait for its answer
    Note over T: takes it within 250 ms, removes the spotlight, returns from the hold
    T->>B: the test's next line: fill text field “Email” (Playwright or Selenium, Auto-Wait included)
    Note over T: User Step 4 starts: the Replay holds again and spotlights its target
    T-->>E: {"ran": "3", "result": "passed", "heldBefore": "4"}
    E-->>C: HTTP 200 with that answer
```

A command that lets the test thread go (`step`, `run`, `finish`, `run-to`, `bypass`) is answered only when it is held again, or when the test ends. The others (`describe`, `find`, `simulate`, `status`) are answered while it stays held. While held, the test thread also works on the page through the Testing Tool: it injects the spotlight script, keeps open notifications open *(unreleased)*, and every 250 ms checks that the browser is still open.

## The last run's failed scenarios

To go through every failure of a local run, run the build again with the same settings and one more:

```
mvn test -Dtest='ProfileViewTest' -Dvaadin.testing.replay.failed=true
```

It reads the failed scenarios from the last run's `summary.json` in the evidence directory and replays them one after another, each held before the step its Replay line names. Every other Unified UI Test is skipped (`Not a failed scenario of the last run`):

```
Replay of the last run's 1 failed scenario, one after another: ProfileViewTest#savesName before step 3. end or resume goes on to the next one; end all skips the rest
Replay of the failed scenario ProfileViewTest#savesName, held before step 3
Replay held before User Step 3: fill text field “E-mail” with “alice@example.com”
  held step's lookup finds no match
  Send commands: java …/replay/ProfileViewTest.savesName/UnifiedConsole.java <command>   (step, run ['<code>'], simulate ['<code>'], bypass, finish, run-to <index>, describe, find '<lookup>', status, resume, end, end all)
```

`end` or `resume` goes on to the next failed scenario, which holds with its own `UnifiedConsole.java`; `end all` skips the rest, and the console page has an *end all* button. The selection happens inside the JUnit run, so it works the same under Surefire, Failsafe and Gradle (with the snippet). A Replay writes no `summary.json` of the run, so the list stays the last run's until the next ordinary run. A failed scenario that failed before its first step has nothing to hold before, and is skipped too.

## How a Replay ends

- **`end`**: the test stops at once. A test stopped before its end is reported as an error, `Replay ended: ended by the end command`, so the build fails whatever the scenario would have done; read the verdict, not the build's result. Held before a step that failed, `end` lets that step's failure go on instead *(unreleased)*. The header still says where it held, though that step never ran: `…, held before User Step 3 of 3`.
- **`resume`**: the test runs to its end, and the build passes or fails as the test does. A failure in a Replay prints its own Replay line, with the Testing Tool it ran on.
- **Taken over** *(unreleased)*: `end`, the idle timeout, closing the browser or stopping the build end it, as below; a hand action in the browser counts as activity, so the idle timeout doesn't end it while you explore.
- **The idle timeout**: with no command for 15 minutes (`vaadin.testing.replay.idle-timeout`), it ends as `end` does: `Replay of ProfileViewTest#savesName ended: no command for 15 min`. Among the last run's failed scenarios, it also skips the rest.
- **The browser closed**, in a person's Replay; or the build stopped (Ctrl+C). `console.json` and `UnifiedConsole.java`, which hold the token, are deleted in every case.
- **The step never reached**: the test passed or failed before it, and nothing was held:

  ```
  Replay of ProfileViewTest#savesName: the test passed before reaching step 9; nothing was held
  ```

### Timeouts

The Unified API's timeouts count only during a call, so none fires while a Replay is held, and `step` waits as the test does. Open notifications stay open while it is held *(unreleased)*: a notification that would close after 5 seconds is still there for `find`, `describe` and the held step however long you look, and closes 5 seconds after the Replay lets the test go again. The page's other timers keep running. A JUnit timeout would fire: the line switches it off. A fork timeout of Surefire or Failsafe below 15 minutes (`forkedProcessTimeoutInSeconds`, none by default) can kill a held Replay: raise it, or add `-Dsurefire.timeout=0` (`-Dfailsafe.timeout=0`) to the line when the POM sets it through that property.

## The evidence and the verdict

A Replay writes into a directory of its own, `<evidence dir>/replay/<Class>.<method>[n]/`, and never changes the run it replays. The next Replay of the same scenario replaces it. For the replayed scenario every kind of evidence is on, whatever the settings say: a snapshot and the Findable View after every step, Playwright's trace and network requests, the application's log lines down to DEBUG, and every browser console message ([What the page looked like at each step](reports-and-failures.md#what-the-page-looked-like-at-each-step)).

When the Replay ends, the build prints its header, which also opens its `report.html`:

```
Replay of ProfileViewTest › The user saves a name and an email and sees a confirmation, held before User Step 3 of 8
  on browserless, headless
  Original run: ../../report.html (failed at User Step 3, 2026-11-30 13:34 UTC)
  Verdict: flaky — passed on the same machine, tool and browser
  Report: /home/me/app/target/surefire-reports/unified-evidence/replay/ProfileViewTest.savesName/report.html
```

| Verdict | Then |
|---|---|
| `fails-at-same-step` | the failure is real: fix the test or the application, as [Reading reports and failures](reports-and-failures.md) says |
| `fails-at-other-step` | read that failure: something before the step changed |
| `flaky` | it passed on the same machine, Testing Tool and browser. Report it; a test that passes sometimes needs its cause found, not a patch |
| `passes-locally` | CI failed, and it passes here: CI's data, machine or timing differ |
| `passed-elsewhere` | it passed on another Testing Tool or browser: replay on the run's own to tell |
| `passed` | the replayed scenario had passed |
| `taken-over` *(unreleased)* | a person [took it over](#taking-over-to-explore-by-hand) and explored by hand: read the moments in its report. `takenOverAt` in the `replay` object of its `summary.json` names the step |
| `passed-with-changes` *(unreleased)* | it passed only because a step was edited, retried or bypassed, or after the held page was used by hand (`edited`, `retried`, `bypassed`, `handActions` in the `replay` object of its `summary.json`). Not a pass: report the edit as a change the test needs, or the failure as a bug |

There is no verdict after `end` or the idle timeout (`Verdict: none — the Replay was ended before the test's end`), except held before a step that failed *(unreleased)*: the test then fails with that step's failure, compared as any failure. The table's full wording is in [A Replay's report](reports-and-failures.md#a-replays-report), and the `replay` object of its `summary.json` in the spec, [14. Replay](../spec/14-replay.md).

## Settings

| Setting | Default |
|---|---|
| `vaadin.testing.replay.step` | unset; the step to hold before. Set, the run is a Replay |
| `vaadin.testing.replay.invocation` | unset; with `replay.step`, the run `[n]` of a parameterized test |
| `vaadin.testing.replay.headless` | `false`: a person's Replay; `true` for an AI Agent |
| `vaadin.testing.replay.driver` *(unreleased)* | `person`; `agent` hands the drive to the AI Agent from the start ([Pairing](#pairing-with-an-ai-agent)) |
| `vaadin.testing.replay.idle-timeout` | `15m` |
| `vaadin.testing.replay.failed` | `false`; `true` replays the last run's failed scenarios |
| `vaadin.testing.replay.commit`, `vaadin.testing.replay.origin` | in a line from CI only |

Each is described in [Configuration](configuration.md).
