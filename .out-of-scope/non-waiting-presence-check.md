# A presence check that doesn't wait

The Unified API has no boolean or non-waiting presence check, such as `exists()`, `isPresent()`, `isPresentNow()` or `ifPresent(..)` on a lookup, and will not get one.

## Why this is out of scope

The request came from a migrated suite that wanted to branch: "is the English 'Apply filters' button there, or the German one?", and "is the dialog gone?". Looking closer, the tests wanted to **wait**, not to branch:

- A check that something closed or went away is a waiting assertion: `isClosed()` on a dialog, confirm dialog, login overlay or notification, `doesNotExist()`, `hasCount(0)` or `isHidden()` ([Assertions and waiting](../docs/guide/assertions-and-waiting.md#check-that-a-dialog-or-notification-closed)). A boolean read at once races the server: in a browser, the page updates a moment after the server answers, so the answer depends on timing.
- A test knows which language or state it set up, so a branch on what is there right now hides a test that doesn't know its own data. When a test truly needs to read what is there now, `page.find(X).all()` reads the matches at once, without waiting, and `all().isEmpty()` answers. It is documented for loops, and is enough for the rare branch.

A second way to find components, with its own name and its own rule (no waiting), would be one more thing to choose between for every check, and the one that races. The spec says "There is no boolean `exists()`" ([5. Waiting](../docs/spec/05-waiting.md#counts-and-absence)), and keeps saying it.

## What to do instead

- Check that an overlay closed with `assertThat(overlay).isClosed()`, preferably on a filtered lookup (`withHeaderTitle(..)`, `withText(..)`).
- Check that a component is gone with `doesNotExist()` or `hasCount(0)`, and that it is no longer shown with `isHidden()`.
- Wait for anything else with `page.waitUntil(..)`; a condition over `all()` is retried as a whole until it holds.
- Read what is there now with `all()`, knowing that it doesn't wait.

## Prior requests

- #687: "Reliable 'closed' checks for overlays: isClosed() passes when several dialogs match; Notification has no isClosed(); waitUntil over all()" (first filed as a request for a presence check that doesn't wait, for branching)
