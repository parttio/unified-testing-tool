---
status: accepted
---

# The Vaadin 8 Testing Tool supports a declared subset; what it lacks fails, and Flow types map many-to-one onto Vaadin 8 widgets

A Parity Check runs the same Unified UI Tests on a Vaadin 8 application and on its migrated Vaadin Flow application. The spike (#927) passed 17 of 19 demo tests unchanged on a Vaadin 8 copy, through TestBench 5.4. Vaadin 8 has no counterpart for part of the Core Set, though. We decide that the Vaadin 8 Testing Tool supports a **declared subset** of the Unified API, an exception to [6. Wrappers](../spec/06-wrappers.md)'s rule that every Testing Tool supports the whole Core Set, because it exists only to gate a Parity Migration, not to test Vaadin 8 applications for their own sake. Decided in #928.

## Decisions

- **The subset** is each Wrapper with a Vaadin 8 core counterpart:

  | Wrapper | Vaadin 8 |
  |---|---|
  | TextField, TextArea, PasswordField, EmailField, NumberField, IntegerField, BigDecimalField | TextField (TextArea, PasswordField where they fit) |
  | DatePicker, DateTimePicker | DateField, DateTimeField |
  | Checkbox, RadioButtonGroup, ComboBox | CheckBox, RadioButtonGroup, ComboBox |
  | Button, MenuBar, Link | Button, MenuBar, Link |
  | Dialog | Window |
  | Notification | Notification |
  | TabSheet, AccordionPanel | TabSheet, Accordion |
  | Upload, Login | Upload, LoginForm |
  | Grid | Grid: rows, cells, headers, lazy rows, selection, clicks, sorting, row details; no column ids |
  | Container | any component, by id |
  | Span, Div with `withClassName("v-label")` | Label (`div.v-label`) |

  It is built in two steps: the spike's text field, button, notification and grid first, then the rest. A Grid reader that reads a page of rows in one script is part of the tool, not an optimisation: reading one cell at a time made the spike's grid tests 6–10× slower than on Vaadin 25.
- **Flow types map many-to-one.** The suite names the migrated application's component types, and the Vaadin 8 tool finds the widget a migration turns into them: `UnifiedIntegerField` finds a Vaadin 8 `TextField`. A type may change in the migration only along this table (a Migration Constraint).
- **What it lacks fails at once, naming the reason.** A Wrapper with no counterpart, a filter (`withTheme`) or a read (`columnWithId`, not in a Vaadin 8 page) fails with a message that says so and that the check can't be part of a Parity Check, as [9. Capabilities](../spec/09-capabilities.md) has a test fail when it calls a feature its Testing Tool lacks. Only the Findable View's sweep over every type passes unsupported types by quietly.
- **Ids:** parity suites find marked components with `withId`, which matches Vaadin 8's `setId` and Flow's `setId` alike; on Vaadin 8, `withTestId` matches the id too.
- **Labels:** during the Parity Migration a Vaadin 8 `Label` becomes a `Span` or a `Div` that keeps the class `v-label`, and the test finds it with `withClassName("v-label")`, which a later change to the suite removes. Without that filter `UnifiedSpan` and `UnifiedDiv` are not in the subset: on Vaadin 8 nearly every widget is a `div`.
- **A control with no accessible name**, such as an icon-only Vaadin 8 button, which renders no name at all, takes a stand-in name on Vaadin 8: its image's `alt`, its tooltip, or the Name Map (ADR 0034). A Parity Check must not depend on the old application being accessible.

## Considered Options

- **Skip a test that uses what the tool lacks, as a missing Capability.** Rejected: a skipped scenario looks checked in a Parity Check when it was not.
- **Find nothing**, as the spike did. Rejected: `doesNotExist()` then passes on anything the tool can't see.
- **The suite names the Vaadin 8 types, and the migrated application keeps them.** Rejected: it forces worse migrations (no `EmailField`, no `IntegerField`) and leaves a suite written for the application that goes away.
- **The tooltip as an icon-only button's name.** Not taken here: it is not in the page until hover and is not what a screen reader reads, so the check would mean different things on each side. Overtaken by ADR 0034, where the migrated application's `aria-label` carries the same text.

## Consequences

- The Migration Constraints (visible texts, ids, paths up to the conversion in ADR 0032, `v-label`, type changes along the table) are documented on a Parity Check guide page; nothing checks them yet.
- A Wrapper added to the Core Set later says whether it has a Vaadin 8 counterpart.
