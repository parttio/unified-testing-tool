---
section: Fixed
---
- **A failed property check hides a password** ([#990](https://github.com/parttio/unified-testing-tool/issues/990)):
  on a password field, a failed `hasProperty(..)` reads `“••••”` for both the expected and the found value, whatever
  the property, as `hasValue(..)` and the User Step already do. The password no longer reaches the exception message,
  `user-steps.json`, `user-steps.txt` or `summary.json`. Label, error message and helper text checks still show
  their text.
