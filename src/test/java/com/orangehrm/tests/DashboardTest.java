package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LeavePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DashboardTest extends BaseTest {

    @Test(testName = "Dashboard - Widgets & Quick Launch", groups = {"smoke", "regression"}, description = "Verify core Dashboard widgets and Quick Launch navigation to Leave List")
    public void testDashboardWidgetsAndQuickLaunch() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Dashboard header should be displayed after login");
        Assert.assertTrue(dashboardPage.isWidgetDisplayed("Time at Work"),
                "'Time at Work' widget should be visible on Dashboard");
        Assert.assertTrue(dashboardPage.isWidgetDisplayed("My Actions"),
                "'My Actions' widget should be visible on Dashboard");
        Assert.assertTrue(dashboardPage.isWidgetDisplayed("Quick Launch"),
                "'Quick Launch' widget should be visible on Dashboard");

        int quickLaunchCount = dashboardPage.getQuickLaunchButtonCount();
        Assert.assertTrue(quickLaunchCount > 0,
                "Expected at least 1 Quick Launch icon on Dashboard, found: " + quickLaunchCount);
        Assert.assertTrue(dashboardPage.isQuickLaunchActionDisplayed("Leave List"),
                "'Leave List' Quick Launch shortcut should be visible");

        LeavePage leavePage = dashboardPage.clickQuickLaunchLeaveList();
        Assert.assertTrue(leavePage.isLeaveListHeaderDisplayed(),
                "Clicking 'Leave List' Quick Launch shortcut should navigate to Leave List page");
    }
}

