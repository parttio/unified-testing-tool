---
section: New settings
---
- **`vaadin.testing.view-diffs.templates=all`** ([#1000](https://github.com/parttio/unified-testing-tool/issues/1000)):
  View Diffs also read inside the page's Templates no User Step acted in, at most 10 per view, so a change only
  inside one, such as a status panel a click elsewhere updates, is a View Change. Off by default: each Template
  costs a few round trips per action in a browser
  ([configuration](../guide/configuration.md)).
