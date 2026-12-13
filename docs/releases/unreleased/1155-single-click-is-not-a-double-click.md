---
section: Fixed
---
- **A click on Browserless runs no double-click listener**
  ([#1155](https://github.com/parttio/unified-testing-tool/issues/1155)): `click()` on Browserless fires a DOM `click`
  with the data a browser sends, after the component's tester checks it is usable, so a single click runs
  `addSingleClickListener` and not `addDoubleClickListener`, as in a browser. Browserless's own click ran both, and a
  component with no tester of its own ran neither. A listener added with `getElement().addEventListener("click", ..)`
  now runs on a component with a tester too. A tester whose click does more keeps it: an Anchor navigates, a
  Checkbox toggles ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md)).
