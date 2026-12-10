# For agents

What an agent that writes, fixes or reviews Unified UI Tests can read, and how to check what it did. Everything here is plain files: no network service, no model of ours.

| What | Where | For |
|---|---|---|
| the `write-unified-ui-tests` skill | `.claude/skills/write-unified-ui-tests/SKILL.md` in your project | writing, fixing and reviewing tests |
| the `diagnose-unified-ui-tests` skill | `.claude/skills/diagnose-unified-ui-tests/SKILL.md` in your project | answering a [Test Diagnosis](#a-test-diagnosis) request of the Review Server |
| your project's test rules | `TESTING.md` next to your `AGENTS.md`, written by you | what the skill can't know: base class, test users, naming, how the tests run |
| the API reference | `META-INF/unified/api-reference.md` in the `unified-test-api` jar | every Wrapper's filters, actions, reads and checks, of the version you use |
| `llms.txt`, `llms-full.txt` | [on this site](https://parttio.github.io/unified-testing-tool/llms.txt) | the rules, every page as Markdown, the guide in one file |
| `user-steps.txt`, `user-steps.json` | each test's evidence directory | what a test did, step by step, and why it failed |
| `summary.json` | the run's evidence directory | what failed in a run, and where each test's files are |

## The skill

The `AddUnifiedTestingSkill` recipe writes the skill to `.claude/skills/write-unified-ui-tests/SKILL.md` and points to it from `AGENTS.md`, or from `CLAUDE.md` when the project has no `AGENTS.md`. The pointer says to write UI tests with it ahead of any other testing skill, such as Vaadin's `vaadin-browserless-testing`, whose tests run without the Unified API and leave no User Steps. A project with neither file also gets a `CLAUDE.md` holding `@AGENTS.md`, so Claude Code, which reads `CLAUDE.md` and not `AGENTS.md`, sees the pointer. Every Migration Recipe runs it, and it runs alone too ([Migrating from TestBench, the agent skill](../migrating-from-testbench.md#the-agent-skill)). The skill ships with each release and matches its API; the recipe replaces an older copy and keeps one you edited by hand. It writes where the build is: at the repository root when that has a build file, else in each outermost build root below it (the parent POM's directory). There, the repository root's own `AGENTS.md` or `CLAUDE.md`, when it has one, gets a line pointing to the skill below ([spec 12, The agent skill](../spec/12-readable-tests.md#the-agent-skill)).

With it, an agent:

- **writes** a test from a scenario: it lists the scenarios first, and shows you the list when it inferred it from the view; it reads the view's code before writing a lookup, proves the test on every Testing Tool it allows (Browserless and Playwright, or only a browser for a browser-only suite against a deployed application), runs the style rules, checks the test's `user-steps.txt` against the scenario, and reports what the tests don't cover;
- **fixes** a failing test: it reads the failure, and decides whether the test or the application is wrong before changing anything. When the evidence isn't enough, it [replays the failure](replay.md#for-an-ai-agent) headless and looks at the held page through `UnifiedConsole.java`, then always ends the Replay; a scenario that passes in a Replay is reported as flaky, not patched;
- **reviews** a test: it applies the checklist of [Reviewing a test](reviewing-tests.md) and reports its findings without changing the code.

## Your project's rules

The skill can't know your suite's own rules. Write them in `TESTING.md`, next to the `AGENTS.md` (or `CLAUDE.md`) that points to the skill: the project's build root. The skill tells the agent to read it before anything else; its rules add to the skill and win where the two differ. The recipe never creates or edits `TESTING.md`; when the file is there, the pointer section links it (`` Project test rules: `TESTING.md`. ``), and a later run adds or drops that line as the file appears or goes.

Keep it to testing: which base class and test users to use, which Testing Tools to run, naming, how to start the application. For example:

```markdown
# Test rules

- Extend `AbstractWorkflowIT`. One `@Test` per workflow, its parts in `page.step(..)`, no given/when/then comments.
- Log in with `TestUsers.ADMIN` or `TestUsers.CLERK`; never a password in the test.
- Name a test class after the workflow: `ApproveInvoiceIT`.
- Run on Playwright only, under Failsafe against the deployed application:
  `mvn verify -pl app-it -Dit.test=ApproveInvoiceIT`. Start the application first with `./run-server.sh`.
- Find a grid row with `Rows.byInvoiceNumber(grid, number)`.
```

## The rules

The skill follows the guide's [rules of thumb](index.md#rules-of-thumb). They are also at the top of `llms.txt`, for agents without the skill, and `docs/snippets/rules-of-thumb.md` is their one source.

## Reading a run

An agent reads the same outputs as a person ([Reading reports and failures](reports-and-failures.md)):

- **The failure message** has fixed labels in a fixed order, with `Did you mean` when one Near Miss is clearly meant. The same parts are in the `failure` of `user-steps.json`.
- **The Findable View**, `failure.view.txt` in a failed test's evidence directory, lists what the page held as lookups to paste. In a test, `page.describe()` prints it.
- **`summary.json`** says which tests failed, why, and where their files are ([The run as data](reports-and-failures.md#the-run-as-data)).

## Checking what an agent did

Treat a test an agent wrote as a colleague's: read its User Steps against the scenario before its code, run it again, and look for changes outside the tests. [Reviewing a test](reviewing-tests.md) has the checklist and the order, and [Common mistakes](common-mistakes.md) the code to look for. The run summary helps in a pull request: *Changed in this PR* shows how each changed scenario's steps differ, and *Scenarios without a check* lists the tests that end without one.

## A Test Diagnosis

*(unreleased, [#1048](https://github.com/parttio/unified-testing-tool/issues/1048))* On the page the [Review Server](reports-and-failures.md#the-review-server) serves, *Ask your AI Agent* writes a request for a [Test Diagnosis](reports-and-failures.md#a-test-diagnosis), and the person pastes one line into your session: `Run the Test Diagnosis in target/unified-review/requests/1.md`. The request names the test, its evidence and its history in the Review Session, and asks for the cause and a decision, with no file changed, as a JSON file in `target/unified-review/diagnoses/`. The page shows that file as soon as it is written; an option's patch is applied only when the person clicks it.

The `AddTestDiagnosisSkill` recipe writes `.claude/skills/diagnose-unified-ui-tests/SKILL.md`, where `AddUnifiedTestingSkill` writes its skill; every Migration Recipe runs both, and it runs alone too. It keeps a copy that is already there. The skill gives the steps and the format, but the request holds the format too, so an agent without the skill can answer it. The format is in [spec 12](../spec/12-readable-tests.md#reports).
