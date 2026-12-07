package com.sarveshmane.orangehrm.listeners;

import com.sarveshmane.orangehrm.config.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Retries a failed test (retry.count times) to absorb the shared demo site's occasional slowness. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < ConfigReader.getInt("retry.count")) {
            attempts++;
            return true;
        }
        return false;
    }
}
