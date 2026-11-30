# What a Findable View costs per action, on each Testing Tool

Research for [#797](https://github.com/parttio/unified-testing-tool/issues/797), on the map
[#795](https://github.com/parttio/unified-testing-tool/issues/795) (View Diffs; origin
[#723](https://github.com/parttio/unified-testing-tool/issues/723)).

**Question:** on the demo's tests, how long does a Findable View (`FindableView.ofPage`) take after each action
User Step on Browserless, Playwright and Selenium; what share of a test's run time does that add; which parts are
expensive (per-Wrapper-type queries, naming reads, Reach); and could a cheaper view (no Reach, only the types
present) serve a View Diff?

Measured 2026-11-30 on branch `research/findable-view-cost`, based on `origin/main` at `6a2c4e8`. Paths are
relative to the repo root; `api/…` stands for `unified-test-api/src/main/java/com/vaadin/testing/unified/…`.

## Answer in short

- **Playwright: about 255 ms per action** (median over 785 views in 360 tests; p90 481 ms, up to 935 ms). It is
  roughly **194 ms fixed plus 15 ms per listed component**. A page of 20 or more components (the grid views) costs
  a median of 647 ms.
- **Browserless: about 2 ms per action on a small page, but 150 ms on a large one** (median 1.8 ms, p90 10 ms over
  697 views; pages with 20 or more components have a median of 154 ms and a maximum of 442 ms). Browserless is
  cheap only while the component tree is small: every Wrapper type is a walk of the whole tree.
- **Selenium could not be run here** (see [Gaps](#gaps-and-caveats)). **Estimate, not measured:** the Selenium
  view makes the same round trips as the Playwright one, about 60. At 1.0 to 2.3 times Playwright's cost per round
  trip, that is roughly **250 to 600 ms per action** on a small page.
- **Share of a test's run time**, with one view after every action:
  - Playwright: a median test (2 actions, 0.91 s) gets **+55 %** slower. The whole suite gets **+59 %** slower
    (369 s of tests, +219 s of views).
  - Browserless: a median test gets **+18 %** slower. The suite gets **+50 %** slower, almost all of it from the
    grid tests.
  - Point 1 of the timing proposal (#723) adds a second view per action, which roughly doubles these numbers.
- **What is expensive (Playwright)**: looking for Wrapper types that aren't on the page. Every view runs about 28
  queries that find nothing (4 ms each, **37 %** of the view) and the 20 queries for clickable plain HTML (**23 %**).
  Reading each found component's state costs about 11 ms a component (**25 %**). These state reads are the naming
  and state reads: `isVisible`, `isEnabled`, `value`, and the Wrapper's own getters. **Reach costs about 5 ms
  (2 %)**: it is one script. Lookups, Templates and the header together cost about 6 %.
- **A cheaper view can serve a View Diff, but leaving out Reach saves little.** The saving comes from querying
  only the types that are present and batching the reads:
  - Leaving out Reach, lookups and Templates, and skipping the types that aren't there, gives a median of
    114 ms on Playwright (measured phases, minus those parts).
  - A single "which tags are present" script (one round trip, about 4 ms), with each component's state read in
    the facts script that already runs once per type, would bring the view to about **20 to 40 ms** (estimate).
    That is two round trips per present type, plus one.
- **A side effect showed up:** taking views after each action changes timing-sensitive tests. On Playwright,
  `FailureMessagesTest.anAssertionTimeoutListsTheValuesSeenWhileWaiting` failed every time the harness was on and
  passed every time it was off. The views delayed the next check past a short "Saving…" state, so the check no
  longer saw it.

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
- Runs, all in `unified-test-demo`, with the default suite (Performance Pairs and launched-only tests excluded):
  - `mvn test -Dfv.profile=<csv> -DargLine=-Dfv.profile=<csv>` on Browserless;
  - the same, with `-Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.executable=/usr/bin/google-chrome`,
    on Playwright;
  - Browserless again with the harness off, as a cross-check: the suite took 76 s off and 96 s on.
- Share of test time: for each test, the time of the harness's two views is subtracted from Surefire's test time.
  The full view's time is then divided by what is left. The first view in a JVM is dropped as warm-up.
- Raw data: [`findable-view-cost/browserless.csv`](findable-view-cost/browserless.csv) and
  [`findable-view-cost/playwright.csv`](findable-view-cost/playwright.csv). Analysis:
  `scripts/research/findable-view-cost-analyze.py <csv> <surefire-reports dir> skip`.
  - CSV columns: tool, test, action number, lines, components, full ns, view-without-Reach ns. Then a count and ns
    for each phase: EMPTY_QUERY, FOUND_QUERY, FACTS, READS, CLICKABLE, LOOKUPS, REACH, APART, TEMPLATES, HEADER.
    The last column is the empty-query ns of the second view.

**Machine:** a cloud container with 4 vCPUs (Intel Xeon at 2.10 GHz) and 15 GB of RAM. Google Chrome for Testing
158.0.8127.36, headless, on the same host as the Spring Boot app. Vaadin 25.3.5, JDK 21. There was one run per
tool and no ABBA rounds, so the numbers are good to about ±20 %, not to the millisecond. A developer laptop is
likely faster per round trip, and a CI runner similar or slower.

## Results

### Per view, per action

| | Browserless | Playwright | Selenium (estimate) |
|---|---|---|---|
| Views measured | 697 (298 tests) | 785 (336 tests) | none |
| Median | 1.8 ms | 255 ms | ~250–600 ms |
| p90 | 10 ms | 481 ms | |
| Max | 442 ms | 935 ms | |
| Pages with ≤ 5 components, median | 1.3 ms | 233 ms | |
| Pages with ≥ 20 components, median | 154 ms | 647 ms | |
| Linear fit | | 194 ms + 15.4 ms per component | |
| Components listed, median (mean) | 5 (9.5) | 4 (6.8) | |

The component counts differ between the tools partly because each tool skips different demo tests (81 skipped
on Browserless, 36 on Playwright). This was not looked into further.

### Where the time goes (share of the summed full-view time)

| Phase | Browserless | Playwright | Playwright per call |
|---|---|---|---|
| Wrapper-type queries that found nothing (~28 per view) | **48 %** | **37 %** | 4.0 ms |
| Wrapper-type queries that found something (~3 per view) | 6 % | 3.5 % | 3.4 ms |
| Facts script (one per found type) | 1.6 % | 3.7 % | 3.6 ms |
| Reads of each component (visibility, enabled, value, naming getters) | 1.2 % | **25 %** | ~11 ms per component |
| Clickable plain HTML (10 types × 2 queries, plus role/tabindex reads) | **33 %** | **23 %** | 6.8 ms per type |
| Unique lookups (in memory) | 0.4 % | 0.0 % | |
| Reach (one layout script) | – (no browser) | **1.9 %** | 5.6 ms, p90 9 ms |
| Lookups for components that aren't unique on their own (extra queries) | 6.6 % | 3.0 % | |
| Templates (one script) | 1.4 % | 1.5 % | 4.4 ms |
| Header (current path, Viewport) | 0.0 % | 0.7 % | 2.0 ms |

- **Playwright**: a view is about 60 round trips at roughly 4 ms each. 48 of them are fixed: 28 empty-type
  queries and 20 clickable plain HTML queries. Each listed component adds about three or four more.
- **Browserless**: there are no round trips, but each type query walks the whole component tree. On a grid page
  of 64 components an empty-type query costs about 5 ms instead of 0.25 ms. A view there is 100 to 440 ms, half
  of it in queries for types that aren't on the page.

### Share of test run time

| | Browserless | Playwright |
|---|---|---|
| Test time without views, median | 27 ms | 910 ms |
| Actions per test, median (mean) | 2 (2.2) | 2 (2.2) |
| One view per action adds, median test | +18 % | +55 % |
| p90 test | +103 % | +112 % |
| Whole suite | +50 % (19 s → +9.6 s) | +59 % (369 s → +219 s) |
| With Reach left out, whole suite | +46 % | +52 % |

Two views per action (point 1 of the timing proposal) would double the added share, unless the second one is much
cheaper.

### Reach is not what costs

- On Playwright, Reach is one call of the layout script: a median of 4.9 ms and 1.9 % of the view.
- The view taken without Reach was 38 ms faster at the median. Most of that difference is not Reach: the views
  without Reach always ran second, right after the full view. The browser had settled by then, and even their
  empty-type queries were 13 ms faster (98 ms against 111 ms).
- Leaving Reach out of a View Diff (proposal point 5) is right for what the diff means, but saves about 5 ms.

### What a cheaper view could cost (estimate)

A View Diff compares kind, name and state (#795). It needs neither lookups, nor Reach, nor the Templates line.
From the measured phases:

| Variant | Playwright median | Browserless median |
|---|---|---|
| Full view (today) | 255 ms | 1.8 ms |
| No Reach, no lookups, no Templates, and no queries for types that aren't on the page | 114 ms | 0.9 ms |
| As above, plus clickable plain HTML found by one script and component state read in the batched facts script (not built) | ~20–40 ms | ~1 ms; large pages a few ms |

- The last row assumes two round trips per type that is present (its query, then its facts with visibility,
  enabled and value) and one presence script, at about 4 ms each.
- The presence script does not exist yet. The query script (`BrowserQueries.FIND`) already pierces shadow roots
  and leaves out closed overlays, so one call could return the tags that are present.
- On Browserless the same idea is one tree walk that buckets components by Wrapper type, instead of one walk per
  type.
- The Wrapper's own naming getters (`withHeaderTitle` and `getHeaderTitle()` on a custom Wrapper) can't be batched.
  They run per component, as today.

## Selenium (not measured)

- Selenium could not run in this container:
  - The only ChromeDriver installed (147) doesn't support the installed Chrome (158). Selenium Manager's download
    host is blocked by the network policy, and a driver fetched by hand was not allowed to run.
  - The repo also notes that Selenium round-trip counts need the TestBench licence
    (`docs/guide/performance-benchmark.md`).
- **Estimate from the code:** the Selenium adapter makes the same calls as the Playwright one:
  - one `executeScript` per query (`SeleniumSession.find` → `candidates(..)`, one round trip);
  - one batched `facts` script per type;
  - one layout script;
  - one WebDriver command per `isVisible`, `isEnabled` or `getProperty`.

  So a view is about the same 60 commands.
- Earlier controlled comparisons put Unified tests on Selenium at 0.99 to 2.35 times their Playwright time
  (`docs/research/selenium-vs-playwright-for-vaadin.md`, B5). Comparing the committed round-trip counts
  (`unified-test-demo/perf/round-trips/`) with the B5 timings, from `smallForm` to `longForm`, gives a slope of
  about 9 ms per Selenium command against about 7 ms per Playwright call. That slope includes the server's work.
- Hence **about 250 to 600 ms per action** on a small page, and correspondingly more per component. This is not a
  measurement.

## Gaps and caveats

- **Selenium was not measured** (above). The estimate should be checked where the licence and a matching
  ChromeDriver are available. A `-Dfv.profile` run of the demo on that tool is enough.
- **Views change timing.** About 0.5 s of browser reads after each action (two views in this harness) made
  `FailureMessagesTest.anAssertionTimeoutListsTheValuesSeenWhileWaiting` fail on Playwright: 1 of 1 with the
  harness, 0 of 1 without. The test expects its check to have seen a short "Saving…" state. A View Diff taken
  synchronously after every action can hide transient states from the test's own checks. This matters for the
  timing proposal's `came and went` label, and it argues for a view that costs tens of milliseconds, not
  hundreds.
- **One run per tool**, on a shared cloud host: there are no confidence intervals. Order effects showed up (the
  second view of a pair ran about 10 % faster).
- The harness views ran inside `run.steps().unrecorded(..)`, as `describe()` does. They add no User Steps and no
  round trips to the step counts, but the time is real.
- Only page views (`ofPage`) were measured, not `ofScope`.
