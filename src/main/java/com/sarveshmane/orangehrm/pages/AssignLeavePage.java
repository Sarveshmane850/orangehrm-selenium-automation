package com.sarveshmane.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AssignLeavePage extends AppPage {

    private static final By TITLE = By.cssSelector(".orangehrm-main-title");
    private static final By ASSIGN_BUTTON = By.xpath("//button[@type='submit' and normalize-space()='Assign']");

    public AssignLeavePage(WebDriver driver) {
        super(driver);
    }

    public AssignLeavePage waitUntilLoaded() {
        visible(ASSIGN_BUTTON);
        waitForLoader();
        return this;
    }

    public String getTitle() {
        return text(TITLE);
    }

    public AssignLeavePage submitEmptyForm() {
        step("Submit 'Assign Leave' without filling it in");
        click(ASSIGN_BUTTON);
        return this;
    }
}
