package com.sarveshmane.orangehrm.pages.components;

import com.sarveshmane.orangehrm.pages.BasePage;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The left navigation panel available on every page after login. */
public class SideMenu extends BasePage {

    private static final By ITEM_NAMES = By.cssSelector(".oxd-main-menu-item--name");
    private static final By SEARCH = By.cssSelector(".oxd-main-menu-search input");

    public SideMenu(WebDriver driver) {
        super(driver);
    }

    public void open(String module) {
        step("Open module: " + module);
        click(By.xpath("//span[contains(@class,'oxd-main-menu-item--name') and normalize-space()=" + xpathLiteral(module) + "]"));
        waitForLoader();
    }

    public List<String> getModules() {
        allVisible(ITEM_NAMES);
        return texts(ITEM_NAMES);
    }

    public List<String> search(String term) {
        step("Search the menu for: " + term);
        type(SEARCH, term);
        return texts(ITEM_NAMES);
    }
}
