---
section: Fixed
---
- **A password field's error message and label read in clear** ([#944](https://github.com/parttio/unified-testing-tool/issues/944)):
  `assertThat(passwordField).hasErrorMessage(..)` and `hasLabel(..)` read
  `see password field “Password” with error message “need 6 or more chars…”` in the User Steps and their JSON, on
  every Testing Tool, instead of `“••••”`. Only what is typed into a password field, and a check of its value, still
  read `••••`; `page.secret(..)` values are still masked wherever they occur
  ([Secret values](../spec/12-readable-tests.md#user-steps)).
