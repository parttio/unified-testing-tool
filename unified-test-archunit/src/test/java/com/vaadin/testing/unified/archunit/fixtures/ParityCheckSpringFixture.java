package com.vaadin.testing.unified.archunit.fixtures;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** In the Parity Check, but starts the Flow application itself (one violation, also for its nested class). */
@UnifiedSpringBootTest
@ParityCheck
public class ParityCheckSpringFixture {

    @Test
    @DisplayName("The user opens the profile by its path")
    void staysOnPaths(UnifiedPage page) {
        page.navigate("profile");
    }

    @Nested
    class WhenSignedIn {

        @Test
        @DisplayName("The user opens the dashboard by its path")
        void staysOnPaths(UnifiedPage page) {
            page.navigate("dashboard");
        }
    }
}
