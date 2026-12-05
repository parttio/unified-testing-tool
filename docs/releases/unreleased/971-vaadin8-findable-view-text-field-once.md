---
section: Fixed
---
- **Vaadin 8 Testing Tool: a text field listed once** ([#971](https://github.com/parttio/unified-testing-tool/issues/971)):
  the Findable View and the View Diffs list a Vaadin 8 `TextField` once, as a text field, not also as an email,
  number, integer and decimal field. A widget that several Wrapper types find ([ADR 0031](../adr/0031-the-vaadin-8-testing-tool-supports-a-declared-subset-mapped-many-to-one.md))
  is listed under the first of them only.
