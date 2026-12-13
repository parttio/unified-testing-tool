# Unified Testing

One API for writing Vaadin Flow tests that can run on any of Vaadin's existing testing tools.

## Language

**Unified API**:
The single Java API that Vaadin Flow tests are written against, independent of which Testing Tool runs them.
_Avoid_: Testing tool, framework, facade

**Testing Tool**:
One of the existing tools a test written against the Unified API can run on: Dramafinder (Playwright), Browserless, or TestBench Selenium; and, for a Parity Check only, the Vaadin 8 Testing Tool.
_Avoid_: Engine, backend, driver, runner

**Test Runner**:
The framework that discovers and runs Unified UI Tests and reports their results, such as JUnit; separate from the Testing Tool that drives the application.
_Avoid_: Test framework, engine, Testing Tool

**AI Agent**:
An AI coding assistant, such as Claude Code or Copilot, working in the developer's project: it runs commands and reads their output, but sees no screen.
_Avoid_: Agent (alone), bot, AI, LLM

**Escape Hatch**:
A deliberate way out of the Unified API to call a specific Testing Tool directly, for behaviour the tools don't share.
_Avoid_: Workaround, native access

**Core Set**:
The Vaadin components the Unified API spec designs in full, one per interaction pattern; every other component follows a documented pattern derived from them.
_Avoid_: Supported components, MVP components

**Auto-Wait**:
The Unified API's guarantee that an action waits, before acting, for its component to be usable and for a server round-trip already under way to finish, and after acting, for the round-trip it started, on every Testing Tool.
_Avoid_: Implicit wait, waitForVaadin

**Vaadin 8 Testing Tool**:
The Testing Tool that runs the Unified UI Tests marked for a Parity Check on a Vaadin 8 application, driving it with TestBench 5; it supports only a declared subset of the Unified API.
_Avoid_: TestBench 8, Vaadin 8 adapter, legacy tool

**Unified UI Test**:
A test written only against the Unified API, so it runs on whichever Testing Tool the test run selects.
_Avoid_: Vaadin test, browser test, integration test

**Direct Test**:
A UI test written against a Testing Tool's own API (Browserless Test, Dramafinder, TestBench) rather than the Unified API; the counterpart a Unified UI Test is compared with.
_Avoid_: Plain test, native test, raw test

**Performance Pair**:
A Unified UI Test and a Direct Test of the same scenario on one Testing Tool, held to the same user actions and checks, so their time and round trips can be compared.
_Avoid_: Benchmark Pair, twin, golden pair

**Capability**:
Something a Unified UI Test can require from the Testing Tool running it, such as a real browser; a test whose Capability is missing is skipped.
_Avoid_: Feature flag, tag

**Wrapper**:
The Unified API's object for one component of a given type, named with the `Unified` prefix, which re-finds its component, by its type and filters, on every use.
_Avoid_: Element, tester, locator, page object

**Unified Page**:
The Unified API's view of one browser tab or window showing the application: what a Unified UI Test receives, navigates and searches in.
_Avoid_: UI, window, driver, browser

**Template**:
A component whose own content a test reaches only by entering it, one Template at a time: an app's LitTemplate on every Testing Tool, or a client-rendered web component on browser Testing Tools only.
_Avoid_: Shadow host, web component, LitTemplate, app template

**Application's packages**:
The packages the Unified API takes as the application's own, read from the test the same way on every Testing Tool: the test class's, the `@SpringBootApplication`'s, the configured view packages and those of the routes the test opened, with their subpackages. A Template's class is looked up in them by its tag (ADR 0018).
_Avoid_: classpath, scan packages, base packages

**Base URL**:
The address of the running application that a browser Testing Tool opens for a test; relative paths, the current path and route checks are resolved against it. Each test has one, chosen per test class or for the whole run (ADR 0021).
_Avoid_: App URL, server URL, root URL

**Viewport**:
The visible area of a Unified Page, as width × height in CSS pixels, which the application lays itself out for; a test runs at one unless it changes it.
_Avoid_: Window size, screen size, resolution, breakpoint

**Unified Element**:
The portable, low-level handle to one component (properties, attributes, text, user actions) that every Testing Tool supports and on which Wrappers are written.
_Avoid_: Raw element, WebElement, locator

**Item Name**:
What a test calls one item of a component with several (a tab, a menu item): its visible text, or its accessible name when it shows no text, the same on every Testing Tool.
_Avoid_: Label, caption, item text

**Migration Recipe**:
An OpenRewrite recipe that rewrites a Testing Tool's existing tests into Unified UI Tests, converting what maps and leaving a Migration Marker where it can't.
_Avoid_: Converter, codemod, migration script

**Migration Marker**:
The `// TODO unified:` comment a Migration Recipe leaves on code it couldn't convert, usually kept running through the Escape Hatch. In a `pom.xml` it is an XML comment, `<!-- TODO unified: ... -->`, on what the build must change (an old Vaadin, a Failsafe profile that tested a server or browser outside the test).
_Avoid_: TODO, FIXME, warning

**Component Reference**:
A test's direct handle on a component's Java object, such as a field of the view, which only Browserless has; a Unified UI Test locates components instead.
_Avoid_: Field access, component instance

**User Step**:
One action or check a Unified UI Test performs, stated the way a user would describe it ("fill text field 'City' with 'Turku'"), as the Unified API reports it.
_Avoid_: Step method, log line, trace, keyword

**User Task**:
A named piece of user work in a Unified UI Test ("edit Alan Turing's name"), shown in the reports as one heading over the User Steps it performs.
_Avoid_: Task, step method, keyword, flow, journey, page object

**Backend Step**:
A named piece of work a Unified UI Test does outside the application's UI, such as checking what the database, a file or a mail holds, shown in the reports among the User Steps but not one of them.
_Avoid_: Server step, non-UI check, data check

**Step Target**:
The component a User Step acts on or checks, marked in its snapshot and failure evidence on every Testing Tool: its line in a Browserless tree, a spotlighted box over a browser screenshot.
_Avoid_: Highlighted element, focus, subject

**View Diff**:
The comparison of the Findable View before and after one action User Step: the View Changes that action made.
_Avoid_: Step Change, effect, side effect, delta

**View Change**:
One component that appeared, vanished or changed state in a View Diff; one that no later assertion reads has no assertion.
_Avoid_: Step Change, effect, side effect, delta

**Assertion Status**:
How many of an action User Step's View Changes some later assertion reads: Asserted, Partly asserted or Not asserted, or Changed nothing when the action made no View Change; reported, never failing a test.
_Avoid_: Unchecked View Change, unverified action, coverage

**Misplaced Assertion**:
An assertion after a Not asserted action, on a component that action didn't change, so it passes whether or not the action worked.
_Avoid_: Check on an unchanged component, unchanged check, idle check

**Secret Value**:
A value the test marks as secret, which its reports show as `••••` wherever it occurs, except in the scenario name the author wrote. A sign-in password is not one: the reports never write it, but don't search other texts for it.
_Avoid_: Sensitive data, credential, redacted value

**Behaviour Spec**:
The document a team reviews and signs off as the expected behaviour of its application's UI: Spec Scenarios in the user's words, from which Unified UI Tests are generated and against which they are checked.
_Avoid_: Test plan, feature file, specification, requirements

**Spec Scenario**:
One scenario of a Behaviour Spec, with a stable id, the role that performs it, where it starts and the User Steps it expects; it becomes one Unified UI Test.
_Avoid_: Flow, user flow, journey, use case, test case

**Spec Drift**:
A difference between the User Steps a generated Unified UI Test performed and the ones its Spec Scenario expects.
_Avoid_: Mismatch, deviation, divergence

**Spec Coverage**:
How each Spec Scenario of a Behaviour Spec stands against the Unified UI Tests linked to it: covered, covered but drifting, failing, proposed or not covered.
_Avoid_: Coverage, test coverage, line coverage, UI coverage

**Parity Check**:
Running the same Unified UI Tests, unchanged, on a Vaadin 8 application and on its migrated Vaadin Flow application, to show that the user can do the same things with the same results; how the two look is not compared.
_Avoid_: Migration test, parity test, regression comparison

**Parity Migration**:
The first phase of migrating a Vaadin 8 application to Vaadin Flow, in which the migrated application stays as close to the original as it can, so that its Parity Check passes; improving the migrated application comes after it.
_Avoid_: Phase 1, first migration phase, parity phase, lift and shift

**Migration Constraint**:
A rule the migrated application follows during the Parity Migration so that the Parity Check's tests run unchanged on both applications, such as keeping a component's visible text or its id.
_Avoid_: Migration rule, migration guideline, requirement

**Name Map**:
The Vaadin 8 Testing Tool's test resource that names, for a Parity Check, a Vaadin 8 control the page gives no name, by mapping the name the migrated application gives it to a lookup in the old application.
_Avoid_: Alias file, locator map, name override

**Base Run**:
The base branch's last run of the same Unified UI Tests on the same Testing Tool, whose User Steps a pull request's changed scenarios are compared with.
_Avoid_: Baseline, golden run, reference run

**Replay**:
Running a scenario again, with every kind of evidence on, and holding before a chosen User Step or Backend Step (the failing one by default) so a person or an AI Agent can look at the page, step through it, and try lookups; for a person in a visible browser, on Browserless with the JVM held open.
_Avoid_: Rerun, recording, debug mode, time travel

**Video Walkthrough**:
A recording of one Unified UI Test's run in a browser, played back for a person with its User Steps as chapters, its Step Targets highlighted and its View Changes listed, to review what the test does.
_Avoid_: Video receipt, screencast, demo video, test recording

**Product Video**:
A recording of a Unified UI Test's run with narration and callouts drawn into the page, so that the video plays on its own as a product demo, a user-guide clip or a release-notes video; not a Video Walkthrough, which is for review.
_Avoid_: Demo mode, demo video, screencast, tutorial video

**Unified Report**:
The one app that shows a run's evidence to a person: its To-dos in order, and for each test its User Steps with what each step left behind, from the screenshot and the View Changes to the Findable View and the video; opened from disk, served by the Review Server, and in a Replay with the Unified Console's controls.
_Avoid_: HTML report, dashboard, test report viewer

**To-do**:
Something a run asks a person to do after it, in the order to do it: fix a failing test, make a test check what it changes, name its Unnamed Controls, make it end the same on another Testing Tool, keep a component within reach at a Viewport.
_Avoid_: Problem, task, issue, finding

**Review Server**:
The local server, started by a build goal in the project, that serves the Unified Report and runs, on a person's click, the build commands the run itself wrote: a recheck, a video, a Replay, a suggested fix (ADR 0040).
_Avoid_: Report server, dev server, live server, backend

**Review Session**:
A run's evidence, from the developer's own machine or from CI, together with every recheck, video and Replay run on it since, each with the state of the code it ran on, so a failure is followed from the run that found it to the change that fixed it.
_Avoid_: Rerun history, fix session, workspace

**Test Diagnosis**:
An AI Agent's account of why one scenario fails or proves nothing, read from its code and evidence, that ends in a decision for the person to make; asked for by the person, never part of the run's own text.
_Avoid_: Diagnostic, analysis, AI report, root cause

**Unified Console**:
Where a person or an AI Agent sends commands to a held Unified Page and reads the answers: the Unified Report's live mode for a person, a command for an AI Agent. A Replay holds the page today; it never runs a test itself.
_Avoid_: Replay Console, Replay CLI, debugger, REPL

**Simulate**:
Running a held step of a Replay so that the page sees nothing: finding and checking an action's target without acting on it, or evaluating an assertion.
_Avoid_: Dry run, preview, try

**Bypass**:
Moving a Replay past a step that failed while held, without running it.
_Avoid_: Skip, ignore

**Take Over**:
Ending a held Replay's test so a person can explore the application by hand in its browser, from the step it was held before, while evidence keeps being recorded; the test runs no more steps.
_Avoid_: Manual mode, free play, detach, hand mode

**Driver**:
Who may run the commands that act on a Replay's test (step, run, resume, …) while a person and an AI Agent pair on it: the person or the AI Agent, one at a time; only the person changes it. Both may read and write notes at any time.
_Avoid_: Owner, controller, pilot, lock holder

**Findable View**:
A text view of what a Unified UI Test can find in a page or a container: one line per component, with its kind, name and state and the lookup that singles it out, written on failure on every Testing Tool and returned by `describe()`.
_Avoid_: Snapshot, ARIA snapshot, component tree, page dump

**Near Miss**:
A component a failed lookup almost matched (the same kind with a similar name, or another kind with the exact name), listed in the failure so the reader can see what the test should have asked for.
_Avoid_: Candidate, suggestion, fuzzy match

**Finding**:
Something the reports say about a scenario that passed: it ends without a check, it logged an error, it showed an Unnamed Control, or a Layout Finding was seen. It only reports, unless its own setting, `vaadin.testing.findings.<kind>=fail`, makes it fail the test.
_Avoid_: Warning, violation, issue, problem

**Unnamed Control**:
A field, button or dialog on a Unified Page that has no label, text or accessible name, only a placeholder, test id or id at most, and is no decoration a screen reader skips (hidden from it with `aria-hidden`, or inside a named button or link): a Finding, reported under the User Step where it was first seen, because users of a screen reader can't name it either.
_Avoid_: Unlabelled field, accessibility violation, nameless component

**Layout Finding**:
A layout problem seen on a Unified Page at its current Viewport (it scrolls sideways, a component is clipped out of reach, or interactive components overlap), reported on the User Step where it was seen.
_Avoid_: Violation, layout error, responsive finding, warning

**Viewport Comparison**:
The comparison of runs of the same Unified UI Tests on one Testing Tool at different Viewports, User Step by User Step: which components the widest run shows and another lacks, which Layout Findings appear at which size, and where the runs part.
_Avoid_: Responsive check, responsive diff, breakpoint test

**Reach**:
Whether a user can get to a component on a Unified Page at its current Viewport: visible (perhaps after scrolling), clipped out of reach, or behind another component; a hidden component has none.
_Avoid_: Visibility, in view, accessible
