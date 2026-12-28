# Benchmarking the Unified layer

For maintainers and contributors of the Unified API: how to check that a change doesn't make Unified UI Tests slower than the Direct Tests they replace. Spec: [13. Performance](../spec/13-performance.md), which has the scenarios, the method and the budget.

Two checks compare each **Performance Pair**, a Unified UI Test and a Direct Test of the same scenario, in `unified-test-demo`, package `demo.perf`:

- **Round trips per user action**, checked on every pull request that touches the API or an adapter. They are exact, so any increase fails. The share of the view that [View Diffs](../spec/12-readable-tests.md#view-diffs) take before every action is counted and checked apart: see [View Diffs' cost](#view-diffs-cost).
- **Time**, against a budget, run on request and once a week. Time on shared runners is noisy, so this check is never required. It also reports the View Diffs' time per view.

Both run through one script, `scripts/bench-unified.sh`, on one Testing Tool at a time. A third, informational run compares two Testing Tools with each other: see [Comparing two Testing Tools](#comparing-two-testing-tools).

## Running the checks locally

```
scripts/bench-unified.sh --tool browserless --counts     # round trips against the committed counts
scripts/bench-unified.sh --tool browserless --time       # time against the budget
```

| Option | What it does |
|---|---|
| `--tool browserless\|playwright\|selenium` | the Testing Tool; required |
| `--counts` | count the round trips per user action and compare them with the committed counts (the default) |
| `--update-counts` | count them 3 times (`--runs N`) and write them as the committed counts |
| `--time` | time each pair: 5 warm-up rounds (`--warmup N`), then 30 measured rounds (`--rounds N`) |
| `--compare FIRST,SECOND` | instead of `--tool`: time both tools in one JVM, see [below](#comparing-two-testing-tools) |
| `--browser PATH` | with `--compare`: the browser binary every side runs |
| `--scenario NAME` | only `smallForm`, `longForm`, `largeGrid` or `comboBox` |
| `--skip-build` | don't install the modules first; use it when they are installed |
| `-- ARGS` | extra Maven arguments, such as `-- -Dvaadin.testing.playwright.executable=/path/to/chromium` |

- **Exit code:** 0 when everything matches or passes, 1 when a count differs or a scenario fails the time budget, 2 when a test failed.
- **How long:** `--counts` runs the Performance Pairs with View Diffs on, then the Unified UI Test again with them off.
  - Browserless takes about a minute for the counts, mostly Maven and Spring Boot starting twice.
  - Playwright takes a few minutes for the counts, and 15 to 25 for the time.
  - Selenium needs the TestBench licence (`VAADIN_OFFLINE_KEY` or a local key).

The Performance Pairs themselves run like other tests: `mvn verify -Pperformance -Dvaadin.testing.tool=…` in `unified-test-demo`. The normal run leaves them out.

## Reading the round-trip check

The check prints a table. Only the counts that differ are shown first, and the full table is folded below them. In CI the table also goes to the job summary of the **Round trips** workflow.

```
| Test | User action | Counter | Committed | Measured | Result |
| `UnifiedPerfTest.smallForm:33` | `page.find(UnifiedButton.class).withText("Save").click();` | roundTrips | 2 | 3 | **more** (+1) |
```

- **Test:** the test class, method and source line that made the calls. A line in a loop adds up every pass.
- **Counter:** per Testing Tool.
  - Playwright: `calls`.
  - Selenium: `commands`.
  - Browserless: `lookups`, `walks` and `roundTrips`.
  - `waitPolls` rows, the waits whose number depends on timing, are listed but never checked.
  - A `view…` counter, such as `viewCalls` right after `calls`, is the share of the View Diffs' view in that user action. The counter without `view` is the round trips with View Diffs off. Only the Unified UI Test has `view…` rows. See [View Diffs' cost](#view-diffs-cost).
- **Result:**
  - **more**: the change adds round trips to that user action, and the check fails.
  - **fewer**: the change removes some. It fails too, so that the committed counts follow the improvement.
  - **new**: a user action that isn't in the committed counts, for example after a Performance Pair was edited. It fails until the counts are updated.

### When a count changes

| The change… | Do |
|---|---|
| removes round trips | run `--update-counts` on that tool and commit `unified-test-demo/perf/round-trips/<tool>.txt` in the same pull request |
| edits a Performance Pair (lines move) | the same: the counts are keyed by source line |
| adds round trips on purpose | edit the committed count by hand, and say why in the pull request; never let `--update-counts` raise it unnoticed |
| adds round trips by accident | fix the change |
| makes the View Diffs' view cost more (a `view…` count is **more**) | keep the view cheap (one view per action, [ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md)). When the view must read more, raise the `view…` count by hand and say why in the pull request. |

Selenium's counts can only be measured where the TestBench licence is. In a pull request, the failing **Round trips (selenium)** job's table gives the new count, `view…` rows included: copy it into `selenium.txt`.

## Reading the time benchmark

```
| Scenario | Direct (median) | Unified (median) | Ratio | 95 % interval | Extra per user action | Budget | Result |
| largeGrid | 5.1 ms | 9.5 ms | 1.839 | 1.676 to 1.918 | 4.4 ms | 1.745 | **warn** |
```

- **Ratio:** the median, over the measured rounds, of the Unified UI Test's time divided by the Direct Test's in the same round. Only the test body is timed.
- **95 % interval:** where the median ratio would land on another run, from a bootstrap.
- **Budget:** 1.10, or 1 + (2 ms × the scenario's user actions + 0.6 ms × its views) ÷ the Direct Test's median, whichever is larger. The views are the ones the [View Diffs](#view-diffs-cost) take, which the Direct Test has none of. Browserless's fast tests get the rule in milliseconds; the browsers' slower ones get the 10 %.
- **Result:**
  - **pass**: the median is within the budget.
  - **warn**: the median is over, but the interval still reaches below the budget. Run it again, or with more rounds.
  - **fail**: the whole interval is over the budget.

A second table gives the time of the View Diffs' view: see [View Diffs' cost](#view-diffs-cost).

The times are written to `unified-test-demo/target/benchmark/<tool>.csv`, one line per timed test body, and the tables to `<tool>.md`. In CI both are in the run's `benchmark-<tool>` artifact.

### Running it in CI

| How | When to use it |
|---|---|
| Add the label `benchmark` to a pull request | a change that could be slower. The benchmark runs when the label is added and on each push while it's there. |
| Actions → **Benchmark** → Run workflow | any branch, with a number of measured rounds |
| Nothing | it runs every Monday on `main`: the record over time |

Each Testing Tool has its own job, in parallel, of at most 45 minutes. A failing scenario fails that job, which is not a required check. Look at its table, and when the result holds on a second run, open an issue for the overhead.

## View Diffs' cost

[View Diffs](../spec/12-readable-tests.md#view-diffs) are on by default: the Unified UI Test takes a view of the page before every action, and one when the test method returns ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md)). Both checks measure that view apart, so a pull request that makes it more expensive shows up ([#833](https://github.com/parttio/unified-testing-tool/issues/833)).

**Round trips.** The round-trip check runs the Performance Pairs with View Diffs on, then the Unified UI Test again with `vaadin.testing.view-diffs=off`. Each counter is the count with View Diffs off, and the `view…` counter next to it is the view's share. Above the table, the check prints the view's share per scenario:

```
| Scenario | Counter | Without View Diffs | View Diffs' view | View's share |
| longForm | calls | 185 | 64 | 26 % |
| smallForm | calls | 21 | 8 | 28 % |
```

A `view…` count above the committed one fails like any other, for example a change that adds a query per Wrapper type to the view. The committed view counts per view:

| Page | Browserless | Playwright (`calls`) | Selenium (`commands`) |
|---|---|---|---|
| before the navigation (empty page) | 1 lookup, 1 walk, 1 round trip | 1 | 1 |
| small form (Profile) | 1 lookup, 1 walk, 1 round trip | 1 | 1 |
| long form, 30 fields | 1 lookup, 1 walk, 1 round trip | 1 | 1 |
| large grid, before the row click | 1 lookup, 1 walk, 1 round trip | 1 | 1 |
| combo box, before the pick | 1 lookup, 1 walk, 1 round trip | 1 | 1 |

On a browser the view is one call: one script reads the page's address, runs every Wrapper type's lookup and reads the facts of every match ([#872](https://github.com/parttio/unified-testing-tool/issues/872), [#880](https://github.com/parttio/unified-testing-tool/issues/880)). Until #880 the page's path was a second call. It costs more calls only on a page with a type the view reads through its elements, such as an open dialog, which is found again ([View Diffs](../spec/12-readable-tests.md#view-diffs), "Cost"). Before #872 it was a read of the path, one script asking which types are on the page, then two calls for each type found: 4 to 12 per view on these pages. On Browserless it is one walk of the component tree.

**Time.** The time benchmark runs the Unified UI Test with View Diffs off too, in the same rounds, and prints a second table:

```
| Scenario | Views | View Diffs on (median) | View Diffs off (median) | Per view | 95 % interval |
| longForm | 33 | 60.4 ms | 18.8 ms | 1.3 ms | 1.0 to 1.4 ms |
```

- **Views:** one before the navigation, one before each user action, and one when the test method returns.
- **Per view:** the median of the rounds' differences, on minus off, divided by the views.
- The time budget allows 0.6 ms per view, so a view that gets much slower on Browserless fails it. In a browser a view takes far longer than that, and the 10 % applies: there the round trips are the check. The time budget compares the Unified UI Test as users run it, with View Diffs on, with the Direct Test.

Time per view, the median with its 95 % interval, from one run of 30 rounds on a shared 4-vCPU container (2026-12-02, Playwright on Google Chrome):

| Scenario | Views | Browserless | Playwright | Selenium |
|---|---|---|---|---|
| smallForm | 5 | 0.4 ms (0.3 to 0.6) | 29.9 ms (11.7 to 40.4) | not measured yet |
| longForm | 33 | 1.3 ms (1.0 to 1.4) | 55.7 ms (49.3 to 59.0) | not measured yet |
| largeGrid | 3 | 0.3 ms (−0.1 to 0.9) | 22.5 ms (−48.7 to 63.2) | not measured yet |
| comboBox | 3 | 0.3 ms (0.1 to 0.7) | 8.5 ms (−33.0 to 28.9) | not measured yet |

The container was busy with other work, so the intervals are wide: on the scenarios with three views, the view is lost in the noise of a 2-second test. The long form gives the clearest number. There, on Playwright, the view took 40 % of the Unified UI Test's time (4.6 s with View Diffs on, 2.7 s off), enough to put the long form over its time budget. The weekly **Benchmark** run on `main` gives the record, Selenium's included.

With the view in one script ([#872](https://github.com/parttio/unified-testing-tool/issues/872)), the long form on Playwright, measured before and after on the same container in 15 rounds each (2026-12-02): **25.8 ms per view (22.6 to 31.8)**, down from 59.3 ms (50.4 to 73.2); the Unified UI Test takes 3.4 s with View Diffs on, 2.5 s off, and its ratio to the Direct Test went from 1.46 (fail) to 1.11 (warn, against a 1.10 budget). What is left is mostly the facts script reading the state of each of the 30 fields.

## Comparing two Testing Tools

The time benchmark compares a Unified UI Test with the Direct Test on **one** Testing Tool. Its jobs run on different runners, so their times can't be compared across tools. To compare the tools themselves, for example Playwright with Selenium ([#497](https://github.com/parttio/unified-testing-tool/issues/497)), run both in one JVM:

```
scripts/bench-unified.sh --compare playwright,selenium --browser "$(command -v google-chrome)"
```

- **What runs:** each round runs four test classes: the Unified UI Test and the Direct Test on each tool. They share one application server and one machine. The order of the tools alternates round by round (ABBA), and so does the order of the two tests on a tool.
- **`--browser`:** every side runs that binary. That covers both Unified adapters (`vaadin.testing.playwright.executable`, `vaadin.testing.selenium.executable`), `DramafinderPerfTest` and `TestBenchPerfTest`. Without it, each tool runs its own default browser, and the table says so.
- **What is timed:** the test body only, as in the time benchmark. The browser's launch is not included.
- **Result:** per scenario, two rows:
  - the Unified UI Test on both tools;
  - the Direct Tests, for example `DramafinderPerfTest` vs `TestBenchPerfTest`.

  Each row gives both medians, the median of the paired ratios SECOND ÷ FIRST and its 95 % interval. Above 1 means the second tool is slower. There is no budget and no verdict.
- **Output:** `unified-test-demo/target/benchmark/compare-FIRST-SECOND.csv` and `.md`. In CI the job summary has the table, and the `benchmark-compare` artifact has both files.

For example, from a short local run of `--compare browserless,playwright`:

```
| Scenario | Tests | browserless (median) | playwright (median) | playwright ÷ browserless | 95 % interval |
| longForm | Unified UI Test | 24.3 ms | 2400.5 ms | 99.675 | 91.603 to 145.563 |
| longForm | BrowserlessPerfTest vs DramafinderPerfTest | 23.8 ms | 2748.6 ms | 111.712 | 109.276 to 176.044 |
```

**Reading it:**
- The **Direct Tests** row compares the tools as their own users write tests.
- The **Unified UI Test** row also includes this repo's adapters, so it changes when an adapter gets faster.
- Selenium needs the TestBench licence.

**In CI:** the **Benchmark** workflow's job *Compare Playwright and Selenium* runs it on the runner's Google Chrome:
- every Monday;
- on request;
- on a pull request labelled `benchmark`.

It takes up to 60 minutes, and it is never a required check.

