---
section: Changed behaviour
---
- **A run's Unified Report has one way to what needs fixing: its To-dos**
  ([#1056](https://github.com/parttio/unified-testing-tool/issues/1056)): the Failed, Needs a look, Passed and Without a
  check lists, and the Compare and Parity Check lists of runs compared, are gone from a report with To-dos. Its side
  panel keeps To do, Changed in this PR, Video Walkthroughs, All tests and the Viewports tables; *Browse all tests*
  names each test's To-do by its number, a test's page links its To-dos' coach, and a comparison's counts or Parity
  Check verdict is a line under the headline. A Replay's report, which has no To-dos, keeps its lists
  ([guide](../guide/reports-and-failures.md#the-html-report)).
