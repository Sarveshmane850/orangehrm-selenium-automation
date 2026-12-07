package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.config.ConfigReader;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public static final String PATH = "/web/index.php/auth/login";

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector(".oxd-alert-content-text");
    private static final By FORGOT_PASSWORD = By.cssSelector(".orangehrm-login-forgot-header");
    private static final By BRANDING = By.cssSelector(".orangehrm-login-branding img");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        step("Open the login page");
        driver.get(ConfigReader.url(PATH));
        return waitUntilLoaded();
    }

    public LoginPage waitUntilLoaded() {
        visible(USERNAME);
        return this;
    }

    public boolean isDisplayed() {
        return isVisible(USERNAME, Duration.ofSeconds(10)) && isVisible(BRANDING, Duration.ofSeconds(5));
    }

    public DashboardPage loginAs(String username, String password) {
        submitCredentials(username, password);
        return new DashboardPage(driver).waitUntilLoaded();
    }

    /** Submits the form and stays on the login page (for negative tests). */
    public LoginPage attemptLogin(String username, String password) {
        submitCredentials(username, password);
        return this;
    }

    public String getErrorMessage() {
        return text(ERROR_ALERT);
    }

    public ForgotPasswordPage openForgotPassword() {
        step("Open 'Forgot your password?'");
        click(FORGOT_PASSWORD);
        return new ForgotPasswordPage(driver).waitUntilLoaded();
    }

    private void submitCredentials(String username, String password) {
        step("Log in as '" + username + "'");
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }
}
