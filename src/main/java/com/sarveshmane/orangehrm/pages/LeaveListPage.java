package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.pages.components.DataTable;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Leave → Leave List (the module's landing page for an admin). */
public class LeaveListPage extends AppPage {

    private static final By FILTER_TITLE = By.cssSelector(".oxd-table-filter-title");
    private static final By TOP_NAV_ITEMS = By.cssSelector(".oxd-topbar-body-nav-tab-item");
    private static final By SEARCH_BUTTON = By.xpath("//button[@type='submit' and normalize-space()='Search']");

    public LeaveListPage(WebDriver driver) {
        super(driver);
    }

    public String getFilterTitle() {
        return text(FILTER_TITLE);
    }

    public List<String> getTopNavItems() {
        allVisible(TOP_NAV_ITEMS);
        return texts(TOP_NAV_ITEMS);
    }

    public LeaveListPage search() {
        step("Search the leave list with default filters");
        click(SEARCH_BUTTON);
        waitForLoader();
        return this;
    }

    public DataTable results() {
        return new DataTable(driver);
    }

    public AssignLeavePage openAssignLeave() {
        step("Open 'Assign Leave'");
        click(By.xpath("//a[contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='Assign Leave']"));
        return new AssignLeavePage(driver).waitUntilLoaded();
    }
}
