package com.sarveshmane.orangehrm.base;

import com.sarveshmane.orangehrm.config.ConfigReader;
import com.sarveshmane.orangehrm.driver.DriverFactory;
import com.sarveshmane.orangehrm.driver.DriverManager;
import com.sarveshmane.orangehrm.pages.DashboardPage;
import com.sarveshmane.orangehrm.pages.LoginPage;
import com.sarveshmane.orangehrm.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Starts a fresh browser for every test and closes it afterwards, so tests stay independent. */
public abstract class BaseTest {

    public static final String SCREENSHOT_ATTRIBUTE = "screenshot";

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        WebDriver driver = DriverFactory.createDriver(ConfigReader.get("browser"), ConfigReader.getBoolean("headless"));
        DriverManager.setDriver(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (needsScreenshot(result) && DriverManager.hasDriver()
                && result.getAttribute(SCREENSHOT_ATTRIBUTE) == null) {
            // Capture before quitting, in case the listener runs after this method.
            result.setAttribute(SCREENSHOT_ATTRIBUTE,
                    ScreenshotUtils.capture(DriverManager.getDriver(), result.getMethod().getMethodName()));
        }
        DriverManager.quitDriver();
    }

    /** Failures always get a screenshot; passed tests too when screenshot.mode=always. */
    public static boolean needsScreenshot(ITestResult result) {
        return switch (result.getStatus()) {
            case ITestResult.FAILURE -> true;
            case ITestResult.SUCCESS -> "always".equalsIgnoreCase(ConfigReader.get("screenshot.mode"));
            default -> false;
        };
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    protected LoginPage openLoginPage() {
        return new LoginPage(driver()).open();
    }

    protected DashboardPage loginAsAdmin() {
        return openLoginPage().loginAs(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
    }
}
