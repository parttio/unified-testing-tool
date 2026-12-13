---
section: Fixed
---
- **A View Diff sees a change of pressed, selected, expanded or current state**
  ([#1135](https://github.com/parttio/unified-testing-tool/issues/1135)): the Findable View prints the states a page
  marks with ARIA, `(pressed)`, `(selected)`, `(expanded)` and `(current)`, or `(current page)` and `(current step)`
  with `aria-current`'s value, and lists plain HTML whose role is `tooltip`, `alert` or `status`. A click that only
  picks a chapter, moves the selected step or opens a tooltip is now a View Change, `~ button “Pay”: not pressed →
  pressed`, so it no longer reads Changed nothing, nor the assertion after it Misplaced. On every Testing Tool but the
  Vaadin 8 one; Browserless reads the attributes the server sets
  ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md),
  [Findable View](../spec/12-readable-tests.md#findable-view)).
