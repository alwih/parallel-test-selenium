package io.github.alwih.selenium.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.alwih.selenium.config.Config;
import io.github.alwih.selenium.driver.DriverManager;
import io.github.alwih.selenium.pages.InventoryPage;
import io.github.alwih.selenium.pages.LoginPage;
import java.time.Duration;
import java.time.Instant;
import org.testng.Assert;

public class PerformanceSteps {

    private Duration loginTime;

    @When("I log in as {string} and wait for the products page")
    public void logInAndWaitForProductsPage(String username) {
        Instant start = Instant.now();
        new LoginPage(DriverManager.get()).logIn(username, Config.get("sauce.password"));
        new InventoryPage(DriverManager.get()).title();
        loginTime = Duration.between(start, Instant.now());
    }

    @Then("the products page should have appeared within {int} seconds")
    public void productsPageShouldHaveAppearedWithin(int seconds) {
        if (loginTime.compareTo(Duration.ofSeconds(seconds)) > 0) {
            Assert.fail(
                    "Login took " + loginTime.toMillis() + " ms, the limit is " + seconds + " s");
        }
    }
}
