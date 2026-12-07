package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.pages.EmployeeDetailsPage;
import java.util.List;
import org.testng.annotations.Test;

public class MyInfoTests extends BaseTest {

    private static final List<String> PROFILE_TABS = List.of(
            "Personal Details", "Contact Details", "Emergency Contacts", "Dependents",
            "Immigration", "Job", "Salary", "Qualifications", "Memberships");

    @Test(groups = {"smoke", "regression"}, description = "My Info shows every profile section")
    public void myInfoShowsProfileTabs() {
        List<String> tabs = loginAsAdmin().goToMyInfo().waitUntilLoaded().getTabs();

        assertTrue(tabs.containsAll(PROFILE_TABS), "Missing tabs. Found: " + tabs);
    }

    @Test(groups = "regression", description = "My Info is pre-filled with the signed-in user's details")
    public void myInfoIsPrefilled() {
        EmployeeDetailsPage myInfo = loginAsAdmin().goToMyInfo();

        assertFalse(myInfo.getFirstName().isBlank(), "First name should be filled in");
        assertTrue(myInfo.getCurrentUrl().contains("/pim/viewPersonalDetails"));
    }
}
