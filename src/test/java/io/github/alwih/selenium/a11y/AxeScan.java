package io.github.alwih.selenium.a11y;

import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import java.util.List;
import org.openqa.selenium.WebDriver;

public final class AxeScan {

    private static final List<String> WCAG_TAGS =
            List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa");
    private static final int HTML_LIMIT = 120;

    private AxeScan() {}

    // Empty when the page is clean. Best-practice rules are left out; a scan that errored is a
    // failure, never a clean page.
    public static String failures(WebDriver driver) {
        return describe(new AxeBuilder().withTags(WCAG_TAGS).analyze(driver));
    }

    static String describe(Results results) {
        if (results.isErrored()) {
            return "The axe scan failed: " + results.getErrorMessage();
        }
        StringBuilder text = new StringBuilder();
        for (Rule rule : results.getViolations()) {
            text.append(
                    "\n%s (%s) %s".formatted(rule.getId(), rule.getImpact(), rule.getHelpUrl()));
            rule.getNodes()
                    .forEach(
                            node ->
                                    text.append(
                                            "\n  %s  %s"
                                                    .formatted(
                                                            node.getTarget(),
                                                            shorten(node.getHtml()))));
        }
        return text.isEmpty() ? "" : "Accessibility violations:" + text;
    }

    private static String shorten(String html) {
        return html.length() <= HTML_LIMIT ? html : html.substring(0, HTML_LIMIT) + "...";
    }
}
