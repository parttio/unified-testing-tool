---
section: New
---
- **Video Walkthrough** ([#768](https://github.com/parttio/unified-testing-tool/issues/768)): with
  `-Dvaadin.testing.video=on`, each test run on Playwright is recorded as `video.webm`, and when the run ends it
  prints one link to `walkthrough.html`, a page that plays a test's video with its User Steps beside it as chapters,
  the Step Target outlined on the video, and each action's View Changes with those no assertion reads marked. The
  test runs at its normal speed; the page holds on each User Step for as long as you pick. The run serves the page on
  127.0.0.1 until its *Stop serving* button or `vaadin.testing.video.idle-timeout` (`15m`), and serves nothing on CI.
  `report.html` links each recorded scenario's walkthrough; on Browserless and Selenium it says why there is none.
  See [Watching a test](../guide/video-walkthrough.md) and [ADR
  0036](../adr/0036-a-video-walkthrough-is-recorded-on-playwright-and-annotated-by-a-player-served-like-the-replay.md).
