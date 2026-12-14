package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.PimPage;
import com.orangehrm.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchEmployeeTest extends BaseTest {

    @Test(testName = "PIM - Search Employee", groups = {"smoke", "regression"}, description = "Verify searching for an employee in the PIM module")
    public void testSearchEmployeeByName() {
        // 1. Precondition: Login with credentials from config
        DashboardPage dashboardPage = loginAsDefaultUser();

        // 2. Steps: Navigate to PIM module
        PimPage pimPage = dashboardPage.navigateToPim();

        // Wait for "Employee Information" header
        Assert.assertTrue(pimPage.isEmployeeInformationHeaderDisplayed(), 
                "Employee Information header should be visible on PIM page");
        Assert.assertEquals(pimPage.getHeaderTitle(), "Employee Information", 
                "Header title should match 'Employee Information'");

        // 3. Pick a live employee first name from PIM when dynamic data is enabled, else use config fallback
        String searchEmployeeName = ConfigReader.getEmployeeSearchName();
        if (ConfigReader.isDynamicTestDataEnabled() && pimPage.getRecordCount() > 0) {
            String firstRowName = pimPage.getFirstEmployeeFirstName();
            if (!firstRowName.isBlank()) {
                searchEmployeeName = firstRowName.split("\\s+")[0];
            }
        }
        pimPage.searchEmployee(searchEmployeeName);

        // 4. Validations:
        Assert.assertTrue(pimPage.isTableDisplayed(), "Employee records table should be displayed");

        int recordCount = pimPage.getRecordCount();
        Assert.assertTrue(recordCount > 0, 
                "Expected at least 1 employee record to be returned in search results, but found: " + recordCount);
    }

    @Test(testName = "PIM - Empty Search & Reset", groups = {"regression"}, description = "Verify searching for a non-existent employee returns 0 records and Reset restores results")
    public void testSearchNonExistentEmployeeAndReset() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        PimPage pimPage = dashboardPage.navigateToPim();
        Assert.assertTrue(pimPage.isEmployeeInformationHeaderDisplayed(),
                "Employee Information header should be visible on PIM page");

        pimPage.searchEmployee("NonExistentEmployeeXYZ999");
        Assert.assertTrue(pimPage.isTableDisplayed(), "Employee records table should be displayed");
        Assert.assertEquals(pimPage.getRecordCount(), 0,
                "Expected 0 employee records for a non-existent employee search");

        pimPage.clickReset();
        Assert.assertTrue(pimPage.getRecordCount() > 0,
                "Expected employee records to be restored after clicking Reset");
    }
}
