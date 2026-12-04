---
section: New
---
- **The Parity Check in the reports** ([#951](https://github.com/parttio/unified-testing-tool/issues/951)): when a
  `vaadin8` run is among the runs compared, with `vaadin.testing.user-steps.compare-dir` or `CompareRuns`, it is the
  reference, ahead of Browserless, and the section is `Parity Check: <Testing Tool> (migrated app) compared with
  Vaadin 8` in `summary.md`, `report.html` and the `CompareRuns` output. It counts only the tests marked
  `@ParityCheck`, which `user-steps.json` now records as `"parityCheck": true`, opens with a verdict line, lists the
  failures on the migrated app only, then on both, then on Vaadin 8 only (a "not supported on Vaadin 8" failure
  labelled as such), then the scenarios that take different User Steps, and gives a failure on the migrated app
  only a Migration Constraint hint from how it failed
  ([ADR 0035](../adr/0035-a-parity-check-is-reported-against-the-vaadin-8-run.md)). Without a Vaadin 8 run the
  reports are unchanged.
