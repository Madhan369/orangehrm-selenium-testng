package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginDataDrivenTest extends BaseTest {

    @DataProvider(name = "loginData")
    public Object[][] getLoginData() {
        return new Object[][]{
                {ConfigReader.getUsername(), ConfigReader.getPassword(), true},
                {"fakeuser", "fakepass", false},
                {"ESSUser1", "ess123", false}
        };
    }

    @Test(testName = "Login - DataDriven", groups = {"regression"}, dataProvider = "loginData", description = "Verify data-driven login with valid and invalid credentials via TestNG DataProvider")
    public void testLoginDataDriven(String username, String password, boolean isValid) {
        LoginPage loginPage = new LoginPage(getDriver());

        if (isValid) {
            // Valid credentials path
            DashboardPage dashboardPage = loginPage.login(username, password);
            Assert.assertTrue(dashboardPage.isDashboardDisplayed(), 
                    "Dashboard should be displayed for valid user: " + username);

            // Log out via user profile menu to reset state
            dashboardPage.logout();
            Assert.assertTrue(loginPage.isUsernameFieldVisible(), 
                    "Should return to login page after logout");
        } else {
            // Invalid credentials path
            loginPage.enterUsername(username);
            loginPage.enterPassword(password);
            loginPage.submitLoginExpectingFailure();

            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
                    "Error alert should be displayed for invalid credentials: " + username);
            Assert.assertEquals(loginPage.getErrorMessage(), "Invalid credentials", 
                    "Error message should read 'Invalid credentials'");
        }
    }
}
