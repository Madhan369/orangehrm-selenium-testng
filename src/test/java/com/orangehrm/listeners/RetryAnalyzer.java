package com.orangehrm.listeners;

import com.orangehrm.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.Reporter;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger logger = LogManager.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private final int maxRetryCount = ConfigReader.getRetryCount();

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < maxRetryCount) {
            retryCount++;
            String message = String.format("[RETRY] Retrying failed test '%s.%s' (Attempt %d of %d) due to: %s",
                    result.getTestClass().getRealClass().getSimpleName(),
                    result.getMethod().getMethodName(),
                    retryCount,
                    maxRetryCount,
                    result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown reason");
            logger.warn(message);
            Reporter.log(message, true);
            return true;
        }
        return false;
    }
}
