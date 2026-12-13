---
section: New
---
- **Where a component is** ([#1136](https://github.com/parttio/unified-testing-tool/issues/1136)): every Wrapper has
  the checks `assertThat(wrapper).isBefore(other)`, which reads `see paragraph … before list …` and works on every
  Testing Tool, and `isPlacedAt(other, left, top, width, height)`, a box at fractions of another's, such as a box drawn over
  a picture, which reads `see span … at left 25%, top 50%, 50% × 25% of video` and needs a browser. `UnifiedElement`
  has `getBox()`, where it is drawn, in CSS pixels, and `isBefore(..)`
  ([ADR 0049](../adr/0049-where-a-component-is-its-order-on-every-testing-tool-its-box-in-a-browser.md)).
