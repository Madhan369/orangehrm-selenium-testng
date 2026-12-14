package com.orangehrm.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.model.Media;
import com.orangehrm.tests.BaseTest;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ExcelReportManager;
import com.orangehrm.utils.ExtentManager;
import com.orangehrm.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

public class TestListener implements ITestListener {

    static {
        // Pre-initialize ConfigReader so system properties (e.g. log.dir, log.file.name) are set before Log4j2 initializes
        com.orangehrm.utils.ConfigReader.getLogDir();
    }

    private static final Logger logger = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        logger.info("================================================================================");
        logger.info("Starting Suite: {}", context.getName());
        logger.info("ExtentReport Target: {}", ConfigReader.getExtentReportFilePath());
        if (ConfigReader.isExcelReportEnabled()) {
            logger.info("Excel TestReport Target: {}", ConfigReader.getExcelReportFilePath());
        }
        logger.info("Execution Log Target: {}", ConfigReader.getLogFilePath());
        logger.info("================================================================================");
        ExtentManager.getExtentReports();
        ExcelReportManager.reset();
    }

    @Override
    public void onFinish(ITestContext context) {
        logger.info("================================================================================");
        logger.info("Finished Suite: {}", context.getName());
        logger.info("================================================================================");
        ExtentManager.flushReports();
        ExcelReportManager.writeReport();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testClassName = result.getTestClass().getRealClass().getSimpleName();
        String testMethodName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();

        logger.info("--> Starting Test: {}.{} | Description: {}", testClassName, testMethodName, description);
        Reporter.log(String.format("--> Running test: %s.%s", testClassName, testMethodName), true);

        // Initialize ExtentTest node for current thread
        String displayName = resolveTestDisplayName(result);
        ExtentTest test = ExtentManager.createTest(displayName, description != null ? description : "");
        test.assignCategory(testClassName);
    }

    public static String resolveTestDisplayName(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        Test annotation = method != null ? method.getAnnotation(Test.class) : null;
        String baseName = (annotation != null && !annotation.testName().isBlank())
                ? annotation.testName().trim()
                : result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0 && params[0] != null) {
            return baseName + " [" + params[0] + "]";
        }
        return baseName;
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testClassName = result.getTestClass().getRealClass().getSimpleName();
        String testMethodName = result.getMethod().getMethodName();

        logger.info("[PASSED] {}.{}", testClassName, testMethodName);
        Reporter.log(String.format("[PASSED] %s.%s", testClassName, testMethodName), true);

        String screenshotPath = ConfigReader.isScreenshotOnPassEnabled()
                ? ScreenshotUtils.captureScreenshot(BaseTest.getDriver(), testClassName + "_" + testMethodName)
                : null;

        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            Media media = ConfigReader.isScreenshotOnPassEnabled()
                    ? buildBase64Media(screenshotPath, BaseTest.getDriver())
                    : null;
            if (media != null) {
                test.pass("Test passed successfully.", media);
            } else {
                test.pass("Test passed successfully.");
            }
        }
        ExcelReportManager.recordResult(result, "PASS", screenshotPath);
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testClassName = result.getTestClass().getRealClass().getSimpleName();
        String testMethodName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();

        logger.error("[FAILED] {}.{} | Exception: {}", testClassName, testMethodName,
                throwable != null ? throwable.getMessage() : "Unknown error", throwable);

        WebDriver driver = BaseTest.getDriver();
        String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testClassName + "_" + testMethodName);

        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            Media media = buildBase64Media(screenshotPath, driver);
            if (throwable != null) {
                if (media != null) test.fail(throwable, media);
                else test.fail(throwable);
            } else {
                if (media != null) test.fail("Test failed with an unknown error.", media);
                else test.fail("Test failed with an unknown error.");
            }
        }

        if (screenshotPath != null) {
            logger.info("[SCREENSHOT] Saved failure screenshot: {}", screenshotPath);
            Reporter.log("[SCREENSHOT ATTACHED] Saved to: " + screenshotPath, true);
        }
        ExcelReportManager.recordResult(result, "FAIL", screenshotPath);
        ExtentManager.removeTest();
    }

    private Media buildBase64Media(String screenshotPath, WebDriver driver) {
        String base64 = ScreenshotUtils.toBase64(screenshotPath);
        if (base64 == null) {
            base64 = ScreenshotUtils.captureBase64Screenshot(driver);
        }
        return base64 != null
                ? MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build()
                : null;
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testClassName = result.getTestClass().getRealClass().getSimpleName();
        String testMethodName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();

        logger.warn("[SKIPPED] {}.{} | Reason: {}", testClassName, testMethodName, 
                throwable != null ? throwable.getMessage() : "Test skipped");
        Reporter.log(String.format("[SKIPPED] %s.%s", testClassName, testMethodName), true);

        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            if (result.wasRetried()) {
                // Remove transient failed-and-retried attempt from ExtentReports to avoid duplicate entries
                ExtentManager.getExtentReports().removeTest(test);
            } else if (throwable != null) {
                test.skip(throwable);
            } else {
                test.skip("Test was skipped.");
            }
        }
        if (!result.wasRetried()) {
            ExcelReportManager.recordResult(result, "SKIP", null);
        }
        ExtentManager.removeTest();
    }
}
