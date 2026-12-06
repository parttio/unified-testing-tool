---
section: Fixed
---
- **View Diffs see inside Templates** ([#943](https://github.com/parttio/unified-testing-tool/issues/943)): an
  action inside a LitTemplate, such as a fill that enables a button in it, no longer reads as Changed nothing, nor
  the assertion after it as a Misplaced Assertion. From the first User Step that acts inside a Template, each view
  also reads inside it and the Templates around it, as `describe()` on each lists them, and suggested assertions
  enter the Template (`page.findTemplate(OrdersPanel.class).find(..)`). A test that acts in no Template pays nothing
  more. A Template whose lookup matches several when a view is read, such as one a step adds beside it, is not read
  in that view, so nothing inside it is listed as removed
  ([#1001](https://github.com/parttio/unified-testing-tool/issues/1001),
  [ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md)).
