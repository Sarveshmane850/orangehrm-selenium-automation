package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.pages.AssignLeavePage;
import com.sarveshmane.orangehrm.pages.LeaveListPage;
import java.util.List;
import org.testng.annotations.Test;

public class LeaveTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Leave module opens on the Leave List with its sub-menus")
    public void leaveListLoads() {
        LeaveListPage leave = loginAsAdmin().goToLeave();

        assertEquals(leave.getFilterTitle(), "Leave List");
        List<String> nav = leave.getTopNavItems();
        assertTrue(nav.containsAll(List.of("Apply", "My Leave", "Leave List", "Assign Leave")), "Sub-menus: " + nav);
    }

    @Test(groups = "regression", description = "Searching the leave list returns a result summary")
    public void leaveListSearchShowsSummary() {
        String label = loginAsAdmin().goToLeave().search().results().getRecordsLabel();

        assertTrue(label.matches("\\(\\d+\\) Records? Found|No Records Found"), "Unexpected summary: " + label);
    }

    @Test(groups = "regression", description = "Assign Leave validates mandatory fields")
    public void assignLeaveValidatesRequiredFields() {
        AssignLeavePage assign = loginAsAdmin().goToLeave().openAssignLeave();
        assertEquals(assign.getTitle(), "Assign Leave");

        List<String> errors = assign.submitEmptyForm().getFieldErrors();

        assertTrue(errors.size() >= 2 && errors.stream().allMatch("Required"::equals), "Errors: " + errors);
    }
}
