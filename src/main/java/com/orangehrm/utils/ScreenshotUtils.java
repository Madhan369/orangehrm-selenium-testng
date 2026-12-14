package com.orangehrm.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class ScreenshotUtils {

    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);
    private static final AtomicInteger SCREENSHOT_SEQUENCE = new AtomicInteger(0);

    public static String getScreenshotDirectory() {
        return ConfigReader.getProperty("screenshot.dir", "target/screenshots");
    }

    public static String captureScreenshot(WebDriver driver, String screenshotName) {
        if (driver == null) {
            logger.warn("Cannot capture screenshot: WebDriver instance is null");
            return null;
        }
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            // Sanitize file name for OS compatibility
            String safeName = screenshotName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = safeName + "_" + timestamp + "_" + SCREENSHOT_SEQUENCE.incrementAndGet() + ".png";

            Path destPath = Paths.get(getScreenshotDirectory(), fileName);
            Files.createDirectories(destPath.getParent());

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);

            return destPath.toAbsolutePath().toString();
        } catch (Exception e) {
            logger.error("Error capturing screenshot: {}", e.getMessage(), e);
            return null;
        }
    }

    public static String captureBase64Screenshot(WebDriver driver) {
        if (driver == null) {
            logger.warn("Cannot capture Base64 screenshot: WebDriver instance is null");
            return null;
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            logger.error("Error capturing Base64 screenshot: {}", e.getMessage(), e);
            return null;
        }
    }

    public static String toBase64(String filePath) {
        if (filePath == null) {
            return null;
        }
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(filePath));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            logger.error("Error encoding screenshot to Base64: {}", e.getMessage(), e);
            return null;
        }
    }
}
