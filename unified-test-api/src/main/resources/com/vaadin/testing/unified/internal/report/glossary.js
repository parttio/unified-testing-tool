/*
 * The Unified Report's glossary (#1084, ADR 0041): the words the report uses, in plain words for its readers. The
 * report underlines a word of this list where its own text uses it, shows the definition on hover and focus, and lists
 * them all in its Help panel. One place for each definition: a test fails when the report marks a word that has no
 * entry here.
 *
 * A classic script, as the report's others are: a page opened from a file can load no module and fetch no JSON. Its
 * value is JSON, so a test can read it: each entry has its word (term), the name the project's code and guide give it
 * when that is another (also), and its definition (def).
 */
window.unifiedGlossary = [
  {"term": "Test", "also": "",
   "def": "One test method: a user’s way through the app, written as steps. “CheckoutTest › pays” is one test."},
  {"term": "Step", "also": "User Step",
   "def": "One thing a test does as a user would: open a view, click a button, fill a field, or check what the page shows. Numbered from 1."},
  {"term": "Testing Tool", "also": "",
   "def": "What drove the app in this run: Playwright, Selenium or Browserless (no browser). The same test runs on each."},
  {"term": "What the test could find", "also": "Findable View",
   "def": "The components a test could find on the page at a step, one per line, by the names a user sees, with the code that finds each. A step can use only what is listed."},
  {"term": "Step Target", "also": "",
   "def": "The component a step acted on or checked: outlined on the screenshot and in the video."},
  {"term": "Replay", "also": "",
   "def": "Running a test again up to a step and holding there, so you can look at the real page, try a step, and go on."},
  {"term": "Recheck", "also": "",
   "def": "Running a To-do’s tests again after you change the code, to see whether the To-do is done."},
  {"term": "To-do", "also": "",
   "def": "Something this run asks you to do, in the order to do it: fix a failing test, make a test check something, name controls."},
  {"term": "Later", "also": "",
   "def": "Something worth doing that breaks nothing now, such as tests that end without checking anything. Not a To-do yet."},
  {"term": "Proves nothing", "also": "",
   "def": "A test that passes but may not check what it should: a step changed nothing, or nothing checks what it changed."},
  {"term": "Unnamed controls", "also": "Unnamed Control",
   "def": "Fields, buttons or dialogs with no label or text a user can read. Someone using a screen reader can’t tell what they are, and a test can’t name them either."},
  {"term": "Layout Finding", "also": "",
   "def": "Something wrong with the layout at a screen size: the page scrolls sideways, a component is cut off out of reach, or controls overlap."},
  {"term": "Reference", "also": "",
   "def": "The run the others are compared with, shown first: Vaadin 8 in a Parity Check, else Browserless when it ran; at several Viewports, the widest."},
  {"term": "Parity Check", "also": "",
   "def": "Running the same tests, unchanged, on the old Vaadin 8 app and on the app migrated from it, to show that a user can do the same things with the same results."},
  {"term": "Viewport", "also": "screen size",
   "def": "The size of the page a test ran at, width × height, such as 1280 × 720 or a phone’s 390 × 844."},
  {"term": "Review Server", "also": "",
   "def": "A small server you start in your project (mvn unified:review, or ./gradlew unifiedReview) that shows this report and runs its buttons for you: rechecks, videos and Replays."},
  {"term": "Video", "also": "Video Walkthrough",
   "def": "A recording of a test in the browser, with its steps as chapters and each step’s target outlined. Recorded with -Dvaadin.testing.video=on."}
];
