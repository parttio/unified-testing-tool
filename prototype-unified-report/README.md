# PROTOTYPE: Unified Report (#1030), throwaway

The question: what should one page look like that replaces `report.html`, `<name>.tree.html`, `walkthrough.html`,
`viewport-comparison.html` and the Replay's report? Three structurally different variants on one page, switched by
`?variant=A|B|C` or the bar at the bottom (← →):

- **A, Workbench**: three panes: scenarios, the selected scenario's User Steps, the selected step's evidence in tabs.
- **B, Document**: today's report, one scrolling page; a step opens its evidence in a drawer under it.
- **C, Review queue + player**: a queue of what needs looking at; the scenario plays step by step, the picture big.

All three read the same data and open from disk: no server, no CDN, no `fetch()`.

```bash
python3 prototype-unified-report/bundle.py <evidence dir> [<evidence dir to compare with> ...]
```

It writes `unified-report.html` and `unified-report-data.js` into the first directory and prints the page's URL.
Text evidence (trees, Findable Views, `network.txt`) goes into the data inline; screenshots and videos stay files.

Not for main: fold the chosen design into #1033, then drop this folder.

## Round 2: Vaadin components, overview and detail apart

Round 1 put the list, the steps and the evidence side by side, and it was hard to tell how the panels relate.
Round 2 builds three pages from real Vaadin 25 components (Aura theme), each with the run's overview and a
scenario's detail apart, and the steps always vertical:

1. **Dialog**: a grid of scenarios; a scenario opens in a large dialog, steps left, the page after the selected step right.
2. **Storyboard**: a scenario is a page of its own, why it failed first, then every step with its own picture.
3. **Focus**: an app shell; opening a scenario turns the side panel into its steps.

```bash
SKILL_DIR=<vaadin-aura-prototyping skill> prototype-unified-report/round2/rebuild.sh <playwright evidence dir> <browserless evidence dir>
```

## Round 3: round 2's variant 3, with variant 1's layout and the evidence in sections

Feedback on round 2: keep 3's navigation (the side panel becomes the scenario), 1's arrangement inside a scenario
(why it failed top left, the steps under it), drop 2, and make the scenario list searchable. Two versions differ only
in how a step's evidence shows: **A** as sections that open and close independently and stay open from step to
step, **B** as tabs, for comparison.

```bash
SKILL_DIR=<vaadin-aura-prototyping skill> prototype-unified-report/round3/rebuild.sh <playwright evidence dir> <browserless evidence dir>
```
