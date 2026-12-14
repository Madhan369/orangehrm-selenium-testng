package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LeavePage extends BasePage {

    private final By leaveTopHeader = By.xpath("//h6[normalize-space()='Leave']");
    private final By leaveListHeader = By.xpath("//h5[normalize-space()='Leave List']");
    private final By myLeaveListHeader = By.xpath("//h5[normalize-space()='My Leave List']");
    private final By myLeaveTab = By.xpath("//a[normalize-space()='My Leave']");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By tableContainer = By.className("oxd-table");
    private final By tableCards = By.className("oxd-table-card");

    public LeavePage(WebDriver driver) {
        super(driver);
    }

    public boolean isLeaveHeaderDisplayed() {
        return isDisplayed(leaveTopHeader);
    }

    public boolean isLeaveListHeaderDisplayed() {
        return isDisplayed(leaveListHeader);
    }

    public boolean isMyLeaveListHeaderDisplayed() {
        return isDisplayed(myLeaveListHeader);
    }

    public void clickSearch() {
        click(searchButton);
        waitForSpinnerToDisappear();
        waitForVisibility(tableContainer);
    }

    public void clickReset() {
        click(resetButton);
        waitForSpinnerToDisappear();
        waitForVisibility(tableContainer);
    }

    public void openMyLeave() {
        click(myLeaveTab);
        waitForSpinnerToDisappear();
    }

    public boolean isTableDisplayed() {
        return isDisplayed(tableContainer);
    }

    public int getRecordCount() {
        return getTableRecordCount(tableContainer, tableCards);
    }
}
