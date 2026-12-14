package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(testName = "Valid Login", groups = {"smoke", "regression"}, description = "Verify successful login with valid credentials")
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        DashboardPage dashboardPage = loginPage.login(ConfigReader.getUsername(), ConfigReader.getPassword());

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be visible after valid login");
        Assert.assertEquals(dashboardPage.getDashboardHeaderText(), "Dashboard", "Dashboard header text should match");
        Assert.assertTrue(dashboardPage.getPageTitle().contains("OrangeHRM"),
                "Page title should contain 'OrangeHRM'. Actual: " + dashboardPage.getPageTitle());
    }
}
