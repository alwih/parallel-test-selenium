package io.github.alwih.selenium.steps;

import io.cucumber.java.en.Then;
import io.github.alwih.selenium.a11y.AxeScan;
import io.github.alwih.selenium.driver.DriverManager;
import org.testng.Assert;

public class AccessibilitySteps {

    @Then("the page should have no accessibility violations")
    public void pageShouldHaveNoViolations() {
        String failures = AxeScan.failures(DriverManager.get());
        if (!failures.isEmpty()) {
            Assert.fail(failures);
        }
    }
}
