---
section: New
---
- **Unified Console: a failed step on the console page** ([#900](https://github.com/parttio/unified-testing-tool/issues/900)):
  when the held step fails, its card shows the failure, `The Replay stays held before step 6. Edit and run again
  until it is green, or bypass it.`, and that the page is as the failed attempt left it, since running the step
  again doesn't roll it back. A **Bypass step 6** button shows only after a failure, and the Scenario sidebar tags
  a step `edited` or `bypassed`. The `status` command answers the same: `bypassable` next to `failure`, and each
  step's `marks` (`edited`, `retried`, `bypassed`) ([Replay](../guide/replay.md#what-a-person-sees)).
