---
section: Changed behaviour
---
- **A Replay's report and a recheck's report are pages of their To-do, in the report's shell**
  ([#1085](https://github.com/parttio/unified-testing-tool/issues/1085)): the run's top bar and menu, a breadcrumb
  `To do › 1. Fix a failing test › Replay before step 3, 14:20` with *← Back to the to-do*, and a verdict first: where
  the Replay held and how it ended, with *Replay again*, then its steps (ran, held, not run), *What you tried on the
  page* with each answer, the page when it ended and its video; or *✓ Passes. To-do 1 is done.* with *Next to-do*, the
  code it ran on, *Tried on this to-do* (every Replay and recheck of the To-do, in order), and what changed since the
  run. The Failed, Needs a look and Passed lists are gone; a report written before To-dos opens on All tests
  ([guide](../guide/reports-and-failures.md#a-replays-report)).
