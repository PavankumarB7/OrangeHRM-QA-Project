package com.orangehrm.tests.pim;

import com.orangehrm.base.BaseTest;
import com.orangehrm.data.TestDataFactory;
import com.orangehrm.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PIMTests extends BaseTest {

    private LoginPage loginPage;
    private PIMPage pimPage;
    private AddEmployeePage addEmployeePage;
    private EmployeeProfilePage employeeProfilePage;
    private EmployeeListPage employeeListPage;
    private DashboardPage dashboardPage;

    @BeforeMethod(alwaysRun = true)
    public void setUpPIM() {

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        pimPage = new PIMPage(driver);
        addEmployeePage = new AddEmployeePage(driver);
        employeeProfilePage = new EmployeeProfilePage(driver);
        employeeListPage = new EmployeeListPage(driver);

        // Login as Admin
        loginPage.loginAsAdmin();

        // Navigate to PIM
        dashboardPage.clickPIMMenu();

        // Verify PIM page
        Assert.assertTrue(
                pimPage.isPIMPageDisplayed(),
                "PIM Employee List page was not displayed"
        );
    }

    // Reusable employee creation method
    private String createEmployeeForTest(String firstName, String lastName) {

        pimPage.clickAddEmployee();

        addEmployeePage.enterFirstName(firstName);
        addEmployeePage.enterLastName(lastName);

        // Random ID avoids clashes with existing employees
        String employeeId = TestDataFactory.generateEmployeeId();
        addEmployeePage.enterEmployeeId(employeeId);

        addEmployeePage.clickSave();

        Assert.assertTrue(
                employeeProfilePage.isSuccessToastDisplayed(),
                "Employee creation success toast was not displayed"
        );

        // Wait for the redirect to the profile page before moving on
        Assert.assertTrue(
                employeeProfilePage.isEmployeeProfilePageDisplayed(),
                "Employee profile page was not displayed after saving"
        );

        return employeeId;
    }

    @Test(groups = "smoke",description = "TC-PIM-001 - Create employee with valid details")
    public void createEmployeeWithValidDetails() {

        String employeeId = createEmployeeForTest("Victor", "Doom");

        Assert.assertTrue(
                employeeProfilePage.isEmployeeProfilePageDisplayed(),
                "Employee profile page was not displayed after saving"
        );

        Assert.assertEquals(
                employeeProfilePage.getEmployeeId(),
                employeeId,
                "Employee ID did not match the generated ID"
        );
    }

    @Test(description = "TC-PIM-008 - Create employee with login details and verify ESS login")
    public void createEmployeeWithLoginDetailsAndVerifyESSLogin() {

        String username = "essuser" + TestDataFactory.generateUniqueNumber();
        String password = "Test@12345";

        pimPage.clickAddEmployee();

        addEmployeePage.enterFirstName("David");
        addEmployeePage.enterLastName("Miller");

        addEmployeePage.enterEmployeeId(TestDataFactory.generateEmployeeId());

        addEmployeePage.enableCreateLoginDetails();

        addEmployeePage.enterLoginDetails(username, password);

        Assert.assertTrue(
                addEmployeePage.isEnabledStatusSelected(),
                "Enabled status should be selected"
        );

        addEmployeePage.clickSave();

        Assert.assertTrue(
                employeeProfilePage.isSuccessToastDisplayed(),
                "Success message was not displayed after saving employee"
        );

        Assert.assertTrue(
                employeeProfilePage.isEmployeeProfilePageDisplayed(),
                "Employee profile page was not displayed after saving"
        );

        // Switch from Admin to the new ESS user
        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        loginPage.waitForLoginPage();
        loginPage.login(username, password);

        Assert.assertTrue(
                dashboardPage.isDashboardDisplayed(),
                "ESS user was not redirected to the Dashboard after login"
        );
    }

    @Test(description = "TC-PIM-014 - Verify search using Employee ID")
    public void verifySearchUsingEmployeeId() {

        String employeeId = createEmployeeForTest("Steve", "Stark");

        pimPage.clickEmployeeList();

        Assert.assertTrue(
                employeeListPage.isEmployeeListPageDisplayed(),
                "Employee List page was not displayed"
        );

        employeeListPage.searchByEmployeeId(employeeId);

        Assert.assertTrue(
                employeeListPage.isEmployeeDisplayed(employeeId),
                "Created employee was not found using Employee ID"
        );

        Assert.assertEquals(
                employeeListPage.getRecordsFoundText(),
                "(1) Record Found",
                "Search should return exactly one employee record"
        );
    }

    @Test(description = "TC-PIM-015 - Verify Middle Name update and persistence")
    public void verifyMiddleNameUpdateAndPersistence() {

        String employeeId = createEmployeeForTest("Auto", "User");

        pimPage.clickEmployeeList();
        employeeListPage.searchByEmployeeId(employeeId);

        Assert.assertTrue(
                employeeListPage.isEmployeeDisplayed(employeeId),
                "Created employee was not found using Employee ID"
        );

        employeeListPage.clickEditForEmployeeId(employeeId);

        // Wait for profile data to load before reading employee details
        employeeProfilePage.waitForEmployeeId(employeeId);

        Assert.assertEquals(
                employeeProfilePage.getMiddleName(),
                "",
                "Middle Name should be blank before editing"
        );

        employeeProfilePage.enterMiddleName("Tester");
        employeeProfilePage.clickSavePersonalDetails();

        Assert.assertTrue(
                employeeProfilePage.isUpdatedToastDisplayed(),
                "Successfully Updated notification was not displayed"
        );

        // Refresh the profile and verify Middle Name persistence
        driver.navigate().refresh();
        employeeProfilePage.waitForEmployeeId(employeeId);

        Assert.assertTrue(
                employeeProfilePage.isMiddleNameEqualTo("Tester"),
                "Middle Name was not persisted after refresh"
        );
    }

    @Test(description = "TC-PIM-017 - Verify successful employee deletion")
    public void verifySuccessfulEmployeeDeletion() {

        String employeeId = createEmployeeForTest("Delete", "Target001");

        pimPage.clickEmployeeList();
        employeeListPage.searchByEmployeeId(employeeId);

        Assert.assertTrue(
                employeeListPage.isEmployeeDisplayed(employeeId),
                "Created employee was not found using Employee ID"
        );

        employeeListPage.clickDeleteForEmployeeId(employeeId);

        employeeListPage.confirmDelete();

        Assert.assertTrue(
                employeeListPage.isSuccessfullyDeletedToastDisplayed(),
                "Successfully Deleted toast was not displayed"
        );

        Assert.assertTrue(
                employeeListPage.isNoRecordsFoundDisplayed(),
                "No Records Found message was not displayed after deletion"
        );
    }
}
