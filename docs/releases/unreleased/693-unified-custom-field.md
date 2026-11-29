---
section: New
---
- **Custom fields** ([#693](https://github.com/parttio/unified-testing-tool/issues/693)): `UnifiedCustomField` is an
  application's own `CustomField`. `withLabel(..)` matches the custom field's own label, and `find(..)` on it reaches
  the fields inside it: `page.find(UnifiedCustomField.class).withLabel("Date of report").find(UnifiedDatePicker.class).setValue(..)`.
  Setting a field inside it updates the custom field's value as a user's change does, on every Testing Tool. The
  Findable View lists a labelled custom field by its label, and a field looked up by a custom field's label fails
  naming that custom field. The Migration Recipes convert TestBench's and Dramafinder's `CustomFieldElement`, and
  TestBench calls inside a Dialog or a custom field now take their Unified names (`setDate(..)` → `setValue(..)`).
  See [Custom fields](../guide/components.md#custom-fields).
