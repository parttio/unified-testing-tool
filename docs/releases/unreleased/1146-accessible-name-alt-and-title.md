---
section: Changed behaviour
---
- **An image's alt, then the title, names a component** ([#1146](https://github.com/parttio/unified-testing-tool/issues/1146)):
  when nothing else names it, a link, button or other component named by its content takes its accessible name from
  the `alt` of the images inside it, and any element from its `title`, as browsers do. A screenshot link
  `<a title="Open the screenshot"><img alt="…"></a>` is found with `withAccessibleName(..)`, reads that name in the
  Findable View, and is no longer an Unnamed Control; nor is the box drawn inside it, now inside a named link. A name
  Dramafinder's read gives is never changed. On Playwright, Selenium and Browserless
  ([ADR 0016](../adr/0016-accessible-name-follows-the-browser.md)).
