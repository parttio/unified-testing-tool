---
status: accepted
---

# The Vaadin 8 Testing Tool is a new `TestingTool` value, run from its own Maven profile on the tests marked `@ParityCheck`

The spike (#927) had its Vaadin 8 adapter claim `TestingTool.SELENIUM`, because the enum is closed, so its reports said "selenium". TestBench 5.4, which drives Vaadin 8, can't share a classpath with TestBench 25 (`unified-test-selenium`). Also, a suite that keeps growing after the Parity Migration gains tests that Vaadin 8 can't run. Decided in #930.

## Decisions

- **A new enum value, `TestingTool.VAADIN_8`,** selected with `vaadin.testing.tool=vaadin8`. It has a real browser. Reports name it "Vaadin 8". Adapter discovery, `@RequiresTestingTool` and `@ToolImplementation` work as they do for the other tools.
- **It is named after what it tests, not what drives it.** It is the **Vaadin 8 Testing Tool** (see GLOSSARY.md), and its module is `unified-test-vaadin8`. "TestBench 8" doesn't exist: the driver is TestBench 5.4, whose element API is versioned 8.x.
- **One Maven profile for the Vaadin 8 side,** the one exception to [10. Packaging](../spec/10-packaging.md)'s "no Maven profiles". The parity suite lives in the migrated application's project, and its Vaadin 25 side runs without a profile. A `parity-vaadin8` profile adds `unified-test-vaadin8`, sets `vaadin.testing.tool=vaadin8`, and points the Base URL at the old application. The adapter fails at start, naming the clash, if `unified-test-selenium` is on the classpath too. `unified-test-playwright` doesn't clash with it.
- **`@ParityCheck` marks the suite's classes.** It is meta-annotated with `@Tag("parity-check")`. A `vaadin8` run skips every test without it, saying that the test is not part of the Parity Check. This skip is declared by the author, unlike the silent skips that ADR 0031 rejects. The `UnifiedStyleRules.PARITY_CHECK` rule (ADR 0032) checks the classes that carry the annotation.
- **There is no Escape Hatch.** A test in the Parity Check runs unchanged on both sides, so `PARITY_CHECK` also bans Escape Hatches. A test that needs raw TestBench 5 is not part of the Parity Check.

## Considered Options

- **An open set of tool names that adapters bring.** Rejected: it reworks discovery, `@RequiresTestingTool` and `@ToolImplementation` for one tool.
- **Keep `SELENIUM` and tell the two apart by the browser name.** Rejected: reports and `@RequiresTestingTool` couldn't tell the Parity Check's runs apart.
- **Shade TestBench 5.4 and Selenium 4.13 into the adapter, so both share one classpath with no profile.** Not now: Selenium finds its drivers through `ServiceLoader`, so relocating it is fragile.
- **A separate test module for the Vaadin 8 side.** Rejected: the suite would have to be shared between modules, while a profile reuses the one test source tree.

## Consequences

- Spec 10 gains the profile exception. The Parity Check guide page shows the profile.
- `TestingTool` gains a value, so every `switch` over it and the Migration Recipes' stubs follow.
