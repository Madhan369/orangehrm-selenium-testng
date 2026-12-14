package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.DirectoryPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DirectoryTest extends BaseTest {

    @Test(testName = "Directory - Search & Reset", groups = {"regression"}, description = "Verify searching an employee in Directory via autocomplete and resetting the filter")
    public void testDirectorySearchAndReset() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        DirectoryPage directoryPage = dashboardPage.navigateToDirectory();
        Assert.assertTrue(directoryPage.isDirectoryHeaderDisplayed(),
                "Directory header should be displayed");

        int initialCount = directoryPage.getDirectoryCardCount();
        Assert.assertTrue(initialCount > 0,
                "Expected at least 1 directory card on initial load, found: " + initialCount);

        String firstCardName = directoryPage.getFirstCardEmployeeName();
        Assert.assertFalse(firstCardName.isBlank(), "First directory card should contain an employee name");
        String searchToken = firstCardName.split("\\s+")[0];

        directoryPage.searchEmployeeByName(searchToken);
        int filteredCount = directoryPage.getDirectoryCardCount();
        Assert.assertTrue(filteredCount >= 1,
                "Expected at least 1 matching directory card for '" + searchToken + "', found: " + filteredCount);
        Assert.assertTrue(directoryPage.getFirstCardEmployeeName().toLowerCase().contains(searchToken.toLowerCase()),
                "Filtered directory card should contain '" + searchToken + "'. Actual: "
                        + directoryPage.getFirstCardEmployeeName());

        directoryPage.clickReset();
        Assert.assertTrue(directoryPage.getDirectoryCardCount() >= initialCount,
                "Resetting Directory filter should restore the full directory card list");
    }
}

