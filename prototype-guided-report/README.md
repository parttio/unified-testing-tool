# PROTOTYPE: a guided report, throwaway

The question: the Unified Report (ADR 0039) shows everything a run left behind, and it reads as a pile of data.
What would a page look like that **guides** a developer: says what's wrong in words, puts the important things
first, gets the missing evidence when it's needed (steps → page structure → video → live Replay), and shows
progress as fixes are rechecked and turn green?

Three structurally different variants, one file, switched with the bar at the bottom (← →) or `#briefing`,
`#coach`, `#board`:

- **A, Briefing**: a reading column. The headline is the finding ("3 tests fail. Start with …"), then problems
  grouped as Fix what fails / Tests that may prove nothing / Accessibility / Later. Today's grid is folded away at
  the bottom. A problem opens as a page: where you are, what happened, what we have to go on, the fix, recheck.
- **B, Coach**: one problem at a time, in four stages: Understand → See it → Fix → Recheck, with the queue beside.
- **C, Board**: progress first. One card per *cause* (not per test) in To fix / Looking into / Fixed; failing tests
  per run in the top bar; a card opens a side sheet with tabs, the Video and Live tabs offering to record or replay.

The run is made up, modelled on the demo's tests. Buttons that run tests are simulated; in a real page they need
a local process to run them (like the Replay's endpoint), and opened from disk they would copy the command shown
under them. State is shared between variants; `reset` starts over.

Open `index.html` in a browser. Not for main: fold the chosen design into an issue, then drop this folder.

## Round 2: text without an AI Agent, diagnostics that bring a decision

Every explanation is written from the run's own data (marked *from the run*). When the run can say what to
change, the page offers it as a decision for the person (the E-mail label: fix the tests, or fix the view?).
When it can't (the declined card, the star rating), **Run a diagnostic** asks an AI Agent to read the code and
the evidence; it changes nothing, and comes back with a finding marked *AI Agent* and a decision to make.

## Round 3: one coach for one test, three new home pages

`round3.html`. Feedback on round 2: keep B's coach for a problem; in *See it*, show the steps, the page and the
video plainly, with the failing step itself (not only its number) at a glance and in the video's chapters; one
test at a time, no list of the other problems beside it. On the home page, no "looking into" column, fixed problems
tucked away, and something less dull than a list. Three homes, switched with the bar (`#upnext`, `#mosaic`,
`#views`), all opening the same coach:

1. **Up next**: one "Start here" card with its failing step, then the rest in order.
2. **Mosaic**: one square per test; a problem's squares turn green when it's fixed and rechecked.
3. **Your views**: problems pinned to the application view they happen in.
