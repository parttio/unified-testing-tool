---
section: New
---
- **The run's To-dos in `summary.json`** ([#1049](https://github.com/parttio/unified-testing-tool/issues/1049)):
  a `headline` (`1 test fails and 2 tests may not check what they should. 3 things to do, in this order.`) and `todos`, the run's scenarios grouped
  by cause for the guided report. Lookups that fail with the same Did you mean are one To-do, with the decision the
  run can offer (change the tests, or change the application back); tests that may prove nothing, Unnamed Controls by
  view (or in every view), and the tests that end without a check follow. Each names the views it happens in, by the
  view class a test opened or the path it reached. All from the run's own data, with no AI Agent
  ([spec](../spec/12-readable-tests.md#summaryjson-schema-version-1)).
