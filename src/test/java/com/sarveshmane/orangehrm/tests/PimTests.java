package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.dataproviders.TestDataProviders;
import com.sarveshmane.orangehrm.models.Employee;
import com.sarveshmane.orangehrm.pages.EmployeeDetailsPage;
import com.sarveshmane.orangehrm.pages.PimEmployeeListPage;
import com.sarveshmane.orangehrm.pages.components.DataTable;
import com.sarveshmane.orangehrm.utils.RandomData;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;

/** PIM (Personnel Information Management): create, find, update and delete employees. */
public class PimTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "A new employee can be added and their profile opens")
    public void addEmployeeOpensProfile() {
        Employee employee = RandomData.employee();

        EmployeeDetailsPage profile = loginAsAdmin().goToPim().clickAdd().fill(employee).save();

        assertEquals(profile.getToastMessage(), "Successfully Saved");
        assertEquals(profile.getEmployeeName(), employee.displayName());
        assertEquals(profile.getFieldValue("Employee Id"), employee.employeeId());
    }

    @Test(groups = "regression", dataProvider = "employees", dataProviderClass = TestDataProviders.class,
            description = "Employees from test data are created with the right names")
    public void addEmployeesFromTestData(Map<String, String> data) {
        Employee employee = new Employee(data.get("firstName"), data.get("middleName"), data.get("lastName"),
                RandomData.employeeId());

        EmployeeDetailsPage profile = loginAsAdmin().goToPim().clickAdd().fill(employee).save();

        assertEquals(profile.getEmployeeName(), employee.displayName());
    }

    @Test(groups = "regression", description = "First and last name are mandatory")
    public void addEmployeeRequiresNames() {
        List<String> errors = loginAsAdmin().goToPim().clickAdd()
                .fill(new Employee("", "", "", RandomData.employeeId()))
                .saveExpectingErrors()
                .getFieldErrors();

        assertEquals(errors, List.of("Required", "Required"));
    }

    @Test(groups = {"smoke", "regression"}, description = "A new employee can be found by Employee Id")
    public void searchEmployeeById() {
        Employee employee = RandomData.employee();
        EmployeeDetailsPage profile = loginAsAdmin().goToPim().clickAdd().fill(employee).save();
        profile.getEmployeeName(); // wait until saved

        DataTable results = profile.goToPim().searchByEmployeeId(employee.employeeId()).results();

        assertEquals(results.getRecordsLabel(), "(1) Record Found");
        assertEquals(results.getColumn("Id"), List.of(employee.employeeId()));
        assertTrue(results.getColumn("Last Name").get(0).contains(employee.lastName()));
    }

    @Test(groups = "regression", description = "Personal details can be updated and are kept after reload")
    public void updatePersonalDetails() {
        Employee employee = RandomData.employee();
        String otherId = "OID-" + employee.employeeId();
        String license = "MH12-" + employee.employeeId();

        EmployeeDetailsPage profile = loginAsAdmin().goToPim().clickAdd().fill(employee).save()
                .waitUntilLoaded()
                .setField("Other Id", otherId)
                .setField("Driver's License Number", license)
                .savePersonalDetails();

        assertEquals(profile.getToastMessage(), "Successfully Updated");
        profile.refresh();
        assertEquals(profile.getFieldValue("Other Id"), otherId);
        assertEquals(profile.getFieldValue("Driver's License Number"), license);
    }

    @Test(groups = "regression", description = "An employee can be deleted and no longer appears in search")
    public void deleteEmployee() {
        Employee employee = RandomData.employee();
        loginAsAdmin().goToPim().clickAdd().fill(employee).save().getEmployeeName();

        PimEmployeeListPage list = new PimEmployeeListPage(driver()).open().searchByEmployeeId(employee.employeeId());
        list.results().deleteRow(0);
        assertEquals(list.getToastMessage(), "Successfully Deleted");

        list.searchByEmployeeId(employee.employeeId());
        assertEquals(list.results().getRecordsLabel(), "No Records Found");
    }
}
