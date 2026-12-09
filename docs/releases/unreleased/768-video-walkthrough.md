---
section: New
---
- **Video Walkthrough** ([#768](https://github.com/parttio/unified-testing-tool/issues/768)): with
  `-Dvaadin.testing.video=on`, each test run on Playwright is recorded as `video.webm`, and when the run ends it
  prints where to watch it: the run's `report.html`, whose Video section plays a test's video from disk with its
  User Steps as chapters, the Step Target outlined on the video, and each step's View Changes with those no
  assertion reads marked. The test runs at its normal speed; the video holds on each User Step for as long as you
  pick. Nothing is served. On Browserless and Selenium the report says why there is no video.
  See [Watching a test](../guide/video-walkthrough.md) and [ADR
  0036](../adr/0036-a-video-walkthrough-is-recorded-on-playwright-and-annotated-by-a-player-served-like-the-replay.md).
