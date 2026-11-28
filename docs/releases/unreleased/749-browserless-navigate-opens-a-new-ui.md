---
section: Changed behaviour
---
- **`navigate(..)` opens a new UI on Browserless** ([#749](https://github.com/parttio/unified-testing-tool/issues/749)):
  `page.navigate(..)` opened the view within the current UI on Browserless, so what that UI held, such as a dialog
  Flow attached to the UI, was still there on the next view, while Playwright and Selenium load the address anew. It
  now opens a new UI in the same Vaadin session, as a browser does: the signed-in user and the session's attributes
  stay, and a `@PreserveOnRefresh` view navigated to its own path keeps its instance, as for `reload()`. A migrated
  Browserless test that relied on UI state surviving `UI.getCurrent().navigate(..)` follows a link instead
  (`UnifiedLink.click()`), which stays in the UI ([spec](../spec/03-navigation.md)).
