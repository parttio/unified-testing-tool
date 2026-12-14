---
section: Fixed
---
- **A click on Browserless bubbles to its ancestors' click listeners**
  ([#1168](https://github.com/parttio/unified-testing-tool/issues/1168)): `click()` on Browserless fires its DOM
  `click` on the component, then on each of its ancestors, as a browser does and as `doubleClick()` already did. A
  click listener on a layout or a card now runs when a test clicks a word or a button inside it; a listener on the
  component and one on an ancestor each run once, and a Composite's listener runs once too, where a
  double-click or a key press ran it twice. A click on a link fires the same bubbling click before it
  navigates ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md)).
