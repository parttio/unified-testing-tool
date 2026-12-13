---
status: accepted
---

# View Diffs: one cheap view per action, keyed by Flow node id, on by default

A test that passes can still miss what its actions did: a save that changed a total nobody checks, a click that changed nothing while the assertions after it pass anyway. We decide that every action User Step records its **View Diff**, the **View Changes** between the Findable View before it and before the next action. Each action gets an **Assertion Status** from which View Changes a later assertion reads, and a failure says what the last action changed. It is on by default on every Testing Tool, and it reports without ever failing a test. Decided on the map [View Diffs](https://github.com/parttio/unified-testing-tool/issues/795) (#796, #797, #798, #799, #800, #801, #802, #807, #813, #814, #815).

## Decisions

- **One cheap view per action, taken just before the next action User Step**, after the assertions in between, and once when the test method returns. The view before action N+1 is the view after action N, so the View Diff of N compares the two.
  - A view taken right after the action would delay the next assertion. On Selenium, that made an assertion miss a short "Saving…" state in 3 of 3 runs.
  - No quiet-period wait. A late change, such as a push update, belongs to the action before it.
  - A change that appears and vanishes between two actions is not seen. This is a stated limitation, not labelled.
  - A failed scenario takes no view after the failure.
- **The view is batched, not `describe()`.** It reads kind, name and state for each component, without Reach, lookups or the Templates line, in one script per page on browsers.
  - Estimated cost per action: about 0.3 ms on Browserless, 5–10 ms on Playwright and 20–35 ms on Selenium. The full view measured 0.8, 60 and 240 ms (M3 Pro, `research/findable-view-cost`).
  - Lookups are computed only for lines that need one, such as suggestions.
  _Amended 2026-12-06 by "View Diff doesn't see changes inside a Template" (#943): the view also reads inside each Template a User Step acted in, from the view before that step on, as `describe()` on the Template lists it. Without this, an action inside a Template read as Changed nothing and the assertion after it as Misplaced. A test that acts in no Template pays nothing; one that does pays the Testing Tool's lookups inside each such Template, outside the page's one round trip (a few round trips per Template in a browser, read in the JVM on Browserless). Reading every Template on the page was rejected: a page can hold many, such as one per grid row, and listing them costs a round trip per view even on pages no step enters. What is inside a Template is compared only when both views read it, so the first step in it reports no `+` for everything inside. A Template whose lookup matches several when a view is read is not read in that view, like one whose reading throws, rather than read as empty, which listed everything inside as removed (#1001). A component in the Template's light DOM, such as what the view slots into it, is compared once, as the page's. A suggested assertion enters the Template: `assertThat(page.findTemplate(OrdersPanel.class).find(UnifiedButton.class).withId("apply")).isEnabled()`. A Step Target named by its id, the portable lookup inside a Template (ADR 0012), is resolved by that id where a browser reads a name the server doesn't know._
  _Amended 2026-12-09 in [#1014](https://github.com/parttio/unified-testing-tool/issues/1014) and [#1000](https://github.com/parttio/unified-testing-tool/issues/1000): a Template whose lookup matches several is read where that lookup last singled one out, while that element is still one of the matches, told by its Flow state node, since a browser's element found earlier may now be another (one more facts read per such Template per view); otherwise the View Diff lists it as not read, `? orders panel: not read (2 match)`, and its action isn't Changed nothing. Saying it alone was rejected: a second panel of a class is a common reason for the lookup to match several, and the change in the first is what the test acted on. Reading every Template stays off by default, for the cost above; `vaadin.testing.view-diffs.templates=all` turns it on for a test someone looks into, capped at 10 Templates no step acted in per view._
  _Amended 2026-12-13 in [#1162](https://github.com/parttio/unified-testing-tool/issues/1162): the view also reads each plain container a User Step named, a `UnifiedContainer` or plain HTML Wrapper that is a step's Step Target or its scope, from the view after that step on: whether its lookup finds it, whether it is shown, and the text a user sees in it, as `innerText` has it (Browserless reads its server-side elements without the hidden ones' text, through the optional `ShownText` of the SPI). Without it, an action whose only effect is text appearing or showing in a `div` or `p` the Findable View doesn't list, such as an answer a live panel adds, read as Changed nothing, and the assertion after it on that container, or inside it, as Misplaced. Its line says only the words that changed, `~ container (class name “g-live”): text adds “Card declined”`; the same words in two of them, one inside the other, are the inner one's line. A check or read whose Step Target is the container, or names it as its scope, reads it; it gets no `suggest:`. Only the 5 named last are read, a few round trips each outside the page's one, so a test that names none pays nothing; a lookup that matches several is not read in that view. Listing every plain `div` was rejected: a page has hundreds, mostly layout, and the view would cost every test. Reading the containers the next assertion names, as the ticket suggested, was rejected too: the view before the action is taken before that assertion runs, so the change could not be compared; a container is named once, before the action, by the checks and actions that use it as a scope, as in the cases that showed the gap._
- **Same model as the Findable View, made richer.** It adds `invalid` with its error message, read-only, required, the values of select, combo box, radio group, list box, time picker and multi-select, the selected tab, and `opened`. `describe()` prints these too, so the two never disagree.
  _Amended 2026-12-13 in [#1135](https://github.com/parttio/unified-testing-tool/issues/1135): it also reads the states a page marks with ARIA, `pressed`, `selected`, `expanded` and `current` (with `aria-current`'s value, `current page`, `current step`), as the accessibility tree has them, and lists plain HTML whose role is `tooltip`, `alert` or `status`. Without them, a click that only picked a video chapter or moved the selected step read as Changed nothing, and the assertion after it on what it changed as Misplaced. Each Testing Tool reads them with the rest of the state, in the same round trip: in a browser from the element's attributes, on Browserless from the server-side element's, so a state only a page script sets is not seen there. They are read on plain HTML, a custom element and a Vaadin button, but not on another Vaadin component, which sets them itself for a state the view already reads of it (a tab's selected tab, a drawer toggle's drawer), and only in a browser. `aria-checked` and `aria-disabled` are left out: a checkbox's and a field's own states already say them. A changed ARIA state gets no `suggest:`, as no assertion reads it; `withAttribute("aria-pressed", "true")` asserts it. A component without a Flow node, such as a report's plain HTML, is still matched by its lookup and then its name, so a tooltip that gets its text as it shows reads as one vanishing and one appearing._
- **Identity: `(UI id, Flow state-node id)`**, read in the facts round trip.
  - The same key with a new description is a `~` change. A rename is `~`, not `-` and `+`.
  - Lines without a node fall back to matching on kind and lookup, then on kind and name.
  - Lookup text is not a key, because renames change it. Playwright's positional locators give no identity at all (#804).
- **What counts as a View Change:**
  - `+` appeared, `-` vanished, `~` changed, one line per component.
  - A container that appears or vanishes is one line with a count.
  - A path change is one line, and the new view is not listed.
  - Becoming hidden is a `~`.
  - A Template is one line. _(Amended by #943: inside a Template a User Step acted in, one line per component, as above.)_
  - Clocks and counters are ordinary changes.
  - Left out: Reach, which differs by Testing Tool and is covered by Layout Findings, and a notification vanishing, whose timed close a test can't tell from `close()`.
- **Grid rows are compared one by one** by data key (#807).
  - At most 5 row lines per grid, then the summary line.
  - Selection, sort and columns are one grid line each, and rows are labelled the way User Steps name them.
  - Only loaded rows are compared. Lazy grids differ between Testing Tools, and unreadable cells are skipped. No extra scrolling is done to close the gap.
- **Assertion Status per action.** An assertion reads a View Change when its Step Target is that component, or a component inside a changed container, or, for a vanished component, its last lookup. It reads it until the component changes again.
  - An action on a component reads its appearance. Getter reads count once they record their target.
  - `describe()`, Backend Steps and the escape hatch don't read anything.
  - The statuses are Asserted ✔, Partly asserted (amber), Not asserted (red) and Changed nothing (red), and each View Change no assertion reads is marked **No assertion**.
  - A **Misplaced Assertion** (amber) is one after a Not asserted action, on a component it didn't change.
  - Exempt: navigations, actions followed by a Backend Step, and failed scenarios.
  - **Red never fails a test.** Failing is Fail by a setting's job (#721), with the kinds `not-asserted`, `partly-asserted`, `misplaced-assertion` and `changed-nothing`.
- **Shown everywhere the steps are:**
  - `user-steps.txt`: under the action, capped at 10 lines. The change a step states itself is left out unless the application altered it.
  - `user-steps.json`: a `viewChanges` array whose `text` is the Unified Console's `changes`.
  - `report.html`: collapsed behind a count.
  - `summary.md`: only for scenarios the PR changed.
  - Each line with No assertion and each Misplaced Assertion gets a `suggest:` assertion, with the value as it was seen. It is never a secret, and is pasted by judgement, with no rewrite recipe.
- **`Changed by` in failures.** It comes right after `Found` and compares the view before the last completed action with the view the failure already takes. It says `nothing` when nothing changed, is capped at 5 lines, and is `failure.changedBy` in `user-steps.json`.
- **On by default everywhere**, with `vaadin.testing.view-diffs=on|off`. `off` takes no views at all, and Replay always turns it on. The Performance benchmark compares round trips with View Diffs on and off, so a pull request that makes the view expensive is caught.

## Considered Options

- **Two views per action**, one when the action settles and one before the next step, labelled `later` and `came and went`. Rejected: it doubles the cost and delays assertions, for transient changes worth less than either.
- **Diffing the text `describe()` prints.** Rejected: renames read as vanished plus appeared, and states a user sees change, such as `invalid`, weren't in it.
- **Off by default in browsers, like `layout-checks`.** Rejected: the Assertion Status and `Changed by` only exist if the views were taken during the run, and teams run their CI in a browser.
- **Grid summary only.** Rejected: in the prototype, row level printed lines after 30 of 117 actions, while summary only printed one, because saves and selections don't change the row count.
- **"Unchecked View Change" and "check on an unchanged component".** Rejected as names: the mirrored noun and adjective made the pair hard to read.
