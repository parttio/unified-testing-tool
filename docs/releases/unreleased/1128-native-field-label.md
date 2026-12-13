---
section: Changed behaviour
---
- **A native form field's `<label>` is its label** ([#1128](https://github.com/parttio/unified-testing-tool/issues/1128), [ADR 0050](../adr/0050-a-native-input-and-a-video-are-wrappers-of-their-own.md)):
  `withLabel(..)` and the Findable View read the `<label>`s around a plain `<input>`, `<select>` or `<textarea>`, or
  `for` its id, on every Testing Tool, after the field's `label` property and its FormLayout item's label.
