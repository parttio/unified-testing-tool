package com.vaadin.testing.unified.internal.review;

import static com.vaadin.testing.unified.internal.review.ReviewRun.PROFILE;
import static com.vaadin.testing.unified.internal.review.ReviewRun.SIGN_UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Review Server's jobs (ADR 0040): one build at a time, each into a directory of its own. */
class ReviewJobsTest {

    @TempDir
    Path project;
    Path evidence;
    ReviewJobs jobs;
    final CountDownLatch release = new CountDownLatch(1);

    /** A build that writes the job's summary.json, after the test releases it. */
    final ReviewJobs.Launcher build = (words, dir, output) -> {
        output.line("[INFO] BUILD");
        release.await(10, TimeUnit.SECONDS);
        String evidenceDir = words.get(words.size() - 1).substring("-Dvaadin.testing.evidence-dir=".length());
        Files.writeString(Path.of(evidenceDir).resolve("summary.json"),
                "{\"schemaVersion\": 1, \"scenarios\": [{\"evidenceDir\": \"" + SIGN_UP + "\", \"status\": \"passed\"}]}");
        return 0;
    };

    @BeforeEach
    void start() throws Exception {
        evidence = ReviewRun.write(project.resolve("evidence"));
        jobs = new ReviewJobs(project.resolve("session"), project,
                ReviewCommands.read(evidence, project, project, "1.2.3"), evidence, build);
    }

    @AfterEach
    void stop() {
        release.countDown();
        jobs.shutdown();
    }

    @Test
    void aSecondJobWaitsForTheFirstAndSaysWhy() throws Exception {
        ReviewJobs.Job first = jobs.submit("recheck", SIGN_UP, null);
        ReviewJobs.Job second = jobs.submit("replay", SIGN_UP, "2");
        await(() -> first.state().equals("running"));

        assertEquals("queued", second.state());
        assertTrue(jobs.waitingFor(second).startsWith("job 1 (recheck) is running; one job at a time"), jobs.waitingFor(second));
        assertTrue(jobs.busy());

        release.countDown();
        await(() -> !jobs.busy());
        assertEquals("passed", second.state());
        assertNull(jobs.waitingFor(second));
    }

    @Test
    void aJobsOutputAndResultsAreInItsOwnDirectory() throws Exception {
        release.countDown();
        ReviewJobs.Job job = jobs.submit("recheck", SIGN_UP, null);
        await(() -> !jobs.busy());

        assertEquals(project.resolve("session/1-recheck-SignUpTest.registers"), job.dir());
        assertEquals(Map.of(SIGN_UP, "passed"), job.results());
        String log = Files.readString(job.dir().resolve(ReviewJobs.LOG));
        assertTrue(log.startsWith("$ mvn test -Dtest='SignUpTest#registers'"), log);
        assertTrue(log.contains("[INFO] BUILD"), log);
        assertEquals(job, jobs.job(1));
        assertNull(jobs.job(2));
    }

    @Test
    void aFailedBuildIsAFailedJob() throws Exception {
        ReviewJobs failing = new ReviewJobs(project.resolve("other"), project,
                ReviewCommands.read(evidence, project, project, "1.2.3"), evidence, (words, dir, output) -> 1);
        try {
            ReviewJobs.Job job = failing.submit("recheck", PROFILE, null);
            await(() -> !failing.busy());
            assertEquals("failed", job.state());
            assertEquals(Map.of(), job.results());
        } finally {
            failing.shutdown();
        }
    }

    @Test
    void aJobIsNotDoneUntilItsReasonIsKnown() throws Exception {
        AtomicReference<ReviewJobs> reviewed = new AtomicReference<>();
        AtomicReference<Boolean> busyWhileReadingTheReason = new AtomicReference<>();
        ReviewJobs broken = new ReviewJobs(project.resolve("broken"), project,
                ReviewCommands.read(evidence, project, project, "1.2.3"), evidence, (words, dir, output) -> {
                    throw new IOException() {
                        @Override
                        public String getMessage() {
                            busyWhileReadingTheReason.compareAndSet(null, reviewed.get().busy());
                            return "no mvn";
                        }
                    };
                });
        reviewed.set(broken);
        try {
            ReviewJobs.Job job = broken.submit("recheck", SIGN_UP, null);
            await(() -> !broken.busy());
            assertEquals("error", job.state());
            assertEquals("no mvn", job.error);
            assertEquals(true, busyWhileReadingTheReason.get(), "done before its reason was known");
        } finally {
            broken.shutdown();
        }
    }

    @Test
    void aJobThatBreaksInAnyWayEndsWithItsReason() throws Exception {
        ReviewCommands commands = ReviewCommands.read(evidence, project, project, "1.2.3");
        ReviewJobs overflowing = new ReviewJobs(project.resolve("overflowing"), project, commands, evidence,
                (words, dir, output) -> {
                    throw new StackOverflowError();
                });
        ReviewJobs withoutGit = new ReviewJobs(new ReviewSession(project.resolve("without-git"), evidence), project,
                commands, build, dir -> {
                    throw new IllegalStateException("git is broken");
                });
        try {
            ReviewJobs.Job overflowed = overflowing.submit("recheck", SIGN_UP, null);
            ReviewJobs.Job unstarted = withoutGit.submit("recheck", SIGN_UP, null);
            await(() -> !overflowing.busy() && !withoutGit.busy());

            assertEquals("error", overflowed.state());
            assertEquals("java.lang.StackOverflowError", overflowed.error);
            assertNotNull(overflowed.ended);
            assertEquals("error", unstarted.state());
            assertEquals("git is broken", unstarted.error);
            assertNotNull(unstarted.ended);
        } finally {
            overflowing.shutdown();
            withoutGit.shutdown();
        }
    }

    static void await(java.util.function.BooleanSupplier condition) throws InterruptedException {
        long end = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() > end) {
                throw new AssertionError("not in 10 s");
            }
            Thread.sleep(10);
        }
    }
}
