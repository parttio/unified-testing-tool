---
section: New
---
- **The Review Server** ([#1044](https://github.com/parttio/unified-testing-tool/issues/1044)): `mvn unified:review`,
  from the new `unified-test-maven-plugin`, serves a module's last run on `127.0.0.1` and runs the run's own build
  lines in the project, one at a time, each into its own directory: Recheck a test, record its video, Replay it at a
  step, apply a Did you mean, or recheck everything. Only the page with the server's token is answered
  ([guide](../guide/reports-and-failures.md#the-review-server)).
