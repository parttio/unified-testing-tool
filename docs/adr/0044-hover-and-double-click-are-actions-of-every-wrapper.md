---
status: accepted
---

# Hover and double-click are actions of every Wrapper; Browserless fires the pointer's events

A Unified UI Test could click and press keys, but couldn't rest the pointer on a component or double-click it. The Unified Report needs both (#1137, found porting its tests, ADR 0043): an underlined word shows its definition on hover and hides it when the pointer leaves, and a double-click on the video enters and leaves the player's full screen. Any application can have a tooltip, a menu that opens on hover, or a row or title that reacts to a double-click. A browser lets a page enter full screen only after a real user gesture, so a synthetic `dblclick` event can't stand in for one, and `dispatchEvent("mouseover")` is no pointer: it applies no `:hover`, and the component the pointer was on hears nothing.

## Decisions

- **`hover()` and `doubleClick()` on the Unified Element and on every Wrapper.** `UnifiedWrapper` gets both as default methods over `element()`, as it has `isVisible()`. A tooltip or a double-click listener can be on any component, so they are not limited to the Wrappers that have `click()`, and a Custom Wrapper has them with nothing to write.
- **User Steps.** They read `hover span “simmer”` and `double-click heading “Lentil soup”`, the verbs already in the verb table for `doubleClick` on a grid row. They are action User Steps, with a View Diff and an Assertion Status.
- **No `unhover()`.** The pointer leaves a component as a user's does: by resting on another one. A test hovers what it reads next, or something neutral.
- **Browser Testing Tools move a real pointer.** Playwright's `hover()` and `dblclick()`, Selenium's and the Vaadin 8 Testing Tool's `Actions`. Each waits as `click()` does, but a hover waits until the component is visible only, not enabled: a user rests the pointer on a disabled button too, to read its tooltip.
- **Browserless fires the events a pointer would, at the application's listeners.** It has no pointer and no client-side code. A hover fires `mouseover` and `mouseenter` on the component, and `mouseout` and `mouseleave` on the one hovered before, if any, as a browser orders them. A double-click fires two `click`s, the second with `detail` 2, then a `dblclick`, each bubbling, as DOM events: not through a component's own Browserless tester, as `click()` goes. Flow's click-count filters (`addDoubleClickListener`, `addSingleClickListener`) are evaluated, as a browser does for Flow. Only `hover()` moves Browserless's pointer: a click elsewhere doesn't make the hovered component hear it leave.
- _Amended 2026-12-13 in [#1155](https://github.com/parttio/unified-testing-tool/issues/1155):_ **a click on Browserless is a DOM `click` with the browser's click data too**, so a single click runs `addSingleClickListener` and not `addDoubleClickListener`, as in a browser. Browserless's own `Clickable.click()`, which every tester inherits, fires a `ClickEvent` through `ComponentUtil.fireEvent`, past Flow's click-count filters, so it ran both. A component's own tester still runs its usability checks (visible, enabled, not behind a modal dialog) and moves focus as its click does; then the click fires as a DOM event with `detail` 1 and the filters' keys, as the first click of a double-click does. A tester whose `click()` does more than click keeps it: an Anchor navigates, a Checkbox or Switch toggles, a SideNav expands. A component with no tester of its own got a DOM `click` with no data before, which ran neither filtered listener; it now gets the same data. The single click still fires on the component only, as it did before: a click bubbling to its ancestors' listeners is a change of its own. Considered: only reporting it upstream. It is reported already ([vaadin/browserless-test#325](https://github.com/vaadin/browserless-test/issues/325)), and an upstream fix will let the adapter go back to the tester's click, but an application's single- and double-click listeners shouldn't wait for it.

## Considered Options

- **Hover and double-click on Browserless are unsupported (`@RequiresBrowser`).** Rejected: an application's own `mouseenter` or double-click listener is server-side code Browserless can run, as it runs a click's. What Browserless can't show, `:hover` and a web component's client-side hover such as a Tooltip's, is a limitation of Browserless, listed with the others.
- **Only on the Wrappers that have `click()`.** Rejected: hover is about what shows on a component, not about its being clickable, and every Wrapper would grow the same two lines.
- **A pointer that every action moves, on Browserless too.** Rejected for now: a click's events would have to fire `mouseout` on the component hovered before, on every click of every test, for the few tests that hover.

## Consequences

- The Unified Report's tests hover a word for its definition and double-click the video in and out of full screen with a real pointer, where the port used `dispatchEvent` and the `f` key.
- A Custom Wrapper that declared a `hover()` or `doubleClick()` of its own keeps it: its method overrides the default.
