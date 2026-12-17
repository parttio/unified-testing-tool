# Running in CI

The Unified API needs no CI plugin. When the tests have run, it writes its reports itself, from inside the test JVM: every test's User Steps, the failure evidence, and the run summary (`summary.md`). On GitHub Actions it also puts that summary on the job's summary page. This page shows the CI setup that makes the most of it. [Reading reports and failures](reports-and-failures.md) explains what the reports contain.

| What you get | Needs |
|---|---|
| Failed tests' User Steps in the CI log | nothing |
| The report's link and the next To-do at the end of the CI log, on every run | nothing |
| `summary.md`: what the report's To do list says, each To-do linked to its page in `report.html`, then the tests changed in the pull request and the failed tests | nothing: written to `target/surefire-reports/unified-evidence/` |
| `report.html`: the same run in a browser, with every scenario's User Steps and the failure screenshots | nothing: written next to `summary.md`; read it from the artifact |
| `summary.json`: the same run as data, for a script or an agent | nothing: written next to `summary.md` |
| The summary on the GitHub job's page | GitHub Actions: nothing |
| **Changed in this PR** in the summary | the git history and the base branch in the checkout |
| How each changed scenario's User Steps differ from the base branch's | the base branch's evidence artifact, downloaded |
| Where the Testing Tools' runs differ | a job after the others, with `CompareRuns` ([below](#comparing-the-testing-tools-runs)) |
| Every test's User Steps and failure screenshots after the build | an artifact upload of the evidence directory |

## GitHub Actions

A complete workflow, saved as `.github/workflows/ui-tests.yml`: the tests on Browserless on every push and pull request, and the same tests in a browser with Playwright.

```yaml
name: UI tests

on:
  push:
    branches: [main]
  pull_request:

permissions:
  contents: read
  actions: read   # to download the base branch's evidence

jobs:
  browserless:
    runs-on: ubuntu-latest
    steps:
      # history and the base branch, for "Changed in this PR"
      - uses: actions/checkout@v4
        with:
          fetch-depth: 0
      - name: Fetch the pull request's base branch
        if: github.event_name == 'pull_request'
        run: git fetch --no-tags origin "+refs/heads/${GITHUB_BASE_REF}:refs/remotes/origin/${GITHUB_BASE_REF}"
      # the base branch's last evidence, to diff each changed scenario's User Steps against it
      - name: Download the base branch's last User Steps
        if: github.event_name == 'pull_request'
        continue-on-error: true
        env:
          GH_TOKEN: ${{ github.token }}
        run: |
          for run in $(gh run list --workflow ui-tests.yml --branch "$GITHUB_BASE_REF" --event push \
              --status completed --limit 5 --json databaseId --jq '.[].databaseId'); do
            gh run download "$run" --name unified-evidence-browserless --dir "$RUNNER_TEMP/base-user-steps" && break
            rm -rf "$RUNNER_TEMP/base-user-steps"
          done
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: Tests on Browserless
        run: mvn -B -ntp verify -Dvaadin.testing.user-steps.baseline-dir="$RUNNER_TEMP/base-user-steps"
      # every test's User Steps and failure evidence, also when the build passes
      - name: Upload Unified evidence
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: unified-evidence-browserless
          path: '**/target/*-reports/unified-evidence/'
          if-no-files-found: ignore

  playwright:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
        with:
          fetch-depth: 0
      - name: Fetch the pull request's base branch
        if: github.event_name == 'pull_request'
        run: git fetch --no-tags origin "+refs/heads/${GITHUB_BASE_REF}:refs/remotes/origin/${GITHUB_BASE_REF}"
      # the base branch's last evidence, to diff each changed scenario's User Steps against it
      - name: Download the base branch's last User Steps
        if: github.event_name == 'pull_request'
        continue-on-error: true
        env:
          GH_TOKEN: ${{ github.token }}
        run: |
          for run in $(gh run list --workflow ui-tests.yml --branch "$GITHUB_BASE_REF" --event push \
              --status completed --limit 5 --json databaseId --jq '.[].databaseId'); do
            gh run download "$run" --name unified-evidence-playwright --dir "$RUNNER_TEMP/base-user-steps" && break
            rm -rf "$RUNNER_TEMP/base-user-steps"
          done
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: Compile
        run: mvn -B -ntp test-compile
      # the libraries the browser needs on the runner; the run downloads the browser itself
      - name: Install the libraries Chromium needs
        run: >
          mvn -B -ntp exec:java
          -Dexec.mainClass=com.microsoft.playwright.CLI
          -Dexec.classpathScope=test
          -Dexec.args="install-deps chromium"
      # a failed test keeps Playwright's trace, grouped by User Step
      - name: Tests on Playwright
        run: >
          mvn -B -ntp verify -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.trace=on-failure
          -Dvaadin.testing.user-steps.baseline-dir="$RUNNER_TEMP/base-user-steps"
      - name: Upload Unified evidence
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: unified-evidence-playwright
          path: '**/target/*-reports/unified-evidence/'
          if-no-files-found: ignore
```

In a multi-module build, run the Playwright CLI in the module that has the tests (`-pl <module>`), after `mvn install -DskipTests`.

What each part does:

- **The job summary.** GitHub Actions sets `GITHUB_STEP_SUMMARY` in every job, and the Unified API appends `summary.md` to it, so the summary shows on the job's page and on the pull request's checks. Each job adds its own block, headed with its Testing Tool, and opens with what the report's To do list says: the sentence, then the To-dos in order *([#1086](https://github.com/parttio/unified-testing-tool/issues/1086))*. Each To-do links to its page in `report.html`, which works in the downloaded artifact, not on the job's page. To leave it out, set `vaadin.testing.user-steps.github-summary` to `false`.
- **The log.** Every run ends its log with the report's link and the next To-do, `Next to do: 1. Fix a failing test — CheckoutTest › pays: … → file://…/report.html#todo=1`, or `Nothing to do.` *([#1086](https://github.com/parttio/unified-testing-tool/issues/1086))*: on a developer's machine the link opens the report; in CI it names the file in the evidence artifact ([The report's link in the build log](reports-and-failures.md#the-reports-link-in-the-build-log)).
- **Changed in this PR.** In a pull request GitHub sets `GITHUB_BASE_REF`, and the Unified API compares `HEAD` with `origin/<base branch>`. `actions/checkout` fetches one commit and no other branch by default, so the workflow asks for the history (`fetch-depth: 0`) and fetches the base branch. Without them the section is left out and one line is logged; the rest of the summary is unchanged.
- **The base branch's User Steps.** In a pull request, the job downloads the evidence artifact its Testing Tool's job uploaded in the base branch's last finished push run (skipping runs without one, such as cancelled runs), and `vaadin.testing.user-steps.baseline-dir` points the run summary at it. Each changed scenario then shows how its User Steps differ, as a diff. The download needs `actions: read`; when it finds nothing, for example after the artifact expired, the summary says so in one line and shows the steps in full. On a push the directory isn't there and isn't read: the diff is only in **Changed in this PR**.
- **The evidence artifact.** `target/surefire-reports/unified-evidence/` holds `summary.md`, `report.html` and `summary.json`, and for every test, passed or failed, its `user-steps.txt` and `user-steps.json`, plus a screenshot (browsers) or the component tree (Browserless) when it failed. `if: always()` keeps it when the build passes too. A reviewer downloads it from the run's page, unzips it and opens `report.html`; an agent reads `summary.json`, then the `user-steps.json` of the scenarios it names.

### Comparing the Testing Tools' runs

With a job per Testing Tool, the jobs run side by side and none has another's evidence, so `vaadin.testing.user-steps.compare-dir` has nothing to read. A job after them compares what they uploaded, with the `CompareRuns` command of `unified-test-api`:

```yaml
  compare:
    name: Compare Testing Tools
    needs: [browserless, playwright]
    if: ${{ !cancelled() }}        # also when a job failed: that is when the comparison says most
    runs-on: ubuntu-latest
    steps:
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - name: Download the jobs' Unified evidence
        env:
          GH_TOKEN: ${{ github.token }}
        run: gh run download "$GITHUB_RUN_ID" --repo "$GITHUB_REPOSITORY" --pattern 'unified-evidence-*' --dir evidence || true
      - name: Compare the runs
        run: |
          mvn -B -ntp -q dependency:copy -Dartifact=org.vaadin.addons:unified-test-api:<version> -DoutputDirectory=tools
          java -cp "tools/*" com.vaadin.testing.unified.report.CompareRuns --out comparison evidence/* || [ $? -eq 2 ]
      - uses: actions/upload-artifact@v4
        if: always()
        with:
          name: unified-comparison
          path: |
            comparison/
            evidence/
```

It needs `actions: read`, and the evidence artifacts named as above (`unified-evidence-<tool>`). The job's summary page then says, for each Testing Tool against Browserless, which scenarios pass on one and fail on the other, which take different User Steps and where they part, and whether both runs tested the same commit ([what it says](reports-and-failures.md#compared-with-another-testing-tool)). It reports and fails nothing: exit code 2 means fewer than two Testing Tools left evidence, which the jobs before it already show.

`comparison/report.html` is the same [Unified Report](reports-and-failures.md#the-run-report-reporthtml) a run writes, for all the runs at once: its side panel lists each run with its counts, and its [Compare page](reports-and-failures.md#the-compare-page) is a table of the tests against each run, Browserless first, each cell how the test ended there. Every scenario of every run opens from it, with its evidence read from its run's directory, so keep `evidence/` in the artifact next to it. It is written to `target/runs-compared` without `--out`.

On another CI server the command is the same: give it the evidence directories the jobs kept.

### A weekly responsive run: comparing Viewports

Whether the application still works on a phone is worth a run of its own, not a cost on every build ([ADR 0011](../adr/0011-responsive-testing-viewports-layout-findings-viewport-comparison.md)): run the same tests once per Viewport, with the [layout checks](assertions-and-waiting.md#layout) on, then `CompareRuns` compares the runs with the widest. A scheduled workflow:

```yaml
name: Responsive
on:
  schedule:
    - cron: '17 3 * * 1'   # Mondays
  workflow_dispatch:
jobs:
  viewport:
    strategy:
      fail-fast: false
      matrix:
        viewport: ['phone:375x667', 'tablet:768x1024', 'desktop:1280x720']
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - run: >-
          mvn -B -ntp test -Dvaadin.testing.tool=playwright
          -Dvaadin.testing.viewport=${{ matrix.viewport }}
          -Dvaadin.testing.layout-checks=on -Dvaadin.testing.layout-checks.screenshots=on
      - uses: actions/upload-artifact@v4
        if: always()
        with:
          name: unified-evidence-${{ strategy.job-index }}
          path: target/surefire-reports/unified-evidence/
  compare:
    needs: viewport
    if: ${{ !cancelled() }}
    runs-on: ubuntu-latest
    steps:
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - uses: actions/download-artifact@v4
        with:
          pattern: unified-evidence-*
          path: evidence
      - run: |
          mvn -B -ntp -q dependency:copy -Dartifact=org.vaadin.addons:unified-test-api:<version> -DoutputDirectory=tools
          java -cp "tools/*" com.vaadin.testing.unified.report.CompareRuns --out comparison evidence/* || [ $? -eq 2 ]
      - uses: actions/upload-artifact@v4
        if: always()
        with:
          name: unified-comparison
          path: |
            comparison/
            evidence/
```

Which tests take part is the build's choice: a Maven profile or JUnit tags. A test with its own `@Viewport` runs at that size in every run and is listed as not compared.

The job summary gets a table of scenarios against Viewports (✘ fails, ⚠ Layout Findings, components lost, ⑂ where the runs take other User Steps), then each finding and each lost component that needs review. `comparison/report.html` is the page to review: the Unified Report. *([#1057](https://github.com/parttio/unified-testing-tool/issues/1057))* It opens on what the Viewports lose, as To-dos on the view they show in (`button “Pay” clipped by div.footer at phone 375 × 667`), each opening on the widest's screenshot and that size's side by side, with the line that runs it again at both sizes. Its [Compare page](reports-and-failures.md#the-compare-page) is the same table in words *([#1094](https://github.com/parttio/unified-testing-tool/issues/1094))*: a column per Viewport, the widest first, each cell how the test ended at that size (`⚠ passed but lost a component`, `· 1 Layout Finding`) and a link to the run at that size, each row that differs with *See both →* to its To-do. A cell, and a To-do's *Both sizes*, show **At each Viewport** *([#1097](https://github.com/parttio/unified-testing-tool/issues/1097))*: every point the run measured, with both screenshots, its Layout Findings, the components lost, those the AppLayout drawer or the MenuBar overflow hides as explained, and the step where the sizes part. Keep `evidence/` in the artifact next to it: the page reads the screenshots and the runs there. `comparison/viewport-comparison.json` is the same for an agent. It reports and fails nothing.

### Surefire and Failsafe in one build

The evidence directory is `target/surefire-reports/unified-evidence` whichever plugin runs the tests. A build that runs its Browserless tests with Surefire and its ITs with Failsafe would put both phases in it: one `summary.md` with the counts of both runs, Failsafe's over Surefire's. The migration recipes give every `maven-failsafe-plugin` in `<build><plugins>` and in each profile its own directory, unless it sets one already ([#512](https://github.com/parttio/unified-testing-tool/issues/512)):

```xml
<plugin>
    <artifactId>maven-failsafe-plugin</artifactId>
    <configuration>
        <systemPropertyVariables>
            <vaadin.testing.evidence-dir>${project.build.directory}/failsafe-reports/unified-evidence</vaadin.testing.evidence-dir>
        </systemPropertyVariables>
    </configuration>
</plugin>
```

Without the recipe, add it by hand. The upload above takes both directories (`*-reports`), and `ApplyDidYouMean` reads both. On Gradle, a second test task (`integrationTest`) sets `systemProperty("vaadin.testing.evidence-dir", layout.buildDirectory.dir("integration-test-reports/unified-evidence").get().asFile.path)`.

### Both Testing Tools in one build

The jobs above run the tests once each. To run them on two Testing Tools in one `mvn verify`, give the plugin an execution per Testing Tool, and give each execution its own directories. Executions share the defaults, so without them the second execution silently overwrites the first's reports, its `summary.md` and `report.html`, and Failsafe's summary, and `verify` then checks only the last Testing Tool:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-failsafe-plugin</artifactId>
    <executions>
        <!-- spring-boot-starter-parent declares this one: without it, the tests run a third time, on Browserless -->
        <execution>
            <id>default</id>
            <configuration>
                <skip>true</skip>
            </configuration>
        </execution>
        <execution>
            <id>it-browserless</id>
            <goals>
                <goal>integration-test</goal>
                <goal>verify</goal>
            </goals>
            <configuration>
                <reportsDirectory>${project.build.directory}/failsafe-reports/browserless</reportsDirectory>
                <summaryFile>${project.build.directory}/failsafe-reports/browserless/failsafe-summary.xml</summaryFile>
                <systemPropertyVariables>
                    <vaadin.testing.tool>browserless</vaadin.testing.tool>
                    <vaadin.testing.evidence-dir>${project.build.directory}/failsafe-reports/browserless/unified-evidence</vaadin.testing.evidence-dir>
                </systemPropertyVariables>
            </configuration>
        </execution>
        <execution>
            <id>it-playwright</id>
            <goals>
                <goal>integration-test</goal>
                <goal>verify</goal>
            </goals>
            <configuration>
                <reportsDirectory>${project.build.directory}/failsafe-reports/playwright</reportsDirectory>
                <summaryFile>${project.build.directory}/failsafe-reports/playwright/failsafe-summary.xml</summaryFile>
                <systemPropertyVariables>
                    <vaadin.testing.tool>playwright</vaadin.testing.tool>
                    <vaadin.testing.evidence-dir>${project.build.directory}/failsafe-reports/playwright/unified-evidence</vaadin.testing.evidence-dir>
                    <!-- the run before this one, for "Compared with Browserless" in this run's summary -->
                    <vaadin.testing.user-steps.compare-dir>${project.build.directory}/failsafe-reports/browserless/unified-evidence</vaadin.testing.user-steps.compare-dir>
                </systemPropertyVariables>
            </configuration>
        </execution>
    </executions>
</plugin>
```

- **Three settings per execution.** `reportsDirectory` and `summaryFile` are Failsafe's; `vaadin.testing.evidence-dir` is the Unified API's. Each `verify` goal reads its own execution's summary, so a failure on either Testing Tool fails the build.
- **The parent's execution.** `spring-boot-starter-parent` binds Failsafe with an execution of its own, `default`, which runs the tests on the default Testing Tool, Browserless. Skip it as above. Without that parent there is no `default` execution to skip.
- **The comparison.** Executions bound to the same phase run in the order of the POM, so the second can read the first's evidence: its `summary.md` gets [Compared with Browserless](reports-and-failures.md#compared-with-another-testing-tool), with no `CompareRuns` job.
- **CI.** Upload `target/failsafe-reports/*/unified-evidence/`. On GitHub Actions each run adds its own block, headed with its Testing Tool, to the job summary.
- **Surefire** (tests named `*Test`) is the same with `maven-surefire-plugin`: its own execution is `default-test`, give it the first Testing Tool's settings, and it has no `summaryFile`.

### Selenium (TestBench)

TestBench is under the Vaadin Commercial License and checks it when it loads. Give the job your key as a secret, and use the Chrome that GitHub's Ubuntu runners have installed (Selenium Manager finds its driver):

```yaml
  selenium:
    runs-on: ubuntu-latest
    env:
      VAADIN_OFFLINE_KEY: ${{ secrets.VAADIN_OFFLINE_KEY }}
    steps:
      # the same checkout, fetch, setup-java and upload steps as above
      - name: Tests on Selenium
        run: mvn -B -ntp verify -Dvaadin.testing.tool=selenium
```

### Parallel tests in one JVM

JUnit's parallel execution runs test classes or methods on several threads of one JVM. Browserless and Playwright tests can run that way:

```properties
# src/test/resources/junit-platform.properties, or Surefire/Failsafe configurationParameters
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.classes.default=concurrent
```

- **Playwright** gives each test running at the same time a browser of its own, with its own `Playwright` (Playwright for Java must not be used by two threads at once). A browser is reused by the next test once its test ends, so a run launches as many browsers as tests ran at once, and a sequential run one. All are closed when the run ends.
- **Selenium** reuses one browser per run (`vaadin.testing.selenium.reuse-browser`); a test that finds it in use starts a browser of its own, closed when that test ends.
- **The application** is shared by the tests running at once: give them data that doesn't collide, as for two users at the same time.
- **Log lines** of the application are given to the test whose thread logged them; see [Log lines under the User Step](../spec/12-readable-tests.md#log-lines-under-the-user-step).

### Faster browser runs

In a browser, most of a short test's time is the first page load: every test starts in a new browser context, so the browser loads, parses and starts the application's frontend again. In development mode that frontend is Vaadin's development bundle, about 11 MB of JavaScript with the development tools. And a browser run is bound by the CPU, not by waiting. Two changes, each independent of the other, more than halve the run of this repository's demo on Playwright, 541 tests on 4 cores:

| Run | Time | Faster |
|---|---|---|
| development mode, one JVM | 813 s | |
| a production frontend bundle | 615 s | 1.3 × |
| 3 forks | 467 s | 1.7 × |
| a production frontend bundle and 2 forks | 442 s | 1.8 × |
| a production frontend bundle and 3 forks | 362 s | 2.2 × |

- **A production frontend bundle** halves each page load, from about 840 ms to 450 ms: build it before the tests, and run the application in production mode.
- **Forks**, Surefire's or Failsafe's `forkCount`, run test classes in several JVMs at once, each with its own application and browser.

```xml
<!-- mvn verify -Pproduction-frontend -Dvaadin.testing.tool=playwright -DforkCount=3 -->
<profile>
    <id>production-frontend</id>
    <build>
        <plugins>
            <plugin>
                <groupId>com.vaadin</groupId>
                <artifactId>vaadin-maven-plugin</artifactId>
                <version>${vaadin.version}</version>
                <executions>
                    <execution>
                        <!-- after compile, so the bundle has the application's own components -->
                        <phase>process-classes</phase>
                        <goals>
                            <goal>prepare-frontend</goal>
                            <goal>build-frontend</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <configuration>
                    <systemPropertyVariables combine.children="append">
                        <vaadin.productionMode>true</vaadin.productionMode>
                    </systemPropertyVariables>
                </configuration>
            </plugin>
        </plugins>
    </build>
</profile>
```

- **The production bundle** is Vaadin's prebuilt one when the application adds no frontend of its own, so the build takes seconds and needs no npm install. Otherwise `build-frontend` runs Vite once per build.
- **Production mode** has no development tools and no development-mode error page: a test that checks either one stays in development mode.
- **Forks:** start from one fewer than the cores, and measure: the browser, the application and the test share them. Each fork starts the Spring context once and launches one browser. The run's `summary.md` and `report.html` cover every fork: each rewrites them from all the forks' files when it ends. Each fork has an application of its own, so tests in different forks share no data held in memory, where [parallel tests in one JVM](#parallel-tests-in-one-jvm) share one application. A database outside the JVM is still shared.
- **Browserless** gains nothing from the production bundle: it loads no frontend.

### Replaying a CI failure

Every failed scenario prints a **Replay line**: in the failure message, in `summary.md` and the job summary, and in `summary.json`. Paste it into a checkout of the same code, in the module's directory, and the scenario runs again on the same Testing Tool and browser, held before the failed step, for a person or an AI Agent to look around ([Replaying a failure](replay.md)):

```
mvn verify -Dit.test='EditPersonIT#renamesAPerson' -Dtest=None -Dsurefire.failIfNoSpecifiedTests=false -Dvaadin.testing.replay.step=3 -Dvaadin.testing.replay.invocation=2 -Dvaadin.testing.replay.commit=3f2a9c1 -Dvaadin.testing.tool=selenium -Dvaadin.testing.selenium.browser=chrome
```

Nothing is downloaded from the workflow's artifacts. The line carries the `vaadin.testing.*` settings CI passed with `-D`, and, from CI only (`CI` or `GITHUB_ACTIONS` set), the commit CI ran. On another commit, or with uncommitted changes, the Replay says so and carries on:

```
Replay: CI ran 3f2a9c1; you are on 8b04e77 with uncommitted changes. It may stop at another step.
```

**Gradle** sets `-D` in its own JVM, not in the test JVM. Add this once to `build.gradle`, and the line, `./gradlew test --tests '…' -Dvaadin.testing.replay.step=3 …`, works as on Maven:

```groovy
tasks.withType(Test).configureEach {
    // forwards -Dvaadin.testing.* (and JUnit's timeout mode) from the Gradle command line to the tests
    systemProperties System.properties.findAll { key, value ->
        key.toString().startsWith('vaadin.testing.') || key == 'junit.jupiter.execution.timeout.mode'
    }
}
```

The Gradle plugin `org.vaadin.addons.unified`, which [reviews a run](reports-and-failures.md#the-review-server), does the same for every test task of the project it is applied to *([#1052](https://github.com/parttio/unified-testing-tool/issues/1052))*: with it, the snippet isn't needed. Without either, the settings never reach the tests: the test runs as usual and **the Replay never holds**. A Gradle Replay that runs to the end without `Replay held …` means the snippet is missing. The Gradle form of the line says so under it, in the failure message and in `summary.md`.

**What happens next**, from the console page and its commands to the Replay's own report and verdict, is in [Replaying a failure](replay.md). There too: holding before another step, replaying on another Testing Tool or browser, [the last run's failed scenarios](replay.md#the-last-runs-failed-scenarios), and the [timeouts](replay.md#timeouts) that can end a held Replay (a Surefire or Failsafe fork timeout below 15 minutes).

### Reviewing a CI run in your checkout

A failed run on GitHub Actions ends its `summary.md`, its job summary and its log with one line that serves the run's report from your checkout, with the [Review Server](reports-and-failures.md#the-review-server). Run it at the project's root; it needs no change to your `pom.xml`:

```
mvn org.vaadin.addons:unified-test-maven-plugin:<version>:review -Dunified.from=https://github.com/acme/app/actions/runs/42
```

It downloads the run's evidence artifact with `gh run download` when [`gh`](https://cli.github.com) is installed, else with the GitHub API and a token in `GITHUB_TOKEN` (an artifact needs one even from a public repository). A run with one evidence artifact per Testing Tool asks which, or takes `-Dunified.artifact=unified-evidence-playwright`. The evidence goes into `target/unified-review/run-<id>/<artifact>/`, downloaded once. The module whose tests ran is the one `summary.json` names, and the actions run there, on your code: on another commit than CI's, the review says so and carries on. A line for a Testing Tool or browser you don't have fails as that build would here.

**On Gradle** *([#1052](https://github.com/parttio/unified-testing-tool/issues/1052))*, the line is the plugin's task, and it needs the plugin in `build.gradle` first, as [The Review Server](reports-and-failures.md#the-review-server) shows: Gradle has no form with the full coordinates. The run's `summary.md` says so under the line, with the version:

```
./gradlew unifiedReview -Dunified.from=https://github.com/acme/app/actions/runs/42
```

It works as on Maven, except that the evidence goes into `build/unified-review/`. The task runs in the Gradle daemon, which has no terminal to ask on: name the artifact with `-Dunified.artifact` when the run has several.

Downloaded the artifact's zip yourself? `-Dunified.from` takes it too, or the directory you unzipped it into. An artifact holding several modules' runs is unzipped, then reviewed one module's directory at a time.

## Other CI servers

The reports are written the same way on any CI server: only the GitHub job summary needs GitHub. Two things to set up yourself:

- **The base for Changed in this PR.** Pass the base branch as `-Dvaadin.testing.user-steps.changed-since=origin/<branch>`, and make sure the checkout has the history and that branch. Any git ref works; outside a merge request, leave it unset.
- **The base branch's User Steps.** Keep the evidence directory of the base branch's builds, and pass a copy of the last one as `-Dvaadin.testing.user-steps.baseline-dir=<directory>` to show how each changed scenario's User Steps differ.
- **Publishing.** Keep `target/*-reports/unified-evidence/` (Surefire's, and Failsafe's when the build has it) as a build artifact, also when the build passes, so `summary.md` and every test's User Steps can be read after the build.

Settings are read from JUnit configuration parameters, which fall back to system properties, so `-D` on the Maven command line reaches the tests.

### GitLab CI

A sketch (not run in this project's CI): in a merge request pipeline GitLab sets `CI_MERGE_REQUEST_TARGET_BRANCH_NAME`, and `GIT_DEPTH: "0"` asks for the whole history.

```yaml
ui-tests:
  image: maven:3-eclipse-temurin-21
  variables:
    GIT_DEPTH: "0"
  script:
    - |
      if [ -n "$CI_MERGE_REQUEST_TARGET_BRANCH_NAME" ]; then
        git fetch --no-tags origin "+refs/heads/$CI_MERGE_REQUEST_TARGET_BRANCH_NAME:refs/remotes/origin/$CI_MERGE_REQUEST_TARGET_BRANCH_NAME"
        CHANGED_SINCE="-Dvaadin.testing.user-steps.changed-since=origin/$CI_MERGE_REQUEST_TARGET_BRANCH_NAME"
      fi
      mvn -B verify $CHANGED_SINCE
  artifacts:
    when: always
    paths:
      - target/*-reports/unified-evidence/
```

### Jenkins

In a multibranch pipeline building a pull request, Jenkins sets `CHANGE_TARGET` to the base branch: pass `-Dvaadin.testing.user-steps.changed-since=origin/$CHANGE_TARGET` when it is set, and archive the evidence directory with `archiveArtifacts artifacts: '**/target/*-reports/unified-evidence/**', allowEmptyArchive: true` in a `post { always { … } }` block.

## Settings

| Setting | Default |
|---|---|
| `vaadin.testing.tool` | `browserless`; `playwright` or `selenium` for a browser |
| `vaadin.testing.user-steps.log` | `failed`: the User Steps of failed tests in the CI log; `all` or `none` |
| `vaadin.testing.user-steps.github-summary` | `true`: append `summary.md` to the GitHub job summary when `GITHUB_STEP_SUMMARY` is set |
| `vaadin.testing.user-steps.changed-since` | in a GitHub pull request, `origin/$GITHUB_BASE_REF`; otherwise unset |
| `vaadin.testing.user-steps.snapshots` | `false`; `true`: a snapshot of the page after every User Step |
| `vaadin.testing.playwright.trace` | `off`; `on-failure` keeps the trace of failed tests as `trace.zip` |
| `vaadin.testing.evidence-dir` | `target/surefire-reports/unified-evidence` |

All settings: [Configuration](configuration.md), [Reading reports and failures](reports-and-failures.md#settings) and [2. Test setup](../spec/02-test-setup.md).
