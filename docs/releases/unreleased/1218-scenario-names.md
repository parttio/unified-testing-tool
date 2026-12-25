---
section: Fixed
---
- **Scenarios whose names differ only in special characters**
  ([#1218](https://github.com/parttio/unified-testing-tool/pull/1218)): with `UnifiedTest`, `Price < 100` and
  `Price > 100` are two tests in the reports; the second was reported as a second run of the first, `Price-100[2]`.
  The evidence directory of a name with anything but words and single spaces now ends with a hash.
