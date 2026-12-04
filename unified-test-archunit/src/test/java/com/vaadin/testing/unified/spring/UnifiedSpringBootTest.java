package com.vaadin.testing.unified.spring;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Stands for {@code unified-test-spring}'s {@code @UnifiedSpringBootTest}, which this module doesn't depend on: the
 * rules know it by its name.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface UnifiedSpringBootTest {}
