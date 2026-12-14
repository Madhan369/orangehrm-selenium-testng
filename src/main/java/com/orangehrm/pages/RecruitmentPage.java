package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RecruitmentPage extends BasePage {

    // Locators verified against OrangeHRM OS 5.x DOM
    private final By candidatesHeader = By.xpath("//h5[normalize-space()='Candidates']");
    private final By candidatesTab = By.xpath("//a[normalize-space()='Candidates']");
    private final By addCandidateButton = By.xpath("//button[normalize-space()='Add' or contains(.,'Add')]");
    private final By addCandidateHeader = By.xpath("//h6[normalize-space()='Add Candidate']");
    private final By applicationStageHeader = By.xpath("//h6[normalize-space()='Application Stage']");

    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By emailInput = By.xpath("//label[normalize-space()='Email']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By saveButton = By.xpath("//button[@type='submit' and normalize-space()='Save']");

    private final By candidateNameInput = By.xpath("//label[normalize-space()='Candidate Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By tableContainer = By.className("oxd-table");
    private final By tableCards = By.className("oxd-table-card");
    private final By recordsFoundText = By.xpath("//span[contains(@class,'oxd-text') and contains(.,'Record')]");

    public RecruitmentPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCandidatesHeaderDisplayed() {
        return isDisplayed(candidatesHeader);
    }

    public void clickAddCandidate() {
        click(addCandidateButton);
        waitForSpinnerToDisappear();
    }

    public boolean isAddCandidateHeaderDisplayed() {
        return isDisplayed(addCandidateHeader);
    }

    public void addCandidate(String firstName, String lastName, String email) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(emailInput, email);
        click(saveButton);
        waitForSpinnerToDisappear();
    }

    public boolean isApplicationStageDisplayed() {
        return isDisplayed(applicationStageHeader);
    }

    public void openCandidatesTab() {
        click(candidatesTab);
        waitForSpinnerToDisappear();
    }

    public void searchCandidateByName(String firstName, String lastName) {
        By candidateOption = By.xpath("//div[@role='listbox']//div[contains(@class,'oxd-autocomplete-option') and contains(.,'"
                + firstName + "') and contains(.,'" + lastName + "')]");
        selectAutocompleteOption(candidateNameInput, firstName, candidateOption);
        click(searchButton);
        waitForCandidatesResults();
    }

    public int getRecordCount() {
        waitForCandidatesResults();
        return getTableRecordCount(tableContainer, tableCards);
    }

    public String getRecordsFoundMessage() {
        waitForCandidatesResults();
        return getText(recordsFoundText);
    }

    public void deleteFirstRecord() {
        deleteFirstTableRecord();
    }

    public void clickSave() {
        click(saveButton);
    }

    public String getFirstNameError() {
        return getFieldErrorMessageByName("firstName");
    }

    public String getLastNameError() {
        return getFieldErrorMessageByName("lastName");
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public String waitForEmailError(String expectedError) {
        return waitForFieldErrorTextByLabel("Email", expectedError);
    }

    public void filterByStatus(String status) {
        selectCustomDropdown("Status", status);
        click(searchButton);
        waitForCandidatesResults();
    }

    public String getSelectedStatus() {
        return getSelectedDropdownText("Status");
    }

    public void clickReset() {
        click(resetButton);
        waitForCandidatesResults();
    }

    private void waitForCandidatesResults() {
        waitForSpinnerToDisappear();
        waitForVisibility(tableContainer);
        waitForVisibility(recordsFoundText);
    }

    public boolean waitForZeroRecords() {
        waitForSpinnerToDisappear();
        try {
            return wait.until(d -> d.findElements(tableCards).isEmpty());
        } catch (Exception e) {
            return false;
        }
    }
}

