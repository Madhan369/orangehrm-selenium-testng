package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddEmployeePage extends BasePage {

    // Locators verified against OrangeHRM OS 5.x DOM
    private final By addEmployeeHeader = By.xpath("//h6[normalize-space()='Add Employee']");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By saveButton = By.xpath("//button[@type='submit' and normalize-space()='Save']");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public boolean isAddEmployeeHeaderDisplayed() {
        return isDisplayed(addEmployeeHeader);
    }

    public void enterFirstName(String firstName) {
        type(firstNameInput, firstName);
    }

    public void enterLastName(String lastName) {
        type(lastNameInput, lastName);
    }

    public void enterEmployeeId(String id) {
        type(employeeIdInput, id);
    }

    public EmployeeProfilePage clickSave() {
        click(saveButton);
        waitForSpinnerToDisappear();
        return new EmployeeProfilePage(driver);
    }

    public EmployeeProfilePage addNewEmployee(String firstName, String lastName) {
        enterFirstName(firstName);
        enterLastName(lastName);
        return clickSave();
    }

    public EmployeeProfilePage addNewEmployee(String firstName, String lastName, String employeeId) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmployeeId(employeeId);
        return clickSave();
    }

    /**
     * Click Save without populating required fields to trigger inline validation messages.
     */
    public void submitEmptyForm() {
        click(saveButton);
    }

    public String getFieldErrorMessage(String inputName) {
        By fieldError = By.xpath("//input[@name='" + inputName
                + "']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");
        return getText(fieldError);
    }
}
