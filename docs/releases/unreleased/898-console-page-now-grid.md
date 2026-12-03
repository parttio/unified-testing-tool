---
section: New
---
- **Unified Console: Page now is a grid with filters** ([#898](https://github.com/parttio/unified-testing-tool/issues/898)):
  the console page's **Page now** tab lists the page's components in a grid, read from the Findable View after
  every step, with no Refresh: kind (indented under the component it is in), name, state and lookup. Filter by
  text over kind, name and state, by kind, and to **Interactive only**; `N of M components` counts what is shown.
  The held step's target's row is highlighted. Click a row to put its lookup in `find`. The new `describe rows` command
  answers the view as rows; `describe` and the Findable View in failure messages are unchanged
  ([Replay](../guide/replay.md#what-a-person-sees)).
