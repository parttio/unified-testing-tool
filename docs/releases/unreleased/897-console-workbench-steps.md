---
section: New
---
- **Unified Console: Workbench layout and the scenario's steps** ([#897](https://github.com/parttio/unified-testing-tool/issues/897)):
  the console page is rebuilt from the bundled Vaadin components: a top bar with the scenario, `Held before step 6 of
  9 · Playwright · chromium`, `finish`, `resume` and `end`; a **Scenario** sidebar with one row per User Step and
  Backend Step under its User Task, ✓ ran, ▶ held, greyed to come, and the original run's failure on the step it
  failed at; the held step's card; and the tabs **Page now** (the Findable View, refreshed after every step) and
  **History**. It stacks below 830 px, beside the browser. The new `steps` command gives an AI Agent the same list
  as JSON (`java UnifiedConsole.java steps`). The steps to come are the original run's, from its `user-steps.json`;
  after the step a failed run stopped at, and without an earlier run, the list says that the later steps are
  unknown until the Replay reaches them ([Replay](../guide/replay.md#what-a-person-sees)).
