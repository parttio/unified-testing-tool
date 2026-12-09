---
section: Fixed
---
- **A password field's named keys, text and CSS values read in clear** ([#991](https://github.com/parttio/unified-testing-tool/issues/991), [#1016](https://github.com/parttio/unified-testing-tool/issues/1016)):
  on a password field, `pressKey("Enter")` reads `press “Enter” on password field “Password”` instead of `“••••”`,
  and so does any key that types no character (`Tab`, `ArrowDown`, `Control+A`). A key that types one (`a`,
  `Shift+A`) could be part of the password and still reads `••••`, in its step and in its failure. `hasText(..)`,
  `hasTextContaining(..)` and `hasCssValue(..)` read as they are, as their failures already did: an element's text
  never holds what was typed, and a CSS value is the application's styling.
