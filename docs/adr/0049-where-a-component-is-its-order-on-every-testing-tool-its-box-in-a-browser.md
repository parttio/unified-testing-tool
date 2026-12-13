---
status: accepted
---

# Where a component is: its order on every Testing Tool, its box in a browser

A Unified UI Test could check what a component shows, but not where it is: neither which of two components comes first, nor where a component is drawn. The Unified Report checks both (#1136, found porting its tests, ADR 0043). The Step Target's box is drawn over a screenshot or the video, at fractions of it, and must land on the step's component at any size. In full screen the video is bigger, and its stage has the video's shape, with no letterbox. The filter of what a PR changed comes before the To-dos. Any application can draw a box over a picture or a map, lay a panel out bigger in one mode than another, or put one part before another for a screen reader and the keyboard. A raw test read `boundingBox()` and `compareDocumentPosition`. The port could only read the box's inline style (`left: 10%`), which says what the page asked for, not where the box landed, and it dropped the order and the size.

## Decisions

- **`assertThat(wrapper).isBefore(other)` on every Wrapper, on every Testing Tool.** The component comes before the other in the page's document order: it starts earlier, and neither is inside the other. It retries until the timeout, and its User Step reads `see paragraph (id “changed-filter”) before list (id “todos”)`. A failure says where it is instead: `after`, or `inside or around it`.
  - In a browser, each element is followed up through shadow roots to their hosts, so that elements in different shadow trees compare as the hosts they lie in. Where the two meet, a host's shadow root, its own parts, comes before its light children. This is document order, not the flattened tree: a slotted child may render between a host's parts. Elements apart from the page are in no order.
  - Browserless reads the order of the server-side elements, which is the browser's for components added as children. A virtual child (`appendVirtualChild`) comes after its parent's children: a browser puts it where its client-side code does, which the server doesn't know.
- **`assertThat(wrapper).isPlacedAt(other, left, top, width, height)`.** The component's box is at these fractions of the other's: `isPlacedAt(video, 0.25, 0.5, 0.5, 0.25)`. The tolerance is a pixel and a half on its left and top edges, its width and its height, because browsers round a box to device pixels (the raw test's own tolerance). It retries until the timeout, and its User Step reads `see span (class name “target”) at left 25%, top 50%, 50% × 25% of video`. A failure shows where the box is, in fractions and in pixels. Needs a real browser (`@RequiresBrowser`).
- **`UnifiedElement.getBox()`, a read.** Where the element is drawn: its border box (`getBoundingClientRect()`), in CSS pixels from the Viewport's top left, as a `Box` record. Read once, not retried, as `getText()` is: for what no check says, such as a size before and after, or a shape. On the Unified Element only, not on every Wrapper: a Custom Wrapper may already have a `getBox()` of its own, as the report's stopgap had. Needs a real browser.
- **`UnifiedElement.isBefore(other)`** is what the check reads. An adapter outside this repository implements it and `getBox()`.

## Considered Options

- **`isInside(other)`.** Left out for now: the report's checks are where inside, at which fractions, and `isPlacedAt(..)` says that. A test that only needs "inside" reads both boxes.
- **Order in the flattened tree, slots followed.** Left out for now: none of the cases found needs it, and the script would grow for every kind of slot.
- **`isAfter(other)`.** Left out: a test names the pair in reading order, `assertThat(first).isBefore(second)`.
- **Only `getBox()`, with the test comparing the numbers.** Rejected for the box over a picture: it reads once, records no User Step, and every test would repeat the tolerance. It stays for sizes, which no general check would cover.
- **A box relative to another as a read, `getBox(other)`.** Rejected: `Box.within(outer)` gives the fractions from two reads, and the check is `isPlacedAt(..)`.
- **`isAt(other, ..)`.** Rejected: `assertThat(page).isAt(View.class)` already checks which view is shown, and the Parity Check's style rule flags it.
- **Order by `compareDocumentPosition` alone.** Rejected: elements in different shadow trees are disconnected for it, and the answer would be arbitrary.
- **Order unsupported on Browserless.** Rejected: the server-side elements are the page's order, and a test of where a filter sits runs on Browserless too.

## Consequences

- The Unified Report's tests check that the Step Target lands on its screenshot and on the video, in full screen too, that the full screen's video is bigger and has the video's shape, and that the PR filter comes before the To-dos, as its raw tests did. The stopgap Custom Wrapper `StepTarget` is gone.
- `UnifiedElement` has `getBox()` and `isBefore(..)`: an adapter outside this repository implements them.
- A size depends on the Viewport. The report's full screen is bigger than its column only on a screen taller than the column is wide, so that test runs at the raw test's 1400 × 900.
