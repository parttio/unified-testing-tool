---
section: Changed behaviour
---
- **A custom filter's arguments are written as Java strings**
  ([#1166](https://github.com/parttio/unified-testing-tool/issues/1166)): a filter built from `where(..)`, such as
  `withHeaderTitle(..)`, reads in a lookup failure and in the step code with its argument as Java writes it, so a
  backslash or a quote in it can be pasted back and run again in the Unified Console and Replay. A custom filter that
  rejects its argument before it reads the page, such as a pattern a browser would read otherwise, fails as a plain
  call, as a core filter does, and no longer reports a failed User Step.
