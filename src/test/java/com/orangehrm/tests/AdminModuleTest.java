package com.orangehrm.tests;

import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.AddUserPage;
import com.orangehrm.pages.AdminPage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.EmployeeProfilePage;
import com.orangehrm.pages.PimPage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import java.util.List;

public class AdminModuleTest extends BaseTest {

    @Test(testName = "Admin - Module Access", groups = {"regression"}, description = "Verify Admin module navigation, System Users section, and Add button interactability")
    public void testAdminModuleAccess() {
        // 1. Precondition: Login using credentials from config
        DashboardPage dashboardPage = loginAsDefaultUser();

        // 2. Steps: Navigate to Admin module
        AdminPage adminPage = dashboardPage.navigateToAdmin();

        // 3. Validations:
        Assert.assertTrue(adminPage.isAdminHeaderDisplayed(),
                "Admin top header should be displayed on Admin module page");
        Assert.assertTrue(adminPage.isSystemUsersHeaderDisplayed(), 
                "System Users header should be displayed on Admin module page");
        Assert.assertEquals(adminPage.getSystemUsersHeaderText(), "System Users", 
                "Header text should match 'System Users'");

        Assert.assertTrue(adminPage.isAddButtonVisible(), 
                "Add button should be visible in Admin module");
        Assert.assertTrue(adminPage.isAddButtonClickable(), 
                "Add button should be clickable and interactable in Admin module");
    }

    @Test(testName = "Admin - Search System User", groups = {"regression"}, description = "Verify searching for an existing System User in the Admin module")
    public void testSearchSystemUser() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        AdminPage adminPage = dashboardPage.navigateToAdmin();
        Assert.assertTrue(adminPage.isSystemUsersHeaderDisplayed(),
                "System Users header should be displayed on Admin module page");

        adminPage.searchUserByUsername(ConfigReader.getUsername());
        Assert.assertTrue(adminPage.isTableDisplayed(), "System Users results table should be displayed");
        int recordCount = adminPage.getRecordCount();
        Assert.assertTrue(recordCount > 0,
                "Expected at least 1 matching system user record, but found: " + recordCount);
    }

    @Test(testName = "Admin - Manage System User", groups = {"regression"}, description = "Verify creating, searching, and deleting a System User in the Admin module")
    public void testCreateSearchAndDeleteSystemUser() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        // 1. Create a fresh employee so Admin autocomplete has a deterministic match
        PimPage pimPage = dashboardPage.navigateToPim();
        AddEmployeePage addEmployeePage = pimPage.clickAddEmployee();
        String firstName = TestDataGenerator.getFirstName();
        String lastName = TestDataGenerator.getLastName();
        String employeeId = TestDataGenerator.getEmployeeId();

        EmployeeProfilePage profilePage = addEmployeePage.addNewEmployee(firstName, lastName, employeeId);
        Assert.assertTrue(profilePage.isPersonalDetailsDisplayed(),
                "Personal Details should be visible after creating employee");

        // 2. Navigate to Admin and create a new ESS System User
        AdminPage adminPage = profilePage.navigateToAdmin();
        AddUserPage addUserPage = adminPage.clickAdd();
        Assert.assertTrue(addUserPage.isAddUserHeaderDisplayed(),
                "Add User header should be displayed");

        String newUsername = TestDataGenerator.getRandomUsername();
        String newPassword = TestDataGenerator.getRandomPassword();
        Reporter.log("Creating Admin System User: " + newUsername + " for employee " + firstName + " " + lastName, true);

        adminPage = addUserPage.createSystemUser("ESS", firstName + " " + lastName, "Enabled", newUsername, newPassword);
        Assert.assertTrue(adminPage.isSystemUsersHeaderDisplayed(),
                "Should return to System Users page after saving user");

        // 3. Search for the newly created user
        adminPage.searchUserByUsername(newUsername);
        Assert.assertEquals(adminPage.getRecordCount(), 1,
                "Expected exactly 1 System User record for username: " + newUsername);

        // 4. Clean up by deleting the created user and temporary employee
        adminPage.deleteFirstRecord();
        adminPage.searchUserByUsername(newUsername);
        Assert.assertEquals(adminPage.getRecordCount(), 0,
                "Expected 0 System User records after deleting username: " + newUsername);

        PimPage cleanupPimPage = adminPage.navigateToPim();
        cleanupPimPage.searchEmployeeById(employeeId);
        cleanupPimPage.deleteFirstRecord();
        cleanupPimPage.searchEmployeeById(employeeId);
        Assert.assertEquals(cleanupPimPage.getRecordCount(), 0,
                "Expected 0 employee records after deleting temporary employee ID: " + employeeId);
    }

    @Test(testName = "Admin - Add User Required Fields", groups = {"regression"}, description = "Verify required-field validation errors when submitting an empty Add User form")
    public void testAddUserRequiredFieldValidation() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        AdminPage adminPage = dashboardPage.navigateToAdmin();
        AddUserPage addUserPage = adminPage.clickAdd();
        Assert.assertTrue(addUserPage.isAddUserHeaderDisplayed(),
                "Add User header should be displayed");

        addUserPage.submitEmptyForm();

        Assert.assertTrue(addUserPage.isAddUserHeaderDisplayed(),
                "User should remain on Add User page when required fields are empty");
        List<String> errors = addUserPage.getValidationErrorMessages();
        long requiredCount = errors.stream().filter("Required"::equals).count();
        Assert.assertTrue(requiredCount >= 5,
                "Expected at least 5 'Required' validation errors on empty Add User form, found: " + errors);
        Assert.assertTrue(errors.contains("Passwords do not match"),
                "Confirm Password should display 'Passwords do not match' on empty submit. Errors: " + errors);
    }

    @Test(testName = "Admin - Duplicate Username Validation", groups = {"regression"}, description = "Verify 'Already exists' validation when entering an existing username on Add User")
    public void testDuplicateUsernameValidation() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        AdminPage adminPage = dashboardPage.navigateToAdmin();
        AddUserPage addUserPage = adminPage.clickAdd();
        Assert.assertTrue(addUserPage.isAddUserHeaderDisplayed(),
                "Add User header should be displayed");

        addUserPage.enterUsername(ConfigReader.getUsername());
        Assert.assertEquals(addUserPage.waitForUsernameErrorMessage("Already exists"), "Already exists",
                "Entering an existing username should trigger 'Already exists' validation");
    }
}
