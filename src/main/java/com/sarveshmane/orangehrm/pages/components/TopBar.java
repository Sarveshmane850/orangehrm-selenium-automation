package com.sarveshmane.orangehrm.pages.components;

import com.sarveshmane.orangehrm.pages.BasePage;
import com.sarveshmane.orangehrm.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The header with the signed-in user's menu. */
public class TopBar extends BasePage {

    private static final By USER_DROPDOWN = By.cssSelector(".oxd-userdropdown-tab");
    private static final By USER_NAME = By.cssSelector(".oxd-userdropdown-name");
    private static final By LOGOUT = By.xpath("//a[@role='menuitem' and normalize-space()='Logout']");

    public TopBar(WebDriver driver) {
        super(driver);
    }

    public String getLoggedInUserName() {
        return text(USER_NAME);
    }

    public LoginPage logout() {
        step("Log out");
        click(USER_DROPDOWN);
        click(LOGOUT);
        return new LoginPage(driver).waitUntilLoaded();
    }
}
