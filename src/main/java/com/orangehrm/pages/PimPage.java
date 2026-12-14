package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PimPage extends BasePage {

    // Locators verified via live DOM inspection
    private final By employeeInformationHeader = By.xpath("//h5[normalize-space()='Employee Information']");
    private final By employeeNameInput = By.xpath("//label[normalize-space()='Employee Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By recordsFoundText = By.xpath("//span[contains(@class,'oxd-text') and (contains(.,'Record') and contains(.,'Found'))]");
    private final By tableContainer = By.className("oxd-table");
    private final By tableCards = By.className("oxd-table-card");
    private final By firstEmployeeFirstNameCell = By.xpath("(//div[@class='oxd-table-card'])[1]//div[@role='cell'][3]");
    private final By addEmployeeTab = By.xpath("//a[normalize-space()='Add Employee']");
    private final By addEmployeeButton = By.xpath("//button[normalize-space()='Add' or contains(.,'Add')]");

    public PimPage(WebDriver driver) {
        super(driver);
    }

    public boolean isEmployeeInformationHeaderDisplayed() {
        return isDisplayed(employeeInformationHeader);
    }

    public String getHeaderTitle() {
        return getText(employeeInformationHeader);
    }

    public void enterEmployeeName(String employeeName) {
        type(employeeNameInput, employeeName);
    }

    public void enterEmployeeId(String employeeId) {
        type(employeeIdInput, employeeId);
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

    public void searchEmployee(String employeeName) {
        enterEmployeeName(employeeName);
        clickSearch();
    }

    public void searchEmployeeById(String employeeId) {
        enterEmployeeId(employeeId);
        clickSearch();
    }

    public boolean isTableDisplayed() {
        return isDisplayed(tableContainer);
    }

    public int getRecordCount() {
        return getTableRecordCount(tableContainer, tableCards);
    }

    public String getRecordsFoundMessage() {
        return getText(recordsFoundText);
    }

    public String getFirstEmployeeFirstName() {
        return getText(firstEmployeeFirstNameCell);
    }

    /**
     * Delete the first employee row in the PIM table and confirm removal.
     */
    public void deleteFirstRecord() {
        deleteFirstTableRecord();
    }

    public AddEmployeePage clickAddEmployee() {
        if (isPresentImmediately(addEmployeeTab)) {
            click(addEmployeeTab);
        } else {
            click(addEmployeeButton);
        }
        waitForSpinnerToDisappear();
        return new AddEmployeePage(driver);
    }
}
