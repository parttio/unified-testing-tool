---
section: Fixed
---
- **A click on a side nav item without a path bubbles to its ancestors' click listeners**
  ([#1177](https://github.com/parttio/unified-testing-tool/issues/1177)): `UnifiedSideNavItem.click()` on an item
  that only expands fired no click on any Testing Tool. Browserless toggled the item without a click, and a browser
  clicked the item's toggle button, whose click the web component stops. Now the click bubbles to a click listener
  on the item or around it, such as a layout around the side nav, and then the item expands or collapses, as when a
  user clicks the item. `expand()` and `collapse()` still click the toggle button, and no listener hears that click
  ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md)).
