---
section: New
---
- **Unified UI steps from Cucumber, or another Test Runner** ([#1206](https://github.com/parttio/unified-testing-tool/issues/1206)):
  `UnifiedTest.open(spring, feature, scenario)` in a `@Before` hook gives the scenario its `UnifiedPage`, and
  `close(scenario.isFailed())` in an `@After` hook writes its User Steps and failure evidence, on every Testing Tool,
  without the `internal` classes. Browserless no longer needs a test class to find the views
  ([running from another Test Runner](../guide/other-test-runners.md)).
