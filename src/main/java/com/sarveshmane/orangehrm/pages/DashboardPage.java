package com.sarveshmane.orangehrm.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends AppPage {

    private static final By GRID = By.cssSelector(".orangehrm-dashboard-grid");
    private static final By WIDGET_TITLES = By.cssSelector(".orangehrm-dashboard-widget-name p");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public DashboardPage waitUntilLoaded() {
        visible(GRID);
        waitForLoader();
        return this;
    }

    public List<String> getWidgetTitles() {
        allVisible(WIDGET_TITLES);
        return texts(WIDGET_TITLES);
    }
}
