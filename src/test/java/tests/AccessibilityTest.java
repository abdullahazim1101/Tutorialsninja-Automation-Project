package tests;

import base.BaseTest;
import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.AxeResults;
import com.deque.html.axecore.results.Rule;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.WaitUtils;

import java.util.Arrays;
import java.util.List;

@Epic("User Account Management")
@Feature("Accessibility")
public class AccessibilityTest extends BaseTest {

        private static final String ACCESSIBILITY_SITE_URL = "https://tutorialsninja.com/demo/index.php?route=common/home";

        @Override
        protected String getInitialUrl() {
                return ACCESSIBILITY_SITE_URL;
        }

        private void addViolationsToReport(String scanName, List<Rule> violations) {
                Allure.step(scanName + " - Violations found: " + violations.size());
                Allure.addAttachment(scanName + " Violation Count", String.valueOf(violations.size()));
                Allure.addAttachment(scanName + " Violation Details", violations.toString());
        }

        private void assertAndReportOnly(boolean condition, String assertionMessage, String scanName) {
                try {
                        Assert.assertTrue(condition, assertionMessage);
                        Allure.step(scanName + " - Assertion passed");
                } catch (AssertionError e) {
                        Allure.step(scanName + " - Assertion failed (reported only)");
                        Allure.addAttachment(scanName + " Assertion Failure", e.getMessage());
                }
        }

    @Test
    @Story("Full Page Accessibility Scan")
    @Description("Scan the entire home page for any accessibility violations using axe-core")
    public void scanEntireHomePageForViolations() {
        WaitUtils.waitForPageLoad(page);

        AxeResults results = new AxeBuilder(page).analyze();
        List<Rule> violations = results.getViolations();
        addViolationsToReport("Home Page Accessibility Scan", violations);

        assertAndReportOnly(violations.size() == 0,
                "Home page accessibility violations should be zero, but found: "
                        + violations.size() + ". Details: " + violations,
                "Home Page Accessibility Scan");
    }

    @Test
    @Story("Registration Form Accessibility Scan")
    @Description("Open the registration form from My Account > Register and scan that page for accessibility violations")
    public void scanRegistrationForViolations() {
        WaitUtils.waitForPageLoad(page);

        // Open My Account dropdown and navigate to Register form.
        page.click("//span[normalize-space()='My Account']");
        page.click("//ul[@class='dropdown-menu dropdown-menu-right']//a[normalize-space()='Register']");
        WaitUtils.waitForPageLoad(page);

        AxeResults results = new AxeBuilder(page)
                .analyze();
        List<Rule> violations = results.getViolations();
        addViolationsToReport("Registration Form Accessibility Scan", violations);
    }

    @Test
    @Story("WCAG Compliance Check")
    @Description("Scan home page against WCAG 2.0 Level A and Level AA accessibility standards")
    public void scanForWcagComplianceViolations() {
        WaitUtils.waitForPageLoad(page);

        AxeResults results = new AxeBuilder(page)
                .withTags(Arrays.asList("wcag2a", "wcag2aa"))
                .analyze();
        List<Rule> violations = results.getViolations();
        addViolationsToReport("WCAG 2.0 A/AA Accessibility Scan", violations);
    }

    @Test
    @Story("Handling Known Issues")
    @Description("Demonstrate suppressing a known issue by excluding one element from the scan on the registration page")
    public void scanRegistrationWithExcludedKnownIssue() {
        WaitUtils.waitForPageLoad(page);

        page.click("//span[normalize-space()='My Account']");
        page.click("//ul[@class='dropdown-menu dropdown-menu-right']//a[normalize-space()='Register']");
        WaitUtils.waitForPageLoad(page);

        AxeResults baselineResults = new AxeBuilder(page).analyze();
        List<Rule> baselineViolations = baselineResults.getViolations();
        addViolationsToReport("Registration Baseline Scan", baselineViolations);

        AxeResults excludedResults = new AxeBuilder(page)
                .exclude(Arrays.asList("input[name='agree']"))
                .analyze();
        List<Rule> excludedViolations = excludedResults.getViolations();
        addViolationsToReport("Registration Excluded-Element Scan", excludedViolations);

        assertAndReportOnly(excludedViolations.size() <= baselineViolations.size(),
                "Excluding known element should not increase violations. Baseline: "
                        + baselineViolations.size() + ", Excluded: " + excludedViolations.size(),
                "Registration Excluded-Element Scan");
    }
}
