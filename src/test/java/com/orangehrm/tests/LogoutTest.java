package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LogoutTest extends BaseTest {

    @Test(testName = "User Logout", groups = {"smoke", "regression"}, description = "Verify successful logout from OrangeHRM application")
    public void testLogout() {
        // 1. Precondition: Login with valid credentials from config
        DashboardPage dashboardPage = loginAsDefaultUser();

        // 2. Steps: Open user dropdown and click Logout
        LoginPage postLogoutPage = dashboardPage.logout();

        // 3. Validations:
        Assert.assertTrue(postLogoutPage.getCurrentUrl().contains("/auth/login"), 
                "User should be redirected to login URL after logout. Current URL: " + postLogoutPage.getCurrentUrl());
        Assert.assertTrue(postLogoutPage.isUsernameFieldVisible(), 
                "Username field should be visible on login page after logout");
        Assert.assertTrue(postLogoutPage.isUsernameFieldInteractable(), 
                "Username field should be interactable on login page after logout");
    }
}
