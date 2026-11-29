# Style rules that follow calls into other classes

`UnifiedStyleRules` (`SCENARIO_SENTENCE`, `NO_RAW_WAITS`, `TOOL_CODE_NEEDS_CAPABILITY`) look at the test class's own code: its methods, and its anonymous and local classes. They don't follow calls into helper classes (a `…Tasks` class, a base class in another file), and there is no rule about JUnit assertions on page text.

## Why this is out of scope

Following calls across classes from bytecode can't tell a project helper from library code reliably, and a rule that reports helpers it can't see through would be noisier than the problems it catches. Spec 12 already records that "everything bytecode can't check reliably stays in the guide", including "no plain JUnit assertions on what the user sees".

The run itself now covers the case that motivated the request (#703: a suite that passes the style rules with almost no Unified checks):

- The run summary lists **scenarios without a check** (#688 reworded it).
- A check the report can't see, such as a database query, is declared with `page.backendStep(..)` ([ADR 0024](../docs/adr/0024-a-check-outside-the-ui-is-a-backend-step.md)) and then counts.

## What to do instead

Read the run summary's "scenarios without a check" line, and declare non-UI checks as Backend Steps. The style-rules guide says which code the rules don't look at.

## Prior requests

- #703: "UnifiedStyleRules pass a suite with almost no Unified checks (they don't see helpers or JUnit asserts on page text)" (the docs part stays in #703)
