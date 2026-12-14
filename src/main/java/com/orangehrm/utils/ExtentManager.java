package com.orangehrm.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

public class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    public static synchronized ExtentReports getExtentReports() {
        if (extent == null) {
            String reportDir = ConfigReader.getExtentReportDir();
            String reportFilePath = ConfigReader.getExtentReportFilePath();

            File dir = new File(reportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
            sparkReporter.config().setReportName("OrangeHRM Automation Test Execution Report");
            sparkReporter.config().setDocumentTitle("Test Execution Results");
            Theme theme = "STANDARD".equalsIgnoreCase(ConfigReader.getExtentReportTheme())
                    ? Theme.STANDARD
                    : Theme.DARK;
            sparkReporter.config().setTheme(theme);
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            // System & Environment Information
            extent.setSystemInfo("Application", "OrangeHRM");
            extent.setSystemInfo("Environment", "QA / Demo");
            extent.setSystemInfo("Base URL", ConfigReader.getBaseUrl());
            extent.setSystemInfo("Browser", ConfigReader.getBrowser().toUpperCase());
            extent.setSystemInfo("Headless Mode", String.valueOf(ConfigReader.isHeadless()));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("User", System.getProperty("user.name"));
            extent.setSystemInfo("Report Path", reportFilePath);
        }
        return extent;
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getExtentReports().createTest(testName, description);
        testThreadLocal.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return testThreadLocal.get();
    }

    public static void logInfo(String message) {
        ExtentTest test = getTest();
        if (test != null) {
            test.info(message);
        }
    }

    public static void removeTest() {
        testThreadLocal.remove();
    }

    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
        }
    }
}
