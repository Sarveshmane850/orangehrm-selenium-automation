package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.config.ConfigReader;
import com.sarveshmane.orangehrm.pages.components.DataTable;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PimEmployeeListPage extends AppPage {

    public static final String PATH = "/web/index.php/pim/viewEmployeeList";

    private static final By ADD_BUTTON = By.xpath(
            "//div[contains(@class,'orangehrm-header-container')]//button[normalize-space()='Add']");
    private static final By SEARCH_BUTTON = By.xpath("//button[@type='submit' and normalize-space()='Search']");

    public PimEmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public PimEmployeeListPage open() {
        driver.get(ConfigReader.url(PATH));
        waitForLoader();
        return this;
    }

    public AddEmployeePage clickAdd() {
        step("Click 'Add' in PIM");
        click(ADD_BUTTON);
        return new AddEmployeePage(driver).waitUntilLoaded();
    }

    public PimEmployeeListPage searchByEmployeeId(String employeeId) {
        step("Search employees by Id: " + employeeId);
        type(inputByLabel("Employee Id"), employeeId);
        click(SEARCH_BUTTON);
        waitForLoader();
        return this;
    }

    public DataTable results() {
        return new DataTable(driver);
    }
}
