---
section: New
---
- **Hover and double-click** ([#1137](https://github.com/parttio/unified-testing-tool/issues/1137)): every Wrapper,
  and the Unified Element, has `hover()` and `doubleClick()`, User Steps that read `hover span “simmer”` and
  `double-click heading “Lentil soup”`. A browser moves a real pointer, so `:hover` applies and a double-click is a
  user's gesture, enough for a page to enter full screen. Browserless fires the events a pointer would at the
  application's listeners: `mouseover` and `mouseenter`, with `mouseout` and `mouseleave` on the component hovered
  before, and two clicks and a `dblclick`, so `addDoubleClickListener` runs
  ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md)).
