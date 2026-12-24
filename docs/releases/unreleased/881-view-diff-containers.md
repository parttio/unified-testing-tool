---
section: Fixed
---
- **A View Diff keeps a component on its container's line in a browser**
  ([#881](https://github.com/parttio/unified-testing-tool/issues/881)): a component whose nearest ancestor with an id
  is Flow's root (`ROOT-2521314`) lost the containers around it, so when a tab sheet or a date-time picker appeared,
  its tabs or its date picker were listed on lines of their own. An adapter of your own gets
  `ElementFacts.withId(..)` and `withAncestorId(..)` ([View Diffs](../spec/12-readable-tests.md#view-diffs)).
