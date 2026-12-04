# The Parity Check: one suite on the Vaadin 8 application and its migration

A Parity Check runs the same Unified UI Tests on a Vaadin 8 application and on the Vaadin 25 application it is migrated to. A test that passes on both shows the migration kept that behaviour. Decisions: [ADR 0031](../adr/0031-the-vaadin-8-testing-tool-supports-a-declared-subset-mapped-many-to-one.md), [0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md), [0033](../adr/0033-the-vaadin-8-testing-tool-is-a-new-testing-tool-value-run-from-its-own-profile.md), [0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md).

Mark the tests with `@ParityCheck`. On the Vaadin 8 Testing Tool (`vaadin.testing.tool=vaadin8`, module `unified-test-vaadin8`, TestBench 5.4) every other test is skipped. Put it in a Maven profile of its own: it never shares a classpath with `unified-test-selenium`. `unified-test-parity` is the worked example.

```bash
mvn -f unified-test-parity/pom.xml test                    # the migrated application, Playwright
mvn -f unified-test-parity/pom.xml test -Pparity-vaadin8   # the Vaadin 8 application
```

`UnifiedStyleRules.PARITY_CHECK` checks that the suite stays in what both sides have ([Checking the style](style-rules.md#the-parity-check)). The run report sets the two runs side by side ([Parity Check](reports-and-failures.md#parity-check)).

## Migration Constraints

The suite is written against the migrated application. The migration keeps what the tests find things by:

- **the same visible texts**: captions, button texts, notifications, headers, items;
- **the same ids**: `setId` in Vaadin 8 stays `setId`, or becomes `setTestId`;
- **the same paths**: a Vaadin 8 view name becomes the route. Paths after `#!` need `vaadin.testing.vaadin8.fragment-navigation=true`;
- **a Label keeps its class**: it becomes a `Span` or a `Div` with the class `v-label`, found by `withClassName("v-label")`;
- **a nameless control gets an `aria-label`** with the text its tooltip showed. The old application isn't changed: see [the Name Map](#the-name-map).

## What the Vaadin 8 Testing Tool finds

| Wrapper | Vaadin 8 component |
|---|---|
| `UnifiedTextField`, `UnifiedTextArea`, `UnifiedPasswordField` | `TextField`, `TextArea`, `PasswordField` |
| `UnifiedDatePicker`, `UnifiedDateTimePicker` | `DateField`, `DateTimeField` |
| `UnifiedCheckbox` | `CheckBox` |
| `UnifiedRadioButtonGroup` | `RadioButtonGroup` |
| `UnifiedComboBox` | `ComboBox` |
| `UnifiedButton` | `Button` |
| `UnifiedMenuBar` | `MenuBar` |
| `UnifiedLink` | `Link` |
| `UnifiedDialog` | `Window` |
| `UnifiedTabSheet` | `TabSheet` |
| `UnifiedAccordionPanel` | a tab of an `Accordion` |
| `UnifiedUpload` | `Upload` |
| `UnifiedLogin` | `LoginForm` |
| `UnifiedNotification` | `Notification` |
| `UnifiedGrid` | `Grid`: rows, cells, headers, lazy rows, selection, row clicks, sorting, row details |
| `UnifiedContainer` | a layout, found `withId` |
| `UnifiedSpan`, `UnifiedDiv` | `Label`, found `withClassName("v-label")` |

What has no Vaadin 8 counterpart fails at once with "… is not supported on Vaadin 8", saying why:

- every other Wrapper, a Template, `navigate(View.class)`, `isAt`, theme-variant filters and the Escape Hatch;
- a column found by its id (`columnWithId`): a Vaadin 8 Grid doesn't put it in the page;
- removing a column's sort (`sort(null)`): a click on a sorted header only turns its order;
- closing an accordion panel: one is always open. Open another one;
- deselecting one item of a single-select field, clearing a radio button group;
- a menu bar's overflow items, a login form's "Forgot password";
- typing a `LocalDate` into a date-time field: its format is the server's. Type the text, or `setValue`.

## The Name Map

Vaadin 8 renders no name for an icon-only button. On Vaadin 8, a control with no name takes a stand-in name, in this order:

1. the `alt` of its image icon (`setIconAlternateText`);
2. its tooltip (`setDescription`), read by hovering;
3. the Name Map.

The Name Map is a text file on the test classpath, `vaadin8-name-map.txt`, or the resource or file named by `vaadin.testing.vaadin8.name-map`. One entry per line:

```text
# <name> = css: <CSS selector>
# <name> = in: <container id> <position, from 1>
Settings = in: actions 2
Share = css: .v-button.share
```

- `css:` names the control the selector matches, or the one control of the asked type inside what it matches.
- `in:` names the control at that position among the controls of the asked type inside the container with that id, in page order.
- The name is everything before the first `=`. Lines starting with `#` are comments. The first entry for a name wins.

The stand-ins apply only on the Vaadin 8 Testing Tool. The suite still finds the control as the migrated application names it, `withAccessibleName("Settings")`. A name with no stand-in fails, naming the Name Map and the entry to add:

```text
No button named “Help” on Vaadin 8: 3 buttons render no name, no image alt and no tooltip, and the Name Map
(vaadin8-name-map.txt) has no entry “Help”. Add one to it: "Help = css: <CSS selector>", or "Help = in: <container id> <position>".
```

The Findable View and Near Misses say where a stand-in name came from: `name from its tooltip`, `name from its image's alt`, `name from the Name Map`.
