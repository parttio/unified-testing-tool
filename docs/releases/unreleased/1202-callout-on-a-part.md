---
section: New
---
- **Product Video callouts on a part of a component** ([#1202](https://github.com/parttio/unified-testing-tool/issues/1202)):
  `video.annotate(chart, c -> c.getByText("Wind production"), "Wind, hour by hour")` outlines one item of a chart's
  legend, where a callout could only outline the whole chart. The part is picked with a Playwright `Locator`, only
  while the page is recorded, so the test still runs on every Testing Tool.
