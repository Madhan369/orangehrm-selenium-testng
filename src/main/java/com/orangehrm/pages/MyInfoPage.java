package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MyInfoPage extends BasePage {

    private final By personalDetailsHeader = By.xpath("//h6[normalize-space()='Personal Details']");
    private final By contactDetailsHeader = By.xpath("//h6[normalize-space()='Contact Details']");
    private final By jobDetailsHeader = By.xpath("//h6[normalize-space()='Job Details']");
    private final By personalDetailsTab = By.xpath("//a[normalize-space()='Personal Details']");
    private final By contactDetailsTab = By.xpath("//a[normalize-space()='Contact Details']");
    private final By jobTab = By.xpath("//a[normalize-space()='Job']");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");

    public MyInfoPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPersonalDetailsDisplayed() {
        return isDisplayed(personalDetailsHeader);
    }

    public boolean isContactDetailsDisplayed() {
        return isDisplayed(contactDetailsHeader);
    }

    public boolean isJobDetailsDisplayed() {
        return isDisplayed(jobDetailsHeader);
    }

    public String getFirstName() {
        return getNonBlankInputValue(firstNameInput);
    }

    public String getLastName() {
        return getNonBlankInputValue(lastNameInput);
    }

    public void openContactDetails() {
        click(contactDetailsTab);
        waitForSpinnerToDisappear();
    }

    public void openJobDetails() {
        click(jobTab);
        waitForSpinnerToDisappear();
    }

    public void openPersonalDetails() {
        click(personalDetailsTab);
        waitForSpinnerToDisappear();
    }
}
