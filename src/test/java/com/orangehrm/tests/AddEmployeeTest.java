package com.orangehrm.tests;

import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.EmployeeProfilePage;
import com.orangehrm.pages.PimPage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

public class AddEmployeeTest extends BaseTest {

    @Test(testName = "PIM - Add Employee", groups = {"regression"}, description = "Verify adding a new employee in the PIM module with dynamic test data")
    public void testAddNewEmployee() {
        // 1. Precondition: Login using credentials from config
        DashboardPage dashboardPage = loginAsDefaultUser();

        // 2. Steps: Navigate to PIM and click Add Employee
        PimPage pimPage = dashboardPage.navigateToPim();
        AddEmployeePage addEmployeePage = pimPage.clickAddEmployee();
        Assert.assertTrue(addEmployeePage.isAddEmployeeHeaderDisplayed(),
                "Add Employee header should be displayed");

        // Generate dynamic Faker data or fallback to config
        String firstName = ConfigReader.isDynamicTestDataEnabled()
                ? TestDataGenerator.getFirstName()
                : ConfigReader.getEmployeeFirstName();
        String lastName = ConfigReader.isDynamicTestDataEnabled()
                ? TestDataGenerator.getLastName()
                : ConfigReader.getEmployeeLastName();
        String employeeId = TestDataGenerator.getEmployeeId();

        Reporter.log(String.format("Adding employee: %s %s (ID: %s)", firstName, lastName, employeeId), true);
        EmployeeProfilePage profilePage = addEmployeePage.addNewEmployee(firstName, lastName, employeeId);

        // 3. Validations: Verify Personal Details and header name
        Assert.assertTrue(profilePage.isPersonalDetailsDisplayed(),
                "Personal Details section should be displayed after adding employee");
        Assert.assertEquals(profilePage.getPersonalDetailsHeaderText(), "Personal Details",
                "Personal Details header text should match");

        String expectedFullName = firstName + " " + lastName;
        String actualFullName = profilePage.getEmployeeHeaderName();
        Assert.assertTrue(actualFullName.contains(firstName) && actualFullName.contains(lastName),
                "Employee profile header should contain '" + expectedFullName + "'. Actual: " + actualFullName);

        // 4. Verify newly added employee is searchable by Employee Id in PIM
        PimPage updatedPimPage = profilePage.navigateToPim();
        updatedPimPage.searchEmployeeById(employeeId);
        Assert.assertEquals(updatedPimPage.getRecordCount(), 1,
                "Expected exactly 1 employee record for newly created ID: " + employeeId);
        Assert.assertTrue(updatedPimPage.getRecordsFoundMessage().contains("1"),
                "Records found message should indicate 1 record. Actual: " + updatedPimPage.getRecordsFoundMessage());
        Assert.assertEquals(updatedPimPage.getFirstEmployeeFirstName(), firstName,
                "Search result first name should match newly added employee");

        // 5. Clean up newly added employee and verify removal
        updatedPimPage.deleteFirstRecord();
        updatedPimPage.searchEmployeeById(employeeId);
        Assert.assertEquals(updatedPimPage.getRecordCount(), 0,
                "Expected 0 employee records after deleting employee ID: " + employeeId);
    }

    @Test(testName = "PIM - Add Employee Required Fields", groups = {"regression"}, description = "Verify required-field validation errors when submitting an empty Add Employee form")
    public void testAddEmployeeRequiredFieldValidation() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        PimPage pimPage = dashboardPage.navigateToPim();
        AddEmployeePage addEmployeePage = pimPage.clickAddEmployee();
        Assert.assertTrue(addEmployeePage.isAddEmployeeHeaderDisplayed(),
                "Add Employee header should be displayed");

        addEmployeePage.submitEmptyForm();

        Assert.assertTrue(addEmployeePage.isAddEmployeeHeaderDisplayed(),
                "User should remain on Add Employee page when required fields are empty");
        Assert.assertEquals(addEmployeePage.getFieldErrorMessage("firstName"), "Required",
                "First Name field should show Required validation message");
        Assert.assertEquals(addEmployeePage.getFieldErrorMessage("lastName"), "Required",
                "Last Name field should show Required validation message");
    }
}
