---
status: accepted
---

# A Replay holds a scenario before a chosen step, behind a loopback Unified Console

Reading a failure's evidence doesn't always show why a step failed. The person or AI Agent needs to stand on the live page just before that step, look around, try lookups and run the step. We decide that a **Replay** runs one scenario again, with every kind of evidence on, and holds the test thread before a chosen User Step or Backend Step. It is started by one copy-and-paste build command. While it is held, a person (console page) or an AI Agent (`UnifiedConsole.java`) drives it through one loopback HTTP endpoint that the held JVM opens itself. Decided on the map [Replay](https://github.com/parttio/unified-testing-tool/issues/734). Terms **Replay**, **Unified Console** and **AI Agent** are in [GLOSSARY.md](../../GLOSSARY.md).

## Decisions

- **Started on demand only, by a Replay line.** The failure message, `summary.md`, the GitHub job summary, `summary.json`, and a copy button on every step in `report.html` all print the same self-contained build command. Nothing is downloaded from CI. A Replay never starts automatically, and never runs in CI.
  A setting that replays the last run's failed scenarios one after another, from the first Replay decision, is kept: `vaadin.testing.replay.failed=true` (#782). It reads them from the last run's `summary.json`, holds each before the step its Replay line names, and skips every other test from inside the JUnit run, so no build-tool test filter is needed. `end` or `resume` goes on to the next one, and `end all` skips the rest.
  ```
  mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dvaadin.testing.replay.step=3 \
    -Dvaadin.testing.replay.invocation=2 -Dvaadin.testing.replay.commit=3f2a9c1 \
    -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome
  ```
  - `vaadin.testing.replay.step=<index>` turns the Replay on and names the entry to hold before.
  - `replay.invocation` picks one run of a parameterized test.
  - The line is written for the plugin that ran the test (`mvn test -Dtest=` or `mvn verify -Dit.test=`), and carries the `vaadin.testing.*` settings CI passed with `-D`.
  - It adds `-Djunit.jupiter.execution.timeout.mode=disabled` when a JUnit timeout applies.
  - `replay.commit` appears only in lines from CI, and is optional. A different checkout warns but never refuses.
  - Gradle doesn't forward `-D` to tests, so a one-time `build.gradle` snippet forwards `vaadin.testing.*`.
- **It holds before the chosen entry, never after.** The default is the failing step. Passing scenarios can be replayed too. Seeing the page "after" a step is choosing it and typing `step`.
  _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ **a step that fails while held keeps the Replay held before that same step**, with the page as the failed attempt left it, instead of ending it. That is when a person or an AI Agent most needs to look around. The step can be run again, edited or not, until it passes, or bypassed. A retry does not roll the page back, so its answer says so.
- **It runs on the Testing Tool and browser that failed,** in a visible window for a person. A Browserless failure shows in a visible Playwright browser when `unified-test-playwright` is on the classpath, and otherwise holds the Browserless JVM. Another tool or browser is chosen by editing `vaadin.testing.tool` and `vaadin.testing.<tool>.browser` in the line. `vaadin.testing.replay.headless=true` gives an AI Agent no window and no console page.
- **The Unified Console is one loopback endpoint in the held JVM.** It runs on the JDK `HttpServer`, on `127.0.0.1` with a random port and a token in an owner-only `console.json`, as Surefire's own TCP fork channel does.
  - Standard input is not used: in a forked test JVM it belongs to Surefire's or Gradle's own channel.
  - A person uses a console page opened next to the replayed page.
  - An AI Agent runs `java replay/<Class>.<method>[n]/UnifiedConsole.java <command>`, a single-file program the Replay writes with the port and token inside. It needs only the project's JDK, with no install and no Maven or Gradle start-up per command.
  - Both get the same commands and the same JSON answers. Commands run on the test thread.
- **The commands** are `step`, `finish`, `describe`, `find '<lookup>'`, `resume` and `end` (and `end all` while replaying the last run's failed scenarios):
  - `step` runs one User Step or Backend Step and holds again. A Backend Step runs as one unit.
  - `finish` runs to the end of the innermost User Task.
  - `find` takes the Java lookup the Findable View prints (`page.find(UnifiedTextField.class).withLabel("Email")`), read by a small parser and called through reflection, and answers `didYouMean` on a miss.
  - `resume` runs the rest of the test. `end` stops at once, and the test is reported as it was.
  - _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ the held step's own Java code is part of the answer, and it can be edited and run:
    - `run ['<code>']` runs the held step's code, or the given code in its place, on the test thread. The code is read by the parser that reads `find`'s lookups, widened to an action on a lookup and `assertThat(<lookup>).has…(…)` / `is…()`; anything else is answered "can't read this code". A pass moves on, and a step whose code differs from the test's is recorded as **edited**. An edit is never written to the test's source: the answer carries the line to copy.
    - `simulate ['<code>']` runs nothing that the page would see. For an action, it finds the target and checks that it is unique, visible, enabled and not covered, then spotlights it; for an assertion, it evaluates it. The Replay stays held. A Backend Step can't be simulated: it runs as one unit.
    - `bypass` moves past the held step without running it, and only after that step has failed while held. The step is recorded as **bypassed**.
    - `run-to <index>` runs every step before the given one and holds before it, stopping held at the first failure.
    - `status` lists the scenario's steps, with the ones that ran, the held one, the ones still to come (from the original run's `user-steps.json`, when there is one) and the original failure.
    - A lookup that finds no component or several answers with its matches and with `didYouMean` candidates from the Findable View. A candidate is offered, never put in the code's place by the Replay.
    - Simulate, `find` and `describe` only read the page, so they are not hand actions, and "no hand actions" stands.
    - _Amended 2026-12-03 in [#903](https://github.com/parttio/unified-testing-tool/issues/903):_ `pick` lets a person pick a component by clicking it in the replayed page, to find its row. A layer over the page takes the click, and the application never receives it, so it is not a hand action either.
  - There are no hand actions: they would make the page drift from the test.
    _Amended 2026-12-04 in [#937](https://github.com/parttio/unified-testing-tool/issues/937):_ this holds only until **Take Over** (below). After it, hand actions are the point.
  - While held, the held step's target is spotlighted on the live page, or the console says that its lookup finds no match or several.
- _Amended 2026-12-04 in [#937](https://github.com/parttio/unified-testing-tool/issues/937):_ **a person can Take Over a held Replay and explore the application by hand.** A test's first steps are good set-up (sign in, open a view, fill two steps), and from there a person wants to click around to find new use cases or bugs: a drift from the test on purpose.
  - Take Over is a button on the console page, offered while held, after `step`, `run-to` or any other way of reaching the hold. It is final: the test thread runs no more steps, and `step`, `run`, `run-to`, `finish`, `bypass`, `simulate` and `resume` are no longer offered. The person clicks in the application's own browser window; the console page only watches, and still offers `describe`, `find`, `pick` and `end`.
  - Only a person takes over: it needs a visible browser, on Playwright or Selenium, or on Browserless when `unified-test-playwright` is on the classpath. A headless Replay (`vaadin.testing.replay.headless=true`) and `UnifiedConsole.java` don't offer it. Replaying the last run's failed scenarios doesn't offer it either: `end` there goes on to the next one.
  - Every kind of evidence keeps recording while the person explores: server log lines and exceptions, browser console errors, screenshots and View Diffs. With no User Steps to attach them to, they are listed in the order they happened, after the step the Replay was taken over at, in the Replay's own `report.html` and `summary.json`.
  - The hand actions themselves are not recorded as User Steps, and nothing is exported as a test. Recording them, by letting `pick`'s click through to the application and writing one step per intent as the Unified Recorder (#215) does, is left for later.
  - The test's steps before the hold, with the Replay line and the step taken over at, are how a bug found by hand is reproduced.
- **Timeouts:** Unified timeouts only count during a call, so nothing ticks while held, and `step` waits with the normal timeout. A Replay ends on `end`, on `resume` reaching the end, after an idle timeout (`vaadin.testing.replay.idle-timeout`, 15 minutes), when the visible browser is closed, or when the build stops. Closing the console page doesn't end it. A shutdown hook deletes the token files.
  _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ a step that fails no longer ends the Replay: it ends on `end`, on `resume` reaching the end, after the idle timeout, when the visible browser is closed, or when the build stops. `finish` and `run-to` stop held at the first failure.

  _Amended 2026-12-04 in [#937](https://github.com/parttio/unified-testing-tool/issues/937):_ a Replay taken over ends on `end`, after the idle timeout, when the visible browser is closed, or when the build stops. A hand action in the browser counts as activity for the idle timeout.

  _Amended 2026-12-04 in [#890](https://github.com/parttio/unified-testing-tool/issues/890):_ **while held, the Replay keeps the page's open notifications open**, on Playwright and Selenium, so that holding doesn't change what the held step sees. Whenever it becomes held, every open `vaadin-notification` that closes itself has its `duration` set to 0, which stops its timer; before anything lets the test thread act again (`step`, `run`, `run-to`, `finish`, `bypass`, `resume`, `end`, the idle timeout, the browser closed) each gets its duration back and closes that long after. _Amended 2026-12-04 in [#937](https://github.com/parttio/unified-testing-tool/issues/937):_ Take Over gives them their durations back too, since the page is no longer held. The time it had left is not kept, so a notification held a while stays open up to one duration longer than in the run. A notification with no auto-close is left alone, and one closed while held stays closed. Other timers of the page still run: freezing the page's clock needs a fake clock installed before the page's own code runs, and Selenium has none. Browserless has no client timer, so nothing changes there.
- **Evidence in a directory of its own:** `<evidence-dir>/replay/<Class>.<method>[n]/`, a full evidence directory with its own `report.html` and `summary.json`. The next Replay of that scenario replaces it, and the original run's files are never touched. The Replay's report links back to the original run (for a CI failure, it names only the commit). Its `summary.json` gets a `replay` object whose `verdict` is `flaky`, `passes-locally`, `fails-at-same-step`, `fails-at-other-step`, `passed-elsewhere` or `passed`. Flaky means only a pass on the same machine, tool and browser.
  _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ the Replay's `summary.json` marks each step it **edited**, **retried** (ran again after it failed while held) or **bypassed**. A Replay with any such step never has the verdict `passes-locally` or `flaky`: it has `passed-with-changes`, since its pass says what the test would need, not what the test does. The run that failed is never touched.
  _Amended 2026-12-04 in [#937](https://github.com/parttio/unified-testing-tool/issues/937):_ a Replay taken over has the verdict `taken-over`, whatever the steps before it did, and `replay.takenOverAt` names the step it was held before. The test has no pass or fail of its own after it.
- **The code lives in `unified-test-api`** (`internal.console`) with no new dependency. The Unified Console and the command runner are the core the live session (#288) will reuse; Replay is built on its own needs and doesn't wait for it, nor for View Diffs (#723).
  _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ the console page is built from Vaadin web components with the Aura theme, bundled while `unified-test-api` is built and served from its jar by the same endpoint, with no CDN and no network at runtime ([ADR 0029](0029-the-console-page-is-built-from-vaadin-web-components-bundled-in-the-jar.md)). The rework is mapped in [#894](https://github.com/parttio/unified-testing-tool/issues/894).
  _Amended 2026-12-04 in [#932](https://github.com/parttio/unified-testing-tool/issues/932):_ the page loads those components from a CDN instead, so a person's console page needs the network; `UnifiedConsole.java` doesn't ([ADR 0030](0030-the-console-page-loads-its-vaadin-web-components-from-a-cdn.md)).

## Considered Options

- **Standard input, or a file the JVM polls.** Stdin is the build tool's pipe in a forked test JVM, and a polled file has no good way to send answers back.
- **An MCP server for AI Agents.** Each AI Agent client needs its own setup. A command any AI Agent can run reaches all of them.
- **A Maven or Gradle goal per command, `curl`, or a class in the jar run with `java -cp`.** A goal costs 3 to 10 s to start each time, `curl` isn't Java, and `java -cp` needs a long, machine-specific line.
- **Always a visible Playwright browser.** A TestBench-only project usually has no Playwright, and a Selenium-only bug often doesn't reproduce on Playwright.
- **Downloading the CI run's evidence for a CI failure.** The Replay rebuilds the run from the code, so the line only needs a handful of values.
- **Writing a Replay's evidence where tests normally write.** Every build run rewrites the evidence root's report and each test's folder, so the Replay would destroy the failure it is replaying.
- **Ending the Replay when a step fails while held** (the first decision; changed in #896). It threw away the live page at the moment it was most useful. Of 14 tools compared, none keeps a failed step held for an edit and a retry ([research](https://github.com/parttio/unified-testing-tool/issues/894)): Selenium IDE's `pauseOnExceptions` and the Robot Framework debuggers hold at the failure, WebdriverIO and TestCafe pause only once the test has failed.
- **Writing an edited step back to the test's source** (Cypress Studio, Playwright's "Record at cursor"). Both re-run the whole test to do it, and from a forked test JVM a write could land in the wrong file or a stale checkout. The line to copy is enough.
- **Putting a Did you mean candidate in the code's place automatically.** Selenium IDE turned its fallback locators off because they "create points of user confusion".
- **Freezing the page's timers while held.** No tool does it; a fake clock (Playwright `page.clock`) has to be installed before the page's own code runs, and Selenium has no equivalent. Left to [#890](https://github.com/parttio/unified-testing-tool/issues/890). _Amended 2026-12-04:_ #890 keeps notifications open while held instead (Timeouts); other timers still run.

- **A manual mode that unlocks the page without ending the test** (#937). The test could `resume` after hand actions, but its steps would then run on a page they weren't written for, and its verdict would mean nothing. Take Over is final instead.
- **Recording hand actions as User Steps from the start, and exporting a test** (#937). Useful, but it is the Unified Recorder's work (#215), still a prototype. The evidence alone is enough to report a bug.

## Consequences

- `user-steps.json` and `summary.json` gain `browser`, `invocation` and the run's commit for every run, and `summary.json` gains the `vaadin.testing.*` settings passed with `-D`. All of these are compatible with schema v1.
- The `write-unified-ui-tests` skill gets a "Replay a failure" section. It tells the AI Agent to read the failure and its evidence first, Replay only when that isn't enough, report a flaky test and never patch it, and always finish with `end`.
- The CI setup guide gets the Gradle forwarding snippet and a note about Surefire's `forkedProcessTimeoutInSeconds`.
- A POM fork timeout below the idle timeout can kill a held Replay. It is documented, not detected.
- _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ the `write-unified-ui-tests` skill's "Replay a failure" section says that `simulate` comes before `run`, that a bypass or an edit never makes a test green (the AI Agent reports the edit as a proposed change to the test, or the failure as a bug in the application), and that `passed-with-changes` is not a pass.
- _Amended 2026-12-03 in [#896](https://github.com/parttio/unified-testing-tool/issues/896):_ `summary.json` gains the per-step marks and the `passed-with-changes` verdict, compatible with schema v1.
- _Amended 2026-12-04 in [#937](https://github.com/parttio/unified-testing-tool/issues/937):_ `summary.json` gains the `taken-over` verdict and `replay.takenOverAt`, and the Replay's `user-steps.json` the evidence recorded after Take Over, as `replayEvidence.takenOver` (_built in #937: the moments live with the scenario's other evidence, not in `summary.json`_), all compatible with schema v1. The `write-unified-ui-tests` skill's "Replay a failure" section says that an AI Agent can't take over, and that a Replay a person took over has no verdict to read.
