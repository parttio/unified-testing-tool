---
section: Fixed
---
- **The Unified Report's names read as a user sees them** ([#1117](https://github.com/parttio/unified-testing-tool/issues/1117)):
  text that the page shows apart no longer runs together in the DOM. Examples: "To do 1 left", not "To do1 left";
  "1. Understand What went wrong"; a step's text and its time. The "?" before each hint, and before Help, is drawn
  by CSS, so it is no longer part of the text. A screen reader, and a test that reads the report's text, get the
  words the page shows. The page looks the same.
