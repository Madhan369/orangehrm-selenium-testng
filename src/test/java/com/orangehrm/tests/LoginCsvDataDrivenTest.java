package com.orangehrm.tests;

import com.opencsv.exceptions.CsvException;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.CsvUtils;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Iterator;

public class LoginCsvDataDrivenTest extends BaseTest {

    @DataProvider(name = "csvLoginData")
    public Iterator<Object[]> getCsvLoginData() throws IOException, CsvException {
        return CsvUtils.readCsvData(ConfigReader.getLoginCsvPath());
    }

    @Test(testName = "Login - CSV", groups = {"regression"}, dataProvider = "csvLoginData", description = "Validate login functionality driven by external CSV data source")
    public void testLoginWithCsvData(String username, String password, String expectedOutcome) {
        Reporter.log("Starting test for User: " + username + " | Expected Outcome: " + expectedOutcome, true);

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);

        if (expectedOutcome.equalsIgnoreCase("Dashboard")) {
            DashboardPage dashboardPage = loginPage.clickLogin();

            Assert.assertTrue(dashboardPage.isDashboardDisplayed(), 
                    "Dashboard should be visible for user: " + username);
            Assert.assertTrue(dashboardPage.getCurrentUrl().contains("/dashboard"), 
                    "URL should contain '/dashboard' after successful login");

            Reporter.log("Login successful as expected for: " + username + ". Performing logout...", true);
            dashboardPage.logout();
            Assert.assertTrue(loginPage.isUsernameFieldVisible(), 
                    "Should return to login page after logout");
        } else if (expectedOutcome.equalsIgnoreCase("Invalid credentials")) {
            loginPage.submitLoginExpectingFailure();

            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
                    "Error alert banner should be displayed for user: " + username);
            Assert.assertEquals(loginPage.getErrorMessage(), "Invalid credentials", 
                    "Error banner text should match expected 'Invalid credentials'");

            Reporter.log("Validation passed: 'Invalid credentials' displayed as expected for user: " + username, true);
        } else {
            Assert.fail("Unrecognized expected outcome defined in CSV: " + expectedOutcome);
        }
    }
}
