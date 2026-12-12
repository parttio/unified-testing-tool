---
section: New
---
- **Runs compared open on their To-dos** ([#1057](https://github.com/parttio/unified-testing-tool/issues/1057)):
  a scenario that differs on another Testing Tool or in a Parity Check (`Passes on Browserless, fails on Playwright at
  step 3`) and what a Viewport loses (`button “Pay” clipped by div.footer at phone 375 × 667`) are To-dos in
  `summary.json`, pinned on their view in the Unified Report, written by a run compared with another and by
  `CompareRuns`. Their coach shows both runs side by side, parting where they differ with the Parity Check's hint, or
  the widest's screenshot beside that size's, and gives the line that rechecks it on both. In a pull request, the
  To do list filters the To-dos in tests the PR changed
  ([guide](../guide/reports-and-failures.md#the-html-report)).
