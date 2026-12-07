package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.pages.components.DataTable;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Admin → User Management → Users. */
public class AdminUsersPage extends AppPage {

    private static final By SEARCH_BUTTON = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private static final By RESET_BUTTON = By.xpath("//button[normalize-space()='Reset']");

    public AdminUsersPage(WebDriver driver) {
        super(driver);
    }

    public AdminUsersPage searchByUsername(String username) {
        step("Search system users by username: " + username);
        type(inputByLabel("Username"), username);
        click(SEARCH_BUTTON);
        waitForLoader();
        return this;
    }

    public AdminUsersPage filterByRole(String role) {
        step("Filter system users by role: " + role);
        selectOption("User Role", role);
        click(SEARCH_BUTTON);
        waitForLoader();
        return this;
    }

    public AdminUsersPage resetFilters() {
        click(RESET_BUTTON);
        waitForLoader();
        return this;
    }

    public DataTable results() {
        return new DataTable(driver);
    }
}
