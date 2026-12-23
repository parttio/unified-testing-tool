# Making tests faster

What makes Unified UI Tests slow, and what makes them faster, in order of what it saves. Most of it is about browser runs: Browserless tests take milliseconds, a browser test about a second. The measurements are of this repository's demo, 541 tests on Playwright, on 4 cores. For the cost of the Unified layer itself, compared with tests written for the Testing Tool directly, see [Benchmarking the Unified layer](performance-benchmark.md): it is within 10 % of them.

## Where the time goes

A profile of six of the demo's test classes on Playwright (Navigation, SideNav, GridInteraction, Expense, Template and Login, 99 tests), the test thread's time:

| Share | What |
|---|---|
| 50 % | page loads: `page.navigate(..)` and waiting until Vaadin is ready |
| 16 % | the [View Diffs](../spec/12-readable-tests.md#view-diffs)' view of the page before each action. *(unreleased)* It reads Templates and side navs with fewer calls: on these tests 11.4 s instead of 23.3 s |
| 6 % | a new browser context and page for each test |
| 4 % | starting the Spring application |
| the rest | the actions, lookups and assertions themselves |

- **Each test loads the application's frontend again.** A test starts in a new browser context, with nothing cached, so the browser loads, parses and starts the whole frontend. In development mode that is Vaadin's development bundle, about 11 MB of JavaScript with the development tools: about 840 ms per page load.
- **A browser run is bound by the CPU, not by waiting.** The browser, the application and the test share the cores, so a run on more cores at once goes faster.

## The recommendations

| | Saves | Cost |
|---|---|---|
| [Run the browser tests on a production frontend bundle](#a-production-frontend-bundle) | about 45 % of each page load; the demo: 813 s → 615 s | a Maven profile |
| [Run the test classes in several JVMs](#forks) | the demo with 3 forks: 813 s → 467 s | memory: an application and a browser per fork |
| Both | the demo: 813 s → 362 s, **2.2 × faster** | |
| [Split the run across CI jobs](#shards) | the jobs run side by side | a job per shard |
| [Keep the defaults that cost nothing](#keep-the-cheap-defaults) | | |
| [Write tests that load fewer pages](#fewer-page-loads) | about a page load per navigation saved | |

| Run of the demo (541 tests, 4 cores) | Time | Faster |
|---|---|---|
| development mode, one JVM | 813 s | |
| a production frontend bundle | 615 s | 1.3 × |
| 3 forks | 467 s | 1.7 × |
| a production frontend bundle and 2 forks | 442 s | 1.8 × |
| a production frontend bundle and 3 forks | 362 s | 2.2 × |

### A production frontend bundle

Build the production bundle before the tests, and run the application in production mode. A page load of the demo's Profile view drops from about 840 ms to 450 ms, and the browser's main thread does half the work.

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

- **Vaadin's prebuilt bundle** is used when the application adds no frontend of its own: the build takes seconds and needs no npm install. Otherwise `build-frontend` runs Vite once per build.
- **`process-classes`**, after compile, so the bundle has the application's own components.
- **What production mode leaves out:** the development tools and the development-mode error page. A test that checks either one runs in development mode.
- **The application under test, started by the build** (Failsafe with `spring-boot:start`, `jetty:start`): build it as for production, as you deploy it.
- **Selenium** loads the same frontend, and gains the same per page load. **Browserless** gains nothing: it loads no frontend.

This repository's demo has the profile above, and its CI runs the demo's Playwright and Selenium tests with it: `mvn test -pl unified-test-demo -Dvaadin.testing.tool=playwright -Pproduction-frontend`.

### Forks

Surefire's and Failsafe's `forkCount` run test classes in several JVMs at once:

```
mvn verify -Dvaadin.testing.tool=playwright -DforkCount=3
```

- **How many:** start from one fewer than the cores, and measure. On 4 cores the demo ran in 442 s with 2 forks and 362 s with 3. GitHub's standard Linux runners have 4.
- **Each fork** starts the Spring context once and launches one browser.
- **Data:** each fork has an application of its own, so tests in different forks share no data held in memory. A database outside the JVM is still shared.
- **Reports:** `summary.md`, `report.html` and `summary.json` cover every fork: each fork rewrites them from all the forks' files when it ends.
- **Parallel tests in one JVM** (JUnit's parallel execution) work too, and share one application: give the tests data that doesn't collide ([Parallel tests in one JVM](ci-setup.md#parallel-tests-in-one-jvm)). Forks need no change to the tests.

### Shards

Split the test classes over several CI jobs, each with its own runner, application and browser. This repository's Tests workflow runs the demo on Playwright in 3 shards, each with 3 forks: [`scripts/demo-test-shard.sh`](https://github.com/parttio/unified-testing-tool/blob/main/scripts/demo-test-shard.sh) deals the test classes out in turn, and Surefire reads its shard with `-Dsurefire.includesFile`. A shard has its own evidence: upload each as its own artifact.

### Keep the cheap defaults

| Setting | Keep | Why |
|---|---|---|
| `vaadin.testing.playwright.trace` | `off` | `on-failure` records the trace of every test and keeps only the failed ones: about a fifth of the run. Re-run the failed tests with it instead, as the demo's workflow does. |
| `vaadin.testing.playwright.headless` | `true` | Headless Chromium runs Chromium's headless shell, lighter than the full browser. |
| `vaadin.testing.playwright.executable` | unset in CI | Playwright's own headless shell. An installed Chrome is the full browser. |
| `vaadin.testing.selenium.reuse-browser` | `true` | one browser per run, a fresh tab per test |
| `vaadin.testing.view-diffs` | `on` | Its view of the page before each action costs about 10 to 20 ms in a browser and gives every action the [View Diff](../spec/12-readable-tests.md#view-diffs) its report shows. `off` saves that time, and the reports lose what each action changed. |

- **Spring's context cache:** test classes with the same Spring configuration share one application. Each other combination of `@MockitoBean`, properties or profiles starts another, a few seconds each. Keep them few.
- **Browserless for most tests:** the same test runs on Browserless in milliseconds. Run every test there, and the browser run on what needs a browser, or less often: see [When a test needs one Testing Tool](tool-specific.md).

### Fewer page loads

Each `page.navigate(..)` loads the page again: about half a second, more in development mode.

- **Navigate once** per test, to the view the scenario starts on, then go on as the user does, by clicking.
- **Log in with `@WithMockUser`** instead of through the login view, unless the login is what the test checks: the browser logs in before the test through a test-only endpoint, one request instead of the login view's page load and its typing ([Running as a user](navigation-and-users.md#running-as-a-user)).
- **No waits of your own:** every action and assertion waits for the application already ([Assertions and waiting](assertions-and-waiting.md)). A `Thread.sleep` always costs its whole time ([Waiting with a sleep](common-mistakes.md#waiting-with-a-sleep)).
