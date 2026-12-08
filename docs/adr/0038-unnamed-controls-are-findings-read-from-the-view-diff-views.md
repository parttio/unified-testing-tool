---
status: accepted
---

# Unnamed controls are Findings, read from the views View Diffs already take

The Findable View prints a field, button or dialog that has no label, text or accessible name as `(no name)`, `(no name; placeholder …)`, `(no name; test id …)` or `(no name; id …)`: a control that users of a screen reader can't name either. Nothing reports those lines, so a project that tests only on Browserless has no accessibility check at all, and axe runs only in a browser. We decide that an **Unnamed Control** is a Finding, reported under the User Step where it was first seen, on every Testing Tool, in the Findable View's words, read from the views View Diffs already take (ADR 0027). `assertThat(page).hasNoUnnamedComponents()` checks the page now, and `vaadin.testing.findings.unnamed=fail` fails a passing test that has one (ADR 0037) (#722).

## Decisions

- **Unnamed means what the Findable View says `no name` for.** A component of a kind that should have a name: a field or button, named by its label or text, and a dialog, named by its header (#942). It has none when nothing but a placeholder, a test id or an id identifies it. A field named only by its placeholder counts: the placeholder vanishes once the user types, and axe's rules treat it the same way. Hidden components don't count, since no user reaches them. On the Vaadin 8 Testing Tool a stand-in name (a tooltip, an image's alt text or the Name Map, ADR 0034) counts as a name: a Parity Check is not an accessibility check of the legacy application.
- **Read from the View Diff views, at no extra cost.** Each view before an action, and the one when the test method returns, already reads every component's name, placeholder, test id and id in one round trip. The Unnamed Controls are taken from it. With `vaadin.testing.view-diffs=off` no view is taken and nothing is reported; the run summary says Unnamed Controls were not looked for. Taking a view only for this would cost a round trip per action in a browser.
- **Reported once per test, under the step that first showed it.** The view before action N+1 shows the page after action N, so a control first seen there goes under action N, and one in the first view goes under the User Step before it. A control is the same one across views by the View Diff's identity (UI id and Flow node id, else kind and lookup). A page with one unnamed icon button reports it once, not under every step.
- **The same words everywhere.** The line is the Findable View's, after `⚠ unnamed:`, such as `⚠ unnamed: button (no name; test id “close”)`, with the masking of the rest of the reports. It is shown under its step in `user-steps.txt`, in the step's `unnamed` array in `user-steps.json`, in amber under the step in `report.html`, and in a run summary section, *Unnamed controls*, which lists each scenario with its distinct ones.
- **`assertThat(page).hasNoUnnamedComponents()`** is a check User Step, `see no unnamed components`. It takes a view of its own, so it works with View Diffs off, and on every Testing Tool. Like other checks it retries until the timeout, and its failure lists the Unnamed Controls in the Findable View's words.
- **Failing is `vaadin.testing.findings.unnamed=fail`**, the kind ADR 0037 reserved. It fails a passing test that reported an Unnamed Control, when it closes, with a failure that lists them and names the setting. A test that expects one can't be exempted one by one; the setting stays `report` until the application names its controls.

## Considered Options

- **A view of its own after every step, even with View Diffs off**: reports with any settings, but costs a round trip per action in a browser for exactly the runs that turned the views off to save time.
- **Every step it is seen, as Layout Findings are**: each step's list is complete, but a page with one unnamed button repeats it under every step, and the reader learns nothing new after the first.
- **A placeholder counts as a name**: fewer lines, but a field labelled only by its placeholder loses its name as soon as it has a value, and that is the case most worth reporting.
- **axe's naming rules in a browser**: more rules, in a browser only. It is a separate, later candidate on the roadmap; this one needs none and runs on Browserless.
