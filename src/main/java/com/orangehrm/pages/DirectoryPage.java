package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DirectoryPage extends BasePage {

    // Locators verified against OrangeHRM OS 5.x DOM
    private final By directoryHeader = By.xpath("//h5[normalize-space()='Directory']");
    private final By employeeNameInput = By.xpath("//label[normalize-space()='Employee Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By directoryCards = By.className("orangehrm-directory-card");
    private final By firstCardHeader = By.cssSelector(".orangehrm-directory-card-header");
    private final By recordsFoundText = By.xpath("//span[contains(@class,'oxd-text') and contains(.,'Record')]");

    public DirectoryPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDirectoryHeaderDisplayed() {
        return isDisplayed(directoryHeader);
    }

    public int getDirectoryCardCount() {
        waitForVisibility(directoryCards);
        return findElements(directoryCards).size();
    }

    public String getFirstCardEmployeeName() {
        return getText(firstCardHeader);
    }

    public String getRecordsFoundMessage() {
        return getText(recordsFoundText);
    }

    public void searchEmployeeByName(String employeeNameHint) {
        selectAutocompleteOption(employeeNameInput, employeeNameHint);
        click(searchButton);
        waitForSpinnerToDisappear();
        waitForVisibility(recordsFoundText);
    }

    public void clickReset() {
        click(resetButton);
        waitForSpinnerToDisappear();
        waitForVisibility(recordsFoundText);
    }
}

