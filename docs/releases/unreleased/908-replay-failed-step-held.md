---
section: Changed behaviour
---
- **A step that fails in a Replay keeps it held** ([#908](https://github.com/parttio/unified-testing-tool/issues/908)):
  a step that fails during `step`, `run` or `finish` leaves the Replay held before that same step, on the page as
  the failed attempt left it, instead of ending it; the answer has the failure and `"held": true`. Running the step
  again, as it is or edited, is a retry; the new `bypass` command moves past it without running it. `end` reports the
  test with that step's failure. The Replay's `user-steps.json` marks the step `retried` or `bypassed`, and its
  `summary.json`'s `replay` object lists the `edited`, `retried` and `bypassed` steps: a pass with any of them has the
  new verdict `passed-with-changes`, never `flaky` or `passes-locally`. See
  [Replaying a failure](../guide/replay.md#when-a-step-fails).
