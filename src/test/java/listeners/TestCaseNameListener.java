package listeners;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.Test;
import utils.TestLogManager;

import java.lang.reflect.Method;

public class TestCaseNameListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        String displayName = resolveDisplayName(result);

        if (displayName == null || displayName.isBlank()) {
            return;
        }

        result.setTestName(displayName);
        result.getMethod().setDescription(displayName);
        TestLogManager.start(displayName);
        TestLogManager.info("Started test method: " + result.getMethod().getQualifiedName());

        // Keep the Allure test title aligned with the description-based display name.
        Allure.getLifecycle().updateTestCase(testResult -> testResult.setName(displayName));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        finalizeLog(result, "PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        TestLogManager.error("Test failed");
        TestLogManager.error(result.getThrowable());
        finalizeLog(result, "FAILED");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TestLogManager.warn("Test skipped");
        if (result.getThrowable() != null) {
            TestLogManager.warn("Skip reason: " + result.getThrowable().getMessage());
        }
        finalizeLog(result, "SKIPPED");
    }

    private String resolveDisplayName(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();

        if (method == null) {
            return null;
        }

        Test testAnnotation = method.getAnnotation(Test.class);
        if (testAnnotation != null) {
            if (!testAnnotation.description().isBlank()) {
                return testAnnotation.description().trim();
            }

            if (!testAnnotation.testName().isBlank()) {
                return testAnnotation.testName().trim();
            }
        }

        Description allureDescription = method.getAnnotation(Description.class);
        if (allureDescription != null && !allureDescription.value().isBlank()) {
            return allureDescription.value().trim();
        }

        return humanizeMethodName(method.getName());
    }

    private String humanizeMethodName(String methodName) {
        if (methodName == null || methodName.isBlank()) {
            return methodName;
        }

        String pretty = methodName
                .replaceAll("([a-z])([A-Z])", "$1 $2")
                .replace('_', ' ')
                .replaceFirst("^(?i)test\\s*", "")
                .trim();

        if (pretty.isEmpty()) {
            return methodName;
        }

        return Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1);
    }

    private void finalizeLog(ITestResult result, String status) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        TestLogManager.info("Finished with status: " + status + " (" + durationMs + " ms)");
        TestLogManager.attachToAllure("Execution Log");
    }
}