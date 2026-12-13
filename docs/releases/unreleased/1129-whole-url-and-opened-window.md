---
section: New
---
- **The whole URL, and the window a link opens** ([#1129](https://github.com/parttio/unified-testing-tool/issues/1129)):
  `assertThat(page).hasUrl(..)`, `hasUrlContaining(..)`, `hasUrlMatching(..)` and `hasFragment(..)` check the page's
  whole address as the browser shows it, also a page outside the Base URL and the fragment, in a browser
  (`@RequiresBrowser`). `page.windowOpenedBy(() -> link.click())` returns the window the action opens, such as by a
  link with `target="_blank"`, on every Testing Tool but Vaadin 8, after the User Step `see window 2 open`
  ([ADR 0047](../adr/0047-a-test-checks-the-whole-url-and-follows-a-link-into-the-window-it-opens.md)).
