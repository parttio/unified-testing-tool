# Making a Product Video

A **Product Video** is a recording of a Unified UI Test with narration and callouts drawn into it. The video file plays on its own, anywhere: use it as a product demo, a user-guide clip or a release-notes video. It is recorded again on every run, so it never shows a UI that has since changed ([ADR 0042](../adr/0042-a-product-video-draws-its-narration-and-callouts-into-the-page-from-a-module-of-its-own.md)).

It's not a [Video Walkthrough](video-walkthrough.md). A Video Walkthrough is for reviewing a test: it plays in the Unified Report, its User Steps beside it. A Product Video is for showing the product to people who never see the report.

## Add the module

```xml
<dependency>
    <groupId>org.vaadin.addons</groupId>
    <artifactId>unified-test-product-video</artifactId>
    <scope>test</scope>
</dependency>
```

The BOM sets its version. It works with `unified-test-playwright`, which records the video.

## Write the test

A Product Video is an ordinary Unified UI Test. Make a `ProductVideo` from its page, then narrate and point things out where the test gets to them:

```java
--8<-- "unified-test-demo/src/test/java/demo/ProfileProductVideoTest.java:test"
```

- **`narrate(text)`** shows `text` as a caption at the bottom of the video, in place of the one shown. The caption stays until the next line or `endNarration()`.
- **`annotate(component, text)`** outlines a component, any wrapper or Unified Element, with a callout saying `text` above it. The callout follows the component when it moves, and stays until you close it. Use try-with-resources, as above, or keep the `Annotation` and call `remove()`. `clearAnnotations()` removes them all. An empty `text` outlines the component alone.
- **`annotate(component, part, text)`** *(unreleased)* outlines a part that has no component of its own, such as an item of a chart's legend *([#1202](https://github.com/parttio/unified-testing-tool/issues/1202))*. `part` picks it with a Playwright `Locator`, starting from the component, and has to find one element. It isn't called when the page isn't recorded, so the test still runs on Browserless and Selenium:

    ```java
    --8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:annotatePart"
    ```

- **`title(text)`** or **`title(text, subtitle)`** covers the page with a title card, holds it long enough to read (at least 2 s), then takes it away *([#1100](https://github.com/parttio/unified-testing-tool/issues/1100))*. Call it before the first `navigate`, so the video opens on it, or between two scenes. While it's shown it hides the application, the caption and the callouts.
- **`outro(text)`** or **`outro(text, subtitle)`** is a closing title card that stays up, so the video ends on it and not on the application while the test closes. Call it last.
- **`captionsAt(CaptionPlace.TOP)`** draws the caption at the top instead of the bottom, for when a notification opens at the bottom, as in the example above. **`captions(false)`** draws no caption, but each line still holds the run, which gives you a clean video to voice over. Both apply from the next line on.
- **`scene(Pace.SLOW, () -> { … })`** runs a few User Steps slowly enough to follow *([#1101](https://github.com/parttio/unified-testing-tool/issues/1101))*. It pauses 0.6 s before each action (a click, a value set, a key pressed, a focus) and types text one key at a time, at 80 ms a key. Then it goes back to the pace before. `new Pace(beforeAction, perKey)` sets your own. Text is typed key by key only into a text, email or password field or a text area; any other field is set as usual, after the pause. Auto-Wait and the checks keep their speed, and the steps stay the test's User Steps.
- **The pace is the test's.** Each line holds the run long enough to read it: 0.8 s, plus 0.25 s a word, and at least 1.5 s. A narrated line is held longer when a voice needs more time to say it *(unreleased)*: "13.5" is one word to read, but three to say. Give your own time when a scene needs it: `narrate("Saved", Duration.ofSeconds(1))`, or `Duration.ZERO` to go on at once.

Narration and callouts aren't User Steps and aren't checks: the reports and the run summary don't show them. Check what the user should see with `assertThat(..)` as usual. The test stays a test.

## Record it

Record it on Playwright, with the video on, picking the test with the usual filter:

```bash
mvn test -Dtest='ProfileProductVideoTest' -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on
```

The video is the test's `video.webm`, in its evidence directory: `target/surefire-reports/unified-evidence/<TestClass>/<method>/video.webm`. To also keep it under a name of your own, say for your docs to pick up on every run, chain **`saveAs(Path)`** when you make the `ProductVideo`, as the example does *([#1103](https://github.com/parttio/unified-testing-tool/issues/1103))*. The copy is written once the test ends. A relative path resolves against the module's directory, folders are created and an older file is replaced. A failing test's video is kept too, ending on its failure, so publish it only from a passing run.

**Captions** *([#1102](https://github.com/parttio/unified-testing-tool/issues/1102))*: the run also writes the narration as a WebVTT file next to each video, `video.vtt` next to `video.webm` and `profile.vtt` next to a `saveAs(Path.of("…/profile.webm"))`. Each line is a cue, timed from when it was shown until the next line, `endNarration()` or the end of the video. A title card's time is left out. Players, video sites and editors use the file as subtitles. Lines that `captions(false)` doesn't draw are in it too, so one run gives you a clean video and a timed script to voice over. With no narration, no file is written. It's recorded at the test's [Viewport](configuration.md#viewports), 1280×720 unless you set another. Chrome, Firefox and Safari play WebM. Convert it with a tool of your choice if you need another format.

The same run also gives a Video Walkthrough of the test in the Unified Report, with the narration and callouts in the picture.

## Add a voice

The captions file can become a spoken track after the run, with a speech engine on your machine or in CI. Nothing comes into your build: `scripts/voice_product_video.py` speaks each line at its time and joins the voice to the video with ffmpeg, as `<video>.voiced.webm`.

```bash
scripts/voice_product_video.py target/product-videos/profile.webm                     # eSpeak NG
scripts/voice_product_video.py target/product-videos/profile.webm \
    --engine piper --voice en_US-amy-medium.onnx --output docs/videos/profile.webm   # Piper
```

On GitHub Actions, the composite action installs ffmpeg and the engine, then voices every captioned video it finds:

```yaml
- run: mvn test -Dtest='ProfileProductVideoTest' -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on
- uses: parttio/unified-testing-tool/.github/actions/voice-product-video@main
  with:
    videos: '**/target/product-videos/*.webm'
    engine: piper
    voice: https://example.com/voices/en_US-amy-medium.onnx   # its .onnx.json is fetched beside it
```

- **eSpeak NG** (the default, GPL-3.0-or-later, from apt) needs nothing else and works anywhere, but sounds robotic.
- **Piper** (`piper-tts` from PyPI: GPL-3.0-or-later since 1.3.0, MIT up to 1.2.0) sounds natural and needs a voice model.
- Both run as programs beside your build and aren't bundled, so they don't change your project's licence or this library's, and the GPL doesn't cover the speech they make. A Piper voice is another matter: Piper grants no licence of its own over voice models, so a voice is only as free as the recordings it was trained on, and those of the voice it was fine-tuned from. Read the voice's `MODEL_CARD` before you publish a video. `en_US-lessac-medium`, for one, is trained on a corpus licensed for research only. Piper's [commercial use](https://github.com/OHF-Voice/piper1-gpl/blob/main/docs/COMMERCIAL_USE.md) page lists the voices whose whole chain allows it, such as `en_US-ljspeech-medium` (public domain).
- A line whose speech is longer than its caption is sped up to fit, at most 1.3× (`--max-speed`). Past that it runs on and the script names it: hold that line longer in the test, `narrate(text, Duration.ofSeconds(4))`.

## This project's own Product Videos

The Unified Report's clips in this guide, such as [Fix a failing test](reports-and-failures.md#the-html-report), are made this way. They are the report's own tests in `unified-test-report-it`, recorded and voiced with Piper by the repository's Product Videos workflow. Its voice is `en_US-ljspeech-medium`, trained from scratch on the public-domain LJ Speech dataset, so its clips may be published with nothing to credit ([#1189](https://github.com/parttio/unified-testing-tool/issues/1189)). The workflow pins it to one revision of Piper's voices and fails before recording if that revision's `MODEL_CARD` doesn't name LJ Speech, public domain. It replaced `en_US-lessac-medium`, whose corpus is licensed for research only ([#1186](https://github.com/parttio/unified-testing-tool/issues/1186)).

- **Published**: a release published on GitHub records its tag's clips, attaches each `.webm` and `.vtt` to the release, and deploys the docs with them.
- **Draft**: a pull request labelled `product-videos`, or a run started from the Actions tab without a tag, records and voices the clips of its own code and keeps them as a workflow artifact, `product-videos-draft-<short sha>`, for 14 days. Nothing is attached or deployed, so a change to the report or its clips can be watched before it is merged.

## Without a recording

Without `-Dvaadin.testing.video=on`, or on Browserless or Selenium, nothing is drawn and nothing waits. A Product Video test can therefore stay in your suite and run there as a fast, ordinary test.

## Good to know

- The overlay keeps out of the test's way. It's one element outside `<body>`, in a closed shadow root that clicks pass through, so lookups, clicks and the layout checks don't meet it.
- A full page load (`page.reload()`, or a `navigate` that leaves the application) clears the caption and the callouts. A route change inside a Vaadin application doesn't. Narrate again after a reload.
- Every `ProductVideo.of(page)` in a test is the same one, so its lines, its settings and its `saveAs` are shared.
- Only the test's first window is recorded. Narration in a window opened with `openWindow()` or `openAsUser(..)` isn't in the video.

