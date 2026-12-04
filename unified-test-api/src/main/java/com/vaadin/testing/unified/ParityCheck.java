package com.vaadin.testing.unified;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * Marks a test, or every test of a class, as part of the Parity Check: the same Unified UI Test runs on a Vaadin 8
 * application, on the Vaadin 8 Testing Tool ({@link TestingTool#VAADIN_8}), and on its migrated Vaadin Flow
 * application (ADR 0033). A {@code vaadin8} run skips every test without it, saying that the test is not part of the
 * Parity Check; the other Testing Tools run marked and unmarked tests alike. Tagged {@code parity-check}, so a build
 * can select the Parity Check's tests by tag. Inherited: on a base class, it applies to the test classes that extend
 * it.
 *
 * <p>A test in the Parity Check navigates by path, never by view class, and has no Escape Hatch: the Vaadin 8
 * Testing Tool fails on what it doesn't support, naming the Parity Check.
 */
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Tag(ParityCheck.TAG)
public @interface ParityCheck {

    /** The tag of the Parity Check's tests: {@code parity-check}. */
    String TAG = "parity-check";
}
