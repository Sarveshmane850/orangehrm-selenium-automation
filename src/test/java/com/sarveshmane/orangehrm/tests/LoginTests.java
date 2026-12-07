package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.config.ConfigReader;
import com.sarveshmane.orangehrm.dataproviders.TestDataProviders;
import com.sarveshmane.orangehrm.pages.DashboardPage;
import com.sarveshmane.orangehrm.pages.LoginPage;
import com.sarveshmane.orangehrm.pages.PimEmployeeListPage;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;

public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Admin can sign in and lands on the Dashboard")
    public void validLoginOpensDashboard() {
        DashboardPage dashboard = loginAsAdmin();

        assertEquals(dashboard.getModuleHeader(), "Dashboard");
        assertTrue(dashboard.getCurrentUrl().contains("/dashboard"), "URL should point to the dashboard");
    }

    @Test(groups = "regression", dataProvider = "invalidLogins", dataProviderClass = TestDataProviders.class,
            description = "Invalid credentials are rejected with a clear message")
    public void invalidLoginIsRejected(Map<String, String> data) {
        LoginPage login = openLoginPage().attemptLogin(data.get("username"), data.get("password"));

        assertEquals(login.getErrorMessage(), data.get("expected"), "Case: " + data.get("case"));
        assertTrue(login.getCurrentUrl().contains(LoginPage.PATH), "User should stay on the login page");
    }

    @Test(groups = "regression", description = "Empty username and password show 'Required' on both fields")
    public void emptyCredentialsShowRequiredErrors() {
        List<String> errors = openLoginPage().attemptLogin("", "").getFieldErrors();

        assertEquals(errors, List.of("Required", "Required"));
    }

    @Test(groups = {"smoke", "regression"}, description = "Logging out returns the user to the login page")
    public void logoutReturnsToLoginPage() {
        LoginPage login = loginAsAdmin().topBar().logout();

        assertTrue(login.isDisplayed(), "Login form should be shown after logout");
    }

    @Test(groups = "regression", description = "Protected pages redirect anonymous users to login")
    public void protectedPageRedirectsToLogin() {
        driver().get(ConfigReader.url(PimEmployeeListPage.PATH));
        LoginPage login = new LoginPage(driver()).waitUntilLoaded();

        assertTrue(login.getCurrentUrl().contains(LoginPage.PATH), "Should be redirected to the login page");
    }
}
