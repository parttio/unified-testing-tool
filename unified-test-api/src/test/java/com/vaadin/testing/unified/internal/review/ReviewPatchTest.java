package com.vaadin.testing.unified.internal.review;

import static com.vaadin.testing.unified.internal.review.ReviewRun.SIGN_UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A patch applied by the Review Server (ADR 0040), on the person's click: {@code git apply --check}, then
 * {@code git apply}, in a real checkout. Nothing is committed, and nothing outside the checkout is touched.
 */
class ReviewPatchTest {

    @TempDir
    Path project;
    Path module;
    Path review;
    ReviewJobs jobs;

    static final String TEST_FILE = "app/src/test/java/demo/SignUpTest.java";

    static final String PATCH = """
            diff --git a/app/src/test/java/demo/SignUpTest.java b/app/src/test/java/demo/SignUpTest.java
            --- a/app/src/test/java/demo/SignUpTest.java
            +++ b/app/src/test/java/demo/SignUpTest.java
            @@ -1,3 +1,3 @@
             class SignUpTest {
            -    String label = "E-mail";
            +    String label = "Email";
             }
            """;

    @BeforeEach
    void checkout() throws Exception {
        module = Files.createDirectories(project.resolve("app"));
        Files.createDirectories(project.resolve(TEST_FILE).getParent());
        Files.writeString(project.resolve(TEST_FILE), "class SignUpTest {\n    String label = \"E-mail\";\n}\n");
        git("init", "-q");
        git("add", ".");
        git("-c", "user.name=t", "-c", "user.email=t@example.com", "commit", "-q", "-m", "first");
        Path evidence = ReviewRun.write(module.resolve("target/surefire-reports/unified-evidence"));
        review = module.resolve("target/unified-review");
        Files.createDirectories(review.resolve(ReviewJobs.DIAGNOSES));
        jobs = new ReviewJobs(review.resolve("session"), module, ReviewCommands.read(evidence, module, project, "1.2.3"),
                evidence, ReviewJobs.PROCESS);
    }

    @AfterEach
    void stop() {
        jobs.shutdown();
    }

    private String git(String... args) throws IOException, InterruptedException {
        List<String> words = new java.util.ArrayList<>(List.of("git", "-C", project.toString()));
        words.addAll(List.of(args));
        Process p = new ProcessBuilder(words).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        assertEquals(0, p.waitFor(), out);
        return out;
    }

    private void diagnosis(String name, String patch) throws IOException {
        Files.writeString(review.resolve(ReviewJobs.DIAGNOSES).resolve(name), patch);
    }

    @Test
    void aPatchIsCheckedThenAppliedToTheWorkingTreeAndNothingIsCommitted() throws Exception {
        diagnosis("SignUpTest.registers.patch", PATCH);
        String head = git("rev-parse", "HEAD");

        ReviewJobs.Job job = jobs.submit("apply-patch", SIGN_UP, null, "SignUpTest.registers.patch");
        ReviewJobsTest.await(() -> !jobs.busy());

        assertEquals("passed", job.state(), job.tail().toString());
        assertTrue(Files.readString(project.resolve(TEST_FILE)).contains("\"Email\""));
        assertEquals(head, git("rev-parse", "HEAD"));
        assertTrue(git("status", "--porcelain").contains(" M " + TEST_FILE), "changed, not staged nor committed");
        assertEquals(PATCH, Files.readString(job.dir().resolve(ReviewCommands.PATCH_FILE)), "the job keeps what it applied");
        assertEquals(List.of(SIGN_UP), job.command().scenarios());
        assertTrue(job.command().line().contains("apply --check"), job.command().line());
    }

    @Test
    void aPatchThatDoesNotApplyChangesNothing() throws Exception {
        diagnosis("stale.patch", PATCH.replace("\"E-mail\"", "\"Mail\""));

        ReviewJobs.Job job = jobs.submit("apply-patch", null, null, "stale.patch");
        ReviewJobsTest.await(() -> !jobs.busy());

        assertEquals("failed", job.state());
        assertTrue(String.valueOf(job.error).contains("git apply --check refused the patch"), job.error);
        assertTrue(Files.readString(project.resolve(TEST_FILE)).contains("\"E-mail\""));
        assertEquals("", git("status", "--porcelain", "--untracked-files=no"));
    }

    @Test
    void aRefusedPatchIsNotDoneBeforeItSaysWhyAndWhenItEnded() throws Exception {
        ReviewJobs refusing = new ReviewJobs(review.resolve("refusing"), module,
                ReviewCommands.read(jobs.session().baseDir(), module, project, "1.2.3"), jobs.session().baseDir(),
                (words, dir, output) -> 1);
        try {
            // looks without a pause: the moment between done and its reason is short
            for (int i = 0; i < 50; i++) {
                ReviewJobs.Job job = refusing.submitPatch(PATCH, null);
                long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
                while (!job.done() && System.nanoTime() < end) {
                    Thread.onSpinWait();
                }
                String error = job.error;
                Instant ended = job.ended;
                assertEquals("failed", job.state());
                assertNotNull(error, "job " + job.id() + " is done without its reason");
                assertNotNull(ended, "job " + job.id() + " is done without its end");
            }
        } finally {
            refusing.shutdown();
        }
    }

    @Test
    void aPatchOutsideTheCheckoutOrTheReviewsDiagnosesIsRefused() throws Exception {
        diagnosis("out.patch", PATCH.replace("a/app/src", "a/../elsewhere/src").replace("b/app/src", "b/../elsewhere/src"));
        diagnosis("git.patch", PATCH.replace("app/src/test/java/demo/SignUpTest.java", ".git/hooks/pre-commit"));
        diagnosis("absolute.diff", "--- /etc/passwd\n+++ /etc/passwd\n@@ -1 +1 @@\n-a\n+b\n");
        diagnosis("notes.txt", PATCH);
        Files.writeString(review.resolve("elsewhere.patch"), PATCH);

        for (String name : List.of("out.patch", "git.patch", "absolute.diff")) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> jobs.submit("apply-patch", null, null, name));
            assertTrue(e.getMessage().contains("outside the checkout"), name + ": " + e.getMessage());
        }
        for (String name : List.of("notes.txt", "../elsewhere.patch", "missing.patch")) {
            assertThrows(IllegalArgumentException.class, () -> jobs.submit("apply-patch", null, null, name), name);
        }
        assertThrows(IllegalArgumentException.class, () -> jobs.submit("apply-patch", null, null, null));
        assertEquals(List.of(), jobs.jobs());
    }
}
