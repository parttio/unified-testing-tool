---
section: New
---
- **The Review Server on Gradle** ([#1052](https://github.com/parttio/unified-testing-tool/issues/1052)): the new
  Gradle plugin `org.vaadin.addons.unified` adds `./gradlew unifiedReview`, which reviews a project's last run, or a
  CI run with `-Dunified.from=<run URL, zip or directory>`, as `mvn unified:review` does, running the run's Gradle
  lines with the project's `gradlew`. It also forwards `-Dvaadin.testing.*` to the tests, so the `build.gradle`
  snippet isn't needed, and a failed Gradle run in CI prints the task's line
  ([guide](../guide/reports-and-failures.md#the-review-server)).
