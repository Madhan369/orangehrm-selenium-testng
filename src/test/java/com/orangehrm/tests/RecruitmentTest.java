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

    @Test(testName = "Recruitment - Candidate Validation", groups = {"regression"}, description = "Verify required fields and invalid email format validation on Add Candidate")
    public void testAddCandidateValidation() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        RecruitmentPage recruitmentPage = dashboardPage.navigateToRecruitment();
        recruitmentPage.clickAddCandidate();
        Assert.assertTrue(recruitmentPage.isAddCandidateHeaderDisplayed(),
                "Add Candidate header should be displayed");

        recruitmentPage.clickSave();

        Assert.assertTrue(recruitmentPage.isAddCandidateHeaderDisplayed(),
                "User should remain on Add Candidate page when required fields are empty");
        Assert.assertEquals(recruitmentPage.getFirstNameError(), "Required",
                "First Name should display 'Required' validation error");
        Assert.assertEquals(recruitmentPage.getLastNameError(), "Required",
                "Last Name should display 'Required' validation error");
        Assert.assertEquals(recruitmentPage.waitForEmailError("Required"), "Required",
                "Email should display 'Required' validation error");

        recruitmentPage.enterEmail("invalid-email");
        Assert.assertEquals(recruitmentPage.waitForEmailError("Expected format: admin@example.com"),
                "Expected format: admin@example.com",
                "Invalid email format should trigger OrangeHRM format validation");
    }

    @Test(testName = "Recruitment - Filter & Reset", groups = {"regression"}, description = "Verify filtering candidates by Status, resetting filters, and cleaning up seeded candidate")
    public void testRecruitmentStatusFilterAndReset() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        RecruitmentPage recruitmentPage = dashboardPage.navigateToRecruitment();
        recruitmentPage.clickAddCandidate();

        String firstName = TestDataGenerator.getFirstName();
        String lastName = TestDataGenerator.getLastName();
        recruitmentPage.addCandidate(firstName, lastName, TestDataGenerator.getRandomEmail());
        Assert.assertTrue(recruitmentPage.isApplicationStageDisplayed(),
                "Application Stage should be displayed for seeded candidate");

        try {
            recruitmentPage.openCandidatesTab();
            Assert.assertTrue(recruitmentPage.isCandidatesHeaderDisplayed(),
                    "Candidates header should be displayed");

            int initialCount = recruitmentPage.getRecordCount();
            Assert.assertTrue(initialCount > 0,
                    "Expected at least 1 candidate record on Candidates list, found: " + initialCount);

            recruitmentPage.filterByStatus("Shortlisted");
            Assert.assertEquals(recruitmentPage.getSelectedStatus(), "Shortlisted",
                    "Status dropdown should reflect selected filter");
            Assert.assertTrue(recruitmentPage.getRecordsFoundMessage().contains("Record"),
                    "Status summary text should remain displayed after filtering");

            recruitmentPage.clickReset();
            Assert.assertEquals(recruitmentPage.getSelectedStatus(), "-- Select --",
                    "Resetting Recruitment filters should clear Status dropdown back to '-- Select --'");
            Assert.assertTrue(recruitmentPage.getRecordCount() >= initialCount,
                    "Resetting Recruitment filters should restore candidate records");
        } finally {
            recruitmentPage.clickReset();
            recruitmentPage.searchCandidateByName(firstName, lastName);
            recruitmentPage.deleteFirstRecord();
            Assert.assertTrue(recruitmentPage.waitForZeroRecords(),
                    "Expected 0 candidate records after deleting seeded candidate");
        }
    }
}

