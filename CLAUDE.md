# unified-testing-tool

## Agent skills

### Issue tracker

Issues are tracked in this repo's GitHub Issues (`parttio/unified-testing-tool`). See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.

## Review before a pull request

Before you open a pull request, have a subagent with fresh context review the branch's diff against `main`. Give it the diff command, the issue or what was asked, and [`REVIEW.md`](REVIEW.md), not your own conclusions. The `code-review` skill, which `implement` runs, counts as this review when its subagents get `REVIEW.md` too; `REVIEW.md`'s rules on what to report win. Fix or answer each finding, then say in the pull request's Evidence what the review found.

## Undo line in a pull request

Start every pull request's description with one line that says how easily merging it can be undone, and why in a few words of your own. It goes above the Summary, and replaces the `pr` skill's **Door** line; Blast Radius stays.

- **Easy**, such as `🟢 Easy to undo: internal code only`: reverting the pull request puts everything back, even after a release.
- **Hard**, such as `🔴 Hard to undo: changes the public API`: after a release, a revert would break tests people have written or files they keep, or the change does something a revert can't take back, such as publishing or deleting. Look for a changed or added part of the Unified API, the adapter SPI, a `vaadin.testing.*` setting or a report's file format, and for behaviour that makes people edit their tests.

When a pull request has both, it is 🔴.
