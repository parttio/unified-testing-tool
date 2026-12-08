---
section: Changed behaviour
---
- **`report.html` is the Unified Report** ([#1033](https://github.com/parttio/unified-testing-tool/issues/1033)): one
  page of Vaadin components that still opens from the evidence directory with nothing from the network. It lists the
  run's scenarios in views (Failed, Changed in this PR, Needs a look, Without a check, each comparison, Passed, All)
  with a search over names and steps, and opens a scenario on its own: why it failed, its User Steps (↑ ↓ to move,
  Esc to go back), and for the chosen step its evidence as sections that open and close together: the page with the
  Step Target outlined or the component tree with it marked, what it changed with the suggested assertions, Findings,
  the Findable View, logs, the run compared with, the network and the video. It reads the run's own `summary.json`
  and `user-steps.json` files, copied into `data.js`, and its files are in `report/` next to it
  ([ADR 0039](../adr/0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md)).
  No `<name>.tree.html` page is written beside a component tree any more: the report shows the tree.
