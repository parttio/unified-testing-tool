---
section: New
---
- **Parity Check: the `aria-label` hint** ([#957](https://github.com/parttio/unified-testing-tool/issues/957)):
  on the Vaadin 8 Testing Tool, a User Step whose lookup matched a nameless control by a stand-in name records where
  the name came from in `user-steps.json`, as the optional `nameFrom` (`alt`, `tooltip` or `nameMap`;
  [ADR 0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md)). A failure on the
  migrated app only whose `withAccessibleName` lookup found none, where the Vaadin 8 run's step at the same index
  and with the same text records `nameFrom`, now gets the hint to give the control an `aria-label` with the old
  tooltip's text (or image's alt text, or Name Map name) as a Migration Constraint
  ([Parity Check](../guide/reports-and-failures.md#parity-check)).
