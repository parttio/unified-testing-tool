---
section: Fixed
---
- **A click bubbles to its ancestors' click listeners on Browserless, and from a side nav item without a path everywhere**
  ([#1168](https://github.com/parttio/unified-testing-tool/issues/1168)): `click()` on Browserless fires its DOM
  `click` on the component, then on each of its ancestors, as a browser does and as `doubleClick()` already did. A
  click listener on a layout or a card now runs when a test clicks a word or a button inside it; a listener on the
  component and one on an ancestor each run once, and a Composite's listener runs once too, where a
  double-click or a key press ran it twice. A click on a link fires the same bubbling click before it
  navigates. A click on a side nav item without a path fires it too, on every Testing Tool, before the item expands
  or collapses ([#1177](https://github.com/parttio/unified-testing-tool/issues/1177)): a browser clicked the item's
  toggle button, whose click the web component stops; `expand()` and `collapse()` still click it
  ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md)).
