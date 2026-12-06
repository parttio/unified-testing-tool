---
section: Fixed
---
- **`withText(..)` on Playwright matches what `getText()` reads** ([#283](https://github.com/parttio/unified-testing-tool/issues/283)):
  for a component Dramafinder supports (a button, a tab, a side nav item, a badge, …), Playwright's `withText(..)` and
  `withTextContaining(..)` left out the text of children in a named slot, such as a button's prefix or suffix, where
  `getText()` and every other Testing Tool keep it. They are now checked in the page against the component's text, as
  on Browserless and Selenium: `new Button("Save")` with a `Span("1.")` prefix is found by `withText("Save1.")`, not
  `withText("Save")`, on every Testing Tool. To find a button by its own text without its prefix or suffix, use
  `withAccessibleName("Save")` ([Finding components](../guide/finding-components.md#what-text-means)).
