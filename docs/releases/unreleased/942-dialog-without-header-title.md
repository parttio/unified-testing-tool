---
section: Fixed
---
- **Dialogs, details and logins in a Template** ([#942](https://github.com/parttio/unified-testing-tool/issues/942)):
  a Template's `describe()` left out every dialog, confirm dialog, details, accordion panel and login, with
  `Not listed: dialog (NullPointerException: …)`, as in Bakery's storefront. They are listed again. A dialog without a
  header title, inside a Template or not, now reads `dialog (no name; id “order”)`, an accessibility finding like a
  field or button without a name.
