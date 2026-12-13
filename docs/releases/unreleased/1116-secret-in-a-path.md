---
section: Fixed
---
- **A secret in a path is masked in the failure evidence too** ([#1116](https://github.com/parttio/unified-testing-tool/issues/1116)):
  `page.navigate("review?token=" + page.secret(token))` already read `open “review?token=••••”` in the User Steps.
  Browserless's component tree, `failure.tree.txt`, starts with the page's location, and showed the token; it now
  hides it, as the User Steps do. The guide shows how to pass a magic link's or a signed URL's token through
  `page.secret(..)`.
