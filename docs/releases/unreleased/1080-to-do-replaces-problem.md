---
section: Changed behaviour
---
- **To-do replaces problem, and test replaces scenario, in the guided Unified Report**
  ([#1080](https://github.com/parttio/unified-testing-tool/issues/1080)): `summary.json` lists the run's To-dos under
  `todos`, and so do `session.json` and the Review Server's `/api/review`; `problems`, never released, is gone. A
  To-do's page is `report.html#todo=2&stage=1`, and an old `#problem=2` link still opens it. The report names each
  To-do's kind in words (*Failing test*, *Proves nothing*, *Unnamed controls*, *Differs on another Testing Tool*,
  *Lost at a Viewport*), and says *To-do* and *test* where it said *problem*, *To fix* and *scenario*
  ([reports and failures](../guide/reports-and-failures.md#the-html-report)).
