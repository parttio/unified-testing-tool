# PROTOTYPE: Video Walkthrough player (#768)

Throwaway. This answers one question: **how should the player show a real Playwright recording of a Unified UI Test?** It covers how the captions look, how View Changes and unchecked changes are shown, and the pace (holding on each step, or Playwright's `slowMo`). Nothing here goes to `main`.

## Run it

From the repository root, with JDK 21 and nothing else:

```bash
java unified-test-api/prototype/video-walkthrough/Serve.java
```

Open <http://127.0.0.1:8768/>. `Serve.java` is a loopback server like the Replay's Unified Console (`ConsoleEndpoint`), and it answers range requests, which a `<video>` needs to seek. The page needs `cdn.jsdelivr.net`, like the console page (ADR 0030).

- **Keys:** Space plays or pauses, `,` and `.` go to the previous or next step, `h` turns the highlight on or off.
- **Hold on each step:** how long the player pauses at the start of each step: 0, 0.8, 1.5 or 3 s.

## Verdict (2026-12-07)

- **Variant A, chapters beside the video, won.** It is the only one left on the page. Variants B (subtitles over the video, with a step timeline) and C (a small video with a review table) are in commit `PROTOTYPE #768: Video Walkthrough player, three variants`.
- **`slowMo` is not useful.** The pace comes from the player's hold on each step. The recording made with `slowMo` was removed.
- **No Python:** the page is served from Java.

## The data

- `data/checkout-normal.webm` is a real recording of `CheckoutTest#picksTheFieldThroughItsContainer` on Playwright, 1280×720, VP8.
- `data/walkthrough.json` holds:
  - the steps' text, status and View Changes, from that run's `user-steps.json`;
  - the highlight boxes from the step snapshots, which were measured at the **end** of each step;
  - each step's start and end time in the recording.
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
- `-Dproto.slowmo` sets `slowMo` (tried and dropped).

## Found while building it

- **Seeking needs range requests.** A `<video>` can't seek without them, and Python's `http.server` doesn't answer them. `Serve.java` does.
  - So `walkthrough.html` should be served from Java, as the console page is, and not opened as `file://`.
- **The step times are about 0.2 s ahead of the picture.** The log says "click Save" ends at 2.5 s, but the notification shows at about 2.8 s.
  - The times are counted from when the session object is created. The video starts when the context starts.
  - Production needs a better zero, such as the time the page opened.
- **A highlight box measured at the end of a step can be wrong at its start**, for example when the target moves or appears during the step. Production measures at the start of the step, as decided in the issue.
- **`slowMo` 250 ms made this run about 1 s longer** (3.8 s → 4.9 s of video) and showed nothing more. Typing shows as one change either way, because `fill` sets the whole value at once.
