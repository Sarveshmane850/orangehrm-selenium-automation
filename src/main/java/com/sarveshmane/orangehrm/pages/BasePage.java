package com.sarveshmane.orangehrm.pages;

import com.sarveshmane.orangehrm.config.ConfigReader;
import com.sarveshmane.orangehrm.reporting.ExtentTestManager;
import java.time.Duration;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Platform;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared behaviour for every page: explicit waits (no implicit waits or Thread.sleep),
 * OrangeHRM loader handling and resilient click/type helpers.
 */
public abstract class BasePage {

    private static final By LOADER = By.cssSelector(".oxd-loading-spinner, .oxd-form-loader");
    private static final By TOAST_MESSAGE = By.cssSelector(".oxd-toast .oxd-text--toast-message");
    private static final By FIELD_ERRORS = By.cssSelector(".oxd-input-field-error-message");

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    // ---------- element helpers ----------

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> allVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected void click(By locator) {
        waitForLoader();
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try {
            element.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            log.debug("Normal click failed on {}, retrying with JavaScript", locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", visible(locator));
        }
    }

    /** Clears the field reliably (OrangeHRM's Vue inputs ignore WebElement.clear()) and types the value. */
    protected void type(By locator, String value) {
        waitForLoader();
        WebElement element = visible(locator);
        Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
        element.sendKeys(Keys.chord(selectAll, "a"), Keys.DELETE);
        if (value != null && !value.isEmpty()) {
            element.sendKeys(value);
        }
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected List<String> texts(By locator) {
        return driver.findElements(locator).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(t -> !t.isEmpty())
                .toList();
    }

    protected String valueOf(By locator) {
        String value = visible(locator).getDomProperty("value");
        return value == null ? "" : value;
    }

    protected boolean isVisible(By locator, Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isPresentNow(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // ---------- OrangeHRM specific ----------

    /** Input that belongs to a form label, e.g. inputByLabel("Employee Id"). */
    protected By inputByLabel(String label) {
        return By.xpath("//label[normalize-space()=" + xpathLiteral(label) + "]"
                + "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-input-group ')]//input");
    }

    /** Opens an OrangeHRM custom select by its label and picks an option. */
    protected void selectOption(String label, String option) {
        click(By.xpath("//label[normalize-space()=" + xpathLiteral(label) + "]"
                + "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-input-group ')]"
                + "//div[contains(@class,'oxd-select-text')]"));
        click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()=" + xpathLiteral(option) + "]"));
    }

    /**
     * Quotes text safely for XPath, including values with apostrophes
     * such as "Driver's License Number".
     */
    protected static String xpathLiteral(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }
        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }
        return "concat('" + text.replace("'", "', \"'\", '") + "')";
    }

    /** Waits for the spinner to appear briefly (if it does) and then disappear. */
    public void waitForLoader() {
        try {
            new WebDriverWait(driver, Duration.ofMillis(600))
                    .until(ExpectedConditions.presenceOfElementLocated(LOADER));
        } catch (TimeoutException ignored) {
            // the loader did not show up, which is fine
        }
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));
        } catch (TimeoutException e) {
            log.warn("Loader was still visible after {}s", ConfigReader.get("explicit.wait"));
        }
    }

    public String getToastMessage() {
        return text(TOAST_MESSAGE);
    }

    /** Validation messages shown under form fields, e.g. "Required". */
    public List<String> getFieldErrors() {
        try {
            allVisible(FIELD_ERRORS);
        } catch (TimeoutException e) {
            return List.of();
        }
        return texts(FIELD_ERRORS);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Writes a step to the HTML report and the log at the same time. */
    protected void step(String message) {
        log.info(message);
        ExtentTestManager.step(message);
    }
}
