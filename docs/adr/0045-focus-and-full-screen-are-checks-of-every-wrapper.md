---
status: accepted
---

# Focus and full screen are checks of every Wrapper; focusing is a User Step

A Unified UI Test could focus a component through its Unified Element, but couldn't check where focus is, nor what is in full screen. The Unified Report checks both (#1138, found porting its tests, ADR 0043): Help opens with focus on its title and Esc puts focus back on the Help button, and the video player's full screen is the player with its chapters, not the video alone, and stays as the video goes from step to step. Any application can move focus for its users, to the field a dialog opens on or back to the button that opened a panel, and a page can put a part of itself in full screen. A raw test read `document.activeElement` and `document.fullscreenElement`; the port could only check the marks the page sets for itself (a class name, `aria-pressed`), which say what the page thinks, not what the browser did.

## Decisions

- **`assertThat(wrapper).hasFocus()` on every Wrapper,** not `page.focused()`. A test says where it expects focus, as it says what it expects visible; it retries until the timeout, and its User Step reads `see heading “Help” focused`. A read of "what has focus" would return an element the test has no Wrapper for, and wouldn't wait.
- **What has focus.** The focused element itself, or a web component whose own part has it: a text field's input, a grid's cell. Not a component focus is merely inside, such as a dialog or a layout around a focused button: "focus is on the title" must fail when it is on the close button beside it. In a browser this is the page's `activeElement`, followed through shadow roots, or a field's `focusElement` and `inputElement`, or a part inside an element with Vaadin's `focused` attribute. A shadow host on the way has focus only when the part below it is its own, bound to no Flow node: a grid has focus while its cell has it, but a Template doesn't while a button bound in it by `@Id` has it.
- **Browserless reads its own focus tracking,** what `focus()`, a click or typing last focused, and the application's own `focus()` on a component not yet sent, as Browserless's testers would take it in. The check only reads: it doesn't flush the tracker, which would send the pending JavaScript calls and run focus and blur listeners. It is no browser focus: Tab moving focus and a page's own script, such as the Unified Report's, aren't seen, as with the keyboard ([9. Capabilities](../spec/09-capabilities.md#keyboard)).
- **`isFullScreen()` and `isNotFullScreen()` on every Wrapper,** checks of the component, not of the page: the component is the page's `fullscreenElement`, followed through shadow roots as focus is. Not a component inside the one in full screen: the Unified Report's full screen is the player with its chapters, and a check on the video alone must fail. Its User Steps read `see div … full screen` and `see div … not full screen`. Needs a real browser (`@RequiresBrowser`): Browserless has no screen.
- **`focus()` on every Wrapper,** a default over `element().focus()`, as `hover()` is (ADR 0044). The User Step reads `focus button “Help”`, the verb in the verb table. A user focuses a component by tabbing to it; a test that checks where focus goes next starts there.

## Considered Options

- **`page.focused()`, returning the focused component.** Rejected: it returns a Unified Element the test must compare with one of its own, it reads once instead of retrying, and it records no User Step a reader can follow.
- **A page state, `assertThat(page).isInFullScreen()`.** Rejected: the Unified Report's check is which element is in full screen, the player rather than the video, and a check on a Wrapper says that. A test that only needs "nothing is in full screen" checks the component it put there with `isNotFullScreen()`.
- **`doesNotHaveFocus()`.** Left out for now: where focus moved to is what a test checks, and that is a `hasFocus()` on the component it moved to.
- **Focus by containment (`:focus-within`).** Rejected: a dialog or a section around a focused button would have focus, and the Help check could not tell the title from the close button.

## Consequences

- The Unified Report's tests check that Help opens on its title and Esc returns focus to the Help button, and that the player is the page's full screen as it enters it, moves from step to step, and leaves it, as its raw tests did.
- `UnifiedElement` has `hasFocus()` and `isFullScreen()`: an adapter outside this repository implements them.
- A Custom Wrapper that declared a `focus()` of its own keeps it: its method overrides the default.
