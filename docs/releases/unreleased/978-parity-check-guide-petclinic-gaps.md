---
section: New
---
- **The Parity Check guide fills what the PetClinic migration had to guess**
  ([#978](https://github.com/parttio/unified-testing-tool/issues/978)): [The Parity
  Check](../guide/parity-check.md) now shows the suite added first to a Vaadin 8 pom (Spring Boot 2.7, the Vaadin 8
  BOM), keeps the suite out of a plain `mvn test` in its profile template (`-Pparity-flow -Dparity` runs it, with
  Playwright as the migrated side's default, as in the CI example), says why `parity-vaadin8` needs explicit
  `selenium-*` entries once the pom imports the Vaadin 25 BOM, and turns the migrated application's development tools
  off when it runs in development mode. A new section maps what the type table doesn't: captioned and HTML Labels,
  `@Title`, the UI's error handler, tray notifications, `setHeightByRows`, `setComponentError`, `setDateFormat`, and
  Navigator view parameters (`owner/6`) to wildcard routes. The `write-unified-ui-tests` skill follows.
