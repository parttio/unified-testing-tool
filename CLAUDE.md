# unified-testing-tool

## Agent skills

### Issue tracker

Issues are tracked in this repo's GitHub Issues (`parttio/unified-testing-tool`). See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.

## Review before a pull request

Before you open a pull request, have a subagent with fresh context review the branch's diff against `main`. Give it the diff command, the issue and [`REVIEW.md`](REVIEW.md), not your own conclusions. Fix or answer each finding, then say in the pull request's Evidence what the review found.
