---
status: accepted
---

# A Video Walkthrough is recorded on Playwright, annotated by a player page, and served after the run like a Replay

A person reviewing a Unified UI Test, especially one an AI Agent wrote, wants to see what the test does without reading its code. The User Steps, the Step Target and the View Diffs already describe each step. A Video Walkthrough plays a recording of the run alongside them. Decided in #768, after a grilling and a prototype (branch `claude/upbeat-lovelace-v825x6`, `unified-test-api/prototype/video-walkthrough/`).

## Decisions

- **Recorded on Playwright only.** It uses Playwright's `recordVideo`: a `.webm` at the test's viewport size, of the test's first window only.
  - On Selenium and Browserless nothing is recorded, and the report says why, with the command to run it on Playwright.
  - A User Step that ran in another window, or as a second user (ADR 0022), is captioned as such.
- **On demand, never the whole suite.** `vaadin.testing.video=on`, used with the usual test filter. There is no annotation: a committed one would record that test on CI every time.
- **The run is not changed.** Tests run at their normal speed, with no `slowMo` and no pause. The person reading sets the pace: the player holds on each User Step for a time they choose.
- **Nothing is drawn into the page; the player draws everything**, as the report does for screenshots (ADR 0010). The recording is a plain video. The player page draws over it:
  - the Step Target highlight;
  - the current User Step as a caption;
  - a list of chapters beside the video, one per User Step, with ✓ for a check and ✗ for a failure. The current chapter shows its View Changes, and those with no assertion are marked. An action's chapter shows its Assertion Status.
- **The run records what the player needs.** When the video is on, `user-steps.json` gains two things for each step:
  - its start time, counted from the start of the video;
  - its Step Target box, measured at the **start** of the step, as ADR 0010 measures it. That is one more round trip per step.
- **A failing test keeps its video.** It ends on the failed User Step, with its message as the last caption. It is not failure evidence: for that there are the trace and the Replay.
- **Served after the run, like a Replay (ADR 0026).**
  - When the run ends, one endpoint is started on 127.0.0.1. It answers range requests, which a `<video>` needs to seek. The run prints one link, to a page that lists the recorded tests.
  - The endpoint serves the evidence directory read only, and refuses a request whose `Host` is not `127.0.0.1` or `localhost`, so another site's page can't read it through DNS rebinding.
  - The endpoint ends when the page's *Stop serving* button is pressed, when the build stops, or after `vaadin.testing.video.idle-timeout` (15 minutes) without a request from the page. Enter, as first decided, can't end it: the run summary is written in a Surefire fork, whose standard input is not the terminal.
  - The player is its own page, not part of `report.html`, built like the console page (ADR 0030): Lit and Vaadin web components from the CDN. `report.html` stays one file that works offline, and links to the walkthrough.
- **On CI nothing is served.** With `CI` or `GITHUB_ACTIONS` set, the run prints where the videos are. The files are written either way.

## Considered Options

- **Captions and highlight burned into the video**, by drawing into the page or with ffmpeg afterwards. Rejected:
  - drawing into the page changes the DOM that the Findable View, the View Diffs and the clicks see (ADR 0010's reason);
  - ffmpeg is a new dependency;
  - either way, the marks can't be turned off and the video can't be stepped through by User Step.

  The cost is that the `.webm` alone shows no marks.
- **Playwright's `slowMo`**, so that the motion inside a step can be followed. Rejected after the prototype:
  - it applies to the whole browser;
  - it slows every call, Auto-Wait's polling included;
  - at 250 ms it showed nothing more than the player's hold, because `fill` sets a whole value at once.
- **A slideshow of the step trees on Browserless.** Rejected: a person learns nothing from it that the report doesn't already show, and an AI Agent reads `user-steps.json`, not a video.
- **On Selenium, a recorder outside the test, or the scenario replayed on Playwright.** Rejected: WebDriver has no recording, and a run on another Testing Tool isn't the run under review.
- **Opening the page as a file, or from a plain file server.** Rejected: neither answers range requests, so the video can't seek.
- **Layouts tried in the prototype**: subtitles over the video with a step timeline, and a small video with a table of User Steps. Chapters beside the video were chosen.
- **Reusing `vaadin.testing.replay.idle-timeout`.** Rejected: a run can have both a Replay and a video, and they wait for different things.

## Consequences

- `user-steps.json` gains each step's start time and Step Target box when the video is on. The time comes from the video's own start: counted from when the session was created, as in the prototype, it was about 0.2 s off.
- A local run with the video on waits up to the idle timeout after its last test, unless *Stop serving* is pressed on the page.
- The `.webm` is served as Playwright writes it, with no conversion: Chrome, Firefox and Safari play it (Safari checked on 2026-12-07).
- _Amended 2026-12-08 in [#1032](https://github.com/parttio/unified-testing-tool/issues/1032), [ADR 0039](0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md):_ the player becomes the Unified Report's Video section, opened from disk. "Opening the page as a file" was rejected above for want of range requests, but a `file://` URL needs none: Chromium played and seeked the `.webm` from disk in the #1032 prototype. If Firefox and Safari do too ([#1034](https://github.com/parttio/unified-testing-tool/issues/1034)), the endpoint is removed.
- _Amended 2026-12-09 in [#1034](https://github.com/parttio/unified-testing-tool/issues/1034):_ the endpoint and `walkthrough.html` are removed, and `vaadin.testing.video.idle-timeout` with them: the run prints a `file://` link to the report's list of Video Walkthroughs. Playing and seeking from disk is tested in Chromium (`UnifiedReportPageTest`, now `VideoPlayerTest` in `unified-test-report-it`); Firefox and Safari were not available to test it. Both read a local file without range requests, and both play WebM (Safari from 15); should one fail, serving the evidence directory again is the fallback, not a page of its own.
