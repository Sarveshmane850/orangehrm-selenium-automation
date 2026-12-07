package com.sarveshmane.orangehrm.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.driver.DriverManager;
import com.sarveshmane.orangehrm.reporting.ExtentManager;
import com.sarveshmane.orangehrm.reporting.ExtentTestManager;
import com.sarveshmane.orangehrm.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Builds the Extent report: one node per test, steps, and screenshots (every failure, or every test). */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentManager.getInstance()
                .createTest(result.getTestClass().getRealClass().getSimpleName() + " · " + result.getMethod().getMethodName(),
                        description == null ? "" : description)
                .assignCategory(result.getMethod().getGroups());
        ExtentTestManager.setTest(test);
        LOG.info("▶ {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String base64 = BaseTest.needsScreenshot(result) ? screenshotFor(result, name) : null;
        ExtentTest test = ExtentTestManager.getTest();
        if (base64 != null) {
            test.pass("Passed", MediaEntityBuilder.createScreenCaptureFromBase64String(base64, name).build());
        } else {
            test.pass("Passed");
        }
        LOG.info("✔ {}", name);
        ExtentTestManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String name = result.getMethod().getMethodName();
        LOG.error("✘ {}: {}", name, result.getThrowable() == null ? "" : result.getThrowable().getMessage());

        String base64 = screenshotFor(result, name);

        ExtentTest test = ExtentTestManager.getTest();
        if (base64 != null) {
            test.fail(result.getThrowable(), MediaEntityBuilder.createScreenCaptureFromBase64String(base64, name).build());
        } else {
            test.fail(result.getThrowable());
        }
        ExtentTestManager.removeTest();
    }

    /** Reuses the screenshot BaseTest took, or takes one now if the browser is still open. */
    private static String screenshotFor(ITestResult result, String name) {
        Object stored = result.getAttribute(BaseTest.SCREENSHOT_ATTRIBUTE);
        if (stored instanceof String s) {
            return s;
        }
        if (!DriverManager.hasDriver()) {
            return null;
        }
        String base64 = ScreenshotUtils.capture(DriverManager.getDriver(), name);
        result.setAttribute(BaseTest.SCREENSHOT_ATTRIBUTE, base64);
        return base64;
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test == null) {
            test = ExtentManager.getInstance().createTest(result.getMethod().getMethodName());
        }
        if (result.wasRetried()) {
            test.skip("Failed on the first attempt and was retried");
        } else {
            test.skip(result.getThrowable() == null ? "Skipped" : result.getThrowable().getMessage());
        }
        ExtentTestManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
        LOG.info("Report written to {}", ExtentManager.REPORT_PATH);
    }
}
