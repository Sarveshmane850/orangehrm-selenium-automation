package com.sarveshmane.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ForgotPasswordPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By RESET_BUTTON = By.cssSelector("button[type='submit']");
    private static final By CANCEL_BUTTON = By.cssSelector(".orangehrm-forgot-password-button--cancel");
    private static final By TITLE = By.cssSelector(".orangehrm-forgot-password-title");

    public ForgotPasswordPage(WebDriver driver) {
        super(driver);
    }

    public ForgotPasswordPage waitUntilLoaded() {
        visible(RESET_BUTTON);
        return this;
    }

    public String getTitle() {
        return text(TITLE);
    }

    /** Title on the page shown after submitting a request (waits for the request form to go away). */
    public String getOutcomeTitle() {
        wait.until(d -> !d.getCurrentUrl().contains("requestPasswordResetCode"));
        return text(TITLE);
    }

    public ForgotPasswordPage requestReset(String username) {
        step("Request a password reset for '" + username + "'");
        type(USERNAME, username);
        click(RESET_BUTTON);
        return this;
    }

    public LoginPage cancel() {
        step("Cancel the password reset");
        click(CANCEL_BUTTON);
        return new LoginPage(driver).waitUntilLoaded();
    }
}
