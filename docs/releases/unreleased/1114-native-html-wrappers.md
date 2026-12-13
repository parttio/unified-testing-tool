---
section: New
---
- **Wrappers for native HTML buttons, headings and lists** ([#1114](https://github.com/parttio/unified-testing-tool/issues/1114), [ADR 0043](../adr/0043-the-unified-report-is-tested-with-the-unified-api-from-a-module-of-its-own.md)):
  `UnifiedNativeButton` is a plain `<button>`, such as Flow's `NativeButton`, listed in the Findable View and read
  as "button" in the User Steps; `UnifiedHeading` is `<h1>` to `<h6>`, with `withLevel(..)`; `UnifiedList` (`<ol>`,
  `<ul>`) is a Scope for its `UnifiedListItem`s (`<li>`). On every Testing Tool
  ([components](../guide/components.md#buttons-and-menus)).
