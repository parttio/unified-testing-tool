---
section: Faster
---
- **Vaadin 8 Testing Tool: tooltip names without hovering** ([#966](https://github.com/parttio/unified-testing-tool/issues/966)):
  a nameless control's tooltip, its stand-in name ([ADR 0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md)),
  is read in one script for every nameless candidate of a lookup, without moving the pointer or waiting for Vaadin 8 to
  open it: finding an icon-only button among five by its tooltip takes milliseconds, not about 2.5 s a button. A
  field's error message is read the same way. The Findable View now lists tooltip names too, saying `name from its
  tooltip` ([Parity Check](../guide/parity-check.md#the-name-map)).
