---
section: Changed behaviour
---
- **Dramafinder 2.2.5** ([#886](https://github.com/parttio/unified-testing-tool/issues/886)): `unified-test-bom`
  manages Dramafinder 2.2.5 (was 2.2.4). On Playwright, the batched view's lookups run the CSS selector of the
  Dramafinder query `find` runs (`ElementQuery.cssSelector()`), and its path is read with
  `RouteNavigation.relativePath(..)` ([parttio/dramafinder#349](https://github.com/parttio/dramafinder/issues/349)):
  the adapter's copies of both are gone. A Dramafinder type looked up with a placeholder now runs in that one script
  too. Nothing else changes in what the tests see. A project's own Dramafinder code left behind the Escape Hatch gets
  2.2.5's changes: `setValue` leaves the field, `TimePickerElement.setValue(String)` types and presses Enter,
  `ComboBoxElement.selectItem` fails when the server rejects the item, and the combo box overlays close after a
  selection ([release notes](https://github.com/parttio/dramafinder/blob/master/docs/release-notes/2.2.5.md)).
