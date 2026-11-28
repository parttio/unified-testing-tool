---
section: Changed behaviour
---
- **A Wrapper's own text filters normalise whitespace** ([#707](https://github.com/parttio/unified-testing-tool/issues/707)):
  `withHeaderTitle(..)` and `hasHeaderTitle(..)` compared the raw header, so a dialog titled `" Edit  customer "`
  wasn't `withHeaderTitle("Edit customer")`, although text filters are documented to match with whitespace
  normalised. They now strip the text and read each run of whitespace as one space, as `withText(..)` does, on every
  Testing Tool. So do `UnifiedLogin.withTitle(..)` / `hasTitle(..)`, `withSummaryText(..)` / `hasSummaryText(..)`
  (whose text differed between the Testing Tools), a side nav's `withLabel(..)`, and `hasLabel(..)` on fields and
  checkboxes. On Browserless, `withLabel(..)` compared a field's label raw too. A failed lookup now suggests the
  text as the filter compares it. Getters (`getHeaderTitle()`, `getLabel()`) still return the text as the
  application set it, and values (`hasValue`) compare exactly ([spec](../spec/04-locating.md#filters)).
