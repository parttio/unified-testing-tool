---
status: proposed
---

# A review server that the evidence directory carries, running only the run's own build lines

The guided report ([#1043](https://github.com/parttio/unified-testing-tool/issues/1043)) does more than show evidence. A person records a video of a test that has none, applies a fix, rechecks a test and watches it turn green, Replays it live, and asks an AI Agent for a Test Diagnosis. ADR 0039's page opens from disk and can run nothing. We decide that **a loopback review server, a single-file Java program that every run writes into its evidence directory, serves the page and runs the build lines the run itself wrote**. Its runs are layered over the evidence it started from in a **review session**, so a failure from CI is fixed locally one change at a time, and every recheck shows what changed. The page opened from disk stays as it is: read-only, with the command under each button.

## Decisions

- **Started by one command, from the evidence directory.** Every run writes `Review.java` beside `report.html`, as a Replay writes `UnifiedConsole.java` (ADR 0026). It is a single-file program on the JDK alone (`HttpServer`, `ProcessBuilder`), with no install, no plugin, and the same file for Maven and Gradle:
  ```
  java target/surefire-reports/unified-evidence/Review.java
  ```
  - It prints the page's URL and opens it in the default browser when there is one. It stops on Ctrl-C, or after an idle timeout with no page open.
  - The CI log, `summary.md` and the page opened from disk print this line, as they print the Replay line today.
  - The page is the same `report.html`. Served, it finds the server and turns its buttons on; opened from disk, it finds none and shows the line to start one.
- **It runs only the build lines the run wrote, never a command from the page.** The page sends an action, a scenario and, for a Replay, a step; the server builds the command from the run's own data:

  | Action | Command |
  |---|---|
  | Recheck | the scenario's Replay line without `replay.step`, with the run's `-D` settings |
  | Record a video | its `runAgain` line for `video` |
  | Replay | its Replay line, with the step chosen on the page |
  | Apply the suggested change | the `ApplyDidYouMean` line, for the scenarios the person chose |
  | Recheck everything | the run's own build line, for every scenario |
  | Run a Test Diagnosis | the AI Agent's command (below) |

  These lines already carry the Testing Tool, the browser, the Viewport, the build tool and its plugin. The server adds `-Dvaadin.testing.evidence-dir` and nothing else.
- **One job at a time.** Two builds in one module write the same `target/`. A held Replay is a job: Recheck waits until it ends, and the page says so. A Test Diagnosis is a job too, since an AI Agent may run builds of its own.
- **A Replay runs under the server.** The server starts its line and reads its `console.json`. The page's live mode talks to the Replay's endpoint through the server, so one page, on one origin, holds the coach and the live page. ADR 0026's endpoint, commands and pairing stay as they are; `UnifiedConsole.java` still works beside it.
- **The review session: the evidence a review started from, and every job since.** The evidence the server opened (the base) is never written to.
  - Each job writes its evidence to a directory of its own, `review/<n>-<action>-<scenario>/`, through `vaadin.testing.evidence-dir`.
  - `review/session.json` lists, for each job: when it ran, its command, its scenarios, their results, and the working tree when it started (the commit, and the files that differ from it, with a hash of their diff).
  - A scenario's result is its latest job's. The page shows how it got there: "failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to `ProfileViewTest.java`".
  - A recheck that passes with no change since the failed run is "passes now, with nothing changed": a flaky test, not a fix.
  - Recheck everything is the last step. It can show a new failure caused by a fix, and it is the run a person commits with.
  - The session is files, as the run's evidence is. A restarted server resumes it, and an AI Agent reads `session.json` as it reads `summary.json` (ADR 0039).
- **Evidence from CI is fixed locally.** CI changes nothing: it uploads the evidence directory, as the CI guide says. Locally, the server is started on that evidence, with the project's checkout:
  ```
  java ~/Downloads/unified-evidence-selenium/Review.java --project .
  java target/surefire-reports/unified-evidence/Review.java --from <run URL, zip or directory>
  ```
  `--from` takes the artifact's zip or directory, or a GitHub Actions run URL, downloaded with `gh run download` when `gh` is installed. Its jobs run in the checkout and write their evidence beside the downloaded evidence. The checkout's commit is compared with CI's, as `replay.commit` does: a different commit warns, and never refuses. A line for a Testing Tool or browser that isn't here fails as a local build would, and the page names what is missing.
- **The server changes the code only on a person's click, and never commits.** A fix the run offers (the `ApplyDidYouMean` recipe) or an option of a Test Diagnosis (a patch) is applied to the working tree, after `git apply --check`, when the person picks it. Everything else is the person's own edit in the IDE. Nothing is committed, stashed, reset or switched. A person reviews the session's changes with `git diff`, as after any recipe.
- **A Test Diagnosis is the AI Agent's, and is asked for.** It is an AI Agent's account of why one scenario fails or proves nothing, ending in a decision for the person; the run's own text never needs one (#1043).
  - The AI Agent's command is a setting, `--agent '<command>'` or `UNIFIED_REVIEW_AGENT`, and defaults to Claude Code (`claude -p`). The button names the command it will run. When that command isn't on the `PATH`, the page says how to set another, and offers no diagnosis until one is set.
  - The server writes a prompt: the scenario's evidence files and the session's history, with the task to find the cause, change no file, and write `review/diagnoses/<scenario>.json`. That file holds a finding, the files read, a question, options (a label, a patch or none, a note), and anything else worth deciding.
  - The AI Agent runs in the project directory with its own permissions. The server compares the working tree before and after. If the AI Agent changed a file, the page says so and shows the diff, beside the Test Diagnosis.
  - The page shows the Test Diagnosis marked as an AI Agent's, never as the run's (#1043). A file that doesn't match the format is shown as text, with no options.
- **Loopback, with a token, as the Replay's endpoint.** The server listens on `127.0.0.1` with a random port, and a token in the URL and in an owner-only `review/server.json`. It refuses a request whose `Host` isn't `127.0.0.1:<port>` (DNS rebinding), and sends no CORS headers. It runs only the builds above, which run the project's own code, as the person's own `mvn test` does.

## Considered Options

- **A Maven plugin goal (`mvn unified:review`).** Familiar and easy to find, and both need the project's checkout to recheck anything. But the goal has to be declared in the `pom.xml` or typed with its full coordinates, Gradle needs a second one, and the plugin's version can differ from the run's. `Review.java` is written by the run itself, so its version always matches the evidence it serves, and the CI log can print a line that works as it is.
- **A main class in `unified-test-api`'s jar, as `CompareRuns` is.** The jar's path is on the machine that ran the tests. On a machine that downloaded the artifact, it would have to be found or fetched first.
- **Growing the Replay's endpoint into the server.** That endpoint lives in a test JVM, which a Recheck replaces. The review outlives every job.
- **Keeping the test JVM open after the run.** It would block the build, and a Recheck would still need a new JVM.
- **An IDE plugin.** One per IDE, and nothing for an AI Agent or for an artifact opened from CI.
- **A server in CI, or a hosted one.** The fix is made in a local checkout. A remote server would need the code, the network and credentials, and would still have to send the change back.
- **The page alone, copying each command (today).** It stays as the fallback. It can't show a recheck turn green, and the person runs every line by hand.

## Consequences

- ADR 0039 is amended: the page can be served, by the review server, and its buttons only work when it is. Opened from disk, nothing changes.
- One more program to keep, written by every run. It needs its own tests: the commands it builds, one job at a time, the session's layering, the `Host` check, and an AI Agent that changes a file.
- `summary.json` needs the module's directory, relative to the project's root, so a server started from a downloaded artifact runs its lines in the right place.
- Each job writes its own evidence directory, so a long session grows `review/`. Deleting the directory ends the session; the base evidence is untouched.
- The `runAgain` lines and the Replay lines become something a program runs, not only text a person copies. Their format is now an interface: a change to it is a change to the server.
- An AI Agent's own builds during a Test Diagnosis are its business. The server only checks the working tree afterwards. It can't stop an AI Agent that ignores "change no file", only show what it changed.
- Terms for GLOSSARY.md once accepted, with the page's name (#1043): *Review Server*, *Review Session*, *Test Diagnosis*.
