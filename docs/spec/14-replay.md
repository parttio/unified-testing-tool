# 14. Replay

Decided on the map [Replay](https://github.com/parttio/unified-testing-tool/issues/734) and in [ADR 0026](../adr/0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md). Terms: **Replay**, **Unified Console** and **AI Agent** in [GLOSSARY.md](../../GLOSSARY.md). How to use it: [Replaying a failure](../guide/replay.md).

A Replay runs one scenario again, with every kind of evidence on, and holds the test thread before a chosen User Step or Backend Step, so a person or an AI Agent can look at the page, try lookups and run the steps one at a time. This chapter says how a Replay starts, holds and ends, and what the Unified Console accepts and answers. What a Replay writes is in [12. Readable tests](12-readable-tests.md), next to the reports it extends: [The Replay line](12-readable-tests.md#the-replay-line) that starts one, [What a Replay keeps](12-readable-tests.md#what-a-replay-keeps), and [A Replay's report](12-readable-tests.md#a-replays-report) with its verdicts.

## Starting

A run is a Replay when `vaadin.testing.replay.step` or `vaadin.testing.replay.failed=true` is set. Nothing starts one automatically, and CI never runs one.

- **`vaadin.testing.replay.step=<index>`** names the entry to hold before, as `index` in `user-steps.json`: `3`, `2.1`. Every Unified UI Test of the run that reaches that index holds there; the Replay line names one test, so one does. `vaadin.testing.replay.invocation=<n>` holds only in the n-th run of a parameterized or repeated test.
- **`vaadin.testing.replay.failed=true`** replays the failed scenarios of the last run's `summary.json`, in the evidence directory, one after another ([#782](https://github.com/parttio/unified-testing-tool/issues/782)). Each holds before the step its `failure.replay` line names (`replay.step`, when given, wins). The Test Runner integration skips every other Unified UI Test, and the runs of a parameterized test that passed, as `Not a failed scenario of the last run`. A failed scenario without a Replay line has nothing to hold before and is skipped. With none to replay, every test is skipped with the reason: `Nothing to replay: no summary.json in <dir>: run the tests first`, or `Nothing to replay: the last run has no failed scenario with a Replay line`; after `end all`, with `The Replay of the last run's failed scenarios was ended with end all`. A Replay writes no `summary.json` of the run, so the list stays the last run's.
- **Who it is for.** `vaadin.testing.replay.headless=true` is an AI Agent's Replay: no window, no console page, and the run's own Testing Tool and `headless` settings. Without it, a person's Replay:
  - runs the Testing Tool and browser of the line with their `headless` setting turned off;
  - moves a Browserless run to Playwright when `unified-test-playwright` is on the test classpath, and prints `Replay of a Browserless failure in a visible Playwright browser (chromium)`; without it, holds the Browserless JVM and prints `Replay of a Browserless failure on Browserless, with the JVM held and the console page only: add org.vaadin.addons:unified-test-playwright to see it in a visible browser`.
- **Another Testing Tool or browser** is chosen by editing `vaadin.testing.tool` and `vaadin.testing.<tool>.browser` in the line. There is no setting of its own.

## Holding

The core's step recorder asks the Replay before every User Step and Backend Step it records, and after one fails.

- **Before the target entry** the test thread holds. Nothing runs on the page while it is held, and the Unified API's timeouts only count during a call, so none of them fires.
- **A Backend Step runs as one unit.** The Replay never holds before an entry inside one, nor after one of those fails.
- **A failed entry** *(unreleased)*, once the Replay has let go (`step`, `run` or `finish`), keeps the Replay held before that same entry, on the page as the failed attempt left it ([When a step fails](#when-a-step-fails)). Before the target entry, and after `resume`, a failure goes on as it would have.
- **The held step's target.** Before it holds, the Replay runs the held User Step's lookup without acting, and without Auto-Wait. With one match, a person's Replay spotlights it on the live page as the report spotlights a Step Target ([ADR 0010](../adr/0010-browser-screenshots-are-highlighted-by-the-report.md)), and takes the spotlight away before anything runs on the page again; where there is no page to draw on (Browserless, an AI Agent's Replay), `describe` marks its line `← held step`. With none or several, the build and the answer say so: `held step's lookup finds no match`, `held step's lookup finds 3 matches`.
- **The build says where it holds**, every time, and how to send commands:

  ```
  Replay held before User Step 3: fill text field “E-mail” with “alice@example.com”
    held step's lookup finds no match
    The held step's code: page.find(UnifiedTextField.class).withLabel("E-mail").setValue("alice@example.com")
    Send commands: java /…/replay/ProfileViewTest.savesName/UnifiedConsole.java <command>   (step, run ['<code>'], simulate ['<code>'], bypass, finish, describe, find '<lookup>', status, resume, end)
    Console page: http://127.0.0.1:36681/?token=ac3726…
  ```

  The `The held step's code` line *(unreleased)* is there when the held User Step's code can be written as code the console reads ([`run` and `simulate`](#run-and-simulate)). The `Console page` line is a person's Replay's only. Before an entry that failed *(unreleased)*: `Replay held before User Step 3: fill text field “E-mail” with “alice@example.com”, which failed: UnifiedAssertionError: Expected exactly one text field labelled “E-mail”, found none`, the same one line as the console's `failure` answer, then `The Replay is still held: run the step again (step, run ['<code>']), bypass it, or end`. A test that ends before reaching the target: `Replay of ProfileViewTest#savesName: the test passed before reaching step 9; nothing was held`.

## The Unified Console

The held JVM opens one HTTP endpoint with the JDK's `HttpServer`, on the loopback address and a random port, the first time it holds, and closes it when the Replay ends.

- **A token**, 24 random bytes in hex, is required on every request: in the `X-Replay-Token` header, or, in a person's Replay only, as `?token=` in the URL. A request without it, or for any `Host` other than `127.0.0.1:<port>` or `localhost:<port>` (DNS rebinding), gets `403`. There are no CORS headers.
- **Its files**, in the Replay's directory `<evidence-dir>/replay/<Class>.<method>[n]/`, readable by their owner only: `console.json` (`port`, `token`, `pid`, `test`) and `UnifiedConsole.java`, a single-file program with the port and token inside that sends its arguments as one command and prints the answer (`java UnifiedConsole.java <command>`, any JDK 11 or later; exit code 0 on an answer, 1 when no Replay is held there). Both are deleted when the endpoint closes, and by a shutdown hook when the build is stopped. Several Replays at once each have their own directory, so the path picks the Replay.
- **`POST /command`**, one command as the body (64 KiB at most), answers one JSON object. Commands run on the test thread, one at a time.
- **A person's Replay** also serves `GET /?token=…`, the console page (`Cache-Control: no-store`, `Referrer-Policy: no-referrer`, a Content Security Policy that allows only its own inline script and style and requests to itself), and `GET /status?token=…`, where it is held: `{"held": "before User Step 3: …", "failure": "…", "code": "…", "target": …, "endAll": true, "pick": true}` (`pick` *(unreleased)*, when a component can be picked in the replayed page: not on Browserless; `code` *(unreleased)*, the held step's own code, when it can be written; `failure` *(unreleased)*, the held step's failure in one line, when it failed while held, with `bypassable` *(unreleased)*, whether `bypass` may move past it: false for a step that returns a value the test uses ([#900](https://github.com/parttio/unified-testing-tool/issues/900))), or `{"held": false}` while it runs; *(unreleased)* then `tool` and `browser`, and the scenario's steps (below), held or not. The page opens as a second window of the replayed page's browser, outside the test's session, or, when the Testing Tool has none (Browserless), the build prints its URL. Closing the page leaves the Replay held, and the build prints the URL again.

Standard input is not a channel: in a forked test JVM it belongs to Surefire's or Gradle's own channel.

## Commands

| Command | Does | Answer |
|---|---|---|
| `describe` | the Findable View of the page as it is now, the held step's target marked | `{"view": ["…", …]}` |
| `describe rows` *(unreleased)* | the same view as rows, for the console page's **Page now** grid ([#898](https://github.com/parttio/unified-testing-tool/issues/898)): every component it lists, not cut at 100, in tree order, each after the nearest listed component around it and one `depth` deeper; `interactive` is false for a dialog, confirm dialog, notification, message list, app layout, side nav, Template, plain HTML listed in full and a custom Wrapper of none of the other types, true for plain HTML that says it is clickable; `held` marks the held step's target | `{"header": "Findable view of “/people” on …", "rows": [{"kind": "button", "name": "Save", "state": "disabled", "lookup": "page.find(…)", "depth": 1, "interactive": true, "held": true}, …], "notListed": ["…"]}` |
| `describe rows after <index>` *(unreleased)* | the page as it was right after the User Step with that index ran in this Replay, from the Findable View the Replay kept then ([#902](https://github.com/parttio/unified-testing-tool/issues/902), below) | as `describe rows`, with `after` first: `{"after": "2.1", "header": …, "rows": […], "notListed": […]}`; no row is `held`. Without a view kept after it: `{"error": "no view of the page was kept after step 2.2: …"}` |
| `find <lookup>` | runs the lookup on the page as it is now (below); given a step's code instead, its lookup *(unreleased)* | `{"matches": n, "found": ["…"]}`, or `{"matches": 0, "didYouMean": ["…"]}` |
| `step` | lets the held entry run, and holds before the next one; when it fails, before the same one *(unreleased)* | when it holds again (below) |
| `run [code]` *(unreleased)* | without code, or with the held step's own, as `step`; with other code, runs it in the held step's place ([below](#run-and-simulate)) | as `step`, with `edited` |
| `simulate [code]` *(unreleased)* | runs the held step's code, or the given code, so that the page sees nothing; stays held ([below](#run-and-simulate)) | `{"simulated": …, "kind": …, "lookup": {…}, …}` |
| `bypass` *(unreleased)* | held before an entry that failed, moves past it without running it again ([below](#when-a-step-fails)) | when it holds again: `{"bypassed": "3", "heldBefore": "4", …}` |
| `status` *(unreleased)* | where it is held, as `GET /status` answers it, with the scenario's steps (below) | `{"held": "before User Step 3: …", "code": "…", …, "steps": […], "stepsKnown": …}` |
| `pick` *(unreleased)* | a person's Replay on Playwright or Selenium: lets the person pick a component by clicking it in the replayed page ([below](#pick-in-browser)); other commands are answered meanwhile | once they click: `{"picked": {"kind": "text field", "name": "Last name", …, "lookup": "page.find(…)"}, "row": 7}`, the row as `describe rows` has it; `{"pick": "cancelled"}` on Esc, `pick cancel` or a command that acts |
| `finish` | lets the entries run until the innermost User Task the held entry is in ends, then holds before the next one; it stops held before the first entry that fails *(unreleased)* | when it holds again; `{"error": "the held step is in no User Task; use step or resume"}` outside one |
| `resume` | lets the rest of the test run without holding | `{"resumed": true}` |
| `end` | ends the Replay now (below) | `{"ended": true}` |
| `end all` | in a Replay of the last run's failed scenarios: `end`, and the remaining failed scenarios of this build run are skipped | `{"ended": true, "endedAll": true}` |

- **The scenario's steps** *(unreleased)* are in the status, as `status` and `GET /status` answer it ([#897](https://github.com/parttio/unified-testing-tool/issues/897)): `steps`, one object per User Step and Backend Step, in index order (`2.9` before `2.10`), with its `index`, `words` (a Backend Step's name), `kind` (`action`, `assertion` for `see` and `see no`, `backend`, as `simulate` names them), its innermost User Task's `taskIndex` and `task`, its `state` (`ran`, `held`, `failed` in this Replay, `toCome`), and, on the step the original run failed at (or the Backend Step it failed inside), `originalFailure`: `Expected …, found …` for a Unified failure, else its error's simple class name and its message's first line. A step the Replay changed has `marks` *(unreleased)*, in this order: `edited`, `retried`, `bypassed`, as its entry in the Replay's `user-steps.json` has them ([#900](https://github.com/parttio/unified-testing-tool/issues/900)); a retry takes the failed attempt's place, so an edit of the failed attempt is dropped when the test's own code runs again. The steps to come are the original run's, from its scenario's `user-steps.json` in the evidence directory; a Replay of a CI run reads none. The Replay's own words win for the steps it reached, and a step the original run didn't have is listed where its index puts it. `stepsKnown` says whether every step to come is known: false, with `stepsNote` saying why, without an earlier run on this machine (only the steps run so far are listed) or when the original run failed or was aborted, since it recorded nothing after it stopped. `heldStep` is the held step's place in the list, from 1, while held before one; `stepCount` the number of steps, when every one is known. A step that `ran`, other than a Backend Step, has `"view": true` *(unreleased)* when the Replay kept the page's view right after it ([#902](https://github.com/parttio/unified-testing-tool/issues/902)).
- **The page after a step** *(unreleased)* ([#902](https://github.com/parttio/unified-testing-tool/issues/902)): a Replay takes the Findable View right after every User Step, including the steps it runs before it holds, up to 200; it writes each as `steps/<number>.view.txt` and keeps it as rows, from the same read of the page, for `describe rows after <index>`. A step that runs again keeps its last attempt's view. A Backend Step's own User Steps have views, but the Backend Step's row has none. The secrets are masked as they are when the snapshot is answered. On the console page, a step whose status row has `view` is clickable in the sidebar: the **Page now** grid then shows those rows under `Snapshot: the page after step N in this Replay. Not the live page.`, with the step outlined, until **Back to the live page**; its rows are not offered to `find`. Every command still acts on the live page, and the live grid keeps refreshing behind it.
- **`step` and `finish` answer once the Replay holds again**, with what the released entry did: `{"ran": "3", "result": "passed", "heldBefore": "4", "next": "User Step 4: click button “Save”", "target": "marked in the Findable View (describe)"}`, or after a failure *(unreleased)* `{"ran": "3", "result": "failed", "failure": "UnifiedAssertionError: Expected exactly one text field labelled “E-mail”, found none", "heldBefore": "3", "held": true, "next": "User Step 3: …"}`: the failure in one line, its error's class and, for a `UnifiedAssertionError`, its summary (`getSummary()`), else its message's first line. When the test ends instead, `ended` is how: `{"ran": "8", "result": "passed", "ended": "passed"}`. After `step`, an action that passed has `changes`, its View Changes as `user-steps.txt` lists them under it, at most 10 and then `… 7 more`, `[]` when it changed nothing, and none when its only change is the one it states itself, such as the value `fill` typed (#830): `{"ran": "3", "result": "passed", "changes": ["+ notification “Saved Alan M. Turing”", "~ button “Save”: enabled → disabled"], "heldBefore": "4", …}` ([View Diffs](12-readable-tests.md#view-diffs), [#829](https://github.com/parttio/unified-testing-tool/issues/829)). Its View Diff ends at the view before the next action; held before an assertion, the page is compared as it is when the Replay holds, with one more view that ends nothing, so the lines are those `user-steps.txt` lists unless the page changes while held. An assertion, a Backend Step and a failed step have no `changes`, nor does `finish`, which may run several actions.
- **When it holds before a User Step** whose code can be written, the answer has the step's own code *(unreleased)*: `{"ran": "2", "result": "passed", "heldBefore": "3", "next": "…", "code": "page.find(UnifiedButton.class).withText(\"Save\").click()"}`.
- **Unknown commands and mistakes** answer `{"error": "…"}` and leave the Replay held: `unknown command “bogus”; the commands are step, run, simulate, bypass, finish, describe, find, status, resume and end`.
- **No command acts on the page by hand.** A Replay runs only the test's own steps, so the page stays the test's ([#737](https://github.com/parttio/unified-testing-tool/issues/737)).

### `find`

`find` takes the Java lookup the Findable View prints and a test contains, and calls it through reflection on the held page, as it is now ([#776](https://github.com/parttio/unified-testing-tool/issues/776)). It runs no action, doesn't wait, and records no User Step.

- **What it reads:** an optional `page.`, then calls separated by dots, each with arguments that are strings in double quotes, numbers, `true`, `false` or class literals (`UnifiedButton.class`). Nothing else of Java: no variables, expressions or lambdas. A lookup it can't read is an `error` that names the character: `the lookup can't be read at character 11, “Email)”: “Email” in the arguments of withLabel is Java the console can't run: give strings in quotes, numbers, true, false or X.class`.
- **What it calls:** `find`, `findTemplate` and `findComponent` on the page or on a container, and a Wrapper's filters (methods that return a Wrapper). A grid's `row()` is not a filter, so a row lookup is refused, and `describe` lists a grid without its rows: `row(..) is no filter of UnifiedGrid: find runs lookups only, no actions or reads`. A class is a Unified API Wrapper, a Wrapper the test used, a Template class by its simple name, or a qualified name. An unknown name or filter is an `error` that names the closest one.
- **What it answers:** with matches, each as the Findable View lists it in its scope; with none, `didYouMean`, every Near Miss as a lookup in the same form, closest first, and `scope` when a container of the chain is what finds none or several:

  ```
  {"matches": 0, "didYouMean": ["page.find(UnifiedTextField.class).withLabel(\"Email\")", "page.find(UnifiedTextField.class).withLabel(\"Name\")"]}
  ```

### `run` and `simulate`

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

`run` and `simulate` take code: the held step's own, or an edit of it ([#907](https://github.com/parttio/unified-testing-tool/issues/907), ADR 0026 as amended in [#896](https://github.com/parttio/unified-testing-tool/issues/896)).

- **The held step's own code** is its call written as code the console reads: its lookup as the Findable View prints lookups, from `page.` on, then the Wrapper method the test called with its arguments, `page.find(UnifiedButton.class).withText("Save").click()`; or for an assertion, `assertThat(<lookup>).<assertion>(<expected>)`, the assertion of `UnifiedAssertions` the test called, with one argument or none. A step has none when it can't be written so: a `where(..)` condition, a Wrapper from `all()`, an argument that is no string, number or boolean, an assertion with several arguments, a navigation, a Backend Step.
- **What it reads:** `find`'s lookups, which may end with an action, a public method of the Wrapper that is neither a filter nor a read (`click()`, `setValue("Alan")`); or `assertThat(<lookup>).<assertion>(…)`, one assertion, a public method of the assert `UnifiedAssertions.assertThat(..)` gives for the lookup's Wrapper type. Anything else is an `error`, `can't read this code at character 1, “saveButton.click()”: only lookups on page can be run here; “saveButton” is a variable of the test`, or `can't run this code: UnifiedButton has no action clik (did you mean click?); its actions: …`, and the Replay stays held. A lookup alone is simulated, never run.
- **`simulate`** runs on the page as it is now, without Auto-Wait, inside no User Step: nothing is recorded, so no View Change either. It answers `simulated` (the code as read), `kind` (`lookup`, `action` or `assertion`) and `lookup`, what the lookup finds, as `find` answers it. For an action, `checks`, in order, each `passed`, `failed` with what was `found`, or `skipped` with `why`: `found and unique`, `visible`, `enabled` and `not covered` (in a real browser, the layout script's Reach of the target is not `behind`; on Browserless, which has no layout, it passes); then `spotlighted`, whether the target is spotlighted on the live page in place of the held step's, and when it isn't, `spotlight`, why: `skipped: Browserless has no page to draw on`. For an assertion, `result`: `passed`, or `failed` with `expected` and `actual` (`getExpected()` and `getFound()` of the `UnifiedAssertionError`), or with `failure` for another error. Held before a Backend Step, `simulate` is refused: a Backend Step runs as one unit.
- **`run`** with code that differs from the held step's own (compared as read, so spacing doesn't count) runs it on the test thread, as the test would, with Auto-Wait and the run's timeout. It is recorded as the held step, with its own words, and the step's own call then returns without running. On a pass, it holds before the next entry and answers as `step` does, with `edited`, the code it ran: the line to copy, since an edit is never written to the test's source. On a failure, it stays held before the same step *(unreleased)*, as `step` does, and the answer has `edited` and `failure`. Its entry in the Replay's `user-steps.json` has `edited`, the code ([What a Replay keeps](12-readable-tests.md#what-a-replay-keeps)). Held before a Backend Step, or before a step that has no code of its own (a navigation, a new window), `run` takes no code: nothing may run in that step's place.
- **`didYouMean`**: a lookup that finds no match answers `didYouMean` as `find` does; one that finds several, the Findable View's lookups of those that one lookup singles out. A candidate is offered, never run in the code's place.

### When a step fails

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

A User Step or Backend Step that fails once the Replay let it go (`step`, `run`, `finish`) keeps the Replay held before that same step, on the page as the failed attempt left it, instead of ending it (ADR 0026 as amended in [#896](https://github.com/parttio/unified-testing-tool/issues/896), [#908](https://github.com/parttio/unified-testing-tool/issues/908)). The answer carries the failure and `"held": true`; `describe`, `find`, `simulate` and `status` still answer.

- **A retry.** `step` or `run`, with or without code, runs the step again: `retried`. The page is not rolled back first, so the answer has `"retried": true, "note": "the page is as the failed attempt left it: a retry doesn't roll it back"`. A retry that passes holds before the next entry; one that fails stays held before the same step. The step keeps its index and number, and the Replay's `user-steps.json` has one entry for it, the last attempt's, with `"retried": true` (and `edited` when it ran other code). `finish` and `resume` run it again too; after `resume`, a failure goes on.
- **`bypass`** is accepted only held before a step that failed: it moves past the step without running it again and holds before the next entry, answering `{"bypassed": "3", "heldBefore": "4", "next": …}`. The step keeps its failed entry, with `"bypassed": true`; its failure no longer fails the test. Before a failure, `{"error": "bypass moves past a step only after it failed while held; step runs it"}`; after a Wrapper getter failed, whose value the test uses, `{"error": "this step returns a value the test uses, so it can't be bypassed; run it again, or end"}`.
- **The console page** shows the failure in the held step's card, with `Edit and run again until it is green, or bypass it.` and that the page is as the failed attempt left it, and a **Bypass step N** button while `bypassable` is true: before a failure, and for a step that can't be bypassed, there is none. The sidebar tags a step with its `edited` and `bypassed` marks ([#900](https://github.com/parttio/unified-testing-tool/issues/900)).
- **The verdict.** A Replay with any edited, retried or bypassed step that passes is `passed-with-changes`, never `flaky`, `passes-locally` or `passed-elsewhere`; its `summary.json` lists them in the `replay` object ([A Replay's report](12-readable-tests.md#a-replays-report)).
- **`UnifiedConsole.java`** prints the answer as it is, and, when it says `"held": true`, a line on standard error that the Replay is still held before the step that failed.

## Ending

| What ends it | The build prints | The test |
|---|---|---|
| `end`, held before an entry | `Replay of <Class>#<method> ended: ended by the end command` | ends with an error, `Replay ended: …`; it gets no Replay line |
| `end`, held before a step that failed *(unreleased)* | the same | fails with that step's last failure: reported as it was. When the last attempt was an edit, that is the edit's failure, and its entry is marked `edited` |
| `resume` | `… resumed: the test runs to its end`, then `… ended: the test passed` (or `failed`) | as it ends |
| the idle timeout, `vaadin.testing.replay.idle-timeout` (15 minutes) with no command | `… ended: no command for 15 min` | as `end` |
| the visible browser closed (a person's Replay) | `… ended: the browser was closed` | as `end` |
| the build stopped | nothing | the shutdown hook deletes the token files |

In a Replay of the last run's failed scenarios, `end` and `resume` let the build go on to the next one, `end all` skips the rest, and so does the idle timeout, since no one is there. `end all` writes `replay-ended-all` into `<evidence-dir>/replay/`, which counts only when written after the build run started, so a later test JVM of the same build run (Failsafe after Surefire) sees it, and the next build run doesn't.

When it ends, the build prints the Replay's header and the path of its `report.html` ([A Replay's report](12-readable-tests.md#a-replays-report)).

### Timeouts outside the Unified API

- **JUnit timeouts** would fire while held: the Replay line adds `-Djunit.jupiter.execution.timeout.mode=disabled` when one applies.
- **A Surefire or Failsafe fork timeout** (`forkedProcessTimeoutInSeconds`) below the idle timeout can kill a held Replay. It is documented, not detected ([#771](https://github.com/parttio/unified-testing-tool/issues/771)).
- **Gradle** forwards no `-D` to the tests without the `build.gradle` snippet in [Running in CI](../guide/ci-setup.md#replaying-a-ci-failure): the test runs as usual and the Replay never holds.

## Settings

| Setting | Default | |
|---|---|---|
| `vaadin.testing.replay.step` | unset | the index of the entry to hold before; set, the run is a Replay |
| `vaadin.testing.replay.invocation` | unset | with `replay.step`, the run `[n]` of a parameterized or repeated test to hold in |
| `vaadin.testing.replay.failed` | `false` | `true` replays the last run's failed scenarios one after another |
| `vaadin.testing.replay.headless` | `false` | `true`: an AI Agent's Replay, with no window and no console page |
| `vaadin.testing.replay.idle-timeout` | `15m` | how long a held Replay waits for a command |
| `vaadin.testing.replay.commit` | unset | in a line from CI: the commit CI ran; another checkout warns and carries on |
| `vaadin.testing.replay.origin` | unset | in a line from CI: where and how CI's run ended, for the verdict |

The last two are in [The Replay line](12-readable-tests.md#the-replay-line).

### Pick in browser

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

`pick` goes from a component a person sees on the replayed page to its row of the Findable View ([#903](https://github.com/parttio/unified-testing-tool/issues/903)), as Playwright's Pick Locator, TestCafe's Pick and Cypress's Selector Playground do.

- **What it picks from:** the components `describe rows` lists, read when `pick` is sent. Hovering the page outlines the listed component under the pointer, the innermost one when several are inside each other, with its kind and name; a hint at the top of the page says `Pick a component · Esc cancels`. A click picks it; a click on anything else picks the nearest listed component around it, or nothing, and picking goes on.
- **Not a hand action:** a transparent layer in the page's top layer, over a dialog too, takes every pointer event, and a listener on the window stops it in its capture phase, so neither the application's components nor its document-level listeners see a click, a press or a focus change: an open dialog or dropdown doesn't close as on a click outside it. Only a capture listener the application put on the window itself before the pick runs first. The page is as it was once the layer is gone.
- **Its answer** waits for the click, while other commands are answered: the row, as `describe rows` has it, and its place, `"row"`. Esc in the page, `pick cancel`, another `pick` (which starts over) or any command that acts on the page (`step`, `run`, `simulate`, `bypass`, `finish`, `resume`, `end`) stops it, answering `{"pick": "cancelled"}`; `pick cancel` answers `{"pick": "cancelled"}` too, or `{"pick": "nothing to cancel"}`. A Replay that lets go or ends stops it.
- **Where:** a person's Replay on a Testing Tool with a browser. Status has `"pick": true` there. On Browserless, `{"error": "pick needs a browser to pick in: Browserless has none; use the Page now grid"}`; in an AI Agent's Replay (`vaadin.testing.replay.headless`), `{"error": "pick needs a person's window: this Replay has none (vaadin.testing.replay.headless)"}`. Picking in screenshots or snapshots is not done ([#902](https://github.com/parttio/unified-testing-tool/issues/902)).
- **The console page** shows **Pick in browser** beside the Page now filters, only where status has `pick`. While it picks, the button reads `Picking… (Esc cancels)`; a second press, or Esc in the console page, cancels. The picked component's row is selected and scrolled to, with the filters cleared when they hid it, and its lookup is offered to the held step as clicking its row offers it; a row whose lookup is `not unique: …` is selected but not offered. History has one `pick` line, with what was picked.

## Requirements on Testing Tool adapters

All of these have defaults, so an adapter without a browser window needs none of them.

- **The replayed scenario's evidence:** see [12. Readable tests](12-readable-tests.md#requirements-on-testing-tool-adapters) (`AdapterContext.replay()`, `consoleMessages`, `leftOutOfReplay`).
- **A side window** (`AdapterSession.openSideWindow(url)`): open the console page in a second window of the session's browser, outside the test's session, and return whether it is still open. Null, the default, when the Testing Tool can't: the build prints the URL.
- **A closed browser** (`windowClosed()`): whether a person closed the page's window or its browser, in one round trip at most, never throwing. Defaults to never.
- **The spotlight** (`spotlight(target)`, `clearSpotlight()`): spotlight the held step's target on the live page with the core's `Spotlight` script, letting every event through; return false when there is no page to draw on, the default.
- **Pick in browser** *(unreleased)* (`startPick(targets, labels)`, `picked()`, `stopPick()`): start, read and stop the core's `Pick` script on the live page, returning at once; `picked()` answers `Pick.PICKING`, `Pick.CANCELLED` or the index of the target picked, in one round trip, never throwing. `startPick` returns false when there is no page to pick in, the default.
