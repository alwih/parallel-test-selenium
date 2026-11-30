package io.github.alwih.selenium.retry;

import io.cucumber.testng.PickleWrapper;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

// TestNG creates one analyzer per data-provider row (one scenario) and reuses it for its retry, so
// a plain field counts retries per scenario
@SuppressWarnings("removal")
public class RetryOnWebDriverError implements IRetryAnalyzer {

    private boolean retried;

    @Override
    public boolean retry(ITestResult result) {
        Throwable failure = result.getThrowable();
        if (retried || !RetryPolicy.isWorthRetrying(failure)) {
            return false;
        }
        retried = true;
        // Same thread as the hook's FAILED line, printed right after it: the CI summary pairs them
        System.out.printf(
                "[retry] %s after %s: %s thread=%s%n",
                ((PickleWrapper) result.getParameters()[0]).getPickle().getName(),
                failure.getClass().getSimpleName(),
                firstLine(failure.getMessage()),
                Thread.currentThread().getName());
        return true;
    }

    private static String firstLine(String message) {
        String line = message == null ? "" : message.lines().findFirst().orElse("");
        return line.length() > 150 ? line.substring(0, 150) + "..." : line;
    }
}
