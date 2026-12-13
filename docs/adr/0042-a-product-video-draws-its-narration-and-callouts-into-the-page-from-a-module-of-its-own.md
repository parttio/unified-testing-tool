---
status: accepted
---

# A Product Video draws its narration and callouts into the page, from a module of its own

A Unified UI Test already walks through a feature the way a user does. With narration and callouts, its recording can be a product demo, a user-guide clip or a release-notes video. It is recorded again on every run, so it never goes stale when the UI changes. Decided in [#769](https://github.com/parttio/unified-testing-tool/issues/769), first filed as a "demo mode" of the Video Walkthrough (ADR 0036).

A Product Video has a different job from a Video Walkthrough. A Video Walkthrough is for reviewing what a test does: it's played in the Unified Report, next to the User Steps. A Product Video is shown to people who never see the report, so **the video file has to work on its own**. That changes the two decisions ADR 0036 made for the Video Walkthrough.

## Decisions

- **Not a mode of the Video Walkthrough: a Product Video.** The Video Walkthrough stays as ADR 0036 decides. Both use the same recording, Playwright's `recordVideo` of the test's first window, turned on by `-Dvaadin.testing.video=on`. The test's `video.webm` in its evidence directory is the Product Video.
- **Its marks are drawn into the page, so the `.webm` carries them.** That's the opposite of ADR 0036. There, drawing into the page was rejected because it changes the DOM the test sees. Here the overlay keeps out of the test's way:
  - one element, `<unified-product-video>`, a child of `<html>` outside `<body>`;
  - its content in a **closed** shadow root, which Playwright's locators don't enter;
  - `pointer-events: none`, so a click, and the `elementFromPoint` the layout checks use, pass through it;
  - it reads the component's box and doesn't touch the component.

  The View Diffs are read from the server's component tree, so they don't see it either.
- **The run holds while a line is shown.** That's also the opposite of ADR 0036, where the run isn't changed and the player holds. A Product Video has no player, so the pace has to be in the recording. `narrate(..)` and `annotate(..)` hold the run for the time it takes to read their text: 0.8 s, plus 0.25 s a word, and at least 1.5 s. The test can give its own time instead. Nothing is held when the page isn't recorded.
- **Its own module, `unified-test-product-video`, in this repository.** It reaches Playwright's `Page` and `Locator` through the Escape Hatch only, so the Unified API, the SPI and the adapters don't change. A separate repository was considered, because a product demo is far from testing. It would need its own releases, kept in step with the Unified API, for a module of one class that uses public API only. If it grows, for example with text-to-speech, it can move out then.
- **In the test, through a `ProductVideo` made from the `UnifiedPage`**: `ProductVideo.of(page)`, then `narrate(text)`, `endNarration()`, `annotate(component, text)` (closed by its `Annotation`) and `clearAnnotations()`. A Product Video test is an ordinary Unified UI Test, in the ordinary suite. It's recorded on demand with the usual test filter, like a Video Walkthrough.
- **Not User Steps, not checks.** Narration and callouts don't appear in `user-steps.json`, the reports or the run summary: they're about the video, not the test.
- **Nothing on Browserless and Selenium, and nothing without a recording.** Every call returns at once, so the test still runs as a test on every Testing Tool.

## Considered Options

- **A demo presentation in the Unified Report's player**, as #769 first proposed. Rejected: the video wouldn't play anywhere else, and a product video is watched everywhere else.
- **Burning the marks in afterwards with ffmpeg.** Rejected: it's a new dependency (ADR 0036's reason too), and the timing would have to be carried from the run to the encoder. Drawing in the page gets both for free.
- **Narration in a separate script that drives the same test**, which keeps the test free of it. Rejected: the script and the test would drift apart, and a narration line belongs next to what it describes.
- **Narration as a User Step, or a step of the core API (`page.narrate(..)`).** Rejected: it isn't something the user does, and it would change the reports and the Unified API for a feature few tests use.
- **A separate source set or a JUnit tag for Product Video tests.** Not needed: the calls cost nothing without a recording, so the tests can run with the suite.

## Consequences

- A full page load clears the overlay; a route change in a Vaadin application doesn't. A test narrates again after a reload.
- A callout follows its component on every animation frame while it is shown. It's hidden while the component is gone, for example during a re-render.
- The caption sits at the bottom centre of the video, where a Vaadin notification can also open. `captionsAt(CaptionPlace.TOP)` moves it (below).
- _Amended 2026-12-12 in [#1100](https://github.com/parttio/unified-testing-tool/issues/1100):_ `captionsAt(CaptionPlace.TOP)` moves the caption out of the notifications' way, and `captions(false)` holds each line without drawing it. A title card, `title(..)`, covers the whole page and is taken away after its hold, at least 2 s. A title drawn over the UI would compete with it, and taking it away means a reload can't leave it behind. `outro(..)` leaves its card up, so the video ends on it rather than on the application while the test closes. No theme, colours or fonts: nobody has asked.
- _Amended 2026-12-12 in [#1101](https://github.com/parttio/unified-testing-tool/issues/1101):_ a scene's pace, `scene(Pace, steps)`, needs the Playwright adapter: only it knows when an action starts and how a value is typed. Unlike the rest of this module, it isn't done through the Escape Hatch alone. The adapter gains `PlaywrightPace`, one per window, reached through the Escape Hatch like `Page`: a pause before each click, value set, focus and key pressed, and text typed key by key (`pressSequentially`) into a plain text, email or password field or a text area, then committed with a change event. Both are zero unless a scene sets them, so a test that doesn't use them runs exactly as before. The Unified API and the SPI still don't change. Considered:
  - Playwright's `slowMo`, rejected again for ADR 0036's reasons: it's per browser and slows Auto-Wait's polling;
  - typing from the module through the Escape Hatch, rejected because the step would no longer be a User Step;
  - a pause in the core, after each User Step, rejected because it would change the Unified API for one Testing Tool's videos.
- _Amended 2026-12-12 in [#1103](https://github.com/parttio/unified-testing-tool/issues/1103):_ `saveAs(Path)` also keeps the video under a name the test chooses. The video is complete only once its page has closed, after the test, so the module registers a page-close handler and Playwright saves the finished video from there, through the Escape Hatch again. The adapter keeps its own `video.webm` as before. Any path is accepted, since the test author chooses where their own video goes. A failing test's video is kept too: the page doesn't know the test's result.
- _Amended 2026-12-12 in [#1102](https://github.com/parttio/unified-testing-tool/issues/1102):_ text-to-speech starts as a **captions file**. The narration lines are written as WebVTT, `video.vtt`, next to each copy of the video, timed in the video. No speech engine and no audio muxing come into the library, so this ADR's and ADR 0036's "no new dependency" holds. A voice is made from the file afterwards, for instance in a CI step ([#1107](https://github.com/parttio/unified-testing-tool/issues/1107)). The time base is the adapter's own start of the video, the one the Video Walkthrough's step times use. The adapter gains `PlaywrightRecording` (start, file) for it, reached through the Escape Hatch like `PlaywrightPace`; the Unified API and the SPI still don't change. Lines `captions(false)` doesn't draw are written too, which makes a clean video and its timed script from one run. `ProductVideo.of(page)` now gives the same instance for a page while it's open, so a test's lines aren't split between two.
- _Amended 2026-12-12 in [#1107](https://github.com/parttio/unified-testing-tool/issues/1107):_ the voice is made after the run, outside the build. `scripts/voice_product_video.py` (standard library only) speaks each cue with a speech engine run as a program, and joins one voice track to the video with ffmpeg. A composite action, `.github/actions/voice-product-video`, installs ffmpeg and the engine on a GitHub runner and voices every captioned video. The engine is picked per run: eSpeak NG (GPL) by default, since it needs no model download; Piper (MIT) for natural voices, with a model whose licence the user checks. Neither is bundled, and nothing comes into the Maven or Gradle build, so "no new dependency" still holds for the library. A line longer than its cue is sped up, at most 1.3×, then runs on and is named.
