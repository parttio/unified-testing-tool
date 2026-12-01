// PROTOTYPE
package demo.specprototype;

import java.lang.annotation.*;

/** The id of the Spec Scenario a generated test comes from (ADR 0028). */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface SpecScenario {
    String value();
}
