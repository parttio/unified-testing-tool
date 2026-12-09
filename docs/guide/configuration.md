# Configuration

Set these as JUnit configuration parameters, in `src/test/resources/junit-platform.properties`, or as system properties with `-D` from Maven, Gradle or the IDE. What the three Testing Tools share is decided in [2. Test setup](../spec/02-test-setup.md#choosing-the-testing-tool); the rest belong to one Testing Tool or to the reports.

> With TestBench on the test classpath, your own `junit-platform.properties` replaces TestBench's (JUnit reads only one and warns about the other), which turns off TestBench's parallel execution. To keep TestBench's file, pass the settings as Surefire `configurationParameters` instead, as [`unified-test-demo/pom.xml`](../../unified-test-demo/pom.xml) does.

| Setting | Default |
|---|---|
| `vaadin.testing.tool` | `browserless` (or `playwright`, `selenium`); `vaadin8` *(unreleased)*: the Vaadin 8 Testing Tool, which runs only the tests marked `@ParityCheck` on a Vaadin 8 application, from the `parity-vaadin8` profile ([The Parity Check](parity-check.md)) |
| `vaadin.testing.base-url` | the URL of the application in a browser, when the test class has no `@BaseUrl` and no Spring port; `http://localhost:8080` ([Base URL](#base-url)) |
| `vaadin.testing.timeout` | `10s` |
| `vaadin.testing.viewport` | `1280x720`; `[name:]WIDTHxHEIGHT` such as `phone:375x667`: the exact Viewport of every test without `@Viewport`, in a browser ([Viewports](#viewports)) |
| `vaadin.testing.layout-checks` | `off`; `on` measures the layout after every navigation, reload and `setViewport`, in a browser, and shows its Layout Findings on that User Step ([Layout](assertions-and-waiting.md#layout)) |
| `vaadin.testing.findings.layout` | `report`; `fail` fails the User Step that measured a Layout Finding. *(unreleased)* New name of `vaadin.testing.layout-findings` |
| `vaadin.testing.layout-findings` | the old name of `vaadin.testing.findings.layout`, still read; setting both to different values fails every test |
| `vaadin.testing.findings.no-check` | *(unreleased)* `report`; `fail` fails a passing test that ends without a check, when it closes, unless it used the Escape Hatch ([Failing on a Finding](reports-and-failures.md#failing-on-a-finding)) |
| `vaadin.testing.findings.errors` | *(unreleased)* `report`; `fail` fails a passing test that logged an error `hasNoErrors()` counts, when it closes ([Failing on a Finding](reports-and-failures.md#failing-on-a-finding)) |
| `vaadin.testing.findings.unnamed` | *(unreleased)* `report`; `fail` fails a passing test that showed an Unnamed Control, a field, button or dialog with no name, when it closes ([Unnamed controls](reports-and-failures.md#unnamed-controls)) |
| `vaadin.testing.layout-checks.screenshots` | `off`; `on` keeps a screenshot of the Viewport per measurement, with each finding's box |
| `vaadin.testing.view-diffs.templates` | `acted-in` (the default): View Diffs read inside the [Templates](../spec/04-locating.md#templates) a User Step acted in. `all` also reads inside every other Template on the page, the first 10, so a change only inside one, such as a status panel a click elsewhere updates, is seen. Each costs a few round trips per action in a browser, so turn it on for a test you look into rather than for every run *(unreleased)* ([#1000](https://github.com/parttio/unified-testing-tool/issues/1000)) |
| `vaadin.testing.view-diffs` | `on`, on every Testing Tool: one cheap view of the page just before every action User Step and one when the test method returns, so that each action records its View Diff, what it changed; `off` takes no view at all. A Replay turns it on for its scenario ([What each action changed](reports-and-failures.md#what-each-action-changed), [View Diffs](../spec/12-readable-tests.md#view-diffs), [ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md)) |
| `vaadin.testing.evidence-dir` | `target/surefire-reports/unified-evidence` |
| `vaadin.testing.user-steps.log` | `failed` (or `all`, `none`): whose User Steps go to the CI log |
| `vaadin.testing.user-steps.github-summary` | `true`: append `summary.md` to the GitHub job summary |
| `vaadin.testing.user-steps.changed-since` | in a pull request, `origin/$GITHUB_BASE_REF`; the base for "Changed in this PR" ([Reading reports and failures](reports-and-failures.md)) |
| `vaadin.testing.user-steps.baseline-dir` | unset; the base branch's evidence directory, such as its downloaded CI artifact: **Changed in this PR** shows how each changed scenario's User Steps differ from it ([Reading reports and failures](reports-and-failures.md)) |
| `vaadin.testing.user-steps.compare-dir` | unset; the evidence directory of a run of the same tests on another Testing Tool: the run summary says which scenarios differ ([Reading reports and failures](reports-and-failures.md#compared-with-another-testing-tool)) |
| `vaadin.testing.user-steps.server-log` | `warn`: the application's warnings and errors under the User Step during which they were logged; `error`, or `off` |
| `vaadin.testing.user-steps.ignored-errors` | unset; one Java regex: `hasNoErrors()` doesn't count an error line it finds, such as `net::ERR_NETWORK_CHANGED`; the line still shows under its User Step ([What the application logged](reports-and-failures.md#what-the-application-logged)) |
| `vaadin.testing.user-steps.snapshots` | `false`; `true`: a snapshot of the page after every User Step |
| `vaadin.testing.replay.step` | unset; the index of a User Step or Backend Step (`3`, `2.1`): the run is a [**Replay**](replay.md) that holds each test before that step and waits for the Unified Console's commands (`step`, `finish`, `describe`, `find '<lookup>'` with a lookup as the Findable View prints it, `resume`, `end`), with its evidence in `<evidence-dir>/replay/<Class>.<method>[n]/`: every kind of evidence of the replayed scenario, whatever the settings below say ([What a Replay keeps](../spec/12-readable-tests.md#what-a-replay-keeps)) ([ADR 0026](../adr/0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md)) |
| `vaadin.testing.replay.invocation` | unset; with `replay.step`, hold only in this run (`[n]`) of a parameterized or repeated test |
| `vaadin.testing.replay.commit` | unset; the commit CI ran, which only a Replay line from CI carries: a Replay on another commit, or with uncommitted changes, warns and carries on ([Replaying a CI failure](ci-setup.md#replaying-a-ci-failure)) |
| `vaadin.testing.replay.origin` | unset; in a Replay line from CI only: CI's Testing Tool, browser and how it ended (`selenium/chrome,failed:3`), which the Replay's verdict compares with ([A Replay's report](reports-and-failures.md#a-replays-report)) |
| `vaadin.testing.replay.headless` | `false`: a Replay for a person, in a visible window of the Testing Tool and browser that failed (its own `headless` setting is turned off), with the console page opened as a second window, or its URL printed on Browserless; a Browserless failure moves to a visible Playwright browser when `unified-test-playwright` is on the test classpath. `true` for an AI Agent: no window, no console page, commands through `UnifiedConsole.java` only |
| `vaadin.testing.replay.driver` | *(unreleased)* `person`: in a person's Replay, the person drives first; `agent` hands the drive to an AI Agent from the start ([Pairing with an AI Agent](replay.md#pairing-with-an-ai-agent)). A headless Replay is the AI Agent's |
| `vaadin.testing.replay.idle-timeout` | `15m`: a held Replay with no command for this long ends as `end` does |
| `vaadin.testing.replay.failed` | `false`; `true` replays the last run's failed scenarios one after another, read from the `summary.json` in the evidence directory: each is a Replay held before the step its Replay line names (`replay.step` overrides it), and every other Unified UI Test is skipped. `end` or `resume` goes on to the next one; `end all` ends this one and skips the rest, as the idle timeout does. Give it the same settings as the run it replays: `mvn verify -Dvaadin.testing.replay.failed=true` ([The last run's failed scenarios](replay.md#the-last-runs-failed-scenarios)) |
| `vaadin.testing.video` | *(unreleased)* `off`; `on` records a [Video Walkthrough](video-walkthrough.md) of every test the run runs, on Playwright only, to watch in the run's report once the run ends; on Browserless and Selenium the report says why there is none |
| `vaadin.testing.playwright.trace` | `off`; `on` or `on-failure`: keep Playwright's trace, grouped by User Step |
| `vaadin.testing.browserless.view-packages` | in a Spring test, the `@SpringBootApplication`'s packages and the test's package; otherwise the test's package |
| `vaadin.testing.browserless.route-errors-to-session` | `false`; `true` sends an exception thrown by a listener to the session's `ErrorHandler`, as in a browser |
| `vaadin.testing.playwright.browser` | `chromium` (or `firefox`, `webkit`); the run downloads this browser only, when it isn't installed |
| `vaadin.testing.playwright.headless` | `true` |
| `vaadin.testing.playwright.executable` | Playwright's own browser; a path to a browser skips the download of Playwright's browsers |
| `vaadin.testing.selenium.browser` | `chrome` (or `firefox`) |
| `vaadin.testing.selenium.headless` | `true` |
| `vaadin.testing.selenium.executable` | the installed browser |
| `vaadin.testing.selenium.reuse-browser` | `true`: one browser per run, a fresh tab without cookies or storage per test |
| `vaadin.testing.vaadin8.fragment-navigation` | *(unreleased)* `false`: the Vaadin 8 application navigates with `@PushStateNavigation`, and a path opens as it is; `true`: with `#!` fragments, `navigate("profile")` opens `#!profile` and `hasPath` reads the view name after `#!` ([Paths and fragment navigation](parity-check.md#paths-and-fragment-navigation)) |
| `vaadin.testing.vaadin8.name-map` | *(unreleased)* `vaadin8-name-map.txt` on the test classpath, when there is one; a resource on the test classpath or a file: the [Name Map](parity-check.md#the-name-map), names for the Vaadin 8 controls that render none |
| `vaadin.testing.vaadin8.headless` | *(unreleased)* `true` |
| `vaadin.testing.vaadin8.executable` | *(unreleased)* the installed Chrome; a path to a Chrome binary. The Vaadin 8 Testing Tool runs Chrome only |

Tests can run in parallel in one JVM with JUnit's parallel execution: on Playwright each test running at the same time gets a browser of its own ([Parallel tests in one JVM](ci-setup.md#parallel-tests-in-one-jvm)).

The Selenium adapter always runs its browser locally: it has no remote Selenium grid setting, and it reads none of TestBench's grid parameters (`com.vaadin.testbench.Parameters.gridBrowsers`, `hubHostname`) or Sauce Labs options. A remote grid is on the roadmap ([#645](https://github.com/parttio/unified-testing-tool/issues/645)). Until then, run browser tests where the browser is installed, or on Playwright.

## Base URL

In a browser, a test opens the application at its Base URL: relative `navigate(..)`, `hasPath(..)`, `hasPathMatching(..)` and `isAt(..)` resolve against it. Browserless has no URL and ignores it. The first of these that is set wins ([ADR 0021](../adr/0021-the-base-url-is-chosen-per-test-class-by-base-url.md)):

1. `@BaseUrl` on the test class, on a class it extends, or, for a `@Nested` test, on an enclosing class.
2. The port of the test's Spring web server: `@UnifiedSpringBootTest`'s random port.
3. `vaadin.testing.base-url`, for the whole run.
4. `http://localhost:8080`.

`@BaseUrl("http://localhost:18721/app")` gives the class a fixed URL. When the URL is only known at run time, such as a free copy of the application from a pool, name a `BaseUrlProvider` instead. It needs a no-argument constructor, and it is called with the test class each time a test opens its page:

```java
--8<-- "unified-test-demo/src/test/java/demo/BaseUrlTest.java:provider"
```

## Viewports

In a browser, every test runs at an **exact** Viewport: 1280 × 720 unless the run's `vaadin.testing.viewport` or the test's `@Viewport` says otherwise. A method's `@Viewport` wins over its class's, and it is inherited from base classes. `@Viewport` implies `@RequiresBrowser`.

```java
@Test
@Viewport(width = 375, height = 667, name = "phone")
@DisplayName("On a phone, the menu is behind the drawer toggle")
void onAPhone(UnifiedPage page) {
    page.navigate(MainView.class);
    ...
}
```

`page.setViewport(768, 1024)` changes this window's Viewport mid-test. It is a User Step, and it waits until the application has heard of the new size: Vaadin sends a window resize 300 ms after the browser's last one, so prefer `@Viewport` for the size a test starts at. With `@UnifiedSpringBootTest` it asks the application which size it has heard, so a slow page doesn't fool it; without, it waits those 300 ms. `page.viewport()` gives the current one. Windows from `openWindow()`, `openAsUser()` and `openNewSession()` start at the test's Viewport.

Only the Viewport is set, not the screen: `screen.width` and `getScreenWidth()` are whatever the browser says. Don't size the browser window through the Escape Hatch; use `setViewport`.

When the Testing Tool can't set an exact Viewport, a test with `@Viewport`, or any test of a run with `vaadin.testing.viewport`, is skipped with the reason. A test on the default 1280 × 720 runs with a warning in its report, and a mid-test `setViewport` fails its User Step. Playwright, and Selenium on Chrome and on Firefox 132 or later, set exact Viewports. Selenium sets them through WebDriver BiDi, which it turns on in every browser it starts: an older Firefox, or a browser without BiDi, can't, and says why.
