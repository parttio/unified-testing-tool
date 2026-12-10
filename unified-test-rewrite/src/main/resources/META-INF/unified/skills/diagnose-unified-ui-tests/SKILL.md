---
name: diagnose-unified-ui-tests
description: Answer a Test Diagnosis request, `Run the Test Diagnosis in target/unified-review/requests/<n>.md`, from the Review Server of Unified UI Tests. Finds why one scenario fails or proves nothing, changes no file, and writes the answer as a JSON file the person's review page shows.
---

# Diagnose a Unified UI Test

A person reviewing a run of Unified UI Tests clicked *Ask your AI Agent* on the Review Server's page. The server wrote a **request**, `target/unified-review/requests/<n>.md` (`build/unified-review/` on Gradle), and the person pasted its path to you. Your job is a **Test Diagnosis**: why this one scenario fails or proves nothing, read from its code and its evidence, ending in a decision the person makes. You are the diagnostician; the person is the one who changes the code.

The page shows your answer as soon as its file is there, marked as yours. The person reads it, picks an option, and the server applies that option's patch only on their click.

## Steps

1. **Read the request**, whole. It names the scenario, its evidence files, the session's history for it, the file to write the answer to, and the request's number. Those names and paths are the inputs of every step below; paths are from the checkout's root. Done when you can say which test, how it ended, and where the answer goes.
2. **Read the evidence**, in the request's order: `user-steps.txt` first (the User Steps in words, what each changed, the failure under its step, with `Expected`, `Found`, `Nearby`, `Did you mean` and the server log lines), then `failure.view.txt` (what the test could find on the page when it failed), then the rest it lists. The session's history says whether it failed again here and what changed between runs: `passes now, with nothing changed` is a flaky test, `a new failure` was broken by a change in this session. Done when you can say, in the page's own words, what the test expected and what was there.
3. **Read the code**: the test's code, which the request names, and the application code it drives: the view, its components and the services behind the failing step. Follow each name from the failure to where it is made. Write down every file you open: they are your `filesRead`. Done when you can point at the line that makes the page differ from what the test expects, or at the test line that checks nothing.
4. **Decide who is wrong**, the test or the application, from what the code and its names say the feature should do. A label renamed on purpose makes the test wrong; a button that stopped saving makes the application wrong; a test that ends without a check proves nothing. When the code can't tell you, that is the person's question. When the evidence leaves it open, Replay the scenario before the failing step with the request's Replay line and look at the held page, as the `write-unified-ui-tests` skill says under *Replay a failure*, and end the Replay. Done when you have a cause, and a question only the person can answer.
5. **Write the options.** Each is one way to decide the question, with a `patch` where the change is yours to propose: a unified diff, as `git diff` writes it, with paths from the checkout's root, that `git apply --check` accepts on the working tree as it is now. Make each patch by working out the edit, never by editing the file: write the diff by hand, or copy the file to a scratch directory outside the checkout, edit the copy, and `git diff --no-index` the two, then put the checkout's paths in its headers. An option that is a question for someone else, or a change too wide for one patch, has `"patch": null` and says why in its note. Done when every option either has a patch you checked with `git apply --check` (from the checkout's root, the diff in a scratch file outside it), or says why it has none.
6. **Write the answer** to the file the request names, `target/unified-review/diagnoses/<scenario>.json`, in the format below, as one file. Write it in one go: write a scratch copy outside the checkout and move it in, so the page never reads half a file. Then check it: it parses as JSON, `request` and `scenario` are the request's, and every key the format requires is there. Done when the file is there and checks.
7. **Tell the person** in one or two sentences: the cause, the question, and that the answer is on their page.

Change no file of the project at any step: no test, no view, no build file, no commit, no stash. The server compares the working tree when the request was written with the one when your answer arrives, and shows every file you changed to the person, with its diff, beside your answer. Your only write is the answer file, and scratch files outside the checkout.

## The answer's format

```json
{
  "schemaVersion": 1,
  "request": 3,
  "scenario": "CheckoutTest/pays/",
  "finding": "After Pay, CheckoutView opens the receipt in a Dialog (CheckoutView.java:88); the test looks for the text “Receipt” on the page, which the dialog's overlay holds once it opens. The step fails because it runs before the dialog is there.",
  "filesRead": ["src/test/java/demo/CheckoutTest.java", "src/main/java/demo/CheckoutView.java"],
  "question": "Is the receipt in a dialog on purpose?",
  "options": [
    {
      "label": "Yes: check the receipt in the dialog",
      "patch": "diff --git a/src/test/java/demo/CheckoutTest.java b/src/test/java/demo/CheckoutTest.java\n--- a/src/test/java/demo/CheckoutTest.java\n+++ b/src/test/java/demo/CheckoutTest.java\n@@ -30,1 +30,1 @@\n-        assertThat(page.find(UnifiedText.class).withText(\"Receipt\")).exists();\n+        assertThat(page.find(UnifiedDialog.class).find(UnifiedText.class).withText(\"Receipt\")).exists();\n",
      "note": "The test follows the view; nothing else changes."
    },
    {
      "label": "No: show the receipt inline again",
      "patch": null,
      "note": "A change to CheckoutView, reverting a1b2c3d; its owner decides."
    }
  ],
  "otherDecisions": ["The test checks no total: the order's amount is never asserted."]
}
```

| Key | What it holds |
|---|---|
| `schemaVersion` | `1` |
| `request` | the request's number, from its title |
| `scenario` | the scenario's evidence directory, exactly as the request names it |
| `finding` | the cause, in a few sentences: what happens, where in the code (file and line), and why the test sees it. Backticks mark code |
| `filesRead` | every file you read, at least one, paths from the checkout's root |
| `question` | the one decision the person makes |
| `options` | one to six, each with `label` (the choice, in a few words), `note` (what it changes and what it costs; may be `""`), and `patch` (a unified diff string, or `null`) |
| `otherDecisions` | optional: anything else worth deciding you saw on the way, one text each |

A file that is not JSON, misses a required key, names another request or scenario, or has a patch that names a file outside the checkout, is shown to the person as its text, with no options. Write it again, whole, and the page shows the new one.
