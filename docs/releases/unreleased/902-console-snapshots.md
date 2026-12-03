---
section: New
---
- **Unified Console: snapshots of the steps that ran** ([#902](https://github.com/parttio/unified-testing-tool/issues/902)):
  click a step that ran in the console page's **Scenario** sidebar and the **Page now** grid shows the page as it was
  right after that step in this Replay, labelled `Snapshot: the page after step N in this Replay. Not the live page.`,
  with **Back to the live page**. The filters work on it; lookups, `step`, Simulate and Run still act on the live
  page. Snapshots come from the Findable View the Replay keeps after each User Step, so they work for CI failures
  too. The new `describe rows after <index>` command answers one, and `status` marks the steps that have one with
  `view` ([Replay](../guide/replay.md#what-a-person-sees)).
