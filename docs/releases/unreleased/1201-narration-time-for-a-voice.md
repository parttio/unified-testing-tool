---
section: Changed behaviour
---
- **Product Videos leave time for the voice** ([#1201](https://github.com/parttio/unified-testing-tool/issues/1201)):
  `narrate(text)` holds a line long enough for a synthetic voice to say it, not only to read it. "Own average 12.5
  cents, market 13.5: an impact of minus 1 cent per kWh." was held 4.3 s and is now held 7.5 s. Lines with numbers or
  long words are held longer, also in a video without a voice; `narrate(text, hold)`, callouts and title cards don't
  change. `ProductVideo.narrationTime(text)` gives the time.
