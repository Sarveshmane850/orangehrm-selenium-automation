package com.sarveshmane.orangehrm.pages.components;

import com.sarveshmane.orangehrm.pages.BasePage;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Reads OrangeHRM's result tables (PIM employee list, Admin users, Leave list) by column name. */
public class DataTable extends BasePage {

    private static final By HEADER_CELLS = By.cssSelector(".oxd-table-header .oxd-table-header-cell");
    private static final By ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By CELLS = By.cssSelector(".oxd-table-cell");
    /** "(3) Records Found" / "(1) Record Found" / "No Records Found", wherever the page places it. */
    private static final By RECORDS_LABEL = By.xpath(
            "//span[contains(normalize-space(),'Record') and contains(normalize-space(),'Found')]");

    public DataTable(WebDriver driver) {
        super(driver);
    }

    /** E.g. "(3) Records Found" or "No Records Found". */
    public String getRecordsLabel() {
        waitForLoader();
        return text(RECORDS_LABEL);
    }

    public int getRowCount() {
        waitForLoader();
        return driver.findElements(ROWS).size();
    }

    public List<String> getHeaders() {
        return driver.findElements(HEADER_CELLS).stream().map(e -> e.getText().trim()).toList();
    }

    /** All values in a column, located by its header text (e.g. "Username", "Id"). */
    public List<String> getColumn(String header) {
        waitForLoader();
        List<String> headers = getHeaders();
        int index = headers.indexOf(header);
        if (index < 0) {
            throw new IllegalArgumentException("Column '" + header + "' not found. Columns: " + headers);
        }
        List<String> values = new ArrayList<>();
        for (WebElement row : driver.findElements(ROWS)) {
            List<WebElement> cells = row.findElements(CELLS);
            if (index < cells.size()) {
                values.add(cells.get(index).getText().trim());
            }
        }
        return values;
    }

    public void deleteRow(int rowIndex) {
        step("Delete row " + (rowIndex + 1));
        click(By.xpath("(//div[contains(@class,'oxd-table-body')]//div[contains(@class,'oxd-table-card')])["
                + (rowIndex + 1) + "]//i[contains(@class,'bi-trash')]/parent::button"));
        click(By.xpath("//button[normalize-space()='Yes, Delete']"));
    }
}
