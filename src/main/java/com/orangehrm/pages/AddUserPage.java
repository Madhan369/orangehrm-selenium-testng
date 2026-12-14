package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddUserPage extends BasePage {

    private final By addUserHeader = By.xpath("//h6[normalize-space()='Add User']");
    private final By employeeNameInput = By.xpath("//label[normalize-space()='Employee Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By usernameInput = By.xpath("//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By passwordInput = By.xpath("//label[normalize-space()='Password']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By confirmPasswordInput = By.xpath("//label[normalize-space()='Confirm Password']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By saveButton = By.xpath("//button[@type='submit' and normalize-space()='Save']");

    public AddUserPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAddUserHeaderDisplayed() {
        return isDisplayed(addUserHeader);
    }

    public void selectEmployeeFromAutocomplete(String employeeName) {
        selectAutocompleteOption(employeeNameInput, employeeName);
    }

    public void enterUsername(String username) {
        type(usernameInput, username);
    }

    public String waitForUsernameErrorMessage(String expectedError) {
        return waitForFieldErrorTextByLabel("Username", expectedError);
    }

    public void submitEmptyForm() {
        click(saveButton);
    }

    public AdminPage createSystemUser(String userRole, String employeeName, String status, String username, String password) {
        selectCustomDropdown("User Role", userRole);
        selectEmployeeFromAutocomplete(employeeName);
        selectCustomDropdown("Status", status);
        type(usernameInput, username);
        type(passwordInput, password);
        type(confirmPasswordInput, password);
        click(saveButton);
        waitForSpinnerToDisappear();
        return new AdminPage(driver);
    }
}
