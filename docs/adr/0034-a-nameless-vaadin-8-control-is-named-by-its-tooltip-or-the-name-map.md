---
status: accepted
---

# A nameless Vaadin 8 control is named by its tooltip, its image's `alt`, or the Name Map; the migrated application gets an `aria-label`

Vaadin 8 renders no accessible name for an icon-only `Button`: `setDescription` adds a tooltip only on hover, and there is no `aria-label` setter. The spike's `findsIconButtonByAccessibleName` failed on it (#927). A Parity Check must not depend on the old application being accessible, and it must not change the old application to fit the suite (ADR 0032). Decided in #945.

## Decisions

- **The suite finds the control by the name the migrated application gives it:** `withAccessibleName("Delete")`. Under a Migration Constraint, the migrated application gives every control that had no name an `aria-label` (`setAriaLabel`) with the text its tooltip showed in the old application. This is the one improvement the Parity Migration asks for, and nobody sees it. The old application is not changed.
- **On Vaadin 8, a control that renders no name takes a stand-in**, in this order:
  1. the `alt` of its image icon (`setIconAlternateText` on a theme or external image icon), as a browser does;
  2. its tooltip (`setDescription`), read by hovering. Only candidates of the asked type with no name are hovered.
     _Amended 2026-12-05 in [#966](https://github.com/parttio/unified-testing-tool/issues/966):_ read without hovering. Vaadin 8 keeps one tooltip in the page, off screen while closed, and fills it as soon as a `mouseover` reaches a component, before its open delay. One script sends each nameless candidate a `mouseover`, reads the text, and cancels the opening, so the pointer doesn't move and nothing waits: about 2.5 s a candidate before, a few milliseconds for all of them now. The Findable View lists tooltip names too. TestBench 5.4 only hovers (`showTooltip`), and Vaadin 8's client exposes no component state to scripts.
  3. the **Name Map**.
- **The Name Map** is a test resource of the Vaadin 8 Testing Tool that maps a name to a lookup in the old application (a CSS selector, or a container and a position) for the controls that have neither. Like the path conversion (ADR 0032), the old application's quirks live in the tool's configuration, not in the suite. `withId` remains when the old application already has an id.
- **Unlabelled fields** (no caption) are found by `withPlaceholder` when they have one, which works on both sides. Otherwise they take the same stand-ins. The placeholder is not added to the computed name (ADR 0016).
- **The stand-ins apply only on the Vaadin 8 Testing Tool.** The Findable View and Near Misses on Vaadin 8 show the stand-in name and say where it came from (alt, tooltip or Name Map).

## Considered Options

- **Add a `setId` to the old application.** Rejected: it changes the application being compared against.
- **An icon filter.** Rejected: Vaadin 8 font icons render a glyph with no icon name in the page, while Flow renders `icon="vaadin:trash"`, so no filter matches the same thing on both sides.
- **Find by tooltip on both sides** (`withTooltip`). Rejected: the migrated application would keep a check that a screen reader doesn't make, and the suite would outlive the reason for it.
- **Fail on every nameless Vaadin 8 control**, as ADR 0031 does until this decision. Rejected: icon-only buttons are common in Vaadin 8 applications.

## Consequences

- ADR 0031's note on the tooltip as a name, "not taken here", is overtaken. With the `aria-label` constraint, the tooltip and the label say the same thing on both sides.
- The Parity Check guide page lists the `aria-label` constraint and the Name Map's format.
