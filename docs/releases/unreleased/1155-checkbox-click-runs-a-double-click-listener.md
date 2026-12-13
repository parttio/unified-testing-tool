---
section: Known limitations
---
- **A click on a checkbox, switch or radio button on Browserless still runs its double-click listener**
  ([#1155](https://github.com/parttio/unified-testing-tool/issues/1155)): their click is Browserless's own, which
  toggles them and fires a `ClickEvent` past Flow's click-count filters. In a browser, a single click runs only
  `addSingleClickListener`
  ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md)).
