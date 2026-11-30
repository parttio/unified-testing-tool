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
  - There are no hand actions: they would make the page drift from the test.
  - While held, the held step's target is spotlighted on the live page, or the console says that its lookup finds no match or several.
- **Timeouts:** Unified timeouts only count during a call, so nothing ticks while held, and `step` waits with the normal timeout. A Replay ends on `end`, on `resume` reaching the end, after an idle timeout (`vaadin.testing.replay.idle-timeout`, 15 minutes), when the visible browser is closed, or when the build stops. Closing the console page doesn't end it. A shutdown hook deletes the token files.
- **Evidence in a directory of its own:** `<evidence-dir>/replay/<Class>.<method>[n]/`, a full evidence directory with its own `report.html` and `summary.json`. The next Replay of that scenario replaces it, and the original run's files are never touched. The Replay's report links back to the original run (for a CI failure, it names only the commit). Its `summary.json` gets a `replay` object whose `verdict` is `flaky`, `passes-locally`, `fails-at-same-step`, `fails-at-other-step`, `passed-elsewhere` or `passed`. Flaky means only a pass on the same machine, tool and browser.
- **The code lives in `unified-test-api`** (`internal.console`) with no new dependency. The Unified Console and the command runner are the core the live session (#288) will reuse; Replay is built on its own needs and doesn't wait for it, nor for Step Changes (#723).

## Considered Options

- **Standard input, or a file the JVM polls.** Stdin is the build tool's pipe in a forked test JVM, and a polled file has no good way to send answers back.
- **An MCP server for AI Agents.** Each AI Agent client needs its own setup. A command any AI Agent can run reaches all of them.
- **A Maven or Gradle goal per command, `curl`, or a class in the jar run with `java -cp`.** A goal costs 3 to 10 s to start each time, `curl` isn't Java, and `java -cp` needs a long, machine-specific line.
- **Always a visible Playwright browser.** A TestBench-only project usually has no Playwright, and a Selenium-only bug often doesn't reproduce on Playwright.
- **Downloading the CI run's evidence for a CI failure.** The Replay rebuilds the run from the code, so the line only needs a handful of values.
- **Writing a Replay's evidence where tests normally write.** Every build run rewrites the evidence root's report and each test's folder, so the Replay would destroy the failure it is replaying.

## Consequences

- `user-steps.json` and `summary.json` gain `browser`, `invocation` and the run's commit for every run, and `summary.json` gains the `vaadin.testing.*` settings passed with `-D`. All of these are compatible with schema v1.
- The `write-unified-ui-tests` skill gets a "Replay a failure" section. It tells the AI Agent to read the failure and its evidence first, Replay only when that isn't enough, report a flaky test and never patch it, and always finish with `end`.
- The CI setup guide gets the Gradle forwarding snippet and a note about Surefire's `forkedProcessTimeoutInSeconds`.
- A POM fork timeout below the idle timeout can kill a held Replay. It is documented, not detected.
