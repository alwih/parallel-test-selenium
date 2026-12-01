package io.github.alwih.selenium.a11y;

import com.deque.html.axecore.results.CheckedNode;
import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AxeScanTest {

    @Test
    public void cleanPageHasNoFailureText() {
        Results results = new Results();
        results.setViolations(List.of());

        Assert.assertEquals(AxeScan.describe(results), "");
    }

    @Test
    public void violationNamesRuleImpactHelpUrlAndNode() {
        CheckedNode node = new CheckedNode();
        node.setTarget(List.of("#logo"));
        node.setHtml("<img id=\"logo\" src=\"x.png\">");
        Rule rule = new Rule();
        rule.setId("image-alt");
        rule.setImpact("critical");
        rule.setHelpUrl("https://example.test/image-alt");
        rule.setNodes(List.of(node));
        Results results = new Results();
        results.setViolations(List.of(rule));

        Assert.assertEquals(
                AxeScan.describe(results),
                """
                Accessibility violations:
                image-alt (critical) https://example.test/image-alt
                  [#logo]  <img id="logo" src="x.png">""");
    }

    @Test
    public void longHtmlIsCut() {
        CheckedNode node = new CheckedNode();
        node.setTarget(List.of("div"));
        node.setHtml("x".repeat(500));
        Rule rule = new Rule();
        rule.setNodes(List.of(node));
        Results results = new Results();
        results.setViolations(List.of(rule));

        Assert.assertTrue(AxeScan.describe(results).endsWith("x".repeat(120) + "..."));
    }

    @Test
    public void erroredScanIsAFailureWithTheRealMessage() {
        Results results = new Results();
        results.setErrorMessage(new IllegalStateException("No elements found for include"));

        Assert.assertEquals(
                AxeScan.describe(results),
                "The axe scan failed: java.lang.IllegalStateException: No elements found for include");
    }
}
