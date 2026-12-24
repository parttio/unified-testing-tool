package demo.cucumber;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedTest;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

// --8<-- [start:hooks]
/** Opens each scenario on the run's Testing Tool; cucumber-spring gives every step class of a scenario the same one. */
@CucumberContextConfiguration
@UnifiedSpringBootTest
public class UnifiedHooks {

    @Autowired
    private ApplicationContext spring;
    private UnifiedTest test;

    @Before
    public void open(Scenario scenario) {
        test = UnifiedTest.open(spring, feature(scenario), scenario.getName());
    }

    @After
    public void close(Scenario scenario) {
        if (test != null) {
            test.close(scenario.isFailed());
        }
    }

    public UnifiedPage page() {
        return test.page();
    }

    /** {@code profile} for {@code classpath:demo/cucumber/profile.feature}. */
    private static String feature(Scenario scenario) {
        String uri = scenario.getUri().toString();
        return uri.substring(uri.lastIndexOf('/') + 1).replace(".feature", "");
    }
}
// --8<-- [end:hooks]
