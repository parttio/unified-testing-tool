# 10. Packaging

Decided in [#29](https://github.com/parttio/unified-testing-tool/issues/29). Inputs from [#10](https://github.com/parttio/unified-testing-tool/issues/10), [#16](https://github.com/parttio/unified-testing-tool/issues/16), [#24](https://github.com/parttio/unified-testing-tool/issues/24), [#25](https://github.com/parttio/unified-testing-tool/issues/25) and [ADR 0003](../adr/0003-wrappers-are-interfaces-shipped-in-the-addon-jar.md).

## Artifacts

```mermaid
flowchart TD
    BOM[unified-test-bom] -.-> API
    API["unified-test-api<br/>annotations, UnifiedPage, Wrappers, Core Set, assertions"]
    BL[unified-test-browserless] --> API
    PW[unified-test-playwright] --> API
    SE[unified-test-selenium] --> API
    SP["unified-test-spring<br/>@UnifiedSpringBootTest"] --> API
    BL --> BT[Browserless Test]
    PW --> DF[Dramafinder]
    PW --> VD[vaadin-dev]
    SE --> TB[TestBench]
    SE --> VD
```

| Artifact (`com.vaadin`) | Contains | Depends on | License |
|---|---|---|---|
| `unified-test-api` | annotations, `UnifiedPage`, Unified Element, Core Set wrapper interfaces, `UnifiedAssertions`, the JUnit 6 integration | `flow-server`; JUnit 6 API optional, only for the JUnit integration | Apache-2.0 |
| `unified-test-browserless` | Browserless adapter + its Core Set overrides | Browserless Test | Apache-2.0 |
| `unified-test-playwright` | Playwright adapter + its Core Set overrides | Dramafinder, `vaadin-dev` | Apache-2.0 |
| `unified-test-selenium` | Selenium adapter + its Core Set overrides | TestBench, `vaadin-dev` | Apache-2.0 code; TestBench core is **Vaadin Commercial** |
| `unified-test-vaadin8` | the Vaadin 8 Testing Tool, for a Parity Check ([ADR 0033](../adr/0033-the-vaadin-8-testing-tool-is-a-new-testing-tool-value-run-from-its-own-profile.md)) | TestBench 5.4 (Selenium 4.13) | Apache-2.0 code; TestBench is **Vaadin Commercial** |
| `unified-test-spring` | `@UnifiedSpringBootTest` | Spring Boot test, JUnit 6 API | Apache-2.0 |
| `unified-test-bom` | versions of all of the above and of Dramafinder | | Apache-2.0 |

Packages: `com.vaadin.testing.unified…`.

## Using it

Add the adapters a build uses as test dependencies. No Maven profiles: the run's `vaadin.testing.tool` picks one. The one exception is the Vaadin 8 Testing Tool, [below](#the-vaadin-8-testing-tool).

> **Pre-releases.** Until the Unified API ships with Vaadin, alphas are published to Maven Central as `org.vaadin.addons`, versioned `0.x` (first: `0.1.0-alpha1`), with the same artifact ids. The coordinates below are the target ones.

```xml
<dependencyManagement>
  <dependency>
    <groupId>com.vaadin</groupId><artifactId>unified-test-bom</artifactId>
    <version>${vaadin.version}</version><type>pom</type><scope>import</scope>
  </dependency>
</dependencyManagement>

<dependency><groupId>com.vaadin</groupId><artifactId>unified-test-spring</artifactId><scope>test</scope></dependency>
<dependency><groupId>com.vaadin</groupId><artifactId>unified-test-browserless</artifactId><scope>test</scope></dependency>
<dependency><groupId>com.vaadin</groupId><artifactId>unified-test-playwright</artifactId><scope>test</scope></dependency>
```

| Run | Needs |
|---|---|
| Browserless | `unified-test-browserless` |
| Playwright | `unified-test-playwright`, a Chromium/Firefox/WebKit install |
| Selenium | `unified-test-selenium`, a TestBench subscription key |
| Vaadin 8 (Parity Check) | `unified-test-vaadin8` in its own profile, a TestBench subscription key |

## Rules

| Rule | Detail |
|---|---|
| Adapter discovery | `ServiceLoader`, keyed by `vaadin.testing.tool`. A missing adapter fails with a message naming the artifact to add. |
| Unused adapters | Never loaded. A Browserless run with `unified-test-selenium` on the classpath does not touch TestBench. |
| Core Set overrides | Live inside each adapter, registered by the adapter. `unified-test-api` never depends on adapter classes. |
| Add-on overrides | `@ToolImplementation` in the add-on's own jar ([06-wrappers.md](06-wrappers.md)). |
| Versioning | Follows Vaadin: one release line per Vaadin minor (`25.3.x`). The BOM pins Dramafinder. Browserless Test and TestBench come at the versions of the project's Vaadin BOM, so the project has one source for them. Below the minimum Vaadin (25.3), a Unified UI Test fails at once, naming the version it found. |
| Baseline | Java 21, Vaadin 25, Spring Boot 4; JUnit 6 as the Test Runner integration shipped ([ADR 0008](../adr/0008-adapter-spi-is-test-runner-neutral.md)); Dramafinder 2.0+ for the Playwright adapter. |

## The Vaadin 8 Testing Tool

TestBench 5.4 can't share a classpath with TestBench 25, so `unified-test-vaadin8` and `unified-test-selenium` are never on one classpath. The parity suite lives in the migrated application's project, whose Vaadin 25 side runs without a profile; a `parity-vaadin8` profile adds `unified-test-vaadin8`, sets `vaadin.testing.tool=vaadin8` and points the Base URL at the old application:

```xml
<profile>
  <id>parity-vaadin8</id>
  <properties>
    <vaadin.testing.tool>vaadin8</vaadin.testing.tool>
    <vaadin.testing.base-url>http://localhost:8088</vaadin.testing.base-url>
  </properties>
  <dependencies>
    <dependency><groupId>org.vaadin.addons</groupId><artifactId>unified-test-vaadin8</artifactId><scope>test</scope></dependency>
  </dependencies>
</profile>
```

With `unified-test-selenium` on the classpath too, the Vaadin 8 Testing Tool fails at start, naming the clash. `unified-test-playwright` doesn't clash with it. Both applications run outside the test, started however each project starts them. This repository's CI checks it on two pairs: `unified-test-vaadin8-app` with the demo (`parity-vaadin8` job), and PetClinic's Vaadin 8 application with its migration (`parity-petclinic` job, [The Parity Check guide](../guide/parity-check.md#a-real-application-petclinic)).

## Community bundle

`unified-addons`, wrappers for popular add-ons whose authors ship none: a separate **community** repository (for example under the `parttio` organisation, next to Dramafinder), with its own release cycle.

## Requirements on Testing Tool adapters

- Register through `ServiceLoader` under their `TestingTool` value.
- Register their Core Set overrides themselves.
- Load nothing of their Testing Tool unless selected for the run.
- Depend on no Test Runner: everything about the running test comes from `AdapterContext` ([ADR 0008](../adr/0008-adapter-spi-is-test-runner-neutral.md)).
