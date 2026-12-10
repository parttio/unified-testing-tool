---
section: New
---
- **Review a CI run in your checkout** ([#1045](https://github.com/parttio/unified-testing-tool/issues/1045)): a failed
  run on GitHub Actions prints `mvn org.vaadin.addons:unified-test-maven-plugin:<version>:review -Dunified.from=<the
  run's URL>`. Run at the project's root, it downloads the run's evidence (with `gh`, or `GITHUB_TOKEN`), finds the
  module that ran, warns when your commit isn't CI's, and serves the run with the Review Server, whose rechecks run on
  your code. `-Dunified.from` also takes an artifact's zip or a directory
  ([guide](../guide/ci-setup.md#reviewing-a-ci-run-in-your-checkout)).
