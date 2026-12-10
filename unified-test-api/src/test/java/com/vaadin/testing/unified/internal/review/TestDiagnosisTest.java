package com.vaadin.testing.unified.internal.review;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The Test Diagnosis format (ADR 0040, #1048): what an AI Agent's answer must hold to be shown with its decision. */
class TestDiagnosisTest {

    static final String SCENARIO = "SignUpTest/registers/";

    /** A well-formed answer to request 1: one option with a patch, one without. */
    static String answer(String scenario, int request) {
        return answer(scenario, request, PATCH);
    }

    /** The patch of the first option, as JSON: the label in the test changed. */
    static final String PATCH = "\"diff --git a/app/src/test/java/demo/SignUpTest.java b/app/src/test/java/demo/SignUpTest.java\\n"
            + "--- a/app/src/test/java/demo/SignUpTest.java\\n+++ b/app/src/test/java/demo/SignUpTest.java\\n"
            + "@@ -1,3 +1,3 @@\\n class SignUpTest {\\n-    String label = \\\"E-mail\\\";\\n+    String label = \\\"Email\\\";\\n }\"";

    static String answer(String scenario, int request, String patch) {
        return """
                {
                  "schemaVersion": 1,
                  "request": %d,
                  "scenario": "%s",
                  "finding": "The button was renamed to “Sign up” in SignUpView; the test still looks for “Register”.",
                  "filesRead": ["app/src/test/java/demo/SignUpTest.java", "app/src/main/java/demo/SignUpView.java"],
                  "question": "Was the rename on purpose?",
                  "options": [
                    {"label": "Yes: change the test", "patch": %s, "note": "The test follows the view."},
                    {"label": "No: rename the button back", "patch": null, "note": ""}
                  ],
                  "otherDecisions": ["The test checks no confirmation e-mail."]
                }
                """.formatted(request, scenario, patch);
    }

    @Test
    void aWellFormedAnswerIsReadWithItsDecision() {
        TestDiagnosis.Read read = TestDiagnosis.read(answer(SCENARIO, 1), SCENARIO, 1);

        assertTrue(read.valid(), read.errors().toString());
        TestDiagnosis d = read.diagnosis();
        assertEquals("Was the rename on purpose?", d.question());
        assertEquals(2, d.options().size());
        assertTrue(d.options().get(0).patch().endsWith("}\n"), "a patch ends with a newline, as git apply needs");
        assertNull(d.options().get(1).patch());
        assertEquals(List.of("The test checks no confirmation e-mail."), d.otherDecisions());
        assertEquals(2, d.filesRead().size());
    }

    @Test
    void otherDecisionsAreOptional() {
        String json = answer(SCENARIO, 1).replaceAll(",\\s*\"otherDecisions\": \\[[^]]*\\]", "");
        TestDiagnosis.Read read = TestDiagnosis.read(json, SCENARIO, 1);
        assertTrue(read.valid(), read.errors().toString());
        assertEquals(List.of(), read.diagnosis().otherDecisions());
    }

    @Test
    void anAnswerNotInTheFormatSaysWhy() {
        assertEquals(List.of("not a JSON object"), TestDiagnosis.read("[]", SCENARIO, 1).errors());
        assertTrue(TestDiagnosis.read("The cause is …", SCENARIO, 1).errors().get(0).startsWith("not JSON"));
        assertEquals(List.of("request is not 2, the request it answers"),
                TestDiagnosis.read(answer(SCENARIO, 1), SCENARIO, 2).errors());
        assertEquals(List.of("scenario is not \"MenuTest/opens/\", the scenario of the request"),
                TestDiagnosis.read(answer(SCENARIO, 1), "MenuTest/opens/", 1).errors());

        List<String> errors = TestDiagnosis.read("""
                {"schemaVersion": 2, "request": 1, "scenario": "%s", "finding": " ", "filesRead": [],
                 "options": [{"label": "Yes", "note": "n"}, {"label": "No", "patch": 3, "note": null}, "maybe"]}
                """.formatted(SCENARIO), SCENARIO, 1).errors();
        assertEquals(List.of("schemaVersion is not 1", "finding is not a text", "question is not a text",
                "filesRead is not a list of at least one text",
                "options[0].patch is missing: a unified diff, or null for an option with no change to apply",
                "options[1].note is not a string", "options[1].patch is not a unified diff or null",
                "options[2] is not an object"), errors);
        assertFalse(TestDiagnosis.read(answer(SCENARIO, 1).replace("\"options\": [", "\"options\": [], \"x\": ["),
                SCENARIO, 1).valid());
    }

    @Test
    void aPatchThatChangesAFileOutsideTheCheckoutIsNotInTheFormat() {
        String json = answer(SCENARIO, 1, PATCH.replace("a/app/src/test", "a/../elsewhere").replace("b/app/src/test", "b/../elsewhere"));
        List<String> errors = TestDiagnosis.read(json, SCENARIO, 1).errors();
        assertEquals(1, errors.size(), errors.toString());
        assertTrue(errors.get(0).startsWith("options[0].patch: the patch changes a file outside the checkout"), errors.get(0));
        assertEquals(List.of("options[0].patch names no file: it is not a unified diff"),
                TestDiagnosis.read(answer(SCENARIO, 1, "\"use Email\""), SCENARIO, 1).errors());
    }
}
