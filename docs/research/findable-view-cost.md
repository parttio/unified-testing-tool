# What a Findable View costs per action, on each Testing Tool

Research for [#797](https://github.com/parttio/unified-testing-tool/issues/797), on the map
[#795](https://github.com/parttio/unified-testing-tool/issues/795) (View Diffs; origin
[#723](https://github.com/parttio/unified-testing-tool/issues/723)).

**Question:** on the demo's tests, how long does a Findable View (`FindableView.ofPage`) take after each action
User Step on Browserless, Playwright and Selenium; what share of a test's run time does that add; which parts are
expensive (per-Wrapper-type queries, naming reads, Reach); and could a cheaper view (no Reach, only the types
present) serve a View Diff?

Measured 2026-11-30 on branch `research/findable-view-cost`, based on `origin/main` at `6a2c4e8`, on a developer
laptop (see [Machine](#machine)), 3 rounds per tool. Paths are relative to the repo root; `api/…` stands for
`unified-test-api/src/main/java/com/vaadin/testing/unified/…`.

## Answer in short

- **Playwright: about 60 ms per action** (median over 2352 views in 3 rounds; p90 133 ms, up to 639 ms). It is
  roughly **24 ms fixed plus 9 ms per listed component**. A page of 20 or more components (the grid views) costs a
  median of 336 ms.
- **Selenium: about 240 ms per action** (median over 2310 views; p90 543 ms, up to 1345 ms). It is roughly
  **130 ms fixed plus 27 ms per listed component**; a small page costs 212 ms, a large one 988 ms. Selenium is
  **4 times Playwright** per view on the same Chrome.
- **Browserless: under 1 ms per action on a small page, but 130 ms on a large one** (median 0.8 ms, p90 3.1 ms over
  2091 views; pages with 20 or more components have a median of 131 ms and a maximum of 183 ms). Browserless is
  cheap only while the component tree is small: every Wrapper type is a walk of the whole tree.
- **The Selenium estimate held in absolute terms, not as a ratio.** The first pass estimated 250 to 600 ms per
  action on a small page; the measured small-page median is 212 ms and the overall median 240 ms (p90 543 ms), at
  the bottom of that range. But it assumed Selenium costs 1.0 to 2.3 times Playwright per round trip; on this
  machine it is about 3 times per query and 4 times per view. The estimate landed because this laptop is about 4
  times faster per Playwright call than the cloud host it was scaled from.
- **Share of a test's run time**, with one view after every action:
  - Selenium: a median test (2 actions, 0.48 s) gets **+98 %** slower, about twice as long. The test time of the
    suite gets **+85 %** (270 s of tests, +230 s of views); the whole Surefire suite, with Spring Boot and browser
    start-up, **+66 %**.
  - Playwright: a median test (0.43 s) gets **+27 %** slower. Test time **+26 %** (238 s, +62 s); suite **+21 %**.
  - Browserless: a median test gets **+18 %** slower. Test time **+48 %** (14 s, +6.9 s), almost all of it from
    the grid tests; suite **+14 %**, since start-up dominates it.
  - Point 1 of the timing proposal (#723) adds a second view per action, which roughly doubles these numbers.
- **What is expensive on the browser tools: reading each found component's state**, the naming and state reads
  (`isVisible`, `isEnabled`, `value`, the Wrapper's own getters). They are **39 %** of the view on both Playwright
  (4.8 ms a component) and Selenium (18 ms a component), and three quarters of it on a grid page. Next come the
  ~28 queries for Wrapper types that aren't on the page (**30 %** on Playwright, **25 %** on Selenium) and the 20
  queries for clickable plain HTML (**16 %** and **23 %**). **Reach costs 2 to 5 ms (1.5 to 5 %)**: it is one
  script. Lookups, Templates and the header together cost about 4 %.
- **On Browserless, the cost is the type queries**: 49 % in types that aren't there, 35 % in clickable plain HTML.
- **A cheaper view can serve a View Diff, but leaving out Reach saves little.** The saving comes from querying only
  the types that are present and batching the reads:
  - Leaving out Reach, lookups and Templates, and skipping the types that aren't there, gives a median of 21 ms on
    Playwright, 137 ms on Selenium and 0.3 ms on Browserless (measured phases, minus those parts). Selenium stays
    expensive because its per-component reads remain.
  - A single "which tags are present" script, with each component's state read in the facts script that already
    runs once per type, would bring the view to about **5 to 10 ms on Playwright and 20 to 35 ms on Selenium**
    (estimate). That is two round trips per present type, plus one.
- **A side effect showed up, on Selenium this time:** taking views after each action changes timing-sensitive
  tests. `FailureMessagesTest.anAssertionTimeoutListsTheValuesSeenWhileWaiting` failed in 3 of 3 Selenium rounds
  with the harness on and passed in 3 of 3 without. On Playwright it passed in all 6 runs here; in the cloud,
  where a Playwright view took 255 ms, it failed every time with the harness on. The views delay the next check
  past a short "Saving…" state, so the check no longer sees it. It takes about half a second of views per action
  (two views of 240 ms) to hide it; two views of 60 ms don't.

## Method

A throwaway harness, committed on this branch only. It never goes to `main`.

- `api/internal/steps/StepRecorder.java`: an `afterAction` hook. It runs after every passing action User Step
  that is outside another frame: Wrapper actions, Unified Element actions, grid row actions and navigation. Checks
  are not actions, so it does not run after them.
- `api/internal/FvProfile.java`: when the system property `fv.profile` names a file, it sets the hook. After each
  action, the hook takes `FindableView.ofPage(run)` twice:
  1. the full view, timed by phase;
  2. a second view with Reach switched off.

  It writes one CSV line per action.
- `api/internal/FindableView.java`: phase timers around:
  - each Wrapper type's query, split into queries that found nothing and queries that found something;
  - the batched facts script, and the per-component reads (`read(..)`: visibility, enabled, value, the Wrapper's
    own naming getters, grid and side nav summaries);
  - the clickable plain HTML types (`clickable(..)`, two queries each, plus `role` and `tabindex` reads);
  - unique lookups, Reach (`LayoutMeasurement.matches`, one layout script), lookups for components that aren't
    unique on their own (`apart(..)`), Templates, and the header (current path, Viewport).
- Runs, all in `unified-test-demo`, with the default suite (Performance Pairs and launched-only tests excluded),
  one tool at a time and never in parallel:
  - harness on: `mvn test -Dvaadin.testing.tool=<tool> -Dfv.profile=<csv> -DargLine=-Dfv.profile=<csv>`;
  - harness off: the same command without `fv.profile`;
  - Playwright with `-Dvaadin.testing.playwright.executable=/Applications/Google Chrome.app/Contents/MacOS/Google
    Chrome`, so that it runs the same Chrome as Selenium; Selenium with its defaults (Chrome, headless, driver
    from Selenium Manager).
  - 3 rounds per tool in ABBA order: on, off, off, on, on, off.
- Share of test time: for each test, the time of the harness's two views is subtracted from Surefire's test time.
  The full view's time is then divided by what is left. The first view in a JVM is dropped as warm-up. Share of
  suite time: the summed view time against the Surefire suite time (all test classes, with their start-up) minus
  both views. That remainder matches the harness-off runs to within 4 %:

  | | Browserless | Playwright | Selenium |
  |---|---|---|---|
  | Suite, harness off (3 runs) | 50.2–50.8 s | 311.5–313.5 s | 370.2–373.3 s |
  | Suite, harness on (3 runs) | 64.4–64.9 s | 417.1–419.5 s | 813.6–840.1 s |
  | Harness on, minus both views | 50.2–50.7 s | 302.1–302.6 s | 358.4–377.5 s |
  | Maven wall-clock, off / on | 52–53 s / 67–68 s | 5:13–5:15 / 6:59–7:01 min | 6:12–6:16 / 13:36–14:04 min |

- Raw data, one file per tool and round: [`findable-view-cost/`](findable-view-cost/) (`browserless-1.csv` …
  `selenium-3.csv`; the cloud pass is in `cloud-browserless.csv` and `cloud-playwright.csv`). Analysis:
  `scripts/research/findable-view-cost-analyze.py <csv> <surefire-reports dir> skip`.
  - CSV columns: tool, test, action number, lines, components, full ns, view-without-Reach ns. Then a count and ns
    for each phase: EMPTY_QUERY, FOUND_QUERY, FACTS, READS, CLICKABLE, LOOKUPS, REACH, APART, TEMPLATES, HEADER.
    The last column is the empty-query ns of the second view.

### Machine

Apple M3 Pro, 11 cores, 36 GB of RAM, macOS 26.6.2, OpenJDK 25.0.3. Google Chrome 158.0.8127.37, headless, on the
same host as the Spring Boot app, with ChromeDriver 158 from Selenium Manager and the TestBench licence installed.
Vaadin 25.3.5. The three rounds agree to within 3 % on the median and 6 % on the p90 (table below), so the
numbers are good to a few per cent on this machine. A CI runner is likely slower per round trip.

For comparison, the first pass ran once per tool on a shared cloud container (4 vCPUs, Intel Xeon at 2.10 GHz,
Chrome for Testing 158.0.8127.36, JDK 21): Playwright 255 ms per action (p90 481 ms, large pages 647 ms),
Browserless 1.8 ms (large pages 154 ms), Selenium not run. This laptop is about 4 times faster per Playwright view
and about 2 times faster on Browserless's small pages.

## Results

### Per view, per action

| | Browserless | Playwright | Selenium |
|---|---|---|---|
| Views measured, 3 rounds | 2091 (299 tests a round) | 2352 (337 tests) | 2310 (331 tests) |
| Median | 0.8 ms | 60 ms | 240 ms |
| p90 | 3.1 ms | 133 ms | 543 ms |
| Max | 183 ms | 639 ms | 1345 ms |
| Pages with ≤ 5 components, median | 0.6 ms | 57 ms | 212 ms |
| Pages with ≥ 20 components, median | 131 ms | 336 ms | 988 ms |
| Linear fit | | 24 ms + 8.8 ms per component | 130 ms + 27 ms per component |
| Components listed, median (mean) | 5 (9.5) | 4 (6.8) | 4 (6.8) |
| Spread of the median over 3 rounds | 0.76–0.81 ms | 59.9–61.2 ms | 237.6–241.9 ms |
| Spread of the p90 over 3 rounds | 3.1–3.2 ms | 132–135 ms | 521–578 ms |

The component counts differ between the tools partly because each tool skips different demo tests (81 skipped on
Browserless, 36 on Playwright, 32 on Selenium). This was not looked into further.

### Where the time goes (share of the summed full-view time, 3 rounds pooled)

| Phase | Browserless | Playwright | Selenium | Playwright / Selenium per call |
|---|---|---|---|---|
| Wrapper-type queries that found nothing (~28 per view) | **49 %** | **30 %** | **25 %** | 0.9 / 2.8 ms |
| Wrapper-type queries that found something (~3 per view) | 5.7 % | 2.8 % | 3.2 % | 0.8 / 3.4 ms |
| Facts script (one per found type) | 0.8 % | 3.3 % | 4.3 % | 0.9 / 4.6 ms |
| Reads of each component (visibility, enabled, value, naming getters) | 0.6 % | **39 %** | **39 %** | 4.8 / 18 ms per component |
| Clickable plain HTML (10 types × 2 queries, plus role/tabindex reads) | **35 %** | **16 %** | **23 %** | 1.3 / 7.2 ms per type |
| Unique lookups (in memory) | 0.2 % | 0.0 % | 0.0 % | |
| Reach (one layout script) | – (no browser) | 4.9 % | 1.5 % | median 1.8 / 4.6 ms |
| Lookups for components that aren't unique on their own (extra queries) | 6.9 % | 2.2 % | 1.9 % | |
| Templates (one script) | 0.9 % | 1.3 % | 1.0 % | 1.1 / 3.2 ms |
| Header (current path, Viewport) | 0.0 % | 0.5 % | 1.0 % | 0.4 / 3.2 ms |

- **Playwright**: a view is about 60 round trips at roughly 0.9 ms each, plus the per-component reads. 48 of the
  round trips are fixed: 28 empty-type queries and 20 clickable plain HTML queries, about 38 ms. Each listed
  component adds about 9 ms, most of it in its reads.
- **Selenium**: the same calls, at about 3 ms per script and more for the per-component reads, which are one
  WebDriver command each. On a grid page of 20 or more
  components the reads are 720 ms of a 950 ms view.
- **Browserless**: there are no round trips, but each type query walks the whole component tree. On a grid page
  an empty-type query costs about 2 ms instead of 0.2 ms. A view there is 100 to 180 ms, half of it in queries for
  types that aren't on the page and a third in clickable plain HTML.

### Share of test run time

| | Browserless | Playwright | Selenium |
|---|---|---|---|
| Test time without views, median | 10 ms | 430 ms | 480 ms |
| Actions per test, median (mean) | 2 (2.2) | 2 (2.2) | 2 (2.2) |
| One view per action adds, median test | +18 % | +27 % | +98 % |
| p90 test | +88 % | +62 % | +220 % |
| Test time of the suite | +48 % (14.3 s → +6.9 s) | +26 % (238 s → +62 s) | +85 % (270 s → +229 s) |
| Whole Surefire suite, start-up included | +14 % | +21 % | +66 % |
| With Reach left out, test time of the suite | +47 % | +20 % | +76 % |
| Spread over 3 rounds, median test | 17.5–18.1 % | 26.2–27.5 % | 97–99 % |
| Spread over 3 rounds, suite | 14 % | 21–22 % | 65–67 % |

Two views per action (point 1 of the timing proposal) would double the added share, unless the second one is much
cheaper.

### Reach is not what costs

- Reach is one call of the layout script: a median of 1.8 ms on Playwright (4.9 % of the view) and 4.6 ms on
  Selenium (1.5 %).
- The view taken without Reach was 20 ms faster at the median on Playwright and 30 ms on Selenium. Most of that
  difference is not Reach: the views without Reach always ran second, right after the full view. The browser had
  settled by then, and even their empty-type queries were faster (18 ms against 25 ms on Playwright, 69 ms
  against 79 ms on Selenium).
- Leaving Reach out of a View Diff (proposal point 5) is right for what the diff means, but saves 2 to 5 ms.

### What a cheaper view could cost (estimate)

A View Diff compares kind, name and state (#795). It needs neither lookups, nor Reach, nor the Templates line.
From the measured phases:

| Variant | Browserless median | Playwright median | Selenium median |
|---|---|---|---|
| Full view (today) | 0.8 ms | 60 ms | 240 ms |
| No Reach, no lookups, no Templates, and no queries for types that aren't on the page | 0.3 ms (large pages 55 ms) | 21 ms (large pages 285 ms) | 137 ms (large pages 790 ms) |
| As above, plus clickable plain HTML found by one script and component state read in the batched facts script (not built) | ~0.3 ms; large pages a few ms | ~5–10 ms | ~20–35 ms |

- The middle row still pays the per-component reads, which is why it helps Selenium least and leaves the large
  pages expensive on both browser tools.
- The last row assumes two round trips per type that is present (its query, then its facts with visibility,
  enabled and value) and one presence script: about 7 round trips, at 0.9 ms each on Playwright and 3 to 4.6 ms
  on Selenium. Its size no longer grows with the component count, only with the payload.
- The presence script does not exist yet. The query script (`BrowserQueries.FIND`) already pierces shadow roots
  and leaves out closed overlays, so one call could return the tags that are present.
- On Browserless the same idea is one tree walk that buckets components by Wrapper type, instead of one walk per
  type: on a grid page, about the cost of one empty-type query there (2 ms) instead of 40.
- The Wrapper's own naming getters (`withHeaderTitle` and `getHeaderTitle()` on a custom Wrapper) can't be batched.
  They run per component, as today.

## Selenium

- The estimate of the first pass, made without Selenium, was **250 to 600 ms per action** on a small page. It
  reasoned that the Selenium adapter makes the same calls as the Playwright one (one `executeScript` per query,
  one batched `facts` script per type, one layout script, one WebDriver command per `isVisible`, `isEnabled` or
  `getProperty`) and scaled the cloud Playwright view by 1.0 to 2.3 times, from earlier controlled comparisons
  (`docs/research/selenium-vs-playwright-for-vaadin.md`, B5).
- **Measured:** 212 ms on a small page, 240 ms at the median, 543 ms at p90. The range held, at its bottom end.
- **The ratio did not.** Against Playwright on the same machine and Chrome, a Selenium script call costs about 3
  times as much (2.8 ms against 0.9 ms for a type query), a per-component read about 4 times (18 ms against
  4.8 ms), and a whole view 4 times. The estimate came out right because this laptop is about 4 times faster per
  Playwright view than the cloud host the estimate was scaled from.
- What makes Selenium's view expensive is the per-component reads (39 %): with a cheaper view that drops only
  Reach, lookups, Templates and empty types, it would still cost 137 ms. Batching the reads matters more on
  Selenium than on any other tool.

## Gaps and caveats

- **Views change timing.** About 0.5 s of browser reads after each action (two Selenium views in this harness)
  made `FailureMessagesTest.anAssertionTimeoutListsTheValuesSeenWhileWaiting` fail on Selenium: 3 of 3 with the
  harness, 0 of 3 without. On Playwright, two views of 60 ms each left it passing in all 6 runs here; in the cloud,
  with views of 255 ms, it failed with the harness. The test expects its check to have seen a short "Saving…"
  state. A View Diff taken synchronously after every action can hide transient states from the test's own checks.
  This matters for the timing proposal's `came and went` label, and it argues for a view that costs tens of
  milliseconds, not hundreds.
- **Failures unrelated to the harness:** the three `MenuBarOverflowTest` tests (`onAPhoneTheLastItemsOverflow`,
  `aFoldedItemIsNotClickedOnTheMenuBar`, `aFoldedItemIsClickedThroughTheOverflowMenuWhenTheTestSaysSo`) failed on
  Playwright and Selenium in all 12 runs, with the harness on and off: at 375 px only "Print" moved into the
  overflow menu, not "Share". They pass on Browserless. This was not looked into further.
- Order effects showed up: the second view of a pair ran 25 to 35 % faster on Playwright, 10 to 15 % on Selenium.
- The harness views ran inside `run.steps().unrecorded(..)`, as `describe()` does. They add no User Steps and no
  round trips to the step counts, but the time is real.
- Only page views (`ofPage`) were measured, not `ofScope`.
