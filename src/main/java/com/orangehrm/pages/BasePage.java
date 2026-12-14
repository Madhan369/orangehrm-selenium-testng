package com.orangehrm.pages;

import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ExtentManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

public abstract class BasePage {
    protected static final Logger logger = LogManager.getLogger(BasePage.class);

    protected WebDriver driver;
    protected WebDriverWait wait;

    private static final Keys SELECT_ALL_MODIFIER = System.getProperty("os.name", "")
            .toLowerCase(Locale.ROOT).contains("mac") ? Keys.COMMAND : Keys.CONTROL;

    // Common Global Locators verified from OrangeHRM OS 5.x DOM
    private final By loadingSpinner = By.className("oxd-loading-spinner");
    private final By userDropdown = By.className("oxd-userdropdown-tab");
    private final By userDropdownMenu = By.className("oxd-dropdown-menu");
    private final By logoutLink = By.xpath("//a[normalize-space()='Logout']");

    // Sidebar Menu Locators
    private final By adminMenuLink = By.xpath("//span[normalize-space()='Admin']");
    private final By pimMenuLink = By.xpath("//span[normalize-space()='PIM']");
    private final By leaveMenuLink = By.xpath("//span[normalize-space()='Leave']");
    private final By recruitmentMenuLink = By.xpath("//span[normalize-space()='Recruitment']");
    private final By myInfoMenuLink = By.xpath("//span[normalize-space()='My Info']");
    private final By directoryMenuLink = By.xpath("//span[normalize-space()='Directory']");
    private final By buzzMenuLink = By.xpath("//span[normalize-space()='Buzz']");

    // Shared OXD Component Locators
    private final By autocompleteOption = By.xpath("//div[@role='listbox']//div[contains(@class,'oxd-autocomplete-option') and not(contains(.,'Searching')) and not(contains(.,'No Records Found'))]");
    private final By firstRowDeleteButton = By.xpath("(//div[@class='oxd-table-card'])[1]//i[contains(@class,'bi-trash')]/ancestor::button");
    private final By confirmDeleteButton = By.xpath("//button[contains(@class,'oxd-button--label-danger') and normalize-space()='Yes, Delete']");
    private final By fieldErrorMessages = By.cssSelector("span.oxd-input-field-error-message");

    public BasePage(WebDriver driver) {
        this(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
    }

    public BasePage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForInvisibility(By locator) {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (Exception e) {
            return true;
        }
    }

    public void waitForSpinnerToDisappear() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingSpinner));
        } catch (Exception ignored) {
            // Spinner may not have appeared or was already dismissed
        }
    }

    /**
     * Click element with spinner synchronization and JavaScript fallback if intercepted
     */
    protected void click(By locator) {
        waitForSpinnerToDisappear();
        logger.debug("Clicking on element: {}", locator);
        try {
            waitForClickable(locator).click();
        } catch (ElementClickInterceptedException e) {
            logger.warn("Standard click intercepted for {}; falling back to JavaScript click.", locator);
            jsClick(waitForVisibility(locator));
        } catch (StaleElementReferenceException e) {
            logger.warn("Element {} became stale during click; retrying click.", locator);
            waitForClickable(locator).click();
        }
    }

    protected void click(WebElement element) {
        waitForSpinnerToDisappear();
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (ElementClickInterceptedException e) {
            logger.warn("Standard click intercepted on WebElement; falling back to JavaScript click.");
            jsClick(element);
        }
    }

    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        ExtentManager.logInfo("Standard click intercepted; completed click via JavaScript fallback.");
    }

    /**
     * Clear and type text into input field using reactive-framework-safe key combination
     */
    protected void type(By locator, String text) {
        waitForSpinnerToDisappear();
        logger.debug("Typing text into element: {}", locator);
        WebElement element = waitForVisibility(locator);
        element.sendKeys(Keys.chord(SELECT_ALL_MODIFIER, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        waitForSpinnerToDisappear();
        String text = waitForVisibility(locator).getText().trim();
        logger.debug("Retrieved text '{}' from element: {}", text, locator);
        return text;
    }

    protected String getNonBlankInputValue(By locator) {
        waitForSpinnerToDisappear();
        return wait.until(d -> {
            String value = waitForVisibility(locator).getAttribute("value");
            return (value != null && !value.isBlank()) ? value.trim() : null;
        });
    }

    protected void selectCustomDropdown(String labelText, String optionText) {
        By dropdownTrigger = By.xpath("//label[normalize-space()='" + labelText
                + "']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
        By optionLocator = By.xpath("//div[@role='listbox']//span[normalize-space()='" + optionText + "']");
        click(dropdownTrigger);
        click(optionLocator);
    }

    protected String getSelectedDropdownText(String labelText) {
        By dropdownValue = By.xpath("//label[normalize-space()='" + labelText
                + "']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
        return getText(dropdownValue);
    }

    protected void selectAutocompleteOption(By inputLocator, String text) {
        selectAutocompleteOption(inputLocator, text, autocompleteOption);
    }

    protected void selectAutocompleteOption(By inputLocator, String searchText, By optionLocator) {
        type(inputLocator, searchText);
        click(optionLocator);
    }

    protected void confirmDelete() {
        click(confirmDeleteButton);
        waitForSpinnerToDisappear();
    }

    protected void deleteFirstTableRecord() {
        click(firstRowDeleteButton);
        confirmDelete();
    }

    public List<String> getValidationErrorMessages() {
        waitForVisibility(fieldErrorMessages);
        return findElements(fieldErrorMessages).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    protected String getFieldErrorMessageByName(String inputName) {
        By fieldError = By.xpath("//input[@name='" + inputName
                + "']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");
        return getText(fieldError);
    }

    protected String waitForFieldErrorTextByLabel(String labelText, String expectedText) {
        By fieldError = By.xpath("//label[normalize-space()='" + labelText
                + "']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");
        wait.until(ExpectedConditions.textToBe(fieldError, expectedText));
        return getText(fieldError);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisibility(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isInteractable(By locator) {
        try {
            WebElement el = waitForVisibility(locator);
            return el.isDisplayed() && el.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isPresentImmediately(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected List<WebElement> findElements(By locator) {
        waitForSpinnerToDisappear();
        return driver.findElements(locator);
    }

    protected int getTableRecordCount(By tableLocator, By rowLocator) {
        waitForVisibility(tableLocator);
        return findElements(rowLocator).size();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    // Header Profile & Logout Actions
    public void clickUserDropdown() {
        logger.info("Opening user profile dropdown");
        click(userDropdown);
        waitForVisibility(userDropdownMenu);
    }

    public LoginPage logout() {
        clickUserDropdown();
        logger.info("Clicking Logout link");
        click(logoutLink);
        waitForSpinnerToDisappear();
        return new LoginPage(driver);
    }

    // Sidebar Navigation Actions
    public AdminPage navigateToAdmin() {
        logger.info("Navigating to Admin module");
        click(adminMenuLink);
        waitForSpinnerToDisappear();
        return new AdminPage(driver);
    }

    public PimPage navigateToPim() {
        logger.info("Navigating to PIM module");
        click(pimMenuLink);
        waitForSpinnerToDisappear();
        return new PimPage(driver);
    }

    public LeavePage navigateToLeave() {
        logger.info("Navigating to Leave module");
        click(leaveMenuLink);
        waitForSpinnerToDisappear();
        return new LeavePage(driver);
    }

    public RecruitmentPage navigateToRecruitment() {
        logger.info("Navigating to Recruitment module");
        click(recruitmentMenuLink);
        waitForSpinnerToDisappear();
        return new RecruitmentPage(driver);
    }

    public MyInfoPage navigateToMyInfo() {
        logger.info("Navigating to My Info module");
        click(myInfoMenuLink);
        waitForSpinnerToDisappear();
        return new MyInfoPage(driver);
    }

    public DirectoryPage navigateToDirectory() {
        logger.info("Navigating to Directory module");
        click(directoryMenuLink);
        waitForSpinnerToDisappear();
        return new DirectoryPage(driver);
    }

    public BuzzPage navigateToBuzz() {
        logger.info("Navigating to Buzz module");
        click(buzzMenuLink);
        waitForSpinnerToDisappear();
        return new BuzzPage(driver);
    }
}
