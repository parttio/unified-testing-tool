# Do the Unified outputs reduce an agent's work? A pilot

Answers, in part, [Measure whether the Unified outputs reduce an agent's tokens and iterations](https://github.com/parttio/unified-testing-tool/issues/906). Throwaway research branch `research/agent-cost`, never merged. Measured 2026-12-05.

## Answer in short

- **Where there are Unified UI Tests to copy, the skill saves nothing.** With examples in reach, an agent with the `write-unified-ui-tests` skill cost about what one without it did: median 0.48 vs 0.44 USD, 10 vs 11 tool calls, 589K vs 568K input tokens. The agent copies the nearest example test.
- **Where there's nothing to copy, the skill saves about a fifth.** In a worktree with no Unified UI Test anywhere (an application adopting the API), the skill cut median cost from 0.67 to 0.54 USD (−19%), input tokens from 1,002K to 829K (−17%), tool calls from 17 to 15 and files read from 10 to 6.5. Without it the agent read the guide pages and API sources instead.
- **Examples save more than the skill does.** No examples and no skill: 0.67 USD. Examples, no skill: 0.44 USD (−34%).
- **Quality didn't move.** All 48 sessions wrote a test that passes on Browserless and Playwright and the style rules, with no Escape Hatch and an intent share of 39–42%. The six fixtures are too easy to separate the variants on quality. Harder fixtures are needed before "cheaper" can be weighed against "worse".
- **The writing evaluation as it was couldn't measure the skill.** The agent had about 170 Unified UI Tests to copy and the hand-written reference answers within reach. The pilot hides the reference answers in every variant.

## Set-up

- **Harness:** `scripts/eval-writing-skill.sh`, unchanged in what it scores: 6 prose fixtures on the demo, the test written by `claude -p` (`claude-opus-5-5`, pinned), then compiled and run on Browserless, Playwright and the style rules.
- **Added on this branch:**
  - `scripts/agent_cost.py` reads each session's `stream-json` log: tokens (cache reads included), cost, turns, tool calls, Maven test runs, files read (Read, or `cat`/`head`/`sed` in Bash) and wall-clock time.
  - `--no-skill` doesn't install the skill and deletes its source from the worktree.
  - `--no-examples` deletes every module's test sources except the demo's style test, its custom Wrappers and a test listener.
  - The reference answers are removed in every run.
  - `scripts/eval-agent-cost.sh` runs the four variants; `scripts/agent_cost_report.py` summarises them.
- **Runs:** 4 variants × 6 fixtures × 2 repeats = 48 sessions, about 1.5 hours.
- **Checked first:** the reference tests still compile and pass on Browserless and Playwright in the stripped worktree.

## Results

Medians, with the range, over the 12 sessions of each variant.

| Measure | no-examples | no-examples+skill | no-skill | with-skill |
|---|---|---|---|---|
| input tokens (incl. cache), median (range) | 1002K (544K–1528K) | 829K (650K–1431K) | 568K (338K–1033K) | 589K (353K–829K) |
| output tokens, median (range) | 5K (3K–7K) | 4K (3K–6K) | 3K (2K–5K) | 3K (2K–4K) |
| cost (USD), median (range) | 0.67 (0.49–0.82) | 0.54 (0.47–0.77) | 0.44 (0.30–0.63) | 0.48 (0.41–0.57) |
| tool calls, median (range) | 17 (9–27) | 15 (11–24) | 11 (8–16) | 10 (6–13) |
| test runs, median (range) | 3.50 (2–6) | 4 (3–6) | 3.50 (1–6) | 3 (2–7) |
| files read, median (range) | 10 (6–14) | 6.50 (3–10) | 6 (2–11) | 5 (3–7) |
| wall clock (s), median (range) | 63 (51–95) | 61 (52–89) | 56 (32–65) | 56 (46–74) |
| green: passes Browserless + Playwright + style rules | 12/12 | 12/12 | 12/12 | 12/12 |
| no Escape Hatch | 12/12 | 12/12 | 12/12 | 12/12 |
| intent share | 39% | 42% | 41% | 39% |
| looked for a skill (searched or read) | 7/12 | 12/12 | 7/12 | 12/12 |

### Per fixture: median tool calls · test runs

| Fixture | no-examples | no-examples+skill | no-skill | with-skill |
|---|---|---|---|---|
| ChangeEmailTest | 16 · 3 (2/2 green) | 15 · 4 (2/2 green) | 14 · 4 (2/2 green) | 10 · 4 (2/2 green) |
| CheckoutCitiesTest | 10 · 2 (2/2 green) | 14 · 4 (2/2 green) | 12 · 4 (2/2 green) | 11 · 6 (2/2 green) |
| EditUserFromGridTest | 17 · 4 (2/2 green) | 14 · 6 (2/2 green) | 12 · 4 (2/2 green) | 10 · 3 (2/2 green) |
| FilterUsersTest | 16 · 2 (2/2 green) | 13 · 4 (2/2 green) | 12 · 4 (2/2 green) | 10 · 3 (2/2 green) |
| RenamePersonTest | 17 · 4 (2/2 green) | 14 · 6 (2/2 green) | 9 · 2 (2/2 green) | 9 · 4 (2/2 green) |
| UnknownSizeTest | 22 · 4 (2/2 green) | 22 · 4 (2/2 green) | 10 · 4 (2/2 green) | 10 · 4 (2/2 green) |

**What the agents read without examples:**
- **With no skill:** the API reference (`api-reference.md`, 32 reads), the demo's views (25), the guide (getting started 22, structuring a scenario 14, style rules 13, for agents 12, grid 10) and the API sources (12).
- **With the skill:** the API reference (26), views (8) and API sources (8), and almost no guide pages.

**"Looked for a skill":**
- In the no-skill variants, 7 of 12 sessions searched for a `SKILL.md`; none found its text.
- In the skill variants, all 12 loaded it.

## What this doesn't answer yet

- **The Findable View, `describe()`, View Diffs and Assertion Status** weren't switched off. The fixtures are single-view, prose-to-test tasks where a passing test arrives in 2–4 test runs, so the feedback outputs barely come into play. They need a task that fails on its way to green, such as the petclinic spec or a "the application is wrong" fixture (Eval Round). `vaadin.testing.view-diffs=off` exists. There's no switch for the Findable View in a failure message yet.
- **Quality under pressure:** with every session green, cheaper can't be shown to cost quality.
- **The petclinic tasks** (drafting the spec, writing about 10 tests) would be sessions about 10× longer.
- **Two repeats per fixture,** one model. The ranges overlap: the with/without-examples gap is clear, and the skill's gap without examples is suggestive.
- **The docs are in the worktree** in every variant. A team's agent would find them on the site, or not at all.

## Reproduce

```
RUNS=2 scripts/eval-agent-cost.sh                       # → target/agent-cost/<timestamp>/runs.tsv
python3 scripts/agent_cost_report.py target/agent-cost/<timestamp>
```
