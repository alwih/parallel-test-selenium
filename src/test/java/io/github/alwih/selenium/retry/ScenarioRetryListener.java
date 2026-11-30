package io.github.alwih.selenium.retry;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

// removal: cucumber-testng is deprecated in Cucumber 8 (see CucumberRunner); rawtypes: TestNG's
// IAnnotationTransformer declares raw Class and Constructor
@SuppressWarnings({"removal", "rawtypes"})
public class ScenarioRetryListener implements IAnnotationTransformer {

    @Override
    public void transform(
            ITestAnnotation annotation,
            Class testClass,
            Constructor testConstructor,
            Method testMethod) {
        if (testMethod != null
                && AbstractTestNGCucumberTests.class.isAssignableFrom(
                        testMethod.getDeclaringClass())) {
            annotation.setRetryAnalyzer(RetryOnWebDriverError.class);
        }
    }
}
