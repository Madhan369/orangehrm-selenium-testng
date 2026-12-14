package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.RecruitmentPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

public class RecruitmentTest extends BaseTest {

    @Test(testName = "Recruitment - Manage Candidate", groups = {"regression"}, description = "Verify adding, searching, and deleting a Candidate in the Recruitment module")
    public void testAddSearchAndDeleteCandidate() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        RecruitmentPage recruitmentPage = dashboardPage.navigateToRecruitment();
        Assert.assertTrue(recruitmentPage.isCandidatesHeaderDisplayed(),
                "Candidates header should be displayed on Recruitment page");

        recruitmentPage.clickAddCandidate();
        Assert.assertTrue(recruitmentPage.isAddCandidateHeaderDisplayed(),
                "Add Candidate header should be displayed");

        String firstName = TestDataGenerator.getFirstName();
        String lastName = TestDataGenerator.getLastName();
        String fullName = firstName + " " + lastName;
        String email = TestDataGenerator.getRandomEmail();
        Reporter.log("Adding Recruitment candidate: " + fullName + " (" + email + ")", true);

        recruitmentPage.addCandidate(firstName, lastName, email);
        Assert.assertTrue(recruitmentPage.isApplicationStageDisplayed(),
                "Application Stage should be displayed after saving candidate");

        recruitmentPage.openCandidatesTab();
        recruitmentPage.searchCandidateByName(firstName, lastName);
        Assert.assertEquals(recruitmentPage.getRecordCount(), 1,
                "Expected 1 matching candidate record for: " + fullName);

        recruitmentPage.deleteFirstRecord();
        Assert.assertTrue(recruitmentPage.waitForZeroRecords(),
                "Expected 0 candidate records after deleting: " + fullName);
    }
}

