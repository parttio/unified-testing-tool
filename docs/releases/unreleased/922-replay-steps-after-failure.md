---
section: Added
---
- **A Replay of a failed run lists the steps after its failure** ([#922](https://github.com/parttio/unified-testing-tool/issues/922)):
  when `vaadin.testing.user-steps.compare-dir` or `vaadin.testing.user-steps.baseline-dir` holds a run of the same
  scenario that passed, on another Testing Tool or the Base Run, the Unified Console lists its steps after the
  failure, in italics with a `Browserless run` or `Base Run` badge, and Run to here reaches them. They may not be the
  steps the Replay runs: its own words replace each as it reaches it. `status` gives each one's `from`
  ([Replay](../guide/replay.md)).
