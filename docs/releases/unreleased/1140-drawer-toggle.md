---
section: New
---
- **A Wrapper for the drawer toggle** ([#1140](https://github.com/parttio/unified-testing-tool/issues/1140), [ADR 0043](../adr/0043-the-unified-report-is-tested-with-the-unified-api-from-a-module-of-its-own.md)):
  `page.find(UnifiedDrawerToggle.class)` finds an AppLayout's `DrawerToggle`, so a test checks that it is shown,
  named and reached with the keyboard, and presses it. It is named "Toggle navigation panel", the web component's
  name, unless the application gives it an `aria-label`; a click, or Enter or Space pressed on it, opens or closes the
  drawer, on Browserless too. It reads as "drawer toggle" in the User Steps and is listed in the Findable View. On
  every Testing Tool ([components](../guide/components.md#app-layout)).
