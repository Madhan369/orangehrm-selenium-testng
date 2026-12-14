package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    // Locators verified via live DOM inspection
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By errorMessageAlert = By.cssSelector(".oxd-alert-content-text");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void enterUsername(String username) {
        type(usernameField, username);
    }

    public void enterPassword(String password) {
        type(passwordField, password);
    }

    public DashboardPage clickLogin() {
        click(loginButton);
        waitForSpinnerToDisappear();
        return new DashboardPage(driver);
    }

    public void submitLoginExpectingFailure() {
        click(loginButton);
        waitForSpinnerToDisappear();
    }

    public DashboardPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLogin();
    }

    public boolean isUsernameFieldVisible() {
        return isDisplayed(usernameField);
    }

    public boolean isUsernameFieldInteractable() {
        return isInteractable(usernameField);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessageAlert);
    }

    public String getErrorMessage() {
        return getText(errorMessageAlert);
    }
}
