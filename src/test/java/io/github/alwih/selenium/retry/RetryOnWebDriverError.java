package io.github.alwih.selenium.retry;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

// TestNG creates one analyzer per data-provider row (one scenario) and reuses it for its retry, so
// a plain field counts retries per scenario
public class RetryOnWebDriverError implements IRetryAnalyzer {

    private boolean retried;

    @Override
    public boolean retry(ITestResult result) {
        if (retried || !RetryPolicy.isWorthRetrying(result.getThrowable())) {
            return false;
        }
        retried = true;
        return true;
    }
}
