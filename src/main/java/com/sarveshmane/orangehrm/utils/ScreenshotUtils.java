package com.sarveshmane.orangehrm.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

/** Captures screenshots as Base64 (embedded in the report) and as PNG files (kept as CI artifacts). */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final Path SCREENSHOT_DIR = Paths.get("reports", "screenshots");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    /** Returns the screenshot as Base64, also saving a PNG copy. Returns null if the browser is gone. */
    public static String capture(WebDriver driver, String name) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            saveCopy(png, name);
            return Base64.getEncoder().encodeToString(png);
        } catch (WebDriverException e) {
            LOG.warn("Could not take screenshot for {}: {}", name, e.getMessage());
            return null;
        }
    }

    private static void saveCopy(byte[] png, String name) {
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String safeName = name.replaceAll("[^A-Za-z0-9_-]", "_");
            Files.write(SCREENSHOT_DIR.resolve(safeName + "_" + LocalDateTime.now().format(STAMP) + ".png"), png);
        } catch (IOException e) {
            LOG.warn("Could not save screenshot file: {}", e.getMessage());
        }
    }
}
