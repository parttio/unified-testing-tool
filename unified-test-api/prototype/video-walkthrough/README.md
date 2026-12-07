# PROTOTYPE: Video Walkthrough player (#768)

Throwaway. This answers one question: **how should the player show a real Playwright recording of a Unified UI Test?** It covers how the captions look, how View Changes and unchecked changes are shown, and the pace (holding on each step, or Playwright's `slowMo`). Nothing here goes to `main`.

## Run it

```bash
python3 -m http.server -d unified-test-api/prototype/video-walkthrough 8768
```

Open <http://localhost:8768/>. The page needs `cdn.jsdelivr.net`, like the Unified Console page (ADR 0030).

- **Variants:** switch with the bar at the bottom or with ← →. `?variant=A`, `B` or `C`:
  - **A**: chapters beside the video, with a caption under it.
  - **B**: subtitles over the video, with a timeline of steps under it.
  - **C**: a small video with a step card, and a table of all steps under them.
- **Keys:** Space plays or pauses, `,` and `.` go to the previous or next step, `h` turns the highlight on or off.
- **Controls:**
  - "Recording" switches between the normal-speed run and the `slowMo` 250 ms run.
  - "Hold on each step" sets how long the player pauses at the start of each step: 0, 0.8, 1.5 or 3 s.

## The data

- `data/checkout-normal.webm` and `data/checkout-slowmo-250.webm` are real recordings of `CheckoutTest#picksTheFieldThroughItsContainer` on Playwright, 1280×720, VP8.
- `data/walkthrough.json` holds:
  - the steps' text, status and View Changes, from that run's `user-steps.json`;
  - the highlight boxes from the step snapshots, which were measured at the **end** of each step;
  - each step's start and end time in each recording.
- **One View Change was added by hand:** `~ button "Save": enabled → disabled`, marked `*`. The real run has no change that no check reads, and this one shows how such a change looks.

To record again, from the repository root, on branch `claude/upbeat-lovelace-v825x6`:

```bash
mvn install -DskipTests -pl unified-test-demo -am
```

```bash
mvn test -pl unified-test-demo -Dtest='CheckoutTest#picksTheFieldThroughItsContainer' \
  -Dvaadin.testing.tool=playwright -Dvaadin.testing.user-steps.snapshots=true \
  -Dvaadin.testing.evidence-dir=/tmp/ev -Dproto.video.dir=/tmp/vid -Dproto.slowmo=0
```

The run writes `proto-steps.tsv`, each step's start and end in ms. The `.webm` lands in `/tmp/vid`.

These two settings come from a throwaway patch marked `PROTOTYPE #768` in `PlaywrightAdapter` and `PlaywrightSession`:

- `-Dproto.video.dir` records the video and the step times;
- `-Dproto.slowmo` sets `slowMo`.

## Found while building it

- **Seeking needs range requests.** Python's `http.server` doesn't answer them, and Chrome can't seek a `<video>` without them. The player loads each recording into a `blob:` URL first.
  - The real `walkthrough.html` has the same problem wherever the evidence directory is served without range support, or opened as `file://`.
- **The step times are about 0.2 s ahead of the picture.** The log says "click Save" ends at 2.5 s, but the notification shows at about 2.8 s.
  - The times are counted from when the session object is created. The video starts when the context starts.
  - Production needs a better zero, such as the time the page opened.
- **A highlight box measured at the end of a step can be wrong at its start**, for example when the target moves or appears during the step. Production measures at the start of the step, as decided in the issue.
- **`slowMo` 250 ms made this run about 1 s longer** (3.8 s → 4.9 s of video). Typing shows as one change either way, because `fill` sets the whole value at once.
