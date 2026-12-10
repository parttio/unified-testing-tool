---
section: New
---
- **The Review Session** ([#1046](https://github.com/parttio/unified-testing-tool/issues/1046)): the Review Server
  layers each job's evidence over the run it started from, which it never writes to, and records each job and the
  working tree it ran on in `target/unified-review/session/session.json`. A test's result is its latest job's, with
  its history in words, `failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to
  ProfileViewTest.java`; a pass with nothing changed is called flaky, and a failure a fix caused is named. A restarted
  review carries on ([guide](../guide/reports-and-failures.md#the-review-server)).
