---
section: New
---
- **Wrappers for a native input and a video** ([#1128](https://github.com/parttio/unified-testing-tool/issues/1128), [ADR 0050](../adr/0050-a-native-input-and-a-video-are-wrappers-of-their-own.md)):
  `UnifiedNativeInput` is a plain `<input>` a user types into, such as Flow's `Input`, found by its accessible name,
  placeholder or label, read as "text field" in the User Steps and listed in the Findable View with its value;
  `withLabel(..)` now reads a native form field's `<label>`s on every Testing Tool. `UnifiedVideo` is a plain
  `<video>`: its source on every Testing Tool, and in a real browser `assertThat(video).isLoaded()`, its length,
  position and `seek(seconds)`. `@UnifiedComponent(selector)` takes `:not([attribute="value"])`
  ([components](../guide/components.md#video)).
