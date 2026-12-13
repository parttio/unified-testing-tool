---
section: Fixed
---
- **Decorations are no Unnamed Controls** ([#1132](https://github.com/parttio/unified-testing-tool/issues/1132)):
  an element hidden from screen readers (`aria-hidden="true"`, or inside such an element), or one inside a button or
  link that has a name, such as a button's icon or marker, no longer reads `(no name)` in the Findable View, is no
  longer reported as `⚠ unnamed:` under a User Step, and no longer fails `hasNoUnnamedComponents()` or
  `vaadin.testing.findings.unnamed=fail`. On every Testing Tool but the Vaadin 8 one
  ([ADR 0038](../adr/0038-unnamed-controls-are-findings-read-from-the-view-diff-views.md)).
