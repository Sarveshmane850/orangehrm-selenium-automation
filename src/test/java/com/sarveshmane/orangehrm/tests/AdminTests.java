package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.config.ConfigReader;
import com.sarveshmane.orangehrm.pages.AdminUsersPage;
import com.sarveshmane.orangehrm.pages.components.DataTable;
import com.sarveshmane.orangehrm.utils.RandomData;
import java.util.List;
import org.testng.annotations.Test;

/** Admin → User Management. Read-only checks, so the shared demo data is never changed. */
public class AdminTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Searching by username returns that user")
    public void searchUserByUsername() {
        String username = ConfigReader.get("admin.username");

        DataTable results = loginAsAdmin().goToAdmin().searchByUsername(username).results();

        List<String> usernames = results.getColumn("Username");
        assertFalse(usernames.isEmpty(), "Expected at least one user");
        assertTrue(usernames.stream().allMatch(u -> u.equalsIgnoreCase(username)), "Unexpected users: " + usernames);
    }

    @Test(groups = "regression", description = "Filtering by role 'Admin' only returns admins")
    public void filterUsersByAdminRole() {
        List<String> roles = loginAsAdmin().goToAdmin().filterByRole("Admin").results().getColumn("User Role");

        assertFalse(roles.isEmpty(), "Expected at least one admin user");
        assertTrue(roles.stream().allMatch("Admin"::equals), "Non-admin roles returned: " + roles);
    }

    @Test(groups = "regression", description = "An unknown username shows 'No Records Found'")
    public void unknownUsernameShowsNoRecords() {
        AdminUsersPage admin = loginAsAdmin().goToAdmin().searchByUsername(RandomData.username());

        assertEquals(admin.results().getRecordsLabel(), "No Records Found");
        assertEquals(admin.results().getRowCount(), 0);
    }

    @Test(groups = "regression", description = "The Admin module opens on User Management")
    public void adminModuleHeader() {
        AdminUsersPage admin = loginAsAdmin().goToAdmin();

        assertEquals(admin.getModuleHeader(), "Admin");
        assertTrue(admin.getCurrentUrl().contains("/admin/viewSystemUsers"));
    }
}
