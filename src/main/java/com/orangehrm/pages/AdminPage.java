package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdminPage extends BasePage {

    // Locators verified against OrangeHRM OS 5.x DOM
    private final By systemUsersHeader = By.xpath("//h5[normalize-space()='System Users']");
    private final By adminTopHeader = By.xpath("//h6[normalize-space()='Admin']");
    private final By addButton = By.xpath("//button[normalize-space()='Add' or contains(.,'Add')]");
    private final By usernameInput = By.xpath("//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By tableContainer = By.className("oxd-table");
    private final By tableCards = By.className("oxd-table-card");

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    public boolean isSystemUsersHeaderDisplayed() {
        return isDisplayed(systemUsersHeader);
    }

    public String getSystemUsersHeaderText() {
        return getText(systemUsersHeader);
    }

    public boolean isAdminHeaderDisplayed() {
        return isDisplayed(adminTopHeader);
    }

    public boolean isAddButtonVisible() {
        return isDisplayed(addButton);
    }

    public boolean isAddButtonClickable() {
        return isInteractable(addButton);
    }

    public AddUserPage clickAdd() {
        click(addButton);
        waitForSpinnerToDisappear();
        return new AddUserPage(driver);
    }

    public void deleteFirstRecord() {
        deleteFirstTableRecord();
    }

    public void enterUsername(String username) {
        type(usernameInput, username);
    }

    public void clickSearch() {
        click(searchButton);
        waitForSpinnerToDisappear();
        waitForVisibility(tableContainer);
    }

    public void searchUserByUsername(String username) {
        enterUsername(username);
        clickSearch();
    }

    public boolean isTableDisplayed() {
        return isDisplayed(tableContainer);
    }

    public int getRecordCount() {
        return getTableRecordCount(tableContainer, tableCards);
    }
}
