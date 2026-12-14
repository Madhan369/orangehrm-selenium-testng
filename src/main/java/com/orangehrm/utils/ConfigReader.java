package com.orangehrm.utils;

import java.io.InputStream;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();
    private static final LocalDateTime RUN_START_TIME = LocalDateTime.now();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                // Fallback for file system path if not found in classloader directly
                java.io.File file = new java.io.File("src/test/resources/config.properties");
                if (file.exists()) {
                    try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
                        properties.load(fis);
                    }
                } else {
                    System.err.println("config.properties not found on classpath or filesystem.");
                }
            } else {
                properties.load(input);
            }

            // Sync Log4j2 properties to System properties so log4j2.xml interpolation resolves them
            if (System.getProperty("log.dir") == null) {
                System.setProperty("log.dir", properties.getProperty("log.dir", "target/logs"));
            }
            if (System.getProperty("log.file.name") == null) {
                System.setProperty("log.file.name", properties.getProperty("log.file.name", "automation.log"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load configuration properties: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieve property value. System properties take precedence over properties file.
     */
    public static String getProperty(String key) {
        String systemProperty = System.getProperty(key);
        if (systemProperty != null && !systemProperty.isBlank()) {
            return systemProperty.trim();
        }
        String value = properties.getProperty(key);
        return value != null ? value.trim() : null;
    }

    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }

    public static String getBaseUrl() {
        return getProperty("baseUrl", "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
    }

    public static String getUsername() {
        return getProperty("username", "Admin");
    }

    public static String getPassword() {
        return getProperty("password", "admin123");
    }

    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless", "false"));
    }

    public static int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            System.err.println("Invalid integer for property '" + key + "': '" + value + "'. Using default: " + defaultValue);
            return defaultValue;
        }
    }

    public static int getExplicitWait() {
        return getIntProperty("explicitWait", 15);
    }

    public static int getPageLoadTimeout() {
        return getIntProperty("pageLoadTimeout", 30);
    }

    public static boolean isDynamicTestDataEnabled() {
        return Boolean.parseBoolean(getProperty("use.dynamic.testdata", "true"));
    }

    public static int getRetryCount() {
        return getIntProperty("retry.count", 1);
    }

    public static String getLoginCsvPath() {
        return getProperty("login.csv.path", "src/test/resources/testdata/loginData.csv");
    }

    // ExtentReports Path & Theme Getters
    public static String getExtentReportDir() {
        return getProperty("extent.report.dir", "target/extent-reports");
    }

    public static String getExtentReportTheme() {
        return getProperty("extent.report.theme", "DARK");
    }

    public static boolean isScreenshotOnPassEnabled() {
        return Boolean.parseBoolean(getProperty("screenshot.on.pass", "true"));
    }

    public static String getExtentReportName() {
        return resolveTimestampedFileName(
                getProperty("extent.report.name", "ExtentReport.html"),
                ".html",
                isExtentReportTimestampEnabled(),
                getExtentReportTimestampFormat());
    }

    public static boolean isExtentReportTimestampEnabled() {
        return Boolean.parseBoolean(getProperty("extent.report.timestamp", "false"));
    }

    public static String getExtentReportTimestampFormat() {
        return getProperty("extent.report.timestamp.format", "yyyy-MM-dd_HH-mm-ss");
    }

    private static String resolveTimestampedFileName(
            String baseName,
            String fallbackExtension,
            boolean timestampEnabled,
            String timestampFormat
    ) {
        if (!timestampEnabled) {
            return baseName;
        }
        String timestamp = getFormattedRunTimestamp(timestampFormat);
        int dotIndex = baseName.lastIndexOf('.');
        if (dotIndex > 0) {
            return baseName.substring(0, dotIndex) + "_" + timestamp + baseName.substring(dotIndex);
        }
        return baseName + "_" + timestamp + fallbackExtension;
    }

    private static String getFormattedRunTimestamp(String pattern) {
        try {
            return RUN_START_TIME.format(DateTimeFormatter.ofPattern(pattern));
        } catch (IllegalArgumentException e) {
            return RUN_START_TIME.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        }
    }

    public static String getExtentReportFilePath() {
        return joinPath(getExtentReportDir(), getExtentReportName());
    }

    // Summary Excel TestReport Getters
    public static boolean isExcelReportEnabled() {
        return Boolean.parseBoolean(getProperty("excel.report.enabled", "true"));
    }

    public static String getExcelReportDir() {
        return getProperty("excel.report.dir", "Reports/TestReport");
    }

    public static String getExcelReportName() {
        return resolveTimestampedFileName(
                getProperty("excel.report.name", "TestReport.xlsx"),
                ".xlsx",
                isExcelReportTimestampEnabled(),
                getExcelReportTimestampFormat());
    }

    public static boolean isExcelReportTimestampEnabled() {
        return Boolean.parseBoolean(getProperty("excel.report.timestamp", "false"));
    }

    public static String getExcelReportTimestampFormat() {
        return getProperty("excel.report.timestamp.format", "yyyy-MM-dd_HH-mm-ss");
    }

    public static String getExcelReportFilePath() {
        return joinPath(getExcelReportDir(), getExcelReportName());
    }

    // Log4j2 Path Getters
    public static String getLogDir() {
        return getProperty("log.dir", "target/logs");
    }

    public static String getLogFileName() {
        return getProperty("log.file.name", "automation.log");
    }

    public static String getLogFilePath() {
        return joinPath(getLogDir(), getLogFileName());
    }

    private static String joinPath(String dir, String fileName) {
        return Paths.get(dir, fileName).toString().replace("\\", "/");
    }

    public static String getEmployeeSearchName() {
        return getProperty("employee.search.name", "Amelia");
    }

    public static String getEmployeeFirstName() {
        return getProperty("employee.firstName", "John123");
    }

    public static String getEmployeeLastName() {
        return getProperty("employee.lastName", "Doe456");
    }

    public static String getBuzzPostMessage() {
        return getProperty("buzz.post.message", "Excited for testing!");
    }
}
