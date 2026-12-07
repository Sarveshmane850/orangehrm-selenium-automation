package com.sarveshmane.orangehrm.reporting;

import com.aventstack.extentreports.ExtentTest;

/** Keeps the current report node per thread, so steps log to the right test when running in parallel. */
public final class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    public static void setTest(ExtentTest test) {
        TEST.set(test);
    }

    public static ExtentTest getTest() {
        return TEST.get();
    }

    public static void removeTest() {
        TEST.remove();
    }

    /** Logs a readable step to the report (no-op when running outside the listener). */
    public static void step(String message) {
        ExtentTest test = TEST.get();
        if (test != null) {
            test.info(message);
        }
    }
}
