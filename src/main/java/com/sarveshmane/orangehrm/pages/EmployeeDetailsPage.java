package com.sarveshmane.orangehrm.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** An employee's profile (Personal Details tab). Also used for "My Info". */
public class EmployeeDetailsPage extends AppPage {

    private static final By EMPLOYEE_NAME = By.cssSelector(".orangehrm-edit-employee-name h6");
    private static final By FIRST_NAME = By.name("firstName");
    private static final By TABS = By.cssSelector(".orangehrm-tabs .orangehrm-tabs-item");
    private static final By PERSONAL_DETAILS_SAVE = By.xpath(
            "//h6[normalize-space()='Personal Details']/following::button[@type='submit'][1]");

    public EmployeeDetailsPage(WebDriver driver) {
        super(driver);
    }

    /** Waits until the profile has finished loading its data, so edits are not overwritten. */
    public EmployeeDetailsPage waitUntilLoaded() {
        wait.until(d -> d.getCurrentUrl().contains("/pim/viewPersonalDetails"));
        waitForLoader();
        wait.until(d -> !valueOf(FIRST_NAME).isBlank());
        return this;
    }

    public String getEmployeeName() {
        waitUntilLoaded();
        wait.until(d -> !d.findElement(EMPLOYEE_NAME).getText().isBlank());
        return text(EMPLOYEE_NAME);
    }

    public String getFirstName() {
        waitUntilLoaded();
        return valueOf(FIRST_NAME);
    }

    public String getFieldValue(String label) {
        waitUntilLoaded();
        return valueOf(inputByLabel(label));
    }

    public EmployeeDetailsPage setField(String label, String value) {
        waitUntilLoaded();
        step("Set '" + label + "' to " + value);
        type(inputByLabel(label), value);
        return this;
    }

    public EmployeeDetailsPage savePersonalDetails() {
        step("Save Personal Details");
        click(PERSONAL_DETAILS_SAVE);
        return this;
    }

    public List<String> getTabs() {
        allVisible(TABS);
        return texts(TABS);
    }

    public EmployeeDetailsPage refresh() {
        driver.navigate().refresh();
        return waitUntilLoaded();
    }
}
