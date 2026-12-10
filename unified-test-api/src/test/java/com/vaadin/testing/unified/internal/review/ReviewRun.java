package com.vaadin.testing.unified.internal.review;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** A run's evidence for the Review Server's tests: a failure with a Did you mean, and a test that passed. */
final class ReviewRun {

    static final String SIGN_UP = "SignUpTest/registers/";
    static final String PROFILE = "ProfileTest/saves/";
    static final String COMMIT = "3f2a9c1" + "0".repeat(33);

    private ReviewRun() {
    }

    static Path write(Path evidence) throws IOException {
        Files.createDirectories(evidence.resolve(SIGN_UP));
        Files.createDirectories(evidence.resolve(PROFILE));
        Files.writeString(evidence.resolve("summary.json"), """
                {"schemaVersion": 1, "tool": "browserless", "status": "failed", "commit": "%s",
                 "runUrl": "https://github.com/acme/app/actions/runs/42", "scenarios": [
                  {"testClass": "demo.SignUpTest", "testMethod": "registers", "status": "failed", "evidenceDir": "%s",
                   "runAgain": [{"evidence": "video", "line": "mvn test -Dtest='SignUpTest#registers' -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on"}]},
                  {"testClass": "demo.ProfileTest", "testMethod": "saves", "status": "passed", "evidenceDir": "%s"},
                  {"testClass": "demo.GoneTest", "testMethod": "left", "status": "passed", "evidenceDir": "../outside/"}
                ]}
                """.formatted(COMMIT, SIGN_UP, PROFILE));
        Files.writeString(evidence.resolve(SIGN_UP).resolve("user-steps.json"), """
                {"schemaVersion": 1, "testClass": "demo.SignUpTest", "testMethod": "registers", "tool": "browserless",
                 "status": "failed",
                 "replay": "mvn test -Dtest='SignUpTest#registers' -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=browserless",
                 "steps": [{"index": "1", "line": "open “/sign-up”"},
                           {"index": "2", "line": "click “Register”", "steps": [{"index": "2.1", "line": "check"}]}],
                 "failure": {"stepIndex": "2", "message": "no button “Register”", "suggestion": "Sign up"}}
                """);
        Files.writeString(evidence.resolve(PROFILE).resolve("user-steps.json"), """
                {"schemaVersion": 1, "testClass": "demo.ProfileTest", "testMethod": "saves", "tool": "browserless",
                 "status": "passed", "replay": "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1",
                 "video": {"file": "video.webm"},
                 "steps": [{"index": "1", "line": "open “/profile”"}]}
                """);
        return evidence;
    }
}
