package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeProfilePage extends BasePage {

    // Locators verified against OrangeHRM OS 5.x DOM
    private final By personalDetailsHeader = By.xpath("//h6[normalize-space()='Personal Details']");
    private final By employeeNameHeading = By.xpath("//div[contains(@class,'orangehrm-edit-employee-name')]//h6");

    public EmployeeProfilePage(WebDriver driver) {
        super(driver);
    }

    public boolean isPersonalDetailsDisplayed() {
        return isDisplayed(personalDetailsHeader);
    }

    public String getPersonalDetailsHeaderText() {
        return getText(personalDetailsHeader);
    }

    public String getEmployeeHeaderName() {
        return getText(employeeNameHeading);
    }
}
