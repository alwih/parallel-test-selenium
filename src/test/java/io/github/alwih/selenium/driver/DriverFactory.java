package io.github.alwih.selenium.driver;

import io.github.alwih.selenium.config.Config;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeDriverService;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.GeckoDriverService;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.service.DriverFinder;

final class DriverFactory {

    private static final Dimension WINDOW_SIZE = new Dimension(1366, 768);

    // A DriverFinder keeps the first Selenium Manager answer. Concurrent Selenium Manager calls
    // slow every
    // start down, so each browser asks once and every later start reuses the answer.
    private static final Map<String, DriverFinder> FINDERS =
            Map.of(
                    "chrome",
                            new DriverFinder(
                                    ChromeDriverService.createDefaultService(),
                                    new ChromeOptions()),
                    "firefox",
                            new DriverFinder(
                                    GeckoDriverService.createDefaultService(),
                                    new FirefoxOptions()),
                    "edge",
                            new DriverFinder(
                                    EdgeDriverService.createDefaultService(), new EdgeOptions()));

    private DriverFactory() {}

    static WebDriver create(String browser) {
        DriverFinder finder = FINDERS.get(browser);
        if (finder == null) {
            throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "', use chrome, firefox or edge");
        }
        String gridUrl = Config.get("grid.url").trim();
        WebDriver driver = gridUrl.isEmpty() ? local(browser, finder) : remote(browser, gridUrl);
        driver.manage().window().setSize(WINDOW_SIZE);
        return driver;
    }

    // The nodes of a Grid have their own browsers and drivers, so nothing is looked up on this
    // machine
    private static WebDriver remote(String browser, String gridUrl) {
        List<String> args = headlessArgs();
        MutableCapabilities options =
                switch (browser) {
                    case "chrome" -> new ChromeOptions().addArguments(args);
                    case "firefox" -> new FirefoxOptions().addArguments(args);
                    case "edge" -> new EdgeOptions().addArguments(args);
                    default -> throw new IllegalStateException("No options for " + browser);
                };
        URL url;
        try {
            url = URI.create(gridUrl).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid grid.url '" + gridUrl + "'", e);
        }
        return new RemoteWebDriver(url, options);
    }

    private static List<String> headlessArgs() {
        return Boolean.parseBoolean(Config.get("headless")) ? List.of("--headless") : List.of();
    }

    private static WebDriver local(String browser, DriverFinder finder) {
        File driverPath;
        String browserPath;
        synchronized (finder) {
            driverPath = new File(finder.getDriverPath());
            browserPath = finder.hasBrowserPath() ? finder.getBrowserPath() : null;
        }
        List<String> args = headlessArgs();
        return switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions().addArguments(args);
                if (browserPath != null) {
                    options.setBinary(browserPath);
                }
                yield new ChromeDriver(
                        new ChromeDriverService.Builder().usingDriverExecutable(driverPath).build(),
                        options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions().addArguments(args);
                if (browserPath != null) {
                    options.setBinary(browserPath);
                }
                yield new FirefoxDriver(
                        new GeckoDriverService.Builder().usingDriverExecutable(driverPath).build(),
                        options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions().addArguments(args);
                if (browserPath != null) {
                    options.setBinary(browserPath);
                }
                yield new EdgeDriver(
                        new EdgeDriverService.Builder().usingDriverExecutable(driverPath).build(),
                        options);
            }
            default -> throw new IllegalStateException("No driver for " + browser);
        };
    }
}
