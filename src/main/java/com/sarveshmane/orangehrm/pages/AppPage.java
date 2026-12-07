package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.pages.components.SideMenu;
import com.sarveshmane.orangehrm.pages.components.TopBar;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Base for every page shown after login: gives access to the side menu, top bar and module navigation. */
public abstract class AppPage extends BasePage {

    private static final By MODULE_HEADER = By.cssSelector(".oxd-topbar-header-breadcrumb h6");

    protected AppPage(WebDriver driver) {
        super(driver);
    }

    public SideMenu sideMenu() {
        return new SideMenu(driver);
    }

    public TopBar topBar() {
        return new TopBar(driver);
    }

    /** Module name shown in the top bar, e.g. "Dashboard", "PIM", "Admin". */
    public String getModuleHeader() {
        waitForLoader();
        return text(MODULE_HEADER);
    }

    public DashboardPage goToDashboard() {
        sideMenu().open("Dashboard");
        return new DashboardPage(driver);
    }

    public PimEmployeeListPage goToPim() {
        sideMenu().open("PIM");
        return new PimEmployeeListPage(driver);
    }

    public AdminUsersPage goToAdmin() {
        sideMenu().open("Admin");
        return new AdminUsersPage(driver);
    }

    public LeaveListPage goToLeave() {
        sideMenu().open("Leave");
        return new LeaveListPage(driver);
    }

    public EmployeeDetailsPage goToMyInfo() {
        sideMenu().open("My Info");
        return new EmployeeDetailsPage(driver);
    }
}
