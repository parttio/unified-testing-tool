---
status: accepted
---

# The Unified Report is one app: a To do list in words, in one shell, where each thing has one name and one look

The guided report (#1043, ADR 0039, ADR 0040) gave a run's report a home page of problems and a coach for each problem. The coach works. The rest is hard to follow for a person who opens it for the first time. A review of every page of every report, including a Replay's, runs compared, the served report and the console page, found four causes:

- **The home page is a code to decode.** It shows numbered, coloured pins on tiles grouped by view, so the order to fix them in reads 1, 3, then 2, and the person has to hunt for the next number.
- **Going from the coach to a test's page loses the person.**
  - The page opens with its side panel closed, so nothing says which test it is.
  - Its "← Problems" goes to the home page, not back to the coach.
  - Its *To fix* can open the coach on another test.
- **The same thing has many names and looks, and different things share one.**
  - A test's steps are shown in six styles, and there are two video players.
  - *The page when it failed* is a list of components in the coach and a screenshot on the test page.
  - A problem is called *Problem*, *To fix*, *Later*, *To look at* or *Needs a look*, and a test is called *test* or *scenario*.
  - The counts disagree: 28 tests in one place, 26 in another.
- **Nothing says where you are or what a word means.**
  - The top bar always says *Unified UI Tests*.
  - A Replay's report and a recheck's report have no way back.
  - About twenty terms are never explained: User Step, Findable View, Step Target, Replay, Later, and more.

We decide that **the Unified Report is one app**:
- **one shell on every page:** a top bar naming the run in words, a main menu, a breadcrumb and help;
- **a home page that is a To do list:** To-dos in the order to do them, each a sentence, with one button on the next;
- **one name and one look for each thing,** shared by a To-do's page (the coach) and a test's page.

Decided after an audit of every page and a clickable prototype.

## Decisions

- **One shell, on every page of every report.** That covers a run's own report, served or from disk, runs compared, a Replay's report and a recheck job's report.
  - **The top bar** names the run in words, for example `Playwright run · 3 Dec 17:25 · commit f8cbcb2 · 25 of 28 tests passed, 1 failed, 2 skipped`.
  - **The main menu** is a rail on the left, where each item says what it counts: **To do** (`3 left`), **All tests** (`28 tests`), **Videos**, **Compare**, then **Help** at the bottom.
    - Compare shows only when the run has something to compare.
    - Below about 50rem the rail folds into a drawer.
    - A rail, not top tabs, because it keeps a count in words beside each item and room for the items to come, and it leaves the top bar for the run.
  - **A breadcrumb** under the top bar says where you are and the way back, for example `To do › 1. Fix a failing test › Test details`, with `← Back to the to-do`.
  - **Back goes where you came from**, never to the home page by default.
  - **The Experimental notice** is part of the shell, so it is on every page.
  - **A Replay's report** is in the same shell. Its breadcrumb starts at the run it replayed, and the run's report links to it once the Replay ends.
  - **A recheck job's report** is in the same shell too, with its breadcrumb back to the to-do.
- **The home page is the To do list.**
  - **A sentence says what the run found,** for example `1 test fails and 2 tests may not check what they should. 3 things to do, in this order.`
  - **A progress line** follows: `0 of 3 done in this session`.
  - **Then the To-dos, in order.** Each is a full-width row: its number in plain grey, the To-do as a sentence (`Fix a failing test`, `Make a test check something`, `Name 2 buttons`), its kind as a word, the test and the view in words, and one line of why. The next To-do has **Start**; the others have **Open**.
  - **Below the To-dos:**
    - *Done in this session*, with the To-dos fixed while served;
    - *Later*, folded, with the tests that end without a check;
    - *Changed in this PR*, as a filter of the To-dos, when there is a base;
    - *See where they are in the app*, the map of views, as a page of its own and no longer the home page.
  - **No number or colour stands alone.** Every badge says what it counts in words, or goes, and a To-do's kind is a word as well as a colour.
- **To-do replaces problem, and test replaces scenario, in everything a person reads.** That covers the report, `summary.md`, the CI log and the guide.
  - A **To-do** is what the run asks a person to do, in the order to do it: fix a failing test, make a test check what its step changed, name the Unnamed Controls, make a test end the same on two Testing Tools, keep a component at a Viewport.
  - **Its kinds are named in words:** *Failing test*, *Proves nothing*, *Unnamed controls*, *Differs on another Testing Tool*, *Lost at a Viewport*.
  - **`summary.json` says `todos`, not `problems`.** `session.json` and `/api/review` do the same, and so does the page's hash: `#todo=2&stage=1`, with an old `#problem=` still opening its To-do. `problems` was never released (#1049), so it is renamed, not kept beside, and an AI Agent reads the word the person reads (ADR 0039).
  - *Scenario* stays a word of the code and of Spec Scenario. A person reads *test*.
- **A To-do's page and a test's page are two views of the same test, built from the same parts.**
  - **The To-do's page** is the coach: the four stages, *Understand ▸ See it ▸ Fix ▸ Recheck*, kept as they are. It always shows the test the person came from, and links to the test's page with *Open the full test details*.
  - **The test's page** opens with its side panel open. A line names the To-dos the test is in, each with *Continue this to-do*.
  - **Both pages use one component for each part:**
    - the steps list;
    - the video player;
    - *The page at step N: screenshot*;
    - *What the test could find at step N*, the Findable View;
    - *What step N changed*;
    - the failure.
  - **One part, one name, the same on both pages.** No name is used for two different parts.
  - **The test's page keeps what only it has:** every step's evidence, logs, network requests and files.
  - **Served, its actions are the coach's:** *Replay before this step* starts a Replay, as it does in the coach, and doesn't only copy a line.
- **Help on the page, in plain words.**
  - **Each page opens with one line** saying what it is for and what to do next.
  - **A term of the glossary is underlined** where the report uses it, and shows its definition on hover or focus.
  - **Help in the main menu** opens a panel with *How to use this report* in four lines, the glossary, and a link to the guide.
  - **The definitions are in one place.** The report's glossary is a file the report ships, written in plain words for its readers. A test fails when the report uses a term that has no entry, so the definitions under the terms and those in the Help panel can't drift apart.
  - **No guided tour.** A first-time tour is skipped and then gone. A line on every page stays.
- **`summary.md` says the same in the same order:** the sentence, then the To-dos in order, each with a link to its To-do's page (`report.html#todo=N`). The CI log prints the report's link on every run, not only when videos were recorded.

## Considered Options

- **A dashboard home page** (prototype B): cards for the tests, the To-dos, those done in this session and those changed in this PR, then a *Next* card, then the To-dos. The cards repeat what the top bar and the list already say, and a dashboard is read, while a list is worked through.
- **Keeping the home page of tiles by view**, with a legend for the pins. The order to fix them in would still be split across tiles. The map stays, as a page of its own.
- **A main menu as tabs along the top.** It leaves less room for counts in words and for the items to come (Compare, Replays). It would also take the top bar, which names the run.
- **Keeping *problem*, or calling it a *task*.** A failing test is a problem. A test that proves nothing, or two unnamed buttons, is something to do. *To-do* names all of them and says that the person acts on it. *Task* is taken: a User Task is a heading over User Steps on the same test page.
- **Merging the test's page into the coach as a fifth stage.** A test belongs to several To-dos, or to none, and its page is how *All tests* and *Videos* open it.
- **A guided tour on the first visit.** See above.

## Consequences

- **This is a large rename.** It covers `summary.json`, `session.json`, `/api/review`, the page's hashes, `summary.md`, the guide, spec 12 and 14, ADR 0040's amendments and the glossary. All of it is unreleased, so no reader of a released format breaks.
- **One shell for every report** means a Replay's report and a recheck's report leave the old list pages behind. The old lists stay only for a report written before this change, which has no To-dos; it opens in the shell on its tests.
- **The work is split into tickets:**
  - the shell, the main menu and the breadcrumb;
  - the To do home page;
  - the rename to To-do and test;
  - the shared parts of a To-do's page and a test's page;
  - Help and the report's glossary;
  - a Replay's and a recheck's report in the shell;
  - `summary.md` and the CI log.
