package com.orangehrm.tests;

import com.orangehrm.listeners.DriverEventListener;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;
import java.util.Locale;
import java.util.logging.Level;

public abstract class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final DriverEventListener DRIVER_EVENT_LISTENER = new DriverEventListener();
    private static final Object DRIVER_INIT_LOCK = new Object();
    private static final String[] CHROMIUM_HEADLESS_ARGS = {
            "--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage"
    };
    private static final java.util.logging.Logger CDP_LOGGER =
            java.util.logging.Logger.getLogger("org.openqa.selenium.devtools.CdpVersionFinder");
    private static final java.util.logging.Logger CHROMIUM_DRIVER_LOGGER =
            java.util.logging.Logger.getLogger("org.openqa.selenium.chromium.ChromiumDriver");

    static {
        CDP_LOGGER.setLevel(Level.SEVERE);
        CHROMIUM_DRIVER_LOGGER.setLevel(Level.SEVERE);
    }

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = ConfigReader.getBrowser().toLowerCase(Locale.ROOT);
        boolean isHeadless = ConfigReader.isHeadless();

        logger.info("Setting up WebDriver for browser: {} | Headless: {}", browser, isHeadless);

        WebDriver rawDriver = createWebDriver(browser, isHeadless);
        rawDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        if (!isHeadless) {
            rawDriver.manage().window().maximize();
        }

        // Wrap driver with Selenium 4 EventFiringDecorator for automatic step logging in ExtentReports & Log4j2
        WebDriver decoratedDriver = new EventFiringDecorator<>(DRIVER_EVENT_LISTENER).decorate(rawDriver);
        driverThreadLocal.set(decoratedDriver);

        navigateToBaseUrlWithRetry(ConfigReader.getBaseUrl());
    }

    private void navigateToBaseUrlWithRetry(String baseUrl) {
        try {
            getDriver().get(baseUrl);
        } catch (TimeoutException firstTimeout) {
            logger.warn("Initial navigation to {} timed out; retrying once.", baseUrl);
            try {
                getDriver().get(baseUrl);
            } catch (RuntimeException retryFailure) {
                tearDown();
                throw retryFailure;
            }
        }
    }

    private WebDriver createWebDriver(String browser, boolean isHeadless) {
        synchronized (DRIVER_INIT_LOCK) {
            try {
                return instantiateDriver(browser, isHeadless);
            } catch (SessionNotCreatedException firstFailure) {
                logger.warn("Initial {} session creation failed ({}); retrying once.", browser, firstFailure.getMessage());
                return instantiateDriver(browser, isHeadless);
            }
        }
    }

    private WebDriver instantiateDriver(String browser, boolean isHeadless) {
        switch (browser) {
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (isHeadless) {
                    firefoxOptions.addArguments("-headless", "--width=1920", "--height=1080");
                }
                return new FirefoxDriver(firefoxOptions);
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (isHeadless) {
                    edgeOptions.addArguments(CHROMIUM_HEADLESS_ARGS);
                }
                return new EdgeDriver(edgeOptions);
            case "chrome":
            default:
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications", "--disable-popup-blocking");
                if (isHeadless) {
                    chromeOptions.addArguments(CHROMIUM_HEADLESS_ARGS);
                } else {
                    chromeOptions.addArguments("--start-maximized");
                }
                return new ChromeDriver(chromeOptions);
        }
    }

    /**
     * Log in using default configured credentials and assert Dashboard visibility.
     */
    protected DashboardPage loginAsDefaultUser() {
        LoginPage loginPage = new LoginPage(getDriver());
        DashboardPage dashboardPage = loginPage.login(ConfigReader.getUsername(), ConfigReader.getPassword());
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be visible after login");
        return dashboardPage;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver driver = getDriver();
        if (driver != null) {
            try {
                logger.info("Quitting WebDriver session.");
                driver.quit();
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
