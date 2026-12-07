---
section: New
---
- **Replay: Take over** ([#937](https://github.com/parttio/unified-testing-tool/issues/937)): in a person's Replay on Playwright or Selenium, the console page's **Take
  over** button ends the test where it is held, so you can explore the application by hand from the steps it already
  ran. The Replay keeps recording: each time the page settles after your hand actions, a moment with a screenshot,
  what changed on the page, and the server log lines and console messages since the last one. They follow the steps in
  the Replay's report, `user-steps.txt` and `user-steps.json` (`replayEvidence.takenOver`); the verdict is
  `taken-over`. Your clicks aren't recorded as User Steps yet. The new `take-over` command does the same; a headless
  Replay refuses it ([Replay](../guide/replay.md#taking-over-to-explore-by-hand)).
