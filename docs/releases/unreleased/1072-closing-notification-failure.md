---
section: Fixed
---
- **A check on a notification that closes while it waits** ([#1072](https://github.com/parttio/unified-testing-tool/issues/1072)):
  in a browser, `assertThat(notification).hasText(..)` on a notification whose duration ran out during the wait failed
  as *Expected exactly one notification, found none*, after waiting twice the timeout, and its *Changed by* said the
  click changed nothing. It now fails as on Browserless, on the text the notification showed (*Expected notification
  to have text “Total: 37.20 €”, found “Total: 34.20 €”*), with the notification under the click's View Changes. Any
  check whose target goes away after it was found now waits one timeout and says what it found before.
