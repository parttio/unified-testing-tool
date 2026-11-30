# Unified API for Vaadin UI tests: specification

**Status:** draft, built from the decisions on the map [Unified testing API for Vaadin](https://github.com/parttio/unified-testing-tool/issues/2). Not yet handed off (hand-off is tag `spec-v1`).

**Implementation:** a first version is in this repository (see the [repository README](../../README.md)): API, adapters for all three Testing Tools (Browserless, Playwright on Dramafinder 2.0, Selenium on TestBench), `@UnifiedSpringBootTest`, and Wrappers for the Core Set and more (see the [API reference](../../unified-test-api/src/main/resources/META-INF/unified/api-reference.md)). The demo tests pass unchanged on all three Testing Tools.

**Audience:** this specification says what the Unified API guarantees and why, for those who implement or review it. To write tests, read the [Developer guide](../guide/index.md).

## Summary

Write a Vaadin Flow UI test **once**, run it on **any** of three Testing Tools, chosen per run:

| Testing Tool | Runs | Speed | License |
|---|---|---|---|
| Browserless Test | in the test JVM, no browser | fastest | Apache-2.0 |
| Dramafinder (Playwright) | real browser | slower | Apache-2.0 |
| TestBench (Selenium) | real browser | slower | Vaadin Commercial |

```java
@UnifiedSpringBootTest
class ProfileViewTest {
    @Test
    @DisplayName("The user changes their name and saves")
    void savesName(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alice");
    }
}
```

```
mvn test                                   # Browserless (default)
mvn test -Dvaadin.testing.tool=playwright
```

The Unified API is a **facade with Escape Hatches**: one API for what the three tools share, and a typed way out to each tool for the rest.

```mermaid
flowchart TD
    T[Unified UI Test] --> A[Unified API<br/>UnifiedPage, Wrappers, assertions]
    A --> B[Browserless adapter]
    A --> P[Playwright adapter]
    A --> S[Selenium adapter]
    B --> BT[Browserless Test]
    P --> D[Dramafinder / Playwright]
    S --> TB[TestBench / Selenium]
    T -. Escape Hatch .-> BT
    T -. Escape Hatch .-> D
    T -. Escape Hatch .-> TB
```

## Goals

- One test, three Testing Tools, no change to the test.
- Tests read like what the user sees: labels, text, accessible names.
- No waits in test code: actions and assertions wait by themselves.
- Add-on components testable with little or no extra code.

## Non-goals

See the map's "Out of scope": Hilla/TypeScript tests, JUnit 4 and TestNG, changing the three Testing Tools as part of this effort (gaps get their own tickets, see [appendix-gaps.md](appendix-gaps.md)), building the library.

## Audience

The Vaadin TestBench team (to build it) and Vaadin Flow developers (to judge the API).

## Baseline

Java 21, JUnit 6 (Jupiter) as the Test Runner integration shipped, Vaadin 25, Spring Boot 4 for the Spring integration, Dramafinder 2.0+ for Playwright.

## Reading order

| # | File | Topic |
|---|---|---|
| 1 | [01-concepts.md](01-concepts.md) | Terms and the big picture |
| 2 | [02-test-setup.md](02-test-setup.md) | `@UnifiedUITest`, choosing the Testing Tool, reaching the app |
| 3 | [03-navigation.md](03-navigation.md) | Opening views, location assertions |
| 4 | [04-locating.md](04-locating.md) | Finding components |
| 5 | [05-waiting.md](05-waiting.md) | Auto-Wait, retrying assertions, timeouts |
| 6 | [06-wrappers.md](06-wrappers.md) | Core Set, wrapper shape, Unified Element, add-ons |
| 7 | [07-grid.md](07-grid.md) | Grid: rows, columns, cells, selection, sorting, details |
| 8 | [08-escape-hatch.md](08-escape-hatch.md) | Leaving the Unified API |
| 9 | [09-capabilities.md](09-capabilities.md) | Capabilities and limitations per Testing Tool |
| 10 | [10-packaging.md](10-packaging.md) | Modules, artifacts, versioning, licenses |
| 11 | [11-users.md](11-users.md) | Running as a user, several windows and users |
| 12 | [12-readable-tests.md](12-readable-tests.md) | Readable tests: lookups without a terminal, User Tasks, User Step reports, failures, style rules, the agent skill |
| 13 | [13-performance.md](13-performance.md) | Performance: Performance Pairs, round trips and time, the budget, where the checks run |
| 14 | [14-replay.md](14-replay.md) | Replay: starting, holding before a step, the Unified Console and its commands, ending |
| A | [appendix-mapping.md](appendix-mapping.md) | Unified API call → each Testing Tool |
| B | [appendix-gaps.md](appendix-gaps.md) | Gaps to close in the Testing Tools |
| C | [open-questions.md](open-questions.md) | What is not decided yet |

## Conventions

- This spec says **what**. The **why** is in the linked decision tickets and in [the ADRs](../adr).
- Vocabulary: [GLOSSARY.md](../../GLOSSARY.md).
- API signatures come from [`spec/api-sketch`](../../spec/api-sketch), type stubs that compile with JDK 21. The reference test is [`ProfileViewTest`](../../spec/api-sketch/src/test/java/example/ProfileViewTest.java).
- Each area ends with **Requirements on Testing Tool adapters**: what every adapter must guarantee.
