---
section: Changed behaviour
---
- **Runs compared have one Compare page: a table of tests × runs**
  ([#1094](https://github.com/parttio/unified-testing-tool/issues/1094)): two Testing Tools, a Parity Check and the
  Viewports of one Testing Tool share it, under **Compare** in the main menu with its count in words (`1 difference`).
  One row per test, one column per run with the reference first; each cell says how the test ended there
  (`✓ passed`, `✘ failed at step 3`, `⚠ passed but lost a component`, `not run`), with its Layout Findings, and opens
  that test on that run. **Only differences** is on by default, **All** shows every test, and a row that differs has
  *See both →* to its To-do. Above it go what was found, the Parity Check's verdict and *Not the same code*. A
  difference's *Both runs* shows each run as a panel of the shared steps list, the step where they part marked in
  both. The separate Viewports table and its cell detail are gone; an old `#view=viewports-…` link opens Compare
  ([guide](../guide/reports-and-failures.md#the-compare-page)).
