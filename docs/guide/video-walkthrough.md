# Watching a test: the Video Walkthrough

A **Video Walkthrough** shows what a test does without its code: a recording of the run, with its User Steps beside it as chapters, the component each step acts on or checks outlined on the video, and what each action changed. Use it to review a test, especially one an AI Agent wrote, or to show a scenario to someone who doesn't read Java ([ADR 0036](../adr/0036-a-video-walkthrough-is-recorded-on-playwright-and-annotated-by-a-player-served-like-the-replay.md)).

It is recorded on Playwright only, and on demand: pick the tests you want to see with the usual filter.

```bash
mvn test -Dtest='CheckoutTest' -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on
```

The tests run as they always do, at their normal speed. When the run ends, it prints where to watch them, after the report's own link:

```
Unified Report: file:///home/me/app/target/surefire-reports/unified-evidence/report.html   (open it in a browser)
Next to do: …
Videos: file:///home/me/app/target/surefire-reports/unified-evidence/report.html#view=video   (open it in a browser)
```

It plays in the run's [Unified Report](reports-and-failures.md#the-html-report), from disk: nothing is served, and nothing waits for you. Open it now or later, or from the evidence artifact of a CI run.

## The Video section

The report's *Videos* list has the run's recorded tests. Open one: its **Video** section comes first, above the step's other evidence.

- **The video**, of the test's browser window at the test's [Viewport](configuration.md#viewports). On each User Step, the component the step singled out, its **Step Target**, is outlined where it was just before the step acted, and the step is the caption under the video. A failed step's caption ends with its failure.
- **The chapters** are the scenario's User Steps, on the left. Picking one pauses the video where that step starts, even while it plays or holds on a step, and the step stays picked: its caption, its Step Target. Play goes on from there. As the video plays it picks the step it reaches, so the step's other evidence follows it: [View Changes](reports-and-failures.md#what-each-action-changed), with those no assertion reads marked *No assertion*, its Assertion Status, its logs.
- **The pace is yours.** The video holds on each User Step for 1.5 s by default (none, 0.8 s, 1.5 s or 3 s), and plays at 1× or 0.5×. Keys: Space plays or pauses, ↑ ↓ (or `,` and `.`) go to the previous or next User Step, `h` shows or hides the Step Target, `f` goes full screen.
- **Full screen** *(unreleased)*: the player's *Full screen* button, `f` or a double-click on the video puts the player in full screen, the video as big as fits with its Step Target, caption and controls; Esc leaves. The video's own full-screen control is hidden, since it would show the bare video. On the scenario page, ↑ ↓ pick the steps in full screen, and the step's other evidence catches up when you leave it. The coach (*See it*, the Video tab) and the test's page show the same player *(unreleased, [#1083](https://github.com/parttio/unified-testing-tool/issues/1083))*: the video takes the width with its chapters, *Jump to a step*, under it, or beside it on a wide screen, and in full screen the chapters are a column beside it, on both pages.

A User Step that ran in another window, or as another user (`openWindow()`, `openAsUser(..)`), isn't in the video, which records the test's first window only. Its chapter is there, and its caption says where it ran.

The scenario's files link its `video.webm`. *(unreleased)* A scenario with no video has **Run again with** *a Video Walkthrough* under its steps, which copies the command that records it ([The HTML report](reports-and-failures.md#the-html-report)).

## On CI

Recording on CI is rarely what you want, since every recorded test costs disk space. If you do, keep the evidence directory as an artifact, and open its `report.html` once downloaded: each test's `video.webm` is next to its `user-steps.json`.

## What it doesn't record

- **On Browserless and Selenium**, nothing: Browserless has no browser, and WebDriver can't record one. The report's Video section says so on each scenario, with the setting to run it on Playwright.
- **The marks aren't in the video file.** `video.webm` is a plain recording; the report draws the outline and captions over it.
- **A failing test keeps its video**, which ends on the failed step. To look into a failure, its evidence, Playwright's trace and a [Replay](replay.md) show more.

## Settings

| Setting | Default |
|---|---|
| `vaadin.testing.video` | `off`; `on` records a Video Walkthrough of every test the run runs, on Playwright, to watch in the run's report |
