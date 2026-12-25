package com.vaadin.testing.unified.internal.review;

import static com.vaadin.testing.unified.internal.review.ReviewRun.COMMIT;
import static com.vaadin.testing.unified.internal.review.ReviewRun.PROFILE;
import static com.vaadin.testing.unified.internal.review.ReviewRun.SIGN_UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.WorkingTree;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Review Session (ADR 0040): each job's evidence layered over the run it started from. */
class ReviewSessionTest {

    static final WorkingTree AS_TESTED = new WorkingTree(COMMIT, null, Map.of());
    static final WorkingTree FIXED = new WorkingTree(COMMIT, "a1b2c3d4e5f6",
            Map.of("src/test/java/demo/ProfileViewTest.java", "0123456789ab"));

    @TempDir
    Path project;
    Path evidence;
    String baseSummary;
    ReviewJobs jobs;
    /** The working tree each job starts on, in order. */
    final Deque<WorkingTree> trees = new ArrayDeque<>();
    /** Each job's results, in order: what its build writes into its summary.json. */
    final Deque<Map<String, String>> results = new ArrayDeque<>();
    /** Each job's To-dos, in order, as its summary.json's {@code todos} array; empty: none is written. */
    final Deque<String> todos = new ArrayDeque<>();

    @BeforeEach
    void start() throws Exception {
        evidence = ReviewRun.write(project.resolve("evidence"));
        baseSummary = Files.readString(evidence.resolve("summary.json"));
        jobs = jobs();
    }

    @AfterEach
    void stop() {
        jobs.shutdown();
    }

    private ReviewJobs jobs() throws Exception {
        return new ReviewJobs(new ReviewSession(project.resolve("session"), evidence), project,
                ReviewCommands.read(evidence, project, project, "1.2.3"), (words, dir, output) -> {
                    String evidenceDir = words.get(words.size() - 1).substring("-Dvaadin.testing.evidence-dir=".length());
                    StringBuilder json = new StringBuilder("{\"schemaVersion\": 1, \"scenarios\": [");
                    results.removeFirst().forEach((d, st) -> json.append("{\"evidenceDir\": \"").append(d)
                            .append("\", \"status\": \"").append(st).append("\"},"));
                    String withTodos = todos.isEmpty() ? "" : todos.removeFirst();
                    Files.writeString(Path.of(evidenceDir).resolve("summary.json"), json.toString().replaceAll(",$", "") + "]"
                            + (withTodos.isEmpty() ? "" : ", \"headline\": \"…\"" + (withTodos.equals("[]") ? ""
                                    : ", \"todos\": " + withTodos)) + "}");
                    return 0;
                }, dir -> Optional.ofNullable(trees.pollFirst()));
    }

    private void run(String action, String scenario, WorkingTree tree, Map<String, String> result) throws Exception {
        trees.add(tree);
        results.add(result);
        jobs.submit(action, scenario, null);
        ReviewJobsTest.await(() -> !jobs.busy());
    }

    private ReviewSession.Scenario scenario(String dir) {
        return jobs.session().scenarios(jobs.jobs()).stream().filter(s -> s.evidenceDir().equals(dir)).findFirst()
                .orElseThrow();
    }

    @Test
    void theLatestJobsResultWinsAndTheHistorySaysHowItGotThere() throws Exception {
        run("recheck", SIGN_UP, AS_TESTED, Map.of(SIGN_UP, "failed"));
        run("recheck", SIGN_UP, FIXED, Map.of(SIGN_UP, "passed"));

        ReviewSession.Scenario signUp = scenario(SIGN_UP);

        assertEquals("passed", signUp.result());
        assertEquals("failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to `ProfileViewTest.java`",
                signUp.line());
        assertFalse(signUp.flaky());
        // a scenario no job ran keeps the run's result
        assertEquals("passed", scenario(PROFILE).result());
        assertEquals(List.of("passed in CI on 3f2a9c1"), scenario(PROFILE).history());
    }

    @Test
    void theRunTheReviewStartedFromIsNeverWrittenTo() throws Exception {
        run("recheck", SIGN_UP, AS_TESTED, Map.of(SIGN_UP, "passed"));

        assertEquals(baseSummary, Files.readString(evidence.resolve("summary.json")));
        Path job = jobs.job(1).dir();
        assertTrue(job.startsWith(project.resolve("session")), job.toString());
        assertTrue(Files.isRegularFile(job.resolve("summary.json")));
    }

    @Test
    void aBuildThatFailedBeforeTheTestRanIsSaidForARecheckButNotForAReplayOrARecipe() throws Exception {
        ReviewJobs failing = new ReviewJobs(new ReviewSession(project.resolve("failing"), evidence), project,
                ReviewCommands.read(evidence, project, project, "1.2.3"), (words, dir, output) -> 1,
                dir -> Optional.of(AS_TESTED));
        try {
            failing.submit("replay", SIGN_UP, "2");
            failing.submit("apply", SIGN_UP, null);
            failing.submit("recheck", SIGN_UP, null);
            ReviewJobsTest.await(() -> !failing.busy());

            assertEquals("failed in CI on 3f2a9c1 → the build failed here before it ran",
                    failing.session().scenarios(failing.jobs()).get(0).line());
        } finally {
            failing.shutdown();
        }
    }

    @Test
    void aJobThatEndsWhileItsHistoryIsReadIsNotABuildThatFailedBeforeTheTestRan() throws Exception {
        ReviewJobs.Job job = new ReviewJobs.Job(1,
                new ReviewCommands.Command("recheck", "mvn test", List.of(), List.of(SIGN_UP), true), project);
        job.state = "running";
        // no result yet, and the job ends right after it is looked for
        job.results = new HashMap<>() {
            @Override
            public String get(Object key) {
                job.results = Map.of(SIGN_UP, "failed");
                job.state = "failed";
                return null;
            }
        };

        assertEquals("failed in CI on 3f2a9c1", jobs.session().scenarios(List.of(job)).get(0).line());
    }

    @Test
    void aRecheckThatPassesWithNothingChangedIsFlakyNotFixed() throws Exception {
        run("recheck", SIGN_UP, AS_TESTED, Map.of(SIGN_UP, "passed"));

        ReviewSession.Scenario signUp = scenario(SIGN_UP);

        assertEquals("failed in CI on 3f2a9c1 → passes now, with nothing changed", signUp.line());
        assertTrue(signUp.flaky());
    }

    @Test
    void recheckEverythingNamesAFailureAFixCaused() throws Exception {
        run("recheck", SIGN_UP, FIXED, Map.of(SIGN_UP, "passed"));
        run("recheck-all", null, FIXED, Map.of(SIGN_UP, "passed", PROFILE, "failed"));

        ReviewSession.Scenario profile = scenario(PROFILE);

        assertEquals("passed in CI on 3f2a9c1 → fails after a change to `ProfileViewTest.java`: a new failure",
                profile.line());
        assertTrue(profile.newFailure());
        assertEquals("failed in CI on 3f2a9c1 → passed here after a change to `ProfileViewTest.java` → passes, nothing changed",
                scenario(SIGN_UP).line());
    }

    @Test
    @SuppressWarnings("unchecked")
    void sessionJsonRecordsEachJobAndTheWorkingTreeItStartedOn() throws Exception {
        run("recheck", SIGN_UP, FIXED, Map.of(SIGN_UP, "passed"));

        Map<String, Object> session = (Map<String, Object>) JsonReader.parse(
                Files.readString(project.resolve("session").resolve(ReviewSession.FILE)));

        assertEquals(Map.of("evidenceDir", evidence.toString(), "commit", COMMIT,
                "runUrl", "https://github.com/acme/app/actions/runs/42"), session.get("base"));
        Map<String, Object> job = ((List<Map<String, Object>>) session.get("jobs")).get(0);
        assertEquals("recheck", job.get("action"));
        assertEquals("passed", job.get("state"));
        assertEquals(List.of(SIGN_UP), job.get("scenarios"));
        assertTrue(((String) job.get("command")).startsWith("mvn test -Dtest='SignUpTest#registers'"));
        assertEquals(Map.of(SIGN_UP, "passed"), job.get("results"));
        assertEquals(Map.of("commit", COMMIT, "uncommittedChanges", "a1b2c3d4e5f6",
                "files", Map.of("src/test/java/demo/ProfileViewTest.java", "0123456789ab")), job.get("workingTree"));
        Map<String, Object> signUp = ((List<Map<String, Object>>) session.get("scenarios")).get(0);
        assertEquals("passed", signUp.get("result"));
        assertEquals("failed in CI on 3f2a9c1 → passes after a change to `ProfileViewTest.java`", signUp.get("line"));
    }

    @Test
    void aRestartedReviewResumesTheSession() throws Exception {
        run("recheck", SIGN_UP, AS_TESTED, Map.of(SIGN_UP, "failed"));
        jobs.shutdown();

        jobs = jobs();
        run("recheck", SIGN_UP, FIXED, Map.of(SIGN_UP, "passed"));

        assertEquals(2, jobs.jobs().size());
        assertEquals(Map.of(SIGN_UP, "failed"), jobs.job(1).results());
        assertTrue(jobs.job(2).dir().getFileName().toString().startsWith("2-recheck-"));
        assertEquals("failed in CI on 3f2a9c1 → failed here, nothing changed → passes after a change to `ProfileViewTest.java`",
                scenario(SIGN_UP).line());
    }

    @Test
    void aJobTheLastReviewLeftRunningIsAnError() throws Exception {
        Files.createDirectories(project.resolve("session"));
        Files.writeString(project.resolve("session").resolve(ReviewSession.FILE), """
                {"schemaVersion": 1, "jobs": [{"id": 1, "action": "recheck", "command": "mvn test", "scenarios": ["%s"],
                  "dir": "1-recheck-SignUpTest.registers", "state": "running", "queuedAt": "2026-12-10T10:00:00Z",
                  "results": {}}]}
                """.formatted(SIGN_UP));

        ReviewJobs resumed = jobs();
        try {
            assertEquals("error", resumed.job(1).state());
            assertFalse(resumed.busy());
        } finally {
            resumed.shutdown();
        }
    }

    // ---------------------------------------------------------------- the base's To-dos (#1068)

    static final String DOUBT = "A step changes nothing: click “Save”";
    static final String UNNAMED = "2 controls have no name, on Profile";

    /** The base with To-dos: SignUpTest fails; ProfileTest passes with a doubt, Unnamed Controls and a comparison. */
    private void withTodos() throws Exception {
        String summary = Files.readString(evidence.resolve("summary.json")).strip();
        Files.writeString(evidence.resolve("summary.json"), summary.substring(0, summary.length() - 1) + """
                , "headline": "1 test fails", "todos": [
                  {"kind": "fails", "title": "Step 2 fails", "views": ["Sign Up"], "scenarios": ["%1$s"]},
                  {"kind": "proves-nothing", "title": "%3$s", "views": ["Profile"], "scenarios": ["%2$s"]},
                  {"kind": "finding", "title": "%4$s", "views": ["Profile"], "scenarios": ["%2$s"]},
                  {"kind": "compared", "title": "Differs on Selenium", "views": [], "scenarios": ["%2$s"]}
                ]}""".formatted(SIGN_UP, PROFILE, DOUBT, UNNAMED));
        jobs.shutdown();
        jobs = jobs();
    }

    /** What the session tells of each base To-do, by its place: its state. */
    private Map<Integer, String> states() {
        Map<Integer, String> out = new java.util.TreeMap<>();
        for (Map<String, Object> p : jobs.session().todos(jobs.jobs())) {
            if (p.get("state") != null) {
                out.put((Integer) p.get("index"), (String) p.get("state"));
            }
        }
        return out;
    }

    /** A recheck of ProfileTest that passes, its evidence with these To-dos. */
    private void recheckProfile(WorkingTree tree, String todosJson) throws Exception {
        todos.add(todosJson);
        run("recheck", PROFILE, tree, Map.of(PROFILE, "passed"));
    }

    private static String todo(String kind, String title, String views) {
        return "{\"kind\": \"" + kind + "\", \"title\": \"" + title + "\", \"views\": " + views
                + ", \"scenarios\": [\"" + PROFILE + "\"]}";
    }

    @Test
    void aDoubtAndUnnamedControlsGoneFromTheRechecksOwnEvidenceAfterAChangeAreFixed() throws Exception {
        withTodos();
        assertEquals(Map.of(), states(), "nothing rechecked yet");

        recheckProfile(FIXED, "[]");

        // the comparison is never told: the server doesn't run its recheck
        assertEquals(Map.of(1, "fixed", 2, "fixed"), states());
    }

    @Test
    void aRecheckWithNothingChangedMovesNeitherAndOneWhoseEvidenceStillHasItSaysSo() throws Exception {
        withTodos();

        recheckProfile(AS_TESTED, "[" + todo("proves-nothing", DOUBT, "[\"Profile\"]") + ", "
                + todo("finding", UNNAMED, "[\"Profile\"]") + "]");
        assertEquals(Map.of(1, "still", 2, "still"), states());

        // gone, on the same code: not fixed
        recheckProfile(AS_TESTED, "[]");
        assertEquals(Map.of(1, "flaky", 2, "flaky"), states());

        // a change, then a recheck: fixed; and again with nothing changed since, still fixed
        recheckProfile(FIXED, "[]");
        assertEquals(Map.of(1, "fixed", 2, "fixed"), states());
        recheckProfile(FIXED, "[]");
        assertEquals(Map.of(1, "fixed", 2, "fixed"), states());
    }

    @Test
    void unnamedControlsOnAnotherViewOrAnotherDoubtLeaveTheTodoFixed() throws Exception {
        withTodos();

        recheckProfile(FIXED, "[" + todo("proves-nothing", "A step changes nothing: click “Cancel”", "[\"Profile\"]")
                + ", " + todo("finding", "1 control has no name, on Settings", "[\"Settings\"]") + "]");
        assertEquals(Map.of(1, "fixed", 2, "fixed"), states());

        recheckProfile(FIXED, "[{\"kind\": \"finding\", \"title\": \"1 control has no name, in every view\", \"views\": [],"
                + " \"everyView\": true, \"scenarios\": [\"" + PROFILE + "\"]}]");
        assertEquals("still", states().get(2), "seen on every view, Profile too");
    }

    @Test
    void aTestThatFailsNowOrEvidenceThatDoesntSayItsTodosTellsNothing() throws Exception {
        withTodos();

        todos.add("[]");
        run("recheck", PROFILE, FIXED, Map.of(PROFILE, "failed"));
        assertEquals(Map.of(), states());
        assertEquals(List.of(), jobs.session().todos(jobs.jobs()));

        // a summary.json without a headline: written before a run had To-dos
        run("recheck", PROFILE, FIXED, Map.of(PROFILE, "passed"));
        assertEquals(Map.of(), states());
    }

    @Test
    @SuppressWarnings("unchecked")
    void eachTestOfATodoIsToldOnItsOwnAndTheTodoOnceEveryTestTells() throws Exception {
        String summary = Files.readString(evidence.resolve("summary.json")).strip();
        Files.writeString(evidence.resolve("summary.json"), summary.substring(0, summary.length() - 1) + """
                , "headline": "1 test fails", "todos": [
                  {"kind": "finding", "title": "%3$s", "views": ["Profile"], "scenarios": ["%1$s", "%2$s"]}]}"""
                .formatted(SIGN_UP, PROFILE, UNNAMED));
        jobs.shutdown();
        jobs = jobs();

        recheckProfile(FIXED, "[]");

        Map<String, Object> told = jobs.session().todos(jobs.jobs()).get(0);
        assertEquals(null, told.get("state"), "SignUpTest isn't rechecked");
        Map<String, Object> each = (Map<String, Object>) told.get("scenarios");
        assertEquals("fixed", each.get(PROFILE));
        assertTrue(each.containsKey(SIGN_UP) && each.get(SIGN_UP) == null, each.toString());
    }

    @Test
    void aFailureIsFixedAfterAChangeAndFlakyWithNothingChanged() throws Exception {
        withTodos();

        run("recheck", SIGN_UP, AS_TESTED, Map.of(SIGN_UP, "passed"));
        assertEquals(Map.of(0, "flaky"), states());
        run("recheck", SIGN_UP, FIXED, Map.of(SIGN_UP, "passed"));
        assertEquals(Map.of(0, "fixed"), states());
    }

    @Test
    @SuppressWarnings("unchecked")
    void sessionJsonKeepsEachJobsTodosAndWhatTheyTellAndARestartedReviewReadsThemBack() throws Exception {
        withTodos();
        recheckProfile(FIXED, "[" + todo("finding", UNNAMED, "[\"Profile\"]") + "]");

        Map<String, Object> session = (Map<String, Object>) JsonReader.parse(
                Files.readString(project.resolve("session").resolve(ReviewSession.FILE)));
        Map<String, Object> job = ((List<Map<String, Object>>) session.get("jobs")).get(0);
        assertEquals(Map.of(PROFILE, List.of(Map.of("kind", "finding", "title", UNNAMED, "views", List.of("Profile")))),
                job.get("todos"));
        List<Map<String, Object>> told = (List<Map<String, Object>>) session.get("todos");
        assertEquals(List.of("1 proves-nothing " + DOUBT + ": fixed", "2 finding " + UNNAMED + ": still"),
                told.stream().map(p -> ((Number) p.get("index")).intValue() + " " + p.get("kind") + " " + p.get("title")
                        + ": " + p.get("state")).toList());

        jobs.shutdown();
        jobs = jobs();
        assertEquals(Map.of(1, "fixed", 2, "still"), states());
    }
}
