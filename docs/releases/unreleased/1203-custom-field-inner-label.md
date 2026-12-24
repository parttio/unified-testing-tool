---
section: Changed behaviour
---
- **A custom field is found by the label of the field inside it**
  ([#1203](https://github.com/parttio/unified-testing-tool/issues/1203)): `withLabel(..)` and `withLabelContaining(..)`
  match a `CustomField` that has no label of its own, such as an add-on's `SuperDoubleField`, by the label of the one
  visible field inside it, on every Testing Tool. A custom field with its own label, or with several fields inside it,
  is found as before. A test changes only if it expected no match, or if a second custom field now has the same label.
