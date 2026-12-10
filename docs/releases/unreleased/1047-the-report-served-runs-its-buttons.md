---
section: New
---
- **The Unified Report, served by the Review Server, runs its buttons**
  ([#1047](https://github.com/parttio/unified-testing-tool/issues/1047)): opened from `mvn unified:review` or
  `./gradlew unifiedReview`, a problem's Record a video, Replay, Apply the suggested change, Recheck now and Recheck
  everything run as jobs, each showing its progress and its result on the page. A recorded video plays in See it, a
  Replay is held live there, and a recheck that passes after a change turns the problem green under "fixed in this
  session"; a pass with nothing changed is marked flaky. The server also applies a patch on a click, after
  `git apply --check`, and never commits. Opened from disk, each button still shows its line, and the page says how
  to start the server ([guide](../guide/reports-and-failures.md#the-review-server)).
