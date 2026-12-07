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

/** Builds the Extent report: one node per test, steps, and a screenshot on every failure. */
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
        ExtentTestManager.getTest().pass("Passed");
        LOG.info("✔ {}", result.getMethod().getMethodName());
        ExtentTestManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String name = result.getMethod().getMethodName();
        LOG.error("✘ {}: {}", name, result.getThrowable() == null ? "" : result.getThrowable().getMessage());

        Object stored = result.getAttribute(BaseTest.SCREENSHOT_ATTRIBUTE);
        String base64 = stored instanceof String s ? s : null;
        if (base64 == null && DriverManager.hasDriver()) {
            base64 = ScreenshotUtils.capture(DriverManager.getDriver(), name);
            result.setAttribute(BaseTest.SCREENSHOT_ATTRIBUTE, base64);
        }

        ExtentTest test = ExtentTestManager.getTest();
        if (base64 != null) {
            test.fail(result.getThrowable(), MediaEntityBuilder.createScreenCaptureFromBase64String(base64, name).build());
        } else {
            test.fail(result.getThrowable());
        }
        ExtentTestManager.removeTest();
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
