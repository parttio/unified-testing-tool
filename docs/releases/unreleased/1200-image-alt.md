---
section: Fixed
---
- **An image is found by its alt text** ([#1200](https://github.com/parttio/unified-testing-tool/issues/1200)):
  `withAccessibleName("Liukuri")` finds `new Image("icons/icon.png", "Liukuri")` on every Testing Tool, where only
  `withAttribute("alt", ..)` did. The new `UnifiedImage` is the Wrapper of an `<img>`, and the Findable View lists the
  images that have a name, with the lookup that finds each; a decorative one (`alt=""`), or one that names the link or
  button around it, is left out ([components](../guide/components.md#image)).
