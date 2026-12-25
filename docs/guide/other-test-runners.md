# Running from Cucumber or another Test Runner

On JUnit, `@UnifiedUITest` opens a page for each test and closes it. Another Test Runner, such as Cucumber, never runs that extension, so you open and close the test yourself with `UnifiedTest`, in two hooks. The steps then use the same page, Wrappers and assertions, on every Testing Tool.

JUnit stays the recommended way to write Unified UI Tests. This is for scenarios you already have in another Test Runner.

```mermaid
flowchart TD
    A["@Before: UnifiedTest.open(..)"] --> B["steps: test.page()"]
    B --> C["@After: test.close(..)"]
    C --> D[User Steps, evidence, report]
```

## Cucumber with Spring Boot

Beside the Unified API's own dependencies, you need `cucumber-java`, `cucumber-spring` and `cucumber-junit-platform-engine`. The hooks, once per project:

```java
--8<-- "unified-test-demo/src/test/java/demo/cucumber/UnifiedHooks.java:hooks"
```

`cucumber-spring` gives every step class of a scenario the same hooks object:

```java
--8<-- "unified-test-demo/src/test/java/demo/cucumber/ProfileSteps.java:steps"
```

An application without Spring opens with `UnifiedTest.open(feature, scenario)`. On Browserless, set `vaadin.testing.browserless.view-packages` to the packages of its views; in a browser, set `vaadin.testing.base-url`.

## Opening and closing

| Call | What it does |
|---|---|
| `open(spring, group, name)` | opens a fresh page on the run's Testing Tool; the reports show the test as `group › name` |
| `page()` | the test's `UnifiedPage` |
| `close(boolean failed)` | for a Test Runner that only tells whether the test failed, as Cucumber's hooks do |
| `close(Throwable failure)` | for one that passes on what the test threw; `null` when it passed |

Close every test you open, also one that failed: `close` writes its reports. The examples of a scenario outline share a name, so from the second on their directories are numbered: `An-email-is-required[2]`. A name with anything but words and single spaces gets a hash in its directory, so that `Price < 100` and `Price > 100` stay two tests: `Price-100-<hash>`. The reports show the name as you wrote it.

## What differs from JUnit

- **Settings** come from system properties only (`-Dvaadin.testing.tool=playwright`), not from `junit-platform.properties`.
- **The failure:** with `close(true)`, the reports show the failure of the last User Step. When something else failed, they say so without the exception, which is in your Test Runner's report.
- **Annotations** such as `@RequiresBrowser`, `@Viewport` and `@BaseUrl` have no test class to be on, so they don't apply. Select scenarios with your Test Runner's tags instead.
- **No Replay line:** a [Replay](replay.md) runs a JUnit test method again, which a scenario doesn't have.
- **`report.html` and `summary.json`** are written when the Test Runner runs on the JUnit Platform, as `cucumber-junit-platform-engine` does. Each test's own `user-steps.txt`, `user-steps.json` and failure evidence are always written.
