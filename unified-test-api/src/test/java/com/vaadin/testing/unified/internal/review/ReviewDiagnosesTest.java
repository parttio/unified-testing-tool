package com.vaadin.testing.unified.internal.review;

import static com.vaadin.testing.unified.internal.review.ReviewRun.PROFILE;
import static com.vaadin.testing.unified.internal.review.ReviewRun.SIGN_UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.steps.WorkingTree;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A Test Diagnosis asked for in a review (ADR 0040, #1048), in a real git checkout: the request the server writes, the
 * answer it watches for, the files the AI Agent changed though it was told not to, and an option's patch applied on
 * the person's click. The server starts no AI Agent: the test writes the answer, as the AI Agent would.
 */
class ReviewDiagnosesTest {

    @TempDir
    Path project;
    Path module;
    Path evidence;
    Path review;
    ReviewCommands commands;
    ReviewJobs jobs;
    ReviewDiagnoses diagnoses;

    static final String TEST_FILE = ReviewPatchTest.TEST_FILE;

    @BeforeEach
    void checkout() throws Exception {
        module = Files.createDirectories(project.resolve("app"));
        Files.createDirectories(project.resolve(TEST_FILE).getParent());
        Files.writeString(project.resolve(TEST_FILE), "class SignUpTest {\n    String label = \"E-mail\";\n}\n");
        git("init", "-q");
        git("add", ".");
        git("-c", "user.name=t", "-c", "user.email=t@example.com", "commit", "-q", "-m", "first");
        // the evidence and the review are not ignored here: the review's own files never count as the AI Agent's
        evidence = ReviewRun.write(module.resolve("target/surefire-reports/unified-evidence"));
        Files.writeString(evidence.resolve(SIGN_UP).resolve("user-steps.txt"), "1. open “/sign-up”\n2. click “Register”\n");
        review = module.resolve("target/unified-review");
        commands = ReviewCommands.read(evidence, module, project, "1.2.3");
        jobs = new ReviewJobs(review.resolve("session"), module, commands, evidence, ReviewJobs.PROCESS);
        diagnoses = new ReviewDiagnoses(review, evidence, commands, jobs, module, WorkingTree::of, 0);
    }

    @AfterEach
    void stop() {
        jobs.shutdown();
        diagnoses.close();
    }

    private String git(String... args) throws IOException, InterruptedException {
        List<String> words = new java.util.ArrayList<>(List.of("git", "-C", project.toString()));
        words.addAll(List.of(args));
        Process p = new ProcessBuilder(words).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        assertEquals(0, p.waitFor(), out);
        return out;
    }

    private Path answer() {
        return review.resolve(ReviewDiagnoses.DIAGNOSES).resolve("SignUpTest.registers.json");
    }

    @Test
    void theRequestNamesTheScenarioItsEvidenceItsHistoryAndTheTask() throws Exception {
        Map<String, Object> asked = diagnoses.request(SIGN_UP);

        assertEquals(1, asked.get("request"));
        assertEquals("app/target/unified-review/requests/1.md", asked.get("requestFile"));
        assertEquals("Run the Test Diagnosis in app/target/unified-review/requests/1.md", asked.get("line"));
        assertEquals("app/target/unified-review/diagnoses/SignUpTest.registers.json", asked.get("answerFile"));
        assertEquals("waiting", asked.get("state"));
        String request = Files.readString(review.resolve("requests/1.md"));
        assertTrue(request.startsWith("# Test Diagnosis request 1\n"), request);
        assertTrue(request.contains("- Evidence directory in the run: `" + SIGN_UP + "`"), request);
        assertTrue(request.contains("- Test: `demo.SignUpTest#registers`"), request);
        assertTrue(request.contains("- Failed at User Step 2: click “Register”"), request);
        assertTrue(request.contains("- Failure: no button “Register”\n- Did you mean: `Sign up`"), request);
        assertTrue(request.contains("- The test's code: `" + TEST_FILE + "`"), request);
        assertTrue(request.contains("In `app/target/surefire-reports/unified-evidence/" + SIGN_UP + "`:\n\n- `user-steps.txt`: the User Steps in words"),
                request);
        assertTrue(request.contains("- `app/target/surefire-reports/unified-evidence/summary.json`: the run"), request);
        assertTrue(request.contains("## The session's history for it\n\nfailed in CI on 3f2a9c1\n"), request);
        assertTrue(request.contains("3. Change no file of the project."), request);
        assertTrue(request.contains("4. Write your answer to `app/target/unified-review/diagnoses/SignUpTest.registers.json`"), request);
        assertTrue(request.contains("\"request\": 1,\n  \"scenario\": \"" + SIGN_UP + "\""), request);
        assertTrue(request.contains(ReviewDiagnoses.SKILL), request);
        assertTrue(Files.isRegularFile(review.resolve("requests/1.json")), "the request's record, with its working tree");

        assertEquals(2, diagnoses.request(SIGN_UP).get("request"));
        assertThrows(IllegalArgumentException.class, () -> diagnoses.request("NotThere/"));
        assertThrows(IllegalArgumentException.class, () -> diagnoses.request("../outside/"));
    }

    @Test
    void aWellFormedAnswerIsShownWithItsDecisionAndNothingChanged() throws Exception {
        diagnoses.request(SIGN_UP);
        diagnoses.check();
        assertEquals("waiting", diagnoses.of(SIGN_UP).orElseThrow().get("state"));

        Files.writeString(answer(), TestDiagnosisTest.answer(SIGN_UP, 1));
        diagnoses.check();

        Map<String, Object> d = diagnoses.of(SIGN_UP).orElseThrow();
        assertEquals("answered", d.get("state"), d.toString());
        @SuppressWarnings("unchecked")
        Map<String, Object> diagnosis = (Map<String, Object>) d.get("diagnosis");
        assertEquals("Was the rename on purpose?", diagnosis.get("question"));
        assertEquals(List.of(), d.get("changed"), "the review's own files and the answer are not the AI Agent's changes");
        assertFalse(d.containsKey("diff"));
        assertEquals(List.of(d), diagnoses.list());
        assertTrue(diagnoses.of(PROFILE).isEmpty());
    }

    @Test
    void anAnswerNotInTheFormatIsShownAsTextWithNoOptions() throws Exception {
        diagnoses.request(SIGN_UP);
        Files.writeString(answer(), "The button was renamed. Change the test?");
        diagnoses.check();

        Map<String, Object> d = diagnoses.of(SIGN_UP).orElseThrow();
        assertEquals("malformed", d.get("state"));
        assertEquals("The button was renamed. Change the test?", d.get("text"));
        assertFalse(d.containsKey("diagnosis"));
        assertTrue(String.valueOf(d.get("errors")).contains("not JSON"), d.toString());
        assertThrows(IllegalArgumentException.class, () -> diagnoses.patch("SignUpTest.registers.json", 0));
    }

    @Test
    void theFilesTheAiAgentChangedAreShownWithTheirDiff() throws Exception {
        Files.writeString(project.resolve("app/notes.txt"), "before the request\n");
        diagnoses.request(SIGN_UP);
        // told to change nothing, it changed the test and left a file
        Files.writeString(project.resolve(TEST_FILE), "class SignUpTest {\n    String label = \"Email\";\n}\n");
        Files.writeString(project.resolve("app/Scratch.java"), "class Scratch {}\n");
        Files.writeString(answer(), TestDiagnosisTest.answer(SIGN_UP, 1));
        diagnoses.check();

        Map<String, Object> d = diagnoses.of(SIGN_UP).orElseThrow();
        assertEquals("answered", d.get("state"));
        assertEquals(List.of("app/Scratch.java", TEST_FILE), d.get("changed"), "notes.txt was there before the request");
        String diff = (String) d.get("diff");
        assertTrue(diff.contains("-    String label = \"E-mail\";\n+    String label = \"Email\";"), diff);
        assertTrue(diff.contains("+class Scratch {}"), diff);
        assertFalse(diff.contains("notes.txt"), diff);
        assertEquals(false, d.get("diffCut"));

        // a restarted review knows it: what changed was recorded when the answer arrived
        try (ReviewDiagnoses again = new ReviewDiagnoses(review, evidence, commands, jobs, module, WorkingTree::of, 0)) {
            Map<String, Object> read = again.of(SIGN_UP).orElseThrow();
            assertEquals(d.get("changed"), read.get("changed"));
            assertEquals(diff, read.get("diff"));
            assertEquals(2, again.request(SIGN_UP).get("request"), "numbering goes on");
        }
    }

    @Test
    void anAnswerLeftFromAnEarlierRequestWaitsForTheNewOne() throws Exception {
        diagnoses.request(SIGN_UP);
        Files.writeString(answer(), TestDiagnosisTest.answer(SIGN_UP, 1));
        Files.setLastModifiedTime(answer(), java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis() - 60_000));
        diagnoses.check();
        assertEquals("waiting", diagnoses.of(SIGN_UP).orElseThrow().get("state"));
    }

    @Test
    void theWatcherSeesTheAnswerArriveWithNoCall() throws Exception {
        try (ReviewDiagnoses watched = new ReviewDiagnoses(review, evidence, commands, jobs, module, WorkingTree::of, 50)) {
            watched.request(SIGN_UP);
            Files.writeString(answer(), TestDiagnosisTest.answer(SIGN_UP, 1));
            ReviewJobsTest.await(() -> Files.exists(review.resolve("requests/1.json"))
                    && uncheckedRead(review.resolve("requests/1.json")).contains("\"answer\""));
        }
    }

    private static String uncheckedRead(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    // ---------------------------------------------------------------- through the server

    @Test
    void theServerAsksAndAnOptionsPatchIsAppliedOnlyOnAClick() throws Exception {
        try (ReviewServer server = ReviewServer.start(evidence, review, commands, module, ReviewJobs.PROCESS, 0,
                Map.of("version", "1.2.3"))) {
            HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
            String base = "http://127.0.0.1:" + server.port();
            java.util.function.BiFunction<String, String, HttpResponse<String>> post = (path, body) -> {
                try {
                    return http.send(HttpRequest.newBuilder(URI.create(base + path)).header(ReviewServer.TOKEN_HEADER, server.token())
                            .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                            HttpResponse.BodyHandlers.ofString());
                } catch (IOException | InterruptedException e) {
                    throw new IllegalStateException(e);
                }
            };
            java.util.function.Function<String, HttpResponse<String>> get = path -> {
                try {
                    return http.send(HttpRequest.newBuilder(URI.create(base + path)).header(ReviewServer.TOKEN_HEADER, server.token())
                            .build(), HttpResponse.BodyHandlers.ofString());
                } catch (IOException | InterruptedException e) {
                    throw new IllegalStateException(e);
                }
            };

            assertEquals(400, post.apply("/api/diagnoses", "{\"scenario\": \"NotThere/\"}").statusCode());
            HttpResponse<String> asked = post.apply("/api/diagnoses", "{\"scenario\": \"" + SIGN_UP + "\"}");
            assertEquals(201, asked.statusCode(), asked.body());
            assertTrue(asked.body().contains("\"line\":\"Run the Test Diagnosis in app/target/unified-review/requests/1.md\""),
                    asked.body());
            assertEquals(404, get.apply("/api/diagnoses?scenario=" + PROFILE).statusCode());

            Files.writeString(review.resolve(ReviewDiagnoses.DIAGNOSES).resolve("SignUpTest.registers.json"),
                    TestDiagnosisTest.answer(SIGN_UP, 1));
            HttpResponse<String> answered = get.apply("/api/diagnoses?scenario=" + SIGN_UP);
            assertTrue(answered.body().contains("\"state\":\"answered\""), answered.body());
            assertTrue(get.apply("/api/review").body().contains("\"diagnoses\":[{\"request\":1"), "the review carries them");
            assertTrue(Files.readString(project.resolve(TEST_FILE)).contains("\"E-mail\""), "nothing applied before the click");

            // the option without a patch is no change to apply; an option that isn't there is none either
            assertEquals(400, post.apply("/api/jobs", "{\"action\": \"apply-patch\", \"diagnosis\": \"SignUpTest.registers.json\", \"option\": 1}").statusCode());
            assertEquals(400, post.apply("/api/jobs", "{\"action\": \"apply-patch\", \"diagnosis\": \"SignUpTest.registers.json\", \"option\": 5}").statusCode());
            assertEquals(400, post.apply("/api/jobs", "{\"action\": \"apply-patch\", \"diagnosis\": \"../session/session.json\", \"option\": 0}").statusCode());

            HttpResponse<String> applied = post.apply("/api/jobs",
                    "{\"action\": \"apply-patch\", \"diagnosis\": \"SignUpTest.registers.json\", \"option\": 0}");
            assertEquals(202, applied.statusCode(), applied.body());
            ReviewJobsTest.await(() -> !server.jobs().busy());
            ReviewJobs.Job job = server.jobs().jobs().get(0);
            assertEquals("passed", job.state(), job.tail().toString());
            assertEquals(List.of(SIGN_UP), job.command().scenarios(), "the job is the diagnosis's scenario's");
            assertTrue(Files.readString(project.resolve(TEST_FILE)).contains("\"Email\""));
            assertTrue(Files.readString(job.dir().resolve(ReviewCommands.PATCH_FILE)).endsWith(" }\n"), "the job keeps what it applied");
        }
    }
}
