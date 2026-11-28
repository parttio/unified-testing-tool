---
section: Changed behaviour
---
- **A login password is hidden where it is written, not searched for**
  ([#683](https://github.com/parttio/unified-testing-tool/issues/683)): `UnifiedLogin.login(..)` still never writes
  the password, but the reports no longer mask it as a substring of every text. A seeded user whose password is its
  user name now reads `sign in as “admin” in login` instead of `sign in as “••••” in login`, and “Administration”
  no longer reads “••••istration”. A password the application itself echoes in a log line or an error shows there;
  values passed through `page.secret(..)` are still masked everywhere
  ([ADR 0025](../adr/0025-a-login-password-is-hidden-where-it-is-written-not-searched-for.md)).
