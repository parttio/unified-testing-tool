---
section: New
---
- **The Parity Check on a real application** ([#965](https://github.com/parttio/unified-testing-tool/issues/965)):
  CI runs the Parity Check of Spring PetClinic, migrated from Vaadin 8 to Vaadin 25: its suite on the Vaadin 8
  application, then on the migrated one on Playwright and Selenium, with every scenario passing on both apps. [The
  Parity Check](../guide/parity-check.md#a-real-application-petclinic) guide gains a section on it: what PetClinic
  needed, and how a suite runs against applications that share data (no test order, no reset, names unique to the
  run, seed data checked by content rather than by count).
