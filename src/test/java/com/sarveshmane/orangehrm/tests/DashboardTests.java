package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.pages.DashboardPage;
import java.util.List;
import org.testng.annotations.Test;

public class DashboardTests extends BaseTest {

    private static final List<String> CORE_WIDGETS = List.of("Time at Work", "My Actions", "Quick Launch");
    private static final List<String> CORE_MODULES = List.of(
            "Admin", "PIM", "Leave", "Time", "Recruitment", "My Info", "Performance", "Dashboard", "Directory");

    @Test(groups = {"smoke", "regression"}, description = "Dashboard shows the core widgets")
    public void dashboardShowsCoreWidgets() {
        List<String> widgets = loginAsAdmin().getWidgetTitles();

        assertTrue(widgets.containsAll(CORE_WIDGETS), "Missing widgets. Found: " + widgets);
    }

    @Test(groups = "regression", description = "Side menu lists every core module")
    public void sideMenuListsCoreModules() {
        List<String> modules = loginAsAdmin().sideMenu().getModules();

        assertTrue(modules.containsAll(CORE_MODULES), "Missing modules. Found: " + modules);
    }

    @Test(groups = "regression", description = "Menu search filters modules as you type")
    public void menuSearchFiltersModules() {
        List<String> results = loginAsAdmin().sideMenu().search("Lea");

        assertEquals(results, List.of("Leave"));
    }

    @Test(groups = "regression", description = "Signed-in user's name is shown in the header")
    public void headerShowsSignedInUser() {
        DashboardPage dashboard = loginAsAdmin();

        assertFalse(dashboard.topBar().getLoggedInUserName().isBlank(), "User name should be displayed");
    }
}
