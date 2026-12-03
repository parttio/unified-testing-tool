---
section: New
---
- **Unified Console: the held step's card** ([#899](https://github.com/parttio/unified-testing-tool/issues/899)):
  on the console page, the held step's own Java code is editable, with a live `Found: 1 · button “Save”` line
  under it. **Run step** runs it as it stands, edited or not; with **Simulate** on, an action shows its four checks
  as badges and is spotlighted without being done, and an assertion shows expected and actual while the Replay
  stays held. **Did you mean** Near Misses swap into the code and simulate with one click. A **Page now** row, or a lookup in a Findable View, goes into
  the code in place of its lookup and is simulated; the `find` field is gone. An edit shows *edited,
  differs from the test* with **Copy line** and **Reset to the test's code**; `end` and `resume` ask first while
  an edit isn't copied. **Copy prompt** copies the step, its
  failures, its code and the page's Findable View as a prompt for an AI Agent. `find` also takes a step's code and
  runs its lookup
  ([Replay](../guide/replay.md#what-a-person-sees)).
