---
status: accepted
---

# A Review Server, started by a build goal in the project, runs only the run's own build lines

The guided report ([#1043](https://github.com/parttio/unified-testing-tool/issues/1043)) does more than show evidence. A person records a video of a test that has none, applies a fix, rechecks a test and watches it turn green, Replays it live, and asks their AI Agent for a Test Diagnosis. ADR 0039's page opens from disk and can run nothing. We decide that **a loopback Review Server, started by a build goal in the project (`mvn unified:review`), serves the page and runs the build lines the run itself wrote**. The goal takes a run's evidence from the project's own last run, or from CI by the run's URL or the artifact's zip. Its jobs are layered over that evidence in a **Review Session**, so a failure from CI is fixed locally one change at a time, and every recheck shows what changed. **A Test Diagnosis is handed to the AI Agent session the person already has open**; the server never starts an AI Agent itself. The page opened from disk stays as it is: read-only, with the command under each button.

## Decisions

- **Started by a goal, in the project.** Run where the tests are, the goal knows the project, its modules and its build tool, so nothing has to be linked by hand:
  ```
  mvn unified:review                                    # the module's last run
  mvn unified:review -Dunified.from=<CI run URL or zip>  # a run from CI
  ```
  - A new module, `unified-test-maven-plugin`, holds the goal. The server itself is in `unified-test-api`, at the run's version, and the goal starts it.
  - `mvn unified:review` works once the plugin is in the `pom.xml`, or its group is in the person's `pluginGroups`. The setup in the guide and the Migration Recipes add it. Where it isn't, the CI log and `summary.md` print the line with the full coordinates and the run's own version, which works in any checkout as it is: `mvn org.vaadin.addons:unified-test-maven-plugin:<version>:review -Dunified.from=<this run's URL>`.
  - Gradle gets the same task, `./gradlew unifiedReview`, from a Gradle plugin. Gradle has no form without declaring the plugin, so the Gradle line needs the `plugins {}` entry first. It comes after Maven.
  - The goal prints the page's URL and opens it in the default browser when there is one. It keeps the terminal until Ctrl-C, or an idle timeout with no page open.
  - The page is the same `report.html`. Served, it finds the server and turns its buttons on. Opened from disk, it shows the goal's line to start one.
- **Evidence from CI, by its URL.** CI changes nothing: it uploads the evidence directory, as the CI guide says.
  - `-Dunified.from` takes a GitHub Actions run's URL, an artifact's zip, or a directory. A run's URL is downloaded with `gh run download` when `gh` is installed, and otherwise with the GitHub API and a token from `GITHUB_TOKEN`. A run with one evidence artifact per Testing Tool asks which, or takes `-Dunified.artifact=unified-evidence-selenium`.
  - The evidence is unpacked into `target/unified-review/<run>/`, and the review's jobs run in the checkout.
  - The checkout's commit is compared with CI's, as `replay.commit` does: a different commit warns, and never refuses.
  - A line for a Testing Tool or browser that isn't here fails as a local build would, and the page names what is missing.
- **It runs only the build lines the run wrote, never a command from the page.** The page sends an action, a scenario and, for a Replay, a step; the server builds the command from the run's own data:

  | Action | Command |
  |---|---|
  | Recheck | the scenario's Replay line without `replay.step`, with the run's `-D` settings |
  | Record a video | its `runAgain` line for `video` |
  | Replay | its Replay line, with the step chosen on the page |
  | Apply the suggested change | the `ApplyDidYouMean` line, for the scenarios the person chose |
  | Recheck everything | the run's own build line, for every scenario |

  These lines already carry the Testing Tool, the browser, the Viewport, the build tool and its plugin. The server adds `-Dvaadin.testing.evidence-dir` and nothing else, and runs them with the project's own `mvnw` when there is one.
- **One job at a time.** Two builds in one module write the same `target/`. A held Replay is a job: Recheck waits until it ends, and the page says so.
- **A Replay runs under the server.** The server starts its line and reads its `console.json`. The page's live mode talks to the Replay's endpoint through the server, so one page, on one origin, holds the coach and the live page. ADR 0026's endpoint, commands and pairing stay as they are; `UnifiedConsole.java` still works beside it.
- **The Review Session: the evidence a review started from, and every job since.** The evidence the review started from (the base) is never written to.
  - Each job writes its evidence to a directory of its own, `target/unified-review/session/<n>-<action>-<scenario>/`, through `vaadin.testing.evidence-dir`.
  - `session.json` lists, for each job: when it ran, its command, its scenarios, their results, and the working tree when it started (the commit, and the files that differ from it, with a hash of their diff).
  - A scenario's result is its latest job's. The page shows how it got there: "failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to `ProfileViewTest.java`".
  - A recheck that passes with no change since the failed run is "passes now, with nothing changed": a flaky test, not a fix.
  - Recheck everything is the last step. It can show a new failure caused by a fix, and it is the run a person commits with.
  - The session is files, as the run's evidence is. A restarted goal resumes it, and an AI Agent reads `session.json` as it reads `summary.json` (ADR 0039). `mvn clean` ends it.
- **The server changes the code only on a person's click, and never commits.** A fix the run offers (the `ApplyDidYouMean` recipe), or an option of a Test Diagnosis (a patch), is applied to the working tree when the person picks it, after `git apply --check`. Everything else is the person's own edit in the IDE. Nothing is committed, stashed, reset or switched. A person reviews the session's changes with `git diff`, as after any recipe.
- **A Test Diagnosis is handed to the person's own AI Agent session, never started by the server.** A Test Diagnosis is an AI Agent's account of why one scenario fails or proves nothing, ending in a decision for the person. The run's own text never needs one (#1043).
  - **Ask your AI Agent** on the page writes a request, `target/unified-review/requests/<n>.md`: the scenario, its evidence files, the session's history, and the task. The task is to find the cause, change no file, and write `target/unified-review/diagnoses/<scenario>.json` in a fixed format: a finding, the files read, a question, options (a label, a patch or none, a note), and anything else worth deciding.
  - The page shows one line to paste into the AI Agent session the person already has open, in the IDE or the terminal: `Run the Test Diagnosis in target/unified-review/requests/3.md`. A new skill, `diagnose-unified-ui-tests`, shipped beside `write-unified-ui-tests` and `resolve-migration-markers`, describes the request and the format, so any AI Agent that reads files can answer it, not only Claude Code.
  - The server watches `diagnoses/`, and the page shows the Test Diagnosis as soon as the file is written, marked as an AI Agent's, never as the run's. A file that doesn't match the format is shown as text, with no options.
  - The server compares the working tree when the request was made with the one when the Test Diagnosis arrived. If files changed, the page says so and shows the diff, beside the Test Diagnosis.
  - Nothing is started in the background, and nothing is billed beyond what the person's own session uses. An AI Agent that is already Replaying the scenario with the person (ADR 0026's pairing) answers in that same session.
- **Loopback, with a token, as the Replay's endpoint.** The server listens on `127.0.0.1` with a random port, and a token in the URL and in an owner-only `target/unified-review/server.json`. It refuses a request whose `Host` isn't `127.0.0.1:<port>` (DNS rebinding), and sends no CORS headers. It runs only the builds above, which run the project's own code, as the person's own `mvn test` does.

## Considered Options

- **A single-file `Review.java` the run writes into the evidence directory**, as `UnifiedConsole.java` is written. It needs no plugin, and its version always matches the evidence. But started from a downloaded artifact it has to be told where the checkout is (`--project`), and from the checkout where the artifact is. The goal starts in the project and takes the run's URL, so there is one thing to point at, not two.
- **A main class in `unified-test-api`'s jar, as `CompareRuns` is.** The person would have to find the jar's path first. The goal resolves it.
- **A server that starts the AI Agent headless (`claude -p` and the like).** One click, but it runs a second AI Agent outside the person's view. It is tied to one AI Agent's command line, and with an API key in the environment, `claude -p` bills it. The person's open session already has the context, the permissions and their plan.
- **Growing the Replay's endpoint into the server.** That endpoint lives in a test JVM, which a Recheck replaces. The review outlives every job.
- **Keeping the test JVM open after the run.** It would block the build, and a Recheck would still need a new JVM.
- **An IDE plugin.** One per IDE, and nothing for an AI Agent or a terminal.
- **A server in CI, or a hosted one.** The fix is made in a local checkout. A remote server would need the code, the network and credentials, and would still have to send the change back.
- **The page alone, copying each command (today).** It stays as the fallback. It can't show a recheck turn green, and the person runs every line by hand.

## Consequences

- ADR 0039 is amended: the page can be served by the Review Server, and its buttons only work when it is. Opened from disk, nothing changes.
- A new module, `unified-test-maven-plugin`, and later a Gradle plugin. Its tests cover: the commands it builds, one job at a time, the session's layering, a download from a run's URL, the `Host` check, and a Test Diagnosis whose AI Agent changed a file.
- `summary.json` needs the module's directory, relative to the project's root, so `-Dunified.from` run at the root finds the module of a downloaded run. It also needs the run's URL in CI, for the line the CI log prints.
- The `runAgain` lines and the Replay lines become something a program runs, not only text a person copies. Their format is now an interface: a change to it is a change to the server.
- A Test Diagnosis takes one paste, not one click. That is the price of using the session the person already has, with no second AI Agent and no API key.
- Terms for GLOSSARY.md once accepted, with the page's name (#1043): *Review Server*, *Review Session*, *Test Diagnosis*.
- _Amended 2026-12-10 in [#1057](https://github.com/parttio/unified-testing-tool/issues/1057):_ a recheck that needs two Testing Tools or several Viewports. A run compared with another Testing Tool, and the runs `CompareRuns` compares, have problems of their own in `summary.json`: a scenario that differs on another Testing Tool, or what a Viewport loses. Each carries its `recheck`, written by the run from the scenarios' own Replay lines: the reference's line, then the other Testing Tool's with `vaadin.testing.user-steps.compare-dir` set to the first's evidence; or the line at the widest Viewport and at the other, then `CompareRuns` over both. From disk, the page shows that line, as for every other action. The Review Server will run it as one job, `recheck-compared`, which keeps this ADR's rules:
  - **The page sends the problem, never the line.** The job is built from the problem's `recheck` in the base's `summary.json`, which the run wrote, as the other actions are built from the run's lines; its parts are split at `; `, and each test line gets `-Dvaadin.testing.evidence-dir` for a directory of the job's own (`<job>/<tool>/`, `<job>/viewport-<name>/`) in place of `target/unified-recheck/…`, and its `compare-dir` the first part's. `CompareRuns` runs in the server's JVM, which has it, not through `mvn exec:java`.
  - **One job, its parts one after the other.** It still holds the one build at a time: a part that fails its tests doesn't stop the next, since the comparison is the result, and Recheck waits while it runs.
  - **Its result is the comparison's.** The scenario is fixed when the second run's comparison, or the job's `CompareRuns` summary, no longer has the problem; the Review Session records the job like a `recheck`, its result per scenario the compared run's.
  - **A Testing Tool or Viewport that isn't here** fails as a local build would, and the page names it, as for any line.
  - **Runs compared from CI** (`-Dunified.from` with a `CompareRuns` directory) are a review of their own: the base is the comparison's `summary.json`, whose scenarios are in the runs' directories beside it, and its problems' rechecks are the only test actions it offers.

  Until the server has `recheck-compared`, a served page shows the line too, and says that the server runs one Testing Tool and one Viewport at a time.
- _Amended 2026-12-11 in [#1068](https://github.com/parttio/unified-testing-tool/issues/1068):_ the full console page from the served page, and *fixed in this session* for more than failures.
  - **Open the full console.** The live panel keeps its quick commands and links to the held Replay's own console page, opened in a window of its own. The link is the server's (`GET /replay/console`, with the server's token like every other request): it reads the port and token from the Replay's `console.json`, as it does to pass on a command, and answers with a redirect to `http://127.0.0.1:<port>/?token=…`. The console page is not embedded (it refuses frames) and not proxied: it talks to its own endpoint, as when the Replay opens it, and the served page still talks to one origin. The Replay's token reaches only the person's browser, in that redirect; `/api/replay` and `/api/review` never carry it. With no Replay held, the link answers a page that says so.
  - **One story.** The server sends the panel's commands with `X-Replay-From: report`, so the Replay's conversation keeps them (ADR 0026, amended) and the console page's Conversation shows them as the person's own.
  - **Fixed, told by the recheck's own evidence.** Each job records, from its own `summary.json`, the problems each test it ran is in (kind, title, views). A `proves-nothing` problem, or Unnamed Controls (`finding`), is fixed when each of its tests passes, its latest recheck's evidence no longer has it, and the working tree changed since the last evidence that had it. A doubt is matched by its title, which names its step; Unnamed Controls by a view they share, or either seen on every view. Gone with nothing changed is not fixed. `session.json` and `/api/review` gain `problems`: what the rechecks tell of each of the base's problems, by its place.
  - **A change is any change.** As for failures, a change is any file of the working tree that differs, not only the files the test's evidence names. Narrowing it to the test class and the views it opened would call a real fix flaky whenever the fix is in a service, a stylesheet or a dependency the evidence doesn't name. The cost is the other way: a flaky test rechecked after an unrelated edit counts as fixed. Its history names the file that changed, so the person sees it.
  - `compared` and `viewport` problems are not told until the server runs `recheck-compared`; the coach says so.
