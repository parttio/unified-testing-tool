---
section: Changed behaviour
---
- **The `write-unified-ui-tests` skill reads View Diffs** ([#834](https://github.com/parttio/unified-testing-tool/issues/834)):
  after a test passes, the agent handles each action that is not `✔` in `user-steps.txt`: it pastes the `suggest:`
  lines of the View Changes the scenario is about and leaves the rest, fixes or reports a `✗ Changed nothing`, and
  moves or replaces a `⚠ Misplaced assertion`; it reads `Changed by` in a failure, and flags all three when it
  reviews a test. The guide's [What each action changed](../guide/reports-and-failures.md#what-each-action-changed)
  says what to do with each status, what View Diffs cost and what they don't see, with the demo's real output.
