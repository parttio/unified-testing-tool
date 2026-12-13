---
section: New
---
- **Look inside a link** ([#1134](https://github.com/parttio/unified-testing-tool/issues/1134)): `UnifiedLink` is a
  Scope, as `UnifiedList` and `UnifiedSection` are, so a test finds the parts of a link made of parts, such as a menu
  item's count: `menuItem.find(UnifiedSpan.class).withClassName("count")`. The User Steps name the link, and the
  Findable View offers a lookup through the link for a part that two links share. On every Testing Tool
  ([components](../guide/components.md#links)).
