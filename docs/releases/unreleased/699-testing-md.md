---
section: New
---
- **`TESTING.md` for a project's own test rules** ([#699](https://github.com/parttio/unified-testing-tool/issues/699)):
  the `write-unified-ui-tests` skill now reads the project's `TESTING.md`, next to the `AGENTS.md` that points to
  it, before anything else; its rules (base class, test users, naming, how the tests run) add to the skill and win
  where the two differ. `AddUnifiedTestingSkill` never writes the file, but when it is there the pointer section
  links it, and a later run adds or drops that line as the file appears or goes
  ([guide](../guide/for-agents.md#your-projects-rules), [spec](../spec/12-readable-tests.md#the-agent-skill)).
