---
section: Fixed
---
- **A multi-select combo box's selection reads in the order the user picked it on Browserless too** ([#839](https://github.com/parttio/unified-testing-tool/issues/839)): picking `Olives`, then `Cheese` made `getSelectedItems()` read `[Cheese, Olives]` on Browserless, in the items' order, as Browserless Test's `MultiSelectComboBoxTester.selectItem` sets it, and `[Olives, Cheese]` in a browser. Browserless now adds each pick after the items already selected, as a user's click does, so every Testing Tool reads `[Olives, Cheese]`, the chips' order; failure messages and the Findable View (`= “Olives, Cheese”`) show the same order ([12. Readable tests](../spec/12-readable-tests.md#findable-view)).
