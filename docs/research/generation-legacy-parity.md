# Migration parity against a Vaadin 7 or 8 application

Research for [#822](https://github.com/parttio/unified-testing-tool/issues/822), part of the map [#819](https://github.com/parttio/unified-testing-tool/issues/819) (Generated UI regression tests).

**Question.** For migration parity, the same suite runs on a legacy Vaadin 7/8 application and on its migrated Flow version, and a report shows pass/fail parity per flow. Can a Testing Tool find Vaadin 7/8 components by the same user terms (label, text) a Wrapper uses? What would a parity check need: legacy lookups, a mapping from Wrappers to legacy widgets, or a coarser comparison (User Steps text, screenshots, the Findable View)? What do Vaadin's migration tools do for testing today?

Researched 2026-12-01 against `parttio/unified-testing-tool@5198a89`, `vaadin/framework@d54ca63` (`master`, Vaadin 8) and its `7.7` branch, `vaadin/testbench@9d364bf` (branch `5.4`), Maven Central and `maven.vaadin.com/vaadin-addons` as of that day, and the Vaadin and Playwright docs pages linked below.

Labels: a **fact** has a source (a file at the commit above, or a URL). **[opinion]** marks this note's reasoning and estimates.

## Answer in short

1. **Only a browser Testing Tool can run against a Vaadin 7/8 application.** Browserless Test drives Flow's server-side component tree; a Vaadin 7/8 UI has none. Of the browser tools, Playwright is the candidate: the Selenium adapter is built on TestBench's Flow element classes (F9), and the TestBench that knows Vaadin 8 is a different, older major (TestBench 5, F11–F13).
2. **The user terms are there in the legacy DOM, but not where the Unified API looks.** Vaadin 7.1+ and 8 bind a field's caption to its input with `aria-labelledby` (F1, F2). A button is a `div` with `role="button"` and its caption as text (F4); a checkbox is a native `<input>` with a native `<label>` (F5). So Playwright's `getByLabel`, `getByRole(.., name)` and `getByText` can find most fields and buttons by the words a user sees (F14), and so can the Unified API's own accessible-name computation (F7). But every Wrapper lookup starts from a Flow web component tag (`vaadin-text-field`) and reads the web component's `label` property (F6, F7), and the Playwright adapter acts through Dramafinder's Flow element classes (F8). On a Vaadin 7/8 page nothing matches.
3. **What parity needs, cheapest first:**
   - **A run label in `CompareRuns`.** It already matches scenarios by test class and name and reports which pass on one run and fail on the other, and where their User Steps part (F15, F16). It groups runs by Testing Tool (F17), so two Playwright runs against two applications fall into one bucket. A run label (for example `legacy` and `flow`) is the one change needed to compare them. **[opinion]** 1–3 days.
   - **A legacy lookup profile for the browser adapters.** A table from each Core Set Wrapper to the legacy widget (`UnifiedTextField` → `input.v-textfield`, `UnifiedButton` → `.v-button`, `UnifiedComboBox` → `.v-filterselect`, `UnifiedDialog` → `.v-window`, …; F3), `withLabel` read from the `aria-labelledby` caption, and the actions reimplemented for the GWT widgets (combo box pop-up, date field, `Table`/`Grid`). **[opinion]** 3–6 weeks for fields, buttons, checkbox, combo box, window, notification and tabs; Grid and Table several weeks more, since Vaadin 7 `Table` and Vaadin 8 `Grid` differ from each other and from Flow's Grid.
   - **Coarser comparisons alone don't give parity.** User Steps text only exists for a test that ran; the legacy run needs lookups first. Screenshots differ by design (Valo against Lumo or Aura), so a pixel comparison says nothing about behaviour. **[opinion]**
4. **Vaadin's migration tools don't address UI testing.** The Modernization Toolkit (Dragonfly transpiler, Feature Pack, analyzers) and the Multiplatform Runtime (MPR) pages say nothing about testing or TestBench (F18–F20). TestBench 5, the Vaadin 8 TestBench, still gets releases for the commercial extended maintenance of Vaadin 8 (F11–F13). Its `caption(..)` query reads the server-side caption through the legacy ComponentLocator (F12).
5. **Recommendation [opinion]:** keep migration parity out of the spike. Make the reviewed spec, not the test code, the shared unit of parity, and plan parity in two steps after the spike: first the `CompareRuns` run label, then a small legacy lookup profile in the Playwright adapter, prototyped on one Vaadin 8 sample, before any Grid/Table work. Don't build on TestBench 5. Details in [Recommendation](#recommendation).

## Findings

### How Vaadin 7 and 8 render captions and widgets

- **F1. A caption is bound to its widget with `aria-labelledby`.** `AriaHelper.bindCaption(widget, captionElement)` gives the caption an id, sets `for` on it and sets `aria-labelledby` on the widget's element; a widget implementing `HandlesAriaCaption` binds it itself (to its inner input) ([`client/src/main/java/com/vaadin/client/ui/aria/AriaHelper.java` L41–L63](https://github.com/vaadin/framework/blob/d54ca63c7b7e9e009ba164e4641f1b01feaf1eeb/client/src/main/java/com/vaadin/client/ui/aria/AriaHelper.java#L41-L63)). `VCaption` calls it on attach ([`VCaption.java` L113–L120](https://github.com/vaadin/framework/blob/d54ca63c7b7e9e009ba164e4641f1b01feaf1eeb/client/src/main/java/com/vaadin/client/VCaption.java#L113-L120)), and so do the ordered layouts, `FormLayout`, `ComboBox` and the date fields (`AbstractOrderedLayoutConnector.java` L273, `VFormLayout.java` L282, `VComboBox.java` L2895, `VAbstractTextualDate.java` L160 at the same commit). The caption is a `<div class="v-caption">`, not a `<label>`, so the `for` attribute itself names nothing; `aria-labelledby` does.
- **F2. The same holds on Vaadin 7.** The `7.7` branch has the same `AriaHelper` with `setAriaLabelledbyProperty` ([`7.7` branch, `AriaHelper.java`](https://github.com/vaadin/framework/blob/7.7/client/src/main/java/com/vaadin/client/ui/aria/AriaHelper.java)); the `7.1` branch has the file under the older `client/src/` layout. The required-field `*` is `aria-hidden` ([`VCaption.java` L242–L254](https://github.com/vaadin/framework/blob/d54ca63c7b7e9e009ba164e4641f1b01feaf1eeb/client/src/main/java/com/vaadin/client/VCaption.java#L242-L254)), so it is not part of the accessible name.
- **F3. Widgets are identified by CSS class names, not tags.** `VTextField.CLASSNAME = "v-textfield"` on an `<input>` (it extends GWT's `TextBoxBase`), `VButton` `"v-button"`, `VComboBox` `"v-filterselect"`, `VCheckBox` `"v-checkbox"`, `VWindow` `"v-window"`, Grid `"v-grid"` (`client/src/main/java/com/vaadin/client/ui/VTextField.java` L33–L37, `VButton.java` L38, `VComboBox.java` L1737, `VCheckBox.java` L37, `VWindow.java` L90, `widgets/Grid.java` L236 at the commit above). A theme or an application can add more class names; the primary one stays.
- **F4. A button is a `div` with `role="button"`,** its caption in a `span` inside (`VButton.java` L108–L114 at the commit above).
- **F5. A checkbox is GWT's `CheckBox`:** a native `<input type="checkbox">` with a native `<label>`, and its connector draws its own caption (`VCheckBox.java` L33, `checkbox/CheckBoxConnector.java` L70 at the commit above).

### How the Unified API finds components in a browser

- **F6. A Wrapper names a Flow class, and its browser tag comes from that class's `@Tag`.** `@UnifiedComponent(Class<? extends Component> value)` takes a Flow component class (`unified-test-api/src/main/java/com/vaadin/testing/unified/UnifiedComponent.java` L14); `UnifiedTextField` is `@UnifiedComponent(TextField.class)` (`component/UnifiedTextField.java` L11). A Custom Wrapper can set `tag` and a compound `selector` of classes and attributes ([`docs/spec/06-wrappers.md`, Identifying the component](../spec/06-wrappers.md#identifying-the-component)).
- **F7. Filters are matched in the page by shared JavaScript.** `withLabel` matches the element's `label` property or a `<vaadin-form-item>`'s label (`unified-test-api/src/main/java/com/vaadin/testing/unified/internal/BrowserQueries.java` L424–L441, L596). The accessible name follows `aria-labelledby`, then `aria-label`, then native labels, then own text for buttons and the like (`BrowserQueries.java` L351–L410; [spec 4, Accessible name](../spec/04-locating.md#filters)). Both browser adapters use this code (`PlaywrightSession.java`, `SeleniumSession.java`). So `withAccessibleName("Name")` would already compute the right name for a Vaadin 8 text field; `withLabel("Name")` would not.
- **F8. The Playwright adapter starts every lookup from the tag** (`unified-test-playwright/src/main/java/com/vaadin/testing/unified/playwright/PlaywrightSession.java` L201–L245: Dramafinder's tag query, or a CSS selector for several tags) **and acts through Dramafinder's Flow element classes** (`PlaywrightComponents.java` L26–L30: `ButtonElement`, `CheckboxElement`, `ComboBoxElement`, …).
- **F9. The Selenium adapter acts through TestBench's Flow element classes** (`unified-test-selenium/src/main/java/com/vaadin/testing/unified/selenium/SeleniumComponents.java` L9–L18: `com.vaadin.flow.component.textfield.testbench.TextFieldElement`, …).
- **F10. The Unified Element has generic operations** (`click`, `setValueAsUser`, `pressKey`, `getText`, `getAttribute`, `findDescendants`; `unified-test-api/src/main/java/com/vaadin/testing/unified/UnifiedElement.java` L14–L97), the material a legacy profile would build on. Whether `setValueAsUser` on a GWT `<input>` fires the events the widget sends to the server was not tested.

A field report from this project shows the cost of the gap today: a suite for an application with a Vaadin 8-style UI kept "most locators [as] raw Playwright behind the Escape Hatch" because "the Wrappers don't cover the app's Vaadin 8-style UI" ([`docs/feedback/2026-11-plain-playwright-migration-project-a.md`](../feedback/2026-11-plain-playwright-migration-project-a.md)).

### TestBench for Vaadin 7 and 8

- **F11. TestBench 6 dropped Vaadin 8.** Its release notes: "Support for Vaadin 8 has been removed. Use TestBench 5 for testing Vaadin 8 applications." ([TestBench 6.0.0.beta1](https://github.com/vaadin/testbench/releases/tag/6.0.0.beta1)).
- **F12. TestBench 5 is still maintained, for the extended maintenance of Vaadin 8.** Branch `5.4` builds against Vaadin `8.29.0` and Selenium `4.13.0`; its last commit is from 2026-07-03 ([`vaadin/testbench@9d364bf` `pom.xml`](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/pom.xml), `vaadin-testbench-core/pom.xml` L20). The latest release, 5.4.1, is on `maven.vaadin.com/vaadin-addons`, not Maven Central. Its element classes for Vaadin 8 (`TextFieldElement`, `ButtonElement`, `ComboBoxElement`, `GridElement`, `TableElement`, `MenuBarElement`, about 75 classes) live in the framework's `testbench-api` module and name the server class, `@ServerClass("com.vaadin.ui.TextField")` ([`testbench-api/src/main/java/com/vaadin/testbench/elements/TextFieldElement.java` L20](https://github.com/vaadin/framework/blob/d54ca63c7b7e9e009ba164e4641f1b01feaf1eeb/testbench-api/src/main/java/com/vaadin/testbench/elements/TextFieldElement.java#L20)). `ElementQuery.caption(..)` is a filter on the component's `caption` state (`vaadin-testbench-core/src/main/java/com/vaadin/testbench/ElementQuery.java` L207–L209), resolved by the framework's client-side `ComponentLocator` (`client/src/main/java/com/vaadin/client/componentlocator/`).
- **F13. Vaadin 7 and 8 still ship.** Maven Central has `com.vaadin:vaadin-server` 8.32.3 (2026-10-30) and 7.7.56 (2026-11-13). Vaadin's MPR page says these extended maintenance versions are the commercial ones ([MPR overview](https://vaadin.com/docs/v25/tools/mpr)).

TestBench 5 and the Selenium adapter's TestBench (25.x) share the `com.vaadin.testbench` packages, so they can't be on one classpath. **[opinion]**

### Playwright on such a DOM

- **F14.** `getByLabel` finds an input "by the text of the associated `<label>` or `aria-labelledby` element, or by the `aria-label` attribute"; `getByRole` matches the accessible name; `getByText` normalises whitespace ([Playwright `Page` API](https://playwright.dev/docs/api/class-page#page-get-by-label)). With F1–F5, a Vaadin 7/8 text field, combo box, date field, checkbox and button can each be found by the words a user reads. Not checked in a running application.

### What `CompareRuns` compares

- **F15. Scenarios are matched by test class and method,** then by display name (`unified-test-api/src/main/java/com/vaadin/testing/unified/internal/steps/BaseRun.java` L31–L37), so one test class run against two applications pairs up.
- **F16. The comparison reports** scenarios that pass on one run and fail on the other, those whose User Steps part and at which step, those that ran on one side only, and whether both runs tested the same commit (`RunComparison.java` L10–L80; [reports-and-failures.md, Compared with another Testing Tool](../guide/reports-and-failures.md#compared-with-another-testing-tool)).
- **F17. Runs are grouped by Testing Tool,** the `tool` of each `user-steps.json`, and compared with Browserless or the first by name (`unified-test-api/src/main/java/com/vaadin/testing/unified/report/CompareRuns.java` L102–L106, L132–L137; [ci-setup.md](../guide/ci-setup.md#comparing-the-testing-tools-runs)). Two Playwright runs, one per application, merge into one group.

### Vaadin's migration offering

- **F18. MPR** "makes it possible to run applications and components written with Vaadin 7/8 inside a Vaadin Flow application" and works only with the extended maintenance versions ([MPR overview](https://vaadin.com/docs/v25/tools/mpr)). A legacy component can go into a Flow layout, not the reverse; overlays use other z-indexes; legacy events in a server-modal Dialog don't work ([Limitations of MPR](https://vaadin.com/docs/v25/tools/mpr/configuration/limitations)). Neither page mentions testing or TestBench.
- **F19. The Modernization Toolkit** has the Dragonfly transpiler (source refactoring "using recipes preconfigured by Vaadin experts"), the Feature Pack, SwingBridge and two analyzers ([Modernization Toolkit](https://vaadin.com/docs/v25/tools/modernization-toolkit)). The page says nothing about verifying a migrated application with tests.
- **F20. Classic Components** (absorbed into the Feature Pack) are Flow components that "mimic" Vaadin 7/8 API, behaviour and DOM structure, keeping class names such as `v-verticallayout` ([Classic Components](https://vaadin.com/docs/v25/tools/modernization-toolkit/classic-components)). A migrated application using them is a Flow application whose DOM partly looks legacy; this is likely the "Vaadin 8-style UI" of the field report above. **[opinion]**

No published case study of automated parity testing across a Vaadin 7/8 to Flow migration was found.

## Options for a parity check

| Option | What it takes | Gives | Effort **[opinion]** |
|---|---|---|---|
| A. Run label in `CompareRuns` | a `vaadin.testing.run-label` (name open) written into `user-steps.json`; group by tool and label | per-flow parity report between any two runs of one suite | 1–3 days |
| B. Legacy lookup profile (Playwright first) | per Core Set Wrapper: legacy selector, `withLabel` from the `aria-labelledby` caption, actions on GWT widgets; a Vaadin 8 test application; switched on per run | the same test source runs on both applications | 3–6 weeks for fields, buttons, checkbox, combo box, window, notification, tabs; + several weeks for `Table`/`Grid`; Vaadin 7 adds its own widget differences |
| C. Hand-written legacy steps per flow | a legacy-only test class per flow, raw Playwright through the Escape Hatch, same class and method names | parity of outcomes, not of steps | per flow; no library work, but two suites to keep |
| D. TestBench 5 adapter | a fourth adapter on Selenium 4.13, its own module and run, commercial licence | lookups by server-side caption | 4–8 weeks, plus a second TestBench line to follow |
| E. Screenshots or Findable View | nothing new | little: themes differ, and the Findable View lists Wrapper kinds that don't match legacy widgets | — |

Option B needs A to report. C needs A too. A alone is useful beyond migration (for example, two deployments of one application).

## Recommendation

**[opinion]**

1. **Keep parity out of the spike.** The brief makes it an add-on and Vaadin 7/8 only a migration source. Nothing in the spike's design should block it: generated flows should be keyed by stable test class and method names, which is what `CompareRuns` pairs on (F15).
2. **Make the reviewed spec the unit of parity.** A flow in the spec is written in user terms (label, text). Those terms exist in the legacy DOM (F1–F5), so a flow can be checked against both applications; the code that checks it can differ.
3. **After the spike, in order:** (a) the run label in `CompareRuns` (option A); (b) a prototype issue for a legacy lookup profile in the Playwright adapter, on a public Vaadin 8 sample, for the text field, button, checkbox, combo box and window only, measuring how much of a few generated flows then runs unchanged; (c) decide on `Table`/`Grid` and Vaadin 7 from that measurement. Until (b) proves out, option C covers a customer-facing need with no library work.
4. **Don't build on TestBench 5** (option D): a second TestBench major on another Selenium, a classpath conflict and a commercial licence, for lookups the Playwright adapter can do from the accessible name.

## Not verified

- No Vaadin 7 or 8 application was run: the DOM facts come from the client-side source, not a rendered page. Themes, `CustomComponent`s, add-ons and `setCaptionAsHtml` may change what a lookup sees.
- Whether Playwright's `fill` or the Unified Element's `setValueAsUser` sends a GWT text field's value to the server as a user's typing does.
- How a legacy component inside MPR looks to Browserless (probably as an opaque Flow wrapper, so not findable by its caption) and to a browser lookup (legacy widgets inside Flow's DOM).
- Which Vaadin 8 releases are free and which need the extended maintenance licence; TestBench 5's licence terms.
- Vaadin's commercial migration services may do parity testing in-house; nothing public was found.
