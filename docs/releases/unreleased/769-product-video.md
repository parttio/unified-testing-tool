---
section: New
---
- **Product Video** ([#769](https://github.com/parttio/unified-testing-tool/issues/769), [#1100](https://github.com/parttio/unified-testing-tool/issues/1100), [#1101](https://github.com/parttio/unified-testing-tool/issues/1101), [#1103](https://github.com/parttio/unified-testing-tool/issues/1103), [#1102](https://github.com/parttio/unified-testing-tool/issues/1102), [#1107](https://github.com/parttio/unified-testing-tool/issues/1107), [ADR 0042](../adr/0042-a-product-video-draws-its-narration-and-callouts-into-the-page-from-a-module-of-its-own.md)):
  the new opt-in module `unified-test-product-video` turns a Unified UI Test into a product demo, a user-guide clip
  or a release-notes video. `ProductVideo.of(page).narrate("Save keeps your changes")` shows a caption, and
  `annotate(button, "New in 25.4")` outlines a component with a callout. `title(..)` and `outro(..)` open and close it
  with a title card, and `captionsAt(CaptionPlace.TOP)` or `captions(false)` choose how the caption shows. `scene(Pace.SLOW, () -> …)` runs some
  steps slowly enough to follow, typing text key by key. All are drawn into the page while
  Playwright records it (`-Dvaadin.testing.video=on`), so the test's `video.webm` plays on its own, and the run
  holds long enough to read each line. `saveAs(Path)` also keeps the video under a name of your own, and each video gets its narration as a WebVTT captions file beside it. `scripts/voice_product_video.py`, or the
  `voice-product-video` GitHub action, speaks those captions with eSpeak NG or Piper and joins the voice to the video. They aren't User Steps. Without a recording, on Browserless or Selenium,
  they do nothing and the test runs as usual. [Making a Product Video](../guide/product-video.md).
