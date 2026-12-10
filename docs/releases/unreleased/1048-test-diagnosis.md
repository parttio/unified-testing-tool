---
section: New
---
- **Ask your AI Agent for a Test Diagnosis from the served Unified Report**
  ([#1048](https://github.com/parttio/unified-testing-tool/issues/1048)): where the run offers no decision, Fix writes
  a request, `target/unified-review/requests/<n>.md`, and gives one line to paste into the AI Agent session you
  already have open. Its answer, a JSON file in `target/unified-review/diagnoses/`, shows on the page as soon as it is
  written, marked as the AI Agent's: the cause, the files read, a question, and options, an option's patch applied
  only on your click. An answer not in the format shows as text, and a file the AI Agent changed shows with its diff.
  The new `diagnose-unified-ui-tests` skill, written by `AddTestDiagnosisSkill` on every migration, tells an AI Agent
  how to answer; the server never starts one ([guide](../guide/reports-and-failures.md#a-test-diagnosis)).
