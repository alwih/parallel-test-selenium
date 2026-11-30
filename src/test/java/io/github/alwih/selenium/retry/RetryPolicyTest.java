package io.github.alwih.selenium.retry;

import java.io.IOException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class RetryPolicyTest {

    @Test
    public void assertionFailureIsNotRetried() {
        Assert.assertFalse(RetryPolicy.isWorthRetrying(new AssertionError("expected 1")));
    }

    @Test
    public void timeoutIsRetried() {
        Assert.assertTrue(RetryPolicy.isWorthRetrying(new TimeoutException("waited 10 s")));
    }

    @Test
    public void webDriverErrorUnderAWrapperIsRetried() {
        Throwable wrapped =
                new RuntimeException("scenario failed", new WebDriverException("crash"));
        Assert.assertTrue(RetryPolicy.isWorthRetrying(wrapped));
    }

    @Test
    public void assertionUnderAWrapperIsNotRetried() {
        Throwable wrapped =
                new RuntimeException("scenario failed", new AssertionError("expected 1"));
        Assert.assertFalse(RetryPolicy.isWorthRetrying(wrapped));
    }

    @Test
    public void assertionBeneathAWebDriverErrorIsNotRetried() {
        Throwable chain = new WebDriverException("crash", new AssertionError("expected 1"));
        Assert.assertFalse(RetryPolicy.isWorthRetrying(chain));
    }

    @Test
    public void webDriverErrorBeneathAnAssertionIsNotRetried() {
        Throwable chain = new AssertionError("expected 1", new WebDriverException("crash"));
        Assert.assertFalse(RetryPolicy.isWorthRetrying(chain));
    }

    // A locator that matches nothing is usually a test bug, but it is a WebDriverException too
    @Test
    public void noSuchElementIsRetried() {
        Assert.assertTrue(RetryPolicy.isWorthRetrying(new NoSuchElementException("#nope")));
    }

    @Test
    public void otherExceptionsAreNotRetried() {
        Assert.assertFalse(RetryPolicy.isWorthRetrying(new RuntimeException("bug")));
        Assert.assertFalse(RetryPolicy.isWorthRetrying(new IOException("disk")));
    }

    @Test
    public void skipIsNotRetried() {
        Assert.assertFalse(RetryPolicy.isWorthRetrying(new SkipException("undefined step")));
    }

    @Test
    public void missingThrowableIsNotRetried() {
        Assert.assertFalse(RetryPolicy.isWorthRetrying(null));
    }

    @Test(timeOut = 5000)
    public void causeCycleEnds() {
        Throwable first = new RuntimeException("first");
        Throwable second = new RuntimeException("second");
        first.initCause(second);
        second.initCause(first);
        Assert.assertFalse(RetryPolicy.isWorthRetrying(first));

        Throwable crash = new WebDriverException("crash");
        Throwable other = new RuntimeException("other", crash);
        crash.initCause(other);
        Assert.assertTrue(RetryPolicy.isWorthRetrying(crash));
    }
}
