---
status: accepted
---

# A reviewed Behaviour Spec in User Step words is the source of truth for generated tests

Generating a regression suite from an existing application only helps if a person decides what the application *should* do, and if the suite then keeps matching that decision. Otherwise the suite approves today's behaviour, bugs included, and decays like a hand-written one. We decide that a team reviews and signs off a **Behaviour Spec**, written in the same sentences the reports print, and that it stays the source of truth after the tests are generated: tests are checked against it, never regenerated over. Decided in [What spec does a team review and sign off before tests are generated?](https://github.com/parttio/unified-testing-tool/issues/823), on the map [Generated UI regression tests](https://github.com/parttio/unified-testing-tool/issues/819).

## Decisions

- **Markdown in the application's repository**, one file per view (for example `src/test/spec/users.md`), changed and signed off through ordinary pull requests.
- **A Spec Scenario** is one entry and becomes one Unified UI Test:
  - a sentence heading with a stable id, such as `## The admin saves a user's new email {#users.save-email}`;
  - a short header: `Actor:` (the role), `Opens:` (where it starts), `Data:` (free text);
  - its User Steps, in the exact words the Unified API prints, optionally grouped under User Task headings.

  "Flow" stays a word to avoid.
- **Rules and negative paths** (permissions, required fields, validation messages) are Spec Scenarios too, so there is one format, one generator and one coverage count.
- **Sign-off is explicit.** A draft from discovery carries markers: `[source only]`, `[seen only]`, and `[observed: confirm]` on each check taken from what the application did. A merged spec has none, and a check enforces it. Whether an outcome is correct is a person's call.
- **A spec checker** in the build reports every line it can't read back into a Wrapper and an action, and says why. The grammar it reads is part of the code writer ([Prototype: one code writer from User Steps to a Unified UI Test](https://github.com/parttio/unified-testing-tool/issues/824)).
- **Each generated test carries its scenario's id** (`@SpecScenario("users.save-email")`). The id survives a rename of the sentence, and it is the stable name a parity check pairs on.
- **Spec Drift is reported, never rewritten.** When a test's recorded User Steps differ from its Spec Scenario, the run summary shows the diff in a "Spec drift" section. It is report-only by default; failing on it is a kind in [Fail by a setting](https://github.com/parttio/unified-testing-tool/issues/721). A hand-edited test is never overwritten by regeneration.
- **Test data stays manual.** The `Data:` line is free text; the generated test turns it into a named User Task or Backend Step that a person or an AI Agent fills in once.

## Considered options

- **Generate once, then the tests are the truth.** Rejected: the spec would decay, and nothing would show a change in expected behaviour.
- **Gherkin.** Rejected for the reasons in `docs/research/bdd-for-unified-ui-tests.md`, and because User Step sentences are what reviewers already read in reports and failures, so spec, test and report say the same thing.
- **Committed User Steps snapshots** (dropped in the 2026-11-27 ranking because snapshots invite blind updates). The Behaviour Spec differs: its expected steps are written and reviewed by people, not refreshed from a run.
