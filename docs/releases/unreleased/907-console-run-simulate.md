---
section: New
---
- **Run and simulate the held step in a Replay** ([#907](https://github.com/parttio/unified-testing-tool/issues/907)):
  the Unified Console shows the held step's own code (`status`, and the build's output), and takes it, or an edit
  of it, in two new commands. `simulate ['<code>']` runs it so that the page sees nothing: an action's target is
  checked (found and unique, visible, enabled, not covered) and spotlighted, an assertion answers `expected` and
  `actual`, and the Replay stays held. `run ['<code>']` runs it in the step's place, as `step` would; code that
  differs from the test's is recorded `edited` in the Replay's `user-steps.json`, and the answer carries the line to
  copy. A lookup that finds no match or several answers `didYouMean`; code the console can't read is answered
  `can't read this code`. See [Replaying a failure](../guide/replay.md#trying-the-held-step-simulate-and-run).
