package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LeavePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LeaveModuleTest extends BaseTest {

    @Test(testName = "Leave - List & My Leave", groups = {"regression"}, description = "Verify Leave List search, reset, and My Leave navigation in the Leave module")
    public void testLeaveListAndMyLeaveNavigation() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        LeavePage leavePage = dashboardPage.navigateToLeave();
        Assert.assertTrue(leavePage.isLeaveHeaderDisplayed(),
                "Leave top header should be displayed");
        Assert.assertTrue(leavePage.isLeaveListHeaderDisplayed(),
                "Leave List section header should be displayed");

        leavePage.clickSearch();
        Assert.assertTrue(leavePage.isTableDisplayed(),
                "Leave List results table should be displayed after Search");
        Assert.assertTrue(leavePage.getRecordCount() >= 0,
                "Leave List record count should be non-negative");

        leavePage.clickReset();
        Assert.assertTrue(leavePage.isTableDisplayed(),
                "Leave List results table should remain displayed after Reset");

        leavePage.openMyLeave();
        Assert.assertTrue(leavePage.isMyLeaveListHeaderDisplayed(),
                "My Leave List header should be displayed after switching to My Leave tab");
        Assert.assertTrue(leavePage.isTableDisplayed(),
                "My Leave table should be displayed");
    }
}
