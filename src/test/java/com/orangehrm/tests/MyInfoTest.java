package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.MyInfoPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MyInfoTest extends BaseTest {

    @Test(testName = "My Info - Profile & Tabs", groups = {"regression"}, description = "Verify My Info Personal Details data and Contact/Job tab navigation")
    public void testMyInfoProfileAndTabs() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        MyInfoPage myInfoPage = dashboardPage.navigateToMyInfo();
        Assert.assertTrue(myInfoPage.isPersonalDetailsDisplayed(),
                "Personal Details header should be displayed in My Info");
        Assert.assertTrue(myInfoPage.getCurrentUrl().contains("viewPersonalDetails"),
                "URL should contain 'viewPersonalDetails'. Actual: " + myInfoPage.getCurrentUrl());
        Assert.assertFalse(myInfoPage.getFirstName().isBlank(),
                "Logged-in employee First Name should be populated");
        Assert.assertFalse(myInfoPage.getLastName().isBlank(),
                "Logged-in employee Last Name should be populated");

        myInfoPage.openContactDetails();
        Assert.assertTrue(myInfoPage.isContactDetailsDisplayed(),
                "Contact Details section should be displayed");

        myInfoPage.openJobDetails();
        Assert.assertTrue(myInfoPage.isJobDetailsDisplayed(),
                "Job Details section should be displayed");

        myInfoPage.openPersonalDetails();
        Assert.assertTrue(myInfoPage.isPersonalDetailsDisplayed(),
                "Should return to Personal Details section");
    }
}
