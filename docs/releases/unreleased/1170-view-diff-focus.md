---
section: Fixed
---
- **A View Diff sees focus move**
  ([#1170](https://github.com/parttio/unified-testing-tool/issues/1170)): the view a View Diff compares reads which
  component has focus, as `hasFocus()` reads it, on every Testing Tool. A click whose listener focuses a field is now
  a View Change, `~ text field “Note”: not focused → focused`, read by the `hasFocus()` after it, and a `focus()` states
  the focus it puts, as a `fill` states its value: neither reads Changed nothing, nor the `hasFocus()` after it
  Misplaced. Focus on the component an action acts on, which a click puts there in Playwright but not in Selenium, is
  no View Change, and `describe()` doesn't print focus
  ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md),
  [View Diffs](../spec/12-readable-tests.md#view-diffs)).
