package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.models.Employee;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddEmployeePage extends AppPage {

    private static final By FIRST_NAME = By.name("firstName");
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By LAST_NAME = By.name("lastName");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage waitUntilLoaded() {
        visible(FIRST_NAME);
        waitForLoader();
        return this;
    }

    public AddEmployeePage fill(Employee employee) {
        step("Fill employee: " + employee.displayName() + " (Id " + employee.employeeId() + ")");
        type(FIRST_NAME, employee.firstName());
        type(MIDDLE_NAME, employee.middleName());
        type(LAST_NAME, employee.lastName());
        type(inputByLabel("Employee Id"), employee.employeeId());
        return this;
    }

    /** Saves and lands on the new employee's Personal Details page. */
    public EmployeeDetailsPage save() {
        step("Save the new employee");
        click(SAVE_BUTTON);
        return new EmployeeDetailsPage(driver);
    }

    /** Saves when validation is expected to block the form. */
    public AddEmployeePage saveExpectingErrors() {
        step("Save with missing fields");
        click(SAVE_BUTTON);
        return this;
    }
}
