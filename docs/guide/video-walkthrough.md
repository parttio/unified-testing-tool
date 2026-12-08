# Watching a test: the Video Walkthrough

A **Video Walkthrough** shows what a test does without its code: a recording of the run, with its User Steps beside it as chapters, the component each step acts on or checks outlined on the video, and what each action changed. Use it to review a test, especially one an AI Agent wrote, or to show a scenario to someone who doesn't read Java ([ADR 0036](../adr/0036-a-video-walkthrough-is-recorded-on-playwright-and-annotated-by-a-player-served-like-the-replay.md)).

It is recorded on Playwright only, and on demand: pick the tests you want to see with the usual filter.

```bash
mvn test -Dtest='CheckoutTest' -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on
```

The tests run as they always do, at their normal speed. When the run ends, it prints one link and waits:

```
Video Walkthroughs: http://127.0.0.1:41237/walkthrough.html   (open it in a browser; served until you press Stop serving there, or 15 minutes without a visit)
```

## The page

The link opens the list of the run's recorded tests. Pick one to play it:

- **The video**, of the test's browser window at the test's [Viewport](configuration.md#viewports). On each User Step, the component the step singled out, its **Step Target**, is outlined where it was just before the step acted, and the step is the caption under the video. A failed step's caption ends with its failure message.
- **The chapters** beside it, one per User Step: ✓ for a check, ✗ for a failure, • for an action. A click goes to that step. The current one shows its [View Changes](reports-and-failures.md#what-each-action-changed), with those no assertion reads marked *no assertion*, and its Assertion Status. An action with View Changes no assertion reads carries a badge with their count, so the steps a test doesn't check stand out as it plays.
- **The pace is yours.** The page holds on each User Step for 1.5 s by default (none, 0.8 s, 1.5 s or 3 s), and plays at 1× or 0.5×. Keys: Space plays or pauses, `,` and `.` go to the previous or next User Step, `h` shows or hides the Step Target.

A User Step that ran in another window, or as another user (`openWindow()`, `openAsUser(..)`), isn't in the video, which records the test's first window only. Its chapter is there, and its caption says where it ran.

The HTML report links each recorded scenario's walkthrough (*▶ Video Walkthrough*), which opens while the run serves the page, and its `video.webm`. *(unreleased)* A scenario with no video has **Run again with** *a Video Walkthrough* under its steps, whose ⧉ copies the command that records it ([The HTML report](reports-and-failures.md#the-html-report)).

## When the run stops serving

- **Stop serving**, at the top of the page: the build goes on and ends.
- **The idle timeout**: 15 minutes without a request from the page, `vaadin.testing.video.idle-timeout` (`10m`, `30s`).
- **Stopping the build** (Ctrl+C).

The page needs the run's server: opened as a file, the video can't seek. Its Lit and Vaadin components load from the jsDelivr CDN, like the Unified Console's page.

## On CI

With `CI` or `GITHUB_ACTIONS` set, nobody is there to watch: the run serves nothing and says where the files are. Recording on CI is rarely what you want anyway, since every recorded test costs disk space. If you do, keep the evidence directory as an artifact: each test's `video.webm` and `user-steps.json`, and `walkthrough.html` with its `walkthrough/` folder.

## What it doesn't record

- **On Browserless and Selenium**, nothing: Browserless has no browser, and WebDriver can't record one. The report says so on each scenario, with the setting to run it on Playwright.
- **The marks aren't in the video file.** `video.webm` is a plain recording; the page draws the outline and captions over it.
- **A failing test keeps its video**, which ends on the failed step. To look into a failure, its evidence, Playwright's trace and a [Replay](replay.md) show more.

## Settings

| Setting | Default |
|---|---|
| `vaadin.testing.video` | `off`; `on` records a Video Walkthrough of every test the run runs, on Playwright, and serves the page after the run |
| `vaadin.testing.video.idle-timeout` | `15m`: the run stops serving the page after this long without a request from it |
