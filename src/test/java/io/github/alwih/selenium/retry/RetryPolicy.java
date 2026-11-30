package io.github.alwih.selenium.retry;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.openqa.selenium.WebDriverException;

public final class RetryPolicy {

    private RetryPolicy() {}

    // An assertion anywhere in the cause chain means the product (or the test) is wrong, so a
    // second run would only repeat it; a WebDriver error without one may be a flaky browser.
    public static boolean isWorthRetrying(Throwable failure) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean webDriverError = false;
        for (Throwable t = failure; t != null && seen.add(t); t = t.getCause()) {
            if (t instanceof AssertionError) {
                return false;
            }
            webDriverError |= t instanceof WebDriverException;
        }
        return webDriverError;
    }
}
