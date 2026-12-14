package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    private final By dashboardHeader = By.xpath("//h6[normalize-space()='Dashboard']");
    private final By quickLaunchIcons = By.cssSelector("button.orangehrm-quick-launch-icon");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDashboardDisplayed() {
        return isDisplayed(dashboardHeader);
    }

    public String getDashboardHeaderText() {
        return getText(dashboardHeader);
    }

    public boolean isWidgetDisplayed(String widgetTitle) {
        By widgetHeader = By.xpath("//div[contains(@class,'orangehrm-dashboard-widget-header')]//p[normalize-space()='"
                + widgetTitle + "']");
        return isDisplayed(widgetHeader);
    }

    public int getQuickLaunchButtonCount() {
        waitForVisibility(quickLaunchIcons);
        return findElements(quickLaunchIcons).size();
    }

    public boolean isQuickLaunchActionDisplayed(String actionTitle) {
        return isDisplayed(By.cssSelector("button.orangehrm-quick-launch-icon[title='" + actionTitle + "']"));
    }

    public LeavePage clickQuickLaunchLeaveList() {
        click(By.cssSelector("button.orangehrm-quick-launch-icon[title='Leave List']"));
        waitForSpinnerToDisappear();
        return new LeavePage(driver);
    }
}
