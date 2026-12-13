---
status: accepted
---

# A native input and a video are Wrappers of their own

The Unified Report has a plain `<input>`, the lookup field of a held Replay, and a `<video>`, the player of its Video tab and of Test details (#1128, found porting its tests, ADR 0043). Applications have them too: Flow's `Input`, and a video an `Html` or an add-on renders. The library had no Wrapper for either, so the port used two stopgap Custom Wrappers. The input's steps read "text input", it wasn't in the Findable View, and its value made no View Change. The video was waited for with `page.waitUntil(..)`, which records no User Step, so the step that recorded the video was left Not asserted. ADR 0043 already decided that native elements are the library's to support, and Flow's split between `Button` and `NativeButton` gave `UnifiedNativeButton`. This ADR applies that decision to the input and the video, and leaves the other native form fields, `img`, `table` and `details` to #1115.

## Decisions

- **`UnifiedNativeInput` is a plain `<input>` a user types text into.** Its name follows `UnifiedNativeButton`: Flow calls it `Input`, and "Native" tells it apart from the Vaadin fields, which `UnifiedTextInput` already names. It is not a `UnifiedTextField`, which has a helper text and validation that a plain input doesn't have. It has `setValue`, `clear`, `getValue`, `getPlaceholder` and `getType`, and the checks `hasValue` and `isEmpty`.
  - **Its User Steps read as a text field's** (`kind = "text field"`): `fill text field “Note for the shop” with “Organic only”`.
  - **The `<input>`s no text is typed into are left out**: `checkbox`, `radio`, `file`, `range`, `color`, `password`, `hidden`, `submit`, `reset`, `button` and `image`. A checkbox listed as a text field would be wrong, and a password's value would reach the User Steps and the Findable View in clear. They can get Wrappers of their own in #1115. A `UnifiedNativePasswordField` would be a secret by its name, as the Vaadin one is. A lookup compares a `type` as written, in lower case, as Flow writes it. The Findable View reads it in any case, so it never shows the value of a `type="Password"`.
  - **A Vaadin field's own `<input slot="input">` is left out too.** A browser has it in the field's light DOM, and Browserless has no such element, so a lookup would find it on one Testing Tool only.
  - **`@UnifiedComponent(selector)` takes `:not([attribute="value"])`**, so that every Testing Tool leaves those types out the same way. It is a `WITHOUT_ATTRIBUTE` filter with a value: the element's attribute is not that value, or it has none. A browser checks it in the page, as it checks `Anchor`'s `:not([router-link])` today.
  - **It is listed in the Findable View, with its value**, among the fields, so that typing into it is a View Change. A later `hasValue` reads it.
- **`withLabel(..)` reads a native form field's `<label>`s on every Testing Tool:** the labels around it and those `for` its id, joined, as the browser's `labels` gives them, for an `<input>` (but a hidden one), a `<select>` or a `<textarea>`. It comes after the field's `label` property and the FormLayout item's label. The Findable View names the field by it. A native field's label is its `<label>`, and the select and textarea Wrappers of #1115 inherit it.
- **`UnifiedVideo` is a plain `<video>`**, found by its accessible name, id or test id.
  - `getSource()` is its `src`, or its first `<source>`'s, as the page gave it. It reads the same on every Testing Tool.
  - `assertThat(video).isLoaded()` checks `readyState` ≥ 1: the browser knows its length and size, so it can play. The check retries, and its User Step reads `see video loaded`.
  - `getDuration()`, `getCurrentTime()`, `isPaused()` and `isSeeking()` read once, as any getter does.
  - `seek(seconds)` moves it, as dragging its position does. It is a User Step, `seek to “0.6” s in video “…”`, so a page that follows the video, as the report's step list does, makes a View Change.
  - **What a playing video knows needs a real browser.** Browserless plays no media, so `isLoaded()`, the reads of its position and length, and `seek(..)` fail there, asking for `@RequiresBrowser`, as `isFullScreen()` does. Its source and the checks of every Wrapper work there.
  - **Listed in the Findable View, not as a component a user acts on.** A user watches it through the page's own controls, and a video with no name is not an Unnamed Control.

## Considered Options

- **One `UnifiedNativeInput` for every `<input>` type.** Rejected: a checkbox would read as a text field, and a password's value would be shown.
- **The type list as a filter in code, not in the selector.** Rejected: the selector is what every Testing Tool already applies to a Wrapper's lookup. `:not(..)` is the one negation it lacked, and Custom Wrappers can use it too.
- **`UnifiedNativeInput` extends `UnifiedTextInput`.** Rejected: that contract brings `getLabel()`, `getHelperText()`, `isInvalid()` and `getErrorMessage()`, read from a Vaadin field's properties, which a plain input doesn't have.
- **`UnifiedAudio` alongside the video.** Left out for now: neither the report nor the cases found need it. It would share the video's reads, and can follow when an application needs it.
- **`play()` and `pause()`.** Left out: a user plays a video through the page's controls, which are its buttons, and the report's tests press those.
- **`hasDuration(..)` or `hasCurrentTime(..)` checks.** Left out for now: the report's checks compare with a tolerance, and a `page.waitUntil(..)` on the reads says that once the video is loaded.

## Consequences

- The Unified Report's tests use `UnifiedNativeInput` and `UnifiedVideo`. The stopgaps `NativeTextInput` and `NativeVideo` are gone. The video's tests check that it has loaded, as the Direct Tests it was ported from waited for, with a check, not a wait outside the Unified API.
- `Filter`'s `WITHOUT_ATTRIBUTE` may carry a value: an adapter outside this repository checks it as "not this value".
- A native `<input>`, `<select>` or `<textarea>` that a test found with `UnifiedContainer` or a Custom Wrapper now has a label for `withLabel(..)` and the Findable View.
